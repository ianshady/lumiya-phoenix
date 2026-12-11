package com.lumiyaviewer.lumiya.slproto.prims;

import java.util.UUID;

/**
 * BUILD 8.0-diag (web-media-parity-study.md, Phase 0/1): the
 * per-face media record that carries a face's media entry
 * past application to the draw, the media twin of
 * FaceMaterial. A PrimDrawParams carries one of these per TE
 * face (sparse: null where the face has no media), built by
 * SLObjectInfo's media application pass once the ObjectMedia
 * response for the object has landed.
 *
 * mediaTextureID is the face's diffuse texture ID: in the
 * reference the media texture's identity IS that ID (the
 * volume binds the media impl by the face's texture ID, and
 * parcel media binds by the parcel MediaID the same way), so
 * the draw substitutes the live media surface's dynamic
 * texture for every face whose diffuse ID matches, exactly
 * like the reference's texture-ID-keyed substitution.
 */
public final class FaceMedia {
    public final SLMediaEntry entry;
    public final UUID mediaTextureID;

    public FaceMedia(SLMediaEntry entry, UUID mediaTextureID) {
        this.entry = entry;
        this.mediaTextureID = mediaTextureID;
    }
}
