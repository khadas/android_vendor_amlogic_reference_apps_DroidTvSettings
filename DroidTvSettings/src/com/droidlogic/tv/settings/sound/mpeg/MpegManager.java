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

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import com.droidlogic.app.MpeghNativeManager;
import com.droidlogic.app.SystemControlManager;

/**
 * MpegManager
 *  Charge:
 * 1. Listen to the underlying XML callbacks
 * 2. Parse the XML to Document
 * 3. Generate the ActionEvent XML and deliver it to the underlying layer
 * @author Amlogic
 */
public class MpegManager {

    private static final String TAG = "MpegManager";

    public static final String SYSTEM_SETTINGS_DEFAULT_AUDIO_LANGUAGE = "eng";
    public static final String SYSTEM_SETTINGS_DEFAULT_LABEL_LANGUAGE = "eng";
    public static final String SYSTEM_SETTINGS_DEFAULT_ACCESSIBILITY_MODE = "0";
    public static final String SYSTEM_SETTINGS_DEFAULT_DRC_EFFECT = "-2";
    public static final String SYSTEM_SETTINGS_DEFAULT_TARGET_DEVICE = "-128.0";
    public static final int SYSTEM_SETTINGS_DEFAULT_DRC_BOOST_FACTOR = 100;
    public static final int SYSTEM_SETTINGS_DEFAULT_DRC_ATTENUATION_FACTOR = 100;
    public static final boolean SYSTEM_SETTINGS_DEFAULT_DRC_ALBUM_MODE = false;

    private static final String PROP_MPEGH_ASI_UPDATE = "persist.vendor.media.audio.mpegh.asi_update";
    private static final String INVALID_UUID = "00000000-0000-0000-0000-000000000000";

    /**
     * The callback interface → UI updates the interface by implementing this interface
     */
    public interface OnParsedSceneUpdateListener {
        void onParsedSceneUpdated(@NonNull Document parsedDoc, @NonNull String uuid);
    }

    private final Context mContext;
    private SystemControlManager mSystemControlManager;
    private final MpeghNativeManager mNativeManager;
    private OnParsedSceneUpdateListener mParsedListener;
    private String mCurrentUuid = "";

    public MpegManager(Context ctx) {
        mContext = ctx.getApplicationContext();
        mNativeManager = MpeghNativeManager.getInstance();
        mSystemControlManager = SystemControlManager.getInstance();
        // Register the underlying XML callback
        mNativeManager.setAudioSceneUpdateListener(xml -> {
            Log.d(TAG, "XML setAudioSceneUpdateListener callback ");
            processXmlAndNotify(xml);
        });
    }

    public String getCurrentUuid() {
        return mCurrentUuid;
    }

    /**
     * Proactively fetching MPEG-H XML (called on first UI entry)
     */
    public Document requestInitialAudioScene() {
        String initialXml = mNativeManager.getXmlSceneInfo();
        Document parsedDoc = null;
        if (initialXml != null && !initialXml.isEmpty()) {
            parsedDoc = parseAudioSceneXml(initialXml);
            if (parsedDoc != null) {
                String uuid = parsedDoc.getDocumentElement().getAttribute("uuid");
                if (uuid != null && !uuid.isEmpty() && !INVALID_UUID.equals(uuid)) {
                    mCurrentUuid = uuid;
                    Log.d(TAG, "CurrentUuid: " + mCurrentUuid);
                    Log.d(TAG, "getXmlSceneInfo: \n" + initialXml);
                } else {
                    Log.w(TAG, "requestInitialAudioScene: invalid uuid, skip return");
                    parsedDoc = null;
                }
            } else {
                Log.w(TAG, "Failed to parse XML,parsedDoc is null");
            }
        } else {
            Log.w(TAG, "requestInitialAudioScene: Mpeg-H manager xml is null");
        }
        return parsedDoc;
    }

    /**
     * Handling the underlying XML → parsing → notification UI
     */
    private void processXmlAndNotify(String xml) {
        Log.d(TAG, "processXmlAndNotify: \n" + xml);
        Document parsedDoc = parseAudioSceneXml(xml);
        if (parsedDoc != null && mParsedListener != null) {
            String uuid = parsedDoc.getDocumentElement().getAttribute("uuid");
            if (uuid != null && !uuid.isEmpty() && !INVALID_UUID.equals(uuid)) {
                mCurrentUuid = uuid;
                mParsedListener.onParsedSceneUpdated(parsedDoc, mCurrentUuid);
            } else {
                Log.w(TAG, "processXmlAndNotify: invalid uuid, skip callback");
            }
        } else if (parsedDoc == null) {
            Log.w(TAG, "Failed to parse XML,parsedDoc is null");
        }
    }

