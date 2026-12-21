/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.radio;

import android.os.Bundle;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

public class NrSaActivity extends CollapsingToolbarBaseActivity {

    private static final String TAG_NR_SA = "nr_sa";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(com.android.settingslib.collapsingtoolbar.R.id.content_frame,
                         new NrSaFragment(),
                         TAG_NR_SA)
                .commit();
    }
}
