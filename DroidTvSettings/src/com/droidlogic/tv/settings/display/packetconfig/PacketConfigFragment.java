/* Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License
 */

package com.droidlogic.tv.settings.display.packetconfig;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import androidx.preference.Preference;
import com.droidlogic.tv.settings.R;

import com.droidlogic.tv.settings.SettingsPreferenceFragment;

import com.droidlogic.tv.settings.SettingsConstant;
import com.droidlogic.tv.settings.sliceprovider.manager.PacketConfigManager;

public class PacketConfigFragment extends SettingsPreferenceFragment {
    private static final String TAG = "PacketConfigFragment";
    private static final String PREF_OVERSCAN_CONFIG_KEY = "overscan_config_key";
    private static final String PREF_HDMI_DEBUG_KEY = "hdmi_debug_key";
    private static final String PREF_HDMI_DIAGNOSIS_KEY = "hdmi_diagnosis_key";

    private PacketConfigManager mPacketConfigManager;

    public static PacketConfigFragment newInstance() {
        return new PacketConfigFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        mPacketConfigManager = PacketConfigManager.getPacketConfigManager(getActivity());

        setPreferencesFromResource(R.xml.packet_config, null);
        final Preference PREF_OVERSCAN_CONFIG = findPreference(PREF_OVERSCAN_CONFIG_KEY);
        String currentOverscanConfigValue = mPacketConfigManager.getOverscanConfigValue();
        PREF_OVERSCAN_CONFIG.setSummary(getOverscanConfigValueByTitle(currentOverscanConfigValue));
/*
        final Preference PREF_HDMI_DEBUG = findPreference(PREF_HDMI_DEBUG_KEY);
        final Preference PREF_HDMI_DIAGNOSIS = findPreference(hdmi_diagnosis_key);
        PREF_HDMI_DEBUG.setVisible(SettingsConstant.isDevelopmentSettingsEnabled(getContext()));
        PREF_HDMI_DIAGNOSIS.setVisible(SettingsConstant.isDevelopmentSettingsEnabled(getContext()));
*/
    }

    private String getOverscanConfigValueByTitle(String currentOverscanConfigValue) {
        switch (currentOverscanConfigValue) {
            case PacketConfigManager.OVERSCAN_CONFIG_VALUE_NO_DATA:
                return getContext().getString(R.string.overscan_config_no_data_item_title);
            case PacketConfigManager.OVERSCAN_CONFIG_VALUE_OVER_SCAN:
                return getContext().getString(R.string.overscan_config_over_scan_item_title);
            case PacketConfigManager.OVERSCAN_CONFIG_VALUE_UNDER_SCAN:
                return getContext().getString(R.string.overscan_config_under_scan_item_title);
            default:
                Log.d(TAG, "Invalid currentOverscanConfigValue : " + currentOverscanConfigValue);
                return null;
        }
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        super.onPreferenceTreeClick(preference);
/*        if (TextUtils.equals(preference.getKey(), KEY_KEYSTONE)) {
            startExportedActivity(SettingsConstant.PACKAGE_NAME_KEYSTONE, SettingsConstant.ACTIVITY_NAME_KEYSTONE);
        } else if (TextUtils.equals(preference.getKey(), KEY_ADVANCE_SOUND)) {
            startExportedActivity(SettingsConstant.PACKAGE_NAME_SOUNDEFFECT, SettingsConstant.ACTIVITY_NAME_SOUNDEFFECT);
        } else if (TextUtils.equals(preference.getKey(), KEY_TV_EXTRAS)) {
            startExportedActivity(SettingsConstant.PACKAGE_NAME_TV_EXTRAS, SettingsConstant.ACTIVITY_NAME_TV_EXTRAS);
        }*/
        return false;
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }

    private void startExportedActivity(String packageName, String activityName) {
        try {
            Intent intent = new Intent();
            if (TextUtils.equals(activityName, SettingsConstant.ACTIVITY_NAME_TV_EXTRAS)) {
                intent= getActivity().getIntent();
            }
            intent.setClassName(packageName, activityName);
            getActivity().startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Log.d(TAG, "start Activity Error not found: " + activityName);
            return;
        }
    }

}
