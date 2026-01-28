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

package com.droidlogic.tv.settings.sliceprovider;

import android.net.Uri;
import android.util.Log;
import androidx.slice.Slice;
import androidx.core.graphics.drawable.IconCompat;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder.RowBuilder;
import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.sliceprovider.broadcastreceiver.AutomaticPowerOffSliceBroadcastReceiver;
import com.droidlogic.tv.settings.sliceprovider.manager.AutomaticPowerOffManager;
import com.droidlogic.tv.settings.sliceprovider.utils.MediaSliceUtil;

import java.util.HashMap;
import java.util.LinkedHashMap;

public class AutomaticPowerOffSliceProvider extends MediaSliceProvider {
    private static final String TAG = AutomaticPowerOffSliceProvider.class.getSimpleName();
    private AutomaticPowerOffManager mAutomaticPowerOffManager;

    @Override
    public boolean onCreateSliceProvider() {
        return true;
    }

    @Override
    public Slice onBindSlice(final Uri sliceUri) {
        Log.d(TAG, "onBindSlice: " + sliceUri);
        switch (MediaSliceUtil.getFirstSegment(sliceUri)) {
            case MediaSliceConstants.AUTOMATIC_POWER_OFF_PATH:
                return createAutomaticPowerOffSlice(sliceUri);
            case MediaSliceConstants.NO_OPERATION_STANDBY_PATH:
                return createNoOperationStandbySlice(sliceUri);
            case MediaSliceConstants.SCHEDULED_STANDBY_PATH:
                return createscheduledStandbyslice(sliceUri);
            default:
                return null;
        }
    }

    @Override
    public void shutdown() {
        mAutomaticPowerOffManager.shutdown(getContext());
        mAutomaticPowerOffManager = null;
        super.shutdown();
    }

    private Slice createAutomaticPowerOffSlice(Uri sliceUri) {
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(getContext(), sliceUri);
        psb.addScreenTitle(
                new RowBuilder().setTitle(getContext().getString(R.string.automatic_standby_title)));
        psb.setEmbeddedPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.automatic_standby_title))
                        .setTitle(getContext().getString(R.string.automatic_standby_title))
                        .setIcon(IconCompat.createWithResource(getContext(),
                                R.drawable.ic_settings_energy_saver))
                        .setTargetSliceUri(sliceUri.toString()));
        mAutomaticPowerOffManager = AutomaticPowerOffManager.getAutomaticPowerOffManager(getContext());

        // int noOperationTime =
        // mAutomaticPowerOffManager.getNoOperationStandbyCurrentTime();
        // String no_operation_standby_subtitle = (noOperationTime == 0) ? "Never" :
        // noOperationTime + " hours";

        int scheduledTime = mAutomaticPowerOffManager.getScheduledStandbyCurrentTime();
        String scheduled_standby_subtitle = (scheduledTime == 0) ? getContext().getString(R.string.status_never)
                : getContext().getString(R.string.time_minutes, scheduledTime);

        /*
         * psb.addPreference(
         * new RowBuilder()
         * .setTitle(getContext().getString(R.string.no_operation_standby_title))
         * .setSubtitle(no_operation_standby_subtitle)
         * .setTargetSliceUri(
         * MediaSliceUtil.generateTargetSliceUri(
         * MediaSliceConstants.NO_OPERATION_STANDBY_PATH)));
         */
        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.scheduled_standby_title))
                        .setTitle(getContext().getString(R.string.scheduled_standby_title))
                        .setSubtitle(scheduled_standby_subtitle)
                        .setTargetSliceUri(
                                MediaSliceUtil.generateTargetSliceUri(MediaSliceConstants.SCHEDULED_STANDBY_PATH)));
        return psb.build();
    }

    private Slice createNoOperationStandbySlice(Uri sliceUri) {
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(getContext(), sliceUri);
        psb.addScreenTitle(
                new RowBuilder().setTitle(getContext().getString(R.string.no_operation_standby_title)));

        LinkedHashMap<String, Integer> noOperationStandbyTimeList = mAutomaticPowerOffManager
                .getNoOperationStandbyTimeList();
        int currentTime = mAutomaticPowerOffManager.getNoOperationStandbyCurrentTime();

        Log.d(TAG, "noOperationStandbyModeList: " + noOperationStandbyTimeList);
        Log.d(TAG, "currentMode: " + currentTime);

        for (String modeName : noOperationStandbyTimeList.keySet()) {
            int timeValue = noOperationStandbyTimeList.get(modeName);
            psb.addPreference(
                    new RowBuilder()
                            .setKey(String.valueOf(timeValue))
                            .setTitle(modeName)
                            .addRadioButton(
                                    generatePendingIntent(
                                            getContext(),
                                            MediaSliceConstants.ACTION_NO_OPERATION_STANDBY,
                                            AutomaticPowerOffSliceBroadcastReceiver.class),
                                    timeValue == currentTime));
        }

        return psb.build();
    }

    private Slice createscheduledStandbyslice(Uri sliceUri) {
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(getContext(), sliceUri);
        psb.addScreenTitle(
                new RowBuilder().setTitle(
                        getContext().getString(R.string.scheduled_standby_screen_title)));
        if (!AutomaticPowerOffManager.isInit()) {
            mAutomaticPowerOffManager = AutomaticPowerOffManager.getAutomaticPowerOffManager(getContext());
        }
        LinkedHashMap<String, Integer> scheduledStandbyList = mAutomaticPowerOffManager
                .getScheduledStandbyTimeList();
        int currentTime = mAutomaticPowerOffManager.getScheduledStandbyCurrentTime();

        Log.d(TAG, "scheduledStandbyList: " + scheduledStandbyList);
        Log.d(TAG, "currentTime: " + currentTime);

        for (String modeName : scheduledStandbyList.keySet()) {
            int timeValue = scheduledStandbyList.get(modeName);
            psb.addPreference(
                    new RowBuilder()
                            .setKey(String.valueOf(timeValue))
                            .setTitle(modeName)
                            .setInfoSummary(getContext().getString(
                                    R.string.scheduled_standby_info_summary))
                            .addRadioButton(
                                    generatePendingIntent(
                                            getContext(),
                                            MediaSliceConstants.ACTION_SCHEDULED_STANDBY,
                                            AutomaticPowerOffSliceBroadcastReceiver.class),
                                    timeValue == currentTime));
        }

        return psb.build();
    }

}