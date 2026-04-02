/*
 * Copyright (c) 2014 Amlogic, Inc. All rights reserved.
 *
 * This source code is subject to the terms and conditions defined in the
 * file 'LICENSE' which is part of this source code package.
 *
 * Description:
 *     AMLOGIC BootComplete
 */

package com.droidlogic.tv.settings;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import com.droidlogic.tv.settings.sliceprovider.manager.AutomaticPowerOffManager;


public class ScreenStateService extends Service {
    public static final String TAG = "ScreenStateService";
    private static final String CHANNEL_ID = "ScreenStateService";
    private static final String DB_SCHEDULED_STANDBY_TIMEOUT = "scheduled_standby_timeout";

    private ContentObserver mObserver;
    private ContentResolver mContentResolver;
    private Context mContext;

    private BroadcastReceiver mScreenStateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_SCREEN_ON.equals(intent.getAction())) {
                Log.d(TAG, "ACTION_SCREEN_ON");
                handleScheduledStandbyCancelled();
            } else if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) {
                Log.d(TAG, "ACTION_SCREEN_OFF ");
                handleScheduledStandbyCancelled();
            }
        }
    };

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "onDestroy, ScreenStateService stop");
        if (mObserver != null) {
            mContentResolver.unregisterContentObserver(mObserver);
        }
        if (mScreenStateReceiver != null) {
            unregisterReceiver(mScreenStateReceiver);
        }

        super.onDestroy();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mContext = getApplicationContext();
        createNotificationChannel();
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Screen State Service Running")
                .setContentText("Fetching and writing keys")
                .setSmallIcon(R.drawable.ic_settings_tv)
                .build();
        try {
            startForeground(1,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        } catch (Exception e) {
            Log.e(TAG, "startForeground failed", e);
        }
        Log.d(TAG, "onCreate, ScreenStateService start");
        handleScheduledStandbyCancelled();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(mScreenStateReceiver, filter, RECEIVER_EXPORTED);
    }

    private void handleScheduledStandbyCancelled() {
        int newTimeout = getAutomaticPowerOffManager(mContext).getScheduledStandbyCurrentTime();
        Log.d(TAG, "handleScheduledStandbyCancelled, newTimeout: " + newTimeout);
        if (newTimeout > 0) {
            getAutomaticPowerOffManager(mContext).setScheduledStandbyTime(0);
        }
    }

    private AutomaticPowerOffManager getAutomaticPowerOffManager(Context context) {
        return AutomaticPowerOffManager.getAutomaticPowerOffManager(context);
    }

    private void createNotificationChannel() {
        NotificationChannel serviceChannel = new NotificationChannel(
                CHANNEL_ID,
                "Key Service Channel",
                NotificationManager.IMPORTANCE_DEFAULT);

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(serviceChannel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Service started to fetch Screen State Service.");
        return START_STICKY;
    }
}
