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

import android.os.Bundle;
import android.os.Handler;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.ListPreference;
import androidx.preference.TwoStatePreference;
import androidx.preference.SwitchPreference;

import android.os.SystemProperties;
import android.provider.Settings;
import android.provider.Settings.SettingNotFoundException;
import android.text.TextUtils;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import com.droidlogic.tv.settings.sliceprovider.manager.DisplayCapabilityManager;
import com.droidlogic.tv.settings.sliceprovider.manager.HdmiOptionsContentManager;
import com.droidlogic.tv.settings.util.DroidUtils;
import com.droidlogic.tv.settings.SettingsConstant;
import com.droidlogic.tv.settings.R;
import com.droidlogic.app.SystemControlManager;
import static com.droidlogic.tv.settings.SettingsConstant.supportedMultiTiming;

public class DisplayFragment extends SettingsPreferenceFragment implements Preference.OnPreferenceChangeListener {

    private static final String TAG = "DisplayFragment";

    private static final String KEY_POSITION           = "position";
    private static final String KEY_OUTPUTMODE         = "outputmode";
    // USE THIS MENU FOR RESOLUTIONS THAT SUPPORT MULTITIMING
    private static final String KEY_DISPLAY_MODE_MULTI_TIMING = "display_mode";
    private static final String KEY_HDR                = "hdr";
    private static final String KEY_SDR                = "sdr";
    private static final String KEY_DOLBY_VISION       = "dolby_vision";
    private static final String KEY_ALLM_MODE          = "allm_mode";
    private static final String KEY_GAME_CONTENT_TYPE  = "game_content_type";
    private static final String DEVICE_DISPLAY_QMS_STATE = "device_display_qms_state";
    private static final String PREF_HDMI_DIAGNOSIS_KEY  = "hdmi_diagnosis_key";
    private static final String HDMI_RX_DIAGNOSIS_KEY  = "hdmi_rx_diagnosis_key";
    private static final String PREF_HDMI_DEBUG_KEY      = "hdmi_debug_key";

    private Preference mDisplayModeMultiTimingPref;
    private SwitchPreference mQmsDisablePref;
    private SwitchPreference mDiagnosisPref;
    private SwitchPreference mHdmiRxDiagnosisPref;
    private ListPreference mAllmPref;
    private SystemControlManager mSystemControlManager;
    private DisplayCapabilityManager mDisplayCapabilityManager;
    private HdmiOptionsContentManager mHdmiOptionsContentManager;

