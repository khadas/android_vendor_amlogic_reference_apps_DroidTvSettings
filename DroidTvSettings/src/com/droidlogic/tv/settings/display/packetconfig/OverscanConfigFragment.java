/* Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License
 */

package com.droidlogic.tv.settings.display.packetconfig;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.droidlogic.tv.settings.RadioPreference;
import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import com.droidlogic.tv.settings.dialog.old.Action;
import com.droidlogic.tv.settings.sliceprovider.manager.PacketConfigManager;

import java.util.ArrayList;
import java.util.List;

public class OverscanConfigFragment extends SettingsPreferenceFragment {
    private static final String TAG = "PacketConfigFragment";
    private static OverscanConfigFragment uniqueInstance;
    RadioPreference prePreference;
    RadioPreference curPreference;

    public int preType = 0;
    public int curType = 0;
    private PacketConfigManager mPacketConfigManager;
    private Context themedContext;

    public static OverscanConfigFragment newInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new OverscanConfigFragment();
        }
        return uniqueInstance;
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        mPacketConfigManager = PacketConfigManager.getPacketConfigManager(getActivity());
        themedContext = getPreferenceManager().getContext();
        updatePreferenceFragment(savedInstanceState);
    }

    private void updatePreferenceFragment(Bundle savedInstanceState) {
        final PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(themedContext);
        screen.setTitle(R.string.overscan_config_title);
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
        String currentOverscanConfigValue = mPacketConfigManager.getOverscanConfigValue();

        ArrayList<Action> actions = new ArrayList<Action>();
        actions.add(new Action.Builder()
                .key(PacketConfigManager.OVERSCAN_CONFIG_VALUE_NO_DATA)
                .title(getString(R.string.overscan_config_no_data_item_title))
                .checked(PacketConfigManager.OVERSCAN_CONFIG_VALUE_NO_DATA.equals(currentOverscanConfigValue)).build());

        actions.add(new Action.Builder()
                .key(PacketConfigManager.OVERSCAN_CONFIG_VALUE_OVER_SCAN)
                .title(getString(R.string.overscan_config_over_scan_item_title))
                .checked(PacketConfigManager.OVERSCAN_CONFIG_VALUE_OVER_SCAN.equals(currentOverscanConfigValue)).build());

        actions.add(new Action.Builder()
                .key(PacketConfigManager.OVERSCAN_CONFIG_VALUE_UNDER_SCAN)
                .title(getString(R.string.overscan_config_under_scan_item_title))
                .checked(PacketConfigManager.OVERSCAN_CONFIG_VALUE_UNDER_SCAN.equals(currentOverscanConfigValue)).build());
        return actions;
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        if (preference instanceof RadioPreference) {
            final RadioPreference radioPreference = (RadioPreference) preference;
            radioPreference.clearOtherRadioPreferences(getPreferenceScreen());
            String userSetKey = radioPreference.getKey().toString();
            Log.d(TAG, "radioPreference.getKey: " + userSetKey);
            userSetOverscanConfigValue(userSetKey);
            radioPreference.setChecked(true);
        }

        return super.onPreferenceTreeClick(preference);
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

    private void userSetOverscanConfigValue(String userPreferenceKey) {
        String userPreferenceValue = PacketConfigManager.OVERSCAN_CONFIG_VALUE_NO_DATA;
        if (getPreferenceManager().getContext()
                .getString(R.string.overscan_config_over_scan_item_key)
                .equals(userPreferenceKey)) {
            userPreferenceValue = PacketConfigManager.OVERSCAN_CONFIG_VALUE_OVER_SCAN;
        } else if (getPreferenceManager().getContext()
                .getString(R.string.overscan_config_under_scan_item_key)
                .equals(userPreferenceKey)) {
            userPreferenceValue = PacketConfigManager.OVERSCAN_CONFIG_VALUE_UNDER_SCAN;
        }

        mPacketConfigManager.setOverscanConfigValue(userPreferenceValue);
    }

}
