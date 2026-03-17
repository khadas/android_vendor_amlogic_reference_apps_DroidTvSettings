/*
 * Copyright (C) 2017 The Android Open Source Project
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

package com.droidlogic.tv.settings.wifi;

import android.content.Context;
import android.text.InputType;
import android.util.AttributeSet;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.VisibleForTesting;
import androidx.preference.PreferenceViewHolder;

import com.android.settingslib.CustomEditTextPreference;

/**
 * {@code EditTextPreference} that supports input validation.
 */
public class ValidatedEditTextPreference extends CustomEditTextPreference {
    private static final String TAG = "ValidatedEditTextPref";

    public interface Validator {
        boolean isTextValid(String value);

        default int getErrorResId() {
            return 0;
        }
    }

    private Validator mValidator;
    private boolean mIsPassword;
    private boolean mIsSummaryPassword;

    public ValidatedEditTextPreference(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);
    }

    public void setValidator(Validator v) {
        mValidator = v;
    }

    public Validator getValidator() {
        return mValidator;
    }

    public void setIsPassword(boolean b) {
        mIsPassword = b;
    }

    public boolean isPassword() {
        return mIsPassword;
    }

    public void setIsSummaryPassword(boolean b) {
        mIsSummaryPassword = b;
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        Log.d(TAG, "onBindViewHolder");
        TextView tv = (TextView) holder.findViewById(android.R.id.summary);
        if (tv != null) {
            tv.setInputType(mIsSummaryPassword
                    ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                    : InputType.TYPE_CLASS_TEXT);
        } else {
            Log.w(TAG, "Summary TextView not found");
        }
    }
}
