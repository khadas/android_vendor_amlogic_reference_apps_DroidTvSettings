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

package com.droidlogic.tv.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import androidx.preference.*;
import androidx.annotation.Keep;

import com.droidlogic.app.SystemControlManager;
import com.droidlogic.tv.settings.R;

import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;
import static com.droidlogic.tv.settings.util.DroidUtils.SHARED_PREFS_NAME_DROID_TV_SETTINGS;

@Keep
public class SettingAdvancedFragment extends SettingsPreferenceFragment
        implements Preference.OnPreferenceChangeListener {
    public static final String TAG = "SettingAdvancedFragment";

    public static final String PREF_KEY_SETUP_ZRAM_DISK_SIZE = "pref_key_setup_zram_disk_size";
    private ListPreference mSetupZramDiskSizePref;

    private SystemControlManager mSystemControlManager;
    private static Long mDefaultZramDiskSize;
    private static int ZRAM_DISKSIZE_256 = 256;
    private static int ZRAM_DISKSIZE_512 = 512;

    private SharedPreferences mDefaultZramDiskSizeSharedPrefs;
    private static final String KEY_DEFAULT_ZRAM_DISK_SIZE = "zram_disk_size_default";

    public static SettingAdvancedFragment newInstance() {
        return new SettingAdvancedFragment();
    }

    private String[] getArrayString(int resid) {
        return getActivity().getResources().getStringArray(resid);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.setting_advanced, null);
        if (mSystemControlManager == null) {
            mSystemControlManager = SystemControlManager.getInstance();
        }
        mDefaultZramDiskSize = mSystemControlManager.getupZramSwap();
        logDebug(TAG, true, "Zram Swap size: " + mDefaultZramDiskSize);

        mDefaultZramDiskSizeSharedPrefs =
                getContext().getSharedPreferences(SHARED_PREFS_NAME_DROID_TV_SETTINGS, Context.MODE_PRIVATE);
        if (!mDefaultZramDiskSizeSharedPrefs.contains(KEY_DEFAULT_ZRAM_DISK_SIZE)) {
            mDefaultZramDiskSizeSharedPrefs.edit()
                    .putString(KEY_DEFAULT_ZRAM_DISK_SIZE, String.valueOf(mDefaultZramDiskSize)).commit();
        } else {
            logDebug(TAG, true, "DEFAULT_ZRAM_DISK_SIZE has been saved");
        }

        mSetupZramDiskSizePref = (ListPreference) findPreference(PREF_KEY_SETUP_ZRAM_DISK_SIZE);
        mSetupZramDiskSizePref.setValueIndex(getupZramSwap());
        mSetupZramDiskSizePref.setOnPreferenceChangeListener(this);
    }

    public int getupZramSwap() {
        Long sizeInMb = mDefaultZramDiskSize / (1024L * 1024L);
        return sizeInMb == ZRAM_DISKSIZE_512 ? 2 :
                sizeInMb == ZRAM_DISKSIZE_256 ? 1 : 0;
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        logDebug(TAG, true,
                "[onPreferenceChange] preference.getKey() = " + preference.getKey()
                + ", newValue = " + newValue);

        if (TextUtils.equals(preference.getKey(), PREF_KEY_SETUP_ZRAM_DISK_SIZE)) {
            int sizeValues = Integer.parseInt((String) newValue);
            if (sizeValues == 0) {
                Long defaultZramDiskSize =
                        Long.parseLong(
                                mDefaultZramDiskSizeSharedPrefs
                                        .getString(KEY_DEFAULT_ZRAM_DISK_SIZE, null)
                        );
                mSystemControlManager.setupZramSwap(defaultZramDiskSize);
            } else {
                mSystemControlManager.setupZramSwap(1024L * 1024L * sizeValues);
            }
        }
        return true;
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        super.onPreferenceTreeClick(preference);
        return false;
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }
}
