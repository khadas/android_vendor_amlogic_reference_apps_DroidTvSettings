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

package com.droidlogic.tv.settings.sliceprovider.dialog;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import com.droidlogic.tv.settings.R;

/**
 * Activity for displaying standby dialog with countdown
 */
public class StandbyDialogActivity extends Activity {

    private static final String TAG = "StandbyDialogActivity";
    public static final String EXTRA_DIALOG_TITLE = "dialog_title";
    public static final String EXTRA_DIALOG_MESSAGE = "dialog_message";
    public static final String EXTRA_TIMEOUT_MINUTES = "timeout_minutes";
    public static final String EXTRA_ACTION = "action";

    private CountDownTimer countDownTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Set to full screen with flags to show over lockscreen
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);

        setContentView(R.layout.standby_dialog_layout);

        String title = getIntent().getStringExtra(EXTRA_DIALOG_TITLE);
        String message = getIntent().getStringExtra(EXTRA_DIALOG_MESSAGE);
        String action = getIntent().getStringExtra(EXTRA_ACTION);

        title = (title != null) ? title : "";
        message = (message != null) ? message : "";
        action = (action != null) ? action : "";

        Log.d(TAG, "Dialog Activity created - Title: " + title + ", Message: " + message + ", Action: "
                + action);

        setupDialog(title, message, action);
        startCountdown(message);
    }

    private void setupDialog(String title, String message, final String action) {
        ImageView dialogImage = findViewById(R.id.dialog_image);
        TextView titleText = findViewById(R.id.dialog_title);
        TextView dialogMessage = findViewById(R.id.dialog_message);
        Button cancelButton = findViewById(R.id.cancel_button);
        Button confirmButton = findViewById(R.id.watch_button);

        dialogImage.setVisibility(View.VISIBLE);
        dialogImage.setImageResource(R.drawable.ic_info_24dp);

        titleText.setText(title);
        dialogMessage.setText(message);

        confirmButton.setText(getString(R.string.title_standby_now));
        cancelButton.setText(getString(R.string.title_cancel));

        confirmButton.requestFocus();

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Cancel button clicked");
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                }
                finish();
            }
        });

        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Confirm button clicked - entering standby immediately");
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                }
                callGotoSleep();
                finish();
            }
        });
    }

    private void startCountdown(final String baseMessage) {
        final TextView dialogMessage = findViewById(R.id.dialog_message);
        countDownTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long secondsLeft = millisUntilFinished / 1000;
                dialogMessage.setText(baseMessage + ": " + secondsLeft);
            }

            @Override
            public void onFinish() {
                Log.d(TAG, "Countdown finished - entering standby");
                callGotoSleep();
                finish();
            }
        }.start();
    }

    private void callGotoSleep() {
        Log.d(TAG, "callGotoSleep called");
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm != null) {
            pm.goToSleep(SystemClock.uptimeMillis());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
