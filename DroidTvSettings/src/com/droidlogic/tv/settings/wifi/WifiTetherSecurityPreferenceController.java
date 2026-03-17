package com.droidlogic.tv.settings.wifi;
import android.content.Context;
import android.content.res.Resources;
import android.net.wifi.SoftApConfiguration;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import android.util.Log;

import com.droidlogic.tv.settings.R;

public class WifiTetherSecurityPreferenceController extends WifiTetherBasePreferenceController {

    private static final String PREF_KEY = "wifi_tether_security";

    private final String[] mSecurityEntries;
    private int mSecurityValue;

    public WifiTetherSecurityPreferenceController(Context context,
            OnTetherConfigUpdateListener listener) {
        super(context, listener);
        mSecurityEntries = mContext.getResources().getStringArray(R.array.wifi_tether_security);
    }

    @Override
    public String getPreferenceKey() {
        return PREF_KEY;
    }

    @Override
    public void updateDisplay() {
        final SoftApConfiguration config = mWifiManager.getSoftApConfiguration();
        Log.d("WifiTetherSecurityPreferenceController", "SoftApConfiguration.getSecurityType: " + config.getSecurityType());
        if (config != null && config.getSecurityType() == SoftApConfiguration.SECURITY_TYPE_OPEN) {
            mSecurityValue = SoftApConfiguration.SECURITY_TYPE_OPEN;
        } else if (config != null && config.getSecurityType() == SoftApConfiguration.SECURITY_TYPE_WPA2_PSK) {
            mSecurityValue = SoftApConfiguration.SECURITY_TYPE_WPA2_PSK;
        } else if (config != null && config.getSecurityType() == SoftApConfiguration.SECURITY_TYPE_WPA3_SAE) {
            mSecurityValue = SoftApConfiguration.SECURITY_TYPE_WPA3_SAE;
        }  else if (config != null && config.getSecurityType() == SoftApConfiguration.SECURITY_TYPE_WPA3_SAE_TRANSITION) {
            mSecurityValue = SoftApConfiguration.SECURITY_TYPE_WPA3_SAE;
        }

        final ListPreference preference = (ListPreference) mPreference;
        preference.setSummary(getSummaryForSecurityType(mSecurityValue));
        preference.setValue(String.valueOf(mSecurityValue));
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        mSecurityValue = Integer.parseInt((String) newValue);
        preference.setSummary(getSummaryForSecurityType(mSecurityValue));
        mListener.onTetherConfigUpdated();
        return true;
    }

    public int getSecurityType() {
        return mSecurityValue;
    }

    private String getSummaryForSecurityType(int securityType) {
        if (securityType == SoftApConfiguration.SECURITY_TYPE_OPEN) {
            return mSecurityEntries[2];
        }
        if (securityType == SoftApConfiguration.SECURITY_TYPE_WPA3_SAE) {
            return mSecurityEntries[0];
        }
        // WPA2 PSK
        return mSecurityEntries[1];
    }
}
