/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.SystemProperties;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.Preference.OnPreferenceChangeListener;
import androidx.preference.SwitchPreferenceCompat;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

import lineageos.hardware.LiveDisplayConfig;
import lineageos.hardware.LiveDisplayManager;

import org.lineageos.settings.R;

import java.util.Arrays;

public class DisplaySettingsFragment extends SettingsBasePreferenceFragment
        implements OnPreferenceChangeListener {

    private static final String KEY_VIDEO_SHARPNESS = "video_sharpness";
    private static final String KEY_DC_DIMMING = "dc_dimming";
    private static final String KEY_HIGH_BRIGHTNESS = "high_brightness";

    // TDSHP row of the cust_color.xml copy bound at boot, see init.project.rc
    private static final String PROP_VIDEO_SHARPNESS = "persist.sys.xiaomiparts.video_sharpness";
    private static final String SHARPNESS_DEFAULT = "8";
    private static final String SHARPNESS_OFF = "16";
    private static final String[] SHARPNESS_VALUES = {
            SHARPNESS_DEFAULT, SHARPNESS_OFF, "1", "2", "3", "4", "5"};

    private ListPreference mVideoSharpness;
    private SwitchPreferenceCompat mDcDimming;
    private SwitchPreferenceCompat mHighBrightness;
    private LiveDisplayManager mLiveDisplay;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.display_settings, rootKey);

        CharSequence[] entries = new CharSequence[SHARPNESS_VALUES.length];
        for (int i = 0; i < SHARPNESS_VALUES.length; i++) {
            entries[i] = getSharpnessEntry(SHARPNESS_VALUES[i]);
        }
        String value = SystemProperties.get(PROP_VIDEO_SHARPNESS, SHARPNESS_DEFAULT);
        if (!Arrays.asList(SHARPNESS_VALUES).contains(value)) {
            value = SHARPNESS_DEFAULT;
        }
        mVideoSharpness = findPreference(KEY_VIDEO_SHARPNESS);
        mVideoSharpness.setEntries(entries);
        mVideoSharpness.setEntryValues(SHARPNESS_VALUES);
        mVideoSharpness.setValue(value);
        updateSharpnessSummary(value);
        mVideoSharpness.setOnPreferenceChangeListener(this);

        mLiveDisplay = LiveDisplayManager.getInstance(getContext());
        mDcDimming = findPreference(KEY_DC_DIMMING);
        LiveDisplayConfig config = mLiveDisplay.getConfig();
        if (config != null && config.hasFeature(LiveDisplayManager.FEATURE_ANTI_FLICKER)) {
            mDcDimming.setOnPreferenceChangeListener(this);
        } else {
            getPreferenceScreen().removePreference(mDcDimming);
            mDcDimming = null;
        }

        mHighBrightness = findPreference(KEY_HIGH_BRIGHTNESS);
        if (HighBrightnessUtils.isSupported(getContext())) {
            mHighBrightness.setOnPreferenceChangeListener(this);
        } else {
            getPreferenceScreen().removePreference(mHighBrightness);
            mHighBrightness = null;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mDcDimming != null) {
            mDcDimming.setChecked(mLiveDisplay.isAntiFlickerEnabled());
        }
        if (mHighBrightness != null) {
            mHighBrightness.setChecked(HighBrightnessUtils.isEnabled(getContext()));
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (preference == mVideoSharpness) {
            String value = (String) newValue;
            if (value.equals(mVideoSharpness.getValue())) {
                return false;
            }
            SystemProperties.set(PROP_VIDEO_SHARPNESS, value);
            updateSharpnessSummary(value);
            showRestartDialog();
            return true;
        } else if (preference == mDcDimming) {
            return mLiveDisplay.setAntiFlickerEnabled((Boolean) newValue);
        } else if (preference == mHighBrightness) {
            return HighBrightnessUtils.setEnabled(getContext(), (Boolean) newValue);
        }
        return false;
    }

    private CharSequence getSharpnessEntry(String value) {
        if (SHARPNESS_DEFAULT.equals(value)) {
            return getString(R.string.video_sharpness_default);
        } else if (SHARPNESS_OFF.equals(value)) {
            return getString(R.string.video_sharpness_off);
        }
        return getString(R.string.video_sharpness_level, Integer.parseInt(value));
    }

    private void updateSharpnessSummary(String value) {
        mVideoSharpness.setSummary(
                getString(R.string.video_sharpness_summary, getSharpnessEntry(value)));
    }

    private void showRestartDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle(R.string.video_sharpness_restart_title)
                .setMessage(R.string.video_sharpness_restart_message)
                .setPositiveButton(R.string.video_sharpness_restart, (dialog, which) ->
                        getContext().getSystemService(PowerManager.class).reboot(null))
                .setNegativeButton(R.string.video_sharpness_later, null)
                .show();
    }
}
