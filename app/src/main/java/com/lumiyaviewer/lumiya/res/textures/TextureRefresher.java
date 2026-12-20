package com.lumiyaviewer.lumiya.res.textures;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.DrawableStore;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/* BUILD 39 (release line): manual texture refresh, the Lumiya counterpart
   of the desktop viewer's texture refresh (Firestorm: handle_object_tex_refresh
   destroys each distinct texture used by an object so the whole
   fetch -> decode -> GL chain re-runs; forceToRefetchTexture drops the
   decoded copy). Here the scope is the whole loaded scene ("vicinity" =
   every object the viewer currently holds around the agent):
     - every live DrawablePrim in the prim cache (rezzed objects, worn
       attachments, HUD attachments, animesh — all are DrawablePrims),
     - every full DrawableAvatar in the avatar cache, via its system
       body parts (baked/BOM face textures).
   Per distinct DrawableTextureParams the refresh drops, in order:
     1. the decoded raw files on disk (both quality variants),
     2. the compressed .jp2 on disk (current sharded path + legacy path),
     3. the fetch-failure bookkeeping (cooldown / failure streak /
        settled-failure), so a previously failed texture retries at once,
     4. the decoded-image cache entry (TextureCache) and the GL texture
        cache entry (GLTextureCache),
     5. each face holder's loaded GL texture + in-flight request
        (DrawableFaceTexture.GLCleanup), so faces re-request on the next
        frame and the pipeline re-fetches from the network.
   Exclusions (separate pipelines with no face holders): terrain
   textures, sculpt maps (geometry inputs — Firestorm rebuilds sculpt
   geometry through its mesh callback web, which has no equivalent hook
   here), name-tag/text textures, and particle textures. Avatar impostor
   stubs hold no body textures and contribute nothing.
   Safety: all touched structures are the pipeline's own concurrent
   caches. BUILD 9.77: a load already in flight at press time (the
   ETC2/ASTC encode makes that window seconds long) can no longer
   resurrect the old texture: face holders cancel first, each
   texture's refresh epoch bumps before any delete, pre-refresh
   completions deliver the ordinary failure instead of the old
   result (ResourceRequest epoch guard), and an in-flight encode
   does not rewrite the deleted sidecar (GLLoadedTexture guard). If a re-fetch fails, the face's normal retry behaviour
   re-covers it (a failed load clears the face's requested flag, so the
   next frame re-requests); no face is left permanently textureless by
   the refresh itself. Returns the number of distinct textures
   refreshed; an empty scene returns 0. */
public final class TextureRefresher {

    private TextureRefresher() {
    }

    public static int refreshSceneTextures(DrawableStore store) {
        if (store == null) {
            return 0;
        }
        // 1. Enumerate face holders: prims (scene + attachments + HUDs),
        //    then full avatars' body parts.
        List<DrawableFaceTexture> faces = new ArrayList<>();
        for (DrawablePrim prim : store.primCache.SnapshotCachedResults()) {
            if (prim != null) {
                prim.collectFaceTextures(faces);
            }
        }
        for (DrawableAvatar avatar : new ArrayList<>(store.drawableAvatarCache.asMap().values())) {
            if (avatar != null) {
                avatar.collectFaceTextures(faces);
            }
        }
        // 2. Distinct texture params across all holders.
        Set<DrawableTextureParams> paramsSet = new LinkedHashSet<>();
        for (DrawableFaceTexture face : faces) {
            if (face != null) {
                DrawableTextureParams params = face.getDrawableTextureParams();
                if (params != null) {
                    paramsSet.add(params);
                }
            }
        }
        // 3. Per texture: drop disk state, fetch bookkeeping and both
        //    in-memory cache layers, so a re-request reaches the network.
        TextureCache textureCache = TextureCache.getInstance();
        TextureCompressedCache compressedCache = textureCache.getTextureCompressedCache();
        // BUILD 9.77: bump each texture's refresh epoch
        // before deleting anything. Since the ETC2/ASTC
        // layer an in-flight GL load runs for seconds (CPU
        // encode); deleting first let that completion
        // re-put the old GL texture and rewrite the sidecar
        // after the delete, so refresh silently did
        // nothing. The epoch guards (ResourceRequest,
        // GLLoadedTexture sidecar write) drop pre-refresh
        // completions.
        // BUILD 9.78: invalidate FIRST, clean holders
        // after. 9.77 cleaned holders before invalidating
        // the caches, so a render frame in the delete
        // window re-requested and was served the old
        // texture straight back from cache, after which
        // the holder never re-requested -- refresh
        // intermittently did nothing, scene-size
        // dependent. Now: bump + invalidate both cache
        // layers, then clean holders, then delete disk
        // state; a second bump + invalidate + holder
        // cleanup after the deletes catches anything
        // re-requested against not-yet-deleted disk state
        // during the delete window. Epoch-stamped holders
        // (DrawableFaceTexture.dropStaleLoadedTexture)
        // drop any pre-refresh landing the enumeration
        // missed, on their next draw.
        for (DrawableTextureParams params : paramsSet) {
            TextureCache.bumpRefreshEpoch(params.getUuid());
            textureCache.InvalidateCachedResult(params);
            store.glTextureCache.InvalidateCachedResult(params);
        }
        for (DrawableFaceTexture face : faces) {
            if (face != null) {
                face.GLCleanup();
            }
        }
        for (DrawableTextureParams params : paramsSet) {
            deleteQuietly(textureCache.getResourceFile(params, true));
            deleteQuietly(textureCache.getResourceFile(params, false));
            deleteQuietly(textureCache.getTextureCompressedFile(params));
            deleteQuietly(textureCache.getTextureCompressedFileOld(params));
            // BUILD 9.47: ETC2 sidecar entries too, or a
            // re-fetched texture would be served the old
            // encoded chain at the same dimensions.
            textureCache.deleteEtc2CacheFiles(params);
            textureCache.deleteAstcCacheFiles(params);
            if (compressedCache != null) {
                compressedCache.clearFetchState(params.getUuid());
            }
        }
        // BUILD 9.78 second pass (see above).
        for (DrawableTextureParams params : paramsSet) {
            TextureCache.bumpRefreshEpoch(params.getUuid());
            textureCache.InvalidateCachedResult(params);
            store.glTextureCache.InvalidateCachedResult(params);
        }
        for (DrawableFaceTexture face : faces) {
            if (face != null) {
                face.GLCleanup();
            }
        }
        // 4. Face holders were reset last (above); the next
        //    drawn frame re-requests against cleared state.
        Debug.Printf("TextureRefresh: refreshed %d textures across %d faces",
                Integer.valueOf(paramsSet.size()), Integer.valueOf(faces.size()));
        return paramsSet.size();
    }

    private static void deleteQuietly(File file) {
        if (file != null) {
            try {
                file.delete();
            } catch (Exception e) {
                Debug.Warning(e);
            }
        }
    }
}