    public void setOnParsedSceneUpdateListener(OnParsedSceneUpdateListener listener) {
        mParsedListener = listener;
    }

    /**
     * Parse XML
     */
    private Document parseAudioSceneXml(String xmlContent) {
        try {
            // Use a DOM parser to ensure compatibility with older devices
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // Added namespace support
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();

            // Use a more efficient StringReader
            InputSource source = new InputSource(new StringReader(xmlContent));
            Document doc = builder.parse(source);
            // Standardize document structure
            doc.getDocumentElement().normalize();
            return doc;
        } catch (Exception e) {
            Log.e(TAG, "MPEG-H XML parsing failed", e);
            return null;
        }
    }

    /**
     * UI calls → generate XML → to deliver to the bottom layer
     */
    public void sendActionEvent(String eventXml) {
        Log.d(TAG, "eventXml: " + eventXml);
        if (eventXml == null || mCurrentUuid.isEmpty()) {
            Log.w(TAG, "sendMpeghAction: UUID is null, Unable to send ActionEvent");
            return;
        }
        mNativeManager.setActionEvent(eventXml);
    }

    public boolean getMpegUpdatedFlag(){
        String mpegAsiUpdate = mSystemControlManager.getProperty(PROP_MPEGH_ASI_UPDATE);
        Log.d(TAG, "mpegAsiUpdate: " + mpegAsiUpdate);
        return "1".equals(mpegAsiUpdate);
    }

    public void setMpegUpdatedFlagDefault(){
        mSystemControlManager.setProperty(PROP_MPEGH_ASI_UPDATE, "0");
    }

