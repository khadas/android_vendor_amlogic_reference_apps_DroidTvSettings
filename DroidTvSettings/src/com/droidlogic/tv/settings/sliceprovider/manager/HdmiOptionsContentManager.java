package com.droidlogic.tv.settings.sliceprovider.manager;

import android.content.Context;
import android.provider.Settings;

import com.droidlogic.app.SystemControlManager;
import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

public class HdmiOptionsContentManager {
    private Context mContext;
    private static final String TAG = HdmiOptionsContentManager.class.getSimpleName();

    private static volatile HdmiOptionsContentManager mHdmiOptionsContentManager;
    private SystemControlManager mSystemControlManager;

    private static final String SAVE_HDMI_DIAGNOSIS = "save_hdmi_diagnosis";
    private static final String PROP_HDMI_DIAGNOSIS_ENABLED =
            "persist.vendor.sys.hdmi_diagnosis_info_enabled";

    private static final int HDMI_DIAGNOSIS_INFO_ENABLE = 1;
    private static final int HDMI_DIAGNOSIS_INFO_DISABLE = 0;

    public static boolean isInit() {
        return mHdmiOptionsContentManager != null;
    }

    private HdmiOptionsContentManager(final Context context) {
        mContext = context;
        mSystemControlManager = SystemControlManager.getInstance();
    }

    public static HdmiOptionsContentManager getHdmiOptionsContentManager(final Context context) {
        if (mHdmiOptionsContentManager == null) {
            synchronized (HdmiOptionsContentManager.class) {
                if (mHdmiOptionsContentManager == null) {
                    mHdmiOptionsContentManager = new HdmiOptionsContentManager(context);
                }
            }
        }
        return mHdmiOptionsContentManager;
    }

    public static void shutdown(final Context context) {
        if (mHdmiOptionsContentManager != null) {
            synchronized (HdmiOptionsContentManager.class) {
                if (mHdmiOptionsContentManager != null) {
                    mHdmiOptionsContentManager = null;
                }
            }
        }
    }

    public void setHdmiDiagnosisEnabled(boolean enabled) {
        mSystemControlManager.setProperty(PROP_HDMI_DIAGNOSIS_ENABLED, enabled ? "true" : "false");
        Settings.Global.putInt(mContext.getContentResolver(), SAVE_HDMI_DIAGNOSIS,
                enabled ? HDMI_DIAGNOSIS_INFO_ENABLE : HDMI_DIAGNOSIS_INFO_DISABLE);
    }

    public boolean getHdmiDiagnosisEnabled() {
        return mSystemControlManager.getPropertyBoolean(PROP_HDMI_DIAGNOSIS_ENABLED, false);
    }

}
