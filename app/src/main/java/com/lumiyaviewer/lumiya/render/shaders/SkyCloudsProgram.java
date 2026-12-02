package com.lumiyaviewer.lumiya.render.shaders;

import android.opengl.GLES20;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.slproto.windlight.WindlightPreset;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SkyCloudsProgram.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0016J\b\u0010\f\u001a\u00020\tH\u0014J\b\u0010\r\u001a\u00020\u000eH\u0016R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/shaders/SkyCloudsProgram;", "Lcom/lumiyaviewer/lumiya/render/shaders/SkyProgram;", "()V", "cloudAdd", "", "cloudColor", "cloudGamma", "textureSampler", "ApplyWindlight", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "bindVariables", "hasCloudsTexture", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SkyCloudsProgram extends SkyProgram {
    public int cloudAdd;
    public int cloudColor;
    public int cloudGamma;
    public int textureSampler;

    public SkyCloudsProgram() {
        super(Shader.SkyFragmentShader);
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.SkyProgram
    public void ApplyWindlight(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        super.ApplyWindlight(renderContext);
        WindlightPreset windlightPreset = renderContext.getWindlightPreset();
        int i = this.cloudColor;
        float[] fArr = windlightPreset.cloud_color;
        Intrinsics.checkNotNull(fArr);
        float f = fArr[0];
        float[] fArr2 = windlightPreset.cloud_color;
        Intrinsics.checkNotNull(fArr2);
        float f2 = fArr2[1];
        float[] fArr3 = windlightPreset.cloud_color;
        Intrinsics.checkNotNull(fArr3);
        GLES20.glUniform3f(i, f, f2, fArr3[2]);
        int i2 = this.cloudGamma;
        float[] fArr4 = windlightPreset.cloud_pos_density1;
        Intrinsics.checkNotNull(fArr4);
        GLES20.glUniform1f(i2, fArr4[2]);
        int i3 = this.cloudAdd;
        float[] fArr5 = windlightPreset.cloud_shadow;
        Intrinsics.checkNotNull(fArr5);
        GLES20.glUniform1f(i3, fArr5[0] - 0.5f);
        GLES20.glUniform1i(this.textureSampler, 0);
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.SkyProgram, com.lumiyaviewer.lumiya.render.shaders.ShaderProgram
    protected void bindVariables() {
        super.bindVariables();
        this.textureSampler = GLES20.glGetUniformLocation(this.handle, "textureSampler");
        this.cloudColor = GLES20.glGetUniformLocation(this.handle, "cloudColor");
        this.cloudGamma = GLES20.glGetUniformLocation(this.handle, "cloudGamma");
        this.cloudAdd = GLES20.glGetUniformLocation(this.handle, "cloudAdd");
    }

    @Override // com.lumiyaviewer.lumiya.render.shaders.SkyProgram
    public boolean hasCloudsTexture() {
        return true;
    }
}
