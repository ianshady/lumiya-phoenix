package com.lumiyaviewer.lumiya.render;

import android.graphics.Bitmap;
import android.opengl.GLES10;
import android.opengl.GLES11;
import android.opengl.GLES20;
import android.opengl.GLES30;
import android.opengl.Matrix;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.os.EnvironmentCompat;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.render.backend.LegacyGlesBackend;
import com.lumiyaviewer.lumiya.render.backend.RenderBackend;
import com.lumiyaviewer.lumiya.render.backend.RenderBackendFactory;
import com.lumiyaviewer.lumiya.render.caps.GpuCapabilities;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.glres.GLAsyncLoadQueue;
import com.lumiyaviewer.lumiya.render.glres.GLLoadQueue;
import com.lumiyaviewer.lumiya.render.glres.GLQuery;
import com.lumiyaviewer.lumiya.render.glres.GLResourceManager;
import com.lumiyaviewer.lumiya.render.glres.GLSyncLoadQueue;
import com.lumiyaviewer.lumiya.render.glres.textures.GLLoadedTexture;
import com.lumiyaviewer.lumiya.render.shaders.AvatarProgram;
import com.lumiyaviewer.lumiya.render.shaders.BoundingBoxProgram;
import com.lumiyaviewer.lumiya.render.shaders.FXAAProgram;
import com.lumiyaviewer.lumiya.render.shaders.FlexiPrimProgram;
import com.lumiyaviewer.lumiya.render.shaders.InstancedPrimProgram;
import com.lumiyaviewer.lumiya.render.shaders.PrimProgram;
import com.lumiyaviewer.lumiya.render.shaders.QuadProgram;
import com.lumiyaviewer.lumiya.render.shaders.RawShaderProgram;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram;
import com.lumiyaviewer.lumiya.render.shaders.RiggedMeshProgram30;
import com.lumiyaviewer.lumiya.render.shaders.ShaderCompileException;
import com.lumiyaviewer.lumiya.render.shaders.ShaderPreprocessor;
import com.lumiyaviewer.lumiya.render.shaders.SkyCloudsProgram;
import com.lumiyaviewer.lumiya.render.shaders.SkyProgram;
import com.lumiyaviewer.lumiya.render.shaders.StarsProgram;
import com.lumiyaviewer.lumiya.render.shaders.WaterProgram;
import com.lumiyaviewer.lumiya.slproto.avatar.SLSkeletonBoneID;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshData;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshRiggingData;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.windlight.WindlightDay;
import com.lumiyaviewer.lumiya.slproto.windlight.WindlightPreset;
import com.lumiyaviewer.rawbuffers.DirectByteBuffer;
import java.nio.Buffer;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import javax.microedition.khronos.egl.EGL;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RenderContext.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000À\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\u0015\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0010\u0014\n\u0002\b1\u0018\u0000 ü\u00012\u00020\u0001:\u0004ü\u0001ý\u0001B?\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u0007\u0012\u0006\u0010\u000b\u001a\u00020\t\u0012\b\u0010\f\u001a\u0004\u0018\u00010\u0001¢\u0006\u0002\u0010\rJ\u0013\u0010¨\u0001\u001a\u00030©\u00012\t\u0010ª\u0001\u001a\u0004\u0018\u00010\u001bJ\u0013\u0010«\u0001\u001a\u00030©\u00012\t\u0010¬\u0001\u001a\u0004\u0018\u00010\u001dJ\b\u0010\u00ad\u0001\u001a\u00030©\u0001J\u0010\u0010®\u0001\u001a\u00030©\u0001H\u0000¢\u0006\u0003\b¯\u0001J\b\u0010°\u0001\u001a\u00030©\u0001J\n\u0010±\u0001\u001a\u00030©\u0001H\u0002J\u0014\u0010²\u0001\u001a\u00030©\u00012\b\u0010³\u0001\u001a\u00030´\u0001H\u0002J\u0011\u0010µ\u0001\u001a\u00020e2\u0006\u0010\u0002\u001a\u00020\u0003H\u0002J\u0011\u0010¶\u0001\u001a\u00030©\u00012\u0007\u0010·\u0001\u001a\u00020\u0012J\u0011\u0010¸\u0001\u001a\u0004\u0018\u00010\u0014H\u0000¢\u0006\u0003\b¹\u0001J\u000f\u0010º\u0001\u001a\u00020\tH\u0000¢\u0006\u0003\b»\u0001J\u0011\u0010¼\u0001\u001a\u00030©\u00012\u0007\u0010½\u0001\u001a\u00020\u0007J\u0011\u0010¾\u0001\u001a\u00030©\u00012\u0007\u0010½\u0001\u001a\u00020\u0007J$\u0010¿\u0001\u001a\u00030©\u00012\u0007\u0010À\u0001\u001a\u00020\u00072\b\u0010Á\u0001\u001a\u00030Â\u00012\u0007\u0010Ã\u0001\u001a\u00020\tJ$\u0010Ä\u0001\u001a\u00030©\u00012\u0007\u0010À\u0001\u001a\u00020\u00072\b\u0010Á\u0001\u001a\u00030Â\u00012\u0007\u0010Ã\u0001\u001a\u00020\tJ$\u0010Å\u0001\u001a\u00030©\u00012\u0007\u0010Æ\u0001\u001a\u00020\u00072\b\u0010Ç\u0001\u001a\u00030\u0096\u00012\u0007\u0010È\u0001\u001a\u00020\u0007J\u0011\u0010É\u0001\u001a\u00030©\u00012\u0007\u0010Ê\u0001\u001a\u00020\u0007J\u001b\u0010Ë\u0001\u001a\u00030©\u00012\b\u0010Ì\u0001\u001a\u00030Í\u00012\u0007\u0010È\u0001\u001a\u00020\u0007J\b\u0010Î\u0001\u001a\u00030©\u0001J\u001b\u0010Ï\u0001\u001a\u00030©\u00012\b\u0010Ì\u0001\u001a\u00030Í\u00012\u0007\u0010È\u0001\u001a\u00020\u0007J\b\u0010Ð\u0001\u001a\u00030©\u0001J\u0010\u0010Ñ\u0001\u001a\u00030©\u0001H\u0000¢\u0006\u0003\bÒ\u0001J4\u0010Ó\u0001\u001a\u00030©\u00012\u0007\u0010Ô\u0001\u001a\u00020\u000f2\u0007\u0010Õ\u0001\u001a\u00020\u000f2\u0007\u0010Ö\u0001\u001a\u00020\u000f2\u0007\u0010×\u0001\u001a\u00020\u000fH\u0000¢\u0006\u0003\bØ\u0001J#\u0010Ù\u0001\u001a\u00030©\u00012\u0007\u0010Õ\u0001\u001a\u00020\u000f2\u0007\u0010Ö\u0001\u001a\u00020\u000f2\u0007\u0010×\u0001\u001a\u00020\u000fJ#\u0010Ú\u0001\u001a\u00030©\u00012\u0007\u0010Õ\u0001\u001a\u00020\u000f2\u0007\u0010Ö\u0001\u001a\u00020\u000f2\u0007\u0010×\u0001\u001a\u00020\u000fJ\u0011\u0010Û\u0001\u001a\u00030©\u00012\u0007\u0010Ê\u0001\u001a\u00020\u0007J\u0011\u0010Ü\u0001\u001a\u00030©\u00012\u0007\u0010Ê\u0001\u001a\u00020\u0007J\b\u0010Ý\u0001\u001a\u00030©\u0001J\u001b\u0010Þ\u0001\u001a\u00030©\u00012\b\u0010Ì\u0001\u001a\u00030Í\u00012\u0007\u0010È\u0001\u001a\u00020\u0007J\u001b\u0010ß\u0001\u001a\u00030©\u00012\b\u0010Ì\u0001\u001a\u00030Í\u00012\u0007\u0010È\u0001\u001a\u00020\u0007J#\u0010à\u0001\u001a\u00030©\u00012\u0007\u0010Õ\u0001\u001a\u00020\u000f2\u0007\u0010Ö\u0001\u001a\u00020\u000f2\u0007\u0010×\u0001\u001a\u00020\u000fJ\u0010\u0010á\u0001\u001a\u00030©\u0001H\u0000¢\u0006\u0003\bâ\u0001J+\u0010ã\u0001\u001a\u00030©\u00012\u0007\u0010Õ\u0001\u001a\u00020\u000f2\u0007\u0010Ö\u0001\u001a\u00020\u000f2\u0007\u0010×\u0001\u001a\u00020\u000fH\u0000¢\u0006\u0003\bä\u0001J\u0019\u0010å\u0001\u001a\u00030©\u00012\u0007\u0010æ\u0001\u001a\u00020\tH\u0000¢\u0006\u0003\bç\u0001J\u001b\u0010è\u0001\u001a\u00030©\u00012\u0006\u0010l\u001a\u00020+2\u0007\u0010æ\u0001\u001a\u00020\tH\u0002J\u0011\u0010é\u0001\u001a\u00030©\u00012\u0007\u0010ê\u0001\u001a\u00020LJ\u0011\u0010ë\u0001\u001a\u00030©\u00012\u0007\u0010ì\u0001\u001a\u00020JJ\u0011\u0010ë\u0001\u001a\u00030©\u00012\u0007\u0010í\u0001\u001a\u00020NJ\u0010\u0010î\u0001\u001a\u00030©\u0001H\u0000¢\u0006\u0003\bï\u0001J\u0010\u0010ð\u0001\u001a\u00030©\u0001H\u0000¢\u0006\u0003\bñ\u0001J\u0019\u0010ò\u0001\u001a\u00030©\u00012\u0007\u0010ó\u0001\u001a\u00020\u0014H\u0000¢\u0006\u0003\bô\u0001J#\u0010ò\u0001\u001a\u00030©\u00012\b\u0010Ì\u0001\u001a\u00030Í\u00012\u0007\u0010È\u0001\u001a\u00020\u0007H\u0000¢\u0006\u0003\bô\u0001J\u001b\u0010õ\u0001\u001a\u00030©\u00012\t\u0010ö\u0001\u001a\u0004\u0018\u00010TH\u0000¢\u0006\u0003\b÷\u0001J\u0011\u0010ø\u0001\u001a\u00030©\u00012\u0007\u0010ù\u0001\u001a\u00020\tJ\u0010\u0010ú\u0001\u001a\u00030©\u0001H\u0000¢\u0006\u0003\bû\u0001R\u0012\u0010\u000e\u001a\u00020\u000f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00120\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u000f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0013\u0010\u0016\u001a\u0004\u0018\u00010\u0017¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u0004\u0018\u00010\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u0013\u0010\u001e\u001a\u0004\u0018\u00010\u001f¢\u0006\b\n\u0000\u001a\u0004\b \u0010!R\u0013\u0010\"\u001a\u0004\u0018\u00010#¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R\u0013\u0010&\u001a\u0004\u0018\u00010'¢\u0006\b\n\u0000\u001a\u0004\b(\u0010)R\u001c\u0010*\u001a\u0004\u0018\u00010+X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b,\u0010-\"\u0004\b.\u0010/R\u0014\u00100\u001a\u0004\u0018\u0001018\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u00102\u001a\u00020\u000fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b3\u00104\"\u0004\b5\u00106R\u0011\u00107\u001a\u000208¢\u0006\b\n\u0000\u001a\u0004\b9\u0010:R\u0013\u0010;\u001a\u0004\u0018\u00010<¢\u0006\b\n\u0000\u001a\u0004\b=\u0010>R\u0013\u0010?\u001a\u0004\u0018\u00010@¢\u0006\b\n\u0000\u001a\u0004\bA\u0010BR\u0013\u0010C\u001a\u0004\u0018\u00010@¢\u0006\b\n\u0000\u001a\u0004\bD\u0010BR\u0010\u0010E\u001a\u00020F8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010G\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010H\u001a\b\u0012\u0004\u0012\u00020J0IX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010K\u001a\b\u0012\u0004\u0012\u00020L0IX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010M\u001a\b\u0012\u0004\u0012\u00020N0IX\u0082\u0004¢\u0006\u0002\n\u0000R\u0013\u0010O\u001a\u0004\u0018\u00010P¢\u0006\b\n\u0000\u001a\u0004\bQ\u0010RR\u000e\u0010S\u001a\u00020TX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010U\u001a\u00020V¢\u0006\b\n\u0000\u001a\u0004\bW\u0010XR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\bY\u0010ZR\u0011\u0010[\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\\\u0010]R\u0011\u0010^\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b_\u0010]R\u0011\u0010`\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\ba\u0010]R\u0011\u0010b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\bc\u0010]R\u000e\u0010d\u001a\u00020eX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010f\u001a\u00020\u00148\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010g\u001a\u00020F8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010h\u001a\u00020\u000f8\u0006X\u0087D¢\u0006\u0002\n\u0000R\u0010\u0010i\u001a\u00020\u00148\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0013\u0010j\u001a\u0004\u0018\u00010+¢\u0006\b\n\u0000\u001a\u0004\bk\u0010-R\u0013\u0010l\u001a\u0004\u0018\u00010+¢\u0006\b\n\u0000\u001a\u0004\bm\u0010-R\u0010\u0010n\u001a\u00020\u00148\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010o\u001a\u00020\u00148\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0011\u0010p\u001a\u00020q¢\u0006\b\n\u0000\u001a\u0004\br\u0010sR\u0013\u0010t\u001a\u0004\u0018\u00010u¢\u0006\b\n\u0000\u001a\u0004\bv\u0010wR\u0013\u0010x\u001a\u0004\u0018\u00010<¢\u0006\b\n\u0000\u001a\u0004\by\u0010>R\u0011\u0010z\u001a\u00020{¢\u0006\b\n\u0000\u001a\u0004\b|\u0010}R\u0015\u0010~\u001a\u0004\u0018\u00010\u007f¢\u0006\n\n\u0000\u001a\u0006\b\u0080\u0001\u0010\u0081\u0001R\u0011\u0010\u0082\u0001\u001a\u0004\u0018\u000101X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0083\u0001\u001a\u0004\u0018\u000101X\u0082\u0004¢\u0006\u0002\n\u0000R\u0013\u0010\u0084\u0001\u001a\u00020\u000f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0013\u0010\u0085\u0001\u001a\u00020\u000f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0013\u0010\u0086\u0001\u001a\u00020\u000f8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000f\u0010\u0087\u0001\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0017\u0010\u0088\u0001\u001a\u0005\u0018\u00010\u0089\u0001¢\u0006\n\n\u0000\u001a\u0006\b\u008a\u0001\u0010\u008b\u0001R\u0017\u0010\u008c\u0001\u001a\u0005\u0018\u00010\u008d\u0001¢\u0006\n\n\u0000\u001a\u0006\b\u008e\u0001\u0010\u008f\u0001R\u0013\u0010\u0090\u0001\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0013\u0010\u0091\u0001\u001a\u00020\t¢\u0006\t\n\u0000\u001a\u0005\b\u0092\u0001\u0010]R\u0013\u0010\u0093\u0001\u001a\u00020\t¢\u0006\t\n\u0000\u001a\u0005\b\u0094\u0001\u0010]R\u0012\u0010\u0095\u0001\u001a\u00030\u0096\u00018\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0017\u0010\u0097\u0001\u001a\u0005\u0018\u00010\u0098\u0001¢\u0006\n\n\u0000\u001a\u0006\b\u0099\u0001\u0010\u009a\u0001R\u001d\u0010\u009b\u0001\u001a\u00020\u000fX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b\u009c\u0001\u00104\"\u0005\b\u009d\u0001\u00106R\u0012\u0010\u009e\u0001\u001a\u00030\u009f\u00018\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0015\u0010 \u0001\u001a\u00030¡\u0001¢\u0006\n\n\u0000\u001a\u0006\b¢\u0001\u0010£\u0001R\u0017\u0010¤\u0001\u001a\u0005\u0018\u00010¥\u0001¢\u0006\n\n\u0000\u001a\u0006\b¦\u0001\u0010§\u0001¨\u0006þ\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/RenderContext;", "", "eglConfig", "Ljavax/microedition/khronos/egl/EGLConfig;", "gpuCapabilities", "Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities;", "avatarCountLimit", "", "terrainTextures", "", "fontSize", "useExternalTextures", "renderer", "(Ljavax/microedition/khronos/egl/EGLConfig;Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities;IZIZLjava/lang/Object;)V", "FOVAngle", "", "activeOcclusionQueries", "Ljava/util/LinkedList;", "Lcom/lumiyaviewer/lumiya/render/glres/GLQuery;", "activeProjectionMatrix", "Lcom/lumiyaviewer/lumiya/render/MatrixStack;", "aspectRatio", "avatarProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/AvatarProgram;", "getAvatarProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/AvatarProgram;", "boundFaceTexture", "Lcom/lumiyaviewer/lumiya/render/drawable/DrawableFaceTexture;", "boundMeshRiggingData", "Lcom/lumiyaviewer/lumiya/slproto/mesh/MeshRiggingData;", "boundingBox", "Lcom/lumiyaviewer/lumiya/render/BoundingBox;", "getBoundingBox", "()Lcom/lumiyaviewer/lumiya/render/BoundingBox;", "boundingBoxProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/BoundingBoxProgram;", "getBoundingBoxProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/BoundingBoxProgram;", "crosshairTexture", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "getCrosshairTexture", "()Lcom/lumiyaviewer/lumiya/render/glres/textures/GLLoadedTexture;", "curPrimProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/PrimProgram;", "getCurPrimProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/PrimProgram;", "setCurPrimProgram", "(Lcom/lumiyaviewer/lumiya/render/shaders/PrimProgram;)V", "currentRiggedMeshProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/RiggedMeshProgram30;", "drawDistance", "getDrawDistance", "()F", "setDrawDistance", "(F)V", "drawableStore", "Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "getDrawableStore", "()Lcom/lumiyaviewer/lumiya/render/DrawableStore;", "extTextureProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/RawShaderProgram;", "getExtTextureProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/RawShaderProgram;", "flexiPrimOpaqueProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/FlexiPrimProgram;", "getFlexiPrimOpaqueProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/FlexiPrimProgram;", "flexiPrimProgram", "getFlexiPrimProgram", "frameCamera", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "frameCount", "frameKeepBitmaps", "", "Landroid/graphics/Bitmap;", "frameKeepBuffers", "Lcom/lumiyaviewer/rawbuffers/DirectByteBuffer;", "frameKeepTextures", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "fxaaProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/FXAAProgram;", "getFxaaProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/FXAAProgram;", "glRenderer", "", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "getGlResourceManager", "()Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "getGpuCapabilities", "()Lcom/lumiyaviewer/lumiya/render/caps/GpuCapabilities;", "hasGL11", "getHasGL11", "()Z", "hasGL20", "getHasGL20", "hasGL30", "getHasGL30", "hasVBO", "getHasVBO", "loadQueue", "Lcom/lumiyaviewer/lumiya/render/glres/GLLoadQueue;", "modelViewMatrix", "myAviPosition", "nearPlane", "objWorldMatrix", "primOpaqueProgram", "getPrimOpaqueProgram", "primProgram", "getPrimProgram", "projectionHUDMatrix", "projectionMatrix", "quad", "Lcom/lumiyaviewer/lumiya/render/Quad;", "getQuad", "()Lcom/lumiyaviewer/lumiya/render/Quad;", "quadProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/QuadProgram;", "getQuadProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/QuadProgram;", "rawShaderProgram", "getRawShaderProgram", "renderBackend", "Lcom/lumiyaviewer/lumiya/render/backend/RenderBackend;", "getRenderBackend", "()Lcom/lumiyaviewer/lumiya/render/backend/RenderBackend;", "riggedMeshProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/RiggedMeshProgram;", "getRiggedMeshProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/RiggedMeshProgram;", "riggedMeshProgram30", "riggedMeshProgramOpaque30", "scaleX", "scaleY", "scaleZ", "shaderCompileErrors", "skyProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/SkyProgram;", "getSkyProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/SkyProgram;", "starsProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/StarsProgram;", "getStarsProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/StarsProgram;", "underWater", "useFXAA", "getUseFXAA", "useVBO", "getUseVBO", "viewportRect", "", "waterProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/WaterProgram;", "getWaterProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/WaterProgram;", "waterTime", "getWaterTime", "setWaterTime", "windlightDay", "Lcom/lumiyaviewer/lumiya/slproto/windlight/WindlightDay;", "windlightPreset", "Lcom/lumiyaviewer/lumiya/slproto/windlight/WindlightPreset;", "getWindlightPreset", "()Lcom/lumiyaviewer/lumiya/slproto/windlight/WindlightPreset;", "windlightSky", "Lcom/lumiyaviewer/lumiya/render/WindlightSky;", "getWindlightSky", "()Lcom/lumiyaviewer/lumiya/render/WindlightSky;", "bindFaceTexture", "", "drawableFaceTexture", "bindRiggingMeshData", "meshRiggingData", "clearFaceTexture", "clearFrameKeeps", "clearFrameKeeps$app_debug", "clearRiggedMeshProgram", "clearRiggingMeshData", "compileShaders", "shaderPreprocessor", "Lcom/lumiyaviewer/lumiya/render/shaders/ShaderPreprocessor;", "createLoadQueue", "enqueueOcclusionQuery", "glQuery", "getActiveProjectionMatrix", "getActiveProjectionMatrix$app_debug", "getShaderCompileErrors", "getShaderCompileErrors$app_debug", "glBindArrayBuffer", "i", "glBindElementArrayBuffer", "glBufferArrayData", "size", "buffer", "Ljava/nio/Buffer;", "dynamic", "glBufferElementArrayData", "glGenBuffers", "count", "buffers", TypedValues.CycleType.S_WAVE_OFFSET, "glModelApplyMatrix", "uniformLocation", "glModelMultMatrixf", "floats", "", "glModelPopMatrix", "glModelPushAndMultMatrixf", "glModelPushMatrix", "glModelResetIdentity", "glModelResetIdentity$app_debug", "glModelRotatef", "angle", "x", "y", "z", "glModelRotatef$app_debug", "glModelScalef", "glModelTranslatef", "glObjScaleApplyVector", "glObjWorldApplyMatrix", "glObjWorldPopMatrix", "glObjWorldPushAndLoadMatrixf", "glObjWorldPushAndMultMatrixf", "glObjWorldTranslatef", "glPopObjectScale", "glPopObjectScale$app_debug", "glPushObjectScale", "glPushObjectScale$app_debug", "initAllPrimPrograms", "useWindlight", "initAllPrimPrograms$app_debug", "initPrimProgram", "keepBuffer", "directByteBuffer", "keepTexture", "bitmap", "openJPEG", "processOcclusionQueries", "processOcclusionQueries$app_debug", "runLoadQueue", "runLoadQueue$app_debug", "setActiveProjectionMatrix", "matrixStack", "setActiveProjectionMatrix$app_debug", "setMeshCapURL", "meshCapURL", "setMeshCapURL$app_debug", "setupRiggedMeshProgram", "opaque", "stopLoadQueue", "stopLoadQueue$app_debug", "Companion", "Shaders30", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class RenderContext {
    public static final float NEAR_PLANE = 0.5f;
    public static final int UNIFORM_BLOCK_ANIMATION_DATA = 1;
    public static final int UNIFORM_BLOCK_RIGGING_DATA = 2;
    public static final int VIEWPORT_RECT_HEIGHT = 3;
    public static final int VIEWPORT_RECT_LEFT = 0;
    public static final int VIEWPORT_RECT_TOP = 1;
    public static final int VIEWPORT_RECT_WIDTH = 2;
    private static final int _temp_A = 16;
    private static final int _temp_in = 32;
    private static final int _temp_m = 0;
    private static final int _temp_out = 36;
    public float FOVAngle;
    private final LinkedList<GLQuery> activeOcclusionQueries;
    private MatrixStack activeProjectionMatrix;
    public float aspectRatio;
    private final AvatarProgram avatarProgram;
    private DrawableFaceTexture boundFaceTexture;
    private MeshRiggingData boundMeshRiggingData;
    private final BoundingBox boundingBox;
    private final BoundingBoxProgram boundingBoxProgram;
    private final GLLoadedTexture crosshairTexture;
    private PrimProgram curPrimProgram;
    public RiggedMeshProgram30 currentRiggedMeshProgram;
    /* BUILD 9.190: skeleton whose pose the GL30
     * skinning palette is computed against; set by
     * DrawableAttachments / ControlAvatar before
     * rigged draws. Cull shadow: see Perf9190. */
    public com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton skinSkeleton9190;
    public final Perf9190.CullShadow9190 cullShadow9190 =
            new Perf9190.CullShadow9190();
    private final float[] normalScratch9190 = new float[9];
    private final float[] objWorldScratch9190 = new float[16];

    /* BUILD 9.190: is cull-face currently on?
     * Shadow first; unknown queries GL once
     * (fail-open) and records the answer. */
    public final boolean cullWasOn9190(boolean es1) {
        int known = this.cullShadow9190.known();
        if (known >= 0) {
            Perf9190.cullShadowHits9190++;
            return known == 1;
        }
        boolean on = es1
                ? android.opengl.GLES11.glIsEnabled(2884)
                : GLES20.glIsEnabled(2884);
        Perf9190.cullQueries9190++;
        this.cullShadow9190.noteSet(on);
        return on;
    }

    public final void noteCullSet9190(boolean on) {
        this.cullShadow9190.noteSet(on);
        Perf9190.cullToggles9190++;
    }

    /* BUILD 9.190: upload inverse-transpose of the
     * objWorld stack top as a mat3 uniform. */
    public final void glObjWorldApplyNormalMatrix9190(
            int uniformLocation) {
        if (uniformLocation < 0) {
            return;
        }
        this.objWorldMatrix.getMatrix(
                this.objWorldScratch9190, 0);
        Perf9190.normalMatrix9190(
                this.objWorldScratch9190, 0,
                this.normalScratch9190);
        GLES20.glUniformMatrix3fv(uniformLocation, 1,
                false, this.normalScratch9190, 0);
    }
    private float drawDistance;
    private final DrawableStore drawableStore;
    private final RawShaderProgram extTextureProgram;
    private final FlexiPrimProgram flexiPrimOpaqueProgram;
    private final FlexiPrimProgram flexiPrimProgram;
    public final LLVector3 frameCamera;
    public int frameCount;
    private final List<Bitmap> frameKeepBitmaps;
    private final List<DirectByteBuffer> frameKeepBuffers;
    private final List<OpenJPEG> frameKeepTextures;
    private final FXAAProgram fxaaProgram;
    private final String glRenderer;
    private final GLResourceManager glResourceManager;
    private final GpuCapabilities gpuCapabilities;
    private final boolean hasGL11;
    private final boolean hasGL20;
    private final boolean hasGL30;
    private final boolean hasVBO;
    private final GLLoadQueue loadQueue;
    public final MatrixStack modelViewMatrix;
    public final LLVector3 myAviPosition;
    public final float nearPlane;
    public final MatrixStack objWorldMatrix;
    private final PrimProgram primOpaqueProgram;
    private final PrimProgram primProgram;
    /* BUILD 9.129: cross-object instancing program,
     * GL30 tier only; null when unavailable or its
     * compile failed (exact 9.128 submission). */
    private InstancedPrimProgram instancedPrimProgram;
    public final MatrixStack projectionHUDMatrix;
    public final MatrixStack projectionMatrix;
    private final Quad quad;
    private final QuadProgram quadProgram;
    private final RawShaderProgram rawShaderProgram;
    private final RenderBackend renderBackend;
    private final RiggedMeshProgram riggedMeshProgram;
    // BUILD 9.53: opaque GL20 rigged program (prim_opaque.fsh),
    // mirror of riggedMeshProgramOpaque30. Without it the
    // GL20-only tier had no opaque rigged draw at all: worn
    // rigged attachments drew pass 3 through the blended
    // program, whose discard erased EMISSIVE/NONE skin
    // (Holly Solarian, Advanced OFF).
    private final RiggedMeshProgram riggedMeshOpaqueProgram;
    private final RiggedMeshProgram30 riggedMeshProgram30;
    private final RiggedMeshProgram30 riggedMeshProgramOpaque30;
    public float scaleX;
    public float scaleY;
    public float scaleZ;
    private final boolean shaderCompileErrors;
    private final SkyProgram skyProgram;
    private final StarsProgram starsProgram;
    public boolean underWater;
    private final boolean useFXAA;
    private final boolean useVBO;
    public final int[] viewportRect;
    /* BUILD 63: render-scale compensation for text drawn into the
     * scaled surface (name tags, floating/hover text): the factor
     * DrawableHoverText.GLDraw multiplies the text quad's extent
     * by, set from the render-scale percent by WorldViewRenderer
     * (RenderSettings.textScaleFactor). 1.0f at 100% -- the build
     * 61/62 behaviour exactly. */
    public float textScaleFactor;
    /* BUILD 7.1 (materials): the gl_materials toggle staged
     * into this context at creation from GlobalOptions (the
     * same session-start staging the build-62 controls use).
     * DrawablePrim's material stage reads it per face; false
     * forces uMatMode 0 -- the pre-7.1 diffuse-only path -- for
     * every face, whatever material records the params carry. */
    public boolean materialsEnabled;
    /* BUILD 9.71: sampled at context creation like
     * materialsEnabled. BUILD 9.77 glow fix: refreshed
     * live per frame (refreshLiveGlowSettings, called
     * from WorldViewRenderer.onPrepareFrame) like avatar
     * physics, so selector/toggle changes apply on
     * return to the 3D view without a context rebuild.
     * glowGain is the in-surface gain
     * (RenderSettings.glowSurfaceGain), not Firestorm's
     * 0.325 halo blur strength -- see RenderSettings. */
    public boolean fullbrightEnabled = true;
    public float glowGain = 1.0f;
    /* BUILD 9.77 halo: Firestorm RenderGlowStrength
     * (selector Off/Low/Default/High = 0/0.16/0.325/
     * 0.65), refreshed live beside glowGain; GlowPass
     * composites at 2x this. glowSourcePass is set only
     * while GlowPass redraws glow faces into its source
     * FBO (DrawablePrim stages uMatMode 4 then). */
    public float glowStrength = 0.325f;
    public boolean glowSourcePass;
    /* BUILD 9.142: true only while DrawableHUD
     * draws a HUD attachment (pass 3). Pass 3 is
     * overloaded (CAV rigid fallback, glow-source
     * non-rigged, selection highlight), so HUD
     * material suppression (Perf9142) gates on
     * this flag, never on passMask alone. Set and
     * restored by DrawableHUD.Draw; default false
     * everywhere else, incl. hover-text HUD draw. */
    public boolean hudAttachmentPass9142;
    /* BUILD 9.203: true only while DrawableObject
     * draws a worn/HUD attachment (set/restored at
     * its Draw/DrawRigged/DrawRigged30 choke points,
     * OR-nested). Parcel media must never paint a
     * worn face whose diffuse texture happens to be
     * the parcel MediaID (scan123: hands/makeup went
     * black); an intended MOAP face worn on purpose
     * still shows. Default false everywhere else. */
    public boolean wornAttachmentPass9203;
    /* BUILD 9.95: dynamic lighting + sun shadows live
     * state, refreshed beside glow. dynamicLightCap /
     * shadowMapSize are the Adaptive-graded effective
     * values (0 = off). lightCount + the uniform arrays
     * are filled per frame by LightingPass (nearest
     * light prims); shadowEnabledThisFrame is true only
     * while a valid shadow map is bound on unit 5
     * (BUILD 9.96: unit 4 is the sky bloom texture).
     * shadowCasterPass mirrors glowSourcePass: set only
     * while LightingPass redraws casters (uMatMode 5). */
    public int dynamicLightCap = 0;
    public int shadowMapSize = 0;
    public int lightCount = 0;
    public final float[] lightPosRadius = new float[24];
    public final float[] lightColorFalloff = new float[24];
    public boolean shadowEnabledThisFrame = false;
    public float shadowTexel = 0.0f;
    public final float[] shadowMatrix = new float[16];
    public boolean shadowCasterPass = false;
    /* BUILD 9.112 (F1 narrowed): staged material-state
     * cache, one per RenderContext (one GL context
     * generation; a new context starts empty). See
     * StagedMaterialCache for the key/invalidation
     * contract. */
    /* BUILD 9.131: shader bind/MVP/scale cache +
     * model-matrix version (bumped on every
     * glModel* mutation so an MVP skip can never
     * serve a stale camera/HUD matrix). */
    public final ShaderStateCache9131 shaderStateCache9131 =
            new ShaderStateCache9131();
    private long modelMatrixVersion9131;
    public final void invalidateShaderState9131() {
        this.shaderStateCache9131.invalidate();
    }
    public final StagedMaterialCache stagedMaterialCache =
            new StagedMaterialCache();

    public final void refreshLiveGlowSettings() {
        GlobalOptions options = GlobalOptions.INSTANCE.getInstance();
        /* BUILD 9.103 (D4): Materials shading gate was
         * sampled once at context creation while
         * application read the global live, so a
         * mid-session toggle (or Adaptive forcing
         * materials off) left records and shading
         * disagreeing until context rebuild. Refresh
         * it per frame like fullbright/glow; records
         * are retained either way for classification
         * (9.34), and application re-runs on the next
         * delivery/poke. */
        if (options.materialsEnabled != this.materialsEnabled) {
            this.materialsEnabled = options.materialsEnabled;
            /* BUILD 9.106: toggle flip (incl. Adaptive
             * forcing materials off/on) re-applies
             * material state over live objects. Sampled
             * per frame here, so the Adaptive poll's
             * pref-reload + reapply flip-flop between
             * frames never sweeps. */
            com.lumiyaviewer.lumiya.slproto.objects
                    .SLObjectInfo.sweepMaterialsToggle();
        }
        this.fullbrightEnabled = options.fullbrightEnabled;
        this.glowGain = options.glowSurfaceGain;
        this.glowStrength = options.glowStrength;
        this.dynamicLightCap = options.dynamicLightCap;
        this.shadowMapSize = options.shadowMapSize;
    }
    private final WaterProgram waterProgram;
    private float waterTime;
    public final WindlightDay windlightDay;
    private final WindlightPreset windlightPreset;
    private final WindlightSky windlightSky;
    private final BasicSky basicSky;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final float[] _tempGluUnProjectData = new float[40];

    @JvmStatic
    public static final int gluUnProject(float f, float f2, float f3, float[] fArr, int i, float[] fArr2, int i2, int[] iArr, int i3, float[] fArr3, int i4) {
        return INSTANCE.gluUnProject(f, f2, f3, fArr, i, fArr2, i2, iArr, i3, fArr3, i4);
    }

    /* JADX WARN: Code duplicated, block: B:26:0x015e  */
    public RenderContext(EGLConfig eglConfig, GpuCapabilities gpuCapabilities, int avatarCountLimit, boolean terrainTextures, int fontSize, boolean useExternalTextures, Object renderer) {
        boolean gl30;
        Shaders30 shaders30;
        Intrinsics.checkNotNullParameter(eglConfig, "eglConfig");
        Intrinsics.checkNotNullParameter(gpuCapabilities, "gpuCapabilities");
        this.gpuCapabilities = gpuCapabilities;
        this.viewportRect = new int[4];
        this.textScaleFactor = 1.0f;
        this.FOVAngle = 60.0f;
        this.aspectRatio = 1.0f;
        this.nearPlane = 0.5f;
        boolean compileErrors = true;
        this.projectionMatrix = new MatrixStack(0, 1, null);
        this.projectionHUDMatrix = new MatrixStack(0, 1, null);
        this.modelViewMatrix = new MatrixStack(0, 1, null);
        this.objWorldMatrix = new MatrixStack(0, 1, null);
        this.scaleX = 1.0f;
        this.scaleY = 1.0f;
        this.scaleZ = 1.0f;
        this.windlightDay = new WindlightDay();
        this.myAviPosition = new LLVector3();
        this.frameCamera = new LLVector3();
        this.frameKeepBuffers = new LinkedList();
        this.frameKeepTextures = new LinkedList();
        this.frameKeepBitmaps = new LinkedList();
        this.activeOcclusionQueries = new LinkedList<>();
        String strNullToEmpty = Strings.nullToEmpty(this.gpuCapabilities.getGlRenderer());
        Intrinsics.checkNotNullExpressionValue(strNullToEmpty, "nullToEmpty(...)");
        this.glRenderer = strNullToEmpty;
        boolean gl31 = this.gpuCapabilities.getSelectedTier() != GpuCapabilities.CompatibilityTier.TIER_C;
        boolean reportsEs11 = this.gpuCapabilities.getReportsEs11();
        boolean supportsVbo = this.gpuCapabilities.getSupportsVbo();
        this.hasGL20 = gl31;
        this.hasGL11 = reportsEs11;
        this.hasVBO = supportsVbo;
        this.useVBO = gl31 || this.gpuCapabilities.getSupportsEs3() || (reportsEs11 && supportsVbo);
        this.useFXAA = gl31 ? GlobalOptions.INSTANCE.getInstance().useFXAA : false;
        this.materialsEnabled = GlobalOptions.INSTANCE.getInstance().materialsEnabled;
        this.refreshLiveGlowSettings();
        if (gl31) {
            GPUDetection gpuDetection = new GPUDetection(this.glRenderer);
            Debug.AlwaysPrintf("Detected GPU family '%s', version '%s', numeric version %d", gpuDetection.detectedFamily.or(EnvironmentCompat.MEDIA_UNKNOWN), gpuDetection.detectedVersion.or(EnvironmentCompat.MEDIA_UNKNOWN), Integer.valueOf(gpuDetection.detectedNumericVersion));
            HashMap hashMap = new HashMap();
            hashMap.put("__NUM_BASE_JOINTS__", "26");
            hashMap.put("__NUM_BASE_BONE_VECTORS__", "156");
            hashMap.put("__MAX_RIGGED_MESH_BONES__", String.valueOf(SLSkeletonBoneID.VALUES.length + 47));
            hashMap.put("__MAX_RIGGED_MESH_JOINTS__", String.valueOf(MeshData.INSTANCE.getMAX_RIGGED_MESH_JOINTS()));
            if (gpuCapabilities.getGlExtensions() != null && gpuCapabilities.getGlExtensions().contains("GL_OES_standard_derivatives")) {
                hashMap.put("__DERIVATIVES__", "");
            }
            if (Intrinsics.areEqual(gpuDetection.detectedFamily.or(""), GPUDetection.GPU_FAMILY_ADRENO)) {
                hashMap.put("__ADRENO__", "");
                if (this.gpuCapabilities.getQuirkDisableEs3Shaders()) {
                    gl30 = false;
                } else {
                    gl30 = gl31;
                }
            } else {
                gl30 = gl31;
            }
            ShaderPreprocessor shaderPreprocessor = new ShaderPreprocessor(hashMap);
            this.primProgram = new PrimProgram(false);
            this.primOpaqueProgram = new PrimProgram(true);
            this.waterProgram = new WaterProgram();
            this.avatarProgram = new AvatarProgram();
            this.flexiPrimProgram = new FlexiPrimProgram(false);
            this.flexiPrimOpaqueProgram = new FlexiPrimProgram(true);
            this.riggedMeshProgram = new RiggedMeshProgram(false);
            this.riggedMeshOpaqueProgram = new RiggedMeshProgram(true);
            this.fxaaProgram = new FXAAProgram();
            this.skyProgram = GlobalOptions.INSTANCE.getInstance().renderClouds ? new SkyCloudsProgram() : new SkyProgram();
            this.quadProgram = new QuadProgram();
            this.starsProgram = new StarsProgram();
            if (useExternalTextures) {
                this.extTextureProgram = new RawShaderProgram(true);
                this.rawShaderProgram = new RawShaderProgram(false);
            } else {
                this.extTextureProgram = null;
                this.rawShaderProgram = null;
            }
            Debug.Printf("Renderer: Going to compile shaders.", new Object[0]);
            try {
                compileShaders(shaderPreprocessor);
                compileErrors = false;
            } catch (ShaderCompileException e) {
                Debug.Warning(e);
            }
            Debug.AlwaysPrintf("Renderer: Shaders compiled, errors: %b.", Boolean.valueOf(compileErrors));
            if (gl30) {
                try {
                    shaders30 = Shaders30.INSTANCE.create(shaderPreprocessor);
                } catch (ShaderCompileException e2) {
                    Debug.Printf("Renderer: 3.0 shaders failed to compile: " + e2.getMessage(), new Object[0]);
                    shaders30 = null;
                }
                if (shaders30 != null) {
                    Debug.AlwaysPrintf("Renderer: 3.0 shaders compiled.", new Object[0]);
                    this.riggedMeshProgram30 = shaders30.getRiggedMeshProgram30();
                    this.riggedMeshProgramOpaque30 = shaders30.getRiggedMeshProgramOpaque30();
                    this.boundingBoxProgram = shaders30.getBoundingBoxProgram();
                } else {
                    Debug.AlwaysPrintf("Renderer: 3.0 shaders did not compile.", new Object[0]);
                    this.riggedMeshProgram30 = null;
                    this.riggedMeshProgramOpaque30 = null;
                    this.boundingBoxProgram = null;
                    gl31 = false;
                }
            } else {
                this.riggedMeshProgram30 = null;
                this.riggedMeshProgramOpaque30 = null;
                this.boundingBoxProgram = null;
            }
            /* BUILD 9.129: instancing program, isolated
             * compile like Shaders30 -- a failure must
             * never take the scene programs down. */
            if (gl30 && !compileErrors) {
                try {
                    InstancedPrimProgram instanced =
                            new InstancedPrimProgram();
                    instanced.Compile(shaderPreprocessor);
                    if (instanced.instanceAttribsValid()) {
                        this.instancedPrimProgram = instanced;
                        Debug.AlwaysPrintf(
                                "Renderer: instancing program compiled.",
                                new Object[0]);
                    } else {
                        Debug.AlwaysPrintf(
                                "Renderer: instancing attribs unresolved; instancing off.",
                                new Object[0]);
                    }
                } catch (Throwable t) {
                    Debug.Printf(
                            "Renderer: instancing program failed: "
                                    + t.getMessage(),
                            new Object[0]);
                    this.instancedPrimProgram = null;
                }
            }
            gl31 = gl30;
        } else {
            this.primProgram = null;
            this.primOpaqueProgram = null;
            this.waterProgram = null;
            this.avatarProgram = null;
            this.flexiPrimProgram = null;
            this.flexiPrimOpaqueProgram = null;
            this.riggedMeshProgram = null;
            this.riggedMeshOpaqueProgram = null;
            this.riggedMeshProgram30 = null;
            this.riggedMeshProgramOpaque30 = null;
            this.boundingBoxProgram = null;
            this.fxaaProgram = null;
            this.skyProgram = null;
            this.quadProgram = null;
            this.starsProgram = null;
            this.extTextureProgram = null;
            this.rawShaderProgram = null;
            compileErrors = false;
        }
        this.hasGL30 = gl31;
        this.shaderCompileErrors = compileErrors;
        this.quad = new Quad();
        this.glResourceManager = new GLResourceManager();
        this.windlightPreset = new WindlightPreset();
        this.loadQueue = createLoadQueue(eglConfig);
        this.drawableStore = new DrawableStore(this.loadQueue, gl31, avatarCountLimit, terrainTextures, fontSize, renderer);
        this.boundingBox = (compileErrors || !gl31) ? null : new BoundingBox(this);
        this.windlightSky = this.hasGL20 ? new WindlightSky(this) : null;
        this.basicSky = this.hasGL20 ? null : new BasicSky();
        this.renderBackend = RenderBackendFactory.INSTANCE.createBackend();
        this.renderBackend.onContextInitialized(this);
        this.crosshairTexture = supportsVbo ? GLLoadedTexture.INSTANCE.loadFromAssets(this, LumiyaApp.INSTANCE.getContext(), "misc/crosshair.png") : null;
    }

    public final GpuCapabilities getGpuCapabilities() {
        return this.gpuCapabilities;
    }

    public final boolean getHasGL20() {
        return this.hasGL20;
    }

    public final boolean getHasGL11() {
        return this.hasGL11;
    }

    public final boolean getHasGL30() {
        return this.hasGL30;
    }

    public final boolean getHasVBO() {
        return this.hasVBO;
    }

    public final boolean getUseVBO() {
        return this.useVBO;
    }

    public final boolean getUseFXAA() {
        return this.useFXAA;
    }

    public final AvatarProgram getAvatarProgram() {
        return this.avatarProgram;
    }

    public final BoundingBox getBoundingBox() {
        return this.boundingBox;
    }

    public final BoundingBoxProgram getBoundingBoxProgram() {
        return this.boundingBoxProgram;
    }

    public final GLLoadedTexture getCrosshairTexture() {
        return this.crosshairTexture;
    }

    public final PrimProgram getCurPrimProgram() {
        return this.curPrimProgram;
    }

    public final void setCurPrimProgram(PrimProgram primProgram) {
        /* BUILD 9.112: a program switch invalidates the
         * staged-state cache (single slot, program-keyed;
         * begin() also re-keys, this is the explicit
         * fence for direct writers). */
        if (this.curPrimProgram != primProgram) {
            this.stagedMaterialCache.invalidate();
            /* BUILD 9.131: a program switch/null is an
             * external-bind fence for the shader cache
             * (terrain/avatar/sky passes reset cur to
             * null around their own binds). */
            this.shaderStateCache9131.invalidate();
        }
        this.curPrimProgram = primProgram;
    }

    public final float getDrawDistance() {
        return this.drawDistance;
    }

    public final void setDrawDistance(float f) {
        this.drawDistance = f;
    }

    public final DrawableStore getDrawableStore() {
        return this.drawableStore;
    }

    public final RawShaderProgram getExtTextureProgram() {
        return this.extTextureProgram;
    }

    public final FlexiPrimProgram getFlexiPrimOpaqueProgram() {
        return this.flexiPrimOpaqueProgram;
    }

    public final FlexiPrimProgram getFlexiPrimProgram() {
        return this.flexiPrimProgram;
    }

    public final FXAAProgram getFxaaProgram() {
        return this.fxaaProgram;
    }

    public final GLResourceManager getGlResourceManager() {
        return this.glResourceManager;
    }

    public final PrimProgram getPrimOpaqueProgram() {
        return this.primOpaqueProgram;
    }

    public final PrimProgram getPrimProgram() {
        return this.primProgram;
    }

    public final InstancedPrimProgram
            getInstancedPrimProgram() {
        return this.instancedPrimProgram;
    }

    public final Quad getQuad() {
        return this.quad;
    }

    public final QuadProgram getQuadProgram() {
        return this.quadProgram;
    }

    public final RawShaderProgram getRawShaderProgram() {
        return this.rawShaderProgram;
    }

    public final RenderBackend getRenderBackend() {
        return this.renderBackend;
    }

    public final RiggedMeshProgram getRiggedMeshProgram() {
        return this.riggedMeshProgram;
    }

    public final RiggedMeshProgram getRiggedMeshOpaqueProgram() {
        return this.riggedMeshOpaqueProgram;
    }

    public final SkyProgram getSkyProgram() {
        return this.skyProgram;
    }

    public final StarsProgram getStarsProgram() {
        return this.starsProgram;
    }

    public final WaterProgram getWaterProgram() {
        return this.waterProgram;
    }

    public final float getWaterTime() {
        return this.waterTime;
    }

    public final void setWaterTime(float f) {
        this.waterTime = f;
    }

    public final WindlightPreset getWindlightPreset() {
        return this.windlightPreset;
    }

    public final WindlightSky getWindlightSky() {
        return this.windlightSky;
    }

    public final BasicSky getBasicSky() {
        return this.basicSky;
    }

    /* JADX INFO: compiled from: RenderContext.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0002\u0018\u0000 \u000f2\u00020\u0001:\u0001\u000fB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\r\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\f¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/RenderContext$Shaders30;", "", "shaderPreprocessor", "Lcom/lumiyaviewer/lumiya/render/shaders/ShaderPreprocessor;", "(Lcom/lumiyaviewer/lumiya/render/shaders/ShaderPreprocessor;)V", "boundingBoxProgram", "Lcom/lumiyaviewer/lumiya/render/shaders/BoundingBoxProgram;", "getBoundingBoxProgram", "()Lcom/lumiyaviewer/lumiya/render/shaders/BoundingBoxProgram;", "riggedMeshProgram30", "Lcom/lumiyaviewer/lumiya/render/shaders/RiggedMeshProgram30;", "getRiggedMeshProgram30", "()Lcom/lumiyaviewer/lumiya/render/shaders/RiggedMeshProgram30;", "riggedMeshProgramOpaque30", "getRiggedMeshProgramOpaque30", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class Shaders30 {

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);
        private final BoundingBoxProgram boundingBoxProgram;
        private final RiggedMeshProgram30 riggedMeshProgram30;
        private final RiggedMeshProgram30 riggedMeshProgramOpaque30;

        public /* synthetic */ Shaders30(ShaderPreprocessor shaderPreprocessor, DefaultConstructorMarker defaultConstructorMarker) throws ShaderCompileException {
            this(shaderPreprocessor);
        }

        @JvmStatic
        public static final Shaders30 create(ShaderPreprocessor shaderPreprocessor) throws ShaderCompileException {
            return INSTANCE.create(shaderPreprocessor);
        }

        private Shaders30(ShaderPreprocessor shaderPreprocessor) throws ShaderCompileException {
            this.riggedMeshProgram30 = new RiggedMeshProgram30(false);
            this.riggedMeshProgramOpaque30 = new RiggedMeshProgram30(true);
            this.boundingBoxProgram = new BoundingBoxProgram();
            this.riggedMeshProgram30.Compile(shaderPreprocessor);
            this.riggedMeshProgramOpaque30.Compile(shaderPreprocessor);
            this.boundingBoxProgram.Compile(shaderPreprocessor);
        }

        public final BoundingBoxProgram getBoundingBoxProgram() {
            return this.boundingBoxProgram;
        }

        public final RiggedMeshProgram30 getRiggedMeshProgram30() {
            return this.riggedMeshProgram30;
        }

        public final RiggedMeshProgram30 getRiggedMeshProgramOpaque30() {
            return this.riggedMeshProgramOpaque30;
        }

        /* JADX INFO: compiled from: RenderContext.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/RenderContext$Shaders30$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/render/RenderContext$Shaders30;", "shaderPreprocessor", "Lcom/lumiyaviewer/lumiya/render/shaders/ShaderPreprocessor;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final Shaders30 create(ShaderPreprocessor shaderPreprocessor) throws ShaderCompileException {
                Intrinsics.checkNotNullParameter(shaderPreprocessor, "shaderPreprocessor");
                return new Shaders30(shaderPreprocessor, null);
            }
        }
    }

    private final void compileShaders(ShaderPreprocessor shaderPreprocessor) throws ShaderCompileException {
        if (this.hasGL20) {
            PrimProgram primProgram = this.primProgram;
            Intrinsics.checkNotNull(primProgram);
            primProgram.Compile(shaderPreprocessor);
            PrimProgram primProgram2 = this.primOpaqueProgram;
            Intrinsics.checkNotNull(primProgram2);
            primProgram2.Compile(shaderPreprocessor);
            WaterProgram waterProgram = this.waterProgram;
            Intrinsics.checkNotNull(waterProgram);
            waterProgram.Compile(shaderPreprocessor);
            AvatarProgram avatarProgram = this.avatarProgram;
            Intrinsics.checkNotNull(avatarProgram);
            avatarProgram.Compile(shaderPreprocessor);
            FlexiPrimProgram flexiPrimProgram = this.flexiPrimProgram;
            Intrinsics.checkNotNull(flexiPrimProgram);
            flexiPrimProgram.Compile(shaderPreprocessor);
            FlexiPrimProgram flexiPrimProgram2 = this.flexiPrimOpaqueProgram;
            Intrinsics.checkNotNull(flexiPrimProgram2);
            flexiPrimProgram2.Compile(shaderPreprocessor);
            RiggedMeshProgram riggedMeshProgram = this.riggedMeshProgram;
            Intrinsics.checkNotNull(riggedMeshProgram);
            riggedMeshProgram.Compile(shaderPreprocessor);
            RiggedMeshProgram riggedMeshOpaqueProgram = this.riggedMeshOpaqueProgram;
            Intrinsics.checkNotNull(riggedMeshOpaqueProgram);
            riggedMeshOpaqueProgram.Compile(shaderPreprocessor);
            FXAAProgram fXAAProgram = this.fxaaProgram;
            Intrinsics.checkNotNull(fXAAProgram);
            fXAAProgram.Compile(shaderPreprocessor);
            SkyProgram skyProgram = this.skyProgram;
            Intrinsics.checkNotNull(skyProgram);
            skyProgram.Compile(shaderPreprocessor);
            StarsProgram starsProgram = this.starsProgram;
            Intrinsics.checkNotNull(starsProgram);
            starsProgram.Compile(shaderPreprocessor);
            QuadProgram quadProgram = this.quadProgram;
            Intrinsics.checkNotNull(quadProgram);
            quadProgram.Compile(shaderPreprocessor);
            RawShaderProgram rawShaderProgram = this.extTextureProgram;
            if (rawShaderProgram != null) {
                rawShaderProgram.Compile(shaderPreprocessor);
            }
            RawShaderProgram rawShaderProgram2 = this.rawShaderProgram;
            if (rawShaderProgram2 != null) {
                rawShaderProgram2.Compile(shaderPreprocessor);
            }
        }
    }

    private final void clearRiggingMeshData() {
        this.boundMeshRiggingData = null;
    }

    private final GLLoadQueue createLoadQueue(EGLConfig eglConfig) {
        Debug.Printf("TexLoad: creating load queue.", new Object[0]);
        if (this.hasGL20 && !this.gpuCapabilities.getQuirkDisableAsyncLoadQueue()) {
            EGL egl = EGLContext.getEGL();
            if (egl instanceof EGL10) {
                try {
                    EGLDisplay display = ((EGL10) egl).eglGetCurrentDisplay();
                    if (display != null && !Intrinsics.areEqual(display, EGL10.EGL_NO_DISPLAY)) {
                        EGLDisplay eGLDisplayEglGetCurrentDisplay = ((EGL10) egl).eglGetCurrentDisplay();
                        Intrinsics.checkNotNullExpressionValue(eGLDisplayEglGetCurrentDisplay, "eglGetCurrentDisplay(...)");
                        return new GLAsyncLoadQueue(this, (EGL10) egl, eGLDisplayEglGetCurrentDisplay, eglConfig, this.hasGL30);
                    }
                } catch (InstantiationException e) {
                    Debug.Warning(e);
                }
            }
        }
        return new GLSyncLoadQueue();
    }

    private final void initPrimProgram(PrimProgram primProgram, boolean useWindlight) {
        this.renderBackend.useProgram(primProgram.getHandle());
        this.renderBackend.setUniform1i(primProgram.sTexture, 0);
        primProgram.SetupLighting(this, useWindlight ? this.windlightPreset : null);
    }

    public final void clearFrameKeeps$app_debug() {
        this.frameKeepTextures.clear();
        this.frameKeepBuffers.clear();
        this.frameKeepBitmaps.clear();
    }

    public final void keepBuffer(DirectByteBuffer directByteBuffer) {
        Intrinsics.checkNotNullParameter(directByteBuffer, "directByteBuffer");
        this.frameKeepBuffers.add(directByteBuffer);
    }

    public final void keepTexture(Bitmap bitmap) {
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        this.frameKeepBitmaps.add(bitmap);
    }

    public final void keepTexture(OpenJPEG openJPEG) {
        Intrinsics.checkNotNullParameter(openJPEG, "openJPEG");
        this.frameKeepTextures.add(openJPEG);
    }

    public final void runLoadQueue$app_debug() {
        this.loadQueue.RunLoadQueue(this);
    }

    /* BUILD 9.81: completions land during rotation too,
     * smaller budget while responsive (was: skipped
     * entirely until finger-up, then metered out). */
    public final void runLoadQueue$app_debug(boolean responsive) {
        /* BUILD 9.137 sampling: GL load queue
         * (texture upload completions; nested in
         * renderFrame, outermost sampled wins). */
        int sampleToken9137 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_GL_LOAD_QUEUE);
        try {
            runLoadQueue9137(responsive);
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9137);
        }
    }

    private final void runLoadQueue9137(boolean responsive) {
        /* BUILD 9.127: streaming tightens the per-frame
         * completion budget only under Adaptive/thermal
         * pressure; otherwise (and toggle OFF) the exact
         * 9.126 budget. At least one completion always
         * runs, so this paces, never stalls. */
        /* BUILD 9.137 allocation: packed budget --
         * was a fresh long[2] every frame. Values
         * identical (TextureStreaming seam test);
         * OFF keeps the exact 9.136 array form. */
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            long packed = com.lumiyaviewer.lumiya.res
                    .textures.TextureStreaming
                    .completionBudgetPacked9137(
                            com.lumiyaviewer.lumiya.res
                                    .textures
                                    .TextureStreaming
                                    .enabled(),
                            responsive,
                            GlobalOptions.INSTANCE
                                    .getInstance()
                                    .adaptiveLevel,
                            com.lumiyaviewer.lumiya.res
                                    .textures.TextureCache
                                    .thermalShedLevel());
            com.lumiyaviewer.lumiya.render.Perf9137
                    .budgetPacked9137++;
            this.loadQueue.RunLoadQueue(this,
                    (int) (packed >>> 32),
                    packed & 0xffffffffL);
        } else {
            long[] budget = com.lumiyaviewer.lumiya.res
                    .textures.TextureStreaming
                    .completionBudget(
                            com.lumiyaviewer.lumiya.res
                                    .textures
                                    .TextureStreaming
                                    .enabled(),
                            responsive,
                            GlobalOptions.INSTANCE
                                    .getInstance()
                                    .adaptiveLevel,
                            com.lumiyaviewer.lumiya.res
                                    .textures.TextureCache
                                    .thermalShedLevel());
            this.loadQueue.RunLoadQueue(this,
                    (int) budget[0], budget[1]);
        }
    }

    public final void stopLoadQueue$app_debug() {
        this.loadQueue.StopLoadQueue();
    }

    public final void bindFaceTexture(DrawableFaceTexture drawableFaceTexture) {
        /* BUILD 9.174 census (dev only): bind calls
         * per frame (actual rebinds below). */
        if (Perf9174.censusEnabled9174
                && this.boundFaceTexture
                        != drawableFaceTexture) {
            Perf9174.noteCensusBind9174();
        }
        if (this.boundFaceTexture != drawableFaceTexture) {
            this.boundFaceTexture = drawableFaceTexture;
            boolean glDraw = drawableFaceTexture != null ? drawableFaceTexture.GLDraw(this) : false;
            PrimProgram primProgram = this.curPrimProgram;
            if (primProgram != null) {
                primProgram.setTextureEnabled(glDraw);
            }
            if (!glDraw) {
                this.renderBackend.unbindTexture2D();
            }
        }
    }

    /* BUILD 9.191: a compiled outfit chunk bound
     * its own palette to binding 2; the per-mesh
     * rigging cache must not believe a mesh palette
     * is still bound afterwards. */
    public final void noteOutfitPaletteBound9191() {
        this.boundMeshRiggingData = null;
    }

    public final void bindRiggingMeshData(MeshRiggingData meshRiggingData) {
        if (this.boundMeshRiggingData != meshRiggingData) {
            if (meshRiggingData != null) {
                meshRiggingData.SetupBuffers30(this);
            }
            this.boundMeshRiggingData = meshRiggingData;
        }
    }

    public final void clearFaceTexture() {
        this.boundFaceTexture = null;
    }

    public final void clearRiggedMeshProgram() {
        /* BUILD 9.190: pass boundary -- cull state
         * may be restaged by the next pass owner. */
        this.cullShadow9190.invalidate();
        this.stagedMaterialCache.invalidate();
        this.shaderStateCache9131.invalidate();
        this.currentRiggedMeshProgram = null;
        this.curPrimProgram = null;
        GLES30.glBindVertexArray(0);
        this.renderBackend.unbindTexture2D();
        this.renderBackend.useProgram(0);
        clearRiggingMeshData();
        clearFaceTexture();
    }

    public final void enqueueOcclusionQuery(GLQuery glQuery) {
        Intrinsics.checkNotNullParameter(glQuery, "glQuery");
        this.activeOcclusionQueries.add(glQuery);
    }

    /* JADX INFO: renamed from: getActiveProjectionMatrix$app_debug, reason: from getter */
    public final MatrixStack getActiveProjectionMatrix() {
        return this.activeProjectionMatrix;
    }

    /* JADX INFO: renamed from: getShaderCompileErrors$app_debug, reason: from getter */
    public final boolean getShaderCompileErrors() {
        return this.shaderCompileErrors;
    }

    public final void glBindArrayBuffer(int i) {
        if (this.hasGL20) {
            GLES20.glBindBuffer(34962, i);
        } else {
            GLES11.glBindBuffer(34962, i);
        }
    }

    public final void glBindElementArrayBuffer(int i) {
        if (this.hasGL20) {
            GLES20.glBindBuffer(34963, i);
        } else {
            GLES11.glBindBuffer(34963, i);
        }
    }

    public final void glBufferArrayData(int size, Buffer buffer, boolean dynamic) {
        Intrinsics.checkNotNullParameter(buffer, "buffer");
        int usage = dynamic ? 35048 : 35044;
        if (!this.hasGL20) {
            GLES11.glBufferData(34962, size, buffer, usage);
        } else {
            GLES20.glBufferData(34962, size, buffer, usage);
        }
    }

    public final void glBufferElementArrayData(int size, Buffer buffer, boolean dynamic) {
        Intrinsics.checkNotNullParameter(buffer, "buffer");
        int usage = dynamic ? 35048 : 35044;
        if (!this.hasGL20) {
            GLES11.glBufferData(34963, size, buffer, usage);
        } else {
            GLES20.glBufferData(34963, size, buffer, usage);
        }
    }

    public final void glGenBuffers(int count, int[] buffers, int offset) {
        Intrinsics.checkNotNullParameter(buffers, "buffers");
        if (!this.hasGL20) {
            GLES11.glGenBuffers(count, buffers, offset);
        } else {
            GLES20.glGenBuffers(count, buffers, offset);
        }
    }

    /* BUILD 9.131 shader cost: bind primProgram +
     * stage uMVPMatrix + uObjCoordScale for one
     * prim draw. Cached path (toggle ON, passes
     * 1/2, not highlight): skip whichever of the
     * three GL calls is provably already correct
     * (ShaderStateCache9131). Every other case is
     * the exact 9.130 submission for the call
     * site: oldAlwaysBind=true (DrawablePrim.Draw)
     * binds + uploads MVP unconditionally;
     * oldAlwaysBind=false (DrawFast20) binds +
     * uploads MVP only on a program change; the
     * scale vector uploads unconditionally in both
     * old paths. HUD pass 3 / highlight also
     * invalidate, so their writes cannot poison a
     * later skip (9.29 fence). GL20 only; callers
     * gate on hasGL20 exactly as before.
     * uObjWorldMatrix stays per-prim in the caller
     * (it genuinely changes every prim). */
    public final void applyPrimProgram9131(
            com.lumiyaviewer.lumiya.render.shaders
                    .PrimProgram program,
            int pass, boolean highlight,
            boolean oldAlwaysBind) {
        if (program == null) return;
        boolean cached = Perf9131.shaderCacheEnabled()
                && (pass == 1 || pass == 2)
                && !highlight;
        if (!cached) {
            /* Any uncached submission writes bind/MVP/
             * scale outside the cache's records; drop
             * them so a later cached skip can never
             * serve stale state (toggle OFF->ON,
             * HUD/highlight). */
            this.shaderStateCache9131.invalidate();
            if (oldAlwaysBind
                    || this.curPrimProgram != program) {
                setCurPrimProgram(program);
                GLES20.glUseProgram(program.getHandle());
                glModelApplyMatrix(program.uMVPMatrix);
                Perf9131.shaderBindRequests++;
                Perf9131.shaderBindsIssued++;
                Perf9131.shaderMvpRequests++;
                Perf9131.shaderMvpIssued++;
            }
            glObjScaleApplyVector(program.uObjCoordScale);
            Perf9131.shaderScaleRequests++;
            Perf9131.shaderScaleIssued++;
            return;
        }
        if (this.shaderStateCache9131
                .bindNeeded(program)) {
            setCurPrimProgram(program);
            GLES20.glUseProgram(program.getHandle());
            this.shaderStateCache9131
                    .recordBind(program);
        } else if (this.curPrimProgram != program) {
            /* Cache says bound but cur disagrees (an
             * external writer set cur directly):
             * trust cur, rebind, never skip wrong. */
            Perf9131.shaderBindsSaved--;
            Perf9131.shaderBindsIssued++;
            setCurPrimProgram(program);
            GLES20.glUseProgram(program.getHandle());
            this.shaderStateCache9131
                    .recordBind(program);
        }
        if (this.shaderStateCache9131.mvpNeeded(
                program, this.modelMatrixVersion9131)) {
            glModelApplyMatrix(program.uMVPMatrix);
            this.shaderStateCache9131.recordMvp(
                    program, this.modelMatrixVersion9131);
        }
        if (this.shaderStateCache9131.scaleNeeded(
                program, this.scaleX, this.scaleY,
                this.scaleZ)) {
            glObjScaleApplyVector(program.uObjCoordScale);
            this.shaderStateCache9131.recordScale(
                    program, this.scaleX, this.scaleY,
                    this.scaleZ);
        }
    }

    public final void glModelApplyMatrix(int uniformLocation) {
        if (this.hasGL20) {
            this.modelViewMatrix.glApplyUniformMatrix(uniformLocation);
        }
    }

    public final void glModelMultMatrixf(float[] floats, int offset) {
        this.modelMatrixVersion9131++;
        Intrinsics.checkNotNullParameter(floats, "floats");
        if (!this.hasGL20) {
            GLES10.glMultMatrixf(floats, offset);
        }
        this.modelViewMatrix.glMultMatrixf(floats, offset);
    }

    public final void glModelPopMatrix() {
        this.modelMatrixVersion9131++;
        if (!this.hasGL20) {
            GLES10.glPopMatrix();
        }
        this.modelViewMatrix.glPopMatrix();
    }

    public final void glModelPushAndMultMatrixf(float[] floats, int offset) {
        this.modelMatrixVersion9131++;
        Intrinsics.checkNotNullParameter(floats, "floats");
        if (!this.hasGL20) {
            GLES10.glPushMatrix();
            GLES10.glMultMatrixf(floats, offset);
        }
        this.modelViewMatrix.glPushAndMultMatrixf(floats, offset);
    }

    public final void glModelPushMatrix() {
        this.modelMatrixVersion9131++;
        if (!this.hasGL20) {
            GLES10.glPushMatrix();
        }
        this.modelViewMatrix.glPushMatrix();
    }

    public final void glModelResetIdentity$app_debug() {
        this.modelMatrixVersion9131++;
        this.modelViewMatrix.reset();
        this.modelViewMatrix.glLoadIdentity();
        this.objWorldMatrix.reset();
        this.objWorldMatrix.glLoadIdentity();
        this.scaleX = 1.0f;
        this.scaleY = 1.0f;
        this.scaleZ = 1.0f;
    }

    public final void glModelRotatef$app_debug(float angle, float x, float y, float z) {
        this.modelMatrixVersion9131++;
        if (!this.hasGL20) {
            GLES10.glRotatef(angle, x, y, z);
        }
        this.modelViewMatrix.glRotatef(angle, x, y, z);
    }

    public final void glModelScalef(float x, float y, float z) {
        this.modelMatrixVersion9131++;
        if (!this.hasGL20) {
            GLES10.glScalef(x, y, z);
        }
        this.modelViewMatrix.glScalef(x, y, z);
    }

    public final void glModelTranslatef(float x, float y, float z) {
        this.modelMatrixVersion9131++;
        if (!this.hasGL20) {
            GLES10.glTranslatef(x, y, z);
        }
        this.modelViewMatrix.glTranslatef(x, y, z);
    }

    public final void glObjScaleApplyVector(int uniformLocation) {
        if (this.hasGL20) {
            this.renderBackend.setUniform4f(uniformLocation, this.scaleX, this.scaleY, this.scaleZ, 1.0f);
        }
    }

    public final void glObjWorldApplyMatrix(int uniformLocation) {
        if (this.hasGL20) {
            this.objWorldMatrix.glApplyUniformMatrix(uniformLocation);
        }
    }

    public final void glObjWorldPopMatrix() {
        if (!this.hasGL20) {
            GLES10.glPopMatrix();
        }
        this.objWorldMatrix.glPopMatrix();
    }

    public final void glObjWorldPushAndLoadMatrixf(float[] floats, int offset) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        if (!this.hasGL20) {
            GLES10.glPushMatrix();
            GLES10.glLoadMatrixf(this.modelViewMatrix.getMMatrix(), this.modelViewMatrix.getMTop());
            GLES10.glMultMatrixf(floats, offset);
        }
        this.objWorldMatrix.glPushAndLoadMatrixf(floats, offset);
    }

    public final void glObjWorldPushAndMultMatrixf(float[] floats, int offset) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        if (!this.hasGL20) {
            GLES10.glPushMatrix();
            GLES10.glMultMatrixf(floats, offset);
        }
        this.objWorldMatrix.glPushAndMultMatrixf(floats, offset);
    }

    public final void glObjWorldTranslatef(float x, float y, float z) {
        if (!this.hasGL20) {
            GLES10.glTranslatef(x, y, z);
        }
        this.objWorldMatrix.glTranslatef(x, y, z);
    }

    public final void glPopObjectScale$app_debug() {
        if (!this.hasGL20) {
            GLES10.glPopMatrix();
        }
        this.scaleX = 1.0f;
        this.scaleY = 1.0f;
        this.scaleZ = 1.0f;
    }

    public final void glPushObjectScale$app_debug(float x, float y, float z) {
        if (!this.hasGL20) {
            GLES10.glPushMatrix();
            GLES10.glScalef(x, y, z);
        }
        this.scaleX *= x;
        this.scaleY *= y;
        this.scaleZ *= z;
    }

    public final void initAllPrimPrograms$app_debug(boolean useWindlight) {
        /* BUILD 9.112: SetupLighting stages dynamic
         * lighting into every prim program -- an external
         * writer the staged-state cache cannot see. */
        this.stagedMaterialCache.invalidate();
        this.shaderStateCache9131.invalidate();
        if (this.hasGL20) {
            PrimProgram primProgram = this.primProgram;
            Intrinsics.checkNotNull(primProgram);
            initPrimProgram(primProgram, useWindlight);
            PrimProgram primProgram2 = this.primOpaqueProgram;
            Intrinsics.checkNotNull(primProgram2);
            initPrimProgram(primProgram2, useWindlight);
            FlexiPrimProgram flexiPrimProgram = this.flexiPrimProgram;
            Intrinsics.checkNotNull(flexiPrimProgram);
            initPrimProgram(flexiPrimProgram, useWindlight);
            FlexiPrimProgram flexiPrimProgram2 = this.flexiPrimOpaqueProgram;
            Intrinsics.checkNotNull(flexiPrimProgram2);
            initPrimProgram(flexiPrimProgram2, useWindlight);
            RiggedMeshProgram riggedMeshProgram = this.riggedMeshProgram;
            Intrinsics.checkNotNull(riggedMeshProgram);
            initPrimProgram(riggedMeshProgram, useWindlight);
            RiggedMeshProgram riggedMeshOpaqueProgram = this.riggedMeshOpaqueProgram;
            Intrinsics.checkNotNull(riggedMeshOpaqueProgram);
            initPrimProgram(riggedMeshOpaqueProgram, useWindlight);
            /* BUILD 9.129: lighting/sTexture staging
             * for the instancing program, same as
             * every prim program. */
            if (this.instancedPrimProgram != null) {
                initPrimProgram(this.instancedPrimProgram,
                        useWindlight);
            }
            if (this.hasGL30) {
                RiggedMeshProgram30 riggedMeshProgram30 = this.riggedMeshProgram30;
                Intrinsics.checkNotNull(riggedMeshProgram30);
                initPrimProgram(riggedMeshProgram30, useWindlight);
                RiggedMeshProgram30 riggedMeshProgram31 = this.riggedMeshProgramOpaque30;
                Intrinsics.checkNotNull(riggedMeshProgram31);
                initPrimProgram(riggedMeshProgram31, useWindlight);
            }
        }
    }

    public final void processOcclusionQueries$app_debug() {
        while (true) {
            GLQuery query = this.activeOcclusionQueries.peekFirst();
            if (query == null || !query.checkResult()) {
                return;
            } else {
                this.activeOcclusionQueries.removeFirst();
            }
        }
    }

    public final void setActiveProjectionMatrix$app_debug(MatrixStack matrixStack) {
        Intrinsics.checkNotNullParameter(matrixStack, "matrixStack");
        this.activeProjectionMatrix = matrixStack;
        if (this.hasGL20) {
            this.modelViewMatrix.reset();
            this.modelViewMatrix.glLoadMatrixf(matrixStack.getMMatrix(), matrixStack.getMTop());
            return;
        }
        GLES10.glMatrixMode(5889);
        GLES10.glLoadMatrixf(matrixStack.getMMatrix(), matrixStack.getMTop());
        GLES10.glMatrixMode(LegacyGlesBackend.GL_MODELVIEW);
        GLES10.glLoadIdentity();
        this.modelViewMatrix.reset();
        this.modelViewMatrix.glLoadIdentity();
    }

    public final void setActiveProjectionMatrix$app_debug(float[] floats, int offset) {
        Intrinsics.checkNotNullParameter(floats, "floats");
        this.modelViewMatrix.reset();
        this.modelViewMatrix.glLoadMatrixf(floats, offset);
    }

    public final void setMeshCapURL$app_debug(String meshCapURL) {
        this.drawableStore.setMeshCapURL(meshCapURL);
    }

    public final void setupRiggedMeshProgram(boolean opaque) {
        /* BUILD 9.112: sets curPrimProgram directly,
         * bypassing the setter -- invalidate here too. */
        this.stagedMaterialCache.invalidate();
        this.shaderStateCache9131.invalidate();
        this.currentRiggedMeshProgram = opaque ? this.riggedMeshProgramOpaque30 : this.riggedMeshProgram30;
        clearRiggingMeshData();
        clearFaceTexture();
        this.curPrimProgram = this.currentRiggedMeshProgram;
        RenderBackend renderBackend = this.renderBackend;
        RiggedMeshProgram30 riggedMeshProgram30 = this.currentRiggedMeshProgram;
        Intrinsics.checkNotNull(riggedMeshProgram30);
        renderBackend.useProgram(riggedMeshProgram30.getHandle());
        RiggedMeshProgram30 riggedMeshProgram31 = this.currentRiggedMeshProgram;
        Intrinsics.checkNotNull(riggedMeshProgram31);
        glModelApplyMatrix(riggedMeshProgram31.uMVPMatrix);
        RiggedMeshProgram30 riggedMeshProgram32 = this.currentRiggedMeshProgram;
        Intrinsics.checkNotNull(riggedMeshProgram32);
        glObjWorldApplyMatrix(riggedMeshProgram32.uObjWorldMatrix);
        /* BUILD 9.190: normal matrix beside the
         * object-world matrix it derives from;
         * cull shadow re-queries once per pass. */
        this.cullShadow9190.invalidate();
        glObjWorldApplyNormalMatrix9190(
                riggedMeshProgram32.uObjNormalMatrix);
        RiggedMeshProgram30 riggedMeshProgram33 = this.currentRiggedMeshProgram;
        Intrinsics.checkNotNull(riggedMeshProgram33);
        glObjScaleApplyVector(riggedMeshProgram33.uObjCoordScale);
    }

    /* JADX INFO: compiled from: RenderContext.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u0014\n\u0002\b\r\n\u0002\u0010\u0015\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J`\u0010\u0012\u001a\u00020\u00062\u0006\u0010\u0013\u001a\u00020\u00042\u0006\u0010\u0014\u001a\u00020\u00042\u0006\u0010\u0015\u001a\u00020\u00042\u0006\u0010\u0016\u001a\u00020\r2\u0006\u0010\u0017\u001a\u00020\u00062\u0006\u0010\u0018\u001a\u00020\r2\u0006\u0010\u0019\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u00062\u0006\u0010\u001d\u001a\u00020\r2\u0006\u0010\u001e\u001a\u00020\u0006H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0006X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/RenderContext$Companion;", "", "()V", "NEAR_PLANE", "", "UNIFORM_BLOCK_ANIMATION_DATA", "", "UNIFORM_BLOCK_RIGGING_DATA", "VIEWPORT_RECT_HEIGHT", "VIEWPORT_RECT_LEFT", "VIEWPORT_RECT_TOP", "VIEWPORT_RECT_WIDTH", "_tempGluUnProjectData", "", "_temp_A", "_temp_in", "_temp_m", "_temp_out", "gluUnProject", "winX", "winY", "winZ", "model", "modelOffset", "proj", "projOffset", "viewport", "", "viewportOffset", "objPos", "objPosOffset", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final int gluUnProject(float winX, float winY, float winZ, float[] model, int modelOffset, float[] proj, int projOffset, int[] viewport, int viewportOffset, float[] objPos, int objPosOffset) {
            Intrinsics.checkNotNullParameter(model, "model");
            Intrinsics.checkNotNullParameter(proj, "proj");
            Intrinsics.checkNotNullParameter(viewport, "viewport");
            Intrinsics.checkNotNullParameter(objPos, "objPos");
            RenderContext._tempGluUnProjectData[32] = (((winX - viewport[viewportOffset]) * 2.0f) / viewport[viewportOffset + 2]) - 1.0f;
            RenderContext._tempGluUnProjectData[33] = (((winY - viewport[viewportOffset + 1]) * 2.0f) / viewport[viewportOffset + 3]) - 1.0f;
            RenderContext._tempGluUnProjectData[34] = (winZ * 2.0f) - 1.0f;
            RenderContext._tempGluUnProjectData[35] = 1.0f;
            Matrix.multiplyMM(RenderContext._tempGluUnProjectData, 16, proj, projOffset, model, modelOffset);
            Matrix.invertM(RenderContext._tempGluUnProjectData, 0, RenderContext._tempGluUnProjectData, 16);
            Matrix.multiplyMV(RenderContext._tempGluUnProjectData, 36, RenderContext._tempGluUnProjectData, 0, RenderContext._tempGluUnProjectData, 32);
            if (RenderContext._tempGluUnProjectData[39] == 0.0f) {
                return 0;
            }
            objPos[objPosOffset] = RenderContext._tempGluUnProjectData[36] / RenderContext._tempGluUnProjectData[39];
            objPos[objPosOffset + 1] = RenderContext._tempGluUnProjectData[37] / RenderContext._tempGluUnProjectData[39];
            objPos[objPosOffset + 2] = RenderContext._tempGluUnProjectData[38] / RenderContext._tempGluUnProjectData[39];
            return 1;
        }
    }
}
