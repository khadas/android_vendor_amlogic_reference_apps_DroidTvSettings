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
package com.droidlogic.tv.settings.panelcontrols;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.hardware.input.InputManager;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.ComponentName;
import android.graphics.PorterDuff;
import android.view.InputEvent;
import android.view.WindowManager;
import java.lang.reflect.Method;
import com.droidlogic.tv.settings.R;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.view.LayoutInflater;
import android.graphics.PixelFormat;
import android.view.Gravity;
import android.os.Build;
import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;
public class NativeButtonActivity extends Activity {
    private static final String TAG = "NativeButtonActivity";
    public static final String TV_LAST_USED_INPUT_ID = "tv_last_used_input_id";
    public static final String TV_LAST_USED_INPUT_ID_DTV_KIT = "Dtvkit";
    private static final ExecutorService sKeyExecutor = Executors.newSingleThreadExecutor();
    private static final String EXTRA_COMMAND = "command";
    private static final String COMMAND_NEXT = "NEXT";
    private static final String COMMAND_EXECUTE = "EXECUTE";
    private static final String COMMAND_REPEAT = "REPEAT";
    private static final String COMMAND_RELEASE = "RELEASE";
    private static final int DISMISS_DELAY = 10000;
    private Handler mHandler = new Handler(Looper.getMainLooper());
    private Runnable mDismissRunnable = this::finish;
    private List<View> mMenuItems = new ArrayList<>();
    private int mCurrentFocusIndex = 0;
    private boolean mIsFocusInitialized = false;
    private int mPendingKeyCode = -1;
    private WindowManager mWindowManager;
    private View mFloatingView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //setContentView(R.layout.layout_native_button);
        mWindowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        initFloatingWindow();
        handleIntent(getIntent());
    }
    private void initFloatingWindow() {
        mFloatingView = LayoutInflater.from(this).inflate(R.layout.layout_native_button, null);
        int windowType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                windowType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.CENTER;
        mWindowManager.addView(mFloatingView, params);
        initViews(mFloatingView);
    }
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        logDebug(TAG, true, "onNewIntent: intent=" + intent);
        setIntent(intent);
        handleIntent(intent);
    }
    private void handleIntent(Intent intent) {
        if (intent == null) {
            return;
        }
        String command = intent.getStringExtra(EXTRA_COMMAND);
        logDebug(TAG, true, "handleIntent: command=" + command
                + ", currentFocus=" + mCurrentFocusIndex);
        if (COMMAND_REPEAT.equals(command) && !mIsFocusInitialized) {
            logDebug(TAG, true, "handleIntent: Received REPEAT on uninitialized activity, finishing.");
            finish();
            return;
        }
        if (COMMAND_NEXT.equals(command)) {
            moveFocus();
        } else {
            if (!mIsFocusInitialized) {
                updateFocus(0);
            }
            if (COMMAND_EXECUTE.equals(command) || COMMAND_REPEAT.equals(command)
                    || COMMAND_RELEASE.equals(command)) {
                executeAction(command);
            }
        }
        resetTimer();
    }
    private void initViews(View root) {
        mMenuItems.clear();
        addMenuItemIfVisible(root, R.id.btn_power);
        addMenuItemIfVisible(root, R.id.btn_source);
        addMenuItemIfVisible(root, R.id.btn_vol_minus);
        addMenuItemIfVisible(root, R.id.btn_vol_plus);
        if (isLiveTvRunning()) {
            addMenuItemIfVisible(root, R.id.btn_ch_minus);
            addMenuItemIfVisible(root, R.id.btn_ch_plus);
        }
        mMenuItems.add(root.findViewById(R.id.btn_close_container));
        mIsFocusInitialized = false;
        root.findViewById(R.id.btn_close_container).setOnClickListener(v -> finish());
    }
    private void addMenuItemIfVisible(View root, int resId) {
        View view = root.findViewById(resId);
        if (view != null) {
            view.setVisibility(View.VISIBLE);
            mMenuItems.add(view);
        }
    }
    private boolean isLiveTvRunning() {
        String lastUsedInputId = Settings.Secure.getString(getContentResolver(), TV_LAST_USED_INPUT_ID);
        logDebug(TAG, true, "isLiveTvRunning: lastUsedInputId=" + lastUsedInputId);
        return lastUsedInputId != null && lastUsedInputId.contains(TV_LAST_USED_INPUT_ID_DTV_KIT);
        // return TV_LAST_USED_INPUT_ID_DTV_KIT.equals(lastUsedInputId);
    }
    private void updateFocus(int index) {
        for (int i = 0; i < mMenuItems.size(); i++) {
            View item = mMenuItems.get(i);
            boolean isFocused = (i == index);
            if (item.getId() == R.id.btn_close_container) {
                // Close button handling
                item.setBackgroundResource(isFocused ? R.drawable.native_item_focus_bg : R.drawable.native_close_bg);
                ImageView icon;
                if (item instanceof android.widget.FrameLayout) {
                    icon = (ImageView) ((android.widget.FrameLayout) item).getChildAt(0);
                } else {
                    icon = (ImageView) ((LinearLayout) item).getChildAt(0);
                }
                icon.setColorFilter(getResources().getColor(
                        isFocused ? R.color.native_menu_focused_text_color : R.color.native_menu_close_icon_color,
                        null), PorterDuff.Mode.SRC_IN);
            } else {
                // Regular menu item
                LinearLayout layout = (LinearLayout) item;
                ImageView icon = (ImageView) layout.getChildAt(0);
                TextView text = (TextView) layout.getChildAt(1);
                if (isFocused) {
                    layout.setBackgroundResource(R.drawable.native_item_focus_bg);
                    int focusColor = getResources().getColor(R.color.native_menu_focused_text_color, null);
                    icon.setColorFilter(focusColor, PorterDuff.Mode.SRC_IN);
                    text.setTextColor(focusColor);
                } else {
                    layout.setBackgroundResource(R.drawable.native_item_normal_bg);
                    int normalColor = getResources().getColor(R.color.native_menu_text_color, null);
                    icon.clearColorFilter();
                    text.setTextColor(normalColor);
                }
            }
        }
        mCurrentFocusIndex = index;
        mIsFocusInitialized = true;
    }
    private void moveFocus() {
        if (!mIsFocusInitialized) {
            updateFocus(0);
        } else {
            int nextIndex = (mCurrentFocusIndex + 1) % mMenuItems.size();
            updateFocus(nextIndex);
        }
    }
    private void executeAction(String command) {
        int id = mMenuItems.get(mCurrentFocusIndex).getId();
        boolean isVolume = (id == R.id.btn_vol_plus || id == R.id.btn_vol_minus);
        if (isVolume) {
            if (COMMAND_EXECUTE.equals(command) || COMMAND_REPEAT.equals(command)) {
                adjustVolume(id == R.id.btn_vol_plus);
            }
        } else {
            if (COMMAND_RELEASE.equals(command)) {
                logDebug(TAG, true,
                        "executeAction: Terminal action triggered on RELEASE for id=" + id);
                if (id == R.id.btn_power) {
                    performPowerOff();
                } else if (id == R.id.btn_source) {
                    performSourceJump();
                } else if (id == R.id.btn_ch_minus) {
                    sendKeyClick(KeyEvent.KEYCODE_CHANNEL_DOWN);
                } else if (id == R.id.btn_ch_plus) {
                    sendKeyClick(KeyEvent.KEYCODE_CHANNEL_UP);
                } else if (id == R.id.btn_close_container) {
                    finish();
                }
            }
        }
    }
    private void sendKeyClick(int keyCode) {
        logDebug(TAG, true, "sendKeyClick: keyCode=" + keyCode);
        mPendingKeyCode = keyCode;
        moveTaskToBack(true);
    }
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        logDebug(TAG, true,
                "onWindowFocusChanged: hasFocus=" + hasFocus);
        if (!hasFocus && mPendingKeyCode != -1) {
            final int codeToInject = mPendingKeyCode;
            mPendingKeyCode = -1;
            sKeyExecutor.execute(() -> {
                try {
                    Thread.sleep(500);
                    injectSystemKey(codeToInject);
                    Thread.sleep(200);
                } catch (Exception e) {
                    logDebug(TAG, true, "Injection flow failed: " + e.getMessage());
                } finally {
                    logDebug(TAG, true, "Bringing Activity back to FRONT");
                    Intent intent = new Intent(NativeButtonActivity.this, NativeButtonActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                }
            });
        }
    }
    private void injectSystemKey(int keyCode) {
        try {
            logDebug(TAG, true,
                    "calling injectInputEvent via Reflection for key " + keyCode);
            InputManager im = (InputManager) getSystemService(Context.INPUT_SERVICE);
            long now = SystemClock.uptimeMillis();
            KeyEvent down = new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0, 0,
                    KeyCharacterMap.VIRTUAL_KEYBOARD, 0, KeyEvent.FLAG_VIRTUAL_HARD_KEY);
            KeyEvent up = new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0, 0,
                    KeyCharacterMap.VIRTUAL_KEYBOARD, 0, KeyEvent.FLAG_VIRTUAL_HARD_KEY);
            Method injectMethod = im.getClass().getMethod("injectInputEvent", InputEvent.class, int.class);
            // Mode 0 (ASYNC)
            injectMethod.invoke(im, down, 0);
            injectMethod.invoke(im, up, 0);
            logDebug(TAG, true, "Debug: Injection invoke completed (ASYNC)");
        } catch (Exception e) {
            logDebug(TAG, true, "Debug: Reflective injection error: " + e.getMessage());
        }
    }
    private void performPowerOff() {
        Intent intent = new Intent(Intent.ACTION_REQUEST_SHUTDOWN);
        intent.putExtra(Intent.EXTRA_KEY_CONFIRM, false);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
    private void performSourceJump() {
        // Intent intent = new Intent("com.android.tv.action.VIEW_INPUTS");
        // intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(
                "com.smartdevice.dailyshortcut",
                "com.smartdevice.dailyshortcut.ui.MainActivity"));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
        finish();
    }
    private void adjustVolume(boolean increase) {
        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null) {
            audioManager.adjustSuggestedStreamVolume(
                    increase ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER,
                    AudioManager.USE_DEFAULT_STREAM_TYPE,
                    AudioManager.FLAG_SHOW_UI);
        }
    }
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        int keyCode = event.getKeyCode();
        if (keyCode == KeyEvent.KEYCODE_CHANNEL_UP || keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN) {
            logDebug(TAG, true, "Debug: dispatchKeyEvent: Bypassing leak key: " + keyCode);
            return false;
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            // Dismiss menu if key is NOT from our virtual hardware buttons (i.e. from
            // remote)
            if ((event.getFlags() & KeyEvent.FLAG_VIRTUAL_HARD_KEY) == 0) {
                logDebug(TAG, true, "Debug: Remote key detected, dismissing menu.");
                finish();
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }
    private void resetTimer() {
        mHandler.removeCallbacks(mDismissRunnable);
        mHandler.postDelayed(mDismissRunnable, DISMISS_DELAY);
    }
    @Override
    protected void onPause() {
        super.onPause();
        mHandler.removeCallbacks(mDismissRunnable);
    }
    @Override
    protected void onResume() {
        super.onResume();
        resetTimer();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mWindowManager != null && mFloatingView != null) {
            mWindowManager.removeView(mFloatingView);
        }
    }
}