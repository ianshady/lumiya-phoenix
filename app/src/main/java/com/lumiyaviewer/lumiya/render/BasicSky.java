package com.lumiyaviewer.lumiya.render;

import android.content.res.AssetManager;
import android.opengl.GLES10;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.slproto.windlight.WindlightPreset;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;

/* BUILD 9.20: basic (non-Advanced, ES1 fixed-function)
 * sky. The WindlightSky dome is GLES20-shader only and
 * RenderContext only creates it for GL20 sessions, so a
 * basic session drew nothing but the (0.1, 0.1, 0.5)
 * clear colour -- Marcus's plain blue sky with no
 * clouds or sun on the Galaxy A54. This draws the same
 * sky the shader draws, on the CPU: a subdivided
 * icosahedron with per-vertex colours replicating
 * sky.fsh (skyColor + haze by planar z + cloud cubemap
 * noise), transformed by the same sky matrix and
 * heading/tilt rotations, depth-tested EQUAL at the far
 * plane like WindlightSky.GLDraw. Cloud faces are the
 * bundled 128x128 grayscale TGAs, sampled per vertex.
 * Stars replicate StarsProgram's gate (star_brightness).
 */
public final class BasicSky {
    private static final int SUBDIVIDE = 3;
    private final float[] positions;
    private final float[] colors;
    private final byte[][] cloudFaces = new byte[6][];
    private final float[] starPositions = new float[500 * 3];
    private final FloatBuffer positionBuffer;
    private final FloatBuffer colorBuffer;
    private final FloatBuffer starBuffer;
    /* BUILD 9.69: procedural sun/moon disc fans
     * (custom textures on the basic tier deferred:
     * the texture cache bind path is GLES20). */
    private final float[] discPositions = new float[26 * 3];
    private final float[] discColors = new float[26 * 4];
    private final FloatBuffer discPositionBuffer =
            directBuffer(new float[26 * 3]);
    private final FloatBuffer discColorBuffer =
            directBuffer(new float[26 * 4]);

    private void drawDisc(float[] presetDir, float scale,
            float r, float g, float b, float fade) {
        if (fade <= 0.0f) {
            return;
        }
        float[] dir = com.lumiyaviewer.lumiya.render
                .shaders.SkyProgram.domeDir(presetDir);
        float height = presetDir[1];
        float radius = com.lumiyaviewer.lumiya.slproto
                .windlight.EnvironmentManager
                .discRadius(scale);
        float enlargeX = 1.0f + 0.3f
                * Math.max(0.0f, 1.0f - height);
        float enlargeY = 1.0f + 0.2f
                * Math.max(0.0f, 1.0f - height);
        float[] up = Math.abs(dir[2]) > 0.95f
                ? new float[]{0, 1, 0}
                : new float[]{0, 0, 1};
        float[] tangent = new float[]{
                up[1] * dir[2] - up[2] * dir[1],
                up[2] * dir[0] - up[0] * dir[2],
                up[0] * dir[1] - up[1] * dir[0]};
        float tl = (float) Math.sqrt(tangent[0] * tangent[0]
                + tangent[1] * tangent[1]
                + tangent[2] * tangent[2]);
        if (tl < 0.0001f) {
            return;
        }
        for (int i = 0; i < 3; i++) {
            tangent[i] /= tl;
        }
        float[] bitangent = new float[]{
                dir[1] * tangent[2] - dir[2] * tangent[1],
                dir[2] * tangent[0] - dir[0] * tangent[2],
                dir[0] * tangent[1] - dir[1] * tangent[0]};
        /* centre + ring at 2.2r (halo edge, alpha 0);
         * vertex alpha shapes core+halo. */
        this.discPositions[0] = dir[0] * 0.8f;
        this.discPositions[1] = dir[1] * 0.8f;
        this.discPositions[2] = dir[2] * 0.8f;
        this.discColors[0] = r;
        this.discColors[1] = g;
        this.discColors[2] = b;
        this.discColors[3] = fade;
        int ring = 24;
        for (int i = 0; i <= ring; i++) {
            double angle = i * 2.0 * Math.PI / ring;
            float ca = (float) Math.cos(angle)
                    * radius * 2.2f * enlargeX;
            float sa = (float) Math.sin(angle)
                    * radius * 2.2f * enlargeY;
            int v = i + 1;
            for (int c = 0; c < 3; c++) {
                this.discPositions[v * 3 + c] = (dir[c]
                        + tangent[c] * ca
                        + bitangent[c] * sa) * 0.8f;
            }
            this.discColors[v * 4] = r;
            this.discColors[v * 4 + 1] = g;
            this.discColors[v * 4 + 2] = b;
            this.discColors[v * 4 + 3] = 0.0f;
        }
        this.discPositionBuffer.position(0);
        this.discPositionBuffer.put(this.discPositions)
                .position(0);
        this.discColorBuffer.position(0);
        this.discColorBuffer.put(this.discColors)
                .position(0);
        GLES10.glEnableClientState(32884);
        GLES10.glEnableClientState(32886);
        GLES10.glVertexPointer(3, 5126, 0,
                this.discPositionBuffer);
        GLES10.glColorPointer(4, 5126, 0,
                this.discColorBuffer);
        GLES10.glDrawArrays(6, 0, ring + 2);
    }

