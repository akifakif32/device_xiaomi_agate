/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.radio;

import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.Preference.OnPreferenceChangeListener;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

import org.lineageos.settings.R;

public class NrSaFragment extends SettingsBasePreferenceFragment
        implements OnPreferenceChangeListener {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.nr_sa_settings, rootKey);
        findPreference(NrSaUtils.KEY_NR_SA).setOnPreferenceChangeListener(this);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        NrSaUtils.setEnabled((Boolean) newValue);
        return true;
    }
}
