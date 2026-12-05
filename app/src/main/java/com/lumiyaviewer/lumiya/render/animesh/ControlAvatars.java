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
 * UNIFIED6 (worn-animesh inertness): the machinery engages ONLY for
 * standalone linksets. A linkset whose root is attached to an avatar
 * gets NO control avatar, ever: {@link #forObject} refuses (and tears
 * down any pre-existing entry), the ObjectAnimation routing drops
 * its messages (SLParcelInfo), and a live control avatar whose root
 * becomes attached kills itself at its next animation/draw step
 * (ControlAvatar). In unified4 the attached case was excluded only
 * by gate ordering at the single DrawableObject.Draw call site,
 * while this registry happily created and maintained a control
 * avatar for a worn linkset — live machinery pointed at the wearer's
 * attachments, one transitional call away from skinning them against
 * the control skeleton at the host's body. The gate now lives in the
 * machinery itself, not at the call sites. Together with the
 * DrawableAvatar / DrawableAttachments gates of the same build,
 * a worn animesh linkset is fully inert: no control avatar, no
 * ObjectAnimation consumption, no joint-translation folding into
 * the host skeleton, no host-skeleton rigged draw. (The regression
 * audit convicted build 31's own worn route — host skinning plus
 * doShapeParamsUpdate override folding — as the merge mechanism;
 * literal build-31 behaviour is NOT the goal. Standalone animesh
 * is untouched.)
 */
public final class ControlAvatars {
    private static final ConcurrentHashMap<UUID, ControlAvatar> REGISTRY = new ConcurrentHashMap<>();

    private ControlAvatars() {
    }

    /**
     * UNIFIED6: is this linkset root attached to an avatar (worn)?
     * Live state only, evaluated on the ROOT prim: its wire parentID
     * is the host avatar's local ID when attached (0 for a standalone
     * root), and its tree parent chain reaches an avatar
     * ({@link SLObjectInfo#getAttachedTo}). The cached isAttachment
     * propagation flag is deliberately NOT consulted: parentID and
     * the tree are rewritten by every object update / reparent, so
     * the answer tracks attach/detach transitions exactly.
     */
    public static boolean isAttachedRoot(SLObjectInfo root) {
        return root != null && (root.getParentID() != 0 || root.getAttachedTo() != null);
    }

    /**
     * UNIFIED6: re-evaluate the registry after a reparent. Called
     * from SLObjectInfo.addChild/removeChild — the funnel every
     * attach/detach/link change passes through. If the moved
     * subtree's root now belongs to an attached linkset, its control
     * avatar (if any) is torn down. Becoming standalone needs no
     * action: creation is lazy, so a detached linkset re-engages on
     * its next draw/query, exactly as a freshly rezzed one does.
     * Cheap on the miss path (one map lookup), so it is safe to call
     * for every reparent in the scene.
     */
    public static void reevaluateRoot(SLObjectInfo obj) {
        if (obj == null) {
            return;
        }
        SLObjectInfo root = obj.getRootPrim();
        if (root == null || root.isAvatar()) {
            return;
        }
        UUID key = root.getId();
        if (key == null) {
            return;
        }
        ControlAvatar cav = REGISTRY.get(key);
        if (cav != null && isAttachedRoot(root)) {
            REGISTRY.remove(key, cav);
            cav.markDead();
        }
    }

    /**
     * Returns the control avatar responsible for {@code obj}, or null
     * when obj is not an animated volume of an animesh linkset: the
     * root must carry the animated-mesh flag (Firestorm:
     * LLVOVolume::isAnimatedObject on the root volume), and obj must
     * belong to the control avatar per
     * {@link ControlAvatar#managesPrim} (root always; children only
     * when flagged themselves).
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
        if (isAttachedRoot(root)) {
            // UNIFIED6: worn linkset — no control avatar, and any
            // entry created while the linkset was standalone dies
            // here at the latest (the reparent hook normally beats
            // this lookup to it).
            ControlAvatar worn = REGISTRY.remove(key);
            if (worn != null) {
                worn.markDead();
            }
            return null;
        }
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
            ControlAvatar created = new ControlAvatar(root);
            ControlAvatar raced = REGISTRY.putIfAbsent(key, created);
            cav = raced != null ? raced : created;
            if (cav.getRootObject() != root) {
                return null;
            }
        }
        if (!cav.managesPrim(obj)) {
            return null;
        }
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
