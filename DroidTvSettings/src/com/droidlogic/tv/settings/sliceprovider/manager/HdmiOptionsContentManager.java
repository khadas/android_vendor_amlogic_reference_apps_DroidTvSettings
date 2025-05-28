/*
 * Copyright (C) 2016 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License
 */

package com.droidlogic.tv.settings.sliceprovider.manager;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import com.droidlogic.app.SystemControlManager;
import com.droidlogic.tv.settings.display.HdmiRxDiagnosisWindowHelper;

import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

public class HdmiOptionsContentManager {
    private Context mContext;
    private static final String TAG = HdmiOptionsContentManager.class.getSimpleName();

    private static volatile HdmiOptionsContentManager mHdmiOptionsContentManager;
    private SystemControlManager mSystemControlManager;
    private HdmiRxDiagnosisWindowHelper mHdmiRxDiagnosisWindowHelper;

    private static final String SAVE_HDMI_DIAGNOSIS = "save_hdmi_diagnosis";
    private static final String PROP_HDMI_DIAGNOSIS_ENABLED =
            "persist.vendor.sys.hdmi_diagnosis_info_enabled";

    private static final String PROP_HDMI_RX_DIAGNOSIS_ENABLED =
            "persist.vendor.sys.hdmi_rx_diagnosis_info_enabled";

    private static final int HDMI_DIAGNOSIS_INFO_ENABLE = 1;
    private static final int HDMI_DIAGNOSIS_INFO_DISABLE = 0;

    private Handler mHandler;
    private static final int REFRESH_INTERVAL = 500;

    public static boolean isInit() {
        return mHdmiOptionsContentManager != null;
    }

    private HdmiOptionsContentManager(final Context context) {
        mContext = context;
        mHandler = new Handler(Looper.getMainLooper());

        mSystemControlManager = SystemControlManager.getInstance();

        mHdmiRxDiagnosisWindowHelper = HdmiRxDiagnosisWindowHelper.getInstance();
        mHdmiRxDiagnosisWindowHelper.createWindow(context);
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

    public void setHdmiRxDiagnosisEnabled(boolean enabled) {
        mSystemControlManager.setProperty(PROP_HDMI_RX_DIAGNOSIS_ENABLED, enabled ? "true" : "false");
        if (enabled) {
            startHdmiRxRefresh();
        } else {
            stopHdmiRxRefresh();
        }
    }

    public boolean getHdmiRxDiagnosisEnabled() {
        return mSystemControlManager.getPropertyBoolean(PROP_HDMI_RX_DIAGNOSIS_ENABLED, false);
    }

    private void startHdmiRxRefresh() {
        mHdmiRxDiagnosisWindowHelper.showWindow();
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                updateDisplayData();
                mHandler.postDelayed(this, REFRESH_INTERVAL);
            }
        }, REFRESH_INTERVAL);
    }

    private void stopHdmiRxRefresh() {
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        mHdmiRxDiagnosisWindowHelper.destroyWindow();
    }

    private void updateDisplayData() {
        mHdmiRxDiagnosisWindowHelper.updateData();
    }

}