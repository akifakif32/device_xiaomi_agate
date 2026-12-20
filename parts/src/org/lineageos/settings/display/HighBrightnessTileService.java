/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display;

import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import lineageos.providers.LineageSettings;

public class HighBrightnessTileService extends TileService {

    private final ContentObserver mObserver =
            new ContentObserver(new Handler(Looper.getMainLooper())) {
                @Override
                public void onChange(boolean selfChange) {
                    updateTile();
                }
            };

    @Override
    public void onStartListening() {
        super.onStartListening();
        getContentResolver().registerContentObserver(
                LineageSettings.System.getUriFor(LineageSettings.System.DISPLAY_TEMPERATURE_MODE),
                false, mObserver);
        updateTile();
    }

    @Override
    public void onStopListening() {
        getContentResolver().unregisterContentObserver(mObserver);
        super.onStopListening();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (HighBrightnessUtils.isSupported(this)) {
            HighBrightnessUtils.setEnabled(this, !HighBrightnessUtils.isEnabled(this));
        }
        updateTile();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        if (!HighBrightnessUtils.isSupported(this)) {
            tile.setState(Tile.STATE_UNAVAILABLE);
        } else {
            tile.setState(HighBrightnessUtils.isEnabled(this)
                    ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        }
        tile.updateTile();
    }
}
