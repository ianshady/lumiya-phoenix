package com.lumiyaviewer.lumiya.render.animesh;

import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ANIMESH (unified4): registry of live control avatars, one per
 * animesh linkset, keyed by the root prim's UUID — the analogue of
 * Firestorm creating an LLControlAvatar for a volume whose
 * isAnimatedObject() flag is set (LLVOVolume::createControlAvatar /
 * cleanupControlAvatar).
 *
 * A control avatar is created lazily the first time one of the
 * linkset's animated volumes is drawn (or queried), and destroyed
 * when the root object dies or its animated flag clears. Instances
 * are validated against the live root object on every lookup, so a
 * stale entry from a previous session (same UUID, new object) is
 * replaced rather than reused.
 *
 * BUILD 37 (worn animesh, reference-faithful): the unified6
 * standalone-only gate and build 36's wearer-skeleton routing are
 * both gone. Firestorm/Linden make NO attachment distinction here:
 * LLViewerObject::updateControlAvatar creates a control avatar for
 * any linkset whose root carries the ANIMATED flag and which
 * contains a rigged mesh, attached or not, and the control avatar
 * persists across attach/detach (it is destroyed only when the root
 * dies, its flag clears, or it is reparented under another prim).
 * An animesh is SELF-CONTAINED: it keeps its OWN skeleton under its
 * control avatar whether rezzed or worn, plays its OWN animation
 * stream, and the wearer contributes nothing but the attachment
 * point's world transform that anchors the control avatar's root
 * (ControlAvatar.composeModelMatrix, attached branch — the port of
 * LLControlAvatar::matchVolumeTransform). Its joint overrides fold
 * into the CONTROL skeleton (ControlAvatar.buildSkeleton), never
 * into the wearer's — the doShapeParamsUpdate folding exclusion in
 * DrawableAvatar stays for exactly that reason. Build 36's routing
 * (worn prims skinned against the wearer's skeleton in
 * DrawableAttachments) was the merge Nessa reported: an animesh's
 * skin weights resolve against the wearer's pelvis/head/limbs
 * because the prims were given the wrong skeleton, not because a
 * control avatar existed.
 */
public final class ControlAvatars {
    private static final ConcurrentHashMap<UUID, ControlAvatar> REGISTRY = new ConcurrentHashMap<>();

    /* BUILD 9.80: stale-prune sweep threshold. The registry
     * had no production clear and entries for roots that
     * died / unflagged without ever being re-queried were
     * retained (with their skeletons) for the process
     * lifetime -- monotonic growth with distinct animated
     * linksets seen in a crowd. The sweep is STALE-ONLY:
     * a live, still-flagged linkset is never evicted, so
     * pelvis placement, never-build and CAV fold semantics
     * are untouched; a crowd of genuinely live linksets
     * may exceed the threshold, by design. */
    public static final int REGISTRY_SWEEP_THRESHOLD = 64;

    /** BUILD 9.80 seam: an entry is prunable only when the
     * control avatar is dead, its root died, or the root's
     * animated flag cleared -- the same three conditions
     * forObject already treats as teardown. */
    public static boolean isStaleEntry(boolean cavDead,
            boolean rootDead, boolean rootAnimated) {
        return cavDead || rootDead || !rootAnimated;
    }

    /** BUILD 9.80 seam: sweep only once the registry is
     * large enough that stale retention matters. */
    public static boolean shouldSweepRegistry(int size) {
        return size >= REGISTRY_SWEEP_THRESHOLD;
    }

    /** BUILD 9.80: remove every stale entry (see
     * isStaleEntry), marking each removed control avatar
     * dead exactly as the lazy forObject teardown does.
     * Live flagged entries are left untouched. Returns
     * the number pruned. */
    public static int pruneStale() {
        int pruned = 0;
        for (java.util.Map.Entry<UUID, ControlAvatar> e
                : REGISTRY.entrySet()) {
            ControlAvatar cav = e.getValue();
            SLObjectInfo root = cav.getRootObject();
            if (isStaleEntry(cav.isDead(),
                    root == null || root.getIsDead(),
                    root != null && root.isAnimatedObject())
                    && REGISTRY.remove(e.getKey(), cav)) {
                cav.markDead();
                pruned++;
            }
        }
        return pruned;
    }

    private ControlAvatars() {
    }

