/*
 * Copyright (C) 2015 The Android Open Source Project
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

package com.droidlogic.tv.settings.display.outputmode;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;

import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.RadioPreference;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;

import java.util.concurrent.TimeUnit;

import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

/**
 * External monitor resolution setting Fragment
 */
public class ExternalDisplayModeFragment extends SettingsPreferenceFragment {
    private static final String TAG = "ExternalDisplayModeFragment";
    private static final int DEFAULT_COUNTDOWN_MILLISECONDS = 15000;

    private ExternalDisplaySettingsConfiguration mExternalDisplayManager;
    private Handler mHandler = new Handler(Looper.getMainLooper());
    private final int UPDATE_DELAY_TIME = 100;
    private Context mThemedContext;
    private Runnable mRestoreCallback = () -> {};
    private boolean mWasDolbyVisionChanged = false;

    public static ExternalDisplayModeFragment newInstance() {
        return new ExternalDisplayModeFragment();
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        mThemedContext = getPreferenceManager().getContext();
        final PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(mThemedContext);
        screen.setTitle(R.string.display_mode_external_setting_title);
        setPreferenceScreen(screen);

        mExternalDisplayManager =
                ExternalDisplaySettingsConfiguration.getExternalDisplaySettingsConfiguration(getActivity());

        updatePreferenceFragment();
    }

    @Override
    public void onResume() {
        super.onResume();
        mExternalDisplayManager.registerDisplayListener(
                new ExternalDisplaySettingsConfiguration.DisplayListener() {
                    @Override
                    public void update(int displayId) {
                        mHandler.postDelayed(() -> updatePreferenceFragment(), UPDATE_DELAY_TIME);
                    }
                }
                , mHandler);
    }

    @Override
    public void onPause() {
        super.onPause();
        mExternalDisplayManager.unregisterDisplayListener(
                new ExternalDisplaySettingsConfiguration.DisplayListener() {
                    @Override
                    public void update(int displayId) {}
                }
        );
    }

    private void updatePreferenceFragment() {
        PreferenceScreen screen = getPreferenceScreen();
        if (screen == null) {
            logDebug(TAG,true, "screen is null");
            return;
        }
        screen.removeAll();
        final Display[] displays = mExternalDisplayManager.getConnectedDisplays();
        if (displays == null || displays.length == 0) {
            logDebug(TAG,true, "No connected displays");
            return;
        }

        for (Display raw : displays) {
            final Display display = mExternalDisplayManager.getDisplay(raw.getDisplayId());
            if (display == null) {
                continue;
            }
            final PreferenceCategory category = new PreferenceCategory(mThemedContext);
            final String displayTitle = display.getName();
            logDebug(TAG,true, "displayTitle: " + displayTitle);
            category.setTitle(getString(R.string.display_mode_external_display_device_title) + ": " + displayTitle);
            category.setKey("display_category_" + display.getDisplayId());
            screen.addPreference(category);

            addModePreferencesForDisplay(mThemedContext, category, display);
        }
    }

    private void addModePreferencesForDisplay(@NonNull Context ctx,
                                              @NonNull PreferenceGroup group,
                                              @NonNull Display display) {
        final Display.Mode current = display.getMode();
        final Display.Mode[] modes = display.getSupportedModes();
        if (modes == null || modes.length == 0) {
            logDebug(TAG,true, "No supported modes for display: " + display.getDisplayId());
            return;
        }

        final String radioGroup = "display_" + display.getDisplayId();
        for (Display.Mode mode : modes) {
            final String key = mExternalDisplayManager.buildModeKey(display.getDisplayId(), mode);
            final String title = mExternalDisplayManager.buildModeTitle(mode);

            final RadioPreference pref = new RadioPreference(ctx);
            pref.setKey(key);
            pref.setTitle(title);
            pref.setPersistent(false);
            pref.setRadioGroup(radioGroup);
            pref.setLayoutResource(R.layout.preference_reversed_widget);

            boolean isCurrent = mExternalDisplayManager.equalsByIdOrSpec(mode, current);
            pref.setChecked(isCurrent);

            pref.setOnPreferenceClickListener(p -> {
                onDisplayModeClicked((RadioPreference) p, group, display, mode, title);
                return true;
            });

            group.addPreference(pref);
        }
    }

    private void onDisplayModeClicked(@NonNull RadioPreference clicked,
                                      @NonNull PreferenceGroup group,
                                      @NonNull Display display,
                                      @NonNull Display.Mode newMode,
                                      @NonNull String modeTitle) {

        clicked.clearOtherRadioPreferences(group);
        final int displayId = display.getDisplayId();

        // Record the pre-switch mode for rollback
        final Display.Mode originalMode = display.getMode();
        Log.d(TAG, "Switch display " + displayId + " to " + modeTitle);

        mExternalDisplayManager.setUserPreferredDisplayMode(displayId, newMode);
        mRestoreCallback = () -> {
            Log.d(TAG, "Restoring original mode: " + originalMode);
            mExternalDisplayManager.setUserPreferredDisplayMode(displayId, originalMode);
        };

        mHandler.postDelayed(() -> showWarningDialogOnResolutionChange(modeTitle), 1000);
    }

    private void showWarningDialogOnResolutionChange(String nextMode) {
        final CountDownTimer[] timerTask = {null};
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), R.style.CustomAlertDialogBackground);
        builder.setCancelable(false);
        builder.setPositiveButton(
                R.string.adjust_resolution_dialog_ok_msg,
                (dialog, which) -> {
                    timerTask[0].cancel();
                });
        builder.setNegativeButton(
                R.string.adjust_resolution_dialog_cancel_msg,
                (dialog, which) -> {
                    timerTask[0].cancel();
                    mRestoreCallback.run();
                });

        builder.setTitle(getString(R.string.adjust_resolution_dialog_title));
        builder.setMessage(createWarningMessage(nextMode));
        AlertDialog dialog = builder.create();
        dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);

        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                final Button cancelButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
                timerTask[0] = new CountDownTimer(DEFAULT_COUNTDOWN_MILLISECONDS, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        cancelButton.setText(getString(R.string.adjust_resolution_dialog_cancel_msg)
                                .replace("COUNTDOWN_PLACEHOLDER",
                                        String.valueOf(TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) + 1)
                                )
                        );
                    }

                    @Override
                    public void onFinish() {
                        mRestoreCallback.run();
                        dialog.dismiss();
                    }
                };
                timerTask[0].start();
            }
        });
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).requestFocus();
    }

    private String createWarningMessage(String nextMode) {
        String msg;
        if (!mWasDolbyVisionChanged) {
            msg = getString(R.string.adjust_resolution_dialog_desc);
        } else {
            msg = getString(R.string.adjust_resolution_and_disable_dv_dialog_desc);
        }
        return msg.replace("RESOLUTION_PLACEHOLDER", nextMode);
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }
}
