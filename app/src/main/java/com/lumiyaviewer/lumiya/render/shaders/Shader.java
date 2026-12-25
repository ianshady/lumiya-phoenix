package com.lumiyaviewer.lumiya.render.shaders;

import android.content.res.AssetManager;
import android.opengl.GLES20;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Collection;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: Shader.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u001d\b\u0086\u0081\u0002\u0018\u0000 )2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001)B\u0017\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u000e\u0010\u000b\u001a\u00020\u00032\u0006\u0010\f\u001a\u00020\rJ\u0012\u0010\u000e\u001a\u0004\u0018\u00010\u00052\u0006\u0010\f\u001a\u00020\rH\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\b\u001a\u00020\u00032\u0006\u0010\u0007\u001a\u00020\u0003@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001dj\u0002\b\u001ej\u0002\b\u001fj\u0002\b j\u0002\b!j\u0002\b\"j\u0002\b#j\u0002\b$j\u0002\b%j\u0002\b&j\u0002\b'j\u0002\b(¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/Shader;", "", "type", "", "fileName", "", "(Ljava/lang/String;IILjava/lang/String;)V", "<set-?>", "handle", "getHandle", "()I", "Compile", "shaderPreprocessor", "Lcom/lumiyaviewer/lumiya/render/shaders/ShaderPreprocessor;", "getShaderCode", "PrimFragmentShader", "PrimFragmentShader30", "PrimOpaqueFragmentShader", "PrimOpaqueFragmentShader30", "PrimVertexShader", "AvatarVertexShader", "FlexiVertexShader", "RiggedMeshVertexShader", "RiggedMeshVertexShader30", "QuadVertexShader", "QuadFragmentShader", "BoundingBoxVertexShader", "BoundingBoxFragmentShader", "WaterVertexShader", "WaterFragmentShader", "SkyVertexShader", "SkyFragmentShader", "SkyNoCloudsFragmentShader", "StarsVertexShader", "StarsFragmentShader", "ExtTextureVertexShader", "ExtTextureFragmentShader", "RawVertexShader", "RawFragmentShader", "FXAAVertexShader", "FXAAFragmentShader", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum Shader {
    PrimFragmentShader(35632, "prim.fsh"),
    PrimFragmentShader30(35632, "prim_30.fsh"),
    PrimOpaqueFragmentShader(35632, "prim_opaque.fsh"),
    PrimOpaqueFragmentShader30(35632, "prim_opaque_30.fsh"),
    PrimVertexShader(35633, "prim.vsh"),
    PrimInstancedVertexShader(35633, "prim_instanced.vsh"),
    AvatarVertexShader(35633, "avatar.vsh"),
    FlexiVertexShader(35633, "prim_flexible.vsh"),
    RiggedMeshVertexShader(35633, "rigged_mesh.vsh"),
    RiggedMeshVertexShader30(35633, "rigged_mesh_30.vsh"),
    QuadVertexShader(35633, "quad.vsh"),
    QuadFragmentShader(35632, "quad.fsh"),
    BoundingBoxVertexShader(35633, "bounding_box_30.vsh"),
    BoundingBoxFragmentShader(35632, "bounding_box_30.fsh"),
    WaterVertexShader(35633, "water.vsh"),
    WaterFragmentShader(35632, "water.fsh"),
    SkyVertexShader(35633, "sky.vsh"),
    SkyFragmentShader(35632, "sky.fsh"),
    SkyNoCloudsFragmentShader(35632, "sky_no_clouds.fsh"),
    StarsVertexShader(35633, "stars.vsh"),
    StarsFragmentShader(35632, "stars.fsh"),
    ExtTextureVertexShader(35633, "external_texture.vsh"),
    ExtTextureFragmentShader(35632, "external_texture.fsh"),
    RawVertexShader(35633, "raw.vsh"),
    RawFragmentShader(35632, "raw.fsh"),
    FXAAVertexShader(35633, "fxaa.vsh"),
    FXAAFragmentShader(35632, "fxaa.fsh"),
    GlowVertexShader(35633, "glow.vsh"),
    GlowFragmentShader(35632, "glow.fsh");

    private final String fileName;
    private int handle;
    private final int type;
    private static final /* synthetic */ Shader[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    public static EnumEntries<Shader> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final Shader[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    Shader(int type, String fileName) {
        this.type = type;
        this.fileName = fileName;
    }

    public final int getHandle() {
        return this.handle;
    }

    private final String getShaderCode(ShaderPreprocessor shaderPreprocessor) {
        try {
            AssetManager assetManager = LumiyaApp.INSTANCE.getAssetManager();
            Intrinsics.checkNotNull(assetManager);
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(assetManager.open("shaders/" + this.fileName)));
            String strProcessCode = shaderPreprocessor.processCode(bufferedReader);
            bufferedReader.close();
            return strProcessCode;
        } catch (IOException e) {
            return null;
        }
    }

    public final int Compile(ShaderPreprocessor shaderPreprocessor) throws ShaderCompileException {
        Intrinsics.checkNotNullParameter(shaderPreprocessor, "shaderPreprocessor");
        Debug.Printf("Shaders: Compiling shader '%s'...", this.fileName);
        String shaderCode = getShaderCode(shaderPreprocessor);
        if (shaderCode == null) {
            Shader $this$Compile_u24lambda_u240 = this;
            $this$Compile_u24lambda_u240.handle = 0;
            throw new ShaderCompileException("No shader code for " + $this$Compile_u24lambda_u240.fileName);
        }
        this.handle = GLES20.glCreateShader(this.type);
        GLES20.glShaderSource(this.handle, shaderCode);
        GLES20.glCompileShader(this.handle);
        int[] ints = new int[1];
        GLES20.glGetShaderiv(this.handle, 35713, ints, 0);
        if (ints[0] != 1) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("Shader (%s) compile error: '%s'", Arrays.copyOf(new Object[]{this.fileName, GLES20.glGetShaderInfoLog(this.handle)}, 2));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            throw new ShaderCompileException(str);
        }
        return this.handle;
    }

    /* JADX INFO: compiled from: Shader.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/Shader$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/render/shaders/Shader;", "()[Lcom/lumiyaviewer/lumiya/render/shaders/Shader;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Shader[] valuesCustom() {
            Collection $this$toTypedArray$iv = Shader.getEntries();
            return (Shader[]) $this$toTypedArray$iv.toArray(new Shader[0]);
        }
    }
}
