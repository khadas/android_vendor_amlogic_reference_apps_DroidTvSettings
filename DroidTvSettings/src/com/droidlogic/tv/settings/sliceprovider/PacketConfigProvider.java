package com.droidlogic.tv.settings.sliceprovider;

import android.net.Uri;
import android.util.Log;
import androidx.slice.Slice;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder.RowBuilder;
import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.sliceprovider.broadcastreceiver.PacketConfigSliceBroadcastReceiver;
import com.droidlogic.tv.settings.sliceprovider.manager.PacketConfigManager;
import com.droidlogic.tv.settings.sliceprovider.utils.MediaSliceUtil;


import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

public class PacketConfigProvider extends MediaSliceProvider {
    private static final String TAG = PacketConfigProvider.class.getSimpleName();
    private PacketConfigManager mPacketConfigManager;

    @Override
    public boolean onCreateSliceProvider() {
        return true;
    }

    @Override
    public Slice onBindSlice(final Uri sliceUri) {
        logDebug(TAG, true, "onBindSlice: " + sliceUri);
        switch (MediaSliceUtil.getFirstSegment(sliceUri)) {
            case MediaSliceConstants.PACKET_CONFIG_PATH:
                return createPacketConfigSlice(sliceUri);
            case MediaSliceConstants.OVERSCAN_CONFIG_PATH:
                return createOverscanConfigSlice(sliceUri);
            default:
                return null;
        }
    }

    @Override
    public void shutdown() {
        PacketConfigManager.shutdown(getContext());
        mPacketConfigManager = null;
        super.shutdown();
    }

    private Slice createPacketConfigSlice(Uri sliceUri) {
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(getContext(), sliceUri);
        psb.addScreenTitle(
                new RowBuilder()
                        .setTitle(getContext().getString(R.string.packet_config_title)));
        psb.setEmbeddedPreference(
                new RowBuilder()
                        .setTitle(getContext().getString(R.string.packet_config_title)));

        if (!PacketConfigManager.isInit()) {
            mPacketConfigManager = PacketConfigManager.getPacketConfigManager(getContext());
        }
        String currentOverscanConfigValue = mPacketConfigManager.getOverscanConfigValue();
        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.overscan_config_key))
                        .setTitle(getContext().getString(R.string.overscan_config_title))
                        .setSubtitle(getOverscanConfigValueByTitle(currentOverscanConfigValue))
                        .setTargetSliceUri(
                                MediaSliceUtil.generateTargetSliceUri(MediaSliceConstants.OVERSCAN_CONFIG_PATH)));
/*
        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.audio_options_av_sync_key))
                        .setTitle(getContext().getString(R.string.audio_options_av_sync_title))
                        .setPendingIntent(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.SHOW_AUDIO_AV_SYNC_TUNING_WARNING,
                                        AVSyncTuningActivity.class)
                        )
        );*/
        return psb.build();
    }

    private Slice createOverscanConfigSlice(Uri sliceUri) {
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(getContext(), sliceUri);

        String currentOverscanConfigValue = mPacketConfigManager.getOverscanConfigValue();

        psb.addScreenTitle(
                new RowBuilder().setTitle(getContext().getString(R.string.overscan_config_title)));

        android.util.Log.d("123", "createOverscanConfigSlice");

        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.overscan_config_no_data_item_key))
                        .setTitle(getContext().getString(R.string.overscan_config_no_data_item_title))
                        .addRadioButton(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.PACKET_CONFIG_OVERSCAN_CONFIG_ACTION,
                                        PacketConfigSliceBroadcastReceiver.class),
                                PacketConfigManager.OVERSCAN_CONFIG_VALUE_NO_DATA.equals(currentOverscanConfigValue)));

        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.overscan_config_over_scan_item_key))
                        .setTitle(getContext().getString(R.string.overscan_config_over_scan_item_title))
                        .setInfoSummary(getContext().getString(R.string.overscan_config_over_scan_description_title))
                        .addRadioButton(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.PACKET_CONFIG_OVERSCAN_CONFIG_ACTION,
                                        PacketConfigSliceBroadcastReceiver.class),
                                PacketConfigManager.OVERSCAN_CONFIG_VALUE_OVER_SCAN.equals(currentOverscanConfigValue)));

        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.overscan_config_under_scan_item_key))
                        .setTitle(getContext().getString(R.string.overscan_config_under_scan_item_title))
                        .setInfoSummary(getContext().getString(R.string.overscan_config_under_scan_description_title))
                        .addRadioButton(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.PACKET_CONFIG_OVERSCAN_CONFIG_ACTION,
                                        PacketConfigSliceBroadcastReceiver.class),
                                PacketConfigManager.OVERSCAN_CONFIG_VALUE_UNDER_SCAN.equals(currentOverscanConfigValue)));
        return psb.build();
    }

    private String getOverscanConfigValueByTitle(String currentOverscanConfigValue) {
        switch (currentOverscanConfigValue) {
            case PacketConfigManager.OVERSCAN_CONFIG_VALUE_NO_DATA:
                return getContext().getString(R.string.overscan_config_no_data_item_title);
            case PacketConfigManager.OVERSCAN_CONFIG_VALUE_OVER_SCAN:
                return getContext().getString(R.string.overscan_config_over_scan_item_title);
            case PacketConfigManager.OVERSCAN_CONFIG_VALUE_UNDER_SCAN:
                return getContext().getString(R.string.overscan_config_under_scan_item_title);
            default:
                Log.d(TAG, "Invalid currentOverscanConfigValue : " + currentOverscanConfigValue);
                return null;
        }
    }
}