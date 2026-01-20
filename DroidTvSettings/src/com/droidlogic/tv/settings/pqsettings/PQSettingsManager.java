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

package com.droidlogic.tv.settings.pqsettings;

import android.content.Context;
import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

import com.droidlogic.app.SystemControlManager;
import com.droidlogic.app.DroidPqManager;
import vendor.amlogic.hardware.systemcontrol.SourceInputParam;

public class PQSettingsManager {
    public static final String TAG = "PQSettingsManager";
    private final int mSave = 1;

    public static final int SBTM_SUPPORT_MODE_GR_DM = 1;
    public static final int SBTM_SUPPORT_MODE_DR_DM = 2;

    SystemControlManager mSystemControlManager;
    DroidPqManager mDroidPqManager;
    public PQSettingsManager (Context context) {
        mSystemControlManager = SystemControlManager.getInstance();
        mDroidPqManager = DroidPqManager.getInstance(context);
    }


    /******************************
     * Picture UI Func
     *****************************/

    public int getBrightnessStatus() {
        int brightness = mDroidPqManager.getBrightness();
        logDebug(TAG, false, "getBrightnessStatus: " + brightness);
        return brightness;
    }

    public void setBrightness(int step) {
        logDebug(TAG, false, "setBrightness: " + step);
        mDroidPqManager.setBrightness(getBrightnessStatus() + step, 1);
    }

    public int getContrastStatus() {
        int contrast = mDroidPqManager.getContrast();
        logDebug(TAG, false, "getContrastStatus: " + contrast);
        return contrast;
    }

    public void setContrast(int step) {
        logDebug(TAG, false, "setContrast: " + step);
        mDroidPqManager.setContrast(getContrastStatus() + step, 1);
    }

    public int getColorStatus() {
        int saturation = mDroidPqManager.getSaturation();
        logDebug(TAG, false, "getColorStatus: " + saturation);
        return saturation;
    }

    public void setColor(int step) {
        logDebug(TAG, false, "setColor: " + step);
        mDroidPqManager.setSaturation(getColorStatus() + step, 1);
    }

    public int getSharpnessStatus() {
        int sharpness = mDroidPqManager.getSharpness();
        logDebug(TAG, false, "getSharpnessStatus: " + sharpness);
        return sharpness;
    }

    public void setSharpness(int step) {
        logDebug(TAG, false, "setSharpness: " + step);
        mDroidPqManager.setSharpness(getSharpnessStatus() + step, 1);
    }

    public int getOsdBrightnessStatus () {
        int value = mDroidPqManager.getOSDBrightness();
        logDebug(TAG, false, "getOsdBrightnessStatus : " + value);
        return value;
    }

    public int getOsdContrastStatus () {
        int value = mDroidPqManager.getOSDContrast();
        logDebug(TAG, false, "getOsdContrastStatus : " + value);
        return value;
    }

    public int getOsdSaturationStatus () {
        int value = mDroidPqManager.getOSDSaturation();
        logDebug(TAG, false, "getOsdSaturationStatus : " + value);
        return value;
    }

    public int getOsdSharpnessStatus () {
        int value = mDroidPqManager.getOsdSharpnessLevel();
        logDebug(TAG, false, "getOsdSharpnessStatus : " + value);
        return value;
    }

    public int getOsdHueStatus () {
        int value = mDroidPqManager.getOSDHue();
        logDebug(TAG, false, "getOsdHueStatus : " + value);
        return value;
    }

    public boolean getOsdSharpnessEnabled() {
        boolean osdSharpEn = mDroidPqManager.getOsdSharpness();
        logDebug(TAG, false, "getOsdSharpnessEnabled: " + osdSharpEn);
        return osdSharpEn;
    }

    public int setOsdSharpnessEnabled(boolean enable) {
        logDebug(TAG, false, "setOsdSharpnessEnabled: " + enable);
        return mDroidPqManager.setOsdSharpness(enable, mSave);
    }

    public int getToneStatus() {
        int hue = mDroidPqManager.getHue();
        logDebug(TAG, false, "getToneStatus: " + hue);
        return hue;
    }

    public void setTone(int step) {
        logDebug(TAG, false, "setTone: " + step);
        mDroidPqManager.setHue(getToneStatus() + step, 1);
    }

    public int getBacklightStatus() {
        int backlight = mDroidPqManager.getBacklight();
        logDebug(TAG, false, "getBacklightStatus: " + backlight);
        return backlight;
    }

    public void setBacklightValue(int value) {
        logDebug(TAG, false, "setBacklightValue: "+ value);
        mDroidPqManager.setBacklight(getBacklightStatus() + value, 1);
    }

