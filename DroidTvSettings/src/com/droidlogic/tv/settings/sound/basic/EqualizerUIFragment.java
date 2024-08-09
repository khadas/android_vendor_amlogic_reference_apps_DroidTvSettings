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

 import com.droidlogic.tv.settings.TvSettingsActivity;
 import com.droidlogic.tv.settings.R;
 import com.droidlogic.app.AudioEffectManager;

 public class EqualizerUIFragment extends SettingsPreferenceFragment implements SeekBar.OnSeekBarChangeListener {
     private static final String TAG = "EqualizerUIFragment";

     private boolean mIsAudioEqSeekBarInit = false;
     private SeekBar mBand1Seekbar;
     private TextView mBand1Text;
     private SeekBar mBand2Seekbar;
     private TextView mBand2Text;
     private SeekBar mBand3Seekbar;
     private TextView mBand3Text;
     private SeekBar mBand4Seekbar;
     private TextView mBand4Text;
     private SeekBar mBand5Seekbar;
     private TextView mBand5Text;
     private SeekBar mBand6Seekbar;
     private TextView mBand6Text;
     private SeekBar mBand7Seekbar;
     private TextView mBand7Text;
     private SeekBar mBand8Seekbar;
     private TextView mBand8Text;
     private SeekBar mBand9Seekbar;
     private TextView mBand9Text;

     private AudioEffectManager mAudioEffectManager;

     public static EqualizerUIFragment newInstance() {
         return new EqualizerUIFragment();
     }

     @Override
     public void onCreate(Bundle savedInstanceState) {
         if (mAudioEffectManager == null) {
             mAudioEffectManager = ((TvSettingsActivity)getActivity()).getAudioEffectManager();
         }
         super.onCreate(savedInstanceState);
     }

     @Override
     public View onCreateView (LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
         View view = inflater.inflate(R.xml.tv_sound_effect_ui, container, false);
         return view;
     }

     @Override
     public void onViewCreated (View view, Bundle savedInstanceState) {
         initSeekBar(view);
     }

     @Override
     public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {

     }

     @Override
     public int getMetricsCategory() {
         return 0;
     }

     private void initSeekBar(View view) {
        int status = -1;
        boolean hasfocused = false;
        int hpeq_band_num = mAudioEffectManager.getHpeqBandNum(AudioEffectManager.DEBUG_HPEQ_BAND_NUM_UI);

        int value = -1;
        int unMapVal = 0;
        mBand1Seekbar = (SeekBar) view.findViewById(R.id.seekbar_tv_audio_effect_band1);
        mBand1Text = (TextView) view.findViewById(R.id.text_tv_audio_effect_band1);
        value = mAudioEffectManager.getUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND1);
        unMapVal = unMappingLine(value, true);
        mBand1Seekbar.setOnSeekBarChangeListener(this);
        mBand1Seekbar.setProgress(unMapVal);
        setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND1, unMapVal);
        mBand1Seekbar.requestFocus();

        mBand2Seekbar = (SeekBar) view.findViewById(R.id.seekbar_tv_audio_effect_band2);
        mBand2Text = (TextView) view.findViewById(R.id.text_tv_audio_effect_band2);
        value = mAudioEffectManager.getUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND2);
        unMapVal = unMappingLine(value, true);
        mBand2Seekbar.setOnSeekBarChangeListener(this);
        mBand2Seekbar.setProgress(unMappingLine(unMapVal, true));
        setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND2, unMapVal);

        mBand3Seekbar = (SeekBar) view.findViewById(R.id.seekbar_tv_audio_effect_band3);
        mBand3Text = (TextView) view.findViewById(R.id.text_tv_audio_effect_band3);
        value = mAudioEffectManager.getUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND3);
        unMapVal = unMappingLine(value, true);
        mBand3Seekbar.setOnSeekBarChangeListener(this);
        mBand3Seekbar.setProgress(unMapVal);
        setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND3, unMapVal);

        mBand4Seekbar = (SeekBar) view.findViewById(R.id.seekbar_tv_audio_effect_band4);
        mBand4Text = (TextView) view.findViewById(R.id.text_tv_audio_effect_band4);
        value = mAudioEffectManager.getUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND4);
        unMapVal = unMappingLine(value, true);
        mBand4Seekbar.setOnSeekBarChangeListener(this);
        mBand4Seekbar.setProgress(unMapVal);
        setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND4, unMapVal);

        mBand5Seekbar = (SeekBar) view.findViewById(R.id.seekbar_tv_audio_effect_band5);
        mBand5Text = (TextView) view.findViewById(R.id.text_tv_audio_effect_band5);
        value = mAudioEffectManager.getUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND5);
        unMapVal = unMappingLine(value, true);
        mBand5Seekbar.setOnSeekBarChangeListener(this);
        mBand5Seekbar.setProgress(unMapVal);
        setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND5, unMapVal);

        mBand6Seekbar = (SeekBar) view.findViewById(R.id.seekbar_tv_audio_effect_band6);
        mBand6Text = (TextView) view.findViewById(R.id.text_tv_audio_effect_band6);
        value = mAudioEffectManager.getUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND6);
        unMapVal = unMappingLine(value, true);
        mBand6Seekbar.setOnSeekBarChangeListener(this);
        mBand6Seekbar.setProgress(unMapVal);
        setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND6, unMapVal);

        mBand7Seekbar = (SeekBar) view.findViewById(R.id.seekbar_tv_audio_effect_band7);
        mBand7Text = (TextView) view.findViewById(R.id.text_tv_audio_effect_band7);
        value = mAudioEffectManager.getUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND7);
        unMapVal = unMappingLine(value, true);
        mBand7Seekbar.setOnSeekBarChangeListener(this);
        mBand7Seekbar.setProgress(unMapVal);
        setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND7, unMapVal);

        mBand8Seekbar = (SeekBar) view.findViewById(R.id.seekbar_tv_audio_effect_band8);
        mBand8Text = (TextView) view.findViewById(R.id.text_tv_audio_effect_band8);
        value = mAudioEffectManager.getUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND8);
        unMapVal = unMappingLine(value, true);
        mBand8Seekbar.setOnSeekBarChangeListener(this);
        mBand8Seekbar.setProgress(unMappingLine(value, true));
        setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND8, unMapVal);

        mBand9Seekbar = (SeekBar) view.findViewById(R.id.seekbar_tv_audio_effect_band9);
        mBand9Text = (TextView) view.findViewById(R.id.text_tv_audio_effect_band9);
        value = mAudioEffectManager.getUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND9);
        unMapVal = unMappingLine(value, true);
        mBand9Seekbar.setOnSeekBarChangeListener(this);
        mBand9Seekbar.setProgress(unMapVal);
        setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND9, unMapVal);

        if (hpeq_band_num == 5 || hpeq_band_num == 7) {
            mBand8Seekbar.setVisibility(View.GONE);
            mBand8Text.setVisibility(View.GONE);
            mBand9Seekbar.setVisibility(View.GONE);
            mBand9Text.setVisibility(View.GONE);
        }

        if (hpeq_band_num == 5) {
            mBand6Seekbar.setVisibility(View.GONE);
            mBand6Text.setVisibility(View.GONE);
            mBand7Seekbar.setVisibility(View.GONE);
            mBand7Text.setVisibility(View.GONE);
        }

        mIsAudioEqSeekBarInit = true;
     }


     @Override
     public void onStopTrackingTouch(SeekBar seekBar) {

     }

     @Override
     public void onStartTrackingTouch(SeekBar seekBar) {

     }

     @Override
     public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
         if (!mIsAudioEqSeekBarInit) {
             return;
         }
         boolean isNeedRefresh = true;
         int hpeq_band_num = mAudioEffectManager.getHpeqBandNum(AudioEffectManager.DEBUG_HPEQ_BAND_NUM_UI);
         switch (seekBar.getId()) {
             case R.id.seekbar_tv_audio_effect_band1:{
                 setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND1, progress);
                 mAudioEffectManager.setUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND1, MappingLine(progress, true), hpeq_band_num);
                 break;
             }
             case R.id.seekbar_tv_audio_effect_band2:{
                 setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND2, progress);
                 mAudioEffectManager.setUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND2, MappingLine(progress, true), hpeq_band_num);
                 break;
             }
             case R.id.seekbar_tv_audio_effect_band3:{
                 setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND3, progress);
                 mAudioEffectManager.setUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND3, MappingLine(progress, true), hpeq_band_num);
                 break;
             }
             case R.id.seekbar_tv_audio_effect_band4:{
                 setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND4, progress);
                 mAudioEffectManager.setUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND4, MappingLine(progress, true), hpeq_band_num);
                 break;
             }
             case R.id.seekbar_tv_audio_effect_band5:{
                 setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND5, progress);
                 mAudioEffectManager.setUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND5, MappingLine(progress, true), hpeq_band_num);
                 break;
             }

             case R.id.seekbar_tv_audio_effect_band6:{
                 setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND6, progress);
                 mAudioEffectManager.setUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND6, MappingLine(progress, true), hpeq_band_num);
                 break;
             }
             case R.id.seekbar_tv_audio_effect_band7:{
                 setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND7, progress);
                 mAudioEffectManager.setUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND7, MappingLine(progress, true), hpeq_band_num);
                 break;
             }
             case R.id.seekbar_tv_audio_effect_band8:{
                 setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND8, progress);
                 mAudioEffectManager.setUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND8, MappingLine(progress, true), hpeq_band_num);
                 break;
             }
             case R.id.seekbar_tv_audio_effect_band9:{
                 setShow(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND9, progress);
                 mAudioEffectManager.setUserSoundModeParam(AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND9, MappingLine(progress, true), hpeq_band_num);
                 break;
             }

             default:
                isNeedRefresh = false;
                Log.d(TAG, "onProgressChanged unsupported seekbar id:" + seekBar.getId());
                break;
         }

         int soundMode = mAudioEffectManager.getSoundModeStatus();
         if (isNeedRefresh && (soundMode != AudioEffectManager.COMMON_SOUND_MODE_CUSTOM)) {
             mAudioEffectManager.setSoundMode(AudioEffectManager.COMMON_SOUND_MODE_CUSTOM);
             Log.d(TAG, "Change sound mode to CUSTOM! because user adjust Customized UI");
         }
     }

    //convert -10~10 to 0~100 controlled by need or not
    private int unMappingLine(int mapval, boolean need) {
        if (!need) {
            return mapval;
        }

        final int MIN_UI_VAL = -10;
        final int MAX_UI_VAL = 10;
        final int MIN_VAL = 0;
        final int MAX_VAL = 100;
        if (mapval > MAX_UI_VAL || mapval < MIN_UI_VAL) {
            Log.d(TAG, "unMappingLine: map value:" + mapval + " invalid. set default value:" + (MAX_VAL - MIN_VAL) / 2);
            return (MAX_VAL - MIN_VAL) / 2;
        }
        return (mapval - MIN_UI_VAL) * (MAX_VAL - MIN_VAL) / (MAX_UI_VAL - MIN_UI_VAL);
    }

    //convert 0~100 to -10~10 controlled by need or not
    private int MappingLine(int mapval, boolean need) {
        if (!need) {
            return mapval;
        }
        final int MIN_UI_VAL = 0;
        final int MAX_UI_VAL = 100;
        final int MIN_VAL = -10;
        final int MAX_VAL = 10;
        if (MIN_VAL < 0) {
            return (mapval - (MAX_UI_VAL + MIN_UI_VAL) / 2) * (MAX_VAL - MIN_VAL)
                   / (MAX_UI_VAL - MIN_UI_VAL);
        } else {
            return (mapval - MIN_UI_VAL) * (MAX_VAL - MIN_VAL) / (MAX_UI_VAL - MIN_UI_VAL);
        }
    }

     private void setShow(int id, int value) {
        switch (id) {
            case AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND1:{
                mBand1Text.setText(getShowString(R.string.tv_audio_effect_band1, value));
                break;
            }
            case AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND2:{
                mBand2Text.setText(getShowString(R.string.tv_audio_effect_band2, value));
                break;
            }
            case AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND3:{
                mBand3Text.setText(getShowString(R.string.tv_audio_effect_band3, value));
                break;
            }
            case AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND4:{
                mBand4Text.setText(getShowString(R.string.tv_audio_effect_band4, value));
                break;
            }
            case AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND5:{
                mBand5Text.setText(getShowString(R.string.tv_audio_effect_band5, value));
                break;
            }

            case AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND6:{
                mBand6Text.setText(getShowString(R.string.tv_audio_effect_band6, value));
                break;
            }
            case AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND7:{
                mBand7Text.setText(getShowString(R.string.tv_audio_effect_band7, value));
                break;
            }
            case AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND8:{
                mBand8Text.setText(getShowString(R.string.tv_audio_effect_band8, value));
                break;
            }
            case AudioEffectManager.EQ_SOUND_MODE_EFFECT_BAND9:{
                mBand9Text.setText(getShowString(R.string.tv_audio_effect_band9, value));
                break;
            }

            default:
                break;
        }
    }

     private String getShowString(int resid, int value) {
         return getActivity().getResources().getString(resid) + ": " + value + "%";
     }
 }
