package com.lumiyaviewer.lumiya.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.opengl.GLES10;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.render.avatar.DrawableHUD;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.backend.RenderBackend;
import com.lumiyaviewer.lumiya.render.caps.GpuCapabilities;
import com.lumiyaviewer.lumiya.render.glres.textures.GLExternalTexture;
import com.lumiyaviewer.lumiya.render.picking.IntersectPickable;
import com.lumiyaviewer.lumiya.render.picking.ObjectIntersectInfo;
import com.lumiyaviewer.lumiya.render.shaders.FXAAProgram;
import com.lumiyaviewer.lumiya.render.shaders.PrimProgram;
import com.lumiyaviewer.lumiya.render.shaders.RawShaderProgram;
import com.lumiyaviewer.lumiya.render.spatial.DrawList;
import com.lumiyaviewer.lumiya.render.spatial.FrustrumInfo;
import com.lumiyaviewer.lumiya.render.spatial.FrustrumPlanes;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex;
import com.lumiyaviewer.lumiya.render.terrain.DrawableTerrainPatch;
import com.lumiyaviewer.lumiya.res.executors.PrimComputeExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLParcelInfo;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.SLParticleSim;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.types.CameraParams;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.opengles.GL10;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.time.DurationKt;

/* JADX INFO: compiled from: WorldViewRenderer.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000 \u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b/\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0007\u0018\u0000 ·\u00012\u00020\u00012\u00020\u0002:\u0002·\u0001B%\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\n¢\u0006\u0002\u0010\u000bJ \u0010`\u001a\u00020a2\u0006\u0010b\u001a\u00020c2\u0006\u0010d\u001a\u00020e2\u0006\u0010f\u001a\u00020gH\u0016J \u0010h\u001a\u00020i2\u0006\u0010b\u001a\u00020c2\u0006\u0010d\u001a\u00020e2\u0006\u0010j\u001a\u00020aH\u0017J\u0006\u0010k\u001a\u00020iJ\u0016\u0010l\u001a\u00020i2\u0006\u0010m\u001a\u00020.2\u0006\u0010n\u001a\u00020.JN\u0010o\u001a\u00020i2\u0006\u0010p\u001a\u00020q2\u0006\u0010r\u001a\u00020&2\u0006\u0010s\u001a\u00020.2\u0006\u0010t\u001a\u00020.2\u0006\u0010u\u001a\u00020.2\u0006\u0010m\u001a\u00020.2\u0006\u0010v\u001a\u00020.2\u0006\u0010w\u001a\u00020&2\u0006\u0010x\u001a\u00020\nJ\u0006\u0010y\u001a\u00020iJ(\u0010z\u001a\u00020i2\u0006\u0010Q\u001a\u00020S2\u0006\u0010{\u001a\u00020|2\u0006\u0010}\u001a\u00020^2\u0006\u0010~\u001a\u00020\u007fH\u0002J\t\u0010\u0080\u0001\u001a\u00020iH\u0002J\u0011\u0010\u0081\u0001\u001a\u00020i2\b\u0010\f\u001a\u0004\u0018\u00010\u000fJ\u0013\u0010\u0082\u0001\u001a\u00020i2\b\u0010\u0083\u0001\u001a\u00030\u0084\u0001H\u0016JS\u0010\u0082\u0001\u001a\u00020i2\n\u0010\u0083\u0001\u001a\u0005\u0018\u00010\u0084\u00012\t\u0010\u0085\u0001\u001a\u0004\u0018\u0001042\t\u0010\u0086\u0001\u001a\u0004\u0018\u00010&2\t\u0010\u0087\u0001\u001a\u0004\u0018\u00010\u00162\t\u0010\u0088\u0001\u001a\u0004\u0018\u00010&2\t\u0010\u0089\u0001\u001a\u0004\u0018\u00010&2\u0007\u0010\u008a\u0001\u001a\u00020\nJ\u0007\u0010\u008b\u0001\u001a\u00020iJ\u0012\u0010\u008c\u0001\u001a\u00020i2\t\u0010\u0085\u0001\u001a\u0004\u0018\u000104J\u0007\u0010\u008d\u0001\u001a\u00020iJ'\u0010\u008e\u0001\u001a\u00020i2\n\u0010\u0083\u0001\u001a\u0005\u0018\u00010\u0084\u00012\u0007\u0010\u008f\u0001\u001a\u00020\n2\u0007\u0010\u0090\u0001\u001a\u00020\nH\u0016J\u001b\u0010\u0091\u0001\u001a\u00020i2\b\u0010\u0083\u0001\u001a\u00030\u0084\u00012\u0006\u0010f\u001a\u00020gH\u0016J$\u0010\u0091\u0001\u001a\u00020i2\n\u0010\u0083\u0001\u001a\u0005\u0018\u00010\u0084\u00012\u0006\u0010f\u001a\u00020g2\u0007\u0010\u0092\u0001\u001a\u00020\u0006J\"\u0010\u0093\u0001\u001a\u00020i2\u0007\u0010\u0094\u0001\u001a\u00020.2\u0007\u0010\u0095\u0001\u001a\u00020.2\u0007\u0010\u0096\u0001\u001a\u00020\u0004J\t\u0010\u0097\u0001\u001a\u00020iH\u0002J\u0010\u0010\u0098\u0001\u001a\u00020i2\u0007\u0010\u0096\u0001\u001a\u00020\u0004J\u0010\u0010\u0099\u0001\u001a\u00020i2\u0007\u0010\u009a\u0001\u001a\u00020\nJ\u0010\u0010\u009b\u0001\u001a\u00020i2\u0007\u0010\u009c\u0001\u001a\u00020\nJ\u0010\u0010\u009d\u0001\u001a\u00020i2\u0007\u0010\u009e\u0001\u001a\u00020\nJ\u0012\u0010\u009f\u0001\u001a\u00020i2\t\u0010 \u0001\u001a\u0004\u0018\u00010\"J\u0019\u0010¡\u0001\u001a\u00020i2\u0007\u0010¢\u0001\u001a\u00020\u00062\u0007\u0010£\u0001\u001a\u00020.J\u0018\u0010¤\u0001\u001a\u00020i2\u0007\u0010¥\u0001\u001a\u00020.2\u0006\u0010n\u001a\u00020.J\u0010\u0010¦\u0001\u001a\u00020i2\u0007\u0010§\u0001\u001a\u00020.J\u0012\u0010¨\u0001\u001a\u00020i2\u0007\u0010©\u0001\u001a\u00020\u0006H\u0002J\u0010\u0010ª\u0001\u001a\u00020i2\u0007\u0010«\u0001\u001a\u00020\u0006J\u0010\u0010¬\u0001\u001a\u00020i2\u0007\u0010\u00ad\u0001\u001a\u00020\u0006J\u001a\u0010®\u0001\u001a\u00020i2\u0006\u0010Q\u001a\u00020S2\u0007\u0010\u0096\u0001\u001a\u00020\u0004H\u0002J\"\u0010¯\u0001\u001a\u00020i2\u0007\u0010°\u0001\u001a\u00020.2\u0007\u0010±\u0001\u001a\u00020.2\u0007\u0010\u0096\u0001\u001a\u00020\u0004J:\u0010²\u0001\u001a\u0004\u0018\u00010\u007f2\u0006\u0010Q\u001a\u00020S2\u0007\u0010°\u0001\u001a\u00020.2\u0007\u0010±\u0001\u001a\u00020.2\b\u0010³\u0001\u001a\u00030´\u00012\t\u0010µ\u0001\u001a\u0004\u0018\u00010\u007fH\u0002J\t\u0010¶\u0001\u001a\u00020iH\u0002R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u000f0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u0004\u0018\u00010\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010!\u001a\u0004\u0018\u00010\"X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020$X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020&X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020&X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020&X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020*X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010+\u001a\u00020,X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010-\u001a\u00020.X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010/\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00100\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00101\u001a\u0004\u0018\u000102X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00103\u001a\u0004\u0018\u000104X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00105\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00106\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00107\u001a\u00020.X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00108\u001a\u00020.X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00109\u001a\u00020.X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010:\u001a\u00020;X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010<\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010=\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010>\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010?\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010@\u001a\u00020,X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010A\u001a\u00020,X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010B\u001a\u00020,X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010C\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010D\u001a\u00020.X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010E\u001a\u00020.X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010F\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010G\u001a\u0004\u0018\u00010HX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010I\u001a\u00020JX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010K\u001a\u0004\u0018\u00010LX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010M\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010N\u001a\u00020OX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010P\u001a\u00020,X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010Q\u001a\b\u0012\u0004\u0012\u00020S0RX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010T\u001a\u00020UX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010V\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010W\u001a\u00020OX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010X\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010Y\u001a\u00020&X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010Z\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010[\u001a\u00020,X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\\\u001a\b\u0012\u0004\u0012\u00020^0]X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010_\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006¸\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/WorldViewRenderer;", "Landroid/opengl/GLSurfaceView$Renderer;", "Landroid/opengl/GLSurfaceView$EGLContextFactory;", "stateHandler", "Landroid/os/Handler;", "requestGL20", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "fontSize", "", "(Landroid/os/Handler;ZLcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;I)V", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "avatarControl", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;", "avatarCountLimit", "cameraParams", "Lcom/lumiyaviewer/lumiya/slproto/types/CameraParams;", "colorbuffers", "", "createdGL30", "currentDrawList", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawList;", "currentFrustrumInfo", "Lcom/lumiyaviewer/lumiya/render/spatial/FrustrumInfo;", "currentFrustrumPlanes", "Lcom/lumiyaviewer/lumiya/render/spatial/FrustrumPlanes;", "displayedHUDid", "drawDistance", "drawListUpdateFrameCount", "drawPickedObject", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "drawingEnabled", "Ljava/util/concurrent/atomic/AtomicBoolean;", "extTextureHitVector", "", "extTextureMatrix", "extTextureResultVector", "firstFrameCount", "Ljava/util/concurrent/atomic/AtomicInteger;", "firstFrameTime", "", "forcedTime", "", "fpsFrameCount", "framebuffers", "gpuCapabilities", "Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities;", "headTransformCompat", "Lcom/lumiyaviewer/lumiya/render/HeadTransformCompat;", "hoverTextEnableHUDs", "hoverTextEnableObjects", "hudOffsetX", "hudOffsetY", "hudScaleFactor", "initSpatialIndexRunnable", "Ljava/lang/Runnable;", "initialUpdateDone", "isFlinging", "isInteracting", "isResponsiveMode", "lastDrawListUpdateTime", "lastFrameTime", "lastParticleStepMs", "needPickObject", "needPickX", "needPickY", "ownAvatarHidden", "parcelInfo", "Lcom/lumiyaviewer/lumiya/slproto/SLParcelInfo;", "particleRenderer", "Lcom/lumiyaviewer/lumiya/render/ParticleRenderer;", "particleSim", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLParticleSim;", "pickHandler", "pickLock", "", "previousFrameTime", "renderContext", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "renderThreadExecutor", "Lcom/lumiyaviewer/lumiya/render/SynchronousExecutor;", "renderbuffers", "responsiveModeLock", "screenshotHandler", "simSunHour", "systemFramebuffer", "thisFrameTime", "touchHUDEvents", "", "Lcom/lumiyaviewer/lumiya/render/TouchHUDEvent;", "touchHandler", "createContext", "Ljavax/microedition/khronos/egl/EGLContext;", "egl10", "Ljavax/microedition/khronos/egl/EGL10;", "eglDisplay", "Ljavax/microedition/khronos/egl/EGLDisplay;", "eglConfig", "Ljavax/microedition/khronos/egl/EGLConfig;", "destroyContext", "", "eglContext", "disableDrawing", "drawCrosshair", "scaleX", "offsetY", "drawExternalTexture", "glExternalTexture", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLExternalTexture;", "texMatrix", TypedValues.CycleType.S_WAVE_OFFSET, "rotX", "rotY", "scaleY", "hitOut", "hitOffset", "enableDrawing", "handleHUDTouch", "drawableHUD", "Lcom/lumiyaviewer/lumiya/render/avatar/DrawableHUD;", "touchHUDEvent", "objectIntersectInfo", "Lcom/lumiyaviewer/lumiya/render/picking/ObjectIntersectInfo;", "initSpatialIndex", "onAgentCircuit", "onDrawFrame", "gl10", "Ljavax/microedition/khronos/opengles/GL10;", "headTransform", "eyeOffset", "viewport", "eyeView", "eyeProjection", "eyeProjectionOffset", "onFinishFrame", "onPrepareFrame", "onRendererShutdown", "onSurfaceChanged", "width", "height", "onSurfaceCreated", "useExternalTextures", "pickObject", "pickX", "pickY", "handler", "processObjectPick", "requestScreenshot", "setAvatarCountLimit", "limit", "setDisplayedHUDid", "id", "setDrawDistance", "distance", "setDrawPickedObject", "objectInfo", "setForcedTime", "enabled", "time", "setHUDOffset", "offsetX", "setHUDScaleFactor", "scale", "setIsFlinging", "flinging", "setIsInteracting", "interacting", "setOwnAvatarHidden", "hidden", "takeScreenshot", "touchHUD", "x", "y", "tryPickObject", "pickable", "Lcom/lumiyaviewer/lumiya/render/picking/IntersectPickable;", "current", "updateResponsive", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WorldViewRenderer implements GLSurfaceView.Renderer, GLSurfaceView.EGLContextFactory {
    private static final int EGL_CONTEXT_CLIENT_VERSION = 12440;
    private static final int EMPTY_FRAMES_COUNT = 1;
    private static final int EXT_TEXTURE_MATRIX = 0;
    private static final int EXT_TEXTURE_MATRIX_EYE = 16;
    private static final int EXT_TEXTURE_MATRIX_INVERSE = 48;
    private static final int EXT_TEXTURE_MATRIX_RESULT = 32;
    private static final int MIN_DRAW_LIST_UPDATE_FRAMES = 4;
    private static final long MIN_DRAW_LIST_UPDATE_INTERVAL = 33 /* BUILD 9.81: was 100; rotation pop-in */;
    public static final int MSG_SCREENSHOT = 5;
    public static final int MSG_SET_PICKED_OBJECT = 1;
    public static final int MSG_SET_TOUCHED_OBJECT = 2;
    public static final int MSG_SHADER_COMPILE_ERROR = 4;
    public static final int MSG_SURFACE_CREATED = 3;
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit;
    private SLAvatarControl avatarControl;
    private int avatarCountLimit;
    /* BUILD 62: the render-scale control's percent, staged in
     * onSurfaceChanged with the actual surface size (PIX). The
     * scaling itself is done by the view (WorldSurfaceView fixes
     * the holder's surface size); the renderer only records the
     * percent it was told. */
    private int renderScalePercent = 100;
    /* BUILD 9.81: monotonic frame-pacing deadline. */
    private long frameDeadlineNs;
    /* BUILD 9.22: frame cap in fps (30 default / 60 / 0 =
     * display rate), pushed from WorldViewActivity.onResume
     * via WorldSurfaceView. Volatile: written on the UI
     * thread, read on the render thread each frame. */
    private volatile int frameCapFps = 30;
    /* BUILD 9.6-diag seam: the framebuffer restore at the
     * empty-first-frame return is an ES2-only call and must
     * never run in a true ES1 basic context. */
    static boolean shouldRestoreFramebuffer(boolean hasGL20) {
        return hasGL20;
    }
    /* BUILD 9.126 occlusion culling scratch (render
     * thread only, grown to the largest draw list).
     * Recomputed from scratch every frame -- no culled
     * state survives into the next frame, so anything
     * that becomes visible draws on the next frame
     * check (OcclusionCull). Null return = toggle OFF
     * or any doubt: exact 9.125 submission. */
    private boolean[] occlusionCulledScratch;
    private boolean[] occlusionExemptScratch;
    private boolean[] occlusionSolidScratch;
    private boolean[] occlusionRectOkScratch;
    private float[][] occlusionBoxScratch;
    private float[] occlusionDistScratch;
    private float[] occlusionRectScratch;
    private int[] occlusionOrderScratch;
    /* BUILD 9.134: per-object solid rejection
     * reasons for the occlusion funnel scan. */
    private int[] occlusionReasonScratch;
    private final float[] occlusionMvp = new float[16];
    /* BUILD 9.131 GC: particle visible-ID set scratch. */
    private HashSet visibleIds9131;
    /* BUILD 9.133: primitive visible-ID set. The
     * 9.131 reuse kept the HashSet object but every
     * frame still allocated a node + boxed Integer
     * per draw-list object/avatar on re-add. */
    private com.lumiyaviewer.lumiya.utils.IntSet9133
            visibleIds9133;

    private boolean[] computeOcclusionCulled(
            RenderContext rc,
            ArrayList<DrawableObject> objects,
            FrustrumInfo frustrumInfo) {
        try {
            if (!GlobalOptions.INSTANCE.getInstance()
                    .occlusionCullingEnabled
                    || objects == null
                    || frustrumInfo == null) {
                return null;
            }
            int n = objects.size();
            if (n == 0) {
                return null;
            }
            if (this.occlusionCulledScratch == null
                    || this.occlusionCulledScratch.length < n) {
                this.occlusionCulledScratch = new boolean[n];
                this.occlusionExemptScratch = new boolean[n];
                this.occlusionSolidScratch = new boolean[n];
                this.occlusionRectOkScratch = new boolean[n];
                this.occlusionBoxScratch = new float[n][];
                for (int i = 0; i < n; i++) {
                    this.occlusionBoxScratch[i] =
                            new float[6];
                }
                this.occlusionDistScratch = new float[n];
                this.occlusionRectScratch =
                        new float[n * 6];
                this.occlusionOrderScratch = new int[n];
                this.occlusionReasonScratch = new int[n];
            }
            if (this.occlusionReasonScratch == null
                    || this.occlusionReasonScratch.length < n) {
                this.occlusionReasonScratch = new int[n];
            }
            /* BUILD 9.137 occlusion carrier: on GL20
             * modelViewMatrix ALREADY holds P*V --
             * RenderContext.setActiveProjectionMatrix
             * loads the projection into the modelView
             * stack and the camera rotations multiply
             * on top (that is why FrustrumInfo's GL20
             * mvpMatrix is the modelView alone).
             * 9.126-9.136 multiplied projection again
             * (P*P*V), so every real box failed
             * projectBox: her scans show exempt +
             * unprojectable == candidates, solid=0,
             * while ~12 objects passed the solid proof.
             * GL20: copy the stack top verbatim.
             * ES1: modelView is camera-only and the
             * projection is separate, so P*V there.
             * Eye-offset path: the eye translation was
             * multiplied onto the same stack, so the
             * copy is that eye's MVP. VR eyeView path
             * never calls this (exact prior path). */
            if (rc.getHasGL20()) {
                System.arraycopy(
                        rc.modelViewMatrix.getMMatrix(),
                        rc.modelViewMatrix.getMTop(),
                        this.occlusionMvp, 0, 16);
            } else {
                android.opengl.Matrix.multiplyMM(
                        this.occlusionMvp, 0,
                        rc.projectionMatrix.getMMatrix(),
                        rc.projectionMatrix.getMTop(),
                        rc.modelViewMatrix.getMMatrix(),
                        rc.modelViewMatrix.getMTop());
            }
            float camX = frustrumInfo.viewX;
            float camY = frustrumInfo.viewY;
            float camZ = frustrumInfo.viewZ;
            for (int i = 0; i < n; i++) {
                DrawableObject obj = objects.get(i);
                boolean exempt = obj == null
                        || obj.occlusionExempt(
                                this.drawPickedObject);
                this.occlusionExemptScratch[i] = exempt;
                if (exempt) {
                    this.occlusionSolidScratch[i] = false;
                    continue;
                }
                float[] box = this.occlusionBoxScratch[i];
                if (!obj.occlusionBox(box)) {
                    this.occlusionExemptScratch[i] = true;
                    this.occlusionSolidScratch[i] = false;
                    continue;
                }
                float dx = (box[0] + box[3]) * 0.5f - camX;
                float dy = (box[1] + box[4]) * 0.5f - camY;
                float dz = (box[2] + box[5]) * 0.5f - camZ;
                this.occlusionDistScratch[i] =
                        dx * dx + dy * dy + dz * dz;
                int reason9134 =
                        obj.occlusionSolidReason9134();
                this.occlusionReasonScratch[i] = reason9134;
                this.occlusionSolidScratch[i] =
                        reason9134 == DrawableObject
                                .OCC_OK_9134;
            }
            com.lumiyaviewer.lumiya.render.spatial
                    .OcclusionCull.compute9134(n,
                    this.occlusionBoxScratch,
                    this.occlusionExemptScratch,
                    this.occlusionSolidScratch,
                    this.occlusionReasonScratch,
                    this.occlusionDistScratch,
                    this.occlusionMvp,
                    this.occlusionCulledScratch,
                    this.occlusionRectScratch,
                    this.occlusionRectOkScratch,
                    this.occlusionOrderScratch);
            return this.occlusionCulledScratch;
        } catch (Throwable t) {
            /* Fail open: any doubt draws everything,
             * exactly as 9.125. */
            return null;
        }
    }
    private final CameraParams cameraParams;
    private int[] colorbuffers;
    private boolean createdGL30;
    private DrawList currentDrawList;
    private FrustrumInfo currentFrustrumInfo;
    private FrustrumPlanes currentFrustrumPlanes;
    private volatile int displayedHUDid;
    private volatile int drawDistance;
    /* BUILD 9.91: projection far plane must follow draw
     * distance changes (Settings/Adaptive) without waiting
     * for a surface resize -- stale far culled everything
     * beyond the old value forever (rez-empty desk D1). */
    private volatile boolean projectionStale = true;
    private int drawListUpdateFrameCount;
    private SLObjectInfo drawPickedObject;
    private final AtomicBoolean drawingEnabled;
    private final float[] extTextureHitVector;
    private final float[] extTextureMatrix;
    private final float[] extTextureResultVector;
    private final AtomicInteger firstFrameCount;
    private long firstFrameTime;
    private final int fontSize;
    private volatile float forcedTime;
    private int fpsFrameCount;
    /* BUILD 9.46: the 10-frame FPS estimate below, kept for
     * the FPS counter overlay (FpsOverlay). Written on the
     * render thread, read on the UI thread. */
    private volatile float currentFps;
    /* BUILD 9.82 ZeroFG phase 1: optional Vulkan presenter sink.
     * Null unless the default-off presenter is active; the frame
     * hook is then one null check. zeroFgFrameDrawn suppresses
     * publishing early-out frames that drew nothing. */
    private volatile ZeroFgFrameSink zeroFgSink;
    private boolean zeroFgFrameDrawn;

    public final void setZeroFgFrameSink(ZeroFgFrameSink sink) {
        ZeroFgFrameSink old = this.zeroFgSink;
        this.zeroFgSink = sink;
        if (old != null && old != sink) {
            old.releaseGl();
        }
    }

    public final float getCurrentFps() {
        return this.currentFps;
    }
    private int[] framebuffers;
    private GpuCapabilities gpuCapabilities;
    private HeadTransformCompat headTransformCompat;
    private boolean hoverTextEnableHUDs;
    private boolean hoverTextEnableObjects;
    private float hudOffsetX;
    private float hudOffsetY;
    private float hudScaleFactor;
    private final Runnable initSpatialIndexRunnable;
    /* BUILD 9.93: initial spatial update completion is
     * per SpatialObjectIndex, not a renderer-lifetime
     * boolean. Returning from chat/main menu can recreate
     * the GLSurfaceView surface while preserving the EGL
     * context: destroyContext/onRendererShutdown does not
     * run, but onSurfaceCreated still builds a fresh
     * RenderContext/DrawableStore/SpatialObjectIndex. The
     * old boolean stayed true, initSpatialIndex returned
     * immediately, completeInitialUpdate was never called
     * on the new index, and its object/terrain/draw-list
     * tasks stayed gated off -- sky only. Identity plus a
     * generation also stops a stale queued/running init
     * from marking a newer surface/circuit done. */
    private volatile SpatialObjectIndex initialUpdateCompletedFor;
    private volatile int initialUpdateGeneration;
    /* BUILD 9.104: sky-only self-heal. Init used to be
     * queued once, on the single pausable PrimCompute
     * geometry thread, behind the whole construction
     * backlog; if parcelInfo/renderContext was not ready
     * at a queue point, or a still-current check failed,
     * nothing ever retried and the new index stayed gated
     * off (sky + particles + HUD at 119 FPS, chat alive,
     * persisting across relogin). Now init runs on the
     * index's spatial thread and onFinishFrame re-queues
     * it (throttled, one in flight) until the current
     * index reports complete. activeInstance lets the
     * dev scan capture this state. */
    public static volatile WorldViewRenderer activeInstance;
    private final java.util.concurrent.atomic.AtomicBoolean
            initialUpdateInFlight =
            new java.util.concurrent.atomic.AtomicBoolean(false);
    private volatile long lastInitialUpdateQueueMs;
    private volatile long lastDrawListWatchdogMs;
    /* BUILD 9.106: conditional watchdog backoff. The
     * 3 s re-walk/rebuild ran even standing still (a
     * periodic hitch). When consecutive watchdog rebuilds
     * see the same frustum and object count, the interval
     * backs off 3 s -> 30 s; any frustum/count change or
     * an empty (sky-only signature) list resets to 3 s,
     * so the vanishing rescue is never weakened. */
    private volatile long watchdogIntervalMs = 3000L;
    private volatile int watchdogLastCount = -1;
    private volatile Object watchdogLastFrustrum;
    private boolean isFlinging;
    private boolean isInteracting;
    private volatile boolean isResponsiveMode;
    private long lastDrawListUpdateTime;
    private long lastFrameTime;
    private long lastParticleStepMs;
    private boolean needPickObject;
    private float needPickX;
    private float needPickY;
    /* BUILD 9.1-diag (touch model): the pending pick is a
     * single-tap pick. Tap picks always deliver their
     * result (message 6), including a miss (null), because
     * the tap's routing decision -- object interacts,
     * avatar/miss deselects -- needs the negative answer
     * the long-press pick never sends. Guarded by pickLock. */
    private boolean pickForTap;
    private boolean ownAvatarHidden;
    private SLParcelInfo parcelInfo;
    private SLVoice voiceModule;
    private float voiceIndicatorDtSeconds = 0.033f;
    private final ParticleRenderer particleRenderer;
    /* BUILD 9.77: TE-glow halo bloom (see GlowPass). */
    private final GlowPass glowPass = new GlowPass();
    /* BUILD 9.95: dynamic lighting + sun shadows. */
    private final LightingPass lightingPass = new LightingPass();
    private SLParticleSim particleSim;
    private Handler pickHandler;
    private final Object pickLock;
    private long previousFrameTime;
    private final AtomicReference<RenderContext> renderContext;
    private final SynchronousExecutor renderThreadExecutor;
    private int[] renderbuffers;
    private final boolean requestGL20;
    private final Object responsiveModeLock;
    private Handler screenshotHandler;
    private float[] simSunHour;
    /* BUILD 9.69: environment transition state
     * (preset-space blend over ~5s on layer/track/
     * mode change; instant on first apply). */
    private com.lumiyaviewer.lumiya.slproto.windlight
            .WindlightPreset envScratch;
    private com.lumiyaviewer.lumiya.slproto.windlight
            .WindlightPreset envFrom;
    private String envTransitionKey;
    private long envTransitionStartMs;
    private long envContextMs;
    private final Handler stateHandler;
    private final int[] systemFramebuffer;
    private long thisFrameTime;
    private final List<TouchHUDEvent> touchHUDEvents;
    private Handler touchHandler;

    public WorldViewRenderer(Handler stateHandler, boolean requestGL20, UserManager userManager, int fontSize) {
        Intrinsics.checkNotNullParameter(stateHandler, "stateHandler");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        this.stateHandler = stateHandler;
        this.requestGL20 = requestGL20;
        this.fontSize = fontSize;
        this.renderThreadExecutor = new SynchronousExecutor();
        this.agentCircuit = new SubscriptionData<>(this.renderThreadExecutor, new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.render.WorldViewRenderer$$ExternalSyntheticLambda0
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                WorldViewRenderer.agentCircuit$lambda$0(WorldViewRenderer.this, (SLAgentCircuit) obj);
            }
        }, null, 4, null);
        this.renderContext = new AtomicReference<>();
        this.particleRenderer = new ParticleRenderer();
        this.drawingEnabled = new AtomicBoolean(true);
        this.firstFrameCount = new AtomicInteger(1);
        this.simSunHour = new float[]{Float.NaN};
        this.forcedTime = Float.NaN;
        this.pickLock = new Object();
        List<TouchHUDEvent> listSynchronizedList = Collections.synchronizedList(new LinkedList());
        Intrinsics.checkNotNullExpressionValue(listSynchronizedList, "synchronizedList(...)");
        this.touchHUDEvents = listSynchronizedList;
        this.drawDistance = 20;
        this.avatarCountLimit = 12;
        this.cameraParams = new CameraParams();
        this.responsiveModeLock = new Object();
        this.hudScaleFactor = 1.0f;
        this.hoverTextEnableHUDs = true;
        this.systemFramebuffer = new int[1];
        this.initSpatialIndexRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.render.WorldViewRenderer$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                WorldViewRenderer.initSpatialIndexRunnable$lambda$1(WorldViewRenderer.this);
            }
        };
        this.extTextureMatrix = new float[64];
        this.extTextureHitVector = new float[]{0.0f, 0.0f, 0.0f, 1.0f};
        this.extTextureResultVector = new float[4];
        this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), userManager.getUserID());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void agentCircuit$lambda$0(WorldViewRenderer this$0, SLAgentCircuit data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onAgentCircuit(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initSpatialIndexRunnable$lambda$1(WorldViewRenderer this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.initSpatialIndex();
    }

    private final void handleHUDTouch(RenderContext renderContext, DrawableHUD drawableHUD, TouchHUDEvent touchHUDEvent, ObjectIntersectInfo objectIntersectInfo) {
        float width = renderContext.viewportRect[2];
        float f3 = ((width / 2.0f) - touchHUDEvent.y) / width;
        float f4 = ((width / 2.0f) - touchHUDEvent.x) / width;
        SLAttachmentPoint attachmentPoint = drawableHUD.getAttachmentPoint();
        float f5 = attachmentPoint.getPosition().getY() + f4;
        float f6 = f3 + attachmentPoint.getPosition().getZ();
        try {
            Handler handler = this.touchHandler;
            if (handler != null) {
                handler.sendMessage(handler.obtainMessage(2, objectIntersectInfo.objInfo));
            }
            this.agentCircuit.get().TouchObjectFace(objectIntersectInfo.objInfo, objectIntersectInfo.intersectInfo.faceID, 0.0f, f5, f6, objectIntersectInfo.intersectInfo.u, objectIntersectInfo.intersectInfo.v, objectIntersectInfo.intersectInfo.s, objectIntersectInfo.intersectInfo.t,
                    objectIntersectInfo.intersectInfo.nx, objectIntersectInfo.intersectInfo.ny, objectIntersectInfo.intersectInfo.nz,
                    objectIntersectInfo.intersectInfo.bx, objectIntersectInfo.intersectInfo.by, objectIntersectInfo.intersectInfo.bz,
                    0.0f, 0.0f, 0.0f);
        } catch (SubscriptionData.DataNotReadyException e) {
            Debug.Warning(e);
        }
    }

    public final void onAgentCircuit(SLAgentCircuit agentCircuit) {
        if (agentCircuit == null) {
            this.avatarControl = null;
            this.parcelInfo = null;
            this.particleSim = null;
            this.voiceModule = null;
            return;
        }
        Debug.Printf("WorldViewRenderer: got new agentCircuit.", new Object[0]);
        SLModules modules = agentCircuit.getModules();
        Intrinsics.checkNotNull(modules);
        this.avatarControl = modules.getAvatarControl();
        this.voiceModule = modules.getVoice();
        SLModules modules2 = agentCircuit.getModules();
        Intrinsics.checkNotNull(modules2);
        this.particleSim = modules2.getParticleSim();
        this.lastParticleStepMs = 0L;
        this.parcelInfo = agentCircuit.getGridConnection().parcelInfo;
        invalidateInitialSpatialUpdate();
        RenderContext rc = this.renderContext.get();
        if (rc != null) {
            SLCaps caps = agentCircuit.getCaps();
            Intrinsics.checkNotNull(caps);
            rc.setMeshCapURL$app_debug(caps.getMeshFetchURL());
            if (this.parcelInfo != null) {
                queueInitSpatialIndex();
            }
        }
    }

    private final void processObjectPick() {
        Handler handler;
        float pickX;
        float pickY = Float.NaN;
        boolean doPick = false;
        boolean forTap = false;
        synchronized (this.pickLock) {
            if (this.needPickObject) {
                this.needPickObject = false;
                pickX = this.needPickX;
                pickY = this.needPickY;
                handler = this.pickHandler;
                forTap = this.pickForTap;
                this.pickForTap = false;
                doPick = true;
            } else {
                handler = null;
                pickX = Float.NaN;
            }
            Unit unit = Unit.INSTANCE;
        }
        RenderContext rc = this.renderContext.get();
        if (!doPick || rc == null) {
            return;
        }
        ObjectIntersectInfo best = null;
        try {
            DrawList drawList = this.currentDrawList;
            if (drawList == null) {
                return;
            }
            for (DrawableObject obj : drawList.objects) {
                Intrinsics.checkNotNull(obj);
                best = tryPickObject(rc, pickX, pickY, obj, best);
            }
            for (DrawableAvatar avatar : drawList.avatars) {
                Intrinsics.checkNotNull(avatar);
                best = tryPickObject(rc, pickX, pickY, avatar, best);
            }
        } catch (Exception e) {
            Debug.Warning(e);
        }
        if (handler == null) {
            return;
        }
        if (forTap) {
            // BUILD 9.1-diag: a tap pick reports EVERY
            // outcome on message 6, miss included (obj is
            // null) -- the tap routing in WorldViewActivity
            // decides interact vs deselect from it. (When
            // the draw list was unavailable above, best is
            // null and the tap reads as a miss: deselect,
            // the pre-9.1 tap outcome.)
            handler.sendMessage(handler.obtainMessage(6, best));
        } else if (best != null) {
            handler.sendMessage(handler.obtainMessage(1, best));
        }
    }

    private final void setIsFlinging(boolean flinging) {
        boolean changed = false;
        synchronized (this.responsiveModeLock) {
            if (this.isFlinging != flinging) {
                this.isFlinging = flinging;
                changed = true;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (changed) {
            updateResponsive();
        }
    }

    private final void takeScreenshot(RenderContext renderContext, Handler handler) {
        int w = renderContext.viewportRect[2];
        int h = renderContext.viewportRect[3];
        DirectByteBuffer directByteBuffer = new DirectByteBuffer(w * h * 4);
        GLES10.glReadPixels(0, 0, w, h, 6408, 5121, directByteBuffer.asByteBuffer());
        Bitmap raw = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Intrinsics.checkNotNullExpressionValue(raw, "createBitmap(...)");
        raw.copyPixelsFromBuffer(directByteBuffer.asByteBuffer());
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565);
        Intrinsics.checkNotNullExpressionValue(bitmap, "createBitmap(...)");
        Canvas canvas = new Canvas(bitmap);
        Matrix matrix = new Matrix();
        matrix.setScale(1.0f, -1.0f);
        matrix.postTranslate(0.0f, h);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setDither(true);
        canvas.drawBitmap(raw, matrix, paint);
        raw.recycle();
        /* BUILD 9.174: no watermark. The captured
         * bitmap previously had the viewer name and
         * the old website stamped into the top-left,
         * so every screenshot HUD save, upload and
         * share carried it. The image is now exactly
         * the rendered frame. */
        handler.sendMessage(handler.obtainMessage(5, bitmap));
    }

    private final ObjectIntersectInfo tryPickObject(RenderContext renderContext, float x, float y, IntersectPickable pickable, ObjectIntersectInfo current) {
        ObjectIntersectInfo result = pickable.PickObject(renderContext, x, y, -0.9f);
        return (result == null || (current != null && result.pickDepth >= current.pickDepth)) ? current : result;
    }

    private final void updateResponsive() {
        boolean wasResponsive;
        boolean nowResponsive;
        synchronized (this.responsiveModeLock) {
            wasResponsive = this.isResponsiveMode;
            nowResponsive = this.isInteracting || this.isFlinging;
            this.isResponsiveMode = nowResponsive;
            Unit unit = Unit.INSTANCE;
        }
        if (wasResponsive != nowResponsive) {
            if (!nowResponsive) {
                PrimComputeExecutor.INSTANCE.getInstance().resume();
            } else {
                PrimComputeExecutor.INSTANCE.getInstance().pause();
            }
        }
    }

    @Override // android.opengl.GLSurfaceView.EGLContextFactory
    public EGLContext createContext(EGL10 egl10, EGLDisplay eglDisplay, EGLConfig eglConfig) {
        Intrinsics.checkNotNullParameter(egl10, "egl10");
        Intrinsics.checkNotNullParameter(eglDisplay, "eglDisplay");
        Intrinsics.checkNotNullParameter(eglConfig, "eglConfig");
        Debug.Printf("EGL: createContext called.", new Object[0]);
        /* BUILD 9.5-diag (Desk A): port of the published 7.9 fix
         * (repo commit 46fe179), which the diag line never had --
         * this method unconditionally created an ES 3.0 context,
         * so a basic (TIER_C, ES 1.x fixed-function) session drew
         * into a context with no fixed-function pipeline and only
         * the dark-blue clear colour rendered (Nessa 2026-12-10:
         * Advanced OFF = blue/blank; same signature as Marcus's
         * issue #4). Basic sessions first attempt an ES 1.x
         * context via the GpuCapabilities seam; on failure they
         * fall through to the previous ES3 attempt (never worse
         * than before). The Advanced path is unchanged. */
        if (!GpuCapabilities.shouldAttemptEs3Context(this.requestGL20)) {
            Debug.Printf("EGL: creating basic 1.x context.", new Object[0]);
            EGLContext basicContext = egl10.eglCreateContext(eglDisplay, eglConfig, EGL10.EGL_NO_CONTEXT, new int[]{EGL_CONTEXT_CLIENT_VERSION, 1, 12344});
            if (basicContext != null && !Intrinsics.areEqual(basicContext, EGL10.EGL_NO_CONTEXT)) {
                this.createdGL30 = false;
                return basicContext;
            }
        }
        Debug.Printf("EGL: creating required 3.0 context.", new Object[0]);
        EGLContext context = egl10.eglCreateContext(eglDisplay, eglConfig, EGL10.EGL_NO_CONTEXT, new int[]{EGL_CONTEXT_CLIENT_VERSION, 3, 12344});
        if (context != null && !Intrinsics.areEqual(context, EGL10.EGL_NO_CONTEXT)) {
            this.createdGL30 = true;
            return context;
        }
        this.createdGL30 = false;
        throw new IllegalStateException("OpenGL ES 3.0 context creation failed (EGL error " + egl10.eglGetError() + ')');
    }

    @Override // android.opengl.GLSurfaceView.EGLContextFactory
    public void destroyContext(EGL10 egl10, EGLDisplay eglDisplay, EGLContext eglContext) {
        Intrinsics.checkNotNullParameter(egl10, "egl10");
        Intrinsics.checkNotNullParameter(eglDisplay, "eglDisplay");
        Intrinsics.checkNotNullParameter(eglContext, "eglContext");
        Debug.Printf("EGL: destroyContext called.", new Object[0]);
        onRendererShutdown();
        if (!egl10.eglDestroyContext(eglDisplay, eglContext)) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("EGLError code %d", Arrays.copyOf(new Object[]{Integer.valueOf(egl10.eglGetError())}, 1));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            throw new RuntimeException(str);
        }
        Debug.Printf("EGL: destroyContext exiting.", new Object[0]);
    }

    public final void disableDrawing() {
        this.drawingEnabled.set(false);
    }

    public final void drawCrosshair(float scaleX, float offsetY) {
        RenderContext rc = this.renderContext.get();
        if (rc == null || rc.getCrosshairTexture() == null) {
            return;
        }
        GLES20.glDisable(2929);
        GLES20.glDisable(2884);
        GLES20.glEnable(3042);
        RenderBackend renderBackend = rc.getRenderBackend();
        RawShaderProgram rawShaderProgram = rc.getRawShaderProgram();
        Intrinsics.checkNotNull(rawShaderProgram);
        renderBackend.useProgram(rawShaderProgram.getHandle());
        GLES20.glActiveTexture(33984);
        rc.getCrosshairTexture().GLDraw();
        rc.getRenderBackend().setUniform1i(rc.getRawShaderProgram().textureSampler, 0);
        android.opengl.Matrix.setIdentityM(this.extTextureMatrix, 0);
        rc.getRenderBackend().setUniformMatrix4fv(rc.getRawShaderProgram().vTextureTransformMatrix, this.extTextureMatrix, 0);
        android.opengl.Matrix.translateM(this.extTextureMatrix, 0, 0.0f, 0.0f, -1.9f);
        android.opengl.Matrix.translateM(this.extTextureMatrix, 16, this.extTextureMatrix, 0, -offsetY, 0.0f, 0.0f);
        android.opengl.Matrix.scaleM(this.extTextureMatrix, 16, scaleX, scaleX, 1.0f);
        android.opengl.Matrix.multiplyMM(this.extTextureMatrix, 32, rc.projectionMatrix.getMMatrix(), rc.projectionMatrix.getMTop(), this.extTextureMatrix, 16);
        rc.getRenderBackend().setUniformMatrix4fv(rc.getRawShaderProgram().uMVPMatrix, this.extTextureMatrix, 32);
        rc.getQuad().DrawSingleQuadShader(rc, rc.getRawShaderProgram().vPosition, rc.getRawShaderProgram().vTexCoord);
    }

    public final void drawExternalTexture(GLExternalTexture glExternalTexture, float[] texMatrix, float offset, float rotX, float rotY, float scaleX, float scaleY, float[] hitOut, int hitOffset) {
        Intrinsics.checkNotNullParameter(glExternalTexture, "glExternalTexture");
        Intrinsics.checkNotNullParameter(texMatrix, "texMatrix");
        Intrinsics.checkNotNullParameter(hitOut, "hitOut");
        RenderContext rc = this.renderContext.get();
        if (rc == null || rc.getExtTextureProgram() == null) {
            return;
        }
        glExternalTexture.update(texMatrix);
        GLES20.glDisable(2929);
        GLES20.glDisable(2884);
        GLES20.glEnable(3042);
        RenderBackend renderBackend = rc.getRenderBackend();
        RawShaderProgram extTextureProgram = rc.getExtTextureProgram();
        Intrinsics.checkNotNull(extTextureProgram);
        renderBackend.useProgram(extTextureProgram.getHandle());
        GLES20.glActiveTexture(33984);
        glExternalTexture.bind();
        rc.getRenderBackend().setUniform1i(rc.getExtTextureProgram().textureSampler, 0);
        rc.getRenderBackend().setUniformMatrix4fv(rc.getExtTextureProgram().vTextureTransformMatrix, texMatrix, 0);
        android.opengl.Matrix.setIdentityM(this.extTextureMatrix, 0);
        android.opengl.Matrix.rotateM(this.extTextureMatrix, 0, -rotX, 1.0f, 0.0f, 0.0f);
        android.opengl.Matrix.rotateM(this.extTextureMatrix, 0, -rotY, 0.0f, 1.0f, 0.0f);
        android.opengl.Matrix.translateM(this.extTextureMatrix, 0, 0.0f, 0.0f, -2.0f);
        android.opengl.Matrix.translateM(this.extTextureMatrix, 16, this.extTextureMatrix, 0, -offset, 0.0f, 0.0f);
        android.opengl.Matrix.scaleM(this.extTextureMatrix, 16, scaleX, scaleY, 1.0f);
        android.opengl.Matrix.multiplyMM(this.extTextureMatrix, 32, rc.projectionMatrix.getMMatrix(), rc.projectionMatrix.getMTop(), this.extTextureMatrix, 16);
        android.opengl.Matrix.invertM(this.extTextureMatrix, 48, this.extTextureMatrix, 32);
        android.opengl.Matrix.multiplyMV(this.extTextureResultVector, 0, this.extTextureMatrix, 48, this.extTextureHitVector, 0);
        hitOut[hitOffset] = this.extTextureResultVector[0];
        hitOut[hitOffset + 1] = this.extTextureResultVector[1];
        rc.getRenderBackend().setUniformMatrix4fv(rc.getExtTextureProgram().uMVPMatrix, this.extTextureMatrix, 32);
        rc.getQuad().DrawSingleQuadShader(rc, rc.getExtTextureProgram().vPosition, rc.getExtTextureProgram().vTexCoord);
    }

    public final void enableDrawing() {
        if (this.drawingEnabled.getAndSet(true)) {
            return;
        }
        this.firstFrameCount.set(1);
    }

    private final void invalidateInitialSpatialUpdate() {
        this.initialUpdateGeneration++;
        this.initialUpdateCompletedFor = null;
    }

    private final boolean initialSpatialUpdateStillCurrent(
            int generation, SLParcelInfo pi, RenderContext rc,
            SpatialObjectIndex spatialObjectIndex) {
        return generation == this.initialUpdateGeneration
                && this.parcelInfo == pi
                && this.renderContext.get() == rc
                && SpatialIndex.INSTANCE.getInstance().getObjectIndex()
                        == spatialObjectIndex;
    }

    /* BUILD 9.104: queue init on the spatial thread;
     * watchdog in onFinishFrame retries until complete. */
    private final void queueInitSpatialIndex() {
        RenderContext rc = this.renderContext.get();
        if (rc == null || this.parcelInfo == null) {
            return;
        }
        SpatialObjectIndex idx =
                rc.getDrawableStore().spatialObjectIndex;
        if (idx == null
                || this.initialUpdateCompletedFor == idx
                || idx.isInitialUpdateCompleted()) {
            if (idx != null && idx.isInitialUpdateCompleted()) {
                this.initialUpdateCompletedFor = idx;
            }
            return;
        }
        if (!this.initialUpdateInFlight.compareAndSet(false, true)) {
            return;
        }
        this.lastInitialUpdateQueueMs = System.currentTimeMillis();
        try {
            idx.executeOnSpatialThread(this.initSpatialIndexRunnable);
        } catch (Throwable t) {
            this.initialUpdateInFlight.set(false);
            Debug.Warning(t);
        }
    }

    private final void initSpatialIndex() {
      try {
        SLParcelInfo pi = this.parcelInfo;
        RenderContext rc = this.renderContext.get();
        if (pi == null || rc == null) {
            return;
        }
        SpatialObjectIndex spatialObjectIndex =
                rc.getDrawableStore().spatialObjectIndex;
        if (spatialObjectIndex == null
                || this.initialUpdateCompletedFor == spatialObjectIndex) {
            return;
        }
        int generation = this.initialUpdateGeneration;
        Debug.Printf("WorldViewRenderer: making new spatial index.", new Object[0]);
        /* BUILD 9.93: exception-isolated initial update.
         * Sky-only sometimes survived relogin for several
         * tries; one throwing root/terrain update must not
         * abort completeInitialUpdate and leave the new
         * index gated off. Later object/terrain updates
         * still route into the completed index. */
        try {
            pi.initSpatialIndex();
        } catch (Throwable t) {
            Debug.Warning(t);
        }
        if (!initialSpatialUpdateStillCurrent(
                generation, pi, rc, spatialObjectIndex)) {
            return;
        }
        try {
            pi.terrainData.updateEntireTerrain();
        } catch (Throwable t) {
            Debug.Warning(t);
        }
        if (!initialSpatialUpdateStillCurrent(
                generation, pi, rc, spatialObjectIndex)) {
            return;
        }
        spatialObjectIndex.completeInitialUpdate();
        if (initialSpatialUpdateStillCurrent(
                generation, pi, rc, spatialObjectIndex)) {
            this.initialUpdateCompletedFor = spatialObjectIndex;
        }
      } finally {
        this.initialUpdateInFlight.set(false);
      }
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onDrawFrame(GL10 gl10) {
        Intrinsics.checkNotNullParameter(gl10, "gl10");
        this.zeroFgFrameDrawn = false;
        onPrepareFrame(null);
        onDrawFrame(gl10, null, null, null, null, null, 0);
        /* BUILD 9.82 ZeroFG phase 1: copy the finished window frame
         * to the Vulkan presenter ring. Mono entry only (Cardboard
         * calls the inner draw directly on its own renderer). */
        ZeroFgFrameSink sink = this.zeroFgSink;
        if (sink != null && this.zeroFgFrameDrawn) {
            RenderContext rc = this.renderContext.get();
            if (rc != null) {
                sink.afterFrame(rc.viewportRect[2], rc.viewportRect[3]);
            }
        }
        onFinishFrame();
    }

    /* JADX WARN: Code duplicated, block: B:136:0x0288  */
    /* JADX WARN: Code duplicated, block: B:140:0x0294 A[Catch: ConcurrentModificationException -> 0x022a, IndexOutOfBoundsException -> 0x0232, all -> 0x05b1, TRY_ENTER, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:143:0x02a3 A[Catch: ConcurrentModificationException -> 0x022a, IndexOutOfBoundsException -> 0x0232, all -> 0x05b1, LOOP:4: B:141:0x029d->B:143:0x02a3, LOOP_END, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:147:0x02b8  */
    /* JADX WARN: Code duplicated, block: B:158:0x02d7 A[Catch: ConcurrentModificationException -> 0x022a, IndexOutOfBoundsException -> 0x0232, all -> 0x05b1, LOOP:5: B:156:0x02d1->B:158:0x02d7, LOOP_END, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:162:0x02e7  */
    /* JADX WARN: Code duplicated, block: B:187:0x0348  */
    /* JADX WARN: Code duplicated, block: B:191:0x0360 A[Catch: ConcurrentModificationException -> 0x022a, IndexOutOfBoundsException -> 0x0232, all -> 0x05b1, TRY_ENTER, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:196:0x0374  */
    /* JADX WARN: Code duplicated, block: B:203:0x0387 A[Catch: ConcurrentModificationException -> 0x022a, IndexOutOfBoundsException -> 0x0232, all -> 0x05b1, LOOP:7: B:201:0x0381->B:203:0x0387, LOOP_END, TRY_ENTER, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:207:0x0395 A[Catch: ConcurrentModificationException -> 0x022a, IndexOutOfBoundsException -> 0x0232, all -> 0x05b1, TRY_ENTER, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:210:0x03a1 A[Catch: ConcurrentModificationException -> 0x022a, IndexOutOfBoundsException -> 0x0232, all -> 0x05b1, LOOP:8: B:208:0x039b->B:210:0x03a1, LOOP_END, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:214:0x03bb A[Catch: ConcurrentModificationException -> 0x04cc, IndexOutOfBoundsException -> 0x04d2, all -> 0x05b1, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:225:0x03e0 A[Catch: ConcurrentModificationException -> 0x03ce, IndexOutOfBoundsException -> 0x03d4, all -> 0x05b1, TRY_ENTER, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:227:0x03e8 A[Catch: ConcurrentModificationException -> 0x04a8, IndexOutOfBoundsException -> 0x04ac, all -> 0x05b1, TRY_ENTER, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:230:0x0401 A[Catch: ConcurrentModificationException -> 0x04a8, IndexOutOfBoundsException -> 0x04ac, all -> 0x05b1, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:232:0x040d A[Catch: ConcurrentModificationException -> 0x04a8, IndexOutOfBoundsException -> 0x04ac, all -> 0x05b1, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:236:0x0435 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:238:0x043d  */
    /* JADX WARN: Code duplicated, block: B:241:0x0445 A[Catch: ConcurrentModificationException -> 0x04c0, IndexOutOfBoundsException -> 0x04c2, all -> 0x05b1, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:242:0x0449 A[Catch: ConcurrentModificationException -> 0x04c0, IndexOutOfBoundsException -> 0x04c2, all -> 0x05b1, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:245:0x045d A[Catch: ConcurrentModificationException -> 0x04c0, IndexOutOfBoundsException -> 0x04c2, all -> 0x05b1, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:246:0x0484  */
    /* JADX WARN: Code duplicated, block: B:247:0x048a  */
    /* JADX WARN: Code duplicated, block: B:248:0x049a  */
    /* JADX WARN: Code duplicated, block: B:253:0x04b0 A[Catch: ConcurrentModificationException -> 0x04c0, IndexOutOfBoundsException -> 0x04c2, all -> 0x05b1, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:286:0x050b A[Catch: all -> 0x05b1, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:292:0x0522 A[Catch: all -> 0x05b1, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:308:0x03da A[EXC_TOP_SPLITTER, PHI: r3
      0x03da: PHI (r3v29 com.lumiyaviewer.lumiya.render.TouchHUDEvent) = (r3v24 com.lumiyaviewer.lumiya.render.TouchHUDEvent), (r3v28 com.lumiyaviewer.lumiya.render.TouchHUDEvent) binds: [B:216:0x03c2, B:217:0x03c4] A[DONT_GENERATE, DONT_INLINE], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:310:0x02fa A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:312:0x0260 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:316:0x0266 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:318:0x020c A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:322:0x01a7 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:329:0x03c4 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:334:0x0228 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:335:0x0223 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:340:0x0274 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:344:0x0377 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:347:0x035a A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:61:0x0188 A[Catch: ConcurrentModificationException -> 0x016b, IndexOutOfBoundsException -> 0x0173, all -> 0x05b1, TRY_ENTER, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:63:0x018c A[Catch: ConcurrentModificationException -> 0x04ec, IndexOutOfBoundsException -> 0x04f9, all -> 0x05b1, TRY_ENTER, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:66:0x019d A[Catch: ConcurrentModificationException -> 0x016b, IndexOutOfBoundsException -> 0x0173, all -> 0x05b1, TRY_ENTER, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:82:0x01e0 A[Catch: ConcurrentModificationException -> 0x01b9, IndexOutOfBoundsException -> 0x01c1, all -> 0x05b1, LOOP:1: B:80:0x01da->B:82:0x01e0, LOOP_END, TRY_ENTER, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:86:0x01f6 A[Catch: ConcurrentModificationException -> 0x01b9, IndexOutOfBoundsException -> 0x01c1, all -> 0x05b1, TRY_ENTER, TRY_LEAVE, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:88:0x01fa A[Catch: ConcurrentModificationException -> 0x04d8, IndexOutOfBoundsException -> 0x04de, all -> 0x05b1, TRY_ENTER, TryCatch #8 {, blocks: (B:4:0x0009, B:8:0x0013, B:15:0x002b, B:17:0x0030, B:19:0x003d, B:21:0x0065, B:23:0x008a, B:25:0x0090, B:27:0x0094, B:29:0x0098, B:31:0x00c4, B:34:0x00dd, B:38:0x0123, B:40:0x012d, B:42:0x013f, B:298:0x05a0, B:47:0x014b, B:53:0x0161, B:279:0x04f2, B:284:0x0505, B:286:0x050b, B:288:0x0511, B:290:0x0515, B:292:0x0522, B:293:0x052d, B:294:0x0594, B:283:0x04ff, B:59:0x017b, B:61:0x0188, B:64:0x0192, B:66:0x019d, B:68:0x01a1, B:71:0x01a7, B:79:0x01c9, B:80:0x01da, B:82:0x01e0, B:84:0x01ea, B:86:0x01f6, B:89:0x0200, B:90:0x0206, B:92:0x020c, B:94:0x021a, B:99:0x0223, B:108:0x023a, B:110:0x0240, B:112:0x0246, B:113:0x0255, B:117:0x0260, B:120:0x0266, B:134:0x0284, B:137:0x0289, B:138:0x028e, B:140:0x0294, B:141:0x029d, B:143:0x02a3, B:144:0x02af, B:145:0x02b4, B:148:0x02b9, B:150:0x02c0, B:153:0x02c5, B:155:0x02cb, B:156:0x02d1, B:158:0x02d7, B:160:0x02e1, B:163:0x02e9, B:164:0x02f4, B:166:0x02fa, B:168:0x0300, B:170:0x0304, B:172:0x0311, B:173:0x0314, B:175:0x0325, B:188:0x034d, B:189:0x035a, B:191:0x0360, B:193:0x036e, B:198:0x0377, B:200:0x037b, B:201:0x0381, B:203:0x0387, B:205:0x0391, B:207:0x0395, B:208:0x039b, B:210:0x03a1, B:212:0x03ac, B:214:0x03bb, B:217:0x03c4, B:223:0x03da, B:225:0x03e0, B:228:0x03eb, B:230:0x0401, B:232:0x040d, B:234:0x042e, B:237:0x0437, B:239:0x043f, B:241:0x0445, B:243:0x0459, B:245:0x045d, B:242:0x0449, B:227:0x03e8, B:253:0x04b0, B:88:0x01fa, B:63:0x018c, B:33:0x00d2, B:35:0x00ef, B:37:0x0118, B:18:0x0036), top: B:305:0x0009 }] */
    /* JADX WARN: Code duplicated, block: B:97:0x0220  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r24v14 */
    /* JADX WARN: Type inference failed for: r24v19 */
    /* JADX WARN: Type inference failed for: r24v20 */
    /* JADX WARN: Type inference failed for: r24v32 */
    /* JADX WARN: Type inference failed for: r24v33 */
    /* JADX WARN: Type inference failed for: r24v34 */
    /* JADX WARN: Type inference failed for: r24v35 */
    /* JADX WARN: Type inference failed for: r24v5 */
    /* JADX WARN: Type inference failed for: r24v7 */
    public final synchronized void onDrawFrame(GL10 gl10, HeadTransformCompat headTransform, float[] eyeOffset, int[] viewport, float[] eyeView, float[] eyeProjection, int eyeProjectionOffset) {
        /* BUILD 9.136 allocation sampling unit:
         * one render frame (dev-enabled only). */
        int sampleToken9136 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_RENDER_FRAME);
        try {
            onDrawFrameBody9136(gl10, headTransform,
                    eyeOffset, viewport, eyeView,
                    eyeProjection, eyeProjectionOffset);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9136);
        }
    }

    private final synchronized void onDrawFrameBody9136(GL10 gl10, HeadTransformCompat headTransform, float[] eyeOffset, int[] viewport, float[] eyeView, float[] eyeProjection, int eyeProjectionOffset) {
        Exception eShared = null;
        boolean z;
        char c = 2;
        boolean z2 = false;
        boolean z3 = false;
        ConcurrentModificationException concurrentModificationException;
        IndexOutOfBoundsException indexOutOfBoundsException;
        boolean z4;
        int r24 = 0;
        boolean z5;
        ArrayList<DrawableObject> arrayList;
        int size;
        int[] iArr;
        int[] iArr2;
        int i = 0;
        boolean z6;
        boolean z7;
        Iterator<DrawableTerrainPatch> it;
        int i2 = 0;
        SLParticleSim sLParticleSim;
        Handler handler;
        SLObjectInfo sLObjectInfo;
        Iterator<DrawableAvatarStub> it2;
        TouchHUDEvent touchHUDEventRemove;
        boolean z8;
        boolean z9;
        DrawableAvatar drawableAvatar;
        DrawableHUD drawableHUD;
        boolean z10;
        ObjectIntersectInfo objectIntersectInfoDraw;
        DrawableHUD drawableHUD2;
        Iterator<DrawableObject> it3;
        boolean z11;
        Iterator<DrawableObject> it4;
        Iterator<DrawableObject> it5;
        char c2;
        WindlightSky windlightSky = null;
        boolean z12;
        if (this.drawingEnabled.get()) {
            RenderContext renderContext = this.renderContext.get();
            if (renderContext == null) {
                return;
            }
            if (eyeView != null && headTransform != null) {
                renderContext.glModelResetIdentity$app_debug();
                if (eyeProjection != null) {
                    renderContext.setActiveProjectionMatrix$app_debug(eyeProjection, eyeProjectionOffset);
                } else {
                    renderContext.setActiveProjectionMatrix$app_debug(renderContext.projectionMatrix);
                }
                renderContext.glModelMultMatrixf(eyeView, 0);
                renderContext.glModelRotatef$app_debug((-headTransform.viewExtraYaw) + 90.0f, 0.0f, 1.0f, 0.0f);
                renderContext.glModelRotatef$app_debug(-90.0f, 1.0f, 0.0f, 0.0f);
                renderContext.glModelTranslatef(-renderContext.frameCamera.getX(), -renderContext.frameCamera.getY(), -renderContext.frameCamera.getZ());
            }
            renderContext.getRenderBackend().beginFrame(renderContext);
            boolean z13 = true;
            if (renderContext.getHasGL20()) {
                if (renderContext.getUseFXAA() && this.framebuffers != null && this.colorbuffers != null) {
                    this.systemFramebuffer[0] = 0;
                    GLES20.glGetIntegerv(36006, this.systemFramebuffer, 0);
                    int[] iArr3 = this.framebuffers;
                    Intrinsics.checkNotNull(iArr3);
                    GLES20.glBindFramebuffer(36160, iArr3[0]);
                    int[] iArr4 = this.colorbuffers;
                    Intrinsics.checkNotNull(iArr4);
                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr4[0]);
                    int[] iArr5 = this.colorbuffers;
                    Intrinsics.checkNotNull(iArr5);
                    GLES20.glFramebufferTexture2D(36160, 36064, LegacyGlesBackend.GL_TEXTURE_2D, iArr5[0], 0);
                    if (viewport != null) {
                        GLES20.glViewport(0, 0, renderContext.viewportRect[2], renderContext.viewportRect[3]);
                    }
                } else if (viewport != null) {
                    GLES20.glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
                }
                GLES20.glEnable(2884);
                /* BUILD 9.190: frame-start cull state;
                 * shadow re-queries once. */
                renderContext.cullShadow9190.invalidate();
                GLES20.glEnable(2929);
                GLES20.glEnable(3042);
                GLES20.glBlendFunc(770, 771);
                GLES20.glClear(256);
            } else {
                GLES10.glEnable(2884);
                GLES10.glEnable(2929);
                GLES10.glEnable(3042);
                GLES10.glEnable(3008);
                GLES10.glAlphaFunc(516, 0.4f);
                GLES10.glBlendFunc(770, 771);
                GLES10.glClear(16640);
                GLES10.glTexEnvf(8960, 8704, 8448.0f);
                if (viewport != null) {
                    GLES10.glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
                }
            }
            int i3 = this.firstFrameCount.get();
            if (i3 > 0) {
                Debug.Log("onDrawFrame: drawing empty first frame!");
                this.firstFrameCount.set(i3 - 1);
                z = false;
            } else {
                z = true;
            }
            if (this.parcelInfo == null || !z) {
                /* BUILD 9.6-diag (Advanced-off crash): this
                 * restore was unconditional. In the pre-9.5
                 * line a basic session still ran in an ES3
                 * context, so glBindFramebuffer existed; 9.5
                 * made basic a true ES1 context, where this
                 * ES2 entry point is the first native call
                 * after the TIER_C session/surface lines in
                 * log _10 and the process died with no Java
                 * marker. Restore only in GL20 sessions. */
                if (shouldRestoreFramebuffer(renderContext.getHasGL20())) {
                    GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                }
                drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                return;
            }
            this.zeroFgFrameDrawn = true;
            try {
                DrawList drawList = this.currentDrawList;
                FrustrumInfo frustrumInfo = this.currentFrustrumInfo;
                if (!this.drawingEnabled.get() || drawList == null || frustrumInfo == null) {
                    c = 2;
                    r24 = 1;
                } else if (eyeView != null || eyeOffset == null) {
                    /* BUILD 9.95: collect local lights and
                     * render the sun shadow map before the
                     * scene pass stages receiver uniforms.
                     * Both default off (exact 9.94); basic
                     * ES1 early-outs inside (zero GLES20). */
                    this.lightingPass.prepare(renderContext, drawList,
                            this.ownAvatarHidden,
                            renderContext.getUseFXAA() && this.framebuffers != null
                                    ? this.framebuffers[0] : 0,
                            viewport != null ? viewport
                                    : renderContext.viewportRect);
                    renderContext.initAllPrimPrograms$app_debug(true);
                    renderContext.setCurPrimProgram(null);
                    if (renderContext.getHasGL20()) {
                        GLES20.glDisable(3042);
                    } else {
                        GLES10.glDisable(3042);
                        GLES10.glDisable(3008);
                    }
                    arrayList = drawList.objects;
                    size = arrayList.size();
                    iArr = drawList.renderPasses;
                    if (iArr == null) {
                        iArr = new int[size];
                    }
                    iArr2 = iArr;
                    renderContext.clearFaceTexture();
                    /* BUILD 9.166 per-pass CPU timing
                     * stamps (Perf9166; submission
                     * time only, no glFinish). */
                    long t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                    /* BUILD 9.106: pass 1 in build-sorted
                     * opaque order (program+texture);
                     * pass 2 below keeps reverse depth. */
                    int[] opaqueOrder = drawList.opaqueOrder;
                    /* BUILD 9.126: occlusion culling,
                     * recomputed this frame (no retained
                     * hidden state; visible-again draws
                     * next frame). Normal view only --
                     * VR eye views keep the exact 9.125
                     * path. Culled objects get
                     * renderPasses 0, so blended pass 2
                     * skips them this frame too; hover
                     * text, picked outline, glow and
                     * particles are separate loops and
                     * untouched (glow/hover/particle
                     * prims are exempt anyway). */
                    boolean[] occlusionCulled9126 =
                            eyeView == null
                            ? computeOcclusionCulled(
                                    renderContext, arrayList,
                                    frustrumInfo)
                            : null;
                    /* BUILD 9.129 cross-object instancing:
                     * repeat groups submit instanced
                     * first (pass 1 is depth-tested
                     * opaque/masked; order state-safe,
                     * the 9.106 opaque-sort argument).
                     * Normal view only, like occlusion;
                     * VR eye, glow, shadow, blended and
                     * HUD/highlight keep the exact prior
                     * path. Null = nothing instanced. */
                    boolean[] instancedDrawn9129 =
                            eyeView == null
                            ? com.lumiyaviewer.lumiya.render
                                    .drawable
                                    .CrossObjectInstancing
                                    .drawPass1(renderContext,
                                            arrayList,
                                            opaqueOrder,
                                            occlusionCulled9126,
                                            iArr2,
                                            this.drawPickedObject)
                            : null;
                    /* BUILD 9.179: static spatial-cell
                     * merged batches (default OFF;
                     * OFF returns before any grouping,
                     * skip or GL work). After occlusion
                     * + instancing so culled/instanced
                     * objects never merge or double
                     * draw; member faces skip in the
                     * per-object loop below. */
                    if (eyeView == null) {
                        com.lumiyaviewer.lumiya.render
                                .drawable
                                .StaticCellMerge9179
                                .frame9179(renderContext,
                                        arrayList,
                                        opaqueOrder,
                                        occlusionCulled9126,
                                        instancedDrawn9129,
                                        this.drawPickedObject);
                    }
                    for (int k = 0; k < size; k++) {
                        i = opaqueOrder != null
                                && k < opaqueOrder.length
                                ? opaqueOrder[k] : k;
                        try {
                            if (occlusionCulled9126 != null
                                    && i < occlusionCulled9126.length
                                    && occlusionCulled9126[i]) {
                                iArr2[i] = 0;
                                continue;
                            }
                            if (instancedDrawn9129 != null
                                    && i < instancedDrawn9129.length
                                    && instancedDrawn9129[i]) {
                                continue;
                            }
                            iArr2[i] = arrayList.get(i).Draw(renderContext, 1);
                        } catch (IndexOutOfBoundsException e) {
                            indexOutOfBoundsException = e;
                            z9 = true;
                            c = 2;
                            z5 = z9;
                            Debug.Warning(indexOutOfBoundsException);
                            r24 = z5 ? 1 : 0;
                            if (renderContext.getHasGL20()) {
                                GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                                if (viewport != null) {
                                    GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                                }
                                GLES20.glDisable(2929);
                                GLES20.glDisable(3042);
                                RenderBackend renderBackend = renderContext.getRenderBackend();
                                FXAAProgram fxaaProgram = renderContext.getFxaaProgram();
                                Intrinsics.checkNotNull(fxaaProgram);
                                renderBackend.useProgram(fxaaProgram.getHandle());
                                int[] iArr6 = this.colorbuffers;
                                Intrinsics.checkNotNull(iArr6);
                                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr6[0]);
                                GLES20.glActiveTexture(33985);
                                int[] iArr7 = this.colorbuffers;
                                Intrinsics.checkNotNull(iArr7);
                                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr7[r24]);
                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                                GLES20.glActiveTexture(33984);
                                renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                            }
                            drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                        } catch (ConcurrentModificationException e2) {
                            concurrentModificationException = e2;
                            z8 = true;
                            c = 2;
                            z4 = z8;
                            Debug.Warning(concurrentModificationException);
                            r24 = z4 ? 1 : 0;
                            if (renderContext.getHasGL20()) {
                                GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                                if (viewport != null) {
                                    GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                                }
                                GLES20.glDisable(2929);
                                GLES20.glDisable(3042);
                                RenderBackend renderBackend2 = renderContext.getRenderBackend();
                                FXAAProgram fxaaProgram2 = renderContext.getFxaaProgram();
                                Intrinsics.checkNotNull(fxaaProgram2);
                                renderBackend2.useProgram(fxaaProgram2.getHandle());
                                int[] iArr8 = this.colorbuffers;
                                Intrinsics.checkNotNull(iArr8);
                                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr8[0]);
                                GLES20.glActiveTexture(33985);
                                int[] iArr9 = this.colorbuffers;
                                Intrinsics.checkNotNull(iArr9);
                                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr9[r24]);
                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                                GLES20.glActiveTexture(33984);
                                renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                            }
                            drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                        }
                    }
                    try {
                        renderContext.setCurPrimProgram(null);
                        renderContext.clearFaceTexture();
                        com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_OPAQUE9166, t9166);
                        t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        DrawableTerrainPatch.INSTANCE.GLPrepare(renderContext);
                        Perf9131.gcIteratorLoops++;
                        for (int ti9131 = 0;
                                ti9131 < drawList.terrain.size();
                                ti9131++) {
                            drawList.terrain.get(ti9131)
                                    .GLDraw(renderContext);
                        }
                        renderContext.setCurPrimProgram(null);
                        renderContext.clearFaceTexture();
                        if (renderContext.getHasGL20()) {
                            GLES20.glEnable(3042);
                        } else {
                            GLES10.glEnable(3042);
                            GLES10.glEnable(3008);
                        }
                        com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_TERRAIN9166, t9166);
                        t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        Perf9131.gcIteratorLoops++;
                        for (int ai9131 = 0;
                                ai9131 < drawList.avatars.size();
                                ai9131++) {
                            DrawableAvatar drawableAvatar2 =
                                    drawList.avatars.get(ai9131);
                            try {
                                if (Intrinsics.areEqual(drawableAvatar2, drawList.myAvatar) || !this.ownAvatarHidden) {
                                    z12 = false;
                                } else {
                                    z12 = true;
                                }
                                /* BUILD 9.202 @showself=n:
                                 * own avatar not drawn.
                                 * @showselfhead=n: own
                                 * avatar hidden when the
                                 * camera is within 0.6 m
                                 * (mouselook-like; Phoenix
                                 * has no head-only draw). */
                                if (Intrinsics.areEqual(drawableAvatar2, drawList.myAvatar)
                                        && (!com.lumiyaviewer.lumiya.slproto.modules.rlv.Perf9199.showSelf9202
                                                || (!com.lumiyaviewer.lumiya.slproto.modules.rlv.Perf9199.showSelfHead9202
                                                        && renderContext.frameCamera.getDistanceTo(renderContext.myAviPosition) < 0.6f))) {
                                    z12 = true;
                                }
                                if (z12) {
                                    z13 = true;
                                } else {
                                    drawableAvatar2.Draw(renderContext);
                                    z13 = true;
                                }
                            } catch (IndexOutOfBoundsException e3) {
                                eShared = e3;
                                indexOutOfBoundsException = (IndexOutOfBoundsException) eShared;
                                c = 2;
                                z5 = true;
                                Debug.Warning(indexOutOfBoundsException);
                                r24 = z5 ? 1 : 0;
                                if (renderContext.getHasGL20()) {
                                    GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                                    if (viewport != null) {
                                        GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                                    }
                                    GLES20.glDisable(2929);
                                    GLES20.glDisable(3042);
                                    RenderBackend renderBackend3 = renderContext.getRenderBackend();
                                    FXAAProgram fxaaProgram3 = renderContext.getFxaaProgram();
                                    Intrinsics.checkNotNull(fxaaProgram3);
                                    renderBackend3.useProgram(fxaaProgram3.getHandle());
                                    int[] iArr10 = this.colorbuffers;
                                    Intrinsics.checkNotNull(iArr10);
                                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr10[0]);
                                    GLES20.glActiveTexture(33985);
                                    int[] iArr11 = this.colorbuffers;
                                    Intrinsics.checkNotNull(iArr11);
                                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr11[r24]);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                                    GLES20.glActiveTexture(33984);
                                    renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                                }
                                drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                            } catch (ConcurrentModificationException e4) {
                                eShared = e4;
                                concurrentModificationException = (ConcurrentModificationException) eShared;
                                c = 2;
                                z4 = true;
                                Debug.Warning(concurrentModificationException);
                                r24 = z4 ? 1 : 0;
                                if (renderContext.getHasGL20()) {
                                    GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                                    if (viewport != null) {
                                        GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                                    }
                                    GLES20.glDisable(2929);
                                    GLES20.glDisable(3042);
                                    RenderBackend renderBackend4 = renderContext.getRenderBackend();
                                    FXAAProgram fxaaProgram4 = renderContext.getFxaaProgram();
                                    Intrinsics.checkNotNull(fxaaProgram4);
                                    renderBackend4.useProgram(fxaaProgram4.getHandle());
                                    int[] iArr12 = this.colorbuffers;
                                    Intrinsics.checkNotNull(iArr12);
                                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr12[0]);
                                    GLES20.glActiveTexture(33985);
                                    int[] iArr13 = this.colorbuffers;
                                    Intrinsics.checkNotNull(iArr13);
                                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr13[r24]);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                                    GLES20.glActiveTexture(33984);
                                    renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                                }
                                drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                            }
                        }
                        com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_AVATAR9166, t9166);
                        t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        try {
                            if (renderContext.getHasGL20() && (windlightSky = renderContext.getWindlightSky()) != null) {
                                windlightSky.GLDraw(renderContext, this.cameraParams.getHeading(), this.cameraParams.getTilt());
                            } else if (!renderContext.getHasGL20() && renderContext.getBasicSky() != null) {
                                // BUILD 9.20: basic ES1 sky (was clear colour only).
                                renderContext.getBasicSky().draw(renderContext, this.cameraParams.getHeading(), this.cameraParams.getTilt());
                            }
                            renderContext.setCurPrimProgram(null);
                            renderContext.clearFaceTexture();
                            com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_SKY9166, t9166);
                        t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        /* BUILD 9.109: blended pass 2 in
                             * per-object camera-depth order
                             * (DrawList.buildAlphaOrder),
                             * not depth-bin reverse. */
                            /* BUILD 9.119: reusable alpha scratch (no per-frame arrays). */
                            int alphaCount9119 = drawList.alphaOrderInto(arrayList, iArr2, frustrumInfo.viewX, frustrumInfo.viewY, frustrumInfo.viewZ);
                            int[] alphaOrder9109 = drawList.alphaScratchOrder();
                            for (int alphaK9109 = 0; alphaK9109 < alphaCount9119; alphaK9109++) {
                                i2 = alphaOrder9109[alphaK9109];
                                try {
                                    c2 = 2;
                                    if ((iArr2[i2] & 2) != 0) {
                                        try {
                                            arrayList.get(i2).Draw(renderContext, 2);
                                        } catch (IndexOutOfBoundsException e5) {
                                            eShared = e5;
                                            indexOutOfBoundsException = (IndexOutOfBoundsException) eShared;
                                            c = c2;
                                            z5 = true;
                                            Debug.Warning(indexOutOfBoundsException);
                                            r24 = z5 ? 1 : 0;
                                            if (renderContext.getHasGL20()) {
                                                GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                                                if (viewport != null) {
                                                    GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                                                }
                                                GLES20.glDisable(2929);
                                                GLES20.glDisable(3042);
                                                RenderBackend renderBackend5 = renderContext.getRenderBackend();
                                                FXAAProgram fxaaProgram5 = renderContext.getFxaaProgram();
                                                Intrinsics.checkNotNull(fxaaProgram5);
                                                renderBackend5.useProgram(fxaaProgram5.getHandle());
                                                int[] iArr14 = this.colorbuffers;
                                                Intrinsics.checkNotNull(iArr14);
                                                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr14[0]);
                                                GLES20.glActiveTexture(33985);
                                                int[] iArr15 = this.colorbuffers;
                                                Intrinsics.checkNotNull(iArr15);
                                                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr15[r24]);
                                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                                                GLES20.glActiveTexture(33984);
                                                renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                                            }
                                            drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                                        } catch (ConcurrentModificationException e6) {
                                            eShared = e6;
                                            concurrentModificationException = (ConcurrentModificationException) eShared;
                                            c = c2;
                                            z4 = true;
                                            Debug.Warning(concurrentModificationException);
                                            r24 = z4 ? 1 : 0;
                                            if (renderContext.getHasGL20()) {
                                                GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                                                if (viewport != null) {
                                                    GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                                                }
                                                GLES20.glDisable(2929);
                                                GLES20.glDisable(3042);
                                                RenderBackend renderBackend6 = renderContext.getRenderBackend();
                                                FXAAProgram fxaaProgram6 = renderContext.getFxaaProgram();
                                                Intrinsics.checkNotNull(fxaaProgram6);
                                                renderBackend6.useProgram(fxaaProgram6.getHandle());
                                                int[] iArr16 = this.colorbuffers;
                                                Intrinsics.checkNotNull(iArr16);
                                                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr16[0]);
                                                GLES20.glActiveTexture(33985);
                                                int[] iArr17 = this.colorbuffers;
                                                Intrinsics.checkNotNull(iArr17);
                                                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr17[r24]);
                                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                                                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                                                GLES20.glActiveTexture(33984);
                                                renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                                            }
                                            drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                                        }
                                    }
                                } catch (IndexOutOfBoundsException e7) {
                                    eShared = e7;
                                    c2 = 2;
                                } catch (ConcurrentModificationException e8) {
                                    eShared = e8;
                                    c2 = 2;
                                }
                            }
                            try {
                                com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_ALPHA9166, t9166);
                        t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        sLParticleSim = this.particleSim;
                                if (sLParticleSim != null) {
                                    this.particleRenderer.draw(renderContext, sLParticleSim);
                                }
                                /* BUILD 9.77: glow halo after particles,
                                 * before screenshot/nametags/HUD, so
                                 * screenshots include it and overlays
                                 * are not haloed. Advanced + selector
                                 * gated inside GlowPass; fail-safe. */
                                this.glowPass.run(renderContext, drawList,
                                        renderContext.getUseFXAA() && this.framebuffers != null
                                                ? this.framebuffers[0] : 0,
                                        renderContext.getUseFXAA() && this.renderbuffers != null
                                                ? this.renderbuffers[0] : 0,
                                        renderContext.viewportRect[2],
                                        renderContext.viewportRect[3]);
                                /* BUILD 9.22: occlusion pass removed. PrepareOcclusionQueries
                                 * disabled the depth test for the whole query draw, so an
                                 * ANY_SAMPLES_PASSED box could never fail against scene
                                 * geometry -- it only ever culled boxes clipped entirely
                                 * off-screen, at the cost of a query + box draw per object
                                 * per frame. Removal cannot hide anything that was drawn:
                                 * DrawableObject.isInvisible was only ever set from this
                                 * pass and now stays false. */
                                handler = this.screenshotHandler;
                                if (handler != null) {
                                    takeScreenshot(renderContext, handler);
                                    this.screenshotHandler = null;
                                }
                                sLObjectInfo = this.drawPickedObject;
                                if (sLObjectInfo != null && !sLObjectInfo.isAvatar()) {
                                    Perf9131.gcIteratorLoops++;
                                    for (int pi9131 = 0;
                                            pi9131 < drawList.objects.size();
                                            pi9131++) {
                                        drawList.objects.get(pi9131)
                                                .DrawIfPicked(renderContext, sLObjectInfo);
                                    }
                                }
                                /* BUILD 9.158: edit gizmo (position
                                 * arrows / rotation circles by mode)
                                 * over the selection highlight. */
                                ObjectEdit9158.drawGizmo9158(
                                        renderContext);
                                if (!renderContext.getHasGL20()) {
                                    GLES10.glMatrixMode(5889);
                                    GLES10.glLoadIdentity();
                                    GLES10.glMatrixMode(LegacyGlesBackend.GL_MODELVIEW);
                                }
                                if (renderContext.getHasGL20()) {
                                    try {
                                        if (!renderContext.getUseFXAA() && this.colorbuffers != null) {
                                            GLES20.glFinish();
                                            int[] iArr18 = this.colorbuffers;
                                            Intrinsics.checkNotNull(iArr18);
                                            try {
                                                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr18[1]);
                                                int[] iArr19 = this.colorbuffers;
                                                Intrinsics.checkNotNull(iArr19);
                                                GLES20.glFramebufferTexture2D(36160, 36064, LegacyGlesBackend.GL_TEXTURE_2D, iArr19[1], 0);
                                                GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
                                                GLES20.glClear(16384);
                                            } catch (IndexOutOfBoundsException e9) {
                                                eShared = e9;
                                                indexOutOfBoundsException = (IndexOutOfBoundsException) eShared;
                                                c = 2;
                                                z5 = true;
                                                Debug.Warning(indexOutOfBoundsException);
                                                r24 = z5 ? 1 : 0;
                                            } catch (ConcurrentModificationException e10) {
                                                eShared = e10;
                                                concurrentModificationException = (ConcurrentModificationException) eShared;
                                                c = 2;
                                                z4 = true;
                                                Debug.Warning(concurrentModificationException);
                                                r24 = z4 ? 1 : 0;
                                            }
                                        }
                                    } catch (IndexOutOfBoundsException e11) {
                                        eShared = e11;
                                    } catch (ConcurrentModificationException e12) {
                                        eShared = e12;
                                    }
                                }
                                renderContext.getQuad().PrepareDrawQuads(renderContext);
                                SLVoice voiceIndicatorVoice1 = this.voiceModule;
                                boolean voiceIndicatorOn1 = voiceIndicatorVoice1 != null && GlobalOptions.INSTANCE.getInstance().voiceIndicatorEnabled;
                                Perf9131.gcIteratorLoops++;
                                for (int ni9131 = 0;
                                        ni9131 < drawList.avatars.size();
                                        ni9131++) {
                                    DrawableAvatar drawableAvatar3 =
                                            drawList.avatars.get(ni9131);
                                    if (Intrinsics.areEqual(drawableAvatar3, drawList.myAvatar) || !this.ownAvatarHidden) {
                                        z11 = false;
                                    } else {
                                        z11 = true;
                                    }
                                    if (Intrinsics.areEqual(drawableAvatar3, drawList.myAvatar)
                                            && !com.lumiyaviewer.lumiya.slproto.modules.rlv.Perf9199.showSelf9202) {
                                        z11 = true;
                                    }
                                    if (!z11) {
                                        drawableAvatar3.DrawNameTag(renderContext);
                                        if (voiceIndicatorOn1) {
                                            drawableAvatar3.DrawVoiceIndicator(renderContext, voiceIndicatorVoice1, this.voiceIndicatorDtSeconds);
                                        }
                                    }
                                }
                                Perf9131.gcIteratorLoops++;
                                for (int si9131 = 0;
                                        si9131 < drawList.avatarStubs.size();
                                        si9131++) {
                                    DrawableAvatarStub voiceIndicatorStub1 =
                                            drawList.avatarStubs.get(si9131);
                                    voiceIndicatorStub1.DrawNameTag(renderContext);
                                    if (voiceIndicatorOn1) {
                                        voiceIndicatorStub1.DrawVoiceIndicator(renderContext, voiceIndicatorVoice1, this.voiceIndicatorDtSeconds);
                                    }
                                }
                                if (this.hoverTextEnableObjects) {
                                    Perf9131.gcIteratorLoops++;
                                    for (int hi9131 = 0;
                                            hi9131 < drawList.objects.size();
                                            hi9131++) {
                                        drawList.objects.get(hi9131)
                                                .DrawHoverText(renderContext, false);
                                    }
                                    /* BUILD 9.179: worn
                                     * hover, mirroring the
                                     * name-tag own-avatar
                                     * rule at this site. */
                                    for (int wi9179 = 0;
                                            wi9179 < drawList.avatars.size();
                                            wi9179++) {
                                        DrawableAvatar wa9179 =
                                                drawList.avatars.get(wi9179);
                                        boolean hide9179 =
                                                !(Intrinsics.areEqual(wa9179, drawList.myAvatar)
                                                        || !this.ownAvatarHidden);
                                        if (!hide9179) {
                                            wa9179.drawAttachmentHoverText9179(renderContext);
                                        }
                                    }
                                }
                                renderContext.getQuad().EndDrawQuads(renderContext);
                                touchHUDEventRemove = null;
                                renderContext.setCurPrimProgram(null);
                                try {
                                    if (this.displayedHUDid == 0) {
                                        c = 2;
                                        r24 = 1;
                                        this.touchHUDEvents.clear();
                                    } else if (this.touchHUDEvents.size() >= 1) {
                                        try {
                                            touchHUDEventRemove = this.touchHUDEvents.remove(0);
                                            try {
                                                if (renderContext.getHasGL20()) {
                                                    GLES20.glClear(256);
                                                    renderContext.initAllPrimPrograms$app_debug(false);
                                                } else {
                                                    GLES10.glClear(256);
                                                }
                                                renderContext.setActiveProjectionMatrix$app_debug(renderContext.projectionHUDMatrix);
                                                renderContext.glModelRotatef$app_debug(90.0f, 0.0f, 1.0f, 0.0f);
                                                renderContext.glModelRotatef$app_debug(-90.0f, 1.0f, 0.0f, 0.0f);
                                                drawableAvatar = drawList.myAvatar;
                                                if (drawableAvatar != null) {
                                                    drawableAvatar.setDisplayedHUDid(this.displayedHUDid);
                                                    drawableHUD = drawableAvatar.getDrawableHUD();
                                                    if (drawableHUD != null) {
                                                        c = 2;
                                                        z10 = true;
                                                        objectIntersectInfoDraw = drawableHUD.Draw(renderContext, this.hudScaleFactor, this.hudOffsetX, this.hudOffsetY, touchHUDEventRemove, false);
                                                        drawableHUD2 = drawableHUD;
                                                        if (objectIntersectInfoDraw != null && touchHUDEventRemove != null) {
                                                            handleHUDTouch(renderContext, drawableHUD2, touchHUDEventRemove, objectIntersectInfoDraw);
                                                        }
                                                        if (renderContext.getHasGL20()) {
                                                            GLES20.glDisable(2929);
                                                        } else {
                                                            GLES10.glDisable(2929);
                                                            GLES10.glMatrixMode(5889);
                                                            GLES10.glLoadIdentity();
                                                            GLES10.glMatrixMode(LegacyGlesBackend.GL_MODELVIEW);
                                                        }
                                                        if (this.hoverTextEnableHUDs) {
                                                            renderContext.getQuad().PrepareDrawQuads(renderContext);
                                                            drawableHUD2.Draw(renderContext, this.hudScaleFactor, this.hudOffsetX, this.hudOffsetY, null, true);
                                                            renderContext.getQuad().EndDrawQuads(renderContext);
                                                            r24 = z10 ? 1 : 0;
                                                        } else {
                                                            r24 = z10 ? 1 : 0;
                                                        }
                                                    } else {
                                                        r24 = 1;
                                                        c = 2;
                                                    }
                                                } else {
                                                    r24 = 1;
                                                    c = 2;
                                                }
                                            } catch (IndexOutOfBoundsException e13) {
                                                eShared = e13;
                                                z7 = true;
                                                c = 2;
                                                z3 = z7;
                                                indexOutOfBoundsException = (IndexOutOfBoundsException) eShared;
                                                z5 = z3;
                                                Debug.Warning(indexOutOfBoundsException);
                                                r24 = z5 ? 1 : 0;
                                            } catch (ConcurrentModificationException e14) {
                                                eShared = e14;
                                                z6 = true;
                                                c = 2;
                                                z2 = z6;
                                                concurrentModificationException = (ConcurrentModificationException) eShared;
                                                z4 = z2;
                                                Debug.Warning(concurrentModificationException);
                                                r24 = z4 ? 1 : 0;
                                            }
                                        } catch (IndexOutOfBoundsException e15) {
                                            indexOutOfBoundsException = e15;
                                            z9 = true;
                                            c = 2;
                                            z5 = z9;
                                            Debug.Warning(indexOutOfBoundsException);
                                            r24 = z5 ? 1 : 0;
                                        } catch (ConcurrentModificationException e16) {
                                            concurrentModificationException = e16;
                                            z8 = true;
                                            c = 2;
                                            z4 = z8;
                                            Debug.Warning(concurrentModificationException);
                                            r24 = z4 ? 1 : 0;
                                        }
                                    } else {
                                        if (renderContext.getHasGL20()) {
                                            GLES20.glClear(256);
                                            renderContext.initAllPrimPrograms$app_debug(false);
                                        } else {
                                            GLES10.glClear(256);
                                        }
                                        renderContext.setActiveProjectionMatrix$app_debug(renderContext.projectionHUDMatrix);
                                        renderContext.glModelRotatef$app_debug(90.0f, 0.0f, 1.0f, 0.0f);
                                        renderContext.glModelRotatef$app_debug(-90.0f, 1.0f, 0.0f, 0.0f);
                                        drawableAvatar = drawList.myAvatar;
                                        if (drawableAvatar != null) {
                                            drawableAvatar.setDisplayedHUDid(this.displayedHUDid);
                                            drawableHUD = drawableAvatar.getDrawableHUD();
                                            if (drawableHUD != null) {
                                                c = 2;
                                                z10 = true;
                                                objectIntersectInfoDraw = drawableHUD.Draw(renderContext, this.hudScaleFactor, this.hudOffsetX, this.hudOffsetY, touchHUDEventRemove, false);
                                                drawableHUD2 = drawableHUD;
                                                if (objectIntersectInfoDraw != null && touchHUDEventRemove != null) {
                                                    handleHUDTouch(renderContext, drawableHUD2, touchHUDEventRemove, objectIntersectInfoDraw);
                                                }
                                                if (renderContext.getHasGL20()) {
                                                    GLES20.glDisable(2929);
                                                } else {
                                                    GLES10.glDisable(2929);
                                                    GLES10.glMatrixMode(5889);
                                                    GLES10.glLoadIdentity();
                                                    GLES10.glMatrixMode(LegacyGlesBackend.GL_MODELVIEW);
                                                }
                                                if (this.hoverTextEnableHUDs) {
                                                    renderContext.getQuad().PrepareDrawQuads(renderContext);
                                                    drawableHUD2.Draw(renderContext, this.hudScaleFactor, this.hudOffsetX, this.hudOffsetY, null, true);
                                                    renderContext.getQuad().EndDrawQuads(renderContext);
                                                    r24 = z10 ? 1 : 0;
                                                } else {
                                                    r24 = z10 ? 1 : 0;
                                                }
                                            } else {
                                                r24 = 1;
                                                c = 2;
                                            }
                                        } else {
                                            r24 = 1;
                                            c = 2;
                                        }
                                    }
                                } catch (IndexOutOfBoundsException e17) {
                                    eShared = e17;
                                    indexOutOfBoundsException = (IndexOutOfBoundsException) eShared;
                                    z5 = z3;
                                    Debug.Warning(indexOutOfBoundsException);
                                    r24 = z5 ? 1 : 0;
                                } catch (ConcurrentModificationException e18) {
                                    eShared = e18;
                                    concurrentModificationException = (ConcurrentModificationException) eShared;
                                    z4 = z2;
                                    Debug.Warning(concurrentModificationException);
                                    r24 = z4 ? 1 : 0;
                                }
                            } catch (IndexOutOfBoundsException e19) {
                                eShared = e19;
                                c = 2;
                                z3 = true;
                                indexOutOfBoundsException = (IndexOutOfBoundsException) eShared;
                                z5 = z3;
                                Debug.Warning(indexOutOfBoundsException);
                                r24 = z5 ? 1 : 0;
                                if (renderContext.getHasGL20()) {
                                    GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                                    if (viewport != null) {
                                        GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                                    }
                                    GLES20.glDisable(2929);
                                    GLES20.glDisable(3042);
                                    RenderBackend renderBackend7 = renderContext.getRenderBackend();
                                    FXAAProgram fxaaProgram7 = renderContext.getFxaaProgram();
                                    Intrinsics.checkNotNull(fxaaProgram7);
                                    renderBackend7.useProgram(fxaaProgram7.getHandle());
                                    int[] iArr110 = this.colorbuffers;
                                    Intrinsics.checkNotNull(iArr110);
                                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr110[0]);
                                    GLES20.glActiveTexture(33985);
                                    int[] iArr111 = this.colorbuffers;
                                    Intrinsics.checkNotNull(iArr111);
                                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr111[r24]);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                                    GLES20.glActiveTexture(33984);
                                    renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                                }
                                drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                            } catch (ConcurrentModificationException e20) {
                                eShared = e20;
                                c = 2;
                                z2 = true;
                                concurrentModificationException = (ConcurrentModificationException) eShared;
                                z4 = z2;
                                Debug.Warning(concurrentModificationException);
                                r24 = z4 ? 1 : 0;
                                if (renderContext.getHasGL20()) {
                                    GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                                    if (viewport != null) {
                                        GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                                    }
                                    GLES20.glDisable(2929);
                                    GLES20.glDisable(3042);
                                    RenderBackend renderBackend8 = renderContext.getRenderBackend();
                                    FXAAProgram fxaaProgram8 = renderContext.getFxaaProgram();
                                    Intrinsics.checkNotNull(fxaaProgram8);
                                    renderBackend8.useProgram(fxaaProgram8.getHandle());
                                    int[] iArr112 = this.colorbuffers;
                                    Intrinsics.checkNotNull(iArr112);
                                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr112[0]);
                                    GLES20.glActiveTexture(33985);
                                    int[] iArr113 = this.colorbuffers;
                                    Intrinsics.checkNotNull(iArr113);
                                    GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr113[r24]);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                                    GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                                    GLES20.glActiveTexture(33984);
                                    renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                                }
                                drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                            }
                        } catch (IndexOutOfBoundsException e21) {
                            eShared = e21;
                            c = 2;
                        } catch (ConcurrentModificationException e22) {
                            eShared = e22;
                            c = 2;
                        }
                    } catch (IndexOutOfBoundsException e23) {
                        eShared = e23;
                        z7 = z13;
                    } catch (ConcurrentModificationException e24) {
                        eShared = e24;
                        z6 = z13;
                    }
                } else {
                    try {
                        renderContext.glModelTranslatef(eyeOffset[0], eyeOffset[1], eyeOffset[2]);
                    /* BUILD 9.95: collect local lights and
                     * render the sun shadow map before the
                     * scene pass stages receiver uniforms.
                     * Both default off (exact 9.94); basic
                     * ES1 early-outs inside (zero GLES20). */
                    this.lightingPass.prepare(renderContext, drawList,
                            this.ownAvatarHidden,
                            renderContext.getUseFXAA() && this.framebuffers != null
                                    ? this.framebuffers[0] : 0,
                            viewport != null ? viewport
                                    : renderContext.viewportRect);
                        renderContext.initAllPrimPrograms$app_debug(true);
                        renderContext.setCurPrimProgram(null);
                        if (renderContext.getHasGL20()) {
                            GLES20.glDisable(3042);
                        } else {
                            GLES10.glDisable(3042);
                            GLES10.glDisable(3008);
                        }
                        arrayList = drawList.objects;
                        size = arrayList.size();
                        iArr = drawList.renderPasses;
                        if (iArr == null) {
                            iArr = new int[size];
                        }
                        iArr2 = iArr;
                        renderContext.clearFaceTexture();
                        long t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        /* BUILD 9.126: occlusion culling
                         * for the offset eye too -- the
                         * modelView already carries the
                         * eye translation, so the MVP is
                         * this eye's. Recomputed per
                         * frame; no retained state. */
                        boolean[] occlusionCulled9126b =
                                computeOcclusionCulled(
                                        renderContext,
                                        arrayList,
                                        frustrumInfo);
                        while (i < size) {
                            if (occlusionCulled9126b != null
                                    && i < occlusionCulled9126b.length
                                    && occlusionCulled9126b[i]) {
                                iArr2[i] = 0;
                            } else {
                                iArr2[i] = arrayList.get(i).Draw(renderContext, 1);
                            }
                            i++;
                        }
                        renderContext.setCurPrimProgram(null);
                        renderContext.clearFaceTexture();
                        com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_OPAQUE9166, t9166);
                        t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        DrawableTerrainPatch.INSTANCE.GLPrepare(renderContext);
                        Perf9131.gcIteratorLoops++;
                        for (int ti9131 = 0;
                                ti9131 < drawList.terrain.size();
                                ti9131++) {
                            drawList.terrain.get(ti9131)
                                    .GLDraw(renderContext);
                        }
                        renderContext.setCurPrimProgram(null);
                        renderContext.clearFaceTexture();
                        if (renderContext.getHasGL20()) {
                            GLES20.glEnable(3042);
                        } else {
                            GLES10.glEnable(3042);
                            GLES10.glEnable(3008);
                        }
                        com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_TERRAIN9166, t9166);
                        t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        Perf9131.gcIteratorLoops++;
                        for (int ai9131 = 0;
                                ai9131 < drawList.avatars.size();
                                ai9131++) {
                            DrawableAvatar drawableAvatar2 =
                                    drawList.avatars.get(ai9131);
                            if (Intrinsics.areEqual(drawableAvatar2, drawList.myAvatar)) {
                                z12 = false;
                            } else {
                                z12 = false;
                            }
                            if (z12) {
                                drawableAvatar2.Draw(renderContext);
                                z13 = true;
                            } else {
                                z13 = true;
                            }
                        }
                        com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_AVATAR9166, t9166);
                        t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        if (renderContext.getHasGL20()) {
                            windlightSky.GLDraw(renderContext, this.cameraParams.getHeading(), this.cameraParams.getTilt());
                        } else if (renderContext.getBasicSky() != null) {
                            renderContext.getBasicSky().draw(renderContext, this.cameraParams.getHeading(), this.cameraParams.getTilt());
                        }
                        renderContext.setCurPrimProgram(null);
                        renderContext.clearFaceTexture();
                        com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_SKY9166, t9166);
                        t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        /* BUILD 9.109: blended pass 2 in
                         * per-object camera-depth order. */
