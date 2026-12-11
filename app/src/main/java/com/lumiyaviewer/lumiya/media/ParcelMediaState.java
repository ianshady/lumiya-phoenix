package com.lumiyaviewer.lumiya.media;

import com.lumiyaviewer.lumiya.slproto.messages.ParcelMediaUpdate;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * BUILD 8.0-diag (web-media-parity-study.md, Phase 0): the
 * agent's current-parcel media state, which Phoenix used to
 * drop on the floor (the EQ ParcelData parse ignored the
 * media keys and HandleParcelMediaUpdate was a no-op).
 *
 * Two producers feed it: the event-queue ParcelProperties
 * path (SLMinimap publishes the avatar's own ParcelData --
 * the live path) and the UDP ParcelMediaUpdate handler on
 * the agent circuit (the parcel's media was changed in
 * place). Every change bumps the version and notifies
 * MediaSurfaceManager, which binds the parcel surface by
 * texture ID: any face whose diffuse ID equals the parcel
 * MediaID draws the parcel media, the same texture-ID-keyed
 * substitution as MOAP.
 */
public final class ParcelMediaState {
    public static final class Snapshot {
        public final UUID mediaID;
        public final String mediaURL;
        public final boolean autoScale;
        public final String mediaDesc;
        public final String mediaType;
        public final int width;
        public final int height;
        public final boolean loop;
        public final long version;

        Snapshot(UUID mediaID, String mediaURL, boolean autoScale, String mediaDesc,
                 String mediaType, int width, int height, boolean loop, long version) {
            this.mediaID = mediaID;
            this.mediaURL = mediaURL;
            this.autoScale = autoScale;
            this.mediaDesc = mediaDesc;
            this.mediaType = mediaType;
            this.width = width;
            this.height = height;
            this.loop = loop;
            this.version = version;
        }

        public boolean hasMedia() {
            return this.mediaID != null
                    && (this.mediaID.getMostSignificantBits() != 0
                    || this.mediaID.getLeastSignificantBits() != 0)
                    && this.mediaURL != null && !this.mediaURL.isEmpty();
        }

        /** The parcel media as an SLMediaEntry (the surface
         *  layer speaks entries throughout). Parcel media has
         *  no per-face permissions or whitelist; its autoplay
         *  is governed by MediaPolicy's parcel rule, not the
         *  MOAP flag, so autoPlay stays false here. */
        public SLMediaEntry toEntry() {
            SLMediaEntry entry = new SLMediaEntry();
            entry.currentURL = this.mediaURL;
            entry.homeURL = this.mediaURL;
            entry.autoScale = this.autoScale;
            entry.autoLoop = this.loop;
            entry.widthPixels = this.width;
            entry.heightPixels = this.height;
            entry.permsInteract = SLMediaEntry.PERM_ANYONE;
            entry.permsControl = SLMediaEntry.PERM_ANYONE;
            return entry;
        }

        boolean sameMedia(Snapshot other) {
            return other != null
                    && java.util.Objects.equals(this.mediaID, other.mediaID)
                    && java.util.Objects.equals(this.mediaURL, other.mediaURL)
                    && this.autoScale == other.autoScale
                    && this.width == other.width
                    && this.height == other.height
                    && this.loop == other.loop;
        }
    }

    private static final AtomicLong VERSION = new AtomicLong(0);
    private static volatile Snapshot current;

    private ParcelMediaState() {
    }

    public static Snapshot get() {
        return current;
    }

    public static void clear() {
        current = null;
        MediaSurfaceManager.INSTANCE.onParcelMediaChanged(null);
    }

    /** The EQ path: SLMinimap hands over the avatar's own
     *  parcel data whenever it (re)publishes the location. */
    public static void setFromParcelData(ParcelData data) {
        if (data == null) {
            return;
        }
        Snapshot next = new Snapshot(
                data.getParcelMediaID(),
                data.getParcelMediaURL(),
                data.isParcelMediaAutoScale(),
                data.getParcelMediaDesc(),
                data.getParcelMediaType(),
                data.getParcelMediaWidth(),
                data.getParcelMediaHeight(),
                data.isParcelMediaLoop(),
                VERSION.incrementAndGet());
        publish(next);
    }

    /** The UDP path: a ParcelMediaUpdate for the parcel the
     *  agent is standing in. */
    public static void applyUpdate(ParcelMediaUpdate message) {
        if (message == null || message.DataBlock_Field == null) {
            return;
        }
        ParcelMediaUpdate.DataBlock block = message.DataBlock_Field;
        ParcelMediaUpdate.DataBlockExtended ext = message.DataBlockExtended_Field;
        Snapshot next = new Snapshot(
                block.MediaID,
                wireString(block.MediaURL),
                block.MediaAutoScale != 0,
                ext != null ? wireString(ext.MediaDesc) : "",
                ext != null ? wireString(ext.MediaType) : "",
                ext != null ? ext.MediaWidth : 0,
                ext != null ? ext.MediaHeight : 0,
                ext != null && ext.MediaLoop != 0,
                VERSION.incrementAndGet());
        publish(next);
    }

    private static void publish(Snapshot next) {
        Snapshot prev = current;
        if (next.sameMedia(prev)) {
            return;
        }
        current = next;
        MediaSurfaceManager.INSTANCE.onParcelMediaChanged(next);
    }

    /** SL wire strings are NUL-terminated byte blocks. */
    static String wireString(byte[] bytes) {
        if (bytes == null) {
            return "";
        }
        int length = bytes.length;
        while (length > 0 && bytes[length - 1] == 0) {
            length--;
        }
        return new String(bytes, 0, length, StandardCharsets.UTF_8);
    }
}
