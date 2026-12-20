/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import lineageos.hardware.LiveDisplayConfig;
import lineageos.hardware.LiveDisplayManager;

/**
 * Forces the panel past its normal brightness limit with LiveDisplay's outdoor mode, which
 * otherwise only comes on by itself in the sun (automatic mode).
 */
final class HighBrightnessUtils {

    private static final String KEY_PREVIOUS_MODE = "high_brightness_previous_mode";

    private HighBrightnessUtils() {
        // This class is not supposed to be instantiated
    }

    static boolean isSupported(Context context) {
        LiveDisplayConfig config = LiveDisplayManager.getInstance(context).getConfig();
        return config != null && config.hasFeature(LiveDisplayManager.MODE_OUTDOOR);
    }

    static boolean isEnabled(Context context) {
        return LiveDisplayManager.getInstance(context).getMode()
                == LiveDisplayManager.MODE_OUTDOOR;
    }

    static boolean setEnabled(Context context, boolean enabled) {
        LiveDisplayManager liveDisplay = LiveDisplayManager.getInstance(context);
        if (enabled == isEnabled(context)) {
            return true;
        }
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        if (enabled) {
            prefs.edit().putInt(KEY_PREVIOUS_MODE, liveDisplay.getMode()).apply();
            return liveDisplay.setMode(LiveDisplayManager.MODE_OUTDOOR);
        }
        return liveDisplay.setMode(prefs.getInt(KEY_PREVIOUS_MODE,
                liveDisplay.getConfig().getDefaultMode()));
    }
}
