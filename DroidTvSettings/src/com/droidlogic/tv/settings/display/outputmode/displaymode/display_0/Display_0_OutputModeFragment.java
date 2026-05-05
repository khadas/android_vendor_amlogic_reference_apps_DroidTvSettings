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

package com.droidlogic.tv.settings.display.outputmode.displaymode.display_0;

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

public class Display_0_OutputModeFragment extends SettingsPreferenceFragment {
    private static final String TAG = "Display_0_OutputModeFragment";
    private static final String DISPLAY_MODE_0_RESOLUTION_SELECTION = "display_mode_0_resolution_selection";
    private static final String DISPLAY_MODE_0_COLOR_FORMAT_SELECTION = "display_mode_0_color_format_selection";
    private static final String DISPLAY_MODE_0_HDR_POLICY = "display_mode_0_hdr_policy";
    private static final String DISPLAY_MODE_0_HDR_PRIORITY = "display_mode_0_hdr_priority";

    private Preference mDisplayMode_0_ResolutionPref;
    private Preference mDisplayMode_0_ColorFormatPref;
    private Preference mDisplayMode_0_HdrPolicyPref;
    private Preference mDisplayMode_0_HdrPriorityPref;

    private DisplayCapabilityManager mDisplayCapabilityManager;
    private DolbyVisionSettingManager mDolbyVisionSettingManager;

    public static Display_0_OutputModeFragment newInstance() {
        return new Display_0_OutputModeFragment();
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.display_mode_0, null);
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

        mDisplayMode_0_ResolutionPref = (Preference) findPreference(DISPLAY_MODE_0_RESOLUTION_SELECTION);
        mDisplayMode_0_ColorFormatPref = (Preference) findPreference(DISPLAY_MODE_0_COLOR_FORMAT_SELECTION);
        mDisplayMode_0_HdrPolicyPref = (Preference) findPreference(DISPLAY_MODE_0_HDR_POLICY);
        mDisplayMode_0_HdrPriorityPref = (Preference) findPreference(DISPLAY_MODE_0_HDR_PRIORITY);

        mDisplayMode_0_ColorFormatPref.setEnabled(!isOnDolbyVisionMode);
        mDisplayMode_0_HdrPolicyPref.setEnabled(isSocSupportDv);
        mDisplayMode_0_HdrPriorityPref.setEnabled(platformSupportDv);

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
