package com.droidlogic.tv.settings.sliceprovider;

import android.net.Uri;
import android.util.Log;
import androidx.slice.Slice;
import androidx.slice.SliceProvider;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder;
import com.android.tv.twopanelsettings.slices.builders.PreferenceSliceBuilder.RowBuilder;
import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.sliceprovider.manager.GeneralContentManager;
import com.droidlogic.tv.settings.sliceprovider.utils.MediaSliceUtil;
import com.droidlogic.app.SystemControlManager;
import com.droidlogic.app.DroidLogicUtils;

public class GeneralContentSliceProvider extends SliceProvider {
    private static final String TAG = GeneralContentSliceProvider.class.getSimpleName();
    private static final boolean DEBUG = true;
    private GeneralContentManager mGeneralContentManager;
    private SystemControlManager mSystemControlManager;

    @Override
    public boolean onCreateSliceProvider() {
        mSystemControlManager = SystemControlManager.getInstance();
        return true;
    }

    @Override
    public Slice onBindSlice(final Uri sliceUri) {
        Log.d(TAG, "onBindSlice: " + sliceUri);
        switch (MediaSliceUtil.getFirstSegment(sliceUri)) {
            case MediaSliceConstants.SOFTWARE_VERSION_PATH:
                return createSoftwareVersionSlice(sliceUri);
            case MediaSliceConstants.TV_LIFE_TIME_PATH:
                return createTvLifeTimeSlice(sliceUri);
            case MediaSliceConstants.GENERAL_INFO_PATH:
                // fill in Netfilx Esn into general info purposely
                return createNetFlixEsnSlice(sliceUri);
            default:
                return null;
        }
    }

    @Override
    public void shutdown() {
        GeneralContentManager.shutdown(getContext());
        mGeneralContentManager = null;
        super.shutdown();
    }

    private Slice createSoftwareVersionSlice(Uri sliceUri) {
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(getContext(), sliceUri);
        String buildDate = mSystemControlManager.getPropertyString("ro.build.date", " ");
        psb.setEmbeddedPreference(
                new RowBuilder()
                        .setTitle(getContext().getString(R.string.software_version_title))
                        .setSubtitle(buildDate));
        return psb.build();
    }

    private Slice createTvLifeTimeSlice(Uri sliceUri) {
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(getContext(), sliceUri);

        if (!GeneralContentManager.isInit()) {
            mGeneralContentManager = GeneralContentManager.getGeneralContentManager(getContext());
        }

        String tvLifeTime = mGeneralContentManager.getBootUptimeString();
        Log.d(TAG, "createTvLifeTimeSlice: " + tvLifeTime);
        psb.setEmbeddedPreference(
                new RowBuilder()
                        .setTitle(getContext().getString(R.string.tv_life_time_title))
                        .setSubtitle(tvLifeTime));
        return psb.build();
    }

    private Slice createNetFlixEsnSlice(Uri sliceUri) {
        final PreferenceSliceBuilder psb = new PreferenceSliceBuilder(getContext(), sliceUri);

        if (!getContext().getPackageManager().hasSystemFeature("droidlogic.software.netflix"))
            return null;

        if (!GeneralContentManager.isInit()) {
            mGeneralContentManager = GeneralContentManager.getGeneralContentManager(getContext());
        }

        if (mGeneralContentManager.getNetflixEsn() == null) {
            mGeneralContentManager.refresh();
            return null;
        }
        String hailstromString = (DroidLogicUtils.isTv())
                ? mSystemControlManager.getPropertyString("ro.product.brand", " ")
                        + "-"
                        + mSystemControlManager.getPropertyString("ro.product.model", " ")
                        + "-"
                        + mSystemControlManager.getPropertyString("ro.vendor.nrdp.validation", " ")
                : (getContext().getString(R.string.hailstorm_ver) + ": "
                        + mSystemControlManager.getPropertyString("ro.vendor.hailstorm.version", "no"));
        psb.setEmbeddedPreference(
                new RowBuilder()
                        .setKey("Netflix Information")
                        .setTitle(getContext().getString(R.string.netflix_esn_title))
                        .setSubtitle(mGeneralContentManager.getNetflixEsn() + "\n"
                                + hailstromString));

        // force to refresh Netflix ESN next time
        mGeneralContentManager.setNetflixEsn(null);
        return psb.build();
    }
}