    public void systemReset() {
        setAudioLanguage(SYSTEM_SETTINGS_DEFAULT_AUDIO_LANGUAGE);
        setLabelLanguage(SYSTEM_SETTINGS_DEFAULT_LABEL_LANGUAGE);
        setAccessibilityMode(SYSTEM_SETTINGS_DEFAULT_ACCESSIBILITY_MODE);
        setTargetDevice(SYSTEM_SETTINGS_DEFAULT_TARGET_DEVICE);
        setDrcMode(SYSTEM_SETTINGS_DEFAULT_DRC_EFFECT);
        setDrcBoostFactor(SYSTEM_SETTINGS_DEFAULT_DRC_BOOST_FACTOR);
        setDrcAttenuationFactor(SYSTEM_SETTINGS_DEFAULT_DRC_ATTENUATION_FACTOR);
        setDrcAlbumModeEnabled(SYSTEM_SETTINGS_DEFAULT_DRC_ALBUM_MODE);
        mNativeManager.setSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_RESET, "");
    }

    public String getAudioLanguage() {
        String audioLanguage = mNativeManager.getSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_AUDIO_LANGUAGE_SELECTED);
        if (audioLanguage == null || audioLanguage.trim().isEmpty()) {
            Log.d(TAG, "audioLanguage is null");
            return SYSTEM_SETTINGS_DEFAULT_AUDIO_LANGUAGE;
        }
        Log.d(TAG, "audioLanguage:" + audioLanguage);
        return audioLanguage;
    }

    public void setAudioLanguage(String prefValue) {
        Log.d(TAG, "setAudioLanguage, prefValue:" + prefValue);
        mNativeManager.setSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_AUDIO_LANGUAGE_SELECTED, prefValue);
    }

    public String getLabelLanguage() {
        String labelLanguage = mNativeManager.getSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_INTERFACE_LANGUAGE_SELECTED);
        if (labelLanguage == null || labelLanguage.trim().isEmpty()) {
            Log.d(TAG, "labelLanguage is null");
            return SYSTEM_SETTINGS_DEFAULT_LABEL_LANGUAGE;
        }
        Log.d(TAG, "labelLanguage:" + labelLanguage);
        return labelLanguage;
    }

    public void setLabelLanguage(String prefValue) {
        Log.d(TAG, "setLabelLanguage, prefValue:" + prefValue);
        mNativeManager.setSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_INTERFACE_LANGUAGE_SELECTED, prefValue);
    }

    public String getAccessibilityMode() {
        String accessibilityMode = mNativeManager.getSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_ACCESSIBILITY_PREFERENCE);
        if (accessibilityMode == null || accessibilityMode.trim().isEmpty()) {
            Log.d(TAG, "accessibilityMode is null");
            return SYSTEM_SETTINGS_DEFAULT_ACCESSIBILITY_MODE;
        }
        Log.d(TAG, "accessibilityMode:" + accessibilityMode);
        return accessibilityMode;
    }

    public void setAccessibilityMode(String prefValue) {
        Log.d(TAG, "setAccessibilityMode, prefValue:" + prefValue);
        mNativeManager.setSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_ACCESSIBILITY_PREFERENCE, prefValue);
    }

    public String getTargetDevice() {
        String targetDevice = mNativeManager.getSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_TARGET_LOUDNESS);
        if (targetDevice == null || targetDevice.trim().isEmpty()) {
            Log.d(TAG, "targetDevice is null");
            return SYSTEM_SETTINGS_DEFAULT_TARGET_DEVICE;
        }
        Log.d(TAG, "targetDevice:" + targetDevice);
        return targetDevice;
    }

    public void setTargetDevice(String prefValue) {
        Log.d(TAG, "setTargetDevice, prefValue:" + prefValue);
        mNativeManager.setSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_TARGET_LOUDNESS, prefValue);
    }

    public String getDrcMode() {
        String drcMode = mNativeManager.getSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_DRC_SELECTED);
        if (drcMode == null || drcMode.trim().isEmpty()) {
            Log.d(TAG, "drcMode is null");
            return SYSTEM_SETTINGS_DEFAULT_DRC_EFFECT;
        }
        Log.d(TAG, "drcMode:" +drcMode);
        return drcMode;
    }

    public void setDrcMode(String prefValue) {
        Log.d(TAG, "setDrcMode, prefValue:" + prefValue);
        mNativeManager.setSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_DRC_SELECTED, prefValue);
    }

    public int getDrcBoostFactor() {
        String drcMode = mNativeManager.getSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_DRC_BOOST);
        if (drcMode == null || drcMode.trim().isEmpty()) {
            Log.d(TAG, "DrcBoostFactor is null");
            return SYSTEM_SETTINGS_DEFAULT_DRC_BOOST_FACTOR;
        }
        Log.d(TAG, "DrcBoostFactor:" +drcMode);
        try {
            double value = Double.parseDouble(drcMode);
            return (int) Math.round(value * 100);
        } catch (NumberFormatException e) {
            Log.e(TAG, "Failed to parse DrcBoostFactor: " + drcMode, e);
            return SYSTEM_SETTINGS_DEFAULT_DRC_BOOST_FACTOR;
        }
    }

    public void setDrcBoostFactor(int prefValue) {
        String formattedValue = String.format("%.2f", prefValue / 100.0);
        Log.d(TAG, "setDrcBoostFactor, prefValue:" + prefValue +
                " formattedValue:" + formattedValue);
        mNativeManager.setSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_DRC_BOOST, formattedValue);
    }

    public int getDrcAttenuationFactor() {
        String drcMode = mNativeManager.getSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_DRC_COMPRESS);
        if (drcMode == null || drcMode.trim().isEmpty()) {
            Log.d(TAG, "DCAttenuationFactor is null");
            return SYSTEM_SETTINGS_DEFAULT_DRC_ATTENUATION_FACTOR;
        }
        Log.d(TAG, "DCAttenuationFactor:" +drcMode);
        try {
            double value = Double.parseDouble(drcMode);
            return (int) Math.round(value * 100);
        } catch (NumberFormatException e) {
            Log.e(TAG, "Failed to parse DCAttenuationFactor: " + drcMode, e);
            return SYSTEM_SETTINGS_DEFAULT_DRC_ATTENUATION_FACTOR;
        }
    }

    public void setDrcAttenuationFactor(int prefValue) {
        String formattedValue = String.format("%.2f", prefValue / 100.0);
        Log.d(TAG, "setDRCAttenuationFactor, prefValue:" + prefValue +
                " formattedValue:" + formattedValue);
        mNativeManager.setSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_DRC_COMPRESS, formattedValue);
    }

    public boolean isDrcAlbumModeEnabled() {
        String drcAlbumMode = mNativeManager.getSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_ALBUM_MODE);
        if (drcAlbumMode == null || drcAlbumMode.trim().isEmpty()) {
            Log.d(TAG, "DCAttenuationFactor is null");
            return SYSTEM_SETTINGS_DEFAULT_DRC_ALBUM_MODE;
        }
        Log.d(TAG, "DCAttenuationFactor:" +drcAlbumMode);
        return "true".equalsIgnoreCase(drcAlbumMode.trim());
    }

    public void setDrcAlbumModeEnabled(boolean prefValue) {
        String stringValue = String.valueOf(prefValue);
        Log.d(TAG, "setDrcAlbumModeEnabled, prefValue:" + prefValue +
                " stringValue:" + stringValue);
        mNativeManager.setSystemConfig(
                MpeghNativeManager.SYSTEM_CMD_ALBUM_MODE, stringValue);
    }
}