    public static DisplayFragment newInstance() {
        return new DisplayFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        android.util.Log.d(TAG, "onCreatePreferences: DisplayFragment created!!!!");
        mSystemControlManager = SystemControlManager.getInstance();
        mDisplayCapabilityManager = DisplayCapabilityManager.getDisplayCapabilityManager(getActivity());
        mHdmiOptionsContentManager = HdmiOptionsContentManager.getHdmiOptionsContentManager(getActivity());

        setPreferencesFromResource(R.xml.display, null);
        boolean tvFlag = SettingsConstant.needDroidlogicTvFeature(getContext())
        && !mSystemControlManager.getPropertyBoolean("vendor.tv.soc.as.mbox", false)
        && !mSystemControlManager.getPropertyBoolean("ro.vendor.platform.has.bdsuimode", false);
        final Preference outputmodePref = findPreference(KEY_OUTPUTMODE);
        if (SettingsConstant.needGTVFeature(getContext())) {
            outputmodePref.setEnabled(false);
        } else {
            outputmodePref.setEnabled(SettingsConstant.needScreenResolutionFeture(getContext()) && !tvFlag);
        }

        mDisplayModeMultiTimingPref = findPreference(KEY_DISPLAY_MODE_MULTI_TIMING);
        if (!supportedMultiTiming()) {
            getPreferenceScreen().removePreference(mDisplayModeMultiTimingPref);
        }

        final Preference screenPositionPref = findPreference(KEY_POSITION);
        screenPositionPref.setEnabled(!tvFlag);

        final Preference sdrPref = findPreference(KEY_SDR);
        sdrPref.setVisible(false);

        final Preference hdrPref = findPreference(KEY_HDR);
        hdrPref.setVisible(false);

        final Preference dvPref =(Preference) findPreference(KEY_DOLBY_VISION);
        dvPref.setEnabled(mSystemControlManager.getPropertyBoolean("vendor.system.support.dolbyvision", false)
            && tvFlag);

        mAllmPref = (ListPreference) findPreference(KEY_ALLM_MODE);
        mAllmPref.setOnPreferenceChangeListener(this);
        mAllmPref.setEnabled(mSystemControlManager.getPropertyBoolean("ro.vendor.debug.allm", false));

        mAllmPref = (ListPreference) findPreference(KEY_GAME_CONTENT_TYPE);
        mAllmPref.setOnPreferenceChangeListener(this);
        mAllmPref.setEnabled(mSystemControlManager.getPropertyBoolean("ro.vendor.debug.allm", false));
        mQmsDisablePref = findPreference(DEVICE_DISPLAY_QMS_STATE);
        mQmsDisablePref.setOnPreferenceChangeListener(this);
        mQmsDisablePref.setChecked(mDisplayCapabilityManager.getQmsState());
        mQmsDisablePref.setEnabled(mDisplayCapabilityManager.isShowQmsSwitch());

        mDiagnosisPref = findPreference(PREF_HDMI_DIAGNOSIS_KEY);
        mDiagnosisPref.setOnPreferenceChangeListener(this);
        mDiagnosisPref.setChecked(mHdmiOptionsContentManager.getHdmiDiagnosisEnabled());
        mDiagnosisPref.setEnabled(SettingsConstant.isDevelopmentSettingsEnabled(getContext()));

        mHdmiRxDiagnosisPref = findPreference(HDMI_RX_DIAGNOSIS_KEY);
        mHdmiRxDiagnosisPref.setOnPreferenceChangeListener(this);
        mHdmiRxDiagnosisPref.setChecked(mHdmiOptionsContentManager.getHdmiRxDiagnosisEnabled());
        mHdmiRxDiagnosisPref.setEnabled(SettingsConstant.isDevelopmentSettingsEnabled(getContext()));

        final Preference PREF_HDMI_DEBUG = findPreference(PREF_HDMI_DEBUG_KEY);
        PREF_HDMI_DEBUG.setVisible(SettingsConstant.isDevelopmentSettingsEnabled(getContext()));
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (TextUtils.equals(preference.getKey(), KEY_ALLM_MODE)) {
            int allmmode = Integer.parseInt((String)newValue);
            if (allmmode == 0) {
                /* set allmmode to 0 is not really disable the allm mode
                   the VSIF still contain the allm mode info (0), and it still
                   will conflict with Dolby Vision.
                   so amlogic add a new value -1 to readily disable disable allm
                   mode, not only driver info, but also VSIF info
                */
                allmmode = -1;
            }
            mSystemControlManager.setALLMMode(allmmode);
        } else if (TextUtils.equals(preference.getKey(), KEY_GAME_CONTENT_TYPE)) {
            mSystemControlManager.sendHDMIContentType(Integer.parseInt((String)newValue));
        } else if (TextUtils.equals(preference.getKey(), DEVICE_DISPLAY_QMS_STATE)) {
            mDisplayCapabilityManager.setQmsState((boolean) newValue);
        } else if (TextUtils.equals(preference.getKey(), PREF_HDMI_DIAGNOSIS_KEY)) {
            mHdmiOptionsContentManager.setHdmiDiagnosisEnabled((boolean) newValue);
        } else if (TextUtils.equals(preference.getKey(), HDMI_RX_DIAGNOSIS_KEY)) {
            mHdmiOptionsContentManager.setHdmiRxDiagnosisEnabled((boolean) newValue);
        }
        return true;
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

}
