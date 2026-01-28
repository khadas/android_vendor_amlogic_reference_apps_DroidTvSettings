package com.droidlogic.tv.settings.sliceprovider.manager;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.SystemClock;
import android.os.UserHandle;
import com.droidlogic.tv.settings.LifeTimeJobService;
import com.droidlogic.tv.settings.R;

import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;
import com.droidlogic.tv.settings.sliceprovider.broadcastreceiver.NetflixEsnResponseBroadcastReceiver;
import com.droidlogic.tv.settings.sliceprovider.utils.MediaSliceUtil;
import com.droidlogic.app.SystemControlManager;

public class GeneralContentManager {
    private static final String TAG = GeneralContentManager.class.getSimpleName();
    private static final String ACTION_NETFLIX_ESN_RESPONSE = "com.netflix.ninja.intent.action.ESN_RESPONSE";
    private static final String ACTION_NETFLIX_ESN = "com.netflix.ninja.intent.action.ESN";
    private static final String PACKAGE_NETFLIX = "com.netflix.ninja";
    private static final String PERMISSION_NETFLIX_ESN = "com.netflix.ninja.permission.ESN";
    private static final String ENV_TOTAL_BOOT_TIME = "ubootenv.var.total_boot_time";
    private static volatile GeneralContentManager mGeneralContentManager;
    private Context mContext;
    private String mNetflixEsn;
    private NetflixEsnResponseBroadcastReceiver mEsnReceiver = new NetflixEsnResponseBroadcastReceiver();

    public static boolean isInit() {
        return mGeneralContentManager != null;
    }

    public static GeneralContentManager getGeneralContentManager(final Context context) {
        if (mGeneralContentManager == null) {
            synchronized (GeneralContentManager.class) {
                if (mGeneralContentManager == null) {
                    mGeneralContentManager = new GeneralContentManager(context);
                }
            }
        }
        return mGeneralContentManager;
    }

    public static void shutdown(final Context context) {
        if (mGeneralContentManager != null) {
            synchronized (GeneralContentManager.class) {
                if (mGeneralContentManager != null) {
                    mGeneralContentManager.unregisterReceiver();
                    mGeneralContentManager = null;
                }
            }
        }
    }

    private GeneralContentManager(final Context context) {
        mContext = context;
        registerReceiver();
        refresh();
    }

    private void registerReceiver() {
        IntentFilter esnIntentFilter = new IntentFilter(ACTION_NETFLIX_ESN_RESPONSE);
        mContext.registerReceiver(mEsnReceiver, esnIntentFilter, PERMISSION_NETFLIX_ESN, null,
                Context.RECEIVER_EXPORTED);
    }

    private void unregisterReceiver() {
        try {
            mContext.unregisterReceiver(mEsnReceiver);
        } catch (IllegalArgumentException e) {
            logDebug(TAG, true, "Netflix ESN receiver has been unregistered");
        }
    }

    public boolean refresh() {
        sendNetflixEsnQuery();
        return false;
    }

    private void sendNetflixEsnQuery() {
        Intent esnQueryIntent = new Intent(ACTION_NETFLIX_ESN);
        esnQueryIntent.setPackage(PACKAGE_NETFLIX);
        esnQueryIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        mContext.sendBroadcastAsUser(esnQueryIntent, UserHandle.getUserHandleForUid(0));
    }

    public void setNetflixEsn(String esn) {
        mNetflixEsn = esn;
    }

    public String getNetflixEsn() {
        return mNetflixEsn;
    }

    public String getBootUptimeString() {
        /*
        // Get total lifetime using real-time calculation
        long totalMs = LifeTimeJobService.getLifeTime(mContext);

        long totalMinutes = totalMs / (60 * 1000);
        long days = totalMinutes / (24 * 60);
        long hours = (totalMinutes % (24 * 60)) / 60;
        long minutes = totalMinutes % 60;

        return mContext.getString(R.string.uptime_days_hours_minutes, days, hours, minutes);
         */

        return formatUptimeFromBootenv(
                mContext,
                SystemControlManager.getInstance().getBootenv(ENV_TOTAL_BOOT_TIME, "0"));
    }

    public static String formatUptimeFromBootenv(Context context, String minuteStr) {
        long totalMinutes;
        try {
            totalMinutes = Long.parseLong(minuteStr);
        } catch (NumberFormatException e) {
            totalMinutes = 0;
        }
        logDebug(TAG, true, "total boot time: " + minuteStr + " minutes");
        long days = totalMinutes / (24 * 60);
        long hours = (totalMinutes % (24 * 60)) / 60;
        long minutes = totalMinutes % 60;

        return context.getString(
                R.string.uptime_days_hours_minutes,
                days, hours, minutes
        );
    }
}