    public enum Aspect_Ratio_Mode {
        ASPEC_RATIO_AUTO(0),
        ASPEC_RATIO_43(1),
        ASPEC_RATIO_PANORAMA(2),
        ASPEC_RATIO_FULL_SCREEN(3),
        ASPEC_RATIO_DOT_BY_NOT(4);

        private int val;

        Aspect_Ratio_Mode(int val) {
            this.val = val;
        }

        public int toInt() {
            return this.val;
        }
    }

    public int getAspectRatioStatus() {
        int displayMode = mDroidPqManager.getDisplayMode();
        logDebug(TAG, false, "getAspectRatioStatus:" + displayMode);
        if (displayMode == DroidPqManager.display_mode.DISPLAY_MODE_MODE43.toInt()) {
            return Aspect_Ratio_Mode.ASPEC_RATIO_43.toInt();
        } else if (displayMode == DroidPqManager.display_mode.DISPLAY_MODE_FULL.toInt()) {
            return Aspect_Ratio_Mode.ASPEC_RATIO_PANORAMA.toInt();
        } else if (displayMode == DroidPqManager.display_mode.DISPLAY_MODE_169.toInt()) {
            return Aspect_Ratio_Mode.ASPEC_RATIO_FULL_SCREEN.toInt();
        } else if (displayMode == DroidPqManager.display_mode.DISPLAY_MODE_NOSCALEUP.toInt()) {
            return Aspect_Ratio_Mode.ASPEC_RATIO_DOT_BY_NOT.toInt();
        } else {
            return Aspect_Ratio_Mode.ASPEC_RATIO_AUTO.toInt();
        }
    }

    public int getSBTMStatus() {
        int SBTMStatus = 0;//mSystemControlManager.GetSBTMMode();
        logDebug(TAG, true, "SBTMStatus:" + SBTMStatus);
        return SBTMStatus;
    }

    public void setSBTMStatus(int state) {
        //mSystemControlManager.SetSBTMMode(state);
    }

    public int getSBTMSupportMode() {
        int SBTMSupportMode = 0;//mSystemControlManager.GetSBTMSupportMode();
        logDebug(TAG, true, "SBTMSupportMode:" + SBTMSupportMode);
        return SBTMSupportMode;
    }

    public void setOsdBrightness(int step) {
        logDebug(TAG, false, "setOsdBrightness step : " + step);
        int brightness = mDroidPqManager.getOSDBrightness();
        mDroidPqManager.setOSDBrightness(brightness + step, 1);
    }

    public void setOsdContrast(int step) {
        logDebug(TAG, false, "setOsdContrast step : " + step);
        int contrast = mDroidPqManager.getOSDContrast();
        mDroidPqManager.setOSDContrast(contrast + step, 1);
    }

    public void setOsdSaturation(int step) {
        logDebug(TAG, false, "setOsdSaturation step : " + step);
        int saturation = mDroidPqManager.getOSDSaturation();
        mDroidPqManager.setOSDSaturation(saturation + step, 1);
    }

    public void setOsdSharpness(int step) {
        logDebug(TAG, false, "setOsdSharpness step : " + step);
        int sharpness = mDroidPqManager.getOsdSharpnessLevel();
        mDroidPqManager.setOsdSharpnessLevel(sharpness + step, 1);
    }

    public void setOsdHue(int step) {
        logDebug(TAG, false, "setOsdHue step : " + step);
        int sharpness = mDroidPqManager.getOSDHue();
        mDroidPqManager.setOSDHue(sharpness + step, 1);
    }

    public void setAspectRatio(int mode) {
        logDebug(TAG, false, "setAspectRatio:" + mode);
        if (mode == 0) {
            mDroidPqManager.setDisplayMode(DroidPqManager.display_mode.DISPLAY_MODE_NORMAL, 1);
        } else if (mode == 1) {
            mDroidPqManager.setDisplayMode(DroidPqManager.display_mode.DISPLAY_MODE_MODE43, 1);
        } else if (mode == 2) {
            mDroidPqManager.setDisplayMode(DroidPqManager.display_mode.DISPLAY_MODE_FULL, 1);
        } else if (mode == 3) {
            mDroidPqManager.setDisplayMode(DroidPqManager.display_mode.DISPLAY_MODE_169, 1);
        } else if (mode == 4) {
            mDroidPqManager.setDisplayMode(DroidPqManager.display_mode.DISPLAY_MODE_NOSCALEUP, 1);
        }
    }

    public int getAiColor() {
        int aiColor = mDroidPqManager.getAiColor();
        logDebug(TAG, false, "getAiColor: " + aiColor);
        return aiColor;
    }

    public int setAiColor(int value, int isSave) {
        logDebug(TAG, false, "setAiColor value: " + value + ", isSave: " + isSave);
        return mDroidPqManager.setAiColor(value, isSave);
    }

