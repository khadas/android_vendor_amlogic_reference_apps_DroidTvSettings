/* Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License
 */

package com.droidlogic.tv.settings.display.outputmode.displaymode.display_0;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.annotation.Keep;

import com.droidlogic.app.DolbyVisionSettingManager;
import com.droidlogic.app.OutputModeManager;
import com.droidlogic.tv.settings.R;

import com.droidlogic.tv.settings.RadioPreference;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import com.droidlogic.tv.settings.dialog.ProgressingDialogUtil;
import com.droidlogic.tv.settings.dialog.old.Action;
import com.droidlogic.tv.settings.sliceprovider.manager.DisplayCapabilityManager;

import java.util.ArrayList;
import java.util.List;

import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

@Keep
public class Display_0_HdrPriorityFragment extends SettingsPreferenceFragment {
    private static final String TAG = "Display_0_HdrPriorityFragment";
    private static Display_0_HdrPriorityFragment uniqueInstance;
    RadioPreference prePreference;
    RadioPreference curPreference;

    private static final String DOLBY_VISION           = "0";
    private static final String HDR10                  = "1";
    private static final String SDR                    = "2";
    public String preType                              = "0";
    public String curType                              = "0";
    private OutputModeManager mOutputModeManager;
    private DisplayCapabilityManager mDisplayCapabilityManager;
    private DolbyVisionSettingManager mDolbyVisionSettingManager;
    private ProgressingDialogUtil mProgressingDialogUtil;
    private Context themedContext;

    public static Display_0_HdrPriorityFragment newInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new Display_0_HdrPriorityFragment();
        }
        return uniqueInstance;
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        mOutputModeManager = OutputModeManager.getInstance(getActivity());
        mDisplayCapabilityManager = DisplayCapabilityManager.getDisplayCapabilityManager(getActivity());
        mDolbyVisionSettingManager = new DolbyVisionSettingManager((Context) getActivity());
        themedContext = getPreferenceManager().getContext();
        mProgressingDialogUtil = new ProgressingDialogUtil();
        updatePreferenceFragment(savedInstanceState);
    }

    private void updatePreferenceFragment(Bundle savedInstanceState) {
        final PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(themedContext);
        screen.setTitle(R.string.hdr_priority);
        Preference activePref = null;
        final List<Action> hdrInfoList = getActions();
        for (final Action hdrInfo : hdrInfoList) {
            final String hdrTag = hdrInfo.getKey();
            final RadioPreference radioPreference = new RadioPreference(themedContext);
            radioPreference.setKey(hdrTag);
            radioPreference.setPersistent(false);
            radioPreference.setTitle(hdrInfo.getTitle());
            radioPreference.setLayoutResource(R.layout.preference_reversed_widget);

            if (hdrInfo.isChecked()) {
                radioPreference.setChecked(true);
                prePreference = curPreference = radioPreference;
                activePref = radioPreference;
            }
            screen.addPreference(radioPreference);
        }
        if (activePref != null && savedInstanceState == null) {
            scrollToPreference(activePref);
        }
        setPreferenceScreen(screen);
    }

    private ArrayList<Action> getActions() {
        ArrayList<Action> actions = new ArrayList<Action>();
        String mode = mDisplayCapabilityManager.getHdrPriorityById(0);
        boolean displaydebugConfig = true;//mOutputModeManager.isSupportDisplayDebug();
        boolean platformSupportDv = mDolbyVisionSettingManager.isMboxSupportDolbyVision();
        Log.d(TAG,"Current Hdr Priority: " + mode);
        Log.d(TAG,"displaydebugConfig "+ displaydebugConfig);
        logDebug(TAG, true, "platformSupportDv " + platformSupportDv);

        if (platformSupportDv) {
            actions.add(new Action.Builder().key(DOLBY_VISION).title(getString(R.string.dolby_vision))
                    .checked(DOLBY_VISION.equals(mode)).build());
        }
        actions.add(new Action.Builder().key(HDR10).title(getString(R.string.hdr10))
                .checked(HDR10.equals(mode)).build());
        //netflix not display sdr
        if (displaydebugConfig) {
            actions.add(new Action.Builder().key(SDR).title(getString(R.string.sdr))
                .checked(SDR.equals(mode)).build());
        }
        return actions;
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        if (preference instanceof RadioPreference) {
            final RadioPreference radioPreference = (RadioPreference) preference;
            radioPreference.clearOtherRadioPreferences(getPreferenceScreen());
            if (radioPreference.isChecked()) {
                preType = mDisplayCapabilityManager.getHdrPriorityById(0);
                curType = radioPreference.getKey().toString();
                curPreference = radioPreference;

                mDisplayCapabilityManager.setHdrPriorityById(curType, 0);
                String newHdrPriorityTitle = radioPreference.getTitle().toString();
                mProgressingDialogUtil.showWarningDialogOnResolutionChange(themedContext, newHdrPriorityTitle,
                        new ProgressingDialogUtil.DialogCallBackInterface() {
                            @Override
                            public void positiveCallBack() {

                            }
                            @Override
                            public void negativeCallBack() {
                                mDisplayCapabilityManager.setHdrPriorityById(preType, 0);
                                new Handler(Looper.getMainLooper()).postDelayed(
                                        () -> updatePreferenceFragment(null),
                                        500);
                            }
                        });
                curPreference.setChecked(true);
            } else {
                radioPreference.setChecked(true);
            }
        }
        return super.onPreferenceTreeClick(preference);
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }
}
