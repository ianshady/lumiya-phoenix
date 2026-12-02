package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;
import com.lumiyaviewer.lumiya.Debug;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: ShaderProgram.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b&\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\u0010\u0010\b\u001a\u00020\u00072\u0006\u0010\t\u001a\u00020\nH\u0016J\b\u0010\u000b\u001a\u00020\fH$J\b\u0010\r\u001a\u00020\u0007H\u0016R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0004@\u0004X\u0085\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/ShaderProgram;", "", "vertexShader", "Lcom/lumiyaviewer/lumiya/render/shaders/Shader;", "fragmentShader", "(Lcom/lumiyaviewer/lumiya/render/shaders/Shader;Lcom/lumiyaviewer/lumiya/render/shaders/Shader;)V", "handle", "", "Compile", "shaderPreprocessor", "Lcom/lumiyaviewer/lumiya/render/shaders/ShaderPreprocessor;", "bindVariables", "", "getHandle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class ShaderProgram {
    private final Shader fragmentShader;
    protected int handle;
    private final Shader vertexShader;

    protected abstract void bindVariables();

    public ShaderProgram(Shader vertexShader, Shader fragmentShader) {
        Intrinsics.checkNotNullParameter(vertexShader, "vertexShader");
        Intrinsics.checkNotNullParameter(fragmentShader, "fragmentShader");
        this.vertexShader = vertexShader;
        this.fragmentShader = fragmentShader;
    }

    public int Compile(ShaderPreprocessor shaderPreprocessor) throws ShaderCompileException {
        Intrinsics.checkNotNullParameter(shaderPreprocessor, "shaderPreprocessor");
        this.vertexShader.Compile(shaderPreprocessor);
        this.fragmentShader.Compile(shaderPreprocessor);
        Debug.Printf("Shaders: Linking...", new Object[0]);
        this.handle = GLES20.glCreateProgram();
        GLES20.glAttachShader(this.handle, this.vertexShader.getHandle());
        GLES20.glAttachShader(this.handle, this.fragmentShader.getHandle());
        GLES20.glLinkProgram(this.handle);
        int[] status = new int[1];
        GLES20.glGetProgramiv(this.handle, 35714, status, 0);
        if (status[0] != 1) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("Shader link error: '%s'", Arrays.copyOf(new Object[]{GLES20.glGetProgramInfoLog(this.handle)}, 1));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            throw new ShaderCompileException(str);
        }
        Debug.Printf("Shaders: Binding variables...", new Object[0]);
        bindVariables();
        Debug.Printf("Shaders: Compiled, handle %d", Integer.valueOf(this.handle));
        return this.handle;
    }

    public int getHandle() {
        return this.handle;
    }
}
