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

package com.droidlogic.tv.settings.sound.mpeg;

import android.annotation.Nullable;
import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.leanback.app.GuidedStepFragment;
import androidx.leanback.widget.GuidanceStylist;
import androidx.leanback.widget.GuidedAction;
import com.droidlogic.tv.settings.R;

import java.util.List;

public class ResetAllActivity extends Activity {

    private static final String TAG = "ResetAllActivity";
    private static final int FINISH_DELAY_TIME = 100;

    /**
     * Support for shutdown-after-reset. If our launch intent has a true value for
     * the boolean extra under the following key, then include it in the intent we
     * use to trigger a factory reset. This will cause us to shut down instead of
     * restart after the reset.
     */
    private static final String SHUTDOWN_INTENT_EXTRA = "shutdown";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            String title = getIntent().getStringExtra("EXTRA_TITLE");
            String desc = getIntent().getStringExtra("EXTRA_DESC");
            GuidedStepFragment.addAsRoot(this, ResetAllFragment.newInstance(title, desc), android.R.id.content);
        }
    }

    public static class ResetAllFragment extends GuidedStepFragment {
        private static final String ARG_TITLE = "arg_title";
        private static final String ARG_DESC = "arg_desc";

        public static ResetAllFragment newInstance(String title, String desc) {
            Bundle args = new Bundle();
            args.putString(ARG_TITLE, title);
            args.putString(ARG_DESC, desc);
            ResetAllFragment fragment = new ResetAllFragment();
            fragment.setArguments(args);
            return fragment;
        }

        @NonNull
        @Override
        public GuidanceStylist.Guidance onCreateGuidance(Bundle savedInstanceState) {
            String title = getArguments().getString(ARG_TITLE);
            String desc = getArguments().getString(ARG_DESC);
            return new GuidanceStylist.Guidance(
                    title,
                    desc,
                    null,
                    getContext().getDrawable(R.drawable.ic_settings_backup_restore_132dp));
        }

        @Override
        public void onCreateActions(@NonNull List<GuidedAction> actions,
                Bundle savedInstanceState) {
            actions.add(new GuidedAction.Builder(getContext())
                    .clickAction(GuidedAction.ACTION_ID_CANCEL)
                    .build());
            actions.add(new GuidedAction.Builder(getContext())
                    .clickAction(GuidedAction.ACTION_ID_OK)
                    .title(getString(R.string.mpeg_reset_ok_title))
                    .build());
        }

        @Override
        public void onGuidedActionClicked(GuidedAction action) {
            if (action.getId() == GuidedAction.ACTION_ID_CANCEL) {
                getActivity().setResult(Activity.RESULT_CANCELED);
            } else if (action.getId() == GuidedAction.ACTION_ID_OK) {
                getActivity().setResult(Activity.RESULT_OK);
            } else {
                Log.e(TAG, "Unknown action clicked");
            }

            Log.e(TAG, "postDelayed finish");
            getView().postDelayed(() -> {
                if (getActivity() != null) {
                    getActivity().finish();
                }
            }, FINISH_DELAY_TIME);
        }
    }
}
