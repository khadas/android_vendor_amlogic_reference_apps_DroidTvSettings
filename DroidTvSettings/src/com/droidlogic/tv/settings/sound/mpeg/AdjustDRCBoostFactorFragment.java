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

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;
import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import com.droidlogic.tv.settings.pqsettings.PQSettingsManager;

import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

public class AdjustDRCBoostFactorFragment extends SettingsPreferenceFragment implements OnSeekBarChangeListener {

    private static final String TAG = "AdjustDRCBoostFactorFragment";

    private SeekBar seekbarDrcBoostFactor;
    private TextView textDrcBoostFactor;
    private MpegManager mMpegManager;
    private static final int STEP = 4;

    public static AdjustDRCBoostFactorFragment newInstance() {
        return new AdjustDRCBoostFactorFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.xml.mpeg_drc_seekbar, container, false);
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        initSeekBar(view);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {

    }

    private void initSeekBar(View view) {
        if (mMpegManager == null) {
            mMpegManager = new MpegManager(getActivity());
        }

        TextView title = (TextView) view.findViewById(R.id.mpeg_drc_seekbar_title_id);
        title.setText(R.string.mpeg_system_drc_boost_factor_title);

        textDrcBoostFactor = (TextView) view.findViewById(R.id.text_mpeg_drc_factor_value_id);
        seekbarDrcBoostFactor = (SeekBar) view.findViewById(R.id.seekbar_mpeg_drc_factor);

        seekbarDrcBoostFactor.setMax(100);
        seekbarDrcBoostFactor.setMin(0);

        int status = mMpegManager.getDrcBoostFactor();
        int alignedProgress = (status / STEP) * STEP;
        seekbarDrcBoostFactor.setProgress(alignedProgress);
        seekbarDrcBoostFactor.setOnSeekBarChangeListener(this);
        setShow(R.id.seekbar_mpeg_drc_factor, status);
        seekbarDrcBoostFactor.requestFocus();
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        logDebug(TAG, true, "[onProgressChanged] progress = " + progress);
        switch (seekBar.getId()) {
            case R.id.seekbar_mpeg_drc_factor: {
                int adjustedProgress = (progress / STEP) * STEP;
                logDebug(TAG, true, "adjustedProgress = " + adjustedProgress);
                if (adjustedProgress != progress) {
                    seekBar.setProgress(adjustedProgress);
                    return;
                }
                setShow(R.id.seekbar_mpeg_drc_factor, progress);
                mMpegManager.setDrcBoostFactor(progress);
                break;
            }
            default:
                break;
        }
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

    private void setShow(int id, int value) {
        switch (id) {
            case R.id.seekbar_mpeg_drc_factor: {
                textDrcBoostFactor.setText(getShowString(R.string.mpeg_system_seekbar_value_title, value));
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
