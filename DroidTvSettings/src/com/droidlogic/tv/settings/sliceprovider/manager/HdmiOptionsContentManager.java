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
import android.text.TextUtils;
import android.widget.Toast;

import com.droidlogic.app.SystemControlManager;
import com.droidlogic.tv.settings.display.HdmiRxDiagnosisWindowHelper;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

public class HdmiOptionsContentManager {
    private Context mContext;
    private static final String TAG = HdmiOptionsContentManager.class.getSimpleName();

    private static volatile HdmiOptionsContentManager mHdmiOptionsContentManager;
    private SystemControlManager mSystemControlManager;
    private HdmiRxDiagnosisWindowHelper mHdmiRxDiagnosisWindowHelper;
    private final ExecutorService mExecutor;

    private static final String SAVE_HDMI_DIAGNOSIS = "save_hdmi_diagnosis";
    private static final String PROP_HDMI_DIAGNOSIS_ENABLED =
            "persist.vendor.sys.hdmi_diagnosis_info_enabled";

    private static final String PROP_HDMI_RX_DIAGNOSIS_ENABLED =
            "persist.vendor.sys.hdmi_rx_diagnosis_info_enabled";

    private static final int HDMI_DIAGNOSIS_INFO_ENABLE = 1;
    private static final int HDMI_DIAGNOSIS_INFO_DISABLE = 0;

    private final Map<String, Function<Boolean, String>> mNodeSuffixMap = new HashMap<>();

    private static final String HDMI_TX_ENCP_BIST_CAP_PATH = "/sys/class/amhdmitx/amhdmitx0/debug";
    public static final String HDMI_RX_DEBUG_VALUE_HPD_LOCK = "hpd_lock";
    public static final String HDMI_RX_DEBUG_VALUE_AUD_MUTE = "aud_mute_";
    public static final String HDMI_RX_DEBUG_VALUE_SCDC = "scdc_";

    private Handler mHandler;
    private static final int REFRESH_INTERVAL = 500;
    private static final int HDMITX_ENCP_BIST_RESET_INTERVAL = 5000;
    private static final int SCREEN_CAP_DELAY_MS = 15000;

    public static boolean isInit() {
        return mHdmiOptionsContentManager != null;
    }

    private HdmiOptionsContentManager(final Context context) {
        mContext = context;
        mHandler = new Handler(Looper.getMainLooper());
        mExecutor = Executors.newSingleThreadExecutor();

        mSystemControlManager = SystemControlManager.getInstance();

        mHdmiRxDiagnosisWindowHelper = HdmiRxDiagnosisWindowHelper.getInstance();
        mHdmiRxDiagnosisWindowHelper.createWindow(context);

        mNodeSuffixMap.put(HDMI_RX_DEBUG_VALUE_HPD_LOCK, e -> e ? "1" : "0");
        mNodeSuffixMap.put(HDMI_RX_DEBUG_VALUE_AUD_MUTE, e -> e ? "enable" : "disable");
        mNodeSuffixMap.put(HDMI_RX_DEBUG_VALUE_SCDC, e -> e ? "enable" : "disable");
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
                    mHdmiOptionsContentManager.release();
                    mHdmiOptionsContentManager = null;
                }
            }
        }
    }

    private void release() {
        if (mExecutor != null && !mExecutor.isShutdown()) {
            mExecutor.shutdown();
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

    public void setHdmiTxEncpBist() {
        final String CAP_VALUE_BIST_AUTO = "bistauto";
        final String CAP_VALUE_BIST_OFF = "bistoff ";
        mSystemControlManager.writeSysFs(HDMI_TX_ENCP_BIST_CAP_PATH, CAP_VALUE_BIST_AUTO);
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                mSystemControlManager.writeSysFs(HDMI_TX_ENCP_BIST_CAP_PATH, CAP_VALUE_BIST_OFF);
            }
        }, HDMITX_ENCP_BIST_RESET_INTERVAL);

    }

    public void setScreenCap() {
        mHandler.postDelayed(() -> {
            mExecutor.execute(() -> {
                try {
                    File picturesDir = android.os.Environment.getExternalStoragePublicDirectory(
                            android.os.Environment.DIRECTORY_PICTURES);
                    if (!picturesDir.exists()) {
                        boolean created = picturesDir.mkdirs();
                        if (!created && !picturesDir.exists()) {
                            logDebug(TAG, true, "Failed to create directory: "
                                    + picturesDir.getAbsolutePath());
                            return;
                        }
                    }
                    //String fileName = "ScreenCap_" + System.currentTimeMillis() + ".png";
                    SimpleDateFormat sdf = new SimpleDateFormat("HHmmss", Locale.getDefault());
                    String timestamp = sdf.format(new Date());
                    String fileName = "ScreenCap_" + timestamp + ".png";
                    File screenshotFile = new File(picturesDir, fileName);
                    String filePath = screenshotFile.getAbsolutePath();

                    Process process = Runtime.getRuntime().exec("screencap -p " + filePath);
                    int exitCode = process.waitFor();

                    if (exitCode == 0) {
                        mHandler.post(() -> Toast.makeText(mContext, "Screenshot saved to:\n " + filePath, Toast.LENGTH_LONG).show());
                    } else {
                        logDebug(TAG, true, "Screenshot failed. Exit code: " + exitCode);
                    }
                } catch (Exception e) {
                    logDebug(TAG, true, "Failed to take screenshot: " + e);
                }
            });
        }, SCREEN_CAP_DELAY_MS);
    }

    public void setHdmiTxDebugCmd(String nodeValue, boolean enabled) {
        Function<Boolean, String> func = mNodeSuffixMap.get(nodeValue);
        String hdmiTxNodeValue = (func != null)
                ? nodeValue + func.apply(enabled)
                : nodeValue;

        logDebug(TAG, true, "nodeValue: " + hdmiTxNodeValue);
        mSystemControlManager.writeSysFs(HDMI_TX_ENCP_BIST_CAP_PATH, hdmiTxNodeValue);
        showToast("echo " + hdmiTxNodeValue + " > " + HDMI_TX_ENCP_BIST_CAP_PATH);

    }

    private void showToast(String text) {
        mHandler.post(() -> Toast.makeText(mContext, text, Toast.LENGTH_LONG).show());
    }

}