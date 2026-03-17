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

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.preference.Preference;

public class ValidatedEditTextDialogFragment extends DialogFragment {
    private static final String TAG = "ValidatedEditTextDialogFragment";
    public static final String ARG_KEY = "key";
    private ValidatedEditTextPreference pref;

    public static ValidatedEditTextDialogFragment newInstance(String key) {
        ValidatedEditTextDialogFragment f = new ValidatedEditTextDialogFragment();
        Bundle b = new Bundle();
        b.putString(ARG_KEY, key);
        f.setArguments(b);
        return f;
    }

    public void setPreference(ValidatedEditTextPreference p) {
        pref = p;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle saved) {
        Log.d(TAG, "onCreateDialog");
        Context ctx = requireContext();
        EditText edit = new EditText(ctx);
        edit.setText(pref.getText());
        edit.setSelection(edit.length());
        edit.setSingleLine();

        edit.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                Log.d(TAG, "IME_ACTION_DONE triggered");
                String value = edit.getText().toString();
                // Only commit and dismiss when input is valid; do nothing if invalid (keep
                // dialog open)
                if (pref.getValidator() == null || pref.getValidator().isTextValid(value)) {
                    if (pref.callChangeListener(value)) {
                        pref.setText(value);
                    }
                    dismiss();
                }
                return true;
            }
            Log.d(TAG, "IME_ACTION_DONE not focus");
            return false;
        });

        if (pref.isPassword()) {
            edit.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        }

        if (pref.getValidator() != null) {
            edit.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int a, int b, int c) {
                }

                @Override
                public void onTextChanged(CharSequence s, int a, int b, int c) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    AlertDialog dlg = (AlertDialog) getDialog();
                    if (dlg != null) {
                        boolean valid = pref.getValidator().isTextValid(s.toString());
                        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(valid);
                        if (!valid) {
                            int errorResId = pref.getValidator().getErrorResId();
                            if (errorResId != 0) {
                                Toast.makeText(requireContext(), errorResId, Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
            });
        }

        AlertDialog dlg = new AlertDialog.Builder(ctx)
                .setTitle(pref.getDialogTitle())
                .setView(edit)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    if (edit != null && pref != null) {
                        String v = edit.getText().toString();
                        if (pref.callChangeListener(v)) {
                            pref.setText(v);
                        } else {
                            Log.w(TAG, "ChangeListener rejected input");
                        }
                    } else {
                        Log.e(TAG, "edit or pref is null");
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        // Hide keyboard initially:
        dlg.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

        return dlg;
    }
}