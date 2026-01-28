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

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.StrictMode;
import android.os.SystemClock;
import android.util.Log;

/**
 * Utility class for tracking device lifetime (accumulated running time).
 * Uses real-time calculation approach with periodic backup for AC power-loss
 * protection.
 */
public class LifeTimeJobService {
    private static final String TAG = "LifeTimeJobService";
    private static final String PREF_NAME = "tv_lifetime";
    private static final String KEY_TOTAL_TIME_AT_BOOT = "total_time_at_boot";
    private static final String KEY_LAST_UPTIME = "last_uptime";
    private static final String KEY_BUILD_FINGERPRINT = "build_fingerprint";

    public static void onBootCompleted(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String currentFp = Build.FINGERPRINT;
            String savedFp = prefs.getString(KEY_BUILD_FINGERPRINT, "");

            if (!savedFp.equals(currentFp)) {
                prefs.edit()
                        .putLong(KEY_TOTAL_TIME_AT_BOOT, 0)
                        .putLong(KEY_LAST_UPTIME, 0)
                        .putString(KEY_BUILD_FINGERPRINT, currentFp)
                        .commit();
                Log.i(TAG, "Version changed, reset lifetime. New fingerprint: " + currentFp);
                return;
            }

            long lastUptime = prefs.getLong(KEY_LAST_UPTIME, 0);
            long totalAtBoot = prefs.getLong(KEY_TOTAL_TIME_AT_BOOT, 0);
            long newTotal = totalAtBoot + lastUptime;

            prefs.edit()
                    .putLong(KEY_TOTAL_TIME_AT_BOOT, newTotal)
                    .putLong(KEY_LAST_UPTIME, 0)
                    .commit();

            Log.i(TAG, "Boot completed, total lifetime: " + newTotal + "ms (" +
                    (newTotal / 60000) + " minutes)");
        } catch (Exception e) {
            Log.e(TAG, "Error in onBootCompleted", e);
        }
    }

    public static void backupCurrentUptime(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            long currentUptime = SystemClock.elapsedRealtime();

            prefs.edit()
                    .putLong(KEY_LAST_UPTIME, currentUptime)
                    .commit();

            Log.d(TAG, "Backup uptime: " + currentUptime + "ms");
        } catch (Exception e) {
            Log.e(TAG, "Error backing up uptime", e);
        }
    }

    public static void onShutdown(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            long currentUptime = SystemClock.elapsedRealtime();

            prefs.edit()
                    .putLong(KEY_LAST_UPTIME, currentUptime)
                    .commit();

            Log.i(TAG, "Shutdown, saved uptime: " + currentUptime + "ms (" +
                    (currentUptime / 60000) + " minutes)");
        } catch (Exception e) {
            Log.e(TAG, "Error in onShutdown", e);
        }
    }

    public static long getLifeTime(Context context) {
        // Allow disk reads for SharedPreferences access
        StrictMode.ThreadPolicy oldPolicy = StrictMode.allowThreadDiskReads();
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

            long totalAtBoot = prefs.getLong(KEY_TOTAL_TIME_AT_BOOT, 0);
            long currentUptime = SystemClock.elapsedRealtime();

            return totalAtBoot + currentUptime;
        } catch (Exception e) {
            Log.e(TAG, "Error getting lifetime", e);
            return 0;
        } finally {
            StrictMode.setThreadPolicy(oldPolicy);
        }
    }
}
