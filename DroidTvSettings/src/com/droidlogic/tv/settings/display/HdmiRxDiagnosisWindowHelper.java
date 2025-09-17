/*
 * Copyright (C) 2015 The Android Open Source Project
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

package com.droidlogic.tv.settings.display;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import com.droidlogic.app.SystemControlManager;
import com.droidlogic.tv.settings.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class HdmiRxDiagnosisWindowHelper {
    private static final String TAG = "HdmiDiagnosisWindowHelper";
    private static HdmiRxDiagnosisWindowHelper mInstance;
    private SystemControlManager mSystemControlManager;
    private WindowManager mWindowManager;
    private View mOverlayView;
    private WindowManager.LayoutParams mParams;
    private Handler mHandler;
    private boolean isShowing;
    private static final String SCENE_FS = "/sys/class/hdmirx/hdmirx0/rx_diagnostic_info";

    private TextView mHdmiBasicInfoPref, mHdmiVideoInfoPref, mHdmiAudioInfoPref;
    private TextView mPhyInfoPref, mHdcpInfoPref,mSCDCInfoPref;
    private TextView mAVIInfoframePref, mVSIFInfoframePref, mEMPInfoframePref, mSPDInfoframePref;

    private static final Map<String, Integer> HDMI_RX_DIAGNOSIS_VIEW_MAP;

    static {
        Map<String, Integer> map = new HashMap<>();
        map.put("hdmi basic info", R.id.hdmi_basic_info_text_id);
        map.put("hdmi video info", R.id.hdmi_video_info_text_id);
        map.put("hdmi audio info", R.id.hdmi_audio_info_text_id);
        map.put("phy info", R.id.phy_info_text_id);
        map.put("hdcp info", R.id.hdcp_info_text_id);
        map.put("scdc info", R.id.scdc_info_text_id);
        map.put("avi info-frame", R.id.avi_infoframe_text_id);
        map.put("vsif info-frame", R.id.vsif_infoframe_text_id);
        map.put("emp info-frame", R.id.emp_infoframe_text_id);
        map.put("spd info-frame", R.id.spd_infoframe_text_id);
        HDMI_RX_DIAGNOSIS_VIEW_MAP = Collections.unmodifiableMap(map);
    }

    public synchronized static HdmiRxDiagnosisWindowHelper getInstance() {
        if (mInstance == null) {
            mInstance = new HdmiRxDiagnosisWindowHelper();
        }
        return mInstance;
    }

    private HdmiRxDiagnosisWindowHelper() {
        if (mHandler == null) {
            mHandler = new Handler(Looper.getMainLooper());
        }
        mSystemControlManager = SystemControlManager.getInstance();
    }

    public void createWindow(Context context) {
        mWindowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        LayoutInflater inflater = LayoutInflater.from(context);
        mOverlayView = inflater.inflate(R.layout.hdmi_rx_scene_layout, null);

        // Configure the window parameters
        mParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                        WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT
        );

        mParams.gravity = Gravity.TOP | Gravity.START;
        mParams.x = 10;
        mParams.y = 10;

        isShowing = false;
    }

    public void updateData() {
        Map<String, String> infoMap = readDiagnosisData();
        if (mOverlayView == null || infoMap == null) {
            Log.d(TAG, "mOverlayView is null");
            return;
        }

        for (Map.Entry<String, Integer> entry : HDMI_RX_DIAGNOSIS_VIEW_MAP.entrySet()) {
            String key = entry.getKey().toLowerCase();
            TextView textView = mOverlayView.findViewById(entry.getValue());
            String value = infoMap.getOrDefault(key, "N/A");
            textView.setText(value);
        }
    }

    private Map<String, String> readDiagnosisData() {
        Map<String, String> map = new HashMap<>();
        String line = mSystemControlManager.readSysFs(SCENE_FS);
        if (line != null) {
            String[] entries = line.split(";");
            for (String entry : entries) {
                if (entry.contains(":")) {
                    String[] kv = entry.split(":", 2);
                    if (kv.length == 2) {
                        String key = kv[0].trim().toLowerCase();
                        String value = kv[1].trim();
                        map.put(key, value);
                    }
                }
            }
        }
        return map;
    }

    public void showWindow() {
        if (!isShowing) {
            mWindowManager.addView(mOverlayView, mParams);
            isShowing = true;
        }
    }

    public void destroyWindow() {
        if (mWindowManager != null && mOverlayView != null && isShowing) {
            try {
                if (mOverlayView.getWindowToken() != null) {
                    mWindowManager.removeView(mOverlayView);
                }
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            } finally {
                mOverlayView = null;
                isShowing = false;
            }
        }
    }
}
