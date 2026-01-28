/*
 * Copyright (C) 2020 The Android Open Source Project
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
 * limitations under the License.
 */

package com.droidlogic.tv.settings;

import android.app.AlarmManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.util.Log;

/**
 * BroadcastReceiver for periodic lifetime backup using AlarmManager.
 */
public class LifeTimeBackupReceiver extends BroadcastReceiver {
    private static final String TAG = "LifeTimeBackupReceiver";
    public static final String ACTION_BACKUP_LIFETIME = "com.droidlogic.tv.settings.ACTION_BACKUP_LIFETIME";
    public static final int BACKUP_INTERVAL_MS = 20 * 1000; // 20 seconds

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ACTION_BACKUP_LIFETIME.equals(intent.getAction())) {
            Log.d(TAG, "Performing periodic lifetime backup");
            LifeTimeJobService.backupCurrentUptime(context);

            // Reschedule the next alarm for precise timing
            scheduleNextBackup(context);
        }
    }

    private void scheduleNextBackup(Context context) {
        try {
            android.app.AlarmManager am = (android.app.AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                Intent intent = new Intent(context, LifeTimeBackupReceiver.class);
                intent.setAction(ACTION_BACKUP_LIFETIME);

                android.app.PendingIntent pi = android.app.PendingIntent.getBroadcast(
                        context, 0, intent,
                        android.app.PendingIntent.FLAG_UPDATE_CURRENT |
                                android.app.PendingIntent.FLAG_IMMUTABLE);

                // Schedule next backup in 20 seconds
                am.setExact(AlarmManager.ELAPSED_REALTIME,
                        SystemClock.elapsedRealtime() + BACKUP_INTERVAL_MS,
                        pi);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to reschedule backup", e);
        }
    }
}
