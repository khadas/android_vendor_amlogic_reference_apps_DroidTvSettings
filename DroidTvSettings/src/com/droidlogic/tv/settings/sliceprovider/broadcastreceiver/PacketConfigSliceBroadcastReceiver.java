package com.droidlogic.tv.settings.sliceprovider.broadcastreceiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.sliceprovider.MediaSliceConstants;
import com.droidlogic.tv.settings.sliceprovider.manager.PacketConfigManager;

import static com.android.tv.twopanelsettings.slices.SlicesConstants.EXTRA_PREFERENCE_KEY;
import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

public class PacketConfigSliceBroadcastReceiver extends BroadcastReceiver {
    private static final String TAG = PacketConfigSliceBroadcastReceiver.class.getSimpleName();

    @Override
    public void onReceive(Context context, Intent intent) {
        final String action = intent.getAction();
        String userSetKey = intent.getStringExtra(EXTRA_PREFERENCE_KEY);
        String userPreferenceValue = PacketConfigManager.OVERSCAN_CONFIG_VALUE_NO_DATA;
        logDebug(TAG, true, "onReceive " + intent + ", userSetKey: " + userSetKey);
        switch (action) {
            case MediaSliceConstants.PACKET_CONFIG_OVERSCAN_CONFIG_ACTION:
                if (context.getString(R.string.overscan_config_over_scan_item_key).equals(userSetKey)) {
                    userPreferenceValue = PacketConfigManager.OVERSCAN_CONFIG_VALUE_OVER_SCAN;
                } else if (context.getString(R.string.overscan_config_under_scan_item_key).equals(userSetKey)) {
                    userPreferenceValue = PacketConfigManager.OVERSCAN_CONFIG_VALUE_UNDER_SCAN;
                }
                getPacketConfigManager(context).setOverscanConfigValue(userPreferenceValue);
                break;
            default:
                break;
        }
        context.getContentResolver().notifyChange(MediaSliceConstants.OVERSCAN_CONFIG_URI, null);
    }

    private PacketConfigManager getPacketConfigManager(Context context) {
        return PacketConfigManager.getPacketConfigManager(context);
    }

}
