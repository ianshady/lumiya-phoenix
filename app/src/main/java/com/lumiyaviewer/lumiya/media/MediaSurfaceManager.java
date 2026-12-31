package com.lumiyaviewer.lumiya.media;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.glres.GLResourceManager;
import com.lumiyaviewer.lumiya.render.glres.textures.GLMediaTexture;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.events.SLDisconnectEvent;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaDataClient;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * BUILD 8.0-diag (web-media-parity-study.md, Phase 1): the
 * media surface registry and the texture substitution seam.
 *
 * Bindings are keyed by TEXTURE ID for surface storage:
 * SLObjectInfo registers (object, face) -> texture
 * ID + entry for every face carrying a FaceMedia record,
 * and ParcelMediaState registers the parcel MediaID the
 * same way. BUILD 9.203 (scan123): substitution is NOT
 * by texture ID alone. Firestorm binds MOAP media to
 * the specific face (mMediaImplList[face],
 * addMediaToFace(face)); Phoenix painted every holder
 * sharing the screen's texture, so a screen using the
 * common blank texture turned worn hands/attachments/
 * makeup black like a media page, material maps
 * included. Now DrawableFaceTexture.GLDraw asks here
 * with the holder's role: an intended MOAP face
 * (FaceMedia record on that TE face) substitutes; a
 * parcel screen substitutes only on a non-worn diffuse
 * face showing the parcel MediaID; material maps and
 * unrelated/worn faces never substitute. If allowed
 * and a live surface has a frame, its GLMediaTexture
 * is bound instead of the static texture. Before a surface
 * starts, after it stops, when it is blocked (DRM/black
 * capture) and whenever the master toggle is off, the
 * answer is no and the face draws its static placeholder --
 * the study's pre-start/error state.
 *
 * The master toggle (Nessa's addendum) gates at the
 * surface-start seam (MediaPolicy.mayStartSurface) and is
 * enforced live: the manager subscribes to
 * GlobalOptionsChangedEvent, and a switch-off stops and
 * destroys every live surface immediately.
 *
 * Caps (study SS4.4, device-tunable): at most
 * MediaPolicy.MAX_LIVE_SURFACES live surfaces, evicting the
 * farthest when a nearer face wants one; surface size from
 * MediaPolicy.surfaceSize under the texture tier. Audio:
 * only the nearest playing surface is unmuted.
 */
public final class MediaSurfaceManager {
    public static final MediaSurfaceManager INSTANCE = new MediaSurfaceManager();

    /** Surface creation seam: production builds
     *  WebViewMediaSurface; the rig builds stubs. */
    public interface SurfaceFactory {
        MediaSurface create(UUID textureID, SLMediaEntry entry, int width, int height,
                            boolean parcel);
    }

    static final class Binding {
        final UUID textureID;
        volatile UUID objectID;
        volatile int face = -1;
        volatile SLMediaEntry entry;
        volatile boolean parcel;
        volatile boolean startRequested;
        volatile float lastDistance = Float.MAX_VALUE;
        volatile long lastDrawMs = 0;
        // Phase 2: the last tap point in surface pixels (the
        // scroll gesture's anchor).
        volatile int lastTapX = -1;
        volatile int lastTapY = -1;
        WeakReference<SLObjectInfo> objectRef;

        Binding(UUID textureID) {
            this.textureID = textureID;
        }
    }

    private volatile Context appContext;
    private volatile UserManager userManager;
    private volatile SurfaceFactory factoryOverride;
    private volatile boolean subscribed;

    private final ConcurrentHashMap<UUID, Binding> bindings = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, UUID> faceKeys = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, MediaSurface> surfaces = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, GLMediaTexture> glTextures = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, GLResourceManager> glTextureOwners =
            new ConcurrentHashMap<>();
    private final Object startLock = new Object();
    private volatile UUID parcelTextureID;
    private volatile UUID focusedTextureID;
    private volatile long lastAudioFocusMs = 0;

    /** UI callback for media focus changes (the controls
     *  overlay). Set by WorldViewActivity; null in the rig
     *  unless a test installs one. */
    public interface MediaFocusListener {
        void onMediaFocusChanged();
    }

    private volatile MediaFocusListener focusListener;

    public void setMediaFocusListener(MediaFocusListener listener) {
        this.focusListener = listener;
    }

    /** The activity offers its view root as the IME host so
     *  focused surfaces' WebViews are window-attached. */
    public void setFocusHost(android.view.ViewGroup host) {
        WebViewMediaSurface.setImeHost(host);
    }

    private MediaSurfaceManager() {
    }

    public void install(Context context, UserManager userManager) {
        if (context != null) {
            this.appContext = context.getApplicationContext();
        }
        this.userManager = userManager;
        if (!this.subscribed) {
            this.subscribed = true;
            EventBus.INSTANCE.getInstance().subscribe(this);
        }
    }

    /** Rig seam: substitute the surface factory and reset
     *  all registry state. Production code never calls
     *  this. */
    public void installForTest(SurfaceFactory factory) {
        this.factoryOverride = factory;
        for (UUID textureID : this.surfaces.keySet()) {
            destroySurface(textureID);
        }
        this.bindings.clear();
        this.faceKeys.clear();
        this.parcelTextureID = null;
        this.focusedTextureID = null;
    }

    // ---------------------------------------------------------------
    // Bindings (delivery thread / protocol thread)
    // ---------------------------------------------------------------

    private static String faceKey(UUID objectID, int face) {
        return objectID + ":" + face;
    }

    /** SLObjectInfo's media pass registers every face that
     *  carries a FaceMedia record. Registration alone does
     *  not start a surface unless the entry autoplays; the
     *  draw path starts surfaces for drawn faces. */
    public void registerFaceBinding(SLObjectInfo object, int face, UUID textureID,
                                    SLMediaEntry entry) {
        if (object == null || textureID == null || entry == null
                || (textureID.getMostSignificantBits() == 0
                && textureID.getLeastSignificantBits() == 0)) {
            return;
        }
        Binding binding = this.bindings.get(textureID);
        if (binding == null) {
            Binding fresh = new Binding(textureID);
            Binding raced = this.bindings.putIfAbsent(textureID, fresh);
            binding = raced != null ? raced : fresh;
        }
        SLMediaEntry prevEntry9133 = binding.entry;
        binding.objectID = object.getId();
        binding.face = face;
        binding.entry = entry;
        binding.objectRef = new WeakReference<>(object);
        binding.lastDistance = SLMediaDataClient.INSTANCE.distanceToAgent(object.getId());
        // BUILD 9.133: a face re-registered under a new
        // texture ID supersedes the old binding; drop it
        // (and its surface) when nothing else uses it --
        // Firestorm cleanUpMediaImpls. Previously the stale
        // surface stayed live and held a cap slot.
        UUID superseded9133 = this.faceKeys.put(faceKey(object.getId(), face), textureID);
        if (superseded9133 != null && !superseded9133.equals(textureID)
                && !this.faceKeys.containsValue(superseded9133)
                && !superseded9133.equals(this.parcelTextureID)) {
            this.bindings.remove(superseded9133);
            destroySurface(superseded9133);
        }
        if (prevEntry9133 != entry) {
            syncLiveSurface9133(binding, prevEntry9133, entry);
        }
        if (MediaPolicy.shouldAutoStartMoap(MediaPolicy.masterEnabled(), entry)) {
            binding.startRequested = true;
            maybeStartSurface(binding);
        }
    }

    /** An object left the world: drop its face bindings and
     *  any surface no remaining binding needs. */
    public void unregisterObject(UUID objectID) {
        if (objectID == null) {
            return;
        }
        for (Map.Entry<String, UUID> e : this.faceKeys.entrySet()) {
            if (e.getKey().startsWith(objectID + ":")) {
                UUID textureID = e.getValue();
                if (this.faceKeys.remove(e.getKey(), textureID)) {
                    boolean stillUsed = this.faceKeys.containsValue(textureID)
                            || textureID.equals(this.parcelTextureID);
                    if (!stillUsed) {
                        this.bindings.remove(textureID);
                        destroySurface(textureID);
                    }
                }
            }
        }
    }

    /** ParcelMediaState's consumer: bind (or unbind) the
     *  parcel surface by its MediaID. With the master
     *  toggle off, parcel media is not applied at all. */
    public void onParcelMediaChanged(ParcelMediaState.Snapshot snapshot) {
        UUID old = this.parcelTextureID;
        UUID nextID = snapshot != null && snapshot.hasMedia() ? snapshot.mediaID : null;
        if (old != null && !old.equals(nextID)) {
            this.parcelTextureID = null;
            if (!this.faceKeys.containsValue(old)) {
                this.bindings.remove(old);
            }
            destroySurface(old);
        }
        if (nextID == null) {
            return;
        }
        if (!MediaPolicy.masterEnabled()) {
            return;
        }
        Binding binding = this.bindings.get(nextID);
        if (binding == null) {
            Binding fresh = new Binding(nextID);
            Binding raced = this.bindings.putIfAbsent(nextID, fresh);
            binding = raced != null ? raced : fresh;
        }
        binding.parcel = true;
        // BUILD 9.133: same MediaID, new URL -- previously
        // the entry was replaced but a live parcel surface
        // was never navigated (parcel autoplay is ASK, so
        // maybeStartSurface was not even reached).
        SLMediaEntry prevParcelEntry9133 = binding.entry;
        SLMediaEntry parcelEntry9133 = snapshot.toEntry();
        binding.entry = parcelEntry9133;
        this.parcelTextureID = nextID;
        if (prevParcelEntry9133 != null) {
            syncLiveSurface9133(binding, prevParcelEntry9133, parcelEntry9133);
        }
        if (MediaPolicy.shouldAutoStartParcel(true, MediaPolicy.PARCEL_AUTOPLAY, true)) {
            binding.startRequested = true;
            maybeStartSurface(binding);
        }
    }

    /* BUILD 9.133 (webpage sync): a binding's entry was
     * replaced by a fresh one (ObjectMedia refetch or
     * parcel change). Previously maybeStartSurface returned
     * at once when a surface existed, so the live WebView
     * kept showing the old page indefinitely. Now, per
     * Firestorm updateMediaImpl: cleared URL unloads;
     * changed URL navigates a started/autoplay surface
     * (echo suppressed in the surface); a size change
     * restarts the surface at the new size; otherwise the
     * surface silently adopts the entry so a later start /
     * home / whitelist decision uses fresh data. Master
     * toggle off: no navigation, no start (surfaces are
     * already destroyed by the toggle-off path). */
    private void syncLiveSurface9133(Binding binding, SLMediaEntry prevEntry,
            SLMediaEntry newEntry) {
        if (binding == null || newEntry == null) {
            return;
        }
        MediaSurface surface = this.surfaces.get(binding.textureID);
        if (surface == null) {
            return;
        }
        String prevUrl = prevEntry != null ? prevEntry.currentURL : "";
        String newUrl = newEntry.currentURL;
        if (MediaPolicy.shouldUnloadOnSync9133(prevUrl, newUrl, true)) {
            binding.startRequested = false;
            destroySurface(binding.textureID);
            return;
        }
        int tier = GlobalOptions.INSTANCE.getInstance().textureSizeCap;
        int[] size = MediaPolicy.surfaceSize(newEntry.widthPixels,
                newEntry.heightPixels, tier);
        /* BUILD 9.134: an entry-size change that keeps
         * the tier-capped page size can still change
         * the padded canvas ratio (1200x800 -> 1100x800
         * at tier 512); restart then too, or the face
         * crops to the stale sub-rectangle. */
        int[] canvas9134 = MediaPolicy.paddedCanvasSize9134(
                newEntry.widthPixels, newEntry.heightPixels,
                size[0], size[1]);
        boolean sizeChanged = surface.getWidth() != size[0]
                || surface.getHeight() != size[1]
                || surface.getCanvasWidth9134() != canvas9134[0]
                || surface.getCanvasHeight9134() != canvas9134[1];
        boolean navigate = MediaPolicy.shouldSyncNavigate9133(prevUrl, newUrl,
                true, surface.isStarted(), newEntry.autoPlay,
                MediaPolicy.masterEnabled());
        if (sizeChanged && surface.isStarted()
                && MediaPolicy.masterEnabled()) {
            boolean wasRequested = binding.startRequested;
            destroySurface(binding.textureID);
            binding.startRequested = wasRequested || navigate;
            if (binding.startRequested) {
                maybeStartSurface(binding);
            }
            return;
        }
        surface.syncEntry9133(newEntry, navigate);
    }

    // ---------------------------------------------------------------
    // The draw seam (GL thread)
    // ---------------------------------------------------------------

    /* BUILD 9.203 counters (dev media9203 check):
     * counted only when a binding exists for the
     * texture, so the common no-media face costs the
     * same map lookup as before. Blocked counts are
     * the scan123 shapes stopped: unrelated diffuse
     * (MOAP texture on a face with no FaceMedia
     * record), material map, worn parcel face. */
    public static volatile long allowedIntended9203;
    public static volatile long allowedParcel9203;
    public static volatile long blockedUnrelated9203;
    public static volatile long blockedMap9203;
    public static volatile long blockedWorn9203;

    public static String summary9203() {
        return "allowedIntended=" + allowedIntended9203
                + " allowedParcel=" + allowedParcel9203
                + " blockedUnrelated=" + blockedUnrelated9203
                + " blockedMap=" + blockedMap9203
                + " blockedWorn=" + blockedWorn9203;
    }

    /* BUILD 9.203 pure decision, rig-tested: may this
     * holder substitute the surface bound to its
     * texture? intended = this TE face carries a
     * FaceMedia record naming the texture (MOAP);
     * diffuse = holder is a diffuse face, not a
     * material map; worn = worn/HUD attachment draw;
     * parcelBinding = the binding is the parcel
     * MediaID binding. MOAP intended faces substitute
     * even when worn (a worn media screen is the
     * intended face). Parcel substitutes only on a
     * non-worn diffuse face. Everything else: no. */
    public static boolean substitutionAllowed9203(
            boolean intended, boolean diffuse, boolean worn,
            boolean parcelBinding) {
        if (!diffuse) {
            return false;
        }
        if (intended) {
            return true;
        }
        return parcelBinding && !worn;
    }

    private boolean gate9203(Binding binding, boolean intended,
            boolean diffuse, boolean worn, boolean count) {
        boolean parcel = binding.parcel
                && binding.textureID.equals(this.parcelTextureID);
        boolean allowed = substitutionAllowed9203(
                intended, diffuse, worn, parcel);
        if (count) {
            if (allowed) {
                if (intended) {
                    allowedIntended9203++;
                } else {
                    allowedParcel9203++;
                }
            } else if (!diffuse) {
                blockedMap9203++;
            } else if (parcel && worn) {
                blockedWorn9203++;
            } else {
                blockedUnrelated9203++;
            }
        }
        return allowed;
    }

    /** DrawableFaceTexture.GLDraw's hook: if a live surface
     *  owns this texture ID and has a frame, bind its
     *  dynamic texture and return true. Any other answer
     *  leaves the static placeholder path untouched. */
    /** BUILD 9.30: whether bindMediaTexture would substitute
     *  a live surface for this texture ID right now (same
     *  conditions, minus the bind and its side effects).
     *  Auto alpha-mask classification must not mask-route a
     *  face whose placeholder texture qualifies while live
     *  media is showing on it. */
    public boolean hasLiveSurface(UUID textureID,
            boolean intended, boolean diffuse) {
        if (textureID == null) {
            return false;
        }
        Binding binding = this.bindings.get(textureID);
        if (binding == null
                || !gate9203(binding, intended, diffuse, false, false)) {
            return false;
        }
        if (!MediaPolicy.masterEnabled()) {
            return false;
        }
        MediaSurface surface = this.surfaces.get(textureID);
        return surface != null && !surface.isBlocked() && surface.hasFrame()
                && surface.latestFrame() != null;
    }

    public boolean bindMediaTexture(RenderContext renderContext,
            UUID textureID, boolean intended, boolean diffuse,
            boolean worn) {
        if (textureID == null) {
            return false;
        }
        Binding binding = this.bindings.get(textureID);
        if (binding == null) {
            return false;
        }
        /* BUILD 9.203: intended-face-only gate, before
         * any surface start: an unrelated/worn/map
         * holder must not even start the surface. */
        if (!gate9203(binding, intended, diffuse, worn, true)) {
            return false;
        }
        if (!MediaPolicy.masterEnabled()) {
            return false;
        }
        MediaSurface surface = this.surfaces.get(textureID);
        if (surface == null) {
            maybeStartSurface(binding);
            return false;
        }
        if (surface.isBlocked() || !surface.hasFrame()) {
            return false;
        }
        Bitmap frame = surface.latestFrame();
        if (frame == null) {
            return false;
        }
        GLResourceManager manager = renderContext.getGlResourceManager();
        GLMediaTexture texture = this.glTextures.get(textureID);
        if (texture == null || this.glTextureOwners.get(textureID) != manager) {
            texture = new GLMediaTexture(renderContext, frame);
            texture.uploadedSeq = surface.frameSeq();
            this.glTextures.put(textureID, texture);
            this.glTextureOwners.put(textureID, manager);
        } else if (texture.uploadedSeq != surface.frameSeq()) {
            if (texture.updateFrame(renderContext, frame)) {
                texture.uploadedSeq = surface.frameSeq();
            }
        }
        texture.GLDraw();
        binding.lastDrawMs = System.currentTimeMillis();
        long now = binding.lastDrawMs;
        if (now - this.lastAudioFocusMs > 1000) {
            this.lastAudioFocusMs = now;
            binding.lastDistance = binding.objectID != null
                    ? SLMediaDataClient.INSTANCE.distanceToAgent(binding.objectID)
                    : 0f;
            recomputeAudioFocus();
        }
        return true;
    }

    // ---------------------------------------------------------------
    // Surface lifecycle
    // ---------------------------------------------------------------

    /** Start a surface for a binding if the gates allow:
     *  start intent (autoplay or tap), the master toggle,
     *  and the live-surface cap (evicting the farthest
     *  surface when a nearer face wants the slot; the
     *  focused surface is never evicted). */
    public void maybeStartSurface(Binding binding) {
        if (binding == null || !binding.startRequested) {
            return;
        }
        if (!MediaPolicy.mayStartSurface(MediaPolicy.masterEnabled())) {
            return;
        }
        if (this.surfaces.containsKey(binding.textureID)) {
            return;
        }
        synchronized (this.startLock) {
            if (this.surfaces.containsKey(binding.textureID)) {
                return;
            }
            pruneDeadSurfaces();
            if (this.surfaces.size() >= MediaPolicy.MAX_LIVE_SURFACES) {
                Binding victim = null;
                for (Map.Entry<UUID, MediaSurface> e : this.surfaces.entrySet()) {
                    if (e.getKey().equals(this.focusedTextureID)) {
                        continue;
                    }
                    Binding candidate = this.bindings.get(e.getKey());
                    if (candidate == null) {
                        continue;
                    }
                    if (victim == null
                            || candidate.lastDistance > victim.lastDistance
                            || (candidate.lastDistance == victim.lastDistance
                            && candidate.lastDrawMs < victim.lastDrawMs)) {
                        victim = candidate;
                    }
                }
                if (victim == null || victim.lastDistance < binding.lastDistance) {
                    return; // everything live is nearer than the newcomer
                }
                destroySurface(victim.textureID);
            }
            SLMediaEntry entry = binding.entry;
            if (entry == null) {
                return;
            }
            int tier = GlobalOptions.INSTANCE.getInstance().textureSizeCap;
            int[] size = MediaPolicy.surfaceSize(entry.widthPixels, entry.heightPixels, tier);
            MediaSurface surface = createSurface(binding, size[0], size[1]);
            if (surface == null) {
                return;
            }
            this.surfaces.put(binding.textureID, surface);
            surface.setMuted(true);
            if (!binding.parcel) {
                final Binding navBinding = binding;
                surface.setNavigationListener(new MediaSurface.NavigationListener() {
                    @Override
                    public void onNavigated(String url) {
                        onSurfaceNavigated(navBinding, url);
                    }
                });
            }
            surface.start();
            recomputeAudioFocus();
        }
    }

    /** Surfaces whose owning object has died (or been
     *  collected) are destroyed, so a dead object's screen
     *  cannot hold a cap slot or keep playing. */
    private void pruneDeadSurfaces() {
        for (UUID textureID : this.surfaces.keySet()) {
            Binding binding = this.bindings.get(textureID);
            if (binding == null || binding.parcel) {
                continue;
            }
            SLObjectInfo object = binding.objectRef != null ? binding.objectRef.get() : null;
            if (object == null || object.getIsDead()) {
                destroySurface(textureID);
            }
        }
    }

    private MediaSurface createSurface(Binding binding, int width, int height) {
        SurfaceFactory factory = this.factoryOverride;
        if (factory != null) {
            return factory.create(binding.textureID, binding.entry, width, height,
                    binding.parcel);
        }
        Context context = this.appContext;
        if (context == null) {
            return null;
        }
        return new WebViewMediaSurface(context, binding.entry, width, height, binding.parcel);
    }

    public void destroySurface(UUID textureID) {
        MediaSurface surface = this.surfaces.remove(textureID);
        if (surface != null) {
            surface.stop();
            surface.destroy();
        }
        this.glTextures.remove(textureID);
        this.glTextureOwners.remove(textureID);
        if (textureID != null && textureID.equals(this.focusedTextureID)) {
            this.focusedTextureID = null;
            notifyFocusChanged();
        }
    }

    /** The master toggle switched off: every live surface
     *  stops now; faces fall back to their placeholders. */
    public void stopAllSurfaces() {
        for (UUID textureID : this.surfaces.keySet()) {
            destroySurface(textureID);
        }
    }

    /** BUILD 9.7-diag: sign-out / normal-disconnect teardown.
     *  The manager is a process-lifetime singleton decoupled
     *  from activity lifetime, and its WebViews live in a
     *  Presentation on a private virtual display (or the IME
     *  host), so finishAffinity cannot detach or pause them:
     *  before this hook, media audio played on past sign-out
     *  and past app close in the surviving process. A normal
     *  disconnect (logout, timeout force-disconnect, synthetic
     *  event, server-initiated normal drop) stops every
     *  surface whole -- WebView destroyed, Presentation
     *  dismissed, virtual display released. An abnormal drop
     *  with auto-reconnect pending keeps surfaces: the user
     *  has not left. EventBus delivers on the publisher's
     *  thread; destroySurface notifies the focus listener
     *  (view work), so the stop is posted to main. */
    @EventHandler
    public void onDisconnect(SLDisconnectEvent event) {
        if (event.normalDisconnect) {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() {
                    stopAllSurfaces();
                }
            });
        }
    }

    /** BUILD 9.7-diag decision seam for the rig: app-close
     *  teardown runs only when the activity is being destroyed
     *  without finishing and not for a configuration change
     *  (task removal / system destroy). Signed-in finishing
     *  paths -- back to Chat, Advanced-toggle restart,
     *  sign-out finishAffinity (handled by the logout and
     *  disconnect hooks) -- keep surfaces exactly as before. */
    public static boolean shouldStopOnActivityDestroy(boolean finishing,
            boolean changingConfigurations) {
        return !finishing && !changingConfigurations;
    }

    /** Nearest playing surface only is audible; every other
     *  started surface is muted. */
    public void recomputeAudioFocus() {
        UUID nearest = null;
        float nearestDistance = Float.MAX_VALUE;
        for (Map.Entry<UUID, MediaSurface> e : this.surfaces.entrySet()) {
            MediaSurface surface = e.getValue();
            if (!surface.isStarted()) {
                continue;
            }
            Binding binding = this.bindings.get(e.getKey());
            float distance = binding != null ? binding.lastDistance : Float.MAX_VALUE;
            if (surface.isPlaying() && distance < nearestDistance) {
                nearestDistance = distance;
                nearest = e.getKey();
            }
        }
        float volume = effectiveMediaVolume();
        for (Map.Entry<UUID, MediaSurface> e : this.surfaces.entrySet()) {
            e.getValue().setMuted(!e.getKey().equals(nearest));
            e.getValue().setVolume(volume);
        }
    }

    /** BUILD 9.23: web-media volume is the Master x Music
     *  slider product (the same product parcel music uses in
     *  StreamingMediaService); master sound off silences it.
     *  Before this, no slider reached web media at all --
     *  surfaces were binary nearest-mute only, so a video
     *  screen ignored Master/Music/Sounds alike. The Media
     *  toggle (enableMedia) still gates surfaces entirely;
     *  the parcel-music toggle does not gate web media. */
    public static float effectiveMediaVolume() {
        try {
            GlobalOptions options = GlobalOptions.INSTANCE.getInstance();
            if (!options.masterSoundEnabled) {
                return 0.0f;
            }
            float v = options.masterSoundVolume * options.mediaVolume;
            return Math.max(0.0f, Math.min(1.0f, v));
        } catch (Throwable th) {
            return 1.0f;
        }
    }

    // ---------------------------------------------------------------
    // Toggle + taps (UI thread)
    // ---------------------------------------------------------------

    @EventHandler
    public void onGlobalOptionsChanged(GlobalOptions.GlobalOptionsChangedEvent event) {
        onMasterToggleChanged(MediaPolicy.masterEnabled());
        // BUILD 9.23: slider moves land live on live surfaces.
        recomputeAudioFocus();
    }

    /** The toggle's live edge, public for the rig: off stops
     *  everything; on re-applies the parcel state and
     *  re-evaluates MOAP autoplay for known bindings. */
    public void onMasterToggleChanged(boolean enabled) {
        if (!enabled) {
            stopAllSurfaces();
            return;
        }
        ParcelMediaState.Snapshot snapshot = ParcelMediaState.get();
        if (snapshot != null) {
            onParcelMediaChanged(snapshot);
        }
        for (Binding binding : this.bindings.values()) {
            if (!binding.parcel
                    && MediaPolicy.shouldAutoStartMoap(true, binding.entry)) {
                binding.startRequested = true;
                maybeStartSurface(binding);
            }
        }
    }

    /** A tap on a face (WorldViewActivity's pick path).
     *  Phase 2 semantics (BUILD 8.1-diag): the tap gives the
     *  surface media focus; with the entry's
     *  first_click_interact set, the first tap ONLY focuses
     *  (the reference's rule). Otherwise the tap clicks
     *  through into the page at the UV-mapped pixel -- except
     *  on a paused surface, where the tap resumes playback
     *  (the Phase 1 behaviour, kept for video faces). A tap
     *  starts an unstarted surface before anything else.
     *  Interact permission gates all of it. Returns true when
     *  the tapped face is a media face. */
    public boolean onFaceTapped(SLObjectInfo object, int face, float u, float v) {
        if (object == null || object.getId() == null) {
            return false;
        }
        UUID textureID = this.faceKeys.get(faceKey(object.getId(), face));
        if (textureID == null) {
            // Parcel media faces carry no FaceMedia record:
            // resolve through the face's diffuse texture ID.
            // BUILD 9.203: never through a worn/HUD object
            // -- tapping a worn part that shares the parcel
            // MediaID texture is not tapping the screen.
            if (object.getIsAttachment()
                    || object.getAttachedTo() != null) {
                return false;
            }
            textureID = faceTextureID(object, face);
            if (textureID == null || !this.bindings.containsKey(textureID)) {
                return false;
            }
        }
        Binding binding = this.bindings.get(textureID);
        if (binding == null) {
            return false;
        }
        if (!MediaPolicy.masterEnabled()) {
            return true; // a media face, but the master gate is off
        }
        if (!mayInteractBinding(binding)) {
            return true; // a media face this agent may not use
        }
        MediaSurface surface = this.surfaces.get(textureID);
        if (surface == null) {
            binding.startRequested = true;
            maybeStartSurface(binding);
            surface = this.surfaces.get(textureID);
            setFocusBinding(binding);
            recomputeAudioFocus();
            return true;
        }
        boolean wasFocused = textureID.equals(this.focusedTextureID);
        if (!wasFocused) {
            setFocusBinding(binding);
            if (binding.entry != null && binding.entry.firstClickInteract) {
                recomputeAudioFocus();
                return true; // first click only focuses
            }
        }
        if (!surface.isPlaying() && surface.isStarted()) {
            surface.play(); // a tap on a paused surface resumes it
        } else {
            /* BUILD 9.134: padded-canvas tap mapping
             * (AutoFix u/v span the entry sub-rect). */
            int[] px = MediaTouch.toSurfacePixelPadded9134(u, v,
                    surface.getWidth(), surface.getHeight(),
                    surface.getCanvasWidth9134(),
                    surface.getCanvasHeight9134());
            binding.lastTapX = px[0];
            binding.lastTapY = px[1];
            surface.dispatchTap(px[0], px[1]);
        }
        recomputeAudioFocus();
        return true;
    }

    /** A pick that was NOT a media face (the activity's tap
     *  path): media focus is released. Null picks (the
     *  deselect timer) never reach this. */
    public void onNonMediaPicked() {
        if (this.focusedTextureID != null) {
            clearFocus();
        }
    }

    // ---------------------------------------------------------------
    // Phase 2: focus, scroll, controls (BUILD 8.1-diag)
    // ---------------------------------------------------------------

    private void notifyFocusChanged() {
        MediaFocusListener listener = this.focusListener;
        if (listener != null) {
            listener.onMediaFocusChanged();
        }
    }

    private void setFocusBinding(Binding binding) {
        UUID previous = this.focusedTextureID;
        if (binding == null) {
            clearFocus();
            return;
        }
        if (previous != null && !previous.equals(binding.textureID)) {
            MediaSurface old = this.surfaces.get(previous);
            if (old != null) {
                old.setFocused(false);
            }
        }
        this.focusedTextureID = binding.textureID;
        MediaSurface surface = this.surfaces.get(binding.textureID);
        if (surface != null) {
            surface.setFocused(true);
        }
        notifyFocusChanged();
    }

    public void clearFocus() {
        UUID previous = this.focusedTextureID;
        this.focusedTextureID = null;
        if (previous != null) {
            MediaSurface old = this.surfaces.get(previous);
            if (old != null) {
                old.setFocused(false);
                old.dispatchScrollEnd();
            }
        }
        notifyFocusChanged();
    }

    public Binding focusedBinding() {
        UUID textureID = this.focusedTextureID;
        return textureID != null ? this.bindings.get(textureID) : null;
    }

    public MediaSurface focusedSurface() {
        UUID textureID = this.focusedTextureID;
        return textureID != null ? this.surfaces.get(textureID) : null;
    }

    /** The agent's relation to a binding's object, for the
     *  permission gates. Owner is exact (owner UUID vs the
     *  agent's UUID); group is the documented approximation
     *  (an object carrying a group counts as group-usable --
     *  membership is not provable at tap time). Parcel media
     *  belongs to everyone nearby. */
    private boolean isOwnerOf(Binding binding) {
        if (binding == null || binding.parcel) {
            return false;
        }
        SLObjectInfo object = binding.objectRef != null ? binding.objectRef.get() : null;
        if (object == null) {
            return false;
        }
        try {
            UUID owner = object.getOwnerUUID();
            UUID agent = agentUUID();
            return owner != null && owner.equals(agent);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isGroupFor(Binding binding) {
        if (binding == null || binding.parcel) {
            return true;
        }
        SLObjectInfo object = binding.objectRef != null ? binding.objectRef.get() : null;
        if (object == null) {
            return false;
        }
        try {
            String title = object.getGroupTitle();
            return title != null && !title.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    private UUID agentUUID() {
        UserManager um = this.userManager;
        if (um == null) {
            return null;
        }
        try {
            SLAgentCircuit circuit = um.getActiveAgentCircuit();
            if (circuit == null || circuit.getGridConnection() == null) {
                return null;
            }
            return circuit.getGridConnection().getActiveAgentUUID();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean mayInteractBinding(Binding binding) {
        if (binding == null) {
            return false;
        }
        if (binding.parcel) {
            return true; // parcel entries carry PERM_ANYONE
        }
        return MediaPolicy.mayInteract(binding.entry, isOwnerOf(binding), isGroupFor(binding));
    }

    public boolean mayControlBinding(Binding binding) {
        if (binding == null) {
            return false;
        }
        if (binding.parcel) {
            return true;
        }
        return MediaPolicy.mayControl(binding.entry, isOwnerOf(binding), isGroupFor(binding));
    }

    public boolean mayControlFocused() {
        return mayControlBinding(focusedBinding());
    }

    /** The focused entry's controls setting (SLMediaEntry
     *  CONTROLS_*), for the overlay's STANDARD/MINI shape. */
    public int focusedControlsMode() {
        Binding binding = focusedBinding();
        return binding != null && binding.entry != null
                ? binding.entry.controls : SLMediaEntry.CONTROLS_STANDARD;
    }

    /**
     * A scroll gesture over the world view (the activity's
     * gesture listener), forwarded to the focused surface.
     * Media focus is modal in this build: while a surface is
     * focused, world drags scroll the page instead of
     * orbiting the camera (the visible controls bar signals
     * the mode; tapping anything else releases focus and
     * camera drags return). The pick funnel cannot deliver a
     * trustworthy gesture-start pick -- picks are async and
     * the stored one can be stale -- so modality, not pick
     * identity, is the gate. Deltas arrive in view pixels and
     * are scaled into surface pixels by the view/surface
     * size ratio. Returns true when the gesture was consumed
     * by media (the camera must not also move).
     */
    public boolean onFocusedScroll(float distanceX, float distanceY,
                                   int viewWidthPx, int viewHeightPx) {
        Binding binding = focusedBinding();
        if (binding == null || !MediaPolicy.masterEnabled()) {
            return false;
        }
        MediaSurface surface = this.surfaces.get(binding.textureID);
        if (surface == null) {
            return false;
        }
        float scaleX = viewWidthPx > 0
                ? (float) surface.getWidth() / viewWidthPx : 1.0f;
        float scaleY = viewHeightPx > 0
                ? (float) surface.getHeight() / viewHeightPx : 1.0f;
        int anchorX = binding.lastTapX >= 0 ? binding.lastTapX : surface.getWidth() / 2;
        int anchorY = binding.lastTapY >= 0 ? binding.lastTapY : surface.getHeight() / 2;
        surface.dispatchScrollDelta(distanceX * scaleX, distanceY * scaleY,
                anchorX, anchorY);
        return true;
    }

    /** The scroll gesture ended (finger up). */
    public void onMediaGestureEnd() {
        MediaSurface surface = focusedSurface();
        if (surface != null) {
            surface.dispatchScrollEnd();
        }
    }

    // Controls overlay actions: all gated on perms_control.

    public void focusedBack() {
        MediaSurface s = controlledSurface();
        if (s != null) {
            s.goBack();
        }
    }

    public void focusedForward() {
        MediaSurface s = controlledSurface();
        if (s != null) {
            s.goForward();
        }
    }

    public void focusedHome() {
        MediaSurface s = controlledSurface();
        if (s != null) {
            s.goHome();
        }
    }

    public void focusedReload() {
        MediaSurface s = controlledSurface();
        if (s != null) {
            s.reload();
        }
    }

    public void focusedStop() {
        MediaSurface s = controlledSurface();
        if (s != null) {
            s.stopLoading();
        }
    }

    public void focusedZoom() {
        MediaSurface s = controlledSurface();
        if (s != null) {
            s.zoomIn();
        }
    }

    public void focusedPlayPause() {
        MediaSurface s = controlledSurface();
        if (s == null) {
            return;
        }
        if (s.isPlaying()) {
            s.pause();
        } else {
            s.play();
        }
        recomputeAudioFocus();
        notifyFocusChanged();
    }

    private MediaSurface controlledSurface() {
        if (!MediaPolicy.masterEnabled() || !mayControlFocused()) {
            return null;
        }
        return focusedSurface();
    }

    /** BUILD 9.1-diag (floating media keyboard): one key
     *  from the overlay's keyboard panel, forwarded to the
     *  focused surface. Gated like onFocusedScroll -- the
     *  panel only exists while a surface is focused and
     *  the master toggle is on; the control-permission
     *  gate already decided the controls bar (and with it
     *  the panel) may show. With nothing focused the key
     *  goes nowhere. */
    public void focusedKeyboardKey(int keyCode, int metaState) {
        if (!MediaPolicy.masterEnabled()) {
            return;
        }
        MediaSurface surface = focusedSurface();
        if (surface != null) {
            surface.dispatchKeyboardKey(keyCode, metaState);
        }
    }

    /** BUILD 9.1-diag (media selection removal): true when
     *  the picked-object highlight must be suppressed for
     *  this object because it bears media. The highlight
     *  (DrawableObject.DrawIfPicked) paints every face of
     *  the picked object flat translucent red with no
     *  texture, so on a media-bearing object it covers the
     *  live page -- Nessa: "the red selection needs
     *  removing since it covers the view". Scope: the
     *  object owns a registered face binding, or one of
     *  its faces carries the parcel media texture (the
     *  draw seam substitutes the parcel surface by diffuse
     *  texture ID). Non-media objects are untouched. */
    public boolean shouldSuppressPickedHighlight(SLObjectInfo object) {
        if (object == null) {
            return false;
        }
        UUID id = object.getId();
        if (id == null) {
            return false;
        }
        String prefix = id + ":";
        for (String key : this.faceKeys.keySet()) {
            if (key.startsWith(prefix)) {
                return true;
            }
        }
        UUID parcel = this.parcelTextureID;
        /* BUILD 9.203: a worn object sharing the parcel
         * MediaID texture is not the parcel screen; its
         * selection highlight stays. */
        if (parcel != null && !object.getIsAttachment()
                && object.getAttachedTo() == null) {
            for (int face = 0; face < 32; face++) {
                if (parcel.equals(faceTextureID(object, face))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** A surface navigated (link click, redirect, form
     *  submit): keep the entry's current URL in sync and
     *  report ObjectMediaNavigate so other viewers agree. */
    private void onSurfaceNavigated(Binding binding, String url) {
        if (binding == null || url == null || binding.parcel) {
            return;
        }
        if (binding.entry != null) {
            binding.entry.currentURL = url;
        }
        if (binding.objectID != null && binding.face >= 0) {
            SLMediaDataClient.INSTANCE.navigate(binding.objectID, binding.face, url);
        }
        notifyFocusChanged();
    }

    private UUID faceTextureID(SLObjectInfo object, int face) {
        try {
            PrimDrawParams params = object.getPrimDrawParams();
            if (params == null || params.getTextures() == null) {
                return null;
            }
            SLTextureEntry textures = params.getTextures();
            SLTextureEntryFace faceEntry = textures.GetFace(face);
            if (faceEntry == null) {
                return null;
            }
            return faceEntry.getTextureID(textures.getDefaultTexture());
        } catch (Exception e) {
            return null;
        }
    }

    /* BUILD 9.134: one-line media diagnostics for the
     * dev Feature-checks scan, so media evidence no
     * longer needs a selection: master gate, binding /
     * surface counts, and per live surface the entry
     * size, autoScale/autoPlay, page size, padded
     * canvas, layout, density, capture mode and the
     * current URL HOST only (never the full URL).
     * Read-only; safe from the scan thread. */
    public int liveSurfaceCount9134() {
        return this.surfaces.size();
    }

    public String mediaDiagnostics9134() {
        StringBuilder sb = new StringBuilder();
        sb.append("media9134 masterEnabled=")
          .append(MediaPolicy.masterEnabled())
          .append(" bindings=").append(this.bindings.size())
          .append(" surfaces=").append(this.surfaces.size())
          .append(" parcel=")
          .append(this.parcelTextureID != null);
        for (Map.Entry<UUID, MediaSurface> e
                : this.surfaces.entrySet()) {
            Binding b = this.bindings.get(e.getKey());
            MediaSurface s = e.getValue();
            SLMediaEntry entry = b != null ? b.entry : null;
            sb.append(" [parcel=")
              .append(b != null && b.parcel)
              .append(" face=").append(b != null ? b.face : -1)
              .append(" entry=")
              .append(entry != null ? entry.widthPixels : -1)
              .append('x')
              .append(entry != null ? entry.heightPixels : -1)
              .append(" autoScale=")
              .append(entry != null && entry.autoScale)
              .append(" autoPlay=")
              .append(entry != null && entry.autoPlay)
              .append(" page=").append(s.getWidth())
              .append('x').append(s.getHeight())
              .append(" canvas=")
              .append(s.getCanvasWidth9134()).append('x')
              .append(s.getCanvasHeight9134())
              .append(" layout=")
              .append(s.getLayoutWidth9134()).append('x')
              .append(s.getLayoutHeight9134())
              .append(" density=").append(s.getDensity9134())
              .append(" capture=")
              .append(s.getCaptureMode9134())
              .append(" started=").append(s.isStarted())
              .append(" playing=").append(s.isPlaying())
              .append(" blocked=").append(s.isBlocked())
              .append(" host=")
              .append(urlHost9134(s.getCurrentUrl()))
              .append(']');
        }
        return sb.toString();
    }

    static String urlHost9134(String url) {
        if (url == null || url.isEmpty()) {
            return "<none>";
        }
        try {
            String host = new java.net.URI(url).getHost();
            return host != null ? host : "<unparsed>";
        } catch (Exception e) {
            return "<unparsed>";
        }
    }

    // ---------------------------------------------------------------
    // Rig-visible state
    // ---------------------------------------------------------------

    public int surfaceCount() {
        return this.surfaces.size();
    }

    public int bindingCount() {
        return this.bindings.size();
    }

    public MediaSurface surfaceForTest(UUID textureID) {
        return this.surfaces.get(textureID);
    }

    public boolean hasBindingForTest(UUID textureID) {
        return this.bindings.containsKey(textureID);
    }

    public UUID focusedTextureID() {
        return this.focusedTextureID;
    }

    /** BUILD 9.0-diag (media interaction fix): whether a
     *  world-view single tap must be routed through an
     *  object pick instead of the plain deselect. While a
     *  media surface is focused, a single tap is a page
     *  interaction: WorldViewActivity requests a pick at
     *  the tap point and the pick result lands in
     *  onFaceTapped (same face -> the click; anything else
     *  -> focus release through the normal pick handling).
     *  Through 8.9 the tap called handlePickedObject(null)
     *  unconditionally -- the original viewer's tap =
     *  deselect -- so onFaceTapped was reachable only from
     *  long-press picks and a focused surface never saw a
     *  click. With nothing focused this returns false and
     *  the tap keeps its original meaning exactly. */
    public boolean singleTapShouldPick() {
        return this.focusedTextureID != null;
    }

    public void setFocusedTextureID(UUID textureID) {
        this.focusedTextureID = textureID;
    }

    public UserManager userManager() {
        return this.userManager;
    }
}
