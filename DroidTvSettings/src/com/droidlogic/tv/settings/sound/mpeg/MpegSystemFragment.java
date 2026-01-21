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

package com.droidlogic.tv.settings.sound.mpeg;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.TwoStatePreference;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

/**
 * @author Amlogic
 */
public class MpegSystemFragment extends SettingsPreferenceFragment implements Preference.OnPreferenceChangeListener {

    private static final String TAG = "MpegSystemFragment";

    private static final String AUDIO_LANGUAGE_KEY = "mpeg_system_audio_language";
    private static final String LABEL_LANGUAGE_KEY = "mpeg_system_label_language";
    private static final String ACCESSIBILITY_MODE_KEY = "mpeg_system_accessibility_mode";
    private static final String TARGET_DEVICE_KEY = "mpeg_system_target_device";
    private static final String DRC_MODE_KEY = "mpeg_system_drc_mode";
    private static final String DRC_BOOST_FACTOR_KEY = "mpeg_system_drc_boost_factor";
    private static final String DRC_ATTENUATION_FACTOR_KEY = "mpeg_system_drc_attenuation_factor";
    private static final String DRC_ALBUM_MODE_KEY = "mpeg_system_drc_album_mode";
    private static final String RESET_KEY = "mpeg_system_reset";

    private ListPreference mAudioLanguagePref;
    private ListPreference mLabelLanguagePref;
    private ListPreference mAccessibilityModePref;
    private ListPreference mTargetDevicePref;
    private ListPreference mDrcModePref;
    private Preference mDrcBoostFactorPref;
    private Preference mDrcAttenuationFactorPref;
    private TwoStatePreference mEnableDrcAlbumModePref;

    private ActivityResultLauncher<Intent> resetLauncher;

    private MpegManager mMpegManager;

    public static MpegSystemFragment newInstance() {
        return new MpegSystemFragment();
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        mMpegManager = new MpegManager(getActivity());

        setPreferencesFromResource(R.xml.mpeg_system_setting, null);
        mAudioLanguagePref = (ListPreference) findPreference(AUDIO_LANGUAGE_KEY);
        mAudioLanguagePref.setOnPreferenceChangeListener(this);
        mAudioLanguagePref.setValue(mMpegManager.getAudioLanguage());

        mLabelLanguagePref = (ListPreference) findPreference(LABEL_LANGUAGE_KEY);
        mLabelLanguagePref.setOnPreferenceChangeListener(this);
        mLabelLanguagePref.setValue(mMpegManager.getLabelLanguage());

        mAccessibilityModePref = (ListPreference) findPreference(ACCESSIBILITY_MODE_KEY);
        mAccessibilityModePref.setOnPreferenceChangeListener(this);
        mAccessibilityModePref.setValue(mMpegManager.getAccessibilityMode());

        mTargetDevicePref = (ListPreference) findPreference(TARGET_DEVICE_KEY);
        mTargetDevicePref.setOnPreferenceChangeListener(this);
        mTargetDevicePref.setValue(mMpegManager.getTargetDevice());

        mDrcModePref = (ListPreference) findPreference(DRC_MODE_KEY);
        mDrcModePref.setOnPreferenceChangeListener(this);
        mDrcModePref.setValue(mMpegManager.getDrcMode());

        mDrcBoostFactorPref = (Preference) findPreference(DRC_BOOST_FACTOR_KEY);
        mDrcBoostFactorPref.setSummary(mMpegManager.getDrcBoostFactor() + "%");
        mDrcBoostFactorPref.setVisible(false);

        mDrcAttenuationFactorPref = (Preference) findPreference(DRC_ATTENUATION_FACTOR_KEY);
        mDrcAttenuationFactorPref.setSummary(mMpegManager.getDrcAttenuationFactor() + "%");
        mDrcAttenuationFactorPref.setVisible(false);

        mEnableDrcAlbumModePref = (TwoStatePreference) findPreference(DRC_ALBUM_MODE_KEY);
        mEnableDrcAlbumModePref.setOnPreferenceChangeListener(this);
        mEnableDrcAlbumModePref.setChecked(mMpegManager.isDrcAlbumModeEnabled());
        mEnableDrcAlbumModePref.setVisible(false);

        resetLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        logDebug(TAG, true, "send system reset");
                        mMpegManager.systemReset();
                    }
                }
        );

    }

    @Override
    public void onResume() {
        super.onResume();
        mAudioLanguagePref.setValue(mMpegManager.getAudioLanguage());
        mLabelLanguagePref.setValue(mMpegManager.getLabelLanguage());
        mAccessibilityModePref.setValue(mMpegManager.getAccessibilityMode());
        mTargetDevicePref.setValue(mMpegManager.getTargetDevice());
        mDrcModePref.setValue(mMpegManager.getDrcMode());
        mDrcBoostFactorPref.setSummary(mMpegManager.getDrcBoostFactor() + "%");
        mDrcAttenuationFactorPref.setSummary(mMpegManager.getDrcAttenuationFactor() + "%");
        mEnableDrcAlbumModePref.setChecked(mMpegManager.isDrcAlbumModeEnabled());
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        switch (preference.getKey()) {
            case RESET_KEY:
                startResetActivity();
                break;
            default:
                break;
        }
        return super.onPreferenceTreeClick(preference);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        logDebug(TAG, true, "[onPreferenceTreeClick] preference = " + preference.getKey());
        logDebug(TAG, true, "newValue = " + newValue);

        if (TextUtils.equals(preference.getKey(), AUDIO_LANGUAGE_KEY)) {
            mMpegManager.setAudioLanguage((String) newValue);
        } else if (TextUtils.equals(preference.getKey(), LABEL_LANGUAGE_KEY)) {
            mMpegManager.setLabelLanguage((String) newValue);
        } else if (TextUtils.equals(preference.getKey(), ACCESSIBILITY_MODE_KEY)) {
            mMpegManager.setAccessibilityMode((String) newValue);
        } else if (TextUtils.equals(preference.getKey(), TARGET_DEVICE_KEY)) {
            mMpegManager.setTargetDevice((String) newValue);
        } else if (TextUtils.equals(preference.getKey(), DRC_MODE_KEY)) {
            mMpegManager.setDrcMode((String) newValue);
        } else if (TextUtils.equals(preference.getKey(), DRC_ALBUM_MODE_KEY)) {
            mMpegManager.setDrcAlbumModeEnabled((boolean) newValue);
        }
        return true;
    }


    private void startResetActivity() {
        Intent intent = new Intent(getContext(), ResetAllActivity.class);
        intent.putExtra("EXTRA_TITLE", getString(R.string.mpeg_reset_system_title));
        intent.putExtra("EXTRA_DESC", getString(R.string.mpeg_reset_system_desc_title));
        resetLauncher.launch(intent);
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

}
