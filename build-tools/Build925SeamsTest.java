import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import org.robolectric.RuntimeEnvironment;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.slproto.assets.SLGesture;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLCircuit;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectPrimInfo;
import com.lumiyaviewer.lumiya.slproto.types.AgentPosition;
import com.lumiyaviewer.lumiya.slproto.types.CameraParams;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * BUILD 9.25 rig proof: per-gesture activate/deactivate (Issue #5).
 * Default active; deactivation persists in SharedPreferences keyed by
 * gesture asset UUID; inactive gestures do not trigger from chat
 * keywords (triggerAndReviseString leaves the text untouched);
 * reactivation restores triggering. Panel manual play is unaffected
 * by design (Firestorm: inactive only gates triggering).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build925SeamsTest {

    static final UUID ASSET = UUID.fromString("11111111-2222-3333-4444-555555555555");
    static final UUID OTHER = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    @Before
    public void setUp() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        Field m = LumiyaApp.class.getDeclaredField("mContext");
        m.setAccessible(true);
        m.set(null, ctx);
        Field p = LumiyaApp.class.getDeclaredField("prefs");
        p.setAccessible(true);
        p.set(null, null);
        LumiyaApp.getDefaultSharedPreferences().edit().clear().commit();
    }

    static sun.misc.Unsafe unsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }

    static void setField(Object target, String name, Object value) throws Exception {
        Field fld = SLGesturePlayer.class.getDeclaredField(name);
        unsafe().putObject(target, unsafe().objectFieldOffset(fld), value);
    }

    /** Player with one armed gesture: trigger "wave", replace "waves". */
    static SLGesturePlayer playerWithArmed() throws Exception {
        SLGesturePlayer player =
                (SLGesturePlayer) unsafe().allocateInstance(SLGesturePlayer.class);
        setField(player, "armedLock", new Object());
        setField(player, "playing", new AtomicBoolean(false));
        setField(player, "executor",
                java.util.concurrent.Executors.newSingleThreadExecutor());
        SLGesture gesture = new SLGesture();
        gesture.setTrigger("wave");
        gesture.setReplaceText("waves");
        Class<?> armedCls = Class.forName(
                "com.lumiyaviewer.lumiya.slproto.modules.SLGesturePlayer$ArmedGesture");
        Constructor<?> ctor = armedCls.getDeclaredConstructor(
                String.class, UUID.class, SLGesture.class);
        ctor.setAccessible(true);
        Object armed = ctor.newInstance("Wave", ASSET, gesture);
        HashMap<String, List<Object>> byTrigger = new HashMap<>();
        List<Object> list = new ArrayList<>();
        list.add(armed);
        byTrigger.put("wave", list);
        setField(player, "armedByTrigger", byTrigger);
        HashMap<UUID, Object> byAsset = new HashMap<>();
        byAsset.put(ASSET, armed);
        setField(player, "armedByAsset", byAsset);
        return player;
    }

    @Test
    public void defaultActiveAndTogglePersists() {
        assertTrue("default active", SLGesturePlayer.isGestureActive(ASSET));
        SLGesturePlayer.setGestureActive(ASSET, false);
        assertFalse("deactivated", SLGesturePlayer.isGestureActive(ASSET));
        assertTrue("other gesture unaffected", SLGesturePlayer.isGestureActive(OTHER));
        // Persisted, not in-memory: the raw pref carries the asset UUID.
        assertTrue(LumiyaApp.getDefaultSharedPreferences()
                .getStringSet(SLGesturePlayer.PREF_INACTIVE_GESTURES, null)
                .contains(ASSET.toString()));
        SLGesturePlayer.setGestureActive(ASSET, true);
        assertTrue("reactivated", SLGesturePlayer.isGestureActive(ASSET));
    }

    @Test
    public void inactiveGestureDoesNotTrigger() throws Exception {
        SLGesturePlayer player = playerWithArmed();
        assertEquals("active triggers and revises",
                "waves hello", player.triggerAndReviseString("wave hello"));
        SLGesturePlayer.setGestureActive(ASSET, false);
        assertEquals("inactive leaves text untouched",
                "wave hello", player.triggerAndReviseString("wave hello"));
        SLGesturePlayer.setGestureActive(ASSET, true);
        assertEquals("reactivated triggers again",
                "waves hello", player.triggerAndReviseString("wave hello"));
    }

    @Test
    public void armedInfoCarriesActiveFlag() throws Exception {
        SLGesturePlayer player = playerWithArmed();
        assertTrue(player.getArmedGestures().get(0).isActive());
        SLGesturePlayer.setGestureActive(ASSET, false);
        assertFalse(player.getArmedGestures().get(0).isActive());
    }

    static void setFieldIn(Object target, Class<?> cls, String name, Object value)
            throws Exception {
        Field fld = cls.getDeclaredField(name);
        unsafe().putObject(target, unsafe().objectFieldOffset(fld), value);
    }

    /**
     * Riding camera: avatar parented to a seat prim in a vehicle.
     * An update for the vehicle root (ancestor) must refresh the
     * camera anchor to the avatar world position; an unrelated
     * object update must not; unparented avatar unchanged.
     */
    @Test
    public void ridingCameraAnchorFollowsAncestorUpdates() throws Exception {
        SLObjectInfo vehicle = new SLObjectPrimInfo();
        SLObjectInfo seat = new SLObjectPrimInfo();
        SLObjectAvatarInfo avatar = new SLObjectAvatarInfo(
                UUID.randomUUID(), UUID.randomUUID(), true);
        vehicle.addChild(seat);
        seat.addChild(avatar);
        // Avatar world position (coords[3]) as maintained by
        // updateWorldMatrix; vehicle velocity in coords[2].
        avatar.getObjectCoords().set(3, 100f, 50f, 25f);
        vehicle.getObjectCoords().set(2, 2f, 0f, 0f);

        SLAvatarControl control =
                (SLAvatarControl) unsafe().allocateInstance(SLAvatarControl.class);
        setFieldIn(control, SLAvatarControl.class, "agentPosition", new AgentPosition());
        setFieldIn(control, SLAvatarControl.class, "cammingLock", new Object());
        setFieldIn(control, SLAvatarControl.class, "cameraParams", new CameraParams());
        SLModules modules = (SLModules) unsafe().allocateInstance(SLModules.class);
        setFieldIn(modules, SLModules.class, "avatarControl", control);
        setFieldIn(modules, SLModules.class, "voice", unsafe().allocateInstance(
                com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice.class));
        SLParcelInfo parcel = (SLParcelInfo) unsafe().allocateInstance(SLParcelInfo.class);
        setFieldIn(parcel, SLParcelInfo.class, "agentAvatarLock", new Object());
        parcel.setAgentAvatar(avatar);
        SLGridConnection grid =
                (SLGridConnection) unsafe().allocateInstance(SLGridConnection.class);
        setFieldIn(grid, SLGridConnection.class, "parcelInfo", parcel);
        SLAgentCircuit circuit =
                (SLAgentCircuit) unsafe().allocateInstance(SLAgentCircuit.class);
        setFieldIn(circuit, SLAgentCircuit.class, "modules", modules);
        setFieldIn(circuit, SLCircuit.class, "gridConn", grid);
        setFieldIn(control,
                com.lumiyaviewer.lumiya.slproto.modules.SLModule.class,
                "agentCircuit", circuit);

        java.lang.reflect.Method refresh = SLAgentCircuit.class
                .getDeclaredMethod("refreshAgentAnchorIfAncestor", SLObjectInfo.class);
        refresh.setAccessible(true);

        // Unrelated object: anchor stays invalid.
        refresh.invoke(circuit, new SLObjectPrimInfo());
        assertFalse(control.getAgentPosition().isValid());

        // Vehicle root update: anchor takes avatar world position.
        refresh.invoke(circuit, vehicle);
        LLVector3 pos = control.getAgentPosition().getPosition();
        assertEquals(100f, pos.getX(), 0.001f);
        assertEquals(50f, pos.getY(), 0.001f);
        assertEquals(25f, pos.getZ(), 0.001f);

        // Ride moves: seat update refreshes to the new world spot.
        avatar.getObjectCoords().set(3, 140f, 50f, 25f);
        refresh.invoke(circuit, seat);
        assertEquals(140f, control.getAgentPosition().getPosition().getX(), 0.001f);
    }

    @Test
    public void sourcePins() throws Exception {
        String panel = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/ui/render/GesturePanelView.java")),
                "UTF-8");
        assertTrue(panel.contains("new Switch"));
        assertTrue(panel.contains("setGestureActive"));
        String player = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/slproto/modules/SLGesturePlayer.java")),
                "UTF-8");
        assertTrue(player.contains("inactive_gestures"));
        assertFalse("no diag in clean line", player.contains("AudioDiag"));
        String circuit = new String(Files.readAllBytes(Paths.get(
                "../app/src/main/java/com/lumiyaviewer/lumiya/slproto/SLAgentCircuit.java")),
                "UTF-8");
        int calls = circuit.split("refreshAgentAnchorIfAncestor\\(sLObjectInfo\\)").length - 1;
        assertEquals("ancestor refresh wired in terse+full+compressed", 3, calls);
    }
}
