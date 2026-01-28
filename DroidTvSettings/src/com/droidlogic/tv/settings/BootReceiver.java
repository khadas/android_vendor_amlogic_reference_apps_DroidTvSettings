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
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.SystemClock;
import android.view.Display;
import com.droidlogic.tv.settings.sliceprovider.manager.AutomaticPowerOffManager;

import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

/** The {@BroadcastReceiver} for performing actions upon device boot. */
public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BootReceiver";
    private static final boolean DEBUG = false;

    private static final String NATIVE_CONNECTED_DEVICE_SLICE_PROVIDER_URI = "content://com.droidlogic.tv.settings.accessories.sliceprovider/general";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        logDebug(TAG, true, "onReceive, action: " + action);
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            Intent serviceIntent = new Intent(context, ScreenStateService.class);
            context.startService(serviceIntent);
            getAutomaticPowerOffManager(context).setScheduledStandbyTime(0);

            //LifeTimeJobService.onBootCompleted(context);
            //scheduleLifeTimeBackup(context);
        } else if (Intent.ACTION_SHUTDOWN.equals(action)) {
            //LifeTimeJobService.onShutdown(context);
            //cancelLifeTimeBackup(context);
        }
    }

    private AutomaticPowerOffManager getAutomaticPowerOffManager(Context context) {
        return AutomaticPowerOffManager.getAutomaticPowerOffManager(context);
    }

    private void scheduleLifeTimeBackup(Context context) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                Intent intent = new Intent(context, LifeTimeBackupReceiver.class);
                intent.setAction(LifeTimeBackupReceiver.ACTION_BACKUP_LIFETIME);

                PendingIntent pi = PendingIntent.getBroadcast(context, 0, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                // Use setExact for precise timing (Android 4.4+)
                // Note: LifeTimeBackupReceiver will reschedule the next alarm
                am.setExact(AlarmManager.ELAPSED_REALTIME,
                        SystemClock.elapsedRealtime() + LifeTimeBackupReceiver.BACKUP_INTERVAL_MS,
                        pi);

                logDebug(TAG, true,
                        "Scheduled lifetime backup with " + (LifeTimeBackupReceiver.BACKUP_INTERVAL_MS / 1000)
                                + " seconds interval using setExact");
            }
        } catch (Exception e) {
            logDebug(TAG, true, "Failed to schedule lifetime backup: " + e);
        }
    }

    private void cancelLifeTimeBackup(Context context) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                Intent intent = new Intent(context, LifeTimeBackupReceiver.class);
                intent.setAction(LifeTimeBackupReceiver.ACTION_BACKUP_LIFETIME);

                PendingIntent pi = PendingIntent.getBroadcast(context, 0, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                am.cancel(pi);
                logDebug(TAG, true, "Cancelled lifetime backup alarm");
            }
        } catch (Exception e) {
            logDebug(TAG, true, "Failed to cancel lifetime backup: " + e);
        }
    }
}