    public int getAipqModeLevel() {
        int aiPq = mDroidPqManager.getAipqMode();
        logDebug(TAG, false, "getAipqModeLevel: " + aiPq);
        return aiPq;
    }

    public void setAipqModeLevel(int value, int isSave) {
        logDebug(TAG, false, "setAipqModeLevel value: " + value + ", isSave: " + isSave);
        mDroidPqManager.setAipqMode(value, isSave);
    }

    public boolean getAipqInfo(String aipqInfoEnable) {
        return mSystemControlManager.getPropertyBoolean(aipqInfoEnable, false);
    }

    public int getAisrModeLevel() {
        int aiSr = mDroidPqManager.getAisrMode();
        logDebug(TAG, false, "getAisrModeLevel: " + aiSr);
        return aiSr;
    }

    public void setAisrModeLevel(int value, int isSave) {
        logDebug(TAG, false, "setAisrModeLevel value: " + value + ", isSave: " + isSave);
        mDroidPqManager.setAisrMode(value, isSave);
    }

    public int getAisreDemoEnabled() {
        final int AISR_DEMO = 1;
        int demoState = mDroidPqManager.getPQModuleDemoState(AISR_DEMO);
        logDebug(TAG, false, "getAisreDemoEnabled: " + demoState);
        return demoState;
    }

    public int setAisreDemoEnabled(boolean enable) {
        final int AISR_DEMO = 1;
        logDebug(TAG, false, "setMemcDemoEnabled: " + enable);
        return mDroidPqManager.setPQModuleDemoState(AISR_DEMO, enable ? 1 : 0);
    }

    public int getPQModuleDemoAisrWin() {
        int aisrWin = mDroidPqManager.getPQModuleDemoAisrWin();
        logDebug(TAG, false, "getPQModuleDemoAisrWin: " + aisrWin);
        return aisrWin;
    }

    public int setPQModuleDemoAisrWin(int value) {
        logDebug(TAG, false, "setPQModuleDemoAisrWin: " + value);
        return mDroidPqManager.setPQModuleDemoAisrWin(value);
    }


    /******************************
     * Picture Advance UI Func
     *****************************/

    public int getAdvancedColorManagementStatus() {
        int colorBase = mDroidPqManager.getColorBaseMode();
        logDebug(TAG, false, "getAdvancedColorManagementStatus: " + colorBase);
        return colorBase != -1 ? colorBase : 0;
    }

    public void setAdvancedColorManagementStatus(int value) {
        logDebug(TAG, false, "setAdvancedColorManagementStatus:"+value);
        mDroidPqManager.setColorBaseMode(value, 1);
    }

    public int getAdvancedBlackStretchStatus() {
        int blackStretch = mDroidPqManager.getBlackExtensionMode();
        logDebug(TAG, false, "getAdvancedBlackStretchStatus: " + blackStretch);
        return blackStretch;
    }

    public void setAdvancedBlackStretchStatus(int value) {
        logDebug(TAG, false, "setAdvancedBlackStretchStatus:"+ value);
        mDroidPqManager.setBlackExtensionMode(value, 1);
    }

    public int getAdvancedDNLPStatus() {
        int dnlpMode = mDroidPqManager.getDnlpMode();
        logDebug(TAG, false, "getAdvancedDNLPStatus: " + dnlpMode);
        return dnlpMode != -1 ? dnlpMode :0;
    }

    public void setAdvancedDNLPStatus(int value) {
        logDebug(TAG, false, "setAdvancedDNLPStatus:"+value);
        mDroidPqManager.setDnlpMode(value, 1);
    }

    public int getDnrStatus() {
        int nrMode = mDroidPqManager.getNoiseReductionMode();
        logDebug(TAG, false, "getDnrStatus: " + nrMode);
        return nrMode;
    }

    public void setDnr(int mode) {
        logDebug(TAG, false, "setDnr: "+ mode);
        mDroidPqManager.setNoiseReductionMode(mode, 1);
    }

    public int getAdvancedColorSpaceStatus() {
        // Leave blank first, add later
        return 0;
    }

    public void setAdvancedColorSpaceStatus(int value) {
        // Leave blank first, add later
    }

    public int getAdvancedSRStatus() {
        // Leave blank first, add later
        return 0;
    }

    public void setAdvancedSRStatus(int value) {
        // Leave blank first, add later
    }

    public int resetPictureUiSetting() {
        int value = mDroidPqManager.resetCurSrcPqUiSetting();
        return value;
    }


    /******************************
     * Picture Common Func
     *****************************/

    public boolean hasPqCaseFunc(DroidPqManager.PqFuncCase type) {
        boolean isSupported = mDroidPqManager.hasPqCaseFunc(type);
        logDebug(TAG, true, type + ", isSupported:" + isSupported);
        return isSupported;
    }
}
