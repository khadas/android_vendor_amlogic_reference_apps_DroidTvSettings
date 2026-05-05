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

package com.droidlogic.tv.settings.display.outputmode.displaymode.display_1;

import android.content.BroadcastReceiver;
import android.content.Context;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import com.droidlogic.tv.settings.R;
import com.droidlogic.app.DolbyVisionSettingManager;
import com.droidlogic.tv.settings.sliceprovider.manager.DisplayCapabilityManager;
import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

public class Display_1_OutputModeFragment extends SettingsPreferenceFragment {
    private static final String TAG = "Display_1_OutputModeFragment";
    private static final String DISPLAY_MODE_1_RESOLUTION_SELECTION = "display_mode_1_resolution_selection";
    private static final String DISPLAY_MODE_1_COLOR_FORMAT_SELECTION = "display_mode_1_color_format_selection";
    private static final String DISPLAY_MODE_1_HDR_POLICY = "display_mode_1_hdr_policy";
    private static final String DISPLAY_MODE_1_HDR_PRIORITY = "display_mode_1_hdr_priority";

    private Preference mDisplayMode_1_ResolutionPref;
    private Preference mDisplayMode_1_ColorFormatPref;
    private Preference mDisplayMode_1_HdrPolicyPref;
    private Preference mDisplayMode_1_HdrPriorityPref;

    private DisplayCapabilityManager mDisplayCapabilityManager;
    private DolbyVisionSettingManager mDolbyVisionSettingManager;

    public static Display_1_OutputModeFragment newInstance() {
        return new Display_1_OutputModeFragment();
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.display_mode_1, null);
        mDolbyVisionSettingManager = new DolbyVisionSettingManager((Context) getActivity());
        mDisplayCapabilityManager = DisplayCapabilityManager.getDisplayCapabilityManager(getActivity());

        //socSupportDv: if the chip is G12A/G12B/SM1 and T962E/E2 etc, it will be true
        //platformSupportDv: if the chip support dv and the code contains dovi.ko, it will be true
        boolean isSocSupportDv = mDolbyVisionSettingManager.isSocSupportDolbyVision();
        boolean platformSupportDv = mDolbyVisionSettingManager.isMboxSupportDolbyVision();
        boolean isOnDolbyVisionMode = mDisplayCapabilityManager.isDolbyVisionPreference();
        logDebug(TAG, true, "isSocSupportDv " + isSocSupportDv);
        logDebug(TAG, true, "platformSupportDv " + platformSupportDv);
        logDebug(TAG, true, "isOnDolbyVisionMode  " + isOnDolbyVisionMode);

        mDisplayMode_1_ResolutionPref = (Preference) findPreference(DISPLAY_MODE_1_RESOLUTION_SELECTION);
        mDisplayMode_1_ColorFormatPref = (Preference) findPreference(DISPLAY_MODE_1_COLOR_FORMAT_SELECTION);
        mDisplayMode_1_HdrPolicyPref = (Preference) findPreference(DISPLAY_MODE_1_HDR_POLICY);
        mDisplayMode_1_HdrPriorityPref = (Preference) findPreference(DISPLAY_MODE_1_HDR_PRIORITY);

        mDisplayMode_1_ColorFormatPref.setEnabled(!isOnDolbyVisionMode);
        mDisplayMode_1_HdrPolicyPref.setEnabled(isSocSupportDv);
        mDisplayMode_1_HdrPriorityPref.setEnabled(platformSupportDv);
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        return super.onPreferenceTreeClick(preference);
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }
}
