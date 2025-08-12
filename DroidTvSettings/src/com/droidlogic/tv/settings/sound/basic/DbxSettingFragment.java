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

package com.droidlogic.tv.settings.soundeffect;

import android.os.Bundle;
import android.os.Handler;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import android.util.Log;
import android.text.TextUtils;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.view.KeyEvent;
import android.widget.LinearLayout;
import android.widget.Switch;
import androidx.appcompat.app.AppCompatActivity;

import com.droidlogic.tv.settings.TvSettingsActivity;
import com.droidlogic.tv.settings.R;
import com.droidlogic.app.DroidAudioEffect;

public class DbxSettingFragment extends SettingsPreferenceFragment {
    private String[] soundModes = {"Standard", "Music", "Movie", "Speech", "Night", "Sports", "Concert", "User", "Movie2", "Movie3", "OFF"};
    private String[] totalVolumes = {"Normal", "Night", "OFF"};
    private String[] totalSurrounds = {"Wide", "Full", "OFF"};
    private int currentSoundModeIndex = 0;
    private int currentTotalVolumeIndex = 0;
    private int currentTotalSurroundIndex = 0;
    private int tmpModeIndex = 0;
    private int tmpVolumeIndex = 0;
    private int tmpSurroundIndex = 0;

    private LinearLayout llSonicEnable, llSoundMode, llTotalVolume, llTotalSurround;
    private Switch switchTotalSonic;
    private TextView tvSoundMode;
    private TextView tvTotalVolume;
    private TextView tvTotalSurround;

    private static final String TAG = "DbxSettingFragment";
    private DroidAudioEffect mDroidAudioEffect;

    private static final int SONIC_MODE_STANDARD = 0;
    private static final int SONIC_MODE_MUSIC    = 1;
    private static final int SONIC_MODE_MOVIE    = 2;
    private static final int SONIC_MODE_SPEECH   = 3;
    private static final int SONIC_MODE_NIGHT    = 4;
    private static final int SONIC_MODE_SPORTS   = 5;
    private static final int SONIC_MODE_CONCERT  = 6;
    private static final int SONIC_MODE_USER     = 7;
    private static final int SONIC_MODE_MOVIE2   = 8;
    private static final int SONIC_MODE_MOVIE3   = 9;
    private static final int SONIC_MODE_OFF      = 10;

    private static final int TOTAL_VOLUME_NORMAL = 0;
    private static final int TOTAL_VOLUME_NIGHT  = 1;
    private static final int TOTAL_VOLUME_OFF    = 2;

    private static final int TOTAL_SURROUND_WIDE = 0;
    private static final int TOTAL_SURROUND_FULL = 1;
    private static final int TOTAL_SURROUND_OFF  = 2;


    private static final int CHANNEL_LR = 0;
    private static final int CHANNEL_SUB = 1;

    public static DbxSettingFragment newInstance() {
        return new DbxSettingFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        if (mDroidAudioEffect == null) {
            mDroidAudioEffect = DroidAudioEffect.getInstance(getActivity());
        }
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView (LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.xml.tv_sound_dbx_setting, container, false);
        return view;
    }

