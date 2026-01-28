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

package com.droidlogic.tv.settings.sliceprovider.manager;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.StrictMode;
import android.util.Log;
import com.droidlogic.app.SystemControlManager;
import com.droidlogic.app.DataProviderManager;
import com.droidlogic.tv.settings.R;

import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class AutomaticPowerOffManager {
    private Context mContext;
    private static final String TAG = AutomaticPowerOffManager.class.getSimpleName();

    private static volatile AutomaticPowerOffManager mAutomaticPowerOffManager;
    SystemControlManager mSystemControlManager;
    private AlarmManager mAlarmManager;

    private static final Map<String, Integer> NO_OPERATION_STANDBY_LIST = new LinkedHashMap();
    private static final Map<String, Integer> SCHEDULED_STANDBY_LIST = new LinkedHashMap();
    private static final int DEFAULT_STANDBY_TIME = 0;

    private static final String AUTOMATIC_STANDBY_SECTION = "AUTOMATIC_STANDBY";
    private static final String NO_OPERATION_STANDBY_TIMEOUT_KEY = "NO_OPERATION_STANDBY_TIMEOUT";
    private static final String SCHEDULED_STANDBY_TIMEOUT_KEY = "SCHEDULED_STANDBY_TIMEOUT";

    private static final String DB_NO_OPERATION_STANDBY_TIMEOUT = "no_operation_standby_timeout";
    private static final String DB_SCHEDULED_STANDBY_TIMEOUT = "scheduled_standby_timeout";

    public static final String ACTION_ALARM_NOTIFICATION_NO_SIGNAL =
            "com.droidlogic.tv.settings.action.ALARM_NOTIFICATION_NO_SIGNAL";
    public static final String ACTION_STANDBY_ON_IDLE =
            "com.droidlogic.tv.settings.action.ALARM_NOTIFICATION_STANDBY_ON_IDLE";
    public static final String ACTION_TIMED_STANDBY_SCHEDULE =
            "com.droidlogic.tv.settings.action.ALARM_NOTIFICATION_TIMED_STANDBY_SCHEDULE";

    public static final String EXTRA_DIALOG_TITLE = "dialog_title";
    public static final String EXTRA_DIALOG_MESSAGE = "dialog_message";
    public static final String EXTRA_TIMEOUT_MINUTES = "timeout_minutes";

    public static boolean isInit() {
        return mAutomaticPowerOffManager != null;
    }

    public static void shutdown(final Context context) {
        if (mAutomaticPowerOffManager != null) {
            synchronized (AutomaticPowerOffManager.class) {
                if (mAutomaticPowerOffManager != null) {
                    mAutomaticPowerOffManager = null;
                }
            }
        }
    }

    public static AutomaticPowerOffManager getAutomaticPowerOffManager(final Context context) {
        if (mAutomaticPowerOffManager == null) {
            synchronized (AutomaticPowerOffManager.class) {
                if (mAutomaticPowerOffManager == null) {
                    mAutomaticPowerOffManager = new AutomaticPowerOffManager(context);
                }
            }
        }
        return mAutomaticPowerOffManager;
    }

    private AutomaticPowerOffManager(final Context context) {
        mContext = context;
        mAlarmManager = (AlarmManager) mContext.getSystemService(Context.ALARM_SERVICE);
        mSystemControlManager = SystemControlManager.getInstance();

        initStandbyList(
                "no_operation_standby_timeout_labels",
                "no_operation_standby_timeout_values",
                NO_OPERATION_STANDBY_LIST
        );

        initStandbyList(
                "scheduled_standby_timeout_labels",
                "scheduled_standby_timeout_values",
                SCHEDULED_STANDBY_LIST
        );
    }

    private void initStandbyList(String labelsKey, String valuesKey,
                                 Map<String, Integer> targetMap) {
        try {
            String[] labels = mContext.getResources().getStringArray(
                    mContext.getResources().getIdentifier(labelsKey,
                            "array", mContext.getPackageName())
            );
            int[] values = mContext.getResources().getIntArray(
                    mContext.getResources().getIdentifier(valuesKey,
                            "array", mContext.getPackageName())
            );

            if (labels == null || values == null) {
                Log.w(TAG, "Resource arrays for " + labelsKey
                        + " or " + valuesKey + " are null.");
                return;
            }

            if (labels.length != values.length) {
                Log.w(TAG, "Mismatched array lengths for " + labelsKey
                        + " and " + valuesKey);
                return;
            }

            targetMap.clear();
            for (int i = 0; i < labels.length; i++) {
                targetMap.put(labels[i], values[i]);
            }
        } catch (Resources.NotFoundException e) {
            Log.e(TAG, "Failed to load resources for "
                    + labelsKey + " or " + valuesKey, e);
        }
    }

    public LinkedHashMap<String, Integer> getNoOperationStandbyTimeList() {
        return new LinkedHashMap<>(NO_OPERATION_STANDBY_LIST);
    }

    public int getNoOperationStandbyCurrentTime() {
        StrictMode.ThreadPolicy oldPolicy = StrictMode.getThreadPolicy();
        try {
            StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.LAX);

            int dbTimeout = DataProviderManager.getIntValue(mContext, DB_NO_OPERATION_STANDBY_TIMEOUT, -1);
            Log.d(TAG, "getNoOperationStandbyCurrentTime, dbTimeout from database: " + dbTimeout);

            if (dbTimeout < 0) {
                return getDefaultValueByIndexPath(AUTOMATIC_STANDBY_SECTION, NO_OPERATION_STANDBY_TIMEOUT_KEY);
            }
            return dbTimeout;
        } finally {
            StrictMode.setThreadPolicy(oldPolicy);
        }
    }

    public void setNoOperationStandbyTime(int newTimeout) {
        Log.d(TAG, "setNoOperationStandbyTime, newTimeout: " + newTimeout);
        DataProviderManager.putIntValue(mContext, DB_NO_OPERATION_STANDBY_TIMEOUT, newTimeout);
        updateOperationStandbyAlarmTime(newTimeout);
    }

    public LinkedHashMap<String, Integer> getScheduledStandbyTimeList() {
        return new LinkedHashMap<>(SCHEDULED_STANDBY_LIST);
    }

    /**
     * Get the current time of scheduled standby to avoid StrictMode violations
     *
     * @return The currently set timed standby time
     */
    public int getScheduledStandbyCurrentTime() {
        StrictMode.ThreadPolicy oldPolicy = StrictMode.getThreadPolicy();
        try {
            StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.LAX);

            int dbTimeout = DataProviderManager.getIntValue(mContext, DB_SCHEDULED_STANDBY_TIMEOUT, -1);
            Log.d(TAG, "getScheduledStandbyCurrentTime, dbTimeout from database: " + dbTimeout);

            if (dbTimeout < 0) {
                return getDefaultValueByIndexPath(AUTOMATIC_STANDBY_SECTION, SCHEDULED_STANDBY_TIMEOUT_KEY);
            }
            return dbTimeout;
        } finally {
            StrictMode.setThreadPolicy(oldPolicy);
        }
    }

    public void setScheduledStandbyTime(int newTimeout) {
        Log.d(TAG, "setScheduledStandbyTime, newTimeout: " + newTimeout);
        DataProviderManager.putIntValue(mContext, DB_SCHEDULED_STANDBY_TIMEOUT, newTimeout);
        updateScheduledStandbyAlarmTime(newTimeout);
    }

    public void updateOperationStandbyAlarmTime(int newTimeout) {
        String dialogTitle = null;
        String dialogMessage = null;
        try {
            dialogTitle = mContext.getString(R.string.no_operation_standby_dialog_title);
            dialogMessage = mContext.getString(R.string.no_operation_standby_dialog_message);
        } catch (Resources.NotFoundException e) {
            Log.w(TAG, "Dialog title/message string resources not found. Using default values.", e);
        }

        Intent alarmIntent = new Intent(ACTION_STANDBY_ON_IDLE);
        alarmIntent.putExtra(EXTRA_DIALOG_TITLE, dialogTitle);
        alarmIntent.putExtra(EXTRA_DIALOG_MESSAGE, dialogMessage);
        alarmIntent.putExtra(EXTRA_TIMEOUT_MINUTES, newTimeout);

        if (newTimeout > 0) {
            long alarmTime = System.currentTimeMillis() + (newTimeout * 60 * 60 * 1000L - 1 * 60 * 1000L);
            updateAlarmTime(alarmTime, alarmIntent);
        } else {
            // If timeout is 0 (Never), cancel any existing alarm
            Log.d(TAG, "Timeout is 0 (Never), cancelling any existing alarm.");
            cancelStandbyAlarm(alarmIntent);
        }
    }

    public void updateScheduledStandbyAlarmTime(int newTimeout) {
        String dialogTitle = null;
        String dialogMessage = null;
        try {
            dialogTitle = mContext.getString(R.string.scheduled_standby_dialog_title);
            dialogMessage = mContext.getString(R.string.scheduled_standby_dialog_message);
        } catch (Resources.NotFoundException e) {
            Log.w(TAG, "Dialog title/message string resources not found. Using default values.", e);
        }

        Intent alarmIntent = new Intent(ACTION_TIMED_STANDBY_SCHEDULE);
        alarmIntent.putExtra(EXTRA_DIALOG_TITLE, dialogTitle);
        alarmIntent.putExtra(EXTRA_DIALOG_MESSAGE, dialogMessage);
        alarmIntent.putExtra(EXTRA_TIMEOUT_MINUTES, newTimeout);

        if (newTimeout > 0) {
            long alarmTime = System.currentTimeMillis() + (newTimeout * 60 * 1000L - 1 * 60 * 1000L);
            updateAlarmTime(alarmTime, alarmIntent);
        } else {
            // If timeout is 0 (Never), cancel any existing alarm
            Log.d(TAG, "Timeout is 0 (Never), cancelling any existing alarm.");
            cancelStandbyAlarm(alarmIntent);
        }
    }

    private void updateAlarmTime(Long alarmTime, Intent alarmIntent) {
        // Always cancel any previously set alarm before setting a new one.
        cancelStandbyAlarm(alarmIntent);

        if (alarmTime <= 0) {
            Log.d(TAG, "Timeout is 0 or negative, not scheduling a new alarm.");
            return;
        }

        PendingIntent mAlarmRecoverIntent = PendingIntent.getBroadcast(
                mContext,
                0,
                alarmIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        Log.d(TAG, "alarmIntent action:" + alarmIntent.getAction()
                + " currentTime = " + new Date(System.currentTimeMillis())
                + "  alarmTime = " + new Date(alarmTime));

        mAlarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                alarmTime,
                mAlarmRecoverIntent
        );
    }

    private void cancelStandbyAlarm(Intent alarmIntent) {
        alarmIntent.setComponent(new ComponentName("com.droidlogic.tv.settings",
                "com.droidlogic.tv.settings.sliceprovider.broadcastreceiver.AutomaticPowerOffSliceBroadcastReceiver"));

        PendingIntent mAlarmRecoverIntent = PendingIntent.getBroadcast(
                mContext,
                0,
                alarmIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );
        mAlarmManager.cancel(mAlarmRecoverIntent);
        Log.d(TAG, "Alarm cancelled action: " + alarmIntent.getAction());
    }

    private int getDefaultValueByIndexPath(String section, String key) {
        String projectIndexPath = "/mnt/vendor/odm_ext/etc/tvconfig/model/Project_index_";
        String modelName = mSystemControlManager.readUnifyKey("model_name");
        if (modelName == null || modelName.trim().isEmpty()) {
            Log.w(TAG, "model_name is empty.");
            modelName = "UHD_1RG";
        }
        String projectIndexNamePath = projectIndexPath + modelName + ".ini";
        String noSignalStandbyTimeout = mSystemControlManager.getIniFileValue(projectIndexNamePath, section, key);
        Log.d(TAG, "projectIndexNamePath:" + projectIndexNamePath
                + ", noSignalStandbyTimeout:" + noSignalStandbyTimeout);

        if (noSignalStandbyTimeout != null && !noSignalStandbyTimeout.trim().isEmpty()) {
            try {
                return Integer.parseInt(noSignalStandbyTimeout.trim());
            } catch (NumberFormatException e) {
                Log.w(TAG, "Invalid DEFAULT_LOW_BATTERY_LEVEL value: " + noSignalStandbyTimeout, e);
            }
        }
        return DEFAULT_STANDBY_TIME;
    }
}
