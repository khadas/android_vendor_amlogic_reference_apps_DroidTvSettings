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

package com.droidlogic.tv.settings.display.outputmode.displaymode.display_1;

import android.content.*;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.annotation.Keep;

import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.RadioPreference;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import com.droidlogic.tv.settings.dialog.ProgressingDialogUtil;
import com.droidlogic.tv.settings.dialog.old.Action;
import com.droidlogic.tv.settings.sliceprovider.manager.DisplayCapabilityManager;
import com.droidlogic.tv.settings.sliceprovider.ueventobserver.SetModeUEventObserver;

import java.util.ArrayList;
import java.util.List;

@Keep
public class Display_1_ResolutionSelectionFragment extends SettingsPreferenceFragment {
    private static final String TAG = "Display_1_ResolutionSelectionFragment";

    private DisplayCapabilityManager mDisplayCapabilityManager;
    private SetModeUEventObserver mSetModeUEventObserver;
    private ProgressingDialogUtil mProgressingDialogUtil;
    private static String curMode;

    RadioPreference prePreference;
    RadioPreference curPreference;

    private IntentFilter mIntentFilter;
    private Context themedContext;
    private Handler mHandler = new Handler(Looper.getMainLooper());
    private Runnable mRestoreCallback = () -> {
    };

    private BroadcastReceiver mIntentReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            mHandler.post(() -> updatePreferenceFragment());
        }
    };

    public static Display_1_ResolutionSelectionFragment newInstance() {
        return new Display_1_ResolutionSelectionFragment();
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        mDisplayCapabilityManager =
                DisplayCapabilityManager.getDisplayCapabilityManagerForMultiTiming(getActivity());
        mProgressingDialogUtil = new ProgressingDialogUtil();
        mIntentFilter = new IntentFilter("android.intent.action.HDMI_PLUGGED");
        updatePreferenceFragment();
        themedContext = getPreferenceManager().getContext();
        getActivity().registerReceiver(mIntentReceiver, mIntentFilter);
    }

    private List<Action> getMainActions() {
        List<Action> actions = new ArrayList<Action>();
        List<String> outputModeValueList = mDisplayCapabilityManager.getDisplayModeListById(1);
        String currentMode = mDisplayCapabilityManager.getCurrentModeById(1);
        Log.i(TAG, "outputModeValueList: " + outputModeValueList);
        for (String outputMode : outputModeValueList) {
            if (outputMode.equals(currentMode)) {
                actions.add(new Action.Builder().key(outputMode)
                        .title(mDisplayCapabilityManager.getTitleByMode(outputMode))
                        .checked(true).build());
            } else {
                actions.add(new Action.Builder().key(outputMode)
                        .title(mDisplayCapabilityManager.getTitleByMode(outputMode))
                        .description("").build());
            }
        }
        return actions;
    }

    @Override
    public void onResume() {
        mSetModeUEventObserver = SetModeUEventObserver.getInstance();
        mSetModeUEventObserver.setOnUEventRunnable(() -> mHandler.post(() -> updatePreferenceFragment()));
        mSetModeUEventObserver.startObserving();
        super.onResume();
    }

    @Override
    public void onPause() {
        if (mSetModeUEventObserver != null) {
            mSetModeUEventObserver.stopObserving();
        }
        super.onPause();
    }

    @Override
    public void onDestroy() {
        if (getActivity() != null && mIntentReceiver != null) {
            try {
                getActivity().unregisterReceiver(mIntentReceiver);
            } catch (IllegalArgumentException e) {
                Log.w(TAG, "Receiver not registered", e);
            }
        }
        mHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        if (preference instanceof RadioPreference) {
            final RadioPreference radioPreference = (RadioPreference) preference;
            radioPreference.clearOtherRadioPreferences(getPreferenceScreen());
            if (radioPreference.isChecked()) {
                String sysCurrentMode = mDisplayCapabilityManager.getCurrentModeById(1);
                String UserPreferredDisplayMode = radioPreference.getKey();
                curMode = UserPreferredDisplayMode; //update currentmode
                String UserPreferredDisplayModeTitle = (String) radioPreference.getTitle();
                curPreference = radioPreference;

                Log.d(TAG, "currentMode:" + sysCurrentMode + "; NewMode:"
                        + UserPreferredDisplayMode + "modeTitle:" + UserPreferredDisplayModeTitle);

                mDisplayCapabilityManager.setResolutionById(UserPreferredDisplayMode, 1);
                mRestoreCallback =
                        () -> {
                            mDisplayCapabilityManager.setResolutionById(sysCurrentMode, 1);
                        };

                radioPreference.setChecked(true);
                String newHdrPolicyTitle = radioPreference.getTitle().toString();
                mProgressingDialogUtil.showWarningDialogOnResolutionChange(themedContext, newHdrPolicyTitle,
                        new ProgressingDialogUtil.DialogCallBackInterface() {
                            @Override
                            public void positiveCallBack() {
                            }

                            @Override
                            public void negativeCallBack() {
                                mRestoreCallback.run();
                            }
                        });
            } else {
                radioPreference.setChecked(true);
            }
        }
        return super.onPreferenceTreeClick(preference);
    }

    /**
     * Display Outputmode list based on RadioPreference style.
     */
    private void updatePreferenceFragment() {
        Log.d(TAG, "update display_1 mode resolution");
        final Context themedContext = getPreferenceManager().getContext();
        final PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(
                themedContext);
        screen.setTitle(R.string.device_display_mode_title);
        setPreferenceScreen(screen);

        final List<Action> InfoList = getMainActions();
        for (final Action Info : InfoList) {
            final String InfoTag = Info.getKey();
            final RadioPreference radioPreference = new RadioPreference(themedContext);
            radioPreference.setKey(InfoTag);
            radioPreference.setPersistent(false);
            radioPreference.setTitle(Info.getTitle());
            radioPreference.setLayoutResource(R.layout.preference_reversed_widget);
            if (Info.isChecked()) {
                radioPreference.setChecked(true);
                curMode = InfoTag;
                prePreference = curPreference = radioPreference;
            }
            screen.addPreference(radioPreference);
        }
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

}