    @Override
    public void onViewCreated (View view, Bundle savedInstanceState) {
        // 初始化控件
        llSonicEnable = view.findViewById(R.id.ll_sonic_enable);
        llSoundMode = view.findViewById(R.id.ll_sound_mode);
        llTotalVolume = view.findViewById(R.id.ll_total_volume);
        llTotalSurround = view.findViewById(R.id.ll_total_surround);

        switchTotalSonic = view.findViewById(R.id.switch_total_sonic);
        tvSoundMode = view.findViewById(R.id.tv_sound_mode);
        tvTotalVolume = view.findViewById(R.id.tv_total_volume);
        tvTotalSurround = view.findViewById(R.id.tv_total_surround);

        boolean enable = mDroidAudioEffect.DBXEffectGetEnable();
        int[] profiles = mDroidAudioEffect.DBXEffectGetProfile();
        currentSoundModeIndex = profiles[0];
        currentTotalVolumeIndex = profiles[1];
        currentTotalSurroundIndex = profiles[2];

        switchTotalSonic.setChecked(enable?true:false);
        tvSoundMode.setText(soundModes[currentSoundModeIndex]);
        tvTotalVolume.setText(totalVolumes[currentTotalVolumeIndex]);
        tvTotalSurround.setText(totalSurrounds[currentTotalSurroundIndex]);

        setFocusChangeListener(llSonicEnable);
        setFocusChangeListener(llSoundMode);
        setFocusChangeListener(llTotalVolume);
        setFocusChangeListener(llTotalSurround);

        llSonicEnable.requestFocus();

        setupKeyListeners();

        tmpModeIndex = currentSoundModeIndex;
        tmpVolumeIndex = currentTotalVolumeIndex;
        tmpSurroundIndex = currentTotalSurroundIndex;

        int visibility = enable ? View.VISIBLE : View.GONE;
        llSoundMode.setVisibility(visibility);
        llTotalVolume.setVisibility(visibility);
        llTotalSurround.setVisibility(visibility);
        if (visibility == View.GONE) {
            llSoundMode.clearFocus();
            llTotalVolume.clearFocus();
            llTotalSurround.clearFocus();
        }

        Log.d(TAG, "[polo] DbxSettingFragment onViewCreated");
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

    private void setShow(int id, int value) {
    }

    private void setFocusChangeListener(View view) {
    }

    private void setupKeyListeners() {
        View.OnKeyListener keyListener = (v, keyCode, event) -> {
            if (event.getAction() != KeyEvent.ACTION_DOWN) {
                return false;
            }

            switch (keyCode) {
                case KeyEvent.KEYCODE_DPAD_LEFT:
                    handleLeftKey(v);
                    return true;
                case KeyEvent.KEYCODE_DPAD_RIGHT:
                    handleRightKey(v);
                    return true;
                case KeyEvent.KEYCODE_DPAD_UP:
                    handleUpKey(v);
                    return true;
                case KeyEvent.KEYCODE_DPAD_DOWN:
                    handleDownKey(v);
                    return true;
                case KeyEvent.KEYCODE_DPAD_CENTER:
                    handleCenterKey(v);
                    return true;
                default:
                    return false;
            }
        };

        llSonicEnable.setOnKeyListener(keyListener);
        llSoundMode.setOnKeyListener(keyListener);
        llTotalVolume.setOnKeyListener(keyListener);
        llTotalSurround.setOnKeyListener(keyListener);
    }

    private void handleLeftKey(View view) {
        if (view == llSoundMode) {
            tmpModeIndex = (tmpModeIndex + soundModes.length -1) % soundModes.length;
            tvSoundMode.setText(soundModes[tmpModeIndex]);
        } else if (view == llTotalVolume) {
            tmpVolumeIndex = (tmpVolumeIndex + totalVolumes.length -1) % totalVolumes.length;
            tvTotalVolume.setText(totalVolumes[tmpVolumeIndex]);
        } else if (view == llTotalSurround) {
            tmpSurroundIndex = (tmpSurroundIndex + totalSurrounds.length -1) % totalSurrounds.length;
            tvTotalSurround.setText(totalSurrounds[tmpSurroundIndex]);
        }
    }

    private void handleRightKey(View view) {
        if (view == llSoundMode) {
            tmpModeIndex = (tmpModeIndex + 1) % soundModes.length;
            tvSoundMode.setText(soundModes[tmpModeIndex]);
        } else if (view == llTotalVolume) {
            tmpVolumeIndex = (tmpVolumeIndex + 1) % totalVolumes.length;
            tvTotalVolume.setText(totalVolumes[tmpVolumeIndex]);
        } else if (view == llTotalSurround) {
            tmpSurroundIndex = (tmpSurroundIndex + 1) % totalSurrounds.length;
            tvTotalSurround.setText(totalSurrounds[tmpSurroundIndex]);
        }
    }

    private void handleUpKey(View view) {
        if (view == llSonicEnable) {
            llTotalSurround.requestFocus();
        } else if (view == llTotalSurround) {
            llTotalVolume.requestFocus();
        } else if (view == llTotalVolume) {
            llSoundMode.requestFocus();
        } else if (view == llSoundMode) {
            llSonicEnable.requestFocus();
        }
    }

    private void handleDownKey(View view) {
        if (view == llSonicEnable) {
            llSoundMode.requestFocus();
        } else if (view == llSoundMode) {
            llTotalVolume.requestFocus();
        } else if (view == llTotalVolume) {
            llTotalSurround.requestFocus();
        } else if (view == llTotalSurround) {
            llSonicEnable.requestFocus();
        }
    }

    private void handleCenterKey(View view) {
        if (view == llSoundMode) {
            currentSoundModeIndex = tmpModeIndex;
        } else if (view == llSonicEnable) {
            boolean checked = !switchTotalSonic.isChecked();
            int visibility = checked ? View.VISIBLE : View.GONE;
            switchTotalSonic.setChecked(checked);
            mDroidAudioEffect.DBXEffectSetEnable(checked);
            tmpModeIndex = currentSoundModeIndex;
            tmpVolumeIndex = currentTotalVolumeIndex;
            tmpSurroundIndex = currentTotalSurroundIndex;
            tvSoundMode.setText(soundModes[tmpModeIndex]);
            tvTotalVolume.setText(totalVolumes[tmpVolumeIndex]);
            tvTotalSurround.setText(totalSurrounds[tmpSurroundIndex]);

            llSoundMode.setVisibility(visibility);
            llTotalVolume.setVisibility(visibility);
            llTotalSurround.setVisibility(visibility);
            if (visibility == View.GONE) {
                llSoundMode.clearFocus();
                llTotalVolume.clearFocus();
                llTotalSurround.clearFocus();
            } else {
                mDroidAudioEffect.DBXEffectSetProfile(currentSoundModeIndex, currentTotalVolumeIndex, currentTotalSurroundIndex);
            }
        } else if (view == llTotalVolume) {
            currentTotalVolumeIndex = tmpVolumeIndex;
        } else if (view == llTotalSurround) {
            currentTotalSurroundIndex = tmpSurroundIndex;
        }
        if (view == llSoundMode || view == llTotalVolume || view == llTotalSurround) {
            mDroidAudioEffect.DBXEffectSetProfile(currentSoundModeIndex, currentTotalVolumeIndex, currentTotalSurroundIndex);
        }
    }
}

