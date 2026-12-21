/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.radio;

import android.content.Context;
import android.os.RemoteException;
import android.util.Log;

import androidx.preference.PreferenceManager;

import java.util.NoSuchElementException;

import vendor.mediatek.hardware.mtkradioex.V3_0.IMtkRadioEx;

public final class NrSaUtils {

    private static final String TAG = "NrSaUtils";

    static final String KEY_NR_SA = "nr_sa";

    // Bits of AT+E5GOPT: LTE (1), NR SA (2) and NR NSA (4)
    private static final int NR_OPTION_NSA = 5;
    private static final int NR_OPTION_SA_NSA = 7;

    // The RIL's clients for the engineering mode, one for each SIM slot
    private static final String[] RADIO_SERVICES = {"mtkEm1", "mtkEm2"};

    private NrSaUtils() {
        // This class is not supposed to be instantiated
    }

    /**
     * The modem keeps the option over a ROM change, so SA can still be off there from MIUI.
     */
    public static void restore(Context context) {
        setEnabled(PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(KEY_NR_SA, true));
    }

    static void setEnabled(boolean enabled) {
        int option = enabled ? NR_OPTION_SA_NSA : NR_OPTION_NSA;
        for (String service : RADIO_SERVICES) {
            try {
                IMtkRadioEx.getService(service, false /* retry */)
                        .setNROption(0 /* serial */, option);
            } catch (RemoteException | NoSuchElementException e) {
                Log.e(TAG, "Failed to set the NR option on " + service, e);
            }
        }
    }
}