int alphaCount9119b = drawList.alphaOrderInto(arrayList, iArr2, frustrumInfo.viewX, frustrumInfo.viewY, frustrumInfo.viewZ);
                        int[] alphaOrder9109b = drawList.alphaScratchOrder();
                        for (int alphaK9109b = 0; alphaK9109b < alphaCount9119b; alphaK9109b++) {
                            i2 = alphaOrder9109b[alphaK9109b];
                            c2 = 2;
                            arrayList.get(i2).Draw(renderContext, 2);
                        }
                        com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_ALPHA9166, t9166);
                        t9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
                        sLParticleSim = this.particleSim;
                        if (sLParticleSim != null) {
                            this.particleRenderer.draw(renderContext, sLParticleSim);
                        }
                        /* BUILD 9.22: occlusion pass removed (see the note at the
                         * other former query site). */
                        handler = this.screenshotHandler;
                        if (handler != null) {
                            takeScreenshot(renderContext, handler);
                            this.screenshotHandler = null;
                        }
                        sLObjectInfo = this.drawPickedObject;
                        if (sLObjectInfo != null) {
                            Perf9131.gcIteratorLoops++;
                            for (int pi9131 = 0;
                                    pi9131 < drawList.objects.size();
                                    pi9131++) {
                                drawList.objects.get(pi9131)
                                        .DrawIfPicked(renderContext, sLObjectInfo);
                            }
                        }
                        /* BUILD 9.158: edit gizmo (position
                         * arrows / rotation circles by mode)
                         * over the selection highlight. */
                        ObjectEdit9158.drawGizmo9158(
                                renderContext);
                        if (!renderContext.getHasGL20()) {
                            GLES10.glMatrixMode(5889);
                            GLES10.glLoadIdentity();
                            GLES10.glMatrixMode(LegacyGlesBackend.GL_MODELVIEW);
                        }
                        if (renderContext.getHasGL20()) {
                            if (!renderContext.getUseFXAA()) {
                            }
                        }
                        renderContext.getQuad().PrepareDrawQuads(renderContext);
                        SLVoice voiceIndicatorVoice2 = this.voiceModule;
                        boolean voiceIndicatorOn2 = voiceIndicatorVoice2 != null && GlobalOptions.INSTANCE.getInstance().voiceIndicatorEnabled;
                        Perf9131.gcIteratorLoops++;
                        for (int ni9131 = 0;
                                ni9131 < drawList.avatars.size();
                                ni9131++) {
                            DrawableAvatar drawableAvatar3 =
                                    drawList.avatars.get(ni9131);
                            if (Intrinsics.areEqual(drawableAvatar3, drawList.myAvatar)) {
                                z11 = false;
                            } else {
                                z11 = false;
                            }
                            if (!z11) {
                                drawableAvatar3.DrawNameTag(renderContext);
                                if (voiceIndicatorOn2) {
                                    drawableAvatar3.DrawVoiceIndicator(renderContext, voiceIndicatorVoice2, this.voiceIndicatorDtSeconds);
                                }
                            }
                        }
                        Perf9131.gcIteratorLoops++;
                        for (int si9131 = 0;
                                si9131 < drawList.avatarStubs.size();
                                si9131++) {
                            DrawableAvatarStub voiceIndicatorStub2 =
                                    drawList.avatarStubs.get(si9131);
                            voiceIndicatorStub2.DrawNameTag(renderContext);
                            if (voiceIndicatorOn2) {
                                voiceIndicatorStub2.DrawVoiceIndicator(renderContext, voiceIndicatorVoice2, this.voiceIndicatorDtSeconds);
                            }
                        }
                        if (this.hoverTextEnableObjects) {
                            Perf9131.gcIteratorLoops++;
                            for (int hi9131 = 0;
                                    hi9131 < drawList.objects.size();
                                    hi9131++) {
                                drawList.objects.get(hi9131)
                                        .DrawHoverText(renderContext, false);
                            }
                            /* BUILD 9.179: worn hover;
                             * name tags draw for every
                             * avatar at this site. */
                            for (int wi9179 = 0;
                                    wi9179 < drawList.avatars.size();
                                    wi9179++) {
                                drawList.avatars.get(wi9179)
                                        .drawAttachmentHoverText9179(renderContext);
                            }
                        }
                        renderContext.getQuad().EndDrawQuads(renderContext);
                        touchHUDEventRemove = null;
                        renderContext.setCurPrimProgram(null);
                        if (this.displayedHUDid == 0) {
                            c = 2;
                            r24 = 1;
                            this.touchHUDEvents.clear();
                        } else if (this.touchHUDEvents.size() >= 1) {
                            touchHUDEventRemove = this.touchHUDEvents.remove(0);
                            if (renderContext.getHasGL20()) {
                                GLES20.glClear(256);
                                renderContext.initAllPrimPrograms$app_debug(false);
                            } else {
                                GLES10.glClear(256);
                            }
                            renderContext.setActiveProjectionMatrix$app_debug(renderContext.projectionHUDMatrix);
                            renderContext.glModelRotatef$app_debug(90.0f, 0.0f, 1.0f, 0.0f);
                            renderContext.glModelRotatef$app_debug(-90.0f, 1.0f, 0.0f, 0.0f);
                            drawableAvatar = drawList.myAvatar;
                            if (drawableAvatar != null) {
                                drawableAvatar.setDisplayedHUDid(this.displayedHUDid);
                                drawableHUD = drawableAvatar.getDrawableHUD();
                                if (drawableHUD != null) {
                                    c = 2;
                                    z10 = true;
                                    objectIntersectInfoDraw = drawableHUD.Draw(renderContext, this.hudScaleFactor, this.hudOffsetX, this.hudOffsetY, touchHUDEventRemove, false);
                                    drawableHUD2 = drawableHUD;
                                    if (objectIntersectInfoDraw != null && touchHUDEventRemove != null) {
                                        handleHUDTouch(renderContext, drawableHUD2, touchHUDEventRemove, objectIntersectInfoDraw);
                                    }
                                    if (renderContext.getHasGL20()) {
                                        GLES20.glDisable(2929);
                                    } else {
                                        GLES10.glDisable(2929);
                                        GLES10.glMatrixMode(5889);
                                        GLES10.glLoadIdentity();
                                        GLES10.glMatrixMode(LegacyGlesBackend.GL_MODELVIEW);
                                    }
                                    if (this.hoverTextEnableHUDs) {
                                        renderContext.getQuad().PrepareDrawQuads(renderContext);
                                        drawableHUD2.Draw(renderContext, this.hudScaleFactor, this.hudOffsetX, this.hudOffsetY, null, true);
                                        renderContext.getQuad().EndDrawQuads(renderContext);
                                        r24 = z10 ? 1 : 0;
                                    } else {
                                        r24 = z10 ? 1 : 0;
                                    }
                                } else {
                                    r24 = 1;
                                    c = 2;
                                }
                            } else {
                                r24 = 1;
                                c = 2;
                            }
                        } else {
                            if (renderContext.getHasGL20()) {
                                GLES20.glClear(256);
                                renderContext.initAllPrimPrograms$app_debug(false);
                            } else {
                                GLES10.glClear(256);
                            }
                            renderContext.setActiveProjectionMatrix$app_debug(renderContext.projectionHUDMatrix);
                            renderContext.glModelRotatef$app_debug(90.0f, 0.0f, 1.0f, 0.0f);
                            renderContext.glModelRotatef$app_debug(-90.0f, 1.0f, 0.0f, 0.0f);
                            drawableAvatar = drawList.myAvatar;
                            if (drawableAvatar != null) {
                                drawableAvatar.setDisplayedHUDid(this.displayedHUDid);
                                drawableHUD = drawableAvatar.getDrawableHUD();
                                if (drawableHUD != null) {
                                    c = 2;
                                    z10 = true;
                                    objectIntersectInfoDraw = drawableHUD.Draw(renderContext, this.hudScaleFactor, this.hudOffsetX, this.hudOffsetY, touchHUDEventRemove, false);
                                    drawableHUD2 = drawableHUD;
                                    if (objectIntersectInfoDraw != null && touchHUDEventRemove != null) {
                                        handleHUDTouch(renderContext, drawableHUD2, touchHUDEventRemove, objectIntersectInfoDraw);
                                    }
                                    if (renderContext.getHasGL20()) {
                                        GLES20.glDisable(2929);
                                    } else {
                                        GLES10.glDisable(2929);
                                        GLES10.glMatrixMode(5889);
                                        GLES10.glLoadIdentity();
                                        GLES10.glMatrixMode(LegacyGlesBackend.GL_MODELVIEW);
                                    }
                                    if (this.hoverTextEnableHUDs) {
                                        renderContext.getQuad().PrepareDrawQuads(renderContext);
                                        drawableHUD2.Draw(renderContext, this.hudScaleFactor, this.hudOffsetX, this.hudOffsetY, null, true);
                                        renderContext.getQuad().EndDrawQuads(renderContext);
                                        r24 = z10 ? 1 : 0;
                                    } else {
                                        r24 = z10 ? 1 : 0;
                                    }
                                } else {
                                    r24 = 1;
                                    c = 2;
                                }
                            } else {
                                r24 = 1;
                                c = 2;
                            }
                        }
                    } catch (IndexOutOfBoundsException e25) {
                        indexOutOfBoundsException = e25;
                        c = 2;
                        z5 = true;
                        Debug.Warning(indexOutOfBoundsException);
                        r24 = z5 ? 1 : 0;
                        if (renderContext.getHasGL20()) {
                            GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                            if (viewport != null) {
                                GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                            }
                            GLES20.glDisable(2929);
                            GLES20.glDisable(3042);
                            RenderBackend renderBackend9 = renderContext.getRenderBackend();
                            FXAAProgram fxaaProgram9 = renderContext.getFxaaProgram();
                            Intrinsics.checkNotNull(fxaaProgram9);
                            renderBackend9.useProgram(fxaaProgram9.getHandle());
                            int[] iArr114 = this.colorbuffers;
                            Intrinsics.checkNotNull(iArr114);
                            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr114[0]);
                            GLES20.glActiveTexture(33985);
                            int[] iArr115 = this.colorbuffers;
                            Intrinsics.checkNotNull(iArr115);
                            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr115[r24]);
                            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                            GLES20.glActiveTexture(33984);
                            renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                        }
                        drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                    } catch (ConcurrentModificationException e26) {
                        concurrentModificationException = e26;
                        c = 2;
                        z4 = true;
                        Debug.Warning(concurrentModificationException);
                        r24 = z4 ? 1 : 0;
                        if (renderContext.getHasGL20()) {
                            GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                            if (viewport != null) {
                                GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                            }
                            GLES20.glDisable(2929);
                            GLES20.glDisable(3042);
                            RenderBackend renderBackend10 = renderContext.getRenderBackend();
                            FXAAProgram fxaaProgram10 = renderContext.getFxaaProgram();
                            Intrinsics.checkNotNull(fxaaProgram10);
                            renderBackend10.useProgram(fxaaProgram10.getHandle());
                            int[] iArr116 = this.colorbuffers;
                            Intrinsics.checkNotNull(iArr116);
                            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr116[0]);
                            GLES20.glActiveTexture(33985);
                            int[] iArr117 = this.colorbuffers;
                            Intrinsics.checkNotNull(iArr117);
                            GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr117[r24]);
                            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                            GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                            GLES20.glActiveTexture(33984);
                            renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                        }
                        drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
                    }
                }
            } catch (IndexOutOfBoundsException e27) {
                eShared = e27;
                c = 2;
                z3 = true;
            } catch (ConcurrentModificationException e28) {
                eShared = e28;
                c = 2;
                z2 = true;
            }
            long tFxaa9166 = com.lumiyaviewer.lumiya.render.Perf9166.now9166();
            if (renderContext.getHasGL20() && renderContext.getUseFXAA() && this.colorbuffers != null) {
                GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
                if (viewport != null) {
                    GLES20.glViewport(viewport[0], viewport[r24], viewport[c], viewport[3]);
                }
                GLES20.glDisable(2929);
                GLES20.glDisable(3042);
                RenderBackend renderBackend11 = renderContext.getRenderBackend();
                FXAAProgram fxaaProgram11 = renderContext.getFxaaProgram();
                Intrinsics.checkNotNull(fxaaProgram11);
                renderBackend11.useProgram(fxaaProgram11.getHandle());
                int[] iArr118 = this.colorbuffers;
                Intrinsics.checkNotNull(iArr118);
                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr118[0]);
                GLES20.glActiveTexture(33985);
                int[] iArr119 = this.colorbuffers;
                Intrinsics.checkNotNull(iArr119);
                GLES20.glBindTexture(LegacyGlesBackend.GL_TEXTURE_2D, iArr119[r24]);
                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10240, 9728);
                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10241, 9728);
                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10242, 33071);
                GLES20.glTexParameteri(LegacyGlesBackend.GL_TEXTURE_2D, 10243, 33071);
                GLES20.glActiveTexture(33984);
                renderContext.getQuad().DrawSingleQuadShader(renderContext, renderContext.getFxaaProgram().vPosition, renderContext.getFxaaProgram().vTexCoord);
                com.lumiyaviewer.lumiya.render.Perf9166.notePass9166(com.lumiyaviewer.lumiya.render.Perf9166.PASS_FXAA9166,
                        tFxaa9166);
            }
            drawRlvEffects9202(renderContext);
                            renderContext.getRenderBackend().endFrame(renderContext);
        }
    }

    public final void onFinishFrame() {
        /* BUILD 9.114: close the frame timing sample
         * with this frame's draw-list sizes before the
         * list reference is dropped. */
        DrawList finishedList = this.currentDrawList;
        FrameStats.INSTANCE.frameEnd(System.nanoTime(),
                finishedList == null ? -1
                        : finishedList.objects.size(),
                finishedList == null ? -1
                        : finishedList.avatars.size(),
                finishedList == null ? -1
                        : finishedList.avatarStubs.size(),
                finishedList == null ? -1
                        : finishedList.terrain.size());
        this.currentDrawList = null;
        /* BUILD 9.189 dev wait split: finishTail =
         * draw-list update + watchdog after the
         * FrameStats stamp (Perf9189, dev only). */
        long tFinish9189 = com.lumiyaviewer.lumiya
                .render.Perf9189.dumpEnabled9189
                ? System.nanoTime() : 0L;
        RenderContext rc = this.renderContext.get();
        if (rc == null) {
            if (tFinish9189 != 0L) {
                long now9189 = System.nanoTime();
                com.lumiyaviewer.lumiya.render
                        .Perf9189.noteWaitPart9189(0,
                                now9189 - tFinish9189);
                com.lumiyaviewer.lumiya.render
                        .Perf9189.noteFinishEnd9189(
                                now9189);
            }
            return;
        }
        if ((this.previousFrameTime > this.lastDrawListUpdateTime + MIN_DRAW_LIST_UPDATE_INTERVAL || this.drawListUpdateFrameCount <= 0) && rc.getDrawableStore().spatialObjectIndex.updateDrawListIfNeeded()) {
            this.lastDrawListUpdateTime = this.previousFrameTime;
            this.drawListUpdateFrameCount = 2; /* BUILD 9.81: was 4 */
        }
        if (this.drawListUpdateFrameCount > 0) {
            this.drawListUpdateFrameCount--;
        }
        /* BUILD 9.104 watchdog: never let a surface/circuit
         * sit sky-only because its one init queueing was
         * lost, gated, or stranded behind geometry work;
         * and periodically re-request a frustum re-walk so
         * a consumed/latched draw-list request cannot leave
         * the world vanished while standing still. */
        long nowMs = System.currentTimeMillis();
        /* BUILD 9.196 governor sample (throttled
         * inside Perf9196, allocation-free,
         * fail-open on any unmeasured input) and
         * watchdog cap so the draw list cannot
         * sit stale for the 30 s backoff while
         * overloaded. Not engaged = exact prior. */
        try {
            Runtime rt9196 = Runtime.getRuntime();
            long max9196 = rt9196.maxMemory();
            int heapPct9196 = max9196 > 0L
                    ? (int) ((rt9196.totalMemory()
                            - rt9196.freeMemory())
                            * 100L / max9196)
                    : -1;
            int queue9196 = -1;
            try {
                queue9196 = PrimComputeExecutor
                        .INSTANCE.getInstance()
                        .getQueue().size();
            } catch (Throwable ignored9196) {
            }
            Perf9196.sample9196(nowMs,
                    this.currentFps, heapPct9196,
                    queue9196);
        } catch (Throwable ignored9196) {
        }
        this.watchdogIntervalMs = Perf9196
                .watchdogInterval9196(
                        this.watchdogIntervalMs);
        SpatialObjectIndex idx =
                rc.getDrawableStore().spatialObjectIndex;
        if (idx != null && !idx.isInitialUpdateCompleted()) {
            if (nowMs - this.lastInitialUpdateQueueMs > 500L) {
                queueInitSpatialIndex();
            }
        } else if (idx != null
                && nowMs - this.lastDrawListWatchdogMs
                        > this.watchdogIntervalMs) {
            this.lastDrawListWatchdogMs = nowMs;
            int count = idx.getObjectsInFrustrum() == null
                    ? 0 : idx.getObjectsInFrustrum()
                            .objects.size();
            Object frustrum = idx.getFrustrumInfo();
            if (count == 0
                    || count != this.watchdogLastCount
                    || frustrum != this.watchdogLastFrustrum) {
                this.watchdogIntervalMs = 3000L;
            } else {
                this.watchdogIntervalMs = Math.min(30000L,
                        this.watchdogIntervalMs * 2L);
            }
            this.watchdogLastCount = count;
            this.watchdogLastFrustrum = frustrum;
            idx.requestDrawListRebuild();
        }
        if (tFinish9189 != 0L) {
            long now9189 = System.nanoTime();
            com.lumiyaviewer.lumiya.render.Perf9189
                    .noteWaitPart9189(0,
                            now9189 - tFinish9189);
            com.lumiyaviewer.lumiya.render.Perf9189
                    .noteFinishEnd9189(now9189);
            com.lumiyaviewer.lumiya.render.Perf9189
                    .sampleGc9189();
        }
    }

    /* JADX WARN: Code duplicated, block: B:65:0x022d  */
    public final void onPrepareFrame(HeadTransformCompat headTransform) {
        RenderContext rc;
        FrustrumInfo frustrumInfo;
        DrawList drawList;
        long j;
        this.headTransformCompat = headTransform;
        /* BUILD 9.189 dev wait split: presentIdle
         * (finish end -> here: swap/vsync/
         * scheduling), queuedTasks (render-thread
         * queued work), prepareHead (rest until
         * paceStart). Dev only (Perf9189). */
        long tPrep9189 = com.lumiyaviewer.lumiya
                .render.Perf9189.dumpEnabled9189
                ? System.nanoTime() : 0L;
        if (tPrep9189 != 0L) {
            com.lumiyaviewer.lumiya.render.Perf9189
                    .notePrepareStart9189(tPrep9189);
        }
        this.renderThreadExecutor.runQueuedTasks();
        long queued9189 = 0L;
        if (tPrep9189 != 0L) {
            queued9189 = System.nanoTime()
                    - tPrep9189;
            com.lumiyaviewer.lumiya.render.Perf9189
                    .noteWaitPart9189(1, queued9189);
        }
        if (this.drawingEnabled.get() && (rc = this.renderContext.get()) != null) {
            /* BUILD 9.81: monotonic deadline pacing (see
             * RenderSettings.frameDeadlineNs). Stamp AFTER
             * the sleep so FPS measures presented cadence;
             * at cap 30 the counter will read a true ~30
             * instead of the old alternating ~40. */
            long nowNs = System.nanoTime();
            /* BUILD 9.114: frame timing stamps (see
             * FrameStats); pace start before the cap
             * sleep, render start after it. */
            if (tPrep9189 != 0L) {
                com.lumiyaviewer.lumiya.render
                        .Perf9189.noteWaitPart9189(2,
                                nowNs - tPrep9189
                                        - queued9189);
            }
            FrameStats.INSTANCE.paceStart(nowNs);
            long deadlineNs = RenderSettings.frameDeadlineNs(
                    this.frameDeadlineNs, nowNs, this.frameCapFps);
            long sleepNs = RenderSettings.frameSleepNs(
                    deadlineNs, nowNs);
            if (sleepNs > 0L) {
                try {
                    Thread.sleep(sleepNs / 1000000L,
                            (int) (sleepNs % 1000000L));
                } catch (InterruptedException e) {
                }
            }
            this.frameDeadlineNs = deadlineNs;
            FrameStats.INSTANCE.renderStart(System.nanoTime());
            long currentTimeMillis = System.currentTimeMillis();
            long elapsed = currentTimeMillis - this.previousFrameTime;
            this.previousFrameTime = currentTimeMillis;
            this.voiceIndicatorDtSeconds = elapsed <= 0 || elapsed > 1000 ? 0.033f : Math.min(elapsed, 250L) / 1000.0f;
            this.thisFrameTime = currentTimeMillis - this.firstFrameTime;
            this.fpsFrameCount++;
            if (this.fpsFrameCount >= 10) {
                this.fpsFrameCount = 0;
                if (this.thisFrameTime != this.lastFrameTime) {
                    this.currentFps = 10000.0f / (this.thisFrameTime - this.lastFrameTime);
                    Debug.Printf("Renderer: FPS %.2f frame time %d", Float.valueOf(this.currentFps), Long.valueOf(this.thisFrameTime - this.lastFrameTime));
                    this.lastFrameTime = this.thisFrameTime;
                }
            }
            TextureMemoryTracker.releaseFrameMemory();
            rc.clearFrameKeeps$app_debug();
            /* BUILD 9.77 glow fix: fullbright/glow sample
             * live per frame like physics. */
            rc.refreshLiveGlowSettings();
            rc.getGlResourceManager().Cleanup();
            rc.frameCount++;
            /* BUILD 9.125: rotate draw-call counters. */
            com.lumiyaviewer.lumiya.render.drawable
                    .DrawBatching.beginFrame();
            /* BUILD 9.168: rotate avatar-pass
             * counters. */
            com.lumiyaviewer.lumiya.render.Perf9168
                    .beginFrame9168();
            /* BUILD 9.169: rotate opaque-pass
             * counters. */
            com.lumiyaviewer.lumiya.render.Perf9169
                    .beginFrame9169();
            /* BUILD 9.170: rotate glow/avatar
             * counters. */
            com.lumiyaviewer.lumiya.render.Perf9170
                    .beginFrame9170();
            /* BUILD 9.171: rotate avatar/impostor
             * counters. */
            com.lumiyaviewer.lumiya.render.Perf9171
                    .beginFrame9171();
            /* BUILD 9.172: rotate impostor-gate
             * counters. */
            com.lumiyaviewer.lumiya.render.Perf9172
                    .beginFrame9172();
            /* BUILD 9.173: rotate grouped-rigged
             * counters. */
            com.lumiyaviewer.lumiya.render.Perf9173
                    .beginFrame9173();
            /* BUILD 9.189: rotate subset/fallback
             * counters. */
            com.lumiyaviewer.lumiya.render.Perf9189
                    .beginFrame9189();
            /* BUILD 9.174: rotate census counters
             * (dev probe; no-op fold when off). */
            com.lumiyaviewer.lumiya.render.Perf9174
                    .beginFrame9174();
            /* BUILD 9.126: rotate occlusion counters. */
            com.lumiyaviewer.lumiya.render.spatial
                    .OcclusionCull.beginFrame();
            /* BUILD 9.129: rotate instancing counters. */
            com.lumiyaviewer.lumiya.render.drawable
                    .CrossObjectInstancing.beginFrame();
            /* BUILD 9.179: rotate merged-batch
             * counters. */
            com.lumiyaviewer.lumiya.render.Perf9179
                    .beginFrame9179();
            /* BUILD 9.22: occlusion queries removed (see the
             * note at the former query sites) -- nothing to
             * process here any more. */
            if (this.projectionStale && rc.aspectRatio > 0.0f) {
                this.projectionStale = false;
                float tanHalf91 = ((float) Math.tan((((double) rc.FOVAngle) * 3.141592653589793d) / 360.0d)) * 0.5f;
                rc.projectionMatrix.reset();
                rc.projectionMatrix.glFrustumf((-rc.aspectRatio) * tanHalf91, rc.aspectRatio * tanHalf91, -tanHalf91, tanHalf91, 0.5f, Math.max(1, this.drawDistance));
                rc.setDrawDistance(this.drawDistance);
                this.currentFrustrumInfo = null;
            }
            rc.glModelResetIdentity$app_debug();
            rc.setActiveProjectionMatrix$app_debug(rc.projectionMatrix);
            SLAvatarControl avatarCtrl = this.avatarControl;
            if (avatarCtrl != null) {
                if (headTransform != null) {
                    avatarCtrl.getVRCamera(headTransform, rc.myAviPosition, this.cameraParams);
                    setIsFlinging(false);
                } else {
                    setIsFlinging(avatarCtrl.getAgentAndCameraPosition(rc.myAviPosition, this.cameraParams));
                }
            }
            /* BUILD 9.202 RLV camera: FOV force/
             * min/max, avatar-distance and origin
             * (focus) distance clamps, eye/focus
             * offsets, setcam_focus. All no-ops
             * when no modifier is set. */
            applyRlvCamera9202(rc);
            rc.frameCamera.set(this.cameraParams.getPosition());
            if (headTransform != null) {
                rc.glModelMultMatrixf(headTransform.headTransformMatrix, 0);
                rc.glModelRotatef$app_debug((-headTransform.viewExtraYaw) + 90.0f, 0.0f, 1.0f, 0.0f);
                rc.glModelRotatef$app_debug(-90.0f, 1.0f, 0.0f, 0.0f);
            } else {
                rc.glModelRotatef$app_debug(-90.0f, 1.0f, 0.0f, 0.0f);
                float tilt = this.cameraParams.getTilt();
                if (!(tilt == 0.0f)) {
                    rc.glModelRotatef$app_debug(tilt, 1.0f, 0.0f, 0.0f);
                }
                rc.glModelRotatef$app_debug((-this.cameraParams.getHeading()) + 90.0f, 0.0f, 0.0f, 1.0f);
            }
            rc.glModelTranslatef(-rc.frameCamera.getX(), -rc.frameCamera.getY(), -rc.frameCamera.getZ());
            if (rc.getHasGL20()) {
                frustrumInfo = new FrustrumInfo(rc.frameCamera.getX(), rc.frameCamera.getY(), rc.frameCamera.getZ(), this.drawDistance, rc.modelViewMatrix.getMMatrix(), rc.modelViewMatrix.getMTop());
            } else {
                frustrumInfo = new FrustrumInfo(rc.frameCamera.getX(), rc.frameCamera.getY(), rc.frameCamera.getZ(), this.drawDistance, rc.modelViewMatrix.getMMatrix(), rc.modelViewMatrix.getMTop(), rc.projectionMatrix.getMMatrix(), rc.projectionMatrix.getMTop());
            }
            FrustrumInfo frustrumInfo2 = frustrumInfo;
            if (!Objects.equal(this.currentFrustrumInfo, frustrumInfo2)) {
                this.currentFrustrumInfo = frustrumInfo2;
                FrustrumInfo frustrumInfo3 = this.currentFrustrumInfo;
                Intrinsics.checkNotNull(frustrumInfo3);
                FrustrumPlanes planes = new FrustrumPlanes(frustrumInfo3.mvpMatrix);
                this.currentFrustrumPlanes = planes;
                SpatialObjectIndex spatialObjectIndex = rc.getDrawableStore().spatialObjectIndex;
                FrustrumInfo frustrumInfo4 = this.currentFrustrumInfo;
                Intrinsics.checkNotNull(frustrumInfo4);
                spatialObjectIndex.setViewport(frustrumInfo4, planes);
            }
            rc.runLoadQueue$app_debug(this.isResponsiveMode);
            SLParcelInfo pi = this.parcelInfo;
            if (pi != null) {
                rc.underWater = pi.terrainData.isUnderWater(rc.frameCamera.getZ());
                rc.setWaterTime((this.thisFrameTime % ((long) DurationKt.NANOS_IN_MILLIS)) / 1000.0f);
                /* BUILD 9.69: environment applies on
                 * every tier (basic ES1 included - CPU
                 * math only; the GL20 gate froze the
                 * basic sky at the noon default).
                 * "region" = shared environment (parcel
                 * override over region EEP, EEP clock,
                 * altitude tracks), shared day until it
                 * lands / no cap; numeric = fixed preset
                 * time; "shared" = legacy cycle; preset:
                 * = bundled Firestorm sky. Local choices
                 * still override parcel (ENV_LOCAL).
                 * Changes blend over ~5s in preset
                 * space (Firestorm transition). */
                {
                    float forced = this.forcedTime;
                    if (Float.isNaN(forced)) {
                        pi.getSunHour(this.simSunHour,
                                Float.isNaN(this.simSunHour[0]));
                    } else {
                        this.simSunHour[0] = forced;
                    }
                    float sunHour = Float.isNaN(
                            this.simSunHour[0])
                            ? 0.5f : this.simSunHour[0];
                    String envMode = GlobalOptions.INSTANCE
                            .getInstance().environmentMode;
                    /* BUILD 9.202 @setenv=n: local
                     * environment choice does not
                     * apply; region environment is
                     * used until released. Stored
                     * preference untouched. */
                    if (com.lumiyaviewer.lumiya.slproto
                            .modules.rlv.Perf9199
                            .setEnvLocked9202) {
                        envMode = "region";
                    }
                    if (this.envScratch == null) {
                        this.envScratch = new com
                                .lumiyaviewer.lumiya.slproto
                                .windlight.WindlightPreset();
                        this.envFrom = new com
                                .lumiyaviewer.lumiya.slproto
                                .windlight.WindlightPreset();
                    }
                    com.lumiyaviewer.lumiya.slproto.windlight
                            .WindlightPreset target =
                            this.envScratch;
                    boolean envApplied = false;
                    String envKey = String.valueOf(envMode);
                    com.lumiyaviewer.lumiya.slproto.windlight
                            .EnvironmentManager envMgr = com
                            .lumiyaviewer.lumiya.slproto
                            .windlight.EnvironmentManager
                            .INSTANCE;
                    SLAgentCircuit circuit = null;
                    try {
                        circuit = this.agentCircuit.get();
                    } catch (Exception ignored) {
                    }
                    if (circuit != null) {
                        /* Parcel poll: change-only inside
                         * the manager, self-healing across
                         * TP/region change. */
                        int parcelId = -1;
                        int envVersion = -1;
                        java.util.UUID parcelOwner = null;
                        boolean groupOwned = false;
                        Boolean allowOverride = null;
                        String parcelName = "";
                        try {
                            com.lumiyaviewer.lumiya.slproto
                                    .modules.SLMinimap minimap =
                                    circuit.getModules()
                                            .getMinimap();
                            parcelId = minimap
                                    .getAgentParcelID();
                            com.lumiyaviewer.lumiya.slproto
                                    .users.ParcelData pd =
                                    minimap.getAgentParcelData();
                            if (pd != null) {
                                envVersion = pd
                                        .getParcelEnvironmentVersion();
                                parcelOwner = pd.getOwnerID();
                                groupOwned = pd
                                        .getIsGroupOwnedField();
                                allowOverride = pd
                                        .getRegionAllowEnvironmentOverride();
                                parcelName = pd.getName();
                                if (parcelId < 0) {
                                    parcelId = pd.getParcelID();
                                }
                            }
                        } catch (Exception ignored) {
                        }
                        long nowMs = System
                                .currentTimeMillis();
                        boolean refreshLook =
                                nowMs - this.envContextMs
                                        >= 1000L;
                        if (refreshLook) {
                            this.envContextMs = nowMs;
                        }
                        envMgr.updateContext(
                                circuit.getCaps()
                                        .getCapability(
                                        SLCaps.SLCapability
                                                .ExtEnvironment),
                                parcelId, envVersion,
                                circuit.getIsEstateManager(),
                                circuit.getCircuitInfo() != null
                                        ? circuit
                                                .getCircuitInfo()
                                                .agentID
                                        : null,
                                parcelOwner, groupOwned,
                                allowOverride, parcelName,
                                refreshLook
                                        ? rc.getWindlightPreset()
                                        : null);
                    }
                    if ("region".equals(envMode)) {
                        float altitude = rc.myAviPosition
                                .getZ();
                        envApplied = envMgr.applyShared(
                                target, sunHour, forced,
                                altitude,
                                System.currentTimeMillis()
                                        / 1000L);
                        envKey += ":" + envMgr
                                .getLastAppliedKey();
                    } else if (envMode != null
                            && envMode.startsWith("preset:")) {
                        envApplied = rc.windlightDay
                                .applyNamedPreset(target,
                                        envMode.substring(7));
                    } else if (envMode != null
                            && !"shared".equals(envMode)) {
                        try {
                            rc.windlightDay.InterpolatePreset(
                                    target,
                                    Float.parseFloat(envMode));
                            envApplied = true;
                        } catch (NumberFormatException e) {
                            envApplied = false;
                        }
                    }
                    if (!envApplied) {
                        rc.windlightDay.InterpolatePreset(
                                target, sunHour);
                        envKey += ":shared";
                    }
                    /* Transition blend. */
                    com.lumiyaviewer.lumiya.slproto.windlight
                            .WindlightPreset live =
                            rc.getWindlightPreset();
                    long nowMs = System.currentTimeMillis();
                    if (this.envTransitionKey == null) {
                        live.copyFrom(target);
                        this.envTransitionKey = envKey;
                        this.envTransitionStartMs = nowMs;
                    } else {
                        if (!envKey.equals(
                                this.envTransitionKey)) {
                            this.envFrom.copyFrom(live);
                            this.envTransitionKey = envKey;
                            this.envTransitionStartMs = nowMs;
                        }
                        float t = (nowMs
                                - this.envTransitionStartMs)
                                / 5000.0f;
                        if (t >= 1.0f) {
                            live.copyFrom(target);
                        } else {
                            live.setByInterpolation(
                                    this.envFrom, target,
                                    Math.max(0.0f, t));
                        }
                    }
                }
            }
            /* BUILD 9.44 (FPS audit #3): keep the spatial
             * index's picked prim current for the per-object
             * cull exemption (identity-checked inside; a
             * change forces one draw-list rebuild). */
            rc.getDrawableStore().spatialObjectIndex.setPickedObject(this.drawPickedObject);
            this.currentDrawList = rc.getDrawableStore().spatialObjectIndex.getObjectsInFrustrum();
            DrawList drawList2 = this.currentDrawList;
            if (drawList2 != null) {
                LLVector3 camera = rc.frameCamera;
                FrustrumPlanes planes2 = this.currentFrustrumPlanes;
                if (planes2 == null) {
                    FrustrumInfo it = this.currentFrustrumInfo;
                    planes2 = it != null ? new FrustrumPlanes(it.mvpMatrix) : null;
                }
                SLObjectInfo pickedObj = this.drawPickedObject;
                Perf9131.gcIteratorLoops++;
                for (int ani9131 = 0;
                        ani9131 < drawList2.avatars.size();
                        ani9131++) {
                    DrawableAvatar avatar =
                            drawList2.avatars.get(ani9131);
                    boolean isHidden = Intrinsics.areEqual(avatar, drawList2.myAvatar) && this.ownAvatarHidden;
                    if (isHidden) {
                        avatarCtrl = avatarCtrl;
                    } else {
                        boolean isPickedFocal = pickedObj != null && Intrinsics.areEqual(avatar.avatarObject, pickedObj);
                        avatar.RunAnimationsThrottled(rc, planes2, camera.getX(), camera.getY(), camera.getZ(), isPickedFocal);
                        drawList2 = drawList2;
                        frustrumInfo2 = frustrumInfo2;
                        camera = camera;
                        avatarCtrl = avatarCtrl;
                        pi = pi;
                    }
                }
                drawList = drawList2;
            } else {
                drawList = drawList2;
            }
            SLParticleSim sim = this.particleSim;
            if (sim != null) {
                if (this.lastParticleStepMs == 0) {
                    j = 33;
                } else {
                    j = currentTimeMillis - this.lastParticleStepMs;
                }
                long dtMs = j;
                this.lastParticleStepMs = currentTimeMillis;
                float pixelMeterRatio = rc.viewportRect[3] / (((float) Math.tan(Math.toRadians(((double) rc.FOVAngle) / 2.0d))) * 2.0f);
                // BUILD 9.41: own-avatar position so worn
                // emitters follow the drawn attachment.
                if (Perf9131.gcEnabled()) {
                    /* BUILD 9.133: primitive visible-ID
                     * set -- no HashSet node or boxed
                     * Integer per object/avatar per
                     * frame. Contents identical to the
                     * 9.132 set (same ids, duplicates
                     * collapse); sim only reads it. */
                    if (this.visibleIds9133 == null) {
                        this.visibleIds9133 =
                            new com.lumiyaviewer.lumiya
                                .utils.IntSet9133(1024);
                        Perf9131.gcScratchAlloc++;
                    } else {
                        Perf9131.gcScratchReuse++;
                    }
                    com.lumiyaviewer.lumiya.utils
                            .IntSet9133 visible =
                            this.visibleIds9133;
                    visible.clear();
                    if (drawList != null) {
                        Perf9131.gcIteratorLoops += 2;
                        for (int vi9133 = 0;
                                vi9133 < drawList.objects
                                        .size();
                                vi9133++) {
                            visible.add(drawList.objects
                                    .get(vi9133)
                                    .getObjInfo()
                                    .getLocalID());
                        }
                        for (int vi9133 = 0;
                                vi9133 < drawList.avatars
                                        .size();
                                vi9133++) {
                            visible.add(drawList.avatars
                                    .get(vi9133)
                                    .avatarObject
                                    .getLocalID());
                        }
                    }
                    Perf9133.visibleIdFrames++;
                    Perf9133.visibleIdEntries +=
                            visible.size();
                    sim.step(dtMs / 1000.0f, visible,
                            rc.frameCamera,
                            pixelMeterRatio,
                            rc.myAviPosition);
                } else {
                    /* Toggle OFF: exact 9.132 path
                     * (fresh HashSet, boxed adds). */
                    HashSet visible = new HashSet();
                    if (drawList != null) {
                        Perf9131.gcIteratorLoops += 2;
                        for (int vi9131 = 0;
                                vi9131 < drawList.objects
                                        .size();
                                vi9131++) {
                            visible.add(Integer.valueOf(
                                    drawList.objects
                                            .get(vi9131)
                                            .getObjInfo()
                                            .getLocalID()));
                        }
                        for (int vi9131 = 0;
                                vi9131 < drawList.avatars
                                        .size();
                                vi9131++) {
                            visible.add(Integer.valueOf(
                                    drawList.avatars
                                            .get(vi9131)
                                            .avatarObject
                                            .getLocalID()));
                        }
                    }
                    sim.step(dtMs / 1000.0f, visible,
                            rc.frameCamera,
                            pixelMeterRatio,
                            rc.myAviPosition);
                }
            }
            processObjectPick();
        }
    }

    public final void onRendererShutdown() {
        ZeroFgFrameSink sink = this.zeroFgSink;
        if (sink != null) {
            sink.onContextLost();
        }
        PrimComputeExecutor.INSTANCE.getInstance().resume();
        SpatialIndex.INSTANCE.getInstance().DisableObjectIndex(this);
        RenderContext rc = this.renderContext.getAndSet(null);
        if (rc != null) {
            rc.stopLoadQueue$app_debug();
            rc.clearFrameKeeps$app_debug();
            /* BUILD 9.73: clear per-store strong caches
             * before Flush (dead-context handle defence). */
            rc.getDrawableStore().clearAllCaches();
            Debug.Printf("EGL: destroyContext: calling Flush().", new Object[0]);
            rc.getGlResourceManager().Flush();
            Debug.Printf("EGL: destroyContext: returned from Flush().", new Object[0]);
        }
        TextureMemoryTracker.releaseAllFrameMemory();
        Debug.Printf("EGL: destroyContext: calling eglDestroyContext ().", new Object[0]);
        invalidateInitialSpatialUpdate();
        TextureMemoryTracker.clearActiveRenderer(this);
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceChanged(GL10 gl10, int width, int height) {
        /* BUILD 9.84: GL swap interval stays 1 with the presenter
         * active (presenter thread owns FIFO pacing), so a recreated
         * EGL surface needs no sink pacing reapply. */
        int i;
        int i2;
        RenderContext rc = this.renderContext.get();
        if (rc == null) {
            return;
        }
        rc.viewportRect[0] = 0;
        rc.viewportRect[1] = 0;
        rc.viewportRect[2] = width;
        rc.viewportRect[3] = height;
        /* BUILD 9.2-diag (landscape staging): the size
         * the renderer was actually handed, with the
         * aspect it derives below, into the DiagLog file
         * -- the build-62 scale line is Debug.Printf and
         * never reaches the file Nessa can send, so the
         * 9.1 log carried no surface geometry at all.
         * Fires on surface (re)creation only, including
         * the landscape size after a rotation. */
        /* BUILD 63: keep the text compensation factor in step with
         * the surface size it was just given (see RenderContext). */
        rc.textScaleFactor = RenderSettings.textScaleFactor(this.renderScalePercent);
        if (rc.getHasGL20()) {
            GLES20.glViewport(0, 0, width, height);
            if (rc.getUseFXAA()) {
                this.systemFramebuffer[0] = 0;
                GLES20.glGetIntegerv(36006, this.systemFramebuffer, 0);
                int[] iArr = this.framebuffers;
                Intrinsics.checkNotNull(iArr);
                GLES20.glBindFramebuffer(36160, iArr[0]);
                int[] it = this.renderbuffers;
                if (it != null) {
                    GLES20.glDeleteRenderbuffers(1, it, 0);
                }
                this.renderbuffers = null;
                int[] it2 = this.colorbuffers;
                if (it2 != null) {
                    GLES20.glDeleteTextures(it2.length, it2, 0);
                }
                this.colorbuffers = null;
                int i3 = 36161;
                if (this.renderbuffers == null) {
                    this.renderbuffers = new int[1];
                    int[] iArr2 = this.renderbuffers;
                    Intrinsics.checkNotNull(iArr2);
                    GLES20.glGenRenderbuffers(1, iArr2, 0);
                    int[] iArr3 = this.renderbuffers;
                    Intrinsics.checkNotNull(iArr3);
                    GLES20.glBindRenderbuffer(36161, iArr3[0]);
                    GLES20.glRenderbufferStorage(36161, 33189, width, height);
                }
                int[] iArr4 = this.colorbuffers;
                int i4 = LegacyGlesBackend.GL_TEXTURE_2D;
                if (iArr4 == null) {
                    this.colorbuffers = new int[2];
                    int[] iArr5 = this.colorbuffers;
                    Intrinsics.checkNotNull(iArr5);
                    int length = iArr5.length;
                    int[] iArr6 = this.colorbuffers;
                    Intrinsics.checkNotNull(iArr6);
                    GLES20.glGenTextures(length, iArr6, 0);
                    int[] iArr7 = this.colorbuffers;
                    Intrinsics.checkNotNull(iArr7);
                    int i5 = 0;
                    for (int length2 = iArr7.length; i5 < length2; length2 = length2) {
                        int[] iArr8 = this.colorbuffers;
                        Intrinsics.checkNotNull(iArr8);
                        GLES20.glBindTexture(i4, iArr8[i5]);
                        if (i5 == 0) {
                            GLES20.glTexImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, 6407, width, height, 0, 6407, 33635, null);
                        } else {
                            GLES20.glTexImage2D(LegacyGlesBackend.GL_TEXTURE_2D, 0, 6408, width, height, 0, 6408, 5121, null);
                        }
                        GLES20.glTexParameteri(i4, 10242, 33071);
                        GLES20.glTexParameteri(i4, 10243, 33071);
                        GLES20.glTexParameteri(i4, 10240, 9729);
                        GLES20.glTexParameteri(i4, 10241, 9729);
                        i5++;
                        i4 = i4;
                        i3 = i3;
                    }
                    i = i4;
                    i2 = i3;
                } else {
                    i = 3553;
                    i2 = 36161;
                }
                GLES20.glViewport(0, 0, width, height);
                int[] iArr9 = this.renderbuffers;
                Intrinsics.checkNotNull(iArr9);
                GLES20.glBindRenderbuffer(i2, iArr9[0]);
                int[] iArr10 = this.colorbuffers;
                Intrinsics.checkNotNull(iArr10);
                GLES20.glBindTexture(i, iArr10[0]);
                int[] iArr11 = this.renderbuffers;
                Intrinsics.checkNotNull(iArr11);
                GLES20.glFramebufferRenderbuffer(36160, 36096, i2, iArr11[0]);
                int[] iArr12 = this.colorbuffers;
                Intrinsics.checkNotNull(iArr12);
                GLES20.glFramebufferTexture2D(36160, 36064, i, iArr12[0], 0);
                RenderBackend renderBackend = rc.getRenderBackend();
                FXAAProgram fxaaProgram = rc.getFxaaProgram();
                Intrinsics.checkNotNull(fxaaProgram);
                renderBackend.useProgram(fxaaProgram.getHandle());
                GLES20.glUniform1i(rc.getFxaaProgram().textureSampler, 0);
                GLES20.glUniform1i(rc.getFxaaProgram().noAAtextureSampler, 1);
                GLES20.glUniform2f(rc.getFxaaProgram().texcoordOffset, 1.0f / width, 1.0f / height);
                GLES20.glUniform1f(rc.getFxaaProgram().exposure, 1.08f);
                GLES20.glUniform1f(rc.getFxaaProgram().gamma, 2.2f);
                GLES20.glUniform1f(rc.getFxaaProgram().sharpenStrength, 0.12f);
                GLES20.glUniform1f(rc.getFxaaProgram().vignetteStrength, 0.16f);
                float[] mvp = new float[16];
                android.opengl.Matrix.setIdentityM(mvp, 0);
                android.opengl.Matrix.scaleM(mvp, 0, 2.0f, 2.0f, 1.0f);
                GLES20.glUniformMatrix4fv(rc.getFxaaProgram().uMVPMatrix, 1, false, mvp, 0);
                GLES20.glBindFramebuffer(36160, this.systemFramebuffer[0]);
            }
        } else {
            GLES10.glViewport(0, 0, width, height);
            GLES10.glMatrixMode(5889);
            GLES10.glLoadIdentity();
        }
        rc.aspectRatio = ((float) width) / ((float) height);
        rc.FOVAngle = 60.0f;
        float tanHalf = ((float) Math.tan((((double) rc.FOVAngle) * 3.141592653589793d) / 360.0d)) * 0.5f;
        float dd = this.drawDistance;
        Debug.Log("Renderer: Using drawDistance = " + this.drawDistance);
        /* BUILD 62: the render-scale staging line, Aurora-style —
         * the percent in force and the surface size it produced,
         * with the actual rendered pixel count (PIX). Fires when
         * the surface is (re)created, i.e. at session start and on
         * any later surface change. */
        Debug.Printf("Renderer: render scale %d%% - surface %dx%d - PIX %d", Integer.valueOf(this.renderScalePercent), Integer.valueOf(width), Integer.valueOf(height), Integer.valueOf(width * height));
        rc.projectionMatrix.reset();
        rc.projectionMatrix.glFrustumf((-rc.aspectRatio) * tanHalf, rc.aspectRatio * tanHalf, -tanHalf, tanHalf, 0.5f, dd);
        rc.setDrawDistance(dd);
        rc.projectionHUDMatrix.reset();
        rc.projectionHUDMatrix.glOrthof(-rc.aspectRatio, rc.aspectRatio, -1.0f, 1.0f, -1.0f, 1.0f);
        WindlightSky windlightSky = rc.getWindlightSky();
        if (windlightSky != null) {
            windlightSky.updateMatrix(rc);
        }
        this.firstFrameTime = System.currentTimeMillis();
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceCreated(GL10 gl10, EGLConfig eglConfig) {
        Intrinsics.checkNotNullParameter(gl10, "gl10");
        Intrinsics.checkNotNullParameter(eglConfig, "eglConfig");
        onSurfaceCreated(gl10, eglConfig, false);
    }

    public final void onSurfaceCreated(GL10 gl10, EGLConfig eglConfig, boolean useExternalTextures) {
        Intrinsics.checkNotNullParameter(eglConfig, "eglConfig");
        /* BUILD 9.74 (desk-b rank 4): if a previous render
         * context is still installed, surface recreation
         * did not pass through onRendererShutdown (which
         * nulls it), so its store may still pin
         * dead-context GL handles. Clear its caches before
         * replacing it so no later hit can deliver them.
         * Cache invalidation only -- deliberately no Flush
         * of the old manager here: GLCleanup in the new
         * context could delete recycled handle numbers.
         * Normal flow (shutdown first) makes this a no-op. */
        RenderContext previousRc = this.renderContext.get();
        if (previousRc != null) {
            previousRc.getDrawableStore().clearAllCaches();
        }
        /* BUILD 9.96: glow/lighting handles + failure
         * latches must not survive context recreation. */
        this.glowPass.resetForNewContext();
        this.lightingPass.resetForNewContext();
        TextureMemoryTracker.setActiveRenderer(this);
        /* BUILD 9.97: fresh index must receive a viewport.
         * Retained frustum equality (still camera, chat/menu
         * return) meant setViewport never ran on the new
         * index: null planes, no walk, initial empty draw
         * list, sky-only until camera moved. */
        this.currentFrustrumInfo = null;
        this.currentFrustrumPlanes = null;
        this.currentDrawList = null;
        this.projectionStale = true;
        this.drawingEnabled.set(true);
        this.firstFrameCount.set(1);
        PrimComputeExecutor.INSTANCE.getInstance().resume();
        this.gpuCapabilities = GpuCapabilities.INSTANCE.probe(this.requestGL20, this.createdGL30);
        GpuCapabilities gpuCapabilities = this.gpuCapabilities;
        Intrinsics.checkNotNull(gpuCapabilities);
        this.createdGL30 = gpuCapabilities.getSupportsEs3();
        GpuCapabilities gpuCapabilities2 = this.gpuCapabilities;
        Intrinsics.checkNotNull(gpuCapabilities2);
        Boolean boolValueOf = Boolean.valueOf(gpuCapabilities2.getSupportsVbo());
        GpuCapabilities gpuCapabilities3 = this.gpuCapabilities;
        Intrinsics.checkNotNull(gpuCapabilities3);
        Boolean boolValueOf2 = Boolean.valueOf(gpuCapabilities3.getReportsEs11());
        GpuCapabilities gpuCapabilities4 = this.gpuCapabilities;
        Intrinsics.checkNotNull(gpuCapabilities4);
        Boolean boolValueOf3 = Boolean.valueOf(gpuCapabilities4.getSupportsEs3());
        GpuCapabilities gpuCapabilities5 = this.gpuCapabilities;
        Intrinsics.checkNotNull(gpuCapabilities5);
        Debug.Printf("Renderer: VBO support %s, GL11 %s, GL30 %s, tier %s", boolValueOf, boolValueOf2, boolValueOf3, gpuCapabilities5.getSelectedTier());
        GpuCapabilities gpuCapabilities6 = this.gpuCapabilities;
        Intrinsics.checkNotNull(gpuCapabilities6);
        RenderContext rc = new RenderContext(eglConfig, gpuCapabilities6, this.avatarCountLimit, GlobalOptions.INSTANCE.getInstance().terrainTextures, this.fontSize, useExternalTextures, this);
        Debug.AlwaysPrintf("Renderer: created context, GL30 %b, GL20 %b", Boolean.valueOf(rc.getHasGL30()), Boolean.valueOf(rc.getHasGL20()));
        /* BUILD 9.5-diag: tier + context staging at session
         * start (and after every Advanced toggle, which
         * restarts the activity into a fresh surface), so the
         * log proves which tier/context each session ran. */
        if (rc.getHasGL20()) {
            if (rc.getShaderCompileErrors()) {
                Debug.Printf("Renderer: Shaders did not compile well.", new Object[0]);
                /* BUILD 9.5-diag: launch-fallback staging --
                 * this is the capability verdict behind
                 * "Advanced rendering is not available"
                 * (Marcus, Mali-G68): shaders failed to
                 * compile/link in an ES3 session, so the
                 * activity auto-unchecks Advanced and
                 * restarts basic. */
                this.stateHandler.sendEmptyMessage(4);
                this.drawingEnabled.set(false);
            }
            PrimProgram primProgram = rc.getPrimProgram();
            Intrinsics.checkNotNull(primProgram);
            Debug.Printf("Renderer: Basic geometry program = %d", Integer.valueOf(primProgram.getHandle()));
            GLES20.glClearColor(0.1f, 0.1f, 0.5f, 1.0f);
            if (rc.getUseFXAA()) {
                this.framebuffers = new int[1];
                int[] iArr = this.framebuffers;
                Intrinsics.checkNotNull(iArr);
                GLES20.glGenFramebuffers(1, iArr, 0);
            } else {
                this.framebuffers = null;
            }
            this.renderbuffers = null;
            this.colorbuffers = null;
        } else {
            GLES10.glEnableClientState(32884);
            GLES10.glClearColor(0.1f, 0.1f, 0.5f, 1.0f);
        }
        SLAgentCircuit currentCircuit = this.agentCircuit.getData();
        if (currentCircuit != null) {
            SLCaps caps = currentCircuit.getCaps();
            Intrinsics.checkNotNull(caps);
            rc.setMeshCapURL$app_debug(caps.getMeshFetchURL());
        }
        this.renderContext.set(rc);
        activeInstance = this; /* BUILD 9.104 dev scan */
        /* BUILD 9.93: every surface creation installs a new
         * spatial index, including preserved-context returns
         * from chat/main menu that never passed through
         * onRendererShutdown. Force its initial update. */
        invalidateInitialSpatialUpdate();
        this.hoverTextEnableHUDs = GlobalOptions.INSTANCE.getInstance().hoverTextEnableHUDs;
        this.hoverTextEnableObjects = GlobalOptions.INSTANCE.getInstance().hoverTextEnableObjects;
        this.stateHandler.sendEmptyMessage(3);
        queueInitSpatialIndex();
        this.firstFrameTime = System.currentTimeMillis();
    }

    public final void pickObject(float pickX, float pickY, Handler handler) {
        Intrinsics.checkNotNullParameter(handler, "handler");
        synchronized (this.pickLock) {
            this.needPickX = pickX;
            this.needPickY = pickY;
            this.needPickObject = true;
            this.pickForTap = false;
            this.pickHandler = handler;
            Unit unit = Unit.INSTANCE;
        }
    }

    /* BUILD 9.1-diag (touch model): the single-tap pick.
     * Same raycast as pickObject, but the result is always
     * delivered (message 6, null on a miss) so the tap
     * routing can tell an object (interact) from an avatar
     * or empty ground (deselect). */
    public final void pickObjectForTap(float pickX, float pickY, Handler handler) {
        Intrinsics.checkNotNullParameter(handler, "handler");
        synchronized (this.pickLock) {
            this.needPickX = pickX;
            this.needPickY = pickY;
            this.needPickObject = true;
            this.pickForTap = true;
            this.pickHandler = handler;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void requestScreenshot(Handler handler) {
        Intrinsics.checkNotNullParameter(handler, "handler");
        this.screenshotHandler = handler;
    }

    /* BUILD 39 (release line): current scene store, for the texture
       refresh button; null before the first frame's context exists. */
    public final DrawableStore getDrawableStore() {
        RenderContext rc = this.renderContext.get();
        return rc != null ? rc.getDrawableStore() : null;
    }

    public final void setAvatarCountLimit(int limit) {
        this.avatarCountLimit = limit;
        SpatialIndex.INSTANCE.getInstance().setAvatarCountLimit(limit);
    }

    /* BUILD 9.120 restore fix passthrough: fresh
     * avatar tier resort at the restored limit. */
    public final void forceAvatarTierRefresh() {
        SpatialIndex.INSTANCE.getInstance()
                .forceAvatarTierRefresh();
    }

    public final void setDisplayedHUDid(int id) {
        this.displayedHUDid = id;
    }

    public final void setDrawDistance(int distance) {
        if (distance != this.drawDistance) {
            this.projectionStale = true;
        }
        this.drawDistance = distance;
        RenderContext renderContext = this.renderContext.get();
        if (renderContext == null) {
            return;
        }
        renderContext.setDrawDistance(distance);
    }

    /* BUILD 62: record the render-scale percent for the
     * onSurfaceChanged staging line (see renderScalePercent).
     * BUILD 63: also push the text compensation factor onto the
     * live context, so a mid-session scale change takes effect on
     * the next frame rather than the next surface recreation. */
    public final void setRenderScalePercent(int percent) {
        this.renderScalePercent = percent;
        RenderContext renderContext = this.renderContext.get();
        if (renderContext != null) {
            renderContext.textScaleFactor = RenderSettings.textScaleFactor(percent);
        }
    }

    /* BUILD 9.22: record the frame-cap setting (snapped to
     * 30 / 60 / 0 = display); takes effect next frame. */
    public final void setFrameCapFps(int cap) {
        this.frameCapFps = RenderSettings.snapEffectiveFrameCap(cap); // BUILD 9.87 x3/x4 caps 20/15
    }

    public final void setDrawPickedObject(SLObjectInfo objectInfo) {
        this.drawPickedObject = objectInfo;
        /* BUILD 9.161: picked linkset never proxied. */
        com.lumiyaviewer.lumiya.render.Perf9161
                .pickedRoot9161 = objectInfo == null
                        ? null
                        : objectInfo.getRootPrim();
        /* BUILD 9.109: selection-triggered cabinet PBR
         * recovery -- the picked linkset is asked for
         * in one small message (Firestorm
         * requestObjectUpdate shape; also the
         * discriminating experiment for whether the sim
         * sends block 128 at all).
         * BUILD 9.113 (materials desk P4): no pick-change
         * gate -- re-picking the already-picked cabinet
         * after the probe cooldown must refire; the
         * circuit's 60 s cooldown is the spam bound, and
         * the picked prim itself is passed so it is
         * probed first, ahead of tree order. */
        try {
            SLAgentCircuit circuit = this.agentCircuit.get();
            if (circuit != null) {
                /* BUILD 9.115: pick change/clear deselects
                 * the previous sim-side selection
                 * (idempotent for per-frame callers). */
                circuit.noteUserPickedLocalID(
                        objectInfo != null
                                && !objectInfo.isAvatar()
                                ? objectInfo.getLocalID() : 0);
                if (objectInfo != null) {
                    SLObjectInfo root = objectInfo.getRootPrim();
                    circuit.requestRenderMaterialRecoveryForSelection(
                            root != null ? root : objectInfo,
                            objectInfo);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public final void setForcedTime(boolean enabled, float time) {
        this.forcedTime = enabled ? time : Float.NaN;
    }

    public final void setHUDOffset(float offsetX, float offsetY) {
        this.hudOffsetX = offsetX;
        this.hudOffsetY = offsetY;
    }

    public final void setHUDScaleFactor(float scale) {
        this.hudScaleFactor = scale;
    }

    public final void setIsInteracting(boolean interacting) {
        boolean changed = false;
        synchronized (this.responsiveModeLock) {
            if (this.isInteracting != interacting) {
                this.isInteracting = interacting;
                changed = true;
            }
            Unit unit = Unit.INSTANCE;
        }
        if (changed) {
            updateResponsive();
        }
    }


    /* BUILD 9.202 RLV camera enforcement. */
    private float rlvFovApplied9202 = 60.0f;

    private void applyRlvCamera9202(RenderContext rc) {
        try {
            com.lumiyaviewer.lumiya.slproto.modules.rlv
                    .Rlv9202 rlv = null;
            float fov = com.lumiyaviewer.lumiya.slproto
                    .modules.rlv.Rlv9202.effectiveFov(
                            60.0f,
                            com.lumiyaviewer.lumiya.slproto
                                    .modules.rlv.Rlv9202
                                    .fovForce9202,
                            com.lumiyaviewer.lumiya.slproto
                                    .modules.rlv.Rlv9202
                                    .modifierMax(
                                            "setcam_fovmin",
                                            0.0f),
                            com.lumiyaviewer.lumiya.slproto
                                    .modules.rlv.Rlv9202
                                    .modifierMin(
                                            "setcam_fovmax",
                                            170.0f));
            if (Math.abs(fov - this.rlvFovApplied9202)
                    > 0.001f) {
                this.rlvFovApplied9202 = fov;
                rc.FOVAngle = fov;
                this.projectionStale = true;
            }
            /* Distance clamps along eye->avatar. */
            boolean hasAvMin = com.lumiyaviewer.lumiya
                    .slproto.modules.rlv.Rlv9202
                    .hasModifier("setcam_avdistmin");
            boolean hasAvMax = com.lumiyaviewer.lumiya
                    .slproto.modules.rlv.Rlv9202
                    .hasModifier("setcam_avdistmax");
            boolean hasOriginMin = com.lumiyaviewer
                    .lumiya.slproto.modules.rlv.Rlv9202
                    .hasModifier("setcam_origindistmin");
            boolean hasOriginMax = com.lumiyaviewer
                    .lumiya.slproto.modules.rlv.Rlv9202
                    .hasModifier("setcam_origindistmax");
            float[] eyeOffset = com.lumiyaviewer.lumiya
                    .slproto.modules.rlv.Rlv9202
                    .vecModifier("setcam_eyeoffset");
            float[] focusOffset = com.lumiyaviewer.lumiya
                    .slproto.modules.rlv.Rlv9202
                    .vecModifier("setcam_focusoffset");
            float eyeScale = com.lumiyaviewer.lumiya
                    .slproto.modules.rlv.Rlv9202
                    .hasModifier("setcam_eyeoffsetscale")
                    ? com.lumiyaviewer.lumiya.slproto
                            .modules.rlv.Rlv9202
                            .modifierMax(
                                    "setcam_eyeoffsetscale",
                                    0.0f)
                    : 0.0f;
            float[] focus = com.lumiyaviewer.lumiya
                    .slproto.modules.rlv.Rlv9202
                    .camFocus9202;
            if (!hasAvMin && !hasAvMax && !hasOriginMin
                    && !hasOriginMax && eyeOffset == null
                    && focusOffset == null
                    && eyeScale == 0.0f && focus == null) {
                return;
            }
            com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3 eye = this.cameraParams
                    .getPosition();
            float ax = rc.myAviPosition.getX();
            float ay = rc.myAviPosition.getY();
            float az = rc.myAviPosition.getZ();
            if (focusOffset != null) {
                ax += focusOffset[0];
                ay += focusOffset[1];
                az += focusOffset[2];
            }
            float ex = eye.getX();
            float ey = eye.getY();
            float ez = eye.getZ();
            if (focus != null) {
                /* setcam_focus: eye placed at the
                 * focus point offset back along the
                 * current eye direction by the
                 * requested distance. */
                float dx = ex - ax;
                float dy = ey - ay;
                float dz = ez - az;
                float len = (float) Math.sqrt(dx * dx
                        + dy * dy + dz * dz);
                float dist = com.lumiyaviewer.lumiya
                        .slproto.modules.rlv.Rlv9202
                        .camFocusDist9202;
                if (len > 0.001f) {
                    ex = focus[0] + dx / len * dist;
                    ey = focus[1] + dy / len * dist;
                    ez = focus[2] + dz / len * dist;
                } else {
                    ex = focus[0];
                    ey = focus[1];
                    ez = focus[2];
                }
                ax = focus[0];
                ay = focus[1];
                az = focus[2];
            }
            float dx = ex - ax;
            float dy = ey - ay;
            float dz = ez - az;
            float dist = (float) Math.sqrt(dx * dx
                    + dy * dy + dz * dz);
            float min = 0.0f;
            float max = Float.MAX_VALUE;
            if (hasAvMin) {
                min = Math.max(min, com.lumiyaviewer
                        .lumiya.slproto.modules.rlv
                        .Rlv9202.modifierMax(
                                "setcam_avdistmin", 0.0f));
            }
            if (hasOriginMin) {
                min = Math.max(min, com.lumiyaviewer
                        .lumiya.slproto.modules.rlv
                        .Rlv9202.modifierMax(
                                "setcam_origindistmin",
                                0.0f));
            }
            if (hasAvMax) {
                max = Math.min(max, com.lumiyaviewer
                        .lumiya.slproto.modules.rlv
                        .Rlv9202.modifierMin(
                                "setcam_avdistmax",
                                Float.MAX_VALUE));
            }
            if (hasOriginMax) {
                max = Math.min(max, com.lumiyaviewer
                        .lumiya.slproto.modules.rlv
                        .Rlv9202.modifierMin(
                                "setcam_origindistmax",
                                Float.MAX_VALUE));
            }
            float clamped = com.lumiyaviewer.lumiya
                    .slproto.modules.rlv.Rlv9202
                    .clampCamDist(dist, min, max);
            if (dist > 0.001f
                    && Math.abs(clamped - dist)
                            > 0.0001f) {
                float scale = clamped / dist;
                ex = ax + dx * scale;
                ey = ay + dy * scale;
                ez = az + dz * scale;
            }
            if (eyeScale != 0.0f && dist > 0.001f) {
                float scale = eyeScale;
                ex = ax + (ex - ax) * scale;
                ey = ay + (ey - ay) * scale;
                ez = az + (ez - az) * scale;
            }
            if (eyeOffset != null) {
                ex += eyeOffset[0];
                ey += eyeOffset[1];
                ez += eyeOffset[2];
            }
            eye.set(ex, ey, ez);
        } catch (Exception ignored) {
        }
    }

    /* BUILD 9.202 @setoverlay / @setsphere:
     * fullscreen colour quad over the finished
     * frame (before endFrame/FXAA composite in
     * catch paths). GL20 quad program with a
     * 1x1 white texture; basic ES1 uses the
     * fixed-function quad path. Sphere modes
     * other than Blend have no postprocess in
     * Phoenix, so they render as the blend
     * approximation with the mode's factor --
     * stated in the notes, not faked as blur/
     * pixelate. Overlay texture UUID is stored
     * and reported; the quad is tint/alpha only
     * (no texture fetch path for a fullscreen
     * overlay in Phoenix). */
    private int rlvWhiteTex9202;

    private void drawRlvEffects9202(
            RenderContext rc) {
        try {
            com.lumiyaviewer.lumiya.slproto.modules.rlv
                    .Rlv9202.Overlay overlay =
                    com.lumiyaviewer.lumiya.slproto
                            .modules.rlv.Rlv9202
                            .activeOverlay();
            com.lumiyaviewer.lumiya.slproto.modules.rlv
                    .Rlv9202.Sphere sphere =
                    com.lumiyaviewer.lumiya.slproto
                            .modules.rlv.Rlv9202
                            .activeSphere();
            if (overlay == null && sphere == null) {
                return;
            }
            float r = 0.0f;
            float g = 0.0f;
            float b = 0.0f;
            float a = 0.0f;
            if (sphere != null) {
                float dist;
                if (sphere.origin == 1) {
                    dist = rc.frameCamera
                            .getDistanceTo(
                                    rc.myAviPosition);
                } else {
                    dist = rc.frameCamera
                            .getDistanceTo(
                                    rc.myAviPosition);
                }
                float f = com.lumiyaviewer.lumiya
                        .slproto.modules.rlv.Rlv9202
                        .sphereFactor(sphere, dist);
                r = sphere.r;
                g = sphere.g;
                b = sphere.b;
                a = Math.max(0.0f, Math.min(1.0f, f));
            }
            if (overlay != null) {
                float[] colour = com.lumiyaviewer.lumiya
                        .slproto.modules.rlv.Rlv9202
                        .overlayColour(overlay,
                                System.currentTimeMillis());
                /* Overlay composites over sphere. */
                float oa = Math.max(0.0f,
                        Math.min(1.0f, colour[3]));
                r = colour[0] * oa + r * (1.0f - oa);
                g = colour[1] * oa + g * (1.0f - oa);
                b = colour[2] * oa + b * (1.0f - oa);
                a = oa + a * (1.0f - oa);
            }
            if (a < 0.01f) {
                return;
            }
            com.lumiyaviewer.lumiya.slproto.modules.rlv
                    .Rlv9202.effectFrames9202++;
            if (rc.getHasGL20()) {
                if (this.rlvWhiteTex9202 == 0) {
                    int[] tex = new int[1];
                    GLES20.glGenTextures(1, tex, 0);
                    this.rlvWhiteTex9202 = tex[0];
                    GLES20.glBindTexture(
                            GLES20.GL_TEXTURE_2D,
                            this.rlvWhiteTex9202);
                    java.nio.ByteBuffer px = java.nio
                            .ByteBuffer.allocateDirect(4);
                    px.put((byte) 255).put((byte) 255)
                            .put((byte) 255)
                            .put((byte) 255);
                    px.position(0);
                    GLES20.glTexImage2D(
                            GLES20.GL_TEXTURE_2D, 0,
                            GLES20.GL_RGBA, 1, 1, 0,
                            GLES20.GL_RGBA,
                            GLES20.GL_UNSIGNED_BYTE, px);
                    GLES20.glTexParameteri(
                            GLES20.GL_TEXTURE_2D,
                            GLES20.GL_TEXTURE_MIN_FILTER,
                            GLES20.GL_NEAREST);
                    GLES20.glTexParameteri(
                            GLES20.GL_TEXTURE_2D,
                            GLES20.GL_TEXTURE_MAG_FILTER,
                            GLES20.GL_NEAREST);
                }
                rc.getQuad().PrepareDrawQuads(rc);
                com.lumiyaviewer.lumiya.render.shaders
                        .QuadProgram quad =
                        rc.getQuadProgram();
                GLES20.glActiveTexture(
                        GLES20.GL_TEXTURE0);
                GLES20.glBindTexture(
                        GLES20.GL_TEXTURE_2D,
                        this.rlvWhiteTex9202);
                GLES20.glUniform1i(quad.sTexture, 0);
                GLES20.glUniform1i(quad.uColorize, 1);
                GLES20.glUniform4f(quad.uColor, r, g, b,
                        a);
                GLES20.glUniform3f(quad.uPostTranslate,
                        0.0f, 0.0f, 0.0f);
                GLES20.glUniform3f(quad.uPreTranslate,
                        0.0f, 0.0f, 0.0f);
                GLES20.glUniform3f(quad.uScale, 2.0f,
                        2.0f, 1.0f);
                GLES20.glDisable(GLES20.GL_DEPTH_TEST);
                GLES20.glDisable(GLES20.GL_CULL_FACE);
                GLES20.glEnable(GLES20.GL_BLEND);
                GLES20.glBlendFunc(
                        GLES20.GL_SRC_ALPHA,
                        GLES20.GL_ONE_MINUS_SRC_ALPHA);
                rc.getQuad().DrawQuad(rc);
                GLES20.glUniform1i(quad.uColorize, 0);
                GLES20.glUniform4f(quad.uColor, 1.0f,
                        1.0f, 1.0f, 1.0f);
                rc.getQuad().EndDrawQuads(rc);
            } else {
                /* Basic ES1: fixed-function quad. */
                rc.getQuad().PrepareDrawQuads(rc);
                GLES10.glColor4f(r, g, b, a);
                GLES10.glDisable(2929);
                GLES10.glEnable(3042);
                GLES10.glBlendFunc(770, 771);
                GLES10.glMatrixMode(5889);
                GLES10.glPushMatrix();
                GLES10.glLoadIdentity();
                GLES10.glMatrixMode(5888);
                GLES10.glPushMatrix();
                GLES10.glLoadIdentity();
                GLES10.glScalef(2.0f, 2.0f, 1.0f);
                rc.getQuad().DrawQuad(rc);
                GLES10.glPopMatrix();
                GLES10.glMatrixMode(5889);
                GLES10.glPopMatrix();
                GLES10.glMatrixMode(5888);
                GLES10.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                rc.getQuad().EndDrawQuads(rc);
            }
        } catch (Exception ignored) {
        }
    }

    public final void setOwnAvatarHidden(boolean hidden) {
        this.ownAvatarHidden = hidden;
    }

    public final void touchHUD(float x, float y, Handler handler) {
        Intrinsics.checkNotNullParameter(handler, "handler");
        this.touchHandler = handler;
        if (this.displayedHUDid != 0) {
            this.touchHUDEvents.add(new TouchHUDEvent(x, y));
        }
    }
}
