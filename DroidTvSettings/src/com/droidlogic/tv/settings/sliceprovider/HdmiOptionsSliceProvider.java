package com.droidlogic.tv.settings.sliceprovider;

import android.net.Uri;
import androidx.slice.Slice;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder.RowBuilder;
import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.SettingsConstant;
import com.droidlogic.tv.settings.sliceprovider.broadcastreceiver.HdmiOptionsSliceBroadcastReceiver;
import com.droidlogic.tv.settings.sliceprovider.manager.DisplayCapabilityManager;
import com.droidlogic.tv.settings.sliceprovider.manager.HdmiOptionsContentManager;
import com.droidlogic.tv.settings.sliceprovider.utils.MediaSliceUtil;

import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

public class HdmiOptionsSliceProvider extends MediaSliceProvider {
    private static final String TAG = HdmiOptionsSliceProvider.class.getSimpleName();

    private static final String KEY_COLOR_FORMAT_CONVERT = "COLOR_FORMAT_CONVERT";
    private static final String KEY_ACTION_QMS_ENABLED = "ACTION_QMS_ENABLED";
    private static final String KEY_ACTION_HDMI_DIAGNOSIS = "KEY_ACTION_HDMI_DIAGNOSIS";

    private DisplayCapabilityManager mDisplayCapabilityManager;
    private HdmiOptionsContentManager mHdmiOptionsContentManager;

    @Override
    public boolean onCreateSliceProvider() {
        return true;
    }

    @Override
    public Slice onBindSlice(final Uri sliceUri) {
        logDebug(TAG, true, "onBindSlice: " + sliceUri);
        switch (MediaSliceUtil.getFirstSegment(sliceUri)) {
            case MediaSliceConstants.HDMI_OPTION_PATH:
                return createHdmiOptionsSlice(sliceUri);
            case MediaSliceConstants.HDMI_DEBUG_PATH:
                return createHdmiDebugSlice(sliceUri);
            default:
                return null;
        }
    }

    @Override
    public void shutdown() {
        DisplayCapabilityManager.shutdown();
        mDisplayCapabilityManager = null;
        super.shutdown();
    }

    private Slice createHdmiOptionsSlice(Uri sliceUri) {
        mHdmiOptionsContentManager = HdmiOptionsContentManager.getHdmiOptionsContentManager(getContext());
        mDisplayCapabilityManager = DisplayCapabilityManager.getDisplayCapabilityManager(getContext());

        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(getContext(), sliceUri);
        psb.addScreenTitle(
                new RowBuilder()
                        .setTitle(getContext().getString(R.string.hdmi_options_title)));
        psb.setEmbeddedPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.hdmi_options_title))
                        .setTitle(getContext().getString(R.string.hdmi_options_title))
                        .setTargetSliceUri(sliceUri.toString()));

        if (mDisplayCapabilityManager.isShowColorFormatConverter()) {
            updateColorFormatConvert(psb);
        }

        if (mDisplayCapabilityManager.isShowQmsSwitch()) {
            updateQmsDisable(psb);
        }
        psb.addPreference(
                new RowBuilder()
                        .setKey(getContext().getString(R.string.packet_config_key))
                        .setTitle(getContext().getString(R.string.packet_config_title))
                        .setTargetSliceUri(
                                MediaSliceUtil.generateTargetSliceUri(MediaSliceConstants.PACKET_CONFIG_PATH)));
        if (SettingsConstant.isDevelopmentSettingsEnabled(getContext())) {
            updateHdmiDiagnosisPref(psb);
            psb.addPreference(
                    new RowBuilder()
                            .setKey(getContext().getString(R.string.hdmi_debug_key))
                            .setTitle(getContext().getString(R.string.hdmi_debug_title))
                            .setTargetSliceUri(
                                    MediaSliceUtil.generateTargetSliceUri(MediaSliceConstants.HDMI_DEBUG_PATH)));
        }
        return psb.build();
    }

    private void updateColorFormatConvert(PreferenceSliceBuilder psb) {
        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_COLOR_FORMAT_CONVERT)
                        .setTitle(getContext().getString(R.string.device_allow_color_format_convert_Title))
                        .setInfoSummary(getContext().getString(R.string.device_allow_color_format_convert_description))
                        .addSwitch(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.ACTION_COLOR_FORMAT_CONVERT,
                                        HdmiOptionsSliceBroadcastReceiver.class
                                ),
                                mDisplayCapabilityManager.getColorFormatConverter()
                        )
        );
    }

    private void updateQmsDisable(PreferenceSliceBuilder psb) {
        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_ACTION_QMS_ENABLED)
                        .setTitle(getContext().getString(R.string.display_qms_switch_title))
                        .addSwitch(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.ACTION_QMS_ENABLED,
                                        HdmiOptionsSliceBroadcastReceiver.class
                                ),
                                mDisplayCapabilityManager.getQmsState()
                        )
        );
    }

    private void updateHdmiDiagnosisPref(PreferenceSliceBuilder psb) {
        psb.addPreference(
                new RowBuilder()
                        .setKey(KEY_ACTION_HDMI_DIAGNOSIS)
                        .setTitle(getContext().getString(R.string.hdmi_diagnosis_title))
                        .addSwitch(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.ACTION_HDMI_DIAGNOSIS_ENABLED,
                                        HdmiOptionsSliceBroadcastReceiver.class
                                ),
                                mHdmiOptionsContentManager.getHdmiDiagnosisEnabled()
                        )
        );
    }

    private Slice createHdmiDebugSlice(Uri sliceUri) {
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(getContext(), sliceUri);

        psb.addPreference(
                new RowBuilder()
                        .setKey("hdmi_tx_encp_bist_key")
                        .setTitle(getContext().getString(R.string.hdmi_tx_encp_bist))
                        .setPendingIntent(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.ACTION_HDMI_TX_ENCP_BIST_WARNING,
                                        HdmiOptionsSliceBroadcastReceiver.class)
                        )
        );

        psb.addPreference(
                new RowBuilder()
                        .setKey("screen_cap_key")
                        .setTitle(getContext().getString(R.string.screen_cap))
                        .setPendingIntent(
                                generatePendingIntent(
                                        getContext(),
                                        MediaSliceConstants.ACTION_SCREEN_CAP_WARNING,
                                        HdmiOptionsSliceBroadcastReceiver.class)
                        )
        );
        return psb.build();
    }

}