    public BasicSky() {
        ArrayList<float[]> tris = new ArrayList<>();
        float q = (float) ((Math.sqrt(5.0d) + 1.0d) / 2.0d);
        float r = (float) Math.sqrt((q * q) + 1.0f);
        float a = 1.0f / r;
        float b = q / r;
        float[][] v = {
            {0, a, b}, {0, -a, b}, {0, -a, -b}, {0, a, -b},
            {b, 0, a}, {-b, 0, a}, {-b, 0, -a}, {b, 0, -a},
            {a, b, 0}, {-a, b, 0}, {-a, -b, 0}, {a, -b, 0}};
        int[][] f = {
            {0, 1, 4}, {0, 5, 1}, {0, 4, 8}, {0, 9, 5}, {0, 8, 9},
            {1, 11, 4}, {1, 5, 10}, {1, 10, 11}, {2, 6, 3}, {2, 3, 7},
            {2, 10, 6}, {2, 7, 11}, {2, 11, 10}, {3, 6, 9}, {3, 8, 7},
            {3, 9, 8}, {4, 7, 8}, {4, 11, 7}, {5, 9, 6}, {5, 6, 10}};
        for (int[] face : f) {
            subdivide(tris, v[face[0]], v[face[1]], v[face[2]], SUBDIVIDE);
        }
        this.positions = new float[tris.size() * 9];
        this.colors = new float[tris.size() * 12];
        int o = 0;
        for (float[] tri : tris) {
            System.arraycopy(tri, 0, this.positions, o, 9);
            o += 9;
        }
        for (int i = 0; i < 500; i++) {
            double x = Math.random() * 2.0d - 1.0d;
            double y = Math.random() * 2.0d - 1.0d;
            double z = Math.random() * 2.0d - 1.0d;
            double len = Math.sqrt(x * x + y * y + z * z);
            if (len < 1.0E-6d) {
                len = 1.0d;
            }
            this.starPositions[i * 3] = (float) (0.8d * x / len);
            this.starPositions[i * 3 + 1] = (float) (0.8d * y / len);
            this.starPositions[i * 3 + 2] = (float) (0.8d * z / len);
        }
        loadCloudFaces();
        this.positionBuffer = directBuffer(this.positions);
        this.colorBuffer = directBuffer(this.colors);
        this.starBuffer = directBuffer(this.starPositions);
    }

    private static FloatBuffer directBuffer(float[] values) {
        FloatBuffer buffer = ByteBuffer.allocateDirect(values.length * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        buffer.put(values).position(0);
        return buffer;
    }

    private static void subdivide(ArrayList<float[]> out, float[] a, float[] b, float[] c, int depth) {
        if (depth == 0) {
            out.add(new float[]{a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2]});
            return;
        }
        float[] ab = midpoint(a, b);
        float[] bc = midpoint(b, c);
        float[] ca = midpoint(c, a);
        subdivide(out, a, ab, ca, depth - 1);
        subdivide(out, b, bc, ab, depth - 1);
        subdivide(out, c, ca, bc, depth - 1);
        subdivide(out, ab, bc, ca, depth - 1);
    }

    private static float[] midpoint(float[] a, float[] b) {
        float x = (a[0] + b[0]) * 0.5f;
        float y = (a[1] + b[1]) * 0.5f;
        float z = (a[2] + b[2]) * 0.5f;
        float len = (float) Math.sqrt((x * x) + (y * y) + (z * z));
        return new float[]{x / len, y / len, z / len};
    }

