package com.lumiyaviewer.lumiya.slproto.windlight;

import android.content.res.AssetManager;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: WindlightPreset.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0002\b\b\n\u0002\u0010\u0011\n\u0002\b\u0006\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u0000 )2\u00020\u0001:\u0001)B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0018\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u00072\u0006\u0010\u001d\u001a\u00020\u0007H\u0002J \u0010\u001e\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u00072\u0006\u0010\u001f\u001a\u00020\u00172\u0006\u0010 \u001a\u00020\u0017H\u0002J \u0010!\u001a\u00020\u001b2\u0006\u0010\"\u001a\u00020#2\u0006\u0010\u001c\u001a\u00020\u00072\u0006\u0010\u001f\u001a\u00020\u0017H\u0002J\u0010\u0010$\u001a\u00020\u001b2\u0006\u0010\u0003\u001a\u00020\u0004H\u0002J\u0006\u0010%\u001a\u00020\u001bJ\u001e\u0010&\u001a\u00020\u001b2\u0006\u0010'\u001a\u00020\u00002\u0006\u0010(\u001a\u00020\u00002\u0006\u0010\u001f\u001a\u00020\u0017R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\t\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00040\u0010X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u0011R\u0012\u0010\u0012\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0013\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0015\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0016\u001a\u00020\u00178\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0018\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0019\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006*"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/windlight/WindlightPreset;", "", "()V", "str", "", "(Ljava/lang/String;)V", "ambient", "", "ambientBelowWater", "blue_density", "blue_horizon", "cloud_color", "cloud_pos_density1", "cloud_pos_density2", "cloud_shadow", "defaultPresets", "", "[Ljava/lang/String;", "haze_density", "haze_horizon", "hourTable", "lightnorm", "star_brightness", "", "sunlightBelowWater", "sunlight_color", "darkenUnderWater", "", "fArr", "fArr2", "gammaFloatArray", "f", "f2", "getFloatArray", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "loadFromAssetFile", "reset", "setByInterpolation", "windlightPreset", "windlightPreset2", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class WindlightPreset {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final float WINDLIGHT_GAMMA = 2.2f;
    public float[] ambient;
    public float[] ambientBelowWater;
    public float[] blue_density;
    public float[] blue_horizon;
    public float[] cloud_color;
    public float[] cloud_pos_density1;
    public float[] cloud_pos_density2;
    public float[] cloud_shadow;
    private String[] defaultPresets;
    public float[] haze_density;
    public float[] haze_horizon;
    private float[] hourTable;
    public float[] lightnorm;
    public float star_brightness;
    public float[] sunlightBelowWater;
    public float[] sunlight_color;
    /* BUILD 9.65 (EEP water): fog colour/density from
     * the region water track; alpha 0 = unset, water
     * keeps its legacy colour. */
    public float[] waterFogColor = new float[4];
    public float waterFogDensity;
    /* BUILD 9.69: heavenly bodies + custom sky
     * textures (EEP). moonDir is preset space like
     * lightnorm (x east, y up, z -north, w night flag);
     * absent moon rotation = opposite the sun.
     * Texture UUIDs null = procedural disc / bundled
     * cubemap clouds / point stars. */
    public float[] moonDir = new float[]{0.0f, -1.0f, 0.0f, 1.0f};
    public float sunScale = 1.0f;
    public float moonScale = 1.0f;
    public float moonBrightness = 1.0f;
    public float cloudScale;
    public float[] cloudScrollRate = new float[2];
    public float glow;
    public UUID sunTexture;
    public UUID moonTexture;
    public UUID cloudTexture;
    public UUID bloomTexture;

    public WindlightPreset() {
        this.ambient = new float[4];
        this.ambientBelowWater = new float[4];
        this.blue_density = new float[4];
        this.blue_horizon = new float[4];
        this.cloud_color = new float[4];
        this.cloud_pos_density1 = new float[4];
        this.cloud_pos_density2 = new float[4];
        this.cloud_shadow = new float[4];
        this.defaultPresets = new String[]{"A%2D12AM", "A%2D3AM", "A%2D6AM", "A%2D9AM", "A%2D12PM", "A%2D3PM", "A%2D6PM", "A%2D9PM"};
        this.haze_density = new float[4];
        this.haze_horizon = new float[4];
        this.hourTable = new float[]{0.0f, 0.125f, 0.25f, 0.375f, 0.5f, 0.625f, 0.75f, 0.875f};
        this.lightnorm = new float[4];
        this.sunlightBelowWater = new float[4];
        this.sunlight_color = new float[4];
        reset();
    }

    public WindlightPreset(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        this.ambient = new float[4];
        this.ambientBelowWater = new float[4];
        this.blue_density = new float[4];
        this.blue_horizon = new float[4];
        this.cloud_color = new float[4];
        this.cloud_pos_density1 = new float[4];
        this.cloud_pos_density2 = new float[4];
        this.cloud_shadow = new float[4];
        this.defaultPresets = new String[]{"A%2D12AM", "A%2D3AM", "A%2D6AM", "A%2D9AM", "A%2D12PM", "A%2D3PM", "A%2D6PM", "A%2D9PM"};
        this.haze_density = new float[4];
        this.haze_horizon = new float[4];
        this.hourTable = new float[]{0.0f, 0.125f, 0.25f, 0.375f, 0.5f, 0.625f, 0.75f, 0.875f};
        this.lightnorm = new float[4];
        this.sunlightBelowWater = new float[4];
        this.sunlight_color = new float[4];
        loadFromAssetFile(str);
    }

    private final void darkenUnderWater(float[] fArr, float[] fArr2) {
        int length = fArr2.length;
        for (int i = 0; i < length; i++) {
            switch (i) {
                case 2:
                case 3:
                    fArr[i] = fArr2[i];
                    break;
                default:
                    fArr[i] = fArr2[i] / 2.0f;
                    break;
            }
        }
    }

    private final void gammaFloatArray(float[] fArr, float f, float f2) {
        int length = fArr.length;
        for (int i = 0; i < length; i++) {
            fArr[i] = ((float) Math.pow(fArr[i], 1.0f / f)) * f2;
        }
    }

    private final void getFloatArray(LLSDNode lLSDNode, float[] fArr, float f) {
        int length = fArr.length;
        for (int i = 0; i < length; i++) {
            fArr[i] = (float) (lLSDNode.byIndex(i).asDouble() / ((double) f));
        }
    }

    private final void loadFromAssetFile(String str) {
        Debug.Printf("Windlight preset loading from '%s'", str);
        try {
            AssetManager assetManager = LumiyaApp.INSTANCE.getAssetManager();
            Intrinsics.checkNotNull(assetManager);
            InputStream open = assetManager.open(str);
            Intrinsics.checkNotNullExpressionValue(open, "open(...)");
            LLSDNode parseXML = LLSDNode.INSTANCE.parseXML(open, "UTF-8");
            open.close();
            getFloatArray(parseXML.byKey("ambient"), this.ambient, 3.0f);
            getFloatArray(parseXML.byKey("sunlight_color"), this.sunlight_color, 3.0f);
            getFloatArray(parseXML.byKey("lightnorm"), this.lightnorm, 1.0f);
            getFloatArray(parseXML.byKey("blue_density"), this.blue_density, 2.0f);
            getFloatArray(parseXML.byKey("blue_horizon"), this.blue_horizon, 2.0f);
            getFloatArray(parseXML.byKey("haze_density"), this.haze_density, 5.0f);
            getFloatArray(parseXML.byKey("haze_horizon"), this.haze_horizon, 5.0f);
            getFloatArray(parseXML.byKey("cloud_color"), this.cloud_color, 1.0f);
            getFloatArray(parseXML.byKey("cloud_pos_density1"), this.cloud_pos_density1, 3.0f);
            getFloatArray(parseXML.byKey("cloud_pos_density2"), this.cloud_pos_density2, 3.0f);
            getFloatArray(parseXML.byKey("cloud_shadow"), this.cloud_shadow, 1.0f);
            this.star_brightness = (float) parseXML.byKey("star_brightness").asDouble();
            gammaFloatArray(this.ambient, WINDLIGHT_GAMMA, 1.25f);
            gammaFloatArray(this.sunlight_color, WINDLIGHT_GAMMA, 1.25f);
            darkenUnderWater(this.ambientBelowWater, this.ambient);
            darkenUnderWater(this.sunlightBelowWater, this.sunlight_color);
            /* BUILD 9.69: bundled presets have no custom
             * textures; moon opposite the sun. */
            this.sunTexture = null;
            this.moonTexture = null;
            this.cloudTexture = null;
            this.bloomTexture = null;
            this.sunScale = 1.0f;
            this.moonScale = 1.0f;
            this.moonBrightness = 1.0f;
            this.cloudScale = 0.0f;
            this.glow = 0.0f;
            this.moonDir[0] = -this.lightnorm[0];
            this.moonDir[1] = -this.lightnorm[1];
            this.moonDir[2] = -this.lightnorm[2];
            this.moonDir[3] = this.moonDir[1] < 0.0f
                    ? 1.0f : 0.0f;
        } catch (LLSDException e) {
            Debug.Warning(e);
        } catch (IOException e2) {
            Debug.Warning(e2);
        }
    }

    public final void reset() {
        loadFromAssetFile("windlight/A%2D12PM.xml");
    }

    /* BUILD 9.65: apply one interpolated EEP sky frame
     * (raw server values) with exactly the scaling the
     * bundled asset presets get in loadFromAssetFile,
     * so region and shared environments render in the
     * same space. Water fog tints the underwater
     * ambient/sunlight and the water surface colour. */
    /* BUILD 9.69: full frame incl. bodies/textures. */
    public final void applyEnvironmentFrameFull(
            float[] ambient, float[] sunlight,
            float[] lightnorm, float[] blueDensity,
            float[] blueHorizon, float[] hazeDensity,
            float[] hazeHorizon, float[] cloudColor,
            float[] cloudPos1, float[] cloudPos2,
            float[] cloudShadow, float starBrightness,
            float[] waterFog, float waterDensity,
            float[] moonDirIn, float sunScaleIn,
            float moonScaleIn, float moonBrightnessIn,
            float cloudScaleIn, float[] cloudScrollIn,
            float glowIn, UUID sunTex, UUID moonTex,
            UUID cloudTex, UUID bloomTex) {
        applyEnvironmentFrame(ambient, sunlight, lightnorm,
                blueDensity, blueHorizon, hazeDensity,
                hazeHorizon, cloudColor, cloudPos1,
                cloudPos2, cloudShadow, starBrightness,
                waterFog, waterDensity);
        if (moonDirIn != null) {
            System.arraycopy(moonDirIn, 0, this.moonDir, 0,
                    Math.min(4, moonDirIn.length));
        }
        this.sunScale = sunScaleIn > 0.0f ? sunScaleIn : 1.0f;
        this.moonScale = moonScaleIn > 0.0f ? moonScaleIn : 1.0f;
        this.moonBrightness = moonBrightnessIn;
        this.cloudScale = cloudScaleIn;
        if (cloudScrollIn != null) {
            this.cloudScrollRate[0] = cloudScrollIn[0];
            this.cloudScrollRate[1] =
                    cloudScrollIn.length > 1
                            ? cloudScrollIn[1] : 0.0f;
        }
        this.glow = glowIn;
        this.sunTexture = sunTex;
        this.moonTexture = moonTex;
        this.cloudTexture = cloudTex;
        this.bloomTexture = bloomTex;
    }

    public final void applyEnvironmentFrame(float[] ambient,
            float[] sunlight, float[] lightnorm,
            float[] blueDensity, float[] blueHorizon,
            float[] hazeDensity, float[] hazeHorizon,
            float[] cloudColor, float[] cloudPos1,
            float[] cloudPos2, float[] cloudShadow,
            float starBrightness, float[] waterFog,
            float waterDensity) {
        copyScaled(this.ambient, ambient, 3.0f);
        copyScaled(this.sunlight_color, sunlight, 3.0f);
        copyScaled(this.lightnorm, lightnorm, 1.0f);
        copyScaled(this.blue_density, blueDensity, 2.0f);
        copyScaled(this.blue_horizon, blueHorizon, 2.0f);
        copyScaled(this.haze_density, hazeDensity, 5.0f);
        copyScaled(this.haze_horizon, hazeHorizon, 5.0f);
        copyScaled(this.cloud_color, cloudColor, 1.0f);
        copyScaled(this.cloud_pos_density1, cloudPos1, 3.0f);
        copyScaled(this.cloud_pos_density2, cloudPos2, 3.0f);
        copyScaled(this.cloud_shadow, cloudShadow, 1.0f);
        this.star_brightness = starBrightness;
        gammaFloatArray(this.ambient, WINDLIGHT_GAMMA, 1.25f);
        gammaFloatArray(this.sunlight_color,
                WINDLIGHT_GAMMA, 1.25f);
        darkenUnderWater(this.ambientBelowWater, this.ambient);
        darkenUnderWater(this.sunlightBelowWater,
                this.sunlight_color);
        if (waterFog != null
                && (waterFog[0] > 0.0f || waterFog[1] > 0.0f
                        || waterFog[2] > 0.0f)) {
            this.waterFogColor[0] = waterFog[0];
            this.waterFogColor[1] = waterFog[1];
            this.waterFogColor[2] = waterFog[2];
            this.waterFogColor[3] = 1.0f;
            this.waterFogDensity = waterDensity;
            // underwater light takes the water fog tint
            for (int i = 0; i < 3; i++) {
                this.ambientBelowWater[i] = waterFog[i] * 0.5f;
                this.sunlightBelowWater[i] =
                        this.sunlightBelowWater[i] * 0.5f
                                + waterFog[i] * 0.25f;
            }
        } else {
            this.waterFogColor[3] = 0.0f;
            this.waterFogDensity = 0.0f;
        }
    }

    private static void copyScaled(float[] dest, float[] src,
            float divisor) {
        if (src == null) {
            return;
        }
        for (int i = 0; i < dest.length && i < src.length;
                i++) {
            dest[i] = src[i] / divisor;
        }
    }

    public final void setByInterpolation(WindlightPreset windlightPreset, WindlightPreset windlightPreset2, float f) {
        Intrinsics.checkNotNullParameter(windlightPreset, "windlightPreset");
        Intrinsics.checkNotNullParameter(windlightPreset2, "windlightPreset2");
        this.star_brightness = (windlightPreset.star_brightness * (1.0f - f)) + (windlightPreset2.star_brightness * f);
        INSTANCE.lerpFloatArray(this.ambient, windlightPreset.ambient, windlightPreset2.ambient, f);
        INSTANCE.lerpFloatArray(this.ambientBelowWater, windlightPreset.ambientBelowWater, windlightPreset2.ambientBelowWater, f);
        INSTANCE.lerpFloatArray(this.sunlight_color, windlightPreset.sunlight_color, windlightPreset2.sunlight_color, f);
        INSTANCE.lerpFloatArray(this.sunlightBelowWater, windlightPreset.sunlightBelowWater, windlightPreset2.sunlightBelowWater, f);
        INSTANCE.lerpFloatArray(this.lightnorm, windlightPreset.lightnorm, windlightPreset2.lightnorm, f);
        INSTANCE.lerpFloatArray(this.blue_density, windlightPreset.blue_density, windlightPreset2.blue_density, f);
        INSTANCE.lerpFloatArray(this.blue_horizon, windlightPreset.blue_horizon, windlightPreset2.blue_horizon, f);
        INSTANCE.lerpFloatArray(this.haze_density, windlightPreset.haze_density, windlightPreset2.haze_density, f);
        INSTANCE.lerpFloatArray(this.haze_horizon, windlightPreset.haze_horizon, windlightPreset2.haze_horizon, f);
        INSTANCE.lerpFloatArray(this.cloud_color, windlightPreset.cloud_color, windlightPreset2.cloud_color, f);
        INSTANCE.lerpFloatArray(this.cloud_pos_density1, windlightPreset.cloud_pos_density1, windlightPreset2.cloud_pos_density1, f);
        INSTANCE.lerpFloatArray(this.cloud_pos_density2, windlightPreset.cloud_pos_density2, windlightPreset2.cloud_pos_density2, f);
        INSTANCE.lerpFloatArray(this.cloud_shadow, windlightPreset.cloud_shadow, windlightPreset2.cloud_shadow, f);
        // BUILD 9.65: shared/preset day has no EEP water
        this.waterFogColor[3] = 0.0f;
        this.waterFogDensity = 0.0f;
        /* BUILD 9.69: bodies lerp; textures are discrete
         * (switch at the midpoint, Firestorm crossfade
         * deferred). Water fog lerps too so parcel
         * transitions do not pop it. */
        INSTANCE.lerpFloatArray(this.moonDir,
                windlightPreset.moonDir,
                windlightPreset2.moonDir, f);
        this.sunScale = windlightPreset.sunScale * (1.0f - f)
                + windlightPreset2.sunScale * f;
        this.moonScale = windlightPreset.moonScale * (1.0f - f)
                + windlightPreset2.moonScale * f;
        this.moonBrightness = windlightPreset.moonBrightness
                * (1.0f - f)
                + windlightPreset2.moonBrightness * f;
        this.cloudScale = windlightPreset.cloudScale
                * (1.0f - f)
                + windlightPreset2.cloudScale * f;
        this.glow = windlightPreset.glow * (1.0f - f)
                + windlightPreset2.glow * f;
        for (int i = 0; i < 2; i++) {
            this.cloudScrollRate[i] =
                    windlightPreset.cloudScrollRate[i]
                            * (1.0f - f)
                    + windlightPreset2.cloudScrollRate[i] * f;
        }
        INSTANCE.lerpFloatArray(this.waterFogColor,
                windlightPreset.waterFogColor,
                windlightPreset2.waterFogColor, f);
        this.waterFogDensity = windlightPreset.waterFogDensity
                * (1.0f - f)
                + windlightPreset2.waterFogDensity * f;
        WindlightPreset discrete = f < 0.5f
                ? windlightPreset : windlightPreset2;
        this.sunTexture = discrete.sunTexture;
        this.moonTexture = discrete.moonTexture;
        this.cloudTexture = discrete.cloudTexture;
        this.bloomTexture = discrete.bloomTexture;
    }

    /* BUILD 9.69: deep copy (transition snapshot /
     * current-look capture for EEP editing). */
    public final void copyFrom(WindlightPreset other) {
        if (other == null || other == this) {
            return;
        }
        float[][] mine = {this.ambient,
                this.ambientBelowWater, this.blue_density,
                this.blue_horizon, this.cloud_color,
                this.cloud_pos_density1,
                this.cloud_pos_density2, this.cloud_shadow,
                this.haze_density, this.haze_horizon,
                this.lightnorm, this.sunlightBelowWater,
                this.sunlight_color, this.waterFogColor,
                this.moonDir};
        float[][] theirs = {other.ambient,
                other.ambientBelowWater, other.blue_density,
                other.blue_horizon, other.cloud_color,
                other.cloud_pos_density1,
                other.cloud_pos_density2, other.cloud_shadow,
                other.haze_density, other.haze_horizon,
                other.lightnorm, other.sunlightBelowWater,
                other.sunlight_color, other.waterFogColor,
                other.moonDir};
        for (int i = 0; i < mine.length; i++) {
            System.arraycopy(theirs[i], 0, mine[i], 0,
                    Math.min(mine[i].length,
                            theirs[i].length));
        }
        this.star_brightness = other.star_brightness;
        this.waterFogDensity = other.waterFogDensity;
        this.sunScale = other.sunScale;
        this.moonScale = other.moonScale;
        this.moonBrightness = other.moonBrightness;
        this.cloudScale = other.cloudScale;
        this.cloudScrollRate[0] = other.cloudScrollRate[0];
        this.cloudScrollRate[1] = other.cloudScrollRate[1];
        this.glow = other.glow;
        this.sunTexture = other.sunTexture;
        this.moonTexture = other.moonTexture;
        this.cloudTexture = other.cloudTexture;
        this.bloomTexture = other.bloomTexture;
    }

    /* BUILD 9.69: inverse of applyEnvironmentFrame
     * scaling, for writing the current look back into
     * a cloned EEP day (editing). ambient/sunlight
     * were divided by 3 then gamma 2.2 x1.25. */
    public static float[] rawColor(float[] presetColor,
            float divisor) {
        float[] out = new float[4];
        for (int i = 0; i < 4; i++) {
            float v = presetColor[i] / 1.25f;
            out[i] = (float) Math.pow(Math.max(v, 0.0f),
                    WINDLIGHT_GAMMA) * divisor;
        }
        return out;
    }

    public static float[] rawScaled(float[] presetValues,
            float multiplier) {
        float[] out = new float[4];
        for (int i = 0; i < 4; i++) {
            out[i] = presetValues[i] * multiplier;
        }
        return out;
    }

    /* JADX INFO: compiled from: WindlightPreset.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J(\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\b2\u0006\u0010\u000b\u001a\u00020\u0004H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/windlight/WindlightPreset$Companion;", "", "()V", "WINDLIGHT_GAMMA", "", "lerpFloatArray", "", "fArr", "", "fArr2", "fArr3", "f", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void lerpFloatArray(float[] fArr, float[] fArr2, float[] fArr3, float f) {
            for (int i = 0; i < fArr.length && i < fArr2.length && i < fArr3.length; i++) {
                fArr[i] = (fArr2[i] * (1.0f - f)) + (fArr3[i] * f);
            }
        }
    }
}
