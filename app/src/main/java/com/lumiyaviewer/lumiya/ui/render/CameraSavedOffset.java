package com.lumiyaviewer.lumiya.ui.render;

import android.content.SharedPreferences;
import com.lumiyaviewer.lumiya.LumiyaApp;

/**
 * BUILD 40 (camera window): persistence for the saved follow-camera
 * offset. The saved value is the camera offset (displacement from the
 * avatar, in camera space -- see CameraParams) written by the camera
 * Save button into the app's default SharedPreferences, so it
 * survives relaunch. WorldViewActivity re-applies it to the avatar
 * control's CameraParams on every world entry (onAgentCircuit);
 * Reset removes the keys and restores the default offset.
 *
 * BUILD 43: the build 40/42 camera panel (and its panel-position
 * persistence) is removed at Nessa's direction; Save/Reset now live
 * beside the pre-existing camera-mode button in the top cluster.
 * This offset persistence is unchanged.
 *
 * The SharedPreferences-taking core methods are the unit-tested
 * surface; the *Default wrappers bind them to the app preferences.
 */
public final class CameraSavedOffset {
    public static final String KEY_SAVED = "camera_offset_saved";
    public static final String KEY_X = "camera_offset_x";
    public static final String KEY_Y = "camera_offset_y";
    public static final String KEY_Z = "camera_offset_z";

    private CameraSavedOffset() {
    }

    /** Returns {x, y, z} of the saved offset, or null when none is saved. */
    public static float[] load(SharedPreferences prefs) {
        if (prefs == null || !prefs.getBoolean(KEY_SAVED, false)) {
            return null;
        }
        return new float[]{
                prefs.getFloat(KEY_X, -2.0f),
                prefs.getFloat(KEY_Y, 0.0f),
                prefs.getFloat(KEY_Z, 1.0f)};
    }

    public static void save(SharedPreferences prefs, float x, float y, float z) {
        if (prefs == null) {
            return;
        }
        prefs.edit()
                .putBoolean(KEY_SAVED, true)
                .putFloat(KEY_X, x)
                .putFloat(KEY_Y, y)
                .putFloat(KEY_Z, z)
                .apply();
    }

    public static void clear(SharedPreferences prefs) {
        if (prefs == null) {
            return;
        }
        prefs.edit()
                .remove(KEY_SAVED)
                .remove(KEY_X)
                .remove(KEY_Y)
                .remove(KEY_Z)
                .apply();
    }

    public static float[] loadDefault() {
        return load(LumiyaApp.INSTANCE.getDefaultSharedPreferences());
    }

    public static void saveDefault(float x, float y, float z) {
        save(LumiyaApp.INSTANCE.getDefaultSharedPreferences(), x, y, z);
    }

    public static void clearDefault() {
        clear(LumiyaApp.INSTANCE.getDefaultSharedPreferences());
    }
}