    private void loadCloudFaces() {
        // Same face order as WindlightSky.loadClouds targets:
        // nx, py, nz, px, ny, pz.
        String[] names = {"clouds_nx.tga", "clouds_py.tga", "clouds_nz.tga",
            "clouds_px.tga", "clouds_ny.tga", "clouds_pz.tga"};
        try {
            AssetManager assets = LumiyaApp.INSTANCE.getAssetManager();
            for (int i = 0; i < names.length; i++) {
                InputStream in = assets.open("windlight/" + names[i]);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] chunk = new byte[4096];
                int n;
                while ((n = in.read(chunk)) >= 0) {
                    out.write(chunk, 0, n);
                }
                in.close();
                byte[] data = out.toByteArray();
                int read = data.length;
                // 18-byte TGA header, 128x128 8bpp grayscale.
                if (read >= 18 + 128 * 128) {
                    byte[] pixels = new byte[128 * 128];
                    System.arraycopy(data, 18, pixels, 0, pixels.length);
                    this.cloudFaces[i] = pixels;
                }
            }
        } catch (Exception e) {
            Debug.Warning(e);
        }
    }

    private float cloudNoise(float x, float y, float z) {
        float ax = Math.abs(x);
        float ay = Math.abs(y);
        float az = Math.abs(z);
        int face;
        float sc;
        float tc;
        float ma;
        if (ax >= ay && ax >= az) {
            ma = ax;
            if (x >= 0.0f) {
                face = 3; sc = -z; tc = -y;
            } else {
                face = 0; sc = z; tc = -y;
            }
        } else if (ay >= az) {
            ma = ay;
            if (y >= 0.0f) {
                face = 1; sc = x; tc = z;
            } else {
                face = 4; sc = x; tc = -z;
            }
        } else {
            ma = az;
            if (z >= 0.0f) {
                face = 5; sc = x; tc = -y;
            } else {
                face = 2; sc = -x; tc = -y;
            }
        }
        byte[] pixels = this.cloudFaces[face];
        if (pixels == null || ma < 1.0E-6f) {
            return 0.0f;
        }
        int u = (int) (((sc / ma) * 0.5f + 0.5f) * 127.0f);
        int v = (int) (((tc / ma) * 0.5f + 0.5f) * 127.0f);
        if (u < 0) { u = 0; }
        if (u > 127) { u = 127; }
        if (v < 0) { v = 0; }
        if (v > 127) { v = 127; }
        return (pixels[v * 128 + u] & 255) / 255.0f;
    }

    private void computeColors(RenderContext rc) {
        WindlightPreset p = rc.getWindlightPreset();
        float[] sky = new float[3];
        float[] haze = new float[3];
        for (int i = 0; i < 3; i++) {
            sky[i] = (p.blue_horizon[i] + p.sunlight_color[i] + p.ambient[i])
                    * p.blue_density[i];
            haze[i] = p.haze_density[0] * p.ambient[i];
        }
        boolean clouds = false;
        try {
            clouds = GlobalOptions.INSTANCE.getInstance().renderClouds;
        } catch (Throwable th) {
            clouds = false;
        }
        float gamma = p.cloud_pos_density1[2];
        float cloudAdd = p.cloud_shadow[0] - 0.5f;
        int verts = this.positions.length / 3;
        for (int i = 0; i < verts; i++) {
            float x = this.positions[i * 3];
            float y = this.positions[i * 3 + 1];
            float z = this.positions[i * 3 + 2];
            float hazeIntensity = (p.haze_horizon[0] - z) * 2.0f;
            if (hazeIntensity < 0.0f) { hazeIntensity = 0.0f; }
            if (hazeIntensity > 1.0f) { hazeIntensity = 1.0f; }
            float cloud = 0.0f;
            if (clouds && gamma > 0.01f) {
                float noise = cloudNoise(x, y, z) + cloudAdd;
                cloud = noise <= 0.0f ? 0.0f
                        : (float) Math.pow(noise, 1.0f / gamma);
                if (cloud > 1.0f) { cloud = 1.0f; }
            }
            for (int c = 0; c < 3; c++) {
                float value = sky[c] + haze[c] * hazeIntensity
                        + p.cloud_color[c] * cloud;
                this.colors[i * 4 + c] = value < 0.0f ? 0.0f
                        : (value > 1.0f ? 1.0f : value);
            }
            this.colors[i * 4 + 3] = 1.0f;
        }
    }

    public final void draw(RenderContext rc, float heading, float tilt) {
        computeColors(rc);
        float tan = 1.0f / (float) Math.tan(
                ((double) rc.FOVAngle) * Math.PI / 360.0d);
        float[] proj = new float[16];
        proj[0] = tan;
        proj[5] = tan * rc.aspectRatio;
        proj[10] = -1.0f;
        proj[11] = -1.0f;
        // WindlightSky's matrix has proj[14] = -1 because
        // sky.vsh feeds w=0 and forces gl_Position.z = w.
        // Fixed-function vertices have w=1, so proj[14]
        // must be 0 for clip z to equal clip w (NDC z = 1,
        // the far plane the EQUAL depth test expects).
        proj[14] = 0.0f;
        GLES10.glMatrixMode(5889);
        GLES10.glPushMatrix();
        GLES10.glLoadMatrixf(proj, 0);
        GLES10.glRotatef(-90.0f, 1.0f, 0.0f, 0.0f);
        GLES10.glMatrixMode(5888);
        GLES10.glPushMatrix();
        GLES10.glLoadIdentity();
        if (tilt != 0.0f) {
            GLES10.glRotatef(tilt, 1.0f, 0.0f, 0.0f);
        }
        GLES10.glRotatef((-heading) + 90.0f, 0.0f, 0.0f, 1.0f);
        GLES10.glDisable(2884);
        GLES10.glDisable(3042);
        GLES10.glDisable(3553);
        GLES10.glDisable(3008);
        GLES10.glDepthFunc(515);
        GLES10.glDepthMask(false);
        if (rc.getHasVBO()) {
            // Client arrays below; a bound VBO would make
            // the pointers offsets into that buffer.
            rc.glBindArrayBuffer(0);
            rc.glBindElementArrayBuffer(0);
        }
        FloatBuffer pos = this.positionBuffer;
        pos.position(0);
        FloatBuffer col = this.colorBuffer;
        col.position(0);
        col.put(this.colors).position(0);
        GLES10.glEnableClientState(32884);
        GLES10.glEnableClientState(32886);
        GLES10.glVertexPointer(3, 5126, 0, pos);
        GLES10.glColorPointer(4, 5126, 0, col);
        GLES10.glDrawArrays(4, 0, this.positions.length / 3);
        WindlightPreset p = rc.getWindlightPreset();
        /* BUILD 9.69: sun/moon discs over the dome,
         * under the stars; blend on for the fan only,
         * restored to the dome's disabled state. */
        GLES10.glEnable(3042);
        GLES10.glBlendFunc(770, 771);
        drawDisc(p.lightnorm, p.sunScale,
                Math.min(1.0f, p.sunlight_color[0] * 1.6f
                        + 0.25f),
                Math.min(1.0f, p.sunlight_color[1] * 1.6f
                        + 0.22f),
                Math.min(1.0f, p.sunlight_color[2] * 1.6f
                        + 0.18f),
                com.lumiyaviewer.lumiya.slproto.windlight
                        .EnvironmentManager.discFade(
                                p.lightnorm[1], false));
        float mb = Math.max(0.0f,
                Math.min(1.0f, p.moonBrightness));
        drawDisc(p.moonDir, p.moonScale, mb, mb, mb,
                com.lumiyaviewer.lumiya.slproto.windlight
                        .EnvironmentManager.discFade(
                                p.moonDir[1], true));
        GLES10.glDisable(3042);
        if (p.star_brightness != 0.0f) {
            float b = p.star_brightness;
            if (b > 1.0f) { b = 1.0f; }
            GLES10.glDisableClientState(32886);
            GLES10.glColor4f(b, b, b, 1.0f);
            GLES10.glPointSize(2.0f);
            FloatBuffer stars = this.starBuffer;
            stars.position(0);
            GLES10.glVertexPointer(3, 5126, 0, stars);
            GLES10.glDrawArrays(0, 0, 500);
        }
        GLES10.glDisableClientState(32886);
        GLES10.glDepthMask(true);
        GLES10.glDepthFunc(513);
        GLES10.glEnable(2884);
        GLES10.glEnable(3042);
        GLES10.glEnable(3008);
        GLES10.glMatrixMode(5888);
        GLES10.glPopMatrix();
        GLES10.glMatrixMode(5889);
        GLES10.glPopMatrix();
        GLES10.glMatrixMode(5888);
    }
}