    /**
     * Is this linkset root attached to an avatar (worn)? Live state
     * only, evaluated on the ROOT prim: its wire parentID is the
     * host avatar's local ID when attached (0 for a standalone
     * root), and its tree parent chain reaches an avatar
     * ({@link SLObjectInfo#getAttachedTo}). The cached isAttachment
     * propagation flag is deliberately NOT consulted: parentID and
     * the tree are rewritten by every object update / reparent, so
     * the answer tracks attach/detach transitions exactly.
     * BUILD 37: factual query only — no registry or draw decision
     * gates on it any more (ControlAvatar.isStandalone selects the
     * model-matrix branch; that is a different question).
     */
    public static boolean isAttachedRoot(SLObjectInfo root) {
        return root != null && (root.getParentID() != 0 || root.getAttachedTo() != null);
    }

    /**
     * Re-evaluate the registry after a reparent. Called from
     * SLObjectInfo.addChild/removeChild — the funnel every
     * attach/detach/link change passes through. BUILD 37: attach and
     * detach are NO-OPS for the registry. Firestorm keeps a
     * linkset's control avatar across attach/detach (LLControlAvatar
     * is destroyed on reparent only when the new parent is another
     * prim, never when it is an avatar), and Lumiya linkset roots
     * are roots by construction, so no reparent reachable from here
     * can invalidate an entry. Teardown happens where Firestorm's
     * other triggers live: root death and animated-flag clear, both
     * handled lazily in {@link #forObject}. The method and its call
     * sites are kept so the funnel stays the single documented place
     * where reparent meets the registry.
     */
    public static void reevaluateRoot(SLObjectInfo obj) {
        // Intentionally no action (build 37): a control avatar
        // persists across attach/detach. See the class doc.
    }

    /**
     * Returns the control avatar responsible for {@code obj}, or null
     * when obj's linkset is not an animated linkset: the LINKSET
     * ROOT must carry the animated-mesh flag, answered live from
     * the root's own flag data at ask time (Firestorm:
     * LLVOVolume::isAnimatedObject walks to the root volume).
     * BUILD 53 (change 1): membership is the linkset itself -- any
     * prim whose root is the flagged root resolves the control
     * avatar, flagged or not, exactly as Firestorm's rebuildGeom
     * resolves getControlAvatar() for every rigged volume of an
     * animated linkset. The per-volume flag test
     * ({@link ControlAvatar#managesPrim}) survives only where it
     * belongs: the animation-signal set
     * (ControlAvatar.getAnimatedVolumes).
     */
    public static ControlAvatar forObject(SLObjectInfo obj) {
        if (obj == null) {
            return null;
        }
        SLObjectInfo root = obj.getRootPrim();
        if (root == null || root.isAvatar()) {
            return null;
        }
        UUID key = root.getId();
        if (key == null) {
            return null;
        }
        // BUILD 37: no attached-root refusal. A worn linkset resolves
        // its control avatar exactly like a rezzed one (Firestorm
        // LLViewerObject::updateControlAvatar tests only the root's
        // ANIMATED flag and rigged-mesh presence, never attachment).
        if (!root.isAnimatedObject() || root.getIsDead()) {
            ControlAvatar stale = REGISTRY.remove(key);
            if (stale != null) {
                stale.markDead();
            }
            return null;
        }
        ControlAvatar cav = REGISTRY.get(key);
        if (cav != null && (cav.getRootObject() != root || cav.isDead())) {
            REGISTRY.remove(key, cav);
            cav.markDead();
            cav = null;
        }
        if (cav == null) {
            // BUILD 9.80: opportunistic stale-only sweep so
            // departed linksets do not accumulate all session.
            if (shouldSweepRegistry(REGISTRY.size())) {
                pruneStale();
            }
            ControlAvatar created = new ControlAvatar(root);
            ControlAvatar raced = REGISTRY.putIfAbsent(key, created);
            cav = raced != null ? raced : created;
            if (cav.getRootObject() != root) {
                return null;
            }
        }
        // BUILD 53 (change 1): no per-prim admission test. obj's
        // root IS this control avatar's root -- it was resolved
        // from obj above and identity-validated -- so obj belongs
        // to the linkset and resolves its control avatar.
        return cav;
    }

    /** Number of live control avatars (diagnostics/tests). */
    public static int registrySize() {
        return REGISTRY.size();
    }

    /** Drops every control avatar (tests; region/session teardown). */
    public static void clearAll() {
        for (ControlAvatar cav : REGISTRY.values()) {
            cav.markDead();
        }
        REGISTRY.clear();
    }
}
