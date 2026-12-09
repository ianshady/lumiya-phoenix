import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.UUID;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAttachments;
import com.lumiyaviewer.lumiya.render.drawable.DrawablePrim;
import com.lumiyaviewer.lumiya.slproto.messages.ImprovedTerseObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdateCompressed;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;

/**
 * BUILD 45 rig proof: the animated-object classification that routes
 * worn linksets to a control avatar is a property of the object's
 * PARSED update data, recorded at parse time -- stable across every
 * later params replacement and attachments rebuild.
 *
 * Background (club capture, 2026-12-05): a wearer-rigged 47-prim
 * pelvis linkset, in a scene with NO animesh at all, classified
 * cav=1 on every prim at both landings and split 23/24 at the
 * detach rebuild. Pre-45, SLObjectInfo.isAnimatedObject() re-read
 * the CURRENT pooled PrimDrawParams on every check; those params
 * are replaced wholesale by the full-update, compressed-update and
 * GLTF-poke paths, so the classification was a function of
 * params-replacement timing. Build 45 records the flag in
 * ApplyObjectUpdate (both paths) at parse time and reads only the
 * recorded field.
 *
 *  (a) Full-update parse records the flag; the classification then
 *      survives a foreign params install (the pre-45 failure mode),
 *      a GLTF material poke, and a terse update; it changes ONLY
 *      when the object's own data is re-parsed with a new flag.
 *  (b) Compressed-update parse records the flag the same way.
 *  (c) Linkset routing: a non-flagged rigged linkset NEVER routes
 *      to a control avatar across repeated parses and repeated
 *      DrawableAttachments rebuilds; a flagged linkset routes to
 *      the same control avatar throughout.
 *  (e) BUILD 46 flag persistence: a block-ABSENT update (full or
 *      compressed) leaves the recorded flag untouched; only a parse
 *      that carried the extended-mesh block records.
 *  (f) BUILD 46 flip routing: a recorded-flag flip on a worn object
 *      bumps the host avatar's riggedMeshesVersion and posts its
 *      updateAttachments().
 *  (d) Fallback predicate: a genuinely flagged linkset's control
 *      avatar exists (routing intact) but reports
 *      isSkeletonBuilt() == false until its skeleton lands -- the
 *      exact predicate DrawableAttachments.Draw uses to send such
 *      a prim through the wearer-skeleton passes for that frame
 *      instead of the rigid anchor draw.
 *      BUILD 53: the fallback (build 51) and the wait state it
 *      keyed on (this build) are both gone; leg (d) now asserts
 *      the control avatar's existence and the built predicate's
 *      contract. The skeleton-at-creation assertion itself is
 *      SkeletonAtCreationTest's, on the shape board.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class AnimatedClassificationStabilityTest {

    @After
    public void tearDown() {
        ControlAvatars.clearAll();
    }

    // ---------------- fixtures ----------------

    static SLTextureEntry textureEntry() {
        MutableSLTextureEntryFace m = new MutableSLTextureEntryFace(-1);
        m.setRGBA(0);
        m.setTextureID(UUID.randomUUID());
        m.setRepeatU(1.0f);
        m.setRepeatV(1.0f);
        SLTextureEntryFace f = SLTextureEntryFace.create(m);
        SLTextureEntryFace[] faces = new SLTextureEntryFace[32];
        for (int i = 0; i < 8; i++) {
            faces[i] = f;
        }
        return SLTextureEntry.create(f, faces);
    }

    /** Extra-params blob: one extended-mesh block (type 112). */
    static byte[] extraParamsBlob(int flags) {
        ByteBuffer blob = ByteBuffer.allocate(1 + 2 + 4 + 4);
        blob.order(ByteOrder.LITTLE_ENDIAN);
        blob.put((byte) 1);
        blob.putShort((short) 112);
        blob.putInt(4);
        blob.putInt(flags);
        return blob.array();
    }

    static ObjectUpdate.ObjectData fullUpdate(UUID uuid, int localID, int parentID, int flags) {
        ObjectUpdate.ObjectData d = new ObjectUpdate.ObjectData();
        d.ID = localID;
        d.FullID = uuid;
        d.ParentID = parentID;
        d.UpdateFlags = 0;
        d.State = 0;
        d.Scale = new LLVector3(1.0f, 1.0f, 1.0f);
        d.Text = new byte[0];
        d.TextColor = new byte[4];
        d.NameValue = new byte[0];
        d.ExtraParams = extraParamsBlob(flags);
        d.ObjectData = new byte[60];
        d.TextureEntry = textureEntry().packByteArray();
        return d;
    }

    /**
     * Compressed-update Data blob, laid out exactly as the JVM path
     * of ApplyObjectUpdate(ObjectUpdateCompressed) parses it:
     * uuid (BE), localID (LE), state byte 9, attach byte, 6 skipped,
     * velocity/position/quaternion float vecs, flags int 0 (no
     * conditional blocks), owner uuid (BE), extra-params section
     * (count + the 0x70 block), 23 bytes of packed path/profile
     * data, then the texture entry (LE length + bytes).
     */
    static byte[] compressedBlob(UUID uuid, int localID, int flags) {
        byte[] te = textureEntry().packByteArray();
        ByteBuffer b = ByteBuffer.allocate(16 + 4 + 1 + 1 + 6 + 12 + 12 + 12 + 4 + 16
                + 1 + 2 + 4 + 4 + 23 + 4 + te.length);
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(uuid.getMostSignificantBits());
        b.putLong(uuid.getLeastSignificantBits());
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(localID);
        b.put((byte) 9);
        b.put((byte) 0);
        b.position(b.position() + 6);
        b.position(b.position() + 36); // velocity + position + rotation, zeros
        b.putInt(0); // update flags word: no conditional blocks
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(0L);
        b.putLong(0L); // owner: zero uuid
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.put((byte) 1); // one extra-params block
        b.putShort((short) 112);
        b.putInt(4);
        b.putInt(flags);
        b.position(b.position() + 23); // packed path (16) + profile (7), zeros
        b.putInt(te.length);
        b.put(te);
        return b.array();
    }

    static ObjectUpdateCompressed.ObjectData compressedUpdate(UUID uuid, int localID, int flags) {
        ObjectUpdateCompressed.ObjectData d = new ObjectUpdateCompressed.ObjectData();
        d.Data = compressedBlob(uuid, localID, flags);
        d.UpdateFlags = 0;
        return d;
    }

    /** BUILD 46: full update whose extra params carry NO
     *  extended-mesh block at all (here: no extra params). */
    static ObjectUpdate.ObjectData fullUpdateNoExtraParams(UUID uuid, int localID, int parentID) {
        ObjectUpdate.ObjectData d = fullUpdate(uuid, localID, parentID, 0);
        d.ExtraParams = null;
        return d;
    }

    /** BUILD 46: full update whose extra params are present but
     *  contain zero blocks -- the block is absent, not zero-flagged. */
    static ObjectUpdate.ObjectData fullUpdateEmptyExtraParams(UUID uuid, int localID, int parentID) {
        ObjectUpdate.ObjectData d = fullUpdate(uuid, localID, parentID, 0);
        d.ExtraParams = new byte[]{0};
        return d;
    }

    /** BUILD 46: compressed blob whose extra-params section is a
     *  zero block count -- again, block absent rather than 0. */
    static byte[] compressedBlobNoBlocks(UUID uuid, int localID) {
        byte[] te = textureEntry().packByteArray();
        ByteBuffer b = ByteBuffer.allocate(16 + 4 + 1 + 1 + 6 + 12 + 12 + 12 + 4 + 16
                + 1 + 23 + 4 + te.length);
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(uuid.getMostSignificantBits());
        b.putLong(uuid.getLeastSignificantBits());
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(localID);
        b.put((byte) 9);
        b.put((byte) 0);
        b.position(b.position() + 6);
        b.position(b.position() + 36);
        b.putInt(0);
        b.order(ByteOrder.BIG_ENDIAN);
        b.putLong(0L);
        b.putLong(0L);
        b.order(ByteOrder.LITTLE_ENDIAN);
        b.put((byte) 0); // zero extra-params blocks
        b.position(b.position() + 23);
        b.putInt(te.length);
        b.put(te);
        return b.array();
    }

    static ObjectUpdateCompressed.ObjectData compressedUpdateNoBlocks(UUID uuid, int localID) {
        ObjectUpdateCompressed.ObjectData d = new ObjectUpdateCompressed.ObjectData();
        d.Data = compressedBlobNoBlocks(uuid, localID);
        d.UpdateFlags = 0;
        return d;
    }

    static ImprovedTerseObjectUpdate.ObjectData terseUpdate() {
        ImprovedTerseObjectUpdate.ObjectData d = new ImprovedTerseObjectUpdate.ObjectData();
        d.Data = new byte[64];
        byte[] te = textureEntry().packByteArray();
        byte[] entry = new byte[4 + te.length];
        System.arraycopy(te, 0, entry, 4, te.length);
        d.TextureEntry = entry;
        return d;
    }

    static void setUuid(SLObjectInfo obj, UUID uuid) throws Exception {
        Field f = SLObjectInfo.class.getDeclaredField("uuid");
        f.setAccessible(true);
        f.set(obj, uuid);
    }

    /** Directly install draw params, bypassing any parse -- the
     *  pre-45 classification read whatever happened to be here. */
    static void installParams(SLObjectInfo obj, int flags) throws Exception {
        PrimVolumeParams v = new PrimVolumeParams();
        v.ExtendedMeshFlags = flags;
        Field f = SLObjectInfo.class.getDeclaredField("primDrawParams");
        f.setAccessible(true);
        f.set(obj, new PrimDrawParams(v, textureEntry()));
    }

    static SLObjectAvatarInfo avatarFixture(int localID) throws Exception {
        UUID avatarUUID = UUID.randomUUID();
        SLObjectAvatarInfo avatar = new SLObjectAvatarInfo(avatarUUID, UUID.randomUUID(), false);
        setUuid(avatar, avatarUUID);
        avatar.setLocalID(localID);
        return avatar;
    }

    static sun.misc.Unsafe unsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }

    static void setField(Object target, Class<?> cls, String name, Object value) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    static DrawableObject riggedDrawable(SLObjectInfo objInfo) throws Exception {
        sun.misc.Unsafe u = unsafe();
        DrawablePrim prim = (DrawablePrim) u.allocateInstance(DrawablePrim.class);
        setField(prim, DrawablePrim.class, "isRiggedMesh", Boolean.TRUE);
        DrawableObject drawable = (DrawableObject) u.allocateInstance(DrawableObject.class);
        setField(drawable, DrawableObject.class, "objInfo", objInfo);
        setField(drawable, DrawableObject.class, "drawablePrim", prim);
        return drawable;
    }

    static boolean isWornAnimesh(DrawableObject drawable) throws Exception {
        Method m = DrawableAttachments.class.getDeclaredMethod("isWornAnimesh", DrawableObject.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(null, drawable);
    }

    static ControlAvatar controlAvatarFor(DrawableObject drawable) throws Exception {
        Method m = DrawableAttachments.class.getDeclaredMethod("controlAvatarFor", DrawableObject.class);
        m.setAccessible(true);
        return (ControlAvatar) m.invoke(null, drawable);
    }

    @SuppressWarnings("unchecked")
    static List<DrawableObject> riggedList(DrawableAttachments attachments) throws Exception {
        Field f = DrawableAttachments.class.getDeclaredField("rigged");
        f.setAccessible(true);
        return (List<DrawableObject>) f.get(attachments);
    }

    // ---------------- (a) full-update provenance + stability ----------------

    @Test
    public void fullUpdateRecordsFlagAndClassificationIsStable() throws Exception {
        UUID uuid = UUID.randomUUID();
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        obj.ApplyObjectUpdate(fullUpdate(uuid, 7101, 0, 0));
        assertFalse("unflagged parse: not an animated object", obj.isAnimatedObject());

        // The pre-45 failure mode: a params object carrying the
        // ANIMATED bit gets installed WITHOUT a parse of this
        // object's data (pooled-params replacement timing). The
        // classification must not move.
        installParams(obj, 1);
        assertFalse("foreign params install must not reclassify", obj.isAnimatedObject());

        // The GLTF material poke replaces primDrawParams from the
        // raw params; it carries no flag information and must not
        // move the classification either.
        obj.onGLTFMaterialChanged();
        assertFalse("GLTF poke must not reclassify", obj.isAnimatedObject());

        // A terse update installs fresh params (same volume params,
        // new textures); it carries no volume data and must not
        // move the classification.
        obj.ApplyTerseObjectUpdate(terseUpdate());
        assertFalse("terse update must not reclassify", obj.isAnimatedObject());

        // Rebuild-equivalent: another full parse of the SAME data.
        obj.ApplyObjectUpdate(fullUpdate(uuid, 7101, 0, 0));
        assertFalse("re-parse of same data: still unflagged", obj.isAnimatedObject());

        // A genuine flag change arrives only as a re-parse of the
        // object's own data carrying the bit -- and then it takes
        // effect, and is itself stable against params churn.
        obj.ApplyObjectUpdate(fullUpdate(uuid, 7101, 0, 1));
        assertTrue("re-parse with the ANIMATED bit: animated object", obj.isAnimatedObject());
        installParams(obj, 0);
        assertTrue("foreign unflagged params must not clear a parsed flag", obj.isAnimatedObject());
        obj.ApplyTerseObjectUpdate(terseUpdate());
        assertTrue("terse update must not clear a parsed flag", obj.isAnimatedObject());
        obj.ApplyObjectUpdate(fullUpdate(uuid, 7101, 0, 0));
        assertFalse("re-parse without the bit clears the flag", obj.isAnimatedObject());
        System.out.println("BUILD45 (a) full-update provenance + stability OK");
    }

    // ---------------- (b) compressed-update provenance ----------------

    @Test
    public void compressedUpdateRecordsFlag() throws Exception {
        UUID uuid = UUID.randomUUID();
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        setUuid(obj, uuid);
        obj.ApplyObjectUpdate(compressedUpdate(uuid, 7102, 1));
        assertTrue("compressed parse with the bit: animated object", obj.isAnimatedObject());
        installParams(obj, 0);
        assertTrue("foreign params must not clear a compressed-parsed flag", obj.isAnimatedObject());
        obj.ApplyObjectUpdate(compressedUpdate(uuid, 7102, 0));
        assertFalse("compressed re-parse without the bit clears the flag", obj.isAnimatedObject());

        SLObjectPrimInfo plain = new SLObjectPrimInfo();
        UUID uuid2 = UUID.randomUUID();
        setUuid(plain, uuid2);
        plain.ApplyObjectUpdate(compressedUpdate(uuid2, 7103, 0));
        assertFalse("compressed parse without the bit: not animated", plain.isAnimatedObject());
        System.out.println("BUILD45 (b) compressed-update provenance OK");
    }

    // ---------------- (c) linkset routing stability ----------------

    @Test
    public void linksetRoutingStableAcrossRebuilds() throws Exception {
        SLObjectAvatarInfo avatar = avatarFixture(9001);
        UUID rootUUID = UUID.randomUUID();
        UUID childUUID = UUID.randomUUID();
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        SLObjectPrimInfo child = new SLObjectPrimInfo();
        root.ApplyObjectUpdate(fullUpdate(rootUUID, 7201, 9001, 0));
        child.ApplyObjectUpdate(fullUpdate(childUUID, 7202, 7201, 0));
        root.setIsAttachmentAll(true);
        child.setIsAttachmentAll(true);
        avatar.addChild(root);
        root.addChild(child);

        // Three simulated rebuild rounds: every object re-parsed
        // from the same wire data, attachments collection rebuilt
        // from scratch each time. The classification and routing
        // must be identical in every round -- this is the club
        // capture's detach/re-attach sequence, which pre-45 split
        // 23/24 for the same linkset.
        for (int round = 0; round < 3; round++) {
            root.ApplyObjectUpdate(fullUpdate(rootUUID, 7201, 9001, 0));
            child.ApplyObjectUpdate(fullUpdate(childUUID, 7202, 7201, 0));
            DrawableObject rootDrawable = riggedDrawable(root);
            DrawableObject childDrawable = riggedDrawable(child);
            assertFalse("round " + round + ": root not worn animesh", isWornAnimesh(rootDrawable));
            assertFalse("round " + round + ": child not worn animesh", isWornAnimesh(childDrawable));
            assertNull("round " + round + ": root stays on the wearer path",
                    controlAvatarFor(rootDrawable));
            assertNull("round " + round + ": child stays on the wearer path",
                    controlAvatarFor(childDrawable));
            Multimap<Integer, DrawableObject> byPoint = ArrayListMultimap.create();
            byPoint.put(Integer.valueOf(10), rootDrawable);
            byPoint.put(Integer.valueOf(10), childDrawable);
            DrawableAttachments attachments = new DrawableAttachments(byPoint);
            assertEquals("round " + round + ": both prims collected rigged",
                    2, riggedList(attachments).size());
            // The copy-constructor rebuild (the updateAttachments
            // path) must preserve the same census.
            DrawableAttachments rebuilt = new DrawableAttachments(attachments);
            assertEquals("round " + round + ": copy rebuild keeps both prims",
                    2, riggedList(rebuilt).size());
            assertNull("round " + round + ": routing unchanged after copy rebuild",
                    controlAvatarFor(childDrawable));
        }

        // A genuinely flagged linkset routes to its control avatar,
        // the same instance for root and child, across the same
        // rebuild churn.
        UUID aRootUUID = UUID.randomUUID();
        UUID aChildUUID = UUID.randomUUID();
        SLObjectPrimInfo aRoot = new SLObjectPrimInfo();
        SLObjectPrimInfo aChild = new SLObjectPrimInfo();
        aRoot.ApplyObjectUpdate(fullUpdate(aRootUUID, 7301, 9001, 1));
        aChild.ApplyObjectUpdate(fullUpdate(aChildUUID, 7302, 7301, 1));
        aRoot.setIsAttachmentAll(true);
        aChild.setIsAttachmentAll(true);
        avatar.addChild(aRoot);
        aRoot.addChild(aChild);
        ControlAvatar cav = controlAvatarFor(riggedDrawable(aRoot));
        assertNotNull("flagged root routes to a control avatar", cav);
        for (int round = 0; round < 3; round++) {
            aRoot.ApplyObjectUpdate(fullUpdate(aRootUUID, 7301, 9001, 1));
            aChild.ApplyObjectUpdate(fullUpdate(aChildUUID, 7302, 7301, 1));
            assertSame("round " + round + ": root keeps its control avatar",
                    cav, controlAvatarFor(riggedDrawable(aRoot)));
            assertSame("round " + round + ": child resolves the same control avatar",
                    cav, controlAvatarFor(riggedDrawable(aChild)));
            assertTrue("round " + round + ": child still classified worn animesh",
                    isWornAnimesh(riggedDrawable(aChild)));
        }
        System.out.println("BUILD45 (c) linkset routing stability OK");
    }

    // ---------------- (e) BUILD 46 flag persistence ----------------
    // An update whose parse did NOT carry the extended-mesh block
    // must not touch the recorded flag. Build 45 recorded
    // unconditionally, so an LEP-absent full or compressed update
    // read "no block" as flags 0 and cleared a recorded true --
    // Firestorm's flag is persistent volume state that changes only
    // on a parameter transition (build45-animesh-regression-
    // audit.md SS2.3.1). A genuine block carrying 0 still records
    // false (legs (a)/(b) cover it; re-asserted here).
    @Test
    public void flagSurvivesBlockAbsentUpdates() throws Exception {
        UUID uuid = UUID.randomUUID();
        SLObjectPrimInfo obj = new SLObjectPrimInfo();
        obj.ApplyObjectUpdate(fullUpdate(uuid, 4242, 0, 1));
        assertTrue("flagged parse records true", obj.isAnimatedObject());

        obj.ApplyObjectUpdate(fullUpdateNoExtraParams(uuid, 4242, 0));
        assertTrue("full update with no extra params must not clear the flag",
                obj.isAnimatedObject());

        obj.ApplyObjectUpdate(fullUpdateEmptyExtraParams(uuid, 4242, 0));
        assertTrue("full update with empty extra params must not clear the flag",
                obj.isAnimatedObject());

        obj.ApplyObjectUpdate(compressedUpdateNoBlocks(uuid, 4242));
        assertTrue("compressed update with no extra-params blocks must not clear the flag",
                obj.isAnimatedObject());

        obj.ApplyObjectUpdate(fullUpdate(uuid, 4242, 0, 0));
        assertFalse("a genuine block carrying 0 still records false",
                obj.isAnimatedObject());

        obj.ApplyObjectUpdate(compressedUpdateNoBlocks(uuid, 4242));
        assertFalse("a block-absent update must not SET the flag either",
                obj.isAnimatedObject());
        System.out.println("BUILD46 (e) flag persistence OK");
    }

    // ---------------- (f) BUILD 46 worn flip routing ----------------
    // A recorded-flag flip on a WORN object re-runs the host
    // avatar's attachment fold: the flip bumps the host's
    // riggedMeshesVersion (the fold epoch doShapeParamsUpdate is
    // gated on) and posts its updateAttachments(). Build 45 had no
    // notification at all, so a late false->true flip left the
    // animesh folded into the wearer skeleton
    // (build45-animesh-regression-audit.md SS2.3.2). The host is an
    // Unsafe DrawableAvatar wired through the production
    // SpatialIndex lookup, exactly as
    // SLObjectInfo.onAnimatedObjectFlagFlipped resolves it.
    @Test
    public void wornFlagFlipBumpsHostFoldEpoch() throws Exception {
        sun.misc.Unsafe u = unsafe();
        SLObjectAvatarInfo avatar = avatarFixture(9101);

        final java.util.concurrent.atomic.AtomicInteger postings =
                new java.util.concurrent.atomic.AtomicInteger(0);
        Class<?> hostClass = Class.forName(
                "com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar");
        Object host = u.allocateInstance(hostClass);
        setField(host, hostClass, "riggedMeshesVersion",
                new java.util.concurrent.atomic.AtomicInteger(0));
        setField(host, hostClass, "updateAttachmentsRunnable",
                (Runnable) () -> postings.incrementAndGet());

        // Worn root, parsed unflagged and attached BEFORE the host
        // index exists (the attach-time updateAttachments resolves
        // to nothing, as in AnimeshControlAvatarTest (l)).
        UUID rootUuid = UUID.randomUUID();
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        root.ApplyObjectUpdate(fullUpdate(rootUuid, 9102, 9101, 0));
        root.setIsAttachmentAll(true);
        avatar.addChild(root);
        assertFalse(root.isAnimatedObject());

        Object holder = installParseSafeHostIndex(avatar, host);
        try {
            java.lang.reflect.Field versionField =
                    hostClass.getDeclaredField("riggedMeshesVersion");
            versionField.setAccessible(true);
            java.util.concurrent.atomic.AtomicInteger version =
                    (java.util.concurrent.atomic.AtomicInteger) versionField.get(host);
            assertEquals(0, version.get());
            assertEquals(0, postings.get());

            root.ApplyObjectUpdate(fullUpdate(rootUuid, 9102, 9101, 1));
            assertTrue(root.isAnimatedObject());
            assertEquals("false->true flip bumps the host fold epoch", 1, version.get());
            long deadline = System.currentTimeMillis() + 10000;
            while (postings.get() < 1 && System.currentTimeMillis() < deadline) {
                Thread.sleep(25);
            }
            assertTrue("flip posts the host attachments update", postings.get() >= 1);

            root.ApplyObjectUpdate(fullUpdate(rootUuid, 9102, 9101, 1));
            assertEquals("no flip, no bump", 1, version.get());

            root.ApplyObjectUpdate(fullUpdate(rootUuid, 9102, 9101, 0));
            assertFalse(root.isAnimatedObject());
            assertEquals("true->false flip bumps the host fold epoch", 2, version.get());
        } finally {
            com.lumiyaviewer.lumiya.render.spatial.SpatialIndex.INSTANCE
                    .getInstance().DisableObjectIndex(holder);
        }
        System.out.println("BUILD46 (f) worn flip routing OK");
    }

    /** The (l)-style host index, hardened so a full ApplyObjectUpdate
     *  can run with it installed: SpatialObjectIndex.updateObject
     *  synchronizes on objectUpdateRemoveLock and adds to
     *  objectsToUpdate, both null on an Unsafe instance. */
    static Object installParseSafeHostIndex(SLObjectAvatarInfo avatar, Object host)
            throws Exception {
        sun.misc.Unsafe u = unsafe();
        Class<?> hostClass = Class.forName(
                "com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar");
        @SuppressWarnings("unchecked")
        com.google.common.cache.LoadingCache<SLObjectAvatarInfo, Object> cache =
                com.google.common.cache.CacheBuilder.newBuilder()
                        .build(new com.google.common.cache.CacheLoader<SLObjectAvatarInfo, Object>() {
                            @Override
                            public Object load(SLObjectAvatarInfo key) {
                                throw new UnsupportedOperationException("fixture cache");
                            }
                        });
        cache.put(avatar, host);
        com.lumiyaviewer.lumiya.render.DrawableStore store =
                (com.lumiyaviewer.lumiya.render.DrawableStore) u.allocateInstance(
                        com.lumiyaviewer.lumiya.render.DrawableStore.class);
        setField(store, com.lumiyaviewer.lumiya.render.DrawableStore.class,
                "drawableAvatarCache", cache);
        com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex index =
                (com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex) u.allocateInstance(
                        com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex.class);
        setField(index, com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex.class,
                "drawableStore", store);
        setField(index, com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex.class,
                "objectUpdateRemoveLock", new Object());
        setField(index, com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex.class,
                "objectsToUpdate", new java.util.HashSet<>());
        setField(index, com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex.class,
                "objectsToRemove", new java.util.HashSet<>());
        Object holder = new Object();
        com.lumiyaviewer.lumiya.render.spatial.SpatialIndex.INSTANCE
                .getInstance().EnableObjectIndex(index, holder);
        return holder;
    }

    // ---------------- (d) control avatar + built predicate ----------------

    @Test
    public void controlAvatarExistsForFlaggedRoot() throws Exception {
        SLObjectPrimInfo root = new SLObjectPrimInfo();
        root.ApplyObjectUpdate(fullUpdate(UUID.randomUUID(), 7401, 0, 1));
        ControlAvatar cav = ControlAvatars.forObject(root);
        assertNotNull("genuinely flagged root still gets its control avatar", cav);
        // BUILD 53 adaptation: build 45's leg (d) asserted the
        // isSkeletonBuilt() == false wait state that
        // DrawableAttachments.Draw consulted for its wearer-skeleton
        // fallback. Build 51 removed the fallback and build 53
        // removes the wait state itself -- the skeleton exists at
        // creation. Asserting that here needs a real AvatarSkeleton,
        // which this asset-less standard rig cannot construct (the
        // known baseline limitation), so the at-creation assertion
        // lives in SkeletonAtCreationTest on the shape board. What
        // is provable in every environment is the predicate's
        // contract: it agrees with getSkeleton() != null.
        assertEquals("built predicate agrees with skeleton presence",
                cav.getSkeleton() != null, cav.isSkeletonBuilt());
        System.out.println("BUILD53 (d) control avatar + built-predicate contract OK");
    }
}
