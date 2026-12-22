package com.lumiyaviewer.lumiya.ui.render;

import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.drawable.DrawableGeometry;
import com.lumiyaviewer.lumiya.render.spatial.LodTier;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.UUID;

/* BUILD 9.103: dev scan restored at Nessa's direction
 * (9.97 origin, removed 9.98, restored 9.101 to scan
 * kitchen cabinets, removed clean 9.102, restored
 * 9.103 with scan defects fixed: the 9.101 TE dump
 * NPE'd on every prim -- a null default face from a
 * -1 face lookup -- blinding face/material/drawable
 * evidence, and its texture-cache section listed
 * mesh IDs, not textures. Now: getDefaultTexture,
 * per-section try/catch, typed role-labelled texture
 * collection, explicit RenderMaterialIDs=null,
 * effective material kind/maps, drawable alpha/LOD
 * tier drawn + geometry counts, delivery provenance
 * (last route + extra-params census incl. 128),
 * store state with no fetch-triggering calls.
 * Read-only,
 * no network, no mutation of the selected thing. Every
 * scan appends a timestamped section to ONE file,
 * Downloads/Lumiya/lumiya-dev-scans.txt, never overwriting.
 * Comprehensive: everything relevant held client-side,
 * bounded with truncation noted. */
public final class DevScan {
    public static final String FILE_NAME = "lumiya-dev-scans.txt";
    public static final String RELATIVE_DIR = "Download/Lumiya";
    private static final int MAX_PRIMS = 300;
    private static final int MAX_FACES = 45;
    private static final int MAX_FIELD_CHARS = 600;
    private static long lastScanAt;
    /* BUILD 9.103: typed, role-labelled texture
     * collection only (face3-diffuse, face3-normal,
     * drawable-face3, ...). The reflective dump no
     * longer notes UUIDs -- that was defect 2 (mesh
     * IDs listed as textures). */
    private static final ThreadLocal<Map<UUID, String>>
            scanTextures = new ThreadLocal<>();
    private static final ThreadLocal<SLObjectInfo>
            scanSelected = new ThreadLocal<>();

    private DevScan() {}

    /* Visible with a pick (her ask) and also with no pick
     * while in-world: when the world stops rendering there
     * is nothing to pick, and the scan's rendering-state
     * section is exactly what convicts it. */
    public static boolean devButtonVisible(boolean hasPicked,
                                           boolean hasCircuit,
                                           boolean isDragging) {
        return hasCircuit && !isDragging;
    }

    /* Rate-cap accidental double-taps. */
    public static synchronized boolean tryBeginScan(long nowMillis) {
        if (nowMillis - lastScanAt < 1500L) return false;
        lastScanAt = nowMillis;
        return true;
    }

