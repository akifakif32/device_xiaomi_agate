/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display;

import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import lineageos.hardware.LiveDisplayConfig;
import lineageos.hardware.LiveDisplayManager;
import lineageos.providers.LineageSettings;

public class DcDimmingTileService extends TileService {

    private LiveDisplayManager mLiveDisplay;

    private final ContentObserver mObserver =
            new ContentObserver(new Handler(Looper.getMainLooper())) {
                @Override
                public void onChange(boolean selfChange) {
                    updateTile();
                }
            };

    @Override
    public void onCreate() {
        super.onCreate();
        mLiveDisplay = LiveDisplayManager.getInstance(this);
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        getContentResolver().registerContentObserver(
                LineageSettings.System.getUriFor(LineageSettings.System.DISPLAY_ANTI_FLICKER),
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
        if (isSupported()) {
            mLiveDisplay.setAntiFlickerEnabled(!mLiveDisplay.isAntiFlickerEnabled());
        }
        updateTile();
    }

    private boolean isSupported() {
        LiveDisplayConfig config = mLiveDisplay.getConfig();
        return config != null && config.hasFeature(LiveDisplayManager.FEATURE_ANTI_FLICKER);
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        if (!isSupported()) {
            tile.setState(Tile.STATE_UNAVAILABLE);
        } else {
            tile.setState(mLiveDisplay.isAntiFlickerEnabled()
                    ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        }
        tile.updateTile();
    }
}
