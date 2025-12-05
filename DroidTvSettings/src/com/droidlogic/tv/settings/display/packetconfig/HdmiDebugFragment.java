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
import com.droidlogic.tv.settings.SettingsConstant;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import com.droidlogic.tv.settings.sliceprovider.manager.HdmiOptionsContentManager;
import com.droidlogic.tv.settings.sliceprovider.manager.PacketConfigManager;
import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

public class HdmiDebugFragment extends SettingsPreferenceFragment {
    private static final String TAG = "HdmiDebugFragment";
    private static final String HDMI_TX_ENCP_BIST_KEY = "hdmi_tx_encp_bist";
    private static final String SCREEN_CAP_KEY = "screen_cap";

    private HdmiOptionsContentManager mHdmiOptionsContentManager;

    public static HdmiDebugFragment newInstance() {
        return new HdmiDebugFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        mHdmiOptionsContentManager = HdmiOptionsContentManager.getHdmiOptionsContentManager(getActivity());

        setPreferencesFromResource(R.xml.hdmi_debug, null);
        final Preference PREF_HDMI_TX_ENCP_BIST = findPreference(HDMI_TX_ENCP_BIST_KEY);
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        super.onPreferenceTreeClick(preference);
        if (TextUtils.equals(preference.getKey(), HDMI_TX_ENCP_BIST_KEY)) {
            mHdmiOptionsContentManager.setHdmiTxEncpBist();
        } else if (TextUtils.equals(preference.getKey(), SCREEN_CAP_KEY)) {
            mHdmiOptionsContentManager.setScreenCap();
        }
        return false;
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }
}