    public static String buildScan(SLObjectInfo selected,
                                   String sessionContext) {
        StringBuilder sb = new StringBuilder(16384);
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                Locale.US).format(new Date());
        sb.append("\n===== DEV SCAN ").append(ts).append(" =====\n");
        if (sessionContext != null) sb.append(sessionContext);
        sb.append(renderingState());
        scanTextures.set(new LinkedHashMap<UUID, String>());
        scanSelected.set(selected);
        try {
            sb.append("material stores: gltf ")
              .append(GLTFMaterialStore.INSTANCE.stateSummary())
              .append(" legacy ")
              .append(SLMaterialStore.INSTANCE.stateSummary())
              .append("\n");
            GlobalOptions go =
                    GlobalOptions.INSTANCE.getInstance();
            sb.append("global materialsEnabled=")
              .append(go.materialsEnabled)
              .append(" advancedRendering=")
              .append(go.advancedRendering)
              .append(" meshRendering=")
              .append(go.meshRendering)
              .append(" dynamicLodEnabled=")
              .append(go.dynamicLodEnabled)
              .append(" LodTier.FACTOR=")
              .append(LodTier.FACTOR).append("\n");
        } catch (Throwable t) {
            sb.append("material stores: <error ")
              .append(t).append(">\n");
        }
        if (selected == null) {
            sb.append("selected: (nothing)\n");
            sb.append("===== END DEV SCAN =====\n");
            return sb.toString();
        }
        sb.append("selected kind: ")
          .append(selected.isAvatar() ? "avatar" : "object")
          .append("\n");
        SLObjectInfo root = selected;
        try {
            SLObjectInfo r = selected.getRootPrim();
            if (r != null) root = r;
        } catch (Throwable ignored) {}
        sb.append("selected prim:\n");
        appendObject(sb, selected, 0);
        if (root != selected) {
            sb.append("linkset root:\n");
            appendObject(sb, root, 0);
        }
        sb.append("linkset tree (root first, cap ")
          .append(MAX_PRIMS).append(" prims):\n");
        int[] count = {0};
        appendTree(sb, root, 0, count);
        if (count[0] >= MAX_PRIMS) {
            sb.append("  ... truncated at ").append(MAX_PRIMS)
              .append(" prims\n");
        }
        sb.append("total prims scanned: ").append(count[0]).append("\n");
        appendTextureCacheState(sb);
        sb.append("===== END DEV SCAN =====\n");
        return sb.toString();
    }

    private static void appendTree(StringBuilder sb, SLObjectInfo obj,
                                   int depth, int[] count) {
        if (obj == null || count[0] >= MAX_PRIMS || depth > 8) return;
        count[0]++;
        appendObject(sb, obj, depth);
        try {
            Iterator<SLObjectInfo> it = obj.getTreeNode().iterator();
            while (it.hasNext() && count[0] < MAX_PRIMS) {
                appendTree(sb, it.next(), depth + 1, count);
            }
        } catch (Throwable t) {
            sb.append(indent(depth)).append("children: <error ")
              .append(t).append(">\n");
        }
    }

    private static String indent(int depth) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < depth; i++) s.append("  ");
        return s.toString();
    }

    private static void appendObject(StringBuilder sb, SLObjectInfo o,
                                     int depth) {
        String in = indent(depth);
        try {
            sb.append(in).append("- name=").append(o.name)
              .append(" uuid=").append(o.getId())
              .append(" localID=").append(o.getLocalID())
              .append(" parentID=").append(o.getParentID())
              .append(" avatar=").append(o.isAvatar())
              .append(" attachment=").append(o.getIsAttachment())
              .append(" attachmentID=").append(o.getAttachmentID())
              .append("\n");
            sb.append(in).append("  owner=").append(o.getOwnerUUID())
              .append(" creator=").append(o.getCreatorUUID())
              .append(" updateFlags=0x")
              .append(Integer.toHexString(o.getUpdateFlags()))
              .append(" objRadius=").append(o.getObjRadius())
              .append(" hierLevel=").append(o.getHierLevel())
              .append("\n");
            if (o.description != null && !o.description.isEmpty()) {
                sb.append(in).append("  description=")
                  .append(truncate(o.description)).append("\n");
            }
            // Transform: local coords (pos/scale/velocity/world
            // centre slots), rotation, world matrix.
            try {
                com.lumiyaviewer.lumiya.slproto.types.Vector3Array c =
                        o.getObjectCoords();
                if (c != null && c.getData() != null) {
                    sb.append(in).append("  coords(pos|scale|vel|worldCentre)=");
                    int n = Math.min(c.getData().length, 12);
                    for (int i = 0; i < n; i++) {
                        if (i > 0) sb.append(i % 3 == 0 ? " | " : ",");
                        sb.append(String.format(Locale.US, "%.4f", c.getData()[i]));
                    }
                    sb.append("\n");
                }
            } catch (Throwable t) {
                sb.append(in).append("  coords: <error ").append(t).append(">\n");
            }
            try {
                sb.append(in).append("  rotation=").append(o.getRotation())
                  .append("\n");
            } catch (Throwable ignored) {}
            float[] wm = o.getWorldMatrix();
            sb.append(in).append("  worldMatrix=");
            if (wm == null) {
                sb.append("null (orphan/not yet placed: does not draw)\n");
            } else {
                for (int i = 0; i < Math.min(wm.length, 16); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(String.format(Locale.US, "%.4f", wm[i]));
                }
                sb.append("\n").append(in)
                  .append("  worldTranslation=")
                  .append(String.format(Locale.US, "%.4f,%.4f,%.4f",
                          wm[12], wm[13], wm[14])).append("\n");
            }
            SLObjectInfo parent = null;
            try { parent = o.getParentObject(); } catch (Throwable ignored) {}
            sb.append(in).append("  treeParent=")
              .append(parent == null ? "null"
                      : parent.name + " (" + parent.getLocalID() + ")")
              .append("\n");
            // Volume / extra params.
            PrimDrawParams dp = null;
            try { dp = o.getPrimDrawParams(); } catch (Throwable ignored) {}
            if (dp != null) {
                PrimVolumeParams vp = dp.getVolumeParams();
                if (vp != null) {
                    sb.append(in).append("  type=")
                      .append(vp.isMesh() ? "mesh"
                              : vp.isSculpt() ? "sculpt" : "prim")
                      .append(" sculptType=").append(vp.SculptType)
                      .append(" sculpt/meshID=").append(vp.SculptID)
                      .append(" extendedMeshFlags=")
                      .append(vp.ExtendedMeshFlags)
                      .append(" flexi=").append(vp.isFlexible())
                      .append("\n");
                    appendFields(sb, in + "  volume.", vp, 1);
                    // BUILD 9.103: explicit, never by
                    // omission (appendFields skips nulls,
                    // which hid RenderMaterialIDs=null).
                    sb.append(in).append("  effective.RenderMaterialIDs=")
                      .append(vp.RenderMaterialIDs == null
                              ? "null"
                              : "map" + vp.RenderMaterialIDs)
                      .append("\n");
                    sb.append(in).append("  delivery lastDeliveryRoute=")
                      .append(o.lastDeliveryRoute)
                      .append(" extraParamsCensus=")
                      .append(o.lastExtraParamsCensus)
                      .append(" volumeCensus=")
                      .append(vp.extraParamsCensus)
                      .append(" at=").append(o.lastDeliveryAtMillis)
                      .append("\n");
                    try {
                        sb.append(in).append("  gltf overrides=")
                          .append(GLTFMaterialStore.INSTANCE
                                  .overrideFaces(o.getId()))
                          .append(" pendingOverrides=")
                          .append(GLTFMaterialStore.INSTANCE
                                  .pendingOverrideFaces(
                                          o.getLocalID()))
                          .append("\n");
                    } catch (Throwable ignored) {}
                    if (vp.PathParams != null) {
                        appendFields(sb, in + "  path.", vp.PathParams, 0);
                    }
                    if (vp.ProfileParams != null) {
                        appendFields(sb, in + "  profile.", vp.ProfileParams, 0);
                    }
                    if (vp.FlexiParams != null) {
                        appendFields(sb, in + "  flexi.", vp.FlexiParams, 0);
                    }
                }
                // Raw (authored) params vs effective: glTF
                // base-colour rewrite only touches effective.
                try {
                    java.lang.reflect.Field rf = null;
                    for (Class<?> c = o.getClass(); c != null && rf == null;
                            c = c.getSuperclass()) {
                        try { rf = c.getDeclaredField("rawDrawParams"); }
                        catch (NoSuchFieldException ignored) {}
                    }
                    if (rf == null) throw new NoSuchFieldException("raw");
                    rf.setAccessible(true);
                    Object raw = rf.get(o);
                    sb.append(in).append("  rawDrawParams=")
                      .append(raw == null ? "null"
                              : raw == dp ? "same-as-effective"
                              : raw.getClass().getSimpleName())
                      .append("\n");
                    if (raw != null && raw != dp) {
                        // BUILD 9.103: identity + shape
                        // only; the full reflective walk
                        // fed defect 2 and bloats the file.
                        PrimDrawParams rawDp =
                                (PrimDrawParams) raw;
                        PrimVolumeParams rawVp =
                                rawDp.getVolumeParams();
                        sb.append(in).append("  raw.RenderMaterialIDs=")
                          .append(rawVp == null
                                  || rawVp.RenderMaterialIDs == null
                                  ? "null"
                                  : "map" + rawVp.RenderMaterialIDs)
                          .append(" raw.faceMaterials=")
                          .append(rawDp.getFaceMaterials() == null
                                  ? "null" : "present")
                          .append(" volumeParamsShared=")
                          .append(rawVp == dp.getVolumeParams())
                          .append("\n");
                        if (rawDp.getTextures() != null) {
                            sb.append(in).append("  raw.teFaceMask=0x")
                              .append(Long.toHexString(rawDp
                                      .getTextures().getFaceMask()))
                              .append(" raw.singleFace=")
                              .append(rawDp.getTextures()
                                      .isSingleFace())
                              .append("\n");
                        }
                    }
                } catch (Throwable ignored) {}
                // Texture entry faces. BUILD 9.103:
                // default face via getDefaultTexture
                // (the -1 lookup NPE'd every prim in
                // 9.101), per-face try/catch, default-
                // resolved UV, bound by face mask /
                // geometry faces (not 45 duplicate
                // default rows).
                try {
                    appendTextureEntry(sb, in, o, dp);
                } catch (Throwable t) {
                    sb.append(in).append("  textureEntry: <error ")
                      .append(t).append(">\n");
                }
                try {
                    appendFaceMaterials(sb, in, o, dp);
                } catch (Throwable t) {
                    sb.append(in).append("  faceMaterials: <error ")
                      .append(t).append(">\n");
                }
                try {
                    Object[] media = dp.getFaceMedia();
                    sb.append(in).append("  faceMedia=")
                      .append(media == null ? "null" : "present")
                      .append("\n");
                    if (media != null) {
                        for (int f = 0; f < Math.min(media.length, MAX_FACES); f++) {
                            if (media[f] != null) {
                                appendFields(sb, in + "  faceMedia" + f + ".",
                                        media[f], 1);
                            }
                        }
                    }
                } catch (Throwable t) {
                    sb.append(in).append("  faceMedia: <error ")
                      .append(t).append(">\n");
                }
                if (dp.getBakes() != null) {
                    appendFields(sb, in + "  bakes.", dp.getBakes(), 1);
                }
            }
            // Drawable/geometry summary (read-only reflection).
            try {
                java.lang.reflect.Method gd = SLObjectInfo.class.getDeclaredMethod("getDrawableObject"); gd.setAccessible(true); Object drawable = gd.invoke(o);
                if (drawable != null) {
                    appendDrawable(sb, in, o, drawable);
                } else {
                    sb.append(in).append("  drawable=null\n");
                }
            } catch (Throwable t) {
                sb.append(in).append("  drawable: <error ")
                  .append(t).append(">\n");
            }
            // Avatar extras: public state (worn linksets are
            // tree children above; joints/baked/physics ride
            // these fields and per-prim bakes).
            if (o.isAvatar()) {
                appendFields(sb, in + "  avatar.", o, 1);
            }
            try {
                if (o.getHoverText() != null) {
                    appendFields(sb, in + "  hoverText.", o.getHoverText(), 0);
                }
            } catch (Throwable ignored) {}
            try {
                if (o.getPayInfo() != null) {
                    appendFields(sb, in + "  payInfo.", o.getPayInfo(), 0);
                }
            } catch (Throwable ignored) {}
        } catch (Throwable t) {
            sb.append(in).append("  <scan error: ").append(t).append(">\n");
        }
    }


    /* BUILD 9.103: typed, role-labelled collection.
     * Only real texture UUIDs at typed sites; sculpt/
     * mesh IDs are never noted here. */
    private static void noteTexture(UUID id, String role) {
        try {
            Map<UUID, String> map = scanTextures.get();
            if (map == null || id == null
                    || id.equals(new UUID(0L, 0L))) {
                return;
            }
            String prev = map.get(id);
            map.put(id, prev == null ? role
                    : prev.contains(role) ? prev
                    : prev + "," + role);
        } catch (Throwable ignored) {}
    }

    private static Object fieldOf(Object obj, String name)
            throws Exception {
        for (Class<?> c = obj.getClass(); c != null;
                c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException(name);
    }

    /* BUILD 9.103 typed TE dump: shiny/fullbright/bump
     * decoded, legacy materialID, PBR material ID,
     * default-resolved UV, hasAttribute. */
    private static void appendTextureEntry(StringBuilder sb,
            String in, SLObjectInfo o, PrimDrawParams dp) {
        SLTextureEntry te = dp.getTextures();
        if (te == null) {
            sb.append(in).append("  textureEntry=null\n");
            return;
        }
        SLTextureEntryFace def = te.getDefaultTexture();
        long mask = te.getFaceMask();
        sb.append(in).append("  teFaceMask=0x")
          .append(Long.toHexString(mask))
          .append(" singleFace=").append(te.isSingleFace())
          .append(" defaultTex=")
          .append(def == null ? null
                  : def.getTextureID(def))
          .append("\n");
        PrimVolumeParams vp = dp.getVolumeParams();
        for (int f = 0; f < MAX_FACES; f++) {
            boolean authored = f == 0
                    || (mask & (1L << f)) != 0
                    || (vp != null && vp.RenderMaterialIDs != null
                            && vp.RenderMaterialIDs.containsKey(
                                    Integer.valueOf(f)))
                    || dp.faceMaterial(f) != null;
            if (!authored) {
                continue;
            }
            try {
                SLTextureEntryFace face = te.GetFace(f);
                if (face == null) {
                    face = def;
                }
                UUID tex = face.getTextureID(def);
                noteTexture(tex, "face" + f + "-diffuse");
                int matByte = face.getMaterial(def) & 255;
                UUID legacyID = face.getMaterialID(def);
                UUID pbrID = vp != null
                        && vp.RenderMaterialIDs != null
                        ? vp.RenderMaterialIDs.get(
                                Integer.valueOf(f)) : null;
                sb.append(in).append("  face ").append(f)
                  .append(": tex=").append(tex)
                  .append(" rgba=0x")
                  .append(Integer.toHexString(
                          face.getRGBA(def)))
                  .append(" alpha=")
                  .append((face.getRGBA(def) >>> 24) & 255)
                  .append(" glow=").append(face.getGlow(def))
                  .append(" materialByte=").append(matByte)
                  .append(" fullbright=")
                  .append((matByte >> 5) & 1)
                  .append(" shiny=").append((matByte >> 6) & 3)
                  .append(" bump=").append(matByte & 31)
                  .append(" materialID=").append(legacyID)
                  .append(" pbrMaterialID=").append(pbrID)
                  .append(" media=").append(face.getMedia(def))
                  .append(" repeat=")
                  .append(face.getRepeatU(def)).append(",")
                  .append(face.getRepeatV(def))
                  .append(" offset=")
                  .append(face.getOffsetU(def)).append(",")
                  .append(face.getOffsetV(def))
                  .append(" rot=").append(face.getRotation(def))
                  .append(" hasAttribute=0x")
                  .append(Integer.toHexString(
                          face.getHasAttribute()))
                  .append("\n");
                if (legacyID != null
                        && dp.faceMaterial(f) == null) {
                    sb.append(in).append("  face ").append(f)
                      .append(" legacyMaterialUnresolved")
                      .append(" failed=")
                      .append(SLMaterialStore.INSTANCE
                              .isFailed(legacyID))
                      .append(" inFlight=")
                      .append(SLMaterialStore.INSTANCE
                              .isInFlight(legacyID))
                      .append(" resolved=")
                      .append(SLMaterialStore.INSTANCE
                              .isResolved(legacyID))
                      .append("\n");
                }
                if (pbrID != null) {
                    sb.append(in).append("  face ").append(f)
                      .append(" pbrState resolved=")
                      .append(GLTFMaterialStore.INSTANCE
                              .isResolved(pbrID))
                      .append(" failed=")
                      .append(GLTFMaterialStore.INSTANCE
                              .isFailed(pbrID))
                      .append(" inFlight=")
                      .append(GLTFMaterialStore.INSTANCE
                              .isInFlight(pbrID))
                      .append("\n");
                }
            } catch (Throwable t) {
                sb.append(in).append("  face ").append(f)
                  .append(": <error ").append(t).append(">\n");
            }
        }
    }

    /* BUILD 9.103 typed effective-material dump: kind
     * (PBR/legacy/shiny-synthesis/none), maps with
     * roles, alphaMode/cutoff, factors. No fetch-
     * triggering calls. */
    private static void appendFaceMaterials(StringBuilder sb,
            String in, SLObjectInfo o, PrimDrawParams dp) {
        FaceMaterial[] mats = dp.getFaceMaterials();
        sb.append(in).append("  faceMaterials=")
          .append(mats == null ? "null"
                  : "array[" + mats.length + "]")
          .append(" materialsEnabled=")
          .append(GlobalOptions.INSTANCE.getInstance()
                  .materialsEnabled)
          .append(" advancedRendering=")
          .append(GlobalOptions.INSTANCE.getInstance()
                  .advancedRendering)
          .append("\n");
        if (mats == null) {
            return;
        }
        for (int f = 0; f < Math.min(mats.length, MAX_FACES);
                f++) {
            FaceMaterial fm = mats[f];
            if (fm == null) {
                continue;
            }
            try {
                String kind = fm.pbr ? "PBR"
                        : fm.fromLegacy ? "legacy"
                        : "shiny-synthesis";
                sb.append(in).append("  faceMaterial").append(f)
                  .append(" kind=").append(kind)
                  .append(" alphaMode=").append(fm.alphaMode)
                  .append(" alphaCutoff=")
                  .append(fm.alphaCutoff)
                  .append(" doubleSided=")
                  .append(fm.doubleSided)
                  .append(" normalTex=")
                  .append(fm.normalTexture)
                  .append(" normalScale=")
                  .append(fm.normalScale);
                if (fm.pbr) {
                    sb.append(" metallic=")
                      .append(fm.metallicFactor)
                      .append(" roughness=")
                      .append(fm.roughnessFactor)
                      .append(" metallicRoughnessTex=")
                      .append(fm.metallicRoughnessTexture)
                      .append(" emissiveTex=")
                      .append(fm.emissiveTexture)
                      .append(" emissiveFactor=")
                      .append(java.util.Arrays.toString(
                              fm.emissiveFactor));
                } else {
                    sb.append(" specularTex=")
                      .append(fm.specularTexture)
                      .append(" specularExponent=")
                      .append(fm.specularExponent)
                      .append(" envIntensity=")
                      .append(fm.envIntensity)
                      .append(" specularColor=")
                      .append(java.util.Arrays.toString(
                              fm.specularColor));
                }
                sb.append("\n");
                noteTexture(fm.normalTexture,
                        "face" + f + "-normal");
                noteTexture(fm.metallicRoughnessTexture,
                        "face" + f + "-metallicRoughness");
                noteTexture(fm.emissiveTexture,
                        "face" + f + "-emissive");
                noteTexture(fm.specularTexture,
                        "face" + f + "-specular");
            } catch (Throwable t) {
                sb.append(in).append("  faceMaterial").append(f)
                  .append(": <error ").append(t).append(">\n");
            }
        }
    }

    /* BUILD 9.103 typed drawable dump: alpha verdicts,
     * LOD tier drawn, geometry counts, material-draw
     * holders, live tan/picked-exempt context. The
     * reflective walk remains only as fallback. */
    private static void appendDrawable(StringBuilder sb, String in,
                                       SLObjectInfo o,
                                       Object drawable) {
        sb.append(in).append("  drawable=")
          .append(drawable.getClass().getSimpleName()).append("\n");
        try {
            Object lodState = fieldOf(drawable, "lodState");
            int appliedTier = ((LodTier.State) lodState).tier();
            boolean assigned =
                    ((LodTier.State) lodState).isAssigned();
            GlobalOptions go =
                    GlobalOptions.INSTANCE.getInstance();
            int ceiling = go.meshRendering.ordinal();
            int requested = LodTier.meshOrdinal(ceiling,
                    appliedTier);
            sb.append(in).append("  lod appliedTier=")
              .append(appliedTier)
              .append(" assigned=").append(assigned)
              .append(" ceiling=").append(go.meshRendering)
              .append(" requestedOrdinal=").append(requested)
              .append(" dynamicLodEnabled=")
              .append(go.dynamicLodEnabled)
              .append(" pickedExempt=")
              .append(o != null && o == scanSelected.get())
              .append("\n");
            appendLiveLod(sb, in, o, go);
            Object prim = fieldOf(drawable, "drawablePrim");
            sb.append(in).append("  drawablePrim=")
              .append(prim == null ? "null"
                      : prim.getClass().getSimpleName())
              .append("\n");
            if (prim != null) {
                appendDrawablePrim(sb, in, o, prim, ceiling);
            }
        } catch (Throwable t) {
            sb.append(in).append("  drawableTyped: <error ")
              .append(t).append(">\n");
            appendAllFields(sb, in + "  drawable.", drawable, 2,
                    new java.util.IdentityHashMap<Object, Boolean>());
        }
    }

    private static void appendLiveLod(StringBuilder sb, String in,
            SLObjectInfo o, GlobalOptions go) {
        try {
            Object entry = o.getExistingDrawListEntry();
            if (entry == null) {
                sb.append(in).append("  live drawListEntry=null\n");
                return;
            }
            float[] bbox = (float[]) fieldOf(entry, "boundingBox");
            Object idx = com.lumiyaviewer.lumiya.render.spatial
                    .SpatialIndex.INSTANCE.getInstance()
                    .getObjectIndex();
            Object fi = idx == null ? null
                    : fieldOf(idx, "frustrumInfo");
            sb.append(in).append("  live bboxDiag=")
              .append(LodTier.diagonal(bbox));
            if (fi != null) {
                float vx = ((Number) fieldOf(fi, "viewX"))
                        .floatValue();
                float vy = ((Number) fieldOf(fi, "viewY"))
                        .floatValue();
                float vz = ((Number) fieldOf(fi, "viewZ"))
                        .floatValue();
                float cx = (bbox[0] + bbox[3]) / 2.0f;
                float cy = (bbox[1] + bbox[4]) / 2.0f;
                float cz = (bbox[2] + bbox[5]) / 2.0f;
                double dist = Math.sqrt(
                        (cx - vx) * (cx - vx)
                        + (cy - vy) * (cy - vy)
                        + (cz - vz) * (cz - vz));
                float tan = LodTier.tanForBox(bbox, vx, vy, vz);
                sb.append(" centreDist=").append(dist)
                  .append(" tan=").append(tan)
                  .append(" rawTierHypothetical=")
                  .append(LodTier.rawTier(bbox, vx, vy, vz,
                          false, go.dynamicLodEnabled));
            }
            sb.append("\n");
        } catch (Throwable t) {
            sb.append(in).append("  live: <error ")
              .append(t).append(">\n");
        }
    }

    private static void appendHolder(StringBuilder sb, String in,
            String label, Object holderObj, String role) {
        if (holderObj == null) {
            sb.append(in).append("    ").append(label)
              .append("=null\n");
            return;
        }
        try {
            DrawableFaceTexture holder =
                    (DrawableFaceTexture) holderObj;
            UUID uuid = holder.getDrawableTextureParams()
                    .getUuid();
            noteTexture(uuid, role);
            sb.append(in).append("    ").append(label)
              .append(" tex=").append(uuid)
              .append(" class=")
              .append(holder.getDrawableTextureParams()
                      .getTextureClass())
              .append(" hasAlphaLayer=")
              .append(holder.getHasAlphaLayer())
              .append(" alphaMask=")
              .append(holder.isAlphaMask())
              .append(" alphaOpaque=")
              .append(holder.isAlphaOpaque())
              .append(" suppressPlaceholder=")
              .append(holder.suppressPlaceholderDraw())
              .append(" everLoaded=")
              .append(fieldOf(holder, "everLoaded"))
              .append(" loaded=")
              .append(fieldOf(holder, "loadedTexture")
                      != null)
              .append(" verdictDimension=")
              .append(fieldOf(holder, "verdictDimension"))
              .append("\n");
        } catch (Throwable t) {
            sb.append(in).append("    ").append(label)
              .append(": <error ").append(t).append(">\n");
        }
    }

    private static void appendDrawablePrim(StringBuilder sb,
            String in, SLObjectInfo o, Object prim,
            int ceiling) throws Exception {
        int faceCount = ((Number) fieldOf(prim, "FaceCount"))
                .intValue();
        boolean single = (Boolean) fieldOf(prim, "isSingleFace");
        Object geomObj = fieldOf(prim, "volumeGeometry");
        DrawableGeometry geom = (DrawableGeometry) geomObj;
        sb.append(in).append("  geometry faces=")
          .append(faceCount)
          .append(" vertices=").append(geom.getVertexCount())
          .append(" facesCombined=")
          .append(geom.getFacesCombined())
          .append(" rigged=").append(geom.getIsRiggedMesh())
          .append(" lodTierBuilt=").append(geom.lodTierBuilt)
          .append(" decodedOrdinal=")
          .append(geom.meshLodOrdinal)
          .append(" presentMask=0x")
          .append(Integer.toHexString(
                  geom.meshLodPresentMask))
          .append(" submeshesForm=")
          .append(geom.meshSubmeshesForm)
          .append(" normalSourceMask=0x")
          .append(Long.toHexString(geom.normalSourceMask))
          .append(" normalSource=")
          .append(geom.normalSourceMask == 0
                  ? "asset" : "synthesized-some-faces")
          .append(" singleFace=").append(single)
          .append("\n");
        try {
            int indexCount = ((Number) fieldOf(geom,
                    "IndexCount")).intValue();
            sb.append(in).append("  geometry indices=")
              .append(indexCount).append("\n");
        } catch (Throwable ignored) {}
        appendNormalStats(sb, in, geom);
        int[] starts = null;
        try {
            starts = (int[]) fieldOf(geom,
                    "FaceIndexStartsCounts");
        } catch (Throwable ignored) {}
        Object[] faceTextures = null;
        Object[] matDraws = null;
        int[] colors = null;
        boolean[] fullbright = null;
        try {
            faceTextures = (Object[]) fieldOf(prim,
                    "FaceTextures");
        } catch (Throwable ignored) {}
        try {
            matDraws = (Object[]) fieldOf(prim,
                    "faceMaterialDraws");
        } catch (Throwable ignored) {}
        try {
            colors = (int[]) fieldOf(prim, "FaceColorsIDs");
        } catch (Throwable ignored) {}
        try {
            fullbright = (boolean[]) fieldOf(prim,
                    "faceFullbright");
        } catch (Throwable ignored) {}
        if (single) {
            appendHolder(sb, in, "singleFaceTexture",
                    fieldOf(prim, "singleFaceTexture"),
                    "drawable-single");
            appendMatDraw(sb, in, 0,
                    fieldOf(prim, "singleFaceMaterialDraw"));
            return;
        }
        for (int j = 0; j < faceCount; j++) {
            try {
                int faceID = geom.getFaceID(j);
                sb.append(in).append("  drawableFace ").append(j)
                  .append(" faceID=").append(faceID);
                if (starts != null && j * 3 + 2 < starts.length) {
                    sb.append(" indexStart=")
                      .append(starts[j * 3 + 1])
                      .append(" indexCount=")
                      .append(starts[j * 3 + 2]);
                }
                if (colors != null && j * 2 + 1 < colors.length) {
                    sb.append(" rgba=0x")
                      .append(Integer.toHexString(
                              colors[j * 2]))
                      .append(" glow=")
                      .append(Float.intBitsToFloat(
                              colors[j * 2 + 1]));
                }
                if (fullbright != null && j < fullbright.length) {
                    sb.append(" fullbright=")
                      .append(fullbright[j]);
                }
                sb.append(" normalSource=")
                  .append(((geom.normalSourceMask >> j) & 1L)
                          != 0 ? "synthesized" : "asset")
                  .append("\n");
                if (faceTextures != null
                        && j < faceTextures.length) {
                    appendHolder(sb, in, "diffuse",
                            faceTextures[j],
                            "drawable-face" + j);
                }
                if (matDraws != null && j < matDraws.length) {
                    appendMatDraw(sb, in, j, matDraws[j]);
                }
            } catch (Throwable t) {
                sb.append(in).append("  drawableFace ")
                  .append(j).append(": <error ").append(t)
                  .append(">\n");
            }
        }
        appendMeshCache(sb, in, o, ceiling);
    }

    private static void appendMatDraw(StringBuilder sb, String in,
            int j, Object draw) {
        if (draw == null) {
            sb.append(in).append("    materialDraw")
              .append(j).append("=none\n");
            return;
        }
        try {
            FaceMaterial fm = (FaceMaterial) fieldOf(draw,
                    "material");
            sb.append(in).append("    materialDraw").append(j)
              .append(" kind=")
              .append(fm == null ? "null"
                      : fm.pbr ? "PBR"
                      : fm.fromLegacy ? "legacy"
                      : "shiny-synthesis")
              .append("\n");
            appendHolder(sb, in, "mapUnit1",
                    fieldOf(draw, "mapUnit1"),
                    "drawable-face" + j + "-mapUnit1");
            appendHolder(sb, in, "normalMap",
                    fieldOf(draw, "normalMap"),
                    "drawable-face" + j + "-normal");
            appendHolder(sb, in, "emissiveMap",
                    fieldOf(draw, "emissiveMap"),
                    "drawable-face" + j + "-emissive");
        } catch (Throwable t) {
            sb.append(in).append("    materialDraw").append(j)
              .append(": <error ").append(t).append(">\n");
        }
    }

    private static void appendNormalStats(StringBuilder sb,
            String in, DrawableGeometry geom) {
        try {
            Object buf = geom.getVertexBuffer();
            Object raw = buf.getClass()
                    .getMethod("getRawBuffer").invoke(buf);
            int verts = geom.getVertexCount();
            int zero = 0;
            int offUnit = 0;
            float min = Float.MAX_VALUE;
            float max = 0.0f;
            java.lang.reflect.Method getFloat = raw.getClass()
                    .getMethod("getFloat", int.class);
            for (int v = 0; v < verts; v++) {
                float nx = ((Number) getFloat.invoke(raw,
                        v * 6 + 3)).floatValue();
                float ny = ((Number) getFloat.invoke(raw,
                        v * 6 + 4)).floatValue();
                float nz = ((Number) getFloat.invoke(raw,
                        v * 6 + 5)).floatValue();
                float len = (float) Math.sqrt(
                        nx * nx + ny * ny + nz * nz);
                if (len < 1e-6f) zero++;
                if (len < 0.99f || len > 1.01f) offUnit++;
                if (len < min) min = len;
                if (len > max) max = len;
            }
            sb.append(in).append("  normalStats zero=")
              .append(zero).append(" offUnit=").append(offUnit)
              .append(" minLen=").append(min)
              .append(" maxLen=").append(max).append("\n");
        } catch (Throwable t) {
            sb.append(in).append("  normalStats: <error ")
              .append(t).append(">\n");
        }
    }

    /* Mesh cache file + per-LOD counts for the picked/
     * root prim only (bounded decode on scan thread,
     * file already cached; never through MeshCache). */
    private static void appendMeshCache(StringBuilder sb,
            String in, SLObjectInfo o, int ceiling) {
        try {
            SLObjectInfo sel = scanSelected.get();
            boolean pickedOrRoot = o == sel;
            if (!pickedOrRoot && sel != null) {
                try {
                    pickedOrRoot = o == sel.getRootPrim();
                } catch (Throwable ignored) {}
            }
            if (!pickedOrRoot) {
                return;
            }
            PrimDrawParams dp = o.getPrimDrawParams();
            if (dp == null || dp.getVolumeParams() == null
                    || dp.getVolumeParams().SculptID == null) {
                return;
            }
            UUID meshID = dp.getVolumeParams().SculptID;
            int hash = meshID.hashCode();
            int bucket = (((hash >> 24)
                    ^ (((hash >> 8) ^ hash) ^ (hash >> 16)))
                    & 255);
            File dir = GlobalOptions.INSTANCE.getInstance()
                    .getCacheDir("mesh");
            File file = new File(dir, String.format(Locale.US,
                    "%02x/%s.mesh", bucket, meshID));
            sb.append(in).append("  meshCache id=")
              .append(meshID).append(" ");
            appendCacheFile(sb, "meshFile", file);
            if (!file.isFile()) {
                return;
            }
            GlobalOptions.MeshRendering ceilingEnum =
                    GlobalOptions.MeshRendering.values()[
                            Math.min(ceiling, 3)];
            for (int ord = 0; ord < 4; ord++) {
                try {
                    MeshData md = new MeshData(file,
                            GlobalOptions.MeshRendering
                                    .values()[ord],
                            ceilingEnum);
                    int verts = 0;
                    int indices = 0;
                    for (int f = 0; f < md.getFaceCount(); f++) {
                        verts += md.getFace(f)
                                .getNumVertices();
                        indices += md.getFace(f)
                                .getNumIndices();
                    }
                    sb.append(in).append("  meshLod ")
                      .append(GlobalOptions.MeshRendering
                              .values()[ord])
                      .append(" decodedOrdinal=")
                      .append(md.lodOrdinalSelected)
                      .append(" presentMask=0x")
                      .append(Integer.toHexString(
                              md.lodPresentMask))
                      .append(" submeshesForm=")
                      .append(md.lodSubmeshesForm)
                      .append(" faces=")
                      .append(md.getFaceCount())
                      .append(" vertices=").append(verts)
                      .append(" indices=").append(indices)
                      .append("\n");
                    if (md.lodSubmeshesForm) {
                        break;
                    }
                } catch (Throwable t) {
                    sb.append(in).append("  meshLod ").append(ord)
                      .append(": <error ").append(t)
                      .append(">\n");
                }
            }
        } catch (Throwable t) {
            sb.append(in).append("  meshCache: <error ")
              .append(t).append(">\n");
        }
    }

    private static void appendAllFields(StringBuilder sb, String prefix,
            Object obj, int depth,
            java.util.IdentityHashMap<Object, Boolean> seen) {
        if (obj == null || seen.size() > 400) return;
        if (seen.put(obj, Boolean.TRUE) != null) return;
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Object v;
                try {
                    f.setAccessible(true);
                    v = f.get(obj);
                } catch (Throwable t) { continue; }
                String name = prefix + f.getName() + "=";
                if (v == null) {
                    sb.append(name).append("null\n");
                    continue;
                }
                Class<?> t = f.getType();
                if (t.isPrimitive() || v instanceof Number
                        || v instanceof Boolean || v instanceof String
                        || v instanceof UUID || v instanceof Enum) {
                    sb.append(name).append(truncate(String.valueOf(v)))
                      .append("\n");
                } else if (t.isArray()) {
                    int len = Array.getLength(v);
                    sb.append(name).append(v.getClass().getComponentType()
                            .getSimpleName()).append("[").append(len)
                      .append("]\n");
                    int n = Math.min(len, MAX_FACES);
                    for (int i = 0; i < n; i++) {
                        Object e = Array.get(v, i);
                        if (e == null) continue;
                        if (e instanceof Number || e instanceof Boolean
                                || e instanceof UUID) {
                            sb.append(prefix).append(f.getName())
                              .append("[").append(i).append("]=")
                              .append(e).append("\n");
                        } else if (depth > 0 && e.getClass().getName()
                                .startsWith("com.lumiyaviewer")) {
                            sb.append(prefix).append(f.getName())
                              .append("[").append(i).append("]=")
                              .append(e.getClass().getSimpleName())
                              .append("\n");
                            appendAllFields(sb, prefix + f.getName()
                                    + "[" + i + "].", e, depth - 1, seen);
                        }
                    }
                    if (len > n) sb.append(name).append("... truncated\n");
                } else if (v instanceof Map) {
                    sb.append(name).append("map[")
                      .append(((Map<?, ?>) v).size()).append("]\n");
                } else if (depth > 0 && v.getClass().getName()
                        .startsWith("com.lumiyaviewer")) {
                    sb.append(name).append(v.getClass().getSimpleName())
                      .append("\n");
                    appendAllFields(sb, prefix + f.getName() + ".", v,
                            depth - 1, seen);
                } else {
                    sb.append(name).append(v.getClass().getSimpleName())
                      .append("\n");
                }
            }
            cls = cls.getSuperclass();
        }
    }

    /* BUILD 9.101: on-disk texture cache state for every
     * texture UUID the scan referenced (diffuse + material
     * maps): compressed .jp2, raw (normal + HQ), ETC2/ASTC
     * sidecars -- existence + size, so corrupt/missing/
     * wrong-size entries are visible. Read-only. */
    private static void appendTextureCacheState(StringBuilder sb) {
        Map<UUID, String> set = scanTextures.get();
        scanTextures.remove();
        sb.append("texture cache state (")
          .append(set == null ? 0 : set.size())
          .append(" textures referenced):\n");
        if (set == null || set.isEmpty()) return;
        try {
            Object options = Class.forName(
                    "com.lumiyaviewer.lumiya.GlobalOptions")
                    .getField("INSTANCE").get(null);
            java.lang.reflect.Method getInstance =
                    options.getClass().getMethod("getInstance");
            Object opts = getInstance.invoke(options);
            java.lang.reflect.Method getCacheDir =
                    opts.getClass().getMethod("getCacheDir", String.class);
            File tex2 = (File) getCacheDir.invoke(opts, "tex2");
            File textures = (File) getCacheDir.invoke(opts, "textures");
            sb.append("  tex2Dir=").append(tex2)
              .append(" texturesDir=").append(textures).append("\n");
            // renderer/global state riding GlobalOptions
            for (String fn : new String[]{"advancedRendering",
                    "materialsEnabled", "highQualityTextures",
                    "compressedTextures", "textureCompressionAstc",
                    "textureSizeCap", "meshRendering",
                    "dynamicLodEnabled", "adaptiveGraphicsEnabled",
                    "adaptiveLevel", "dynamicLightingEnabled",
                    "shadowsEnabled", "fullbrightEnabled"}) {
                try {
                    Field f = opts.getClass().getField(fn);
                    sb.append("  global.").append(fn).append("=")
                      .append(f.get(opts)).append("\n");
                } catch (Throwable ignored) {}
            }
            int shown = 0;
            for (Map.Entry<UUID, String> entry : set.entrySet()) {
                UUID uuid = entry.getKey();
                if (shown++ >= 64) {
                    sb.append("  ... truncated at 64 textures\n");
                    break;
                }
                int hash = uuid.hashCode();
                int bucket = ((((hash >> 8) ^ hash) ^ (hash >> 16))
                        ^ (hash >> 24)) & 255;
                String b = String.format(Locale.US, "%02x", bucket);
                sb.append("  tex ").append(uuid)
                  .append(" roles=").append(entry.getValue())
                  .append(":\n");
                appendCacheFile(sb, "jp2", new File(textures,
                        b + "/" + uuid + ".jp2"));
                appendCacheFile(sb, "jp2-old", new File(textures,
                        uuid + ".jp2"));
                appendCacheFile(sb, "raw", new File(tex2,
                        "textures-raw/" + b + "/" + uuid + ".raw"));
                appendCacheFile(sb, "raw-hq", new File(tex2,
                        "textures-hq-raw/" + b + "/" + uuid + ".raw"));
                appendCacheDir(sb, "etc2v2", new File(tex2,
                        "etc2v2/" + b), uuid.toString() + "-");
                appendCacheDir(sb, "astc6v2", new File(tex2,
                        "astc6v2/" + b), uuid.toString() + "-");
                appendCacheDir(sb, "etc2v1", new File(tex2,
                        "etc2v1/" + b), uuid.toString() + "-");
                appendCacheDir(sb, "astc6v1", new File(tex2,
                        "astc6v1/" + b), uuid.toString() + "-");
            }
        } catch (Throwable t) {
            sb.append("  <cache state error: ").append(t).append(">\n");
        }
    }

    private static void appendCacheFile(StringBuilder sb, String label,
                                        File file) {
        sb.append("    ").append(label).append("=");
        if (file != null && file.isFile()) {
            sb.append("present size=").append(file.length())
              .append(" modified=").append(file.lastModified());
        } else {
            sb.append("absent");
        }
        sb.append("\n");
    }

    private static void appendCacheDir(StringBuilder sb, String label,
                                       File dir, String prefix) {
        sb.append("    ").append(label).append("=");
        File[] files = dir == null ? null : dir.listFiles();
        int n = 0;
        if (files != null) {
            for (File f : files) {
                if (f.getName().startsWith(prefix)) {
                    sb.append(n++ == 0 ? "" : ",")
                      .append(f.getName()).append("(")
                      .append(f.length()).append(")");
                }
            }
        }
        if (n == 0) sb.append("absent");
        sb.append("\n");
    }

    /* Bounded public-field dump: scalars, strings, UUIDs,
     * small arrays, maps (size + first entries); nested
     * objects one level when depth allows. */
    private static void appendFields(StringBuilder sb, String prefix,
                                     Object obj, int depth) {
        if (obj == null) return;
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (!Modifier.isPublic(f.getModifiers())) continue;
                Object v;
                try {
                    f.setAccessible(true);
                    v = f.get(obj);
                } catch (Throwable t) {
                    continue;
                }
                if (v == null) continue;
                String name = prefix + f.getName() + "=";
                Class<?> t = f.getType();
                if (t.isPrimitive() || v instanceof Number
                        || v instanceof Boolean || v instanceof String
                        || v instanceof java.util.UUID
                        || v instanceof Enum) {
                    sb.append(name).append(truncate(String.valueOf(v)))
                      .append("\n");
                } else if (t.isArray()) {
                    int len = Array.getLength(v);
                    sb.append(name).append("array[").append(len).append("]");
                    int n = Math.min(len, 16);
                    for (int i = 0; i < n; i++) {
                        Object e = Array.get(v, i);
                        sb.append(i == 0 ? " " : ",")
                          .append(e == null ? "null"
                                  : truncate(String.valueOf(e)));
                    }
                    if (len > n) sb.append(",...");
                    sb.append("\n");
                } else if (v instanceof Map) {
                    Map<?, ?> m = (Map<?, ?>) v;
                    sb.append(name).append("map[").append(m.size()).append("]");
                    int n = 0;
                    for (Map.Entry<?, ?> e : m.entrySet()) {
                        if (n++ >= 16) { sb.append(",..."); break; }
                        sb.append(n == 1 ? " " : ",")
                          .append(e.getKey()).append("->")
                          .append(truncate(String.valueOf(e.getValue())));
                    }
                    sb.append("\n");
                } else if (depth > 0
                        && v.getClass().getName().startsWith(
                                "com.lumiyaviewer")) {
                    sb.append(name).append(v.getClass().getSimpleName())
                      .append("\n");
                    appendFields(sb, prefix + f.getName() + ".", v, depth - 1);
                }
            }
            cls = cls.getSuperclass();
        }
    }

    private static String truncate(String s) {
        if (s == null) return "null";
        return s.length() <= MAX_FIELD_CHARS ? s
                : s.substring(0, MAX_FIELD_CHARS) + "...[truncated]";
    }

    /* Rendering-state section: convicts world-stops-rendering
     * next occurrence (spatial latches, draw-list state,
     * thread liveness). Read-only reflection, bounded. */
    public static String renderingState() {
        StringBuilder sb = new StringBuilder();
        sb.append("rendering state:\n");
        try {
            Object idx = com.lumiyaviewer.lumiya.render.spatial
                    .SpatialIndex.INSTANCE.getInstance().getObjectIndex();
            sb.append("  spatialObjectIndex=").append(idx).append("\n");
            if (idx != null) {
                for (Field f : idx.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    try {
                        f.setAccessible(true);
                        Object v = f.get(idx);
                        sb.append("  spatial.").append(f.getName())
                          .append("=");
                        if (v == null) sb.append("null");
                        else if (v instanceof java.util.concurrent.atomic.AtomicBoolean) {
                            sb.append(((java.util.concurrent.atomic.AtomicBoolean) v).get());
                        } else if (v instanceof Map) {
                            sb.append("map[").append(((Map<?, ?>) v).size()).append("]");
                        } else if (v.getClass().isArray()) {
                            sb.append("array[").append(Array.getLength(v)).append("]");
                        } else if (v instanceof Number || v instanceof Boolean
                                || v instanceof String) sb.append(v);
                        else if (v instanceof java.util.Collection) {
                            sb.append(v.getClass().getSimpleName())
                              .append("[").append(
                                ((java.util.Collection<?>) v).size())
                              .append("]");
                        } else if (v instanceof java.util.concurrent.ExecutorService) {
                            java.util.concurrent.ExecutorService es =
                                (java.util.concurrent.ExecutorService) v;
                            sb.append("executor shutdown=")
                              .append(es.isShutdown())
                              .append(" terminated=")
                              .append(es.isTerminated());
                            if (v instanceof java.util.concurrent.ThreadPoolExecutor) {
                                java.util.concurrent.ThreadPoolExecutor tp =
                                    (java.util.concurrent.ThreadPoolExecutor) v;
                                sb.append(" pool=").append(tp.getPoolSize())
                                  .append(" active=").append(tp.getActiveCount())
                                  .append(" queue=").append(tp.getQueue().size())
                                  .append(" completed=")
                                  .append(tp.getCompletedTaskCount());
                            }
                        } else {
                            sb.append(v.getClass().getSimpleName())
                              .append("@").append(
                                Integer.toHexString(
                                    System.identityHashCode(v)));
                        }
                        sb.append("\n");
                    } catch (Throwable ignored) {}
                }
            }
            if (idx != null) {
                try {
                    Field dlF = idx.getClass().getDeclaredField("objectsInFrustrum");
                    dlF.setAccessible(true);
                    Object dl = dlF.get(idx);
                    sb.append("  drawList=").append(dl).append("\n");
                    if (dl != null) {
                        for (Field f : dl.getClass().getDeclaredFields()) {
                            if (Modifier.isStatic(f.getModifiers())) continue;
                            try {
                                f.setAccessible(true);
                                Object v = f.get(dl);
                                sb.append("  drawList.").append(f.getName()).append("=");
                                if (v == null) sb.append("null");
                                else if (v instanceof java.util.Collection) sb.append("[").append(((java.util.Collection<?>) v).size()).append("]");
                                else if (v.getClass().isArray()) sb.append("array[").append(Array.getLength(v)).append("]");
                                else if (v instanceof Number || v instanceof Boolean) sb.append(v);
                                else sb.append(v.getClass().getSimpleName());
                                sb.append("\n");
                            } catch (Throwable ignored) {}
                        }
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            sb.append("  spatial: <error ").append(t).append(">\n");
        }
        try {
            Thread[] threads = new Thread[Thread.activeCount() + 16];
            int n = Thread.enumerate(threads);
            sb.append("  threads[").append(n).append("]:\n");
            for (int i = 0; i < n; i++) {
                if (threads[i] == null) continue;
                sb.append("    ").append(threads[i].getName())
                  .append(" ").append(threads[i].getState())
                  .append("\n");
            }
        } catch (Throwable t) {
            sb.append("  threads: <error ").append(t).append(">\n");
        }
        try {
            for (Map.Entry<Thread, StackTraceElement[]> e
                    : Thread.getAllStackTraces().entrySet()) {
                String name = e.getKey().getName();
                if (name.contains("material")
                        || name.contains("TextureDecompressor")) {
                    sb.append("  threadStack ").append(name)
                      .append(" ").append(e.getKey().getState())
                      .append("\n");
                    StackTraceElement[] st = e.getValue();
                    for (int i = 0; i < Math.min(st.length, 12);
                            i++) {
                        sb.append("    at ").append(st[i])
                          .append("\n");
                    }
                }
            }
        } catch (Throwable ignored) {}
        Runtime rt = Runtime.getRuntime();
        sb.append("  heap usedMB=")
          .append((rt.totalMemory() - rt.freeMemory()) / 1048576L)
          .append(" maxMB=").append(rt.maxMemory() / 1048576L)
          .append("\n");
        return sb.toString();
    }

    /* Append to the one dev-scans file; returns display path. */
    public static String appendToFile(Context ctx, String text)
            throws Exception {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        if (Build.VERSION.SDK_INT >= 29) {
            Uri uri = findExisting(ctx);
            if (uri == null) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, FILE_NAME);
                values.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
                values.put(MediaStore.Downloads.RELATIVE_PATH, RELATIVE_DIR);
                uri = ctx.getContentResolver().insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            }
            if (uri == null) throw new IllegalStateException("no uri");
            OutputStream out = ctx.getContentResolver()
                    .openOutputStream(uri, "wa");
            if (out == null) throw new IllegalStateException("no stream");
            try { out.write(bytes); } finally { out.close(); }
            return "Downloads/Lumiya/" + FILE_NAME;
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), "Lumiya");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, FILE_NAME);
        FileOutputStream out = new FileOutputStream(file, true);
        try { out.write(bytes); } finally { out.close(); }
        return file.getAbsolutePath();
    }

    private static Uri findExisting(Context ctx) {
        Cursor c = null;
        try {
            c = ctx.getContentResolver().query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    new String[]{MediaStore.Downloads._ID},
                    MediaStore.Downloads.DISPLAY_NAME + "=? AND "
                            + MediaStore.Downloads.RELATIVE_PATH + "=?",
                    new String[]{FILE_NAME, RELATIVE_DIR + "/"},
                    null);
            if (c != null && c.moveToFirst()) {
                return ContentUris.withAppendedId(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        c.getLong(0));
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) c.close();
        }
        return null;
    }
}
