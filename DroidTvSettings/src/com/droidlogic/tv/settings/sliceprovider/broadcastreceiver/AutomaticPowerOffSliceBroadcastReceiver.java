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

package com.droidlogic.tv.settings.sliceprovider.broadcastreceiver;

import static com.android.tv.twopanelsettings.slices.SlicesConstants.EXTRA_PREFERENCE_KEY;
import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.sliceprovider.MediaSliceConstants;
import com.droidlogic.tv.settings.sliceprovider.dialog.StandbyDialogActivity;
import com.droidlogic.tv.settings.sliceprovider.manager.AutomaticPowerOffManager;

public class AutomaticPowerOffSliceBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = AutomaticPowerOffSliceBroadcastReceiver.class.getSimpleName();

    public static final String EXTRA_DIALOG_TITLE = "dialog_title";
    public static final String EXTRA_DIALOG_MESSAGE = "dialog_message";
    public static final String EXTRA_TIMEOUT_MINUTES = "timeout_minutes";

    @Override
    public void onReceive(Context context, Intent intent) {
        final String action = intent.getAction();
        String userSetKey = intent.getStringExtra(EXTRA_PREFERENCE_KEY);
        logDebug(TAG, true, "onReceive " + intent + ", userSetKey: " + userSetKey);
        switch (action) {
            case MediaSliceConstants.ACTION_NO_OPERATION_STANDBY:
                getAutomaticPowerOffManager(context).setNoOperationStandbyTime(Integer.parseInt(userSetKey));
                break;
            case MediaSliceConstants.ACTION_SCHEDULED_STANDBY:
                getAutomaticPowerOffManager(context).setScheduledStandbyTime(Integer.parseInt(userSetKey));
                break;
            case AutomaticPowerOffManager.ACTION_ALARM_NOTIFICATION_NO_SIGNAL:
            case AutomaticPowerOffManager.ACTION_STANDBY_ON_IDLE:
            case AutomaticPowerOffManager.ACTION_TIMED_STANDBY_SCHEDULE:
                showAlarmDialog(context, intent);
                break;
            default:
                break;
        }
        if (action.startsWith(MediaSliceConstants.ACTION_AUTOMATIC_POWER_OFF_URI.toString())) {
            context.getContentResolver().notifyChange(MediaSliceConstants.ACTION_AUTOMATIC_POWER_OFF_URI, null);
        }
    }

    private void showAlarmDialog(Context context, Intent intent) {
        logDebug(TAG, true, "showAlarmDialog called");

        int timeoutMinutes = intent.getIntExtra(EXTRA_TIMEOUT_MINUTES, 0);
        String action = intent.getAction();

        int titleResId;
        int messageResId;

        if (AutomaticPowerOffManager.ACTION_ALARM_NOTIFICATION_NO_SIGNAL.equals(action)) {
            titleResId = R.string.no_signal_standby_dialog_title;
            messageResId = R.string.no_signal_standby_dialog_message;
        } else if (AutomaticPowerOffManager.ACTION_STANDBY_ON_IDLE.equals(action)) {
            titleResId = R.string.no_operation_standby_dialog_title;
            messageResId = R.string.no_operation_standby_dialog_message;
        } else if (AutomaticPowerOffManager.ACTION_TIMED_STANDBY_SCHEDULE.equals(action)) {
            titleResId = R.string.scheduled_standby_dialog_title;
            messageResId = R.string.scheduled_standby_dialog_message;
        } else {
            logDebug(TAG, true, "Unknown action: "
                    + action + ", using default strings");
            titleResId = R.string.scheduled_standby_dialog_title;
            messageResId = R.string.scheduled_standby_dialog_message;
        }

        String title = context.getString(titleResId);
        String message = context.getString(messageResId);

        logDebug(TAG, true, "Using string resources - Title: " + title +
                ", Message: " + message + ", TimeoutMinutes: " + timeoutMinutes);

        Intent dialogIntent = new Intent(context, StandbyDialogActivity.class);
        dialogIntent.putExtra(StandbyDialogActivity.EXTRA_DIALOG_TITLE, title);
        dialogIntent.putExtra(StandbyDialogActivity.EXTRA_DIALOG_MESSAGE, message);
        dialogIntent.putExtra(StandbyDialogActivity.EXTRA_TIMEOUT_MINUTES, timeoutMinutes);
        dialogIntent.putExtra(StandbyDialogActivity.EXTRA_ACTION, action);
        dialogIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        dialogIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        logDebug(TAG, true, "Starting StandbyDialogActivity");
        context.startActivity(dialogIntent);
    }

    private AutomaticPowerOffManager getAutomaticPowerOffManager(Context context) {
        return AutomaticPowerOffManager.getAutomaticPowerOffManager(context);
    }
}
