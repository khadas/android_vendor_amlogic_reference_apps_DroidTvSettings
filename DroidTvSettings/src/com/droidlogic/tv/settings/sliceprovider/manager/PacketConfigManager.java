package com.droidlogic.tv.settings.sliceprovider.manager;

import android.content.Context;
import android.util.Log;
import com.droidlogic.app.OutputModeManager;
import com.droidlogic.tv.settings.sliceprovider.MediaSliceConstants;

public class PacketConfigManager {
    private static final String TAG = PacketConfigManager.class.getSimpleName();

    private static final String FORCE_DDP_SWITCH = "db_id_sound_force_ddp_switch";

    public static final String OVERSCAN_CONFIG_VALUE_NO_DATA = "0";
    public static final String OVERSCAN_CONFIG_VALUE_OVER_SCAN = "1";
    public static final String OVERSCAN_CONFIG_VALUE_UNDER_SCAN = "2";

    private Context mContext;
    private static volatile PacketConfigManager mPacketConfigManager;
    private OutputModeManager mOutputModeManager;

    public static boolean isInit() {
        return mPacketConfigManager != null;
    }

    public static PacketConfigManager getPacketConfigManager(final Context context) {
        if (mPacketConfigManager == null) {
            synchronized (PacketConfigManager.class) {
                if (mPacketConfigManager == null) {
                    mPacketConfigManager = new PacketConfigManager(context);
                }
            }
        }
        return mPacketConfigManager;
    }

    public static void shutdown(final Context context) {
        if (mPacketConfigManager != null) {
            synchronized (PacketConfigManager.class) {
                if (mPacketConfigManager != null) {
                    mPacketConfigManager = null;
                }
            }
        }
    }

    private PacketConfigManager(final Context context) {
        mContext = context;
        mOutputModeManager = OutputModeManager.getInstance(context);
    }


    public String getOverscanConfigValue() {
        String currentOverscanConfigValue =
                mOutputModeManager.getDisplayAttribute(OutputModeManager.DISPLAY_HDMI_SCAN_INFO);
        Log.i(TAG, "currentOverscanConfigValue: " + currentOverscanConfigValue);
        return  currentOverscanConfigValue;
    }

    public void setOverscanConfigValue(String value) {
        mOutputModeManager.setDisplayAttribute(OutputModeManager.DISPLAY_HDMI_SCAN_INFO, value);
    }
}
