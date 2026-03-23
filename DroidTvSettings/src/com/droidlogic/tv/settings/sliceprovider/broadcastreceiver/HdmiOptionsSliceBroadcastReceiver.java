package com.droidlogic.tv.settings.sliceprovider.broadcastreceiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.droidlogic.tv.settings.sliceprovider.MediaSliceConstants;
import com.droidlogic.tv.settings.sliceprovider.manager.DisplayCapabilityManager;
import com.droidlogic.tv.settings.sliceprovider.manager.HdmiOptionsContentManager;
import com.droidlogic.tv.settings.sliceprovider.manager.PowerBehaviorContentManager;

import static android.app.slice.Slice.EXTRA_TOGGLE_STATE;
import static com.android.tv.twopanelsettings.slices.SlicesConstants.EXTRA_PREFERENCE_KEY;
import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

public class HdmiOptionsSliceBroadcastReceiver extends BroadcastReceiver {
    private static final String TAG = HdmiOptionsSliceBroadcastReceiver.class.getSimpleName();
    private HdmiOptionsContentManager mHdmiOptionsContentManager;

    @Override
    public void onReceive(Context context, Intent intent) {
        final String action = intent.getAction();
        boolean isChecked = intent.getBooleanExtra(EXTRA_TOGGLE_STATE, true);
        Log.d(TAG, "action: " + action + ", key: " + intent.getStringExtra(EXTRA_PREFERENCE_KEY)
                + "isChecked: " + isChecked);
        switch (action) {
            case MediaSliceConstants.ACTION_COLOR_FORMAT_CONVERT:
                logDebug(TAG, false, "ACTION_COLOR_FORMAT_CONVERT isChecked: " + isChecked);
                getDisplayCapabilityManager(context).setColorFormatConverter(isChecked);
                context.getContentResolver().notifyChange(MediaSliceConstants.RESOLUTION_URI, null);
                context.getContentResolver().notifyChange(MediaSliceConstants.HDR_AND_COLOR_FORMAT_URI, null);
                break;
            case MediaSliceConstants.ACTION_QMS_ENABLED:
                logDebug(TAG, false, "ACTION_QMS_ENABLED isChecked: " + isChecked);
                getDisplayCapabilityManager(context).setQmsState(isChecked);
                context.getContentResolver().notifyChange(MediaSliceConstants.RESOLUTION_URI, null);
                context.getContentResolver().notifyChange(MediaSliceConstants.HDR_AND_COLOR_FORMAT_URI, null);
                break;

            case MediaSliceConstants.ACTION_HDMI_DIAGNOSIS_ENABLED:
                getDisplayHdmiOptionsContentManager(context).setHdmiDiagnosisEnabled(isChecked);
                break;
            case MediaSliceConstants.ACTION_HDMI_TX_ENCP_BIST_WARNING:
                getDisplayHdmiOptionsContentManager(context).setHdmiTxEncpBist();
                break;
            case MediaSliceConstants.ACTION_SCREEN_CAP_WARNING:
                getDisplayHdmiOptionsContentManager(context).setScreenCap();
                break;
            case "hdcp_off":
                getDisplayHdmiOptionsContentManager(context).setHdmiTxDebugCmd(
                        action,
                        false);
                break;
            case "hpd_lock":
                getDisplayHdmiOptionsContentManager(context).setHdmiTxDebugCmd(
                        "hpd_lock",
                        true);
                break;
            case "hpd_unlock":
                getDisplayHdmiOptionsContentManager(context).setHdmiTxDebugCmd(
                        "hpd_lock",
                        false);
                break;
            case "audio_mute":
                getDisplayHdmiOptionsContentManager(context).setHdmiTxDebugCmd(
                        "aud_mute_",
                        true);
                break;
            case "audio_unmute":
                getDisplayHdmiOptionsContentManager(context).setHdmiTxDebugCmd(
                        "aud_mute_",
                        false);
                break;
            case "scdc_enable":
                getDisplayHdmiOptionsContentManager(context).setHdmiTxDebugCmd(
                        "scdc_",
                        true);
                break;
            case "scdc_disable":
                getDisplayHdmiOptionsContentManager(context).setHdmiTxDebugCmd(
                        "scdc_",
                        false);
                break;
            default:
                break;
        }
        context.getContentResolver().notifyChange(MediaSliceConstants.OVERSCAN_CONFIG_URI, null);

    }

    private DisplayCapabilityManager getDisplayCapabilityManager(Context context) {
        return DisplayCapabilityManager.getDisplayCapabilityManager(context);
    }
    private HdmiOptionsContentManager getDisplayHdmiOptionsContentManager(Context context) {
        return HdmiOptionsContentManager.getHdmiOptionsContentManager(context);
    }
}
