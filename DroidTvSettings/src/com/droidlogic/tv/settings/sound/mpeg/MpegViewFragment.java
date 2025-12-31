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

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceScreen;
import androidx.preference.SeekBarPreference;
import androidx.preference.SwitchPreference;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.droidlogic.tv.settings.R;
import com.droidlogic.tv.settings.SettingsPreferenceFragment;
import com.droidlogic.tv.settings.sound.mpeg.MpegViewFragment.UI_EVENT_TYPE;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @author Amlogic
 */
public class MpegViewFragment extends SettingsPreferenceFragment {

    private static final String TAG = "MpegViewFragment";
    private Preference mResetPreference;
    private MpegManager mManager;
    private ActivityResultLauncher<Intent> resetLauncher;
    private Handler mMainHandler;
    private XPath xpath;
    private String mCurrentUuid;
    private static final float UIMANAGER_VERSION = 11.0f;
    private String viewResetXml = null;

    private static final String PREFS_AUDIO_ELEMENT = "mpeg_audio_element_prefs";
    private static final String PREFS_UUID = "mpeg_uuid_prefs";
    private static final String KEY_LAST_UUID = "last_uuid";

    private static final String PREFIX_PROMINENCE = "prominence_";
    private static final String PREFIX_AZIMUTH = "azimuth_";
    private static final String PREFIX_ELEVATION = "elevation_";
    private static final String PREFIX_SWITCH = "switch_";
    private static final String PREFIX_MUTING = "muting_";

    private SharedPreferences mAudioElementSharedPrefs;
    private SharedPreferences mUuidPrefs;

    private boolean mIsFromCallback = false;

    public enum UI_EVENT_TYPE {
        RESET(0),
        PRESET_SELECTED(30),
        AUDIO_ELEMENT_PROMINENCE_LEVEL_CHANGED(41),
        AUDIO_ELEMENT_AZIMUTH_CHANGED(42),
        AUDIO_ELEMENT_ELEVATION_CHANGED(43),
        AUDIO_ELEMENT_SWITCH_SELECTED(60),
        AUDIO_ELEMENT_SWITCH_MUTING_CHANGED(61),
        AUDIO_ELEMENT_SWITCH_PROMINENCE_LEVEL_CHANGED(62),
        AUDIO_ELEMENT_SWITCH_AZIMUTH_CHANGED(63),
        AUDIO_ELEMENT_SWITCH_ELEVATION_CHANGED(64);

        public final int mValue;

        UI_EVENT_TYPE(int value) {
            this.mValue = value;
        }
    }

    public static MpegViewFragment newInstance() {
        return new MpegViewFragment();
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        PreferenceScreen preferenceScreen = getPreferenceManager().createPreferenceScreen(getContext());
        preferenceScreen.setTitle(R.string.mpeg_view_title);
        setPreferenceScreen(preferenceScreen);
        mAudioElementSharedPrefs = getContext().getSharedPreferences(PREFS_AUDIO_ELEMENT, Context.MODE_PRIVATE);

        mMainHandler = new Handler(Looper.getMainLooper());
        mManager = new MpegManager(getContext());
        mManager.setOnParsedSceneUpdateListener((doc, uuid) -> {
            mMainHandler.post(() -> buildUiFromParsedDoc(doc, uuid, true));
        });

        mUuidPrefs = getContext().getSharedPreferences(PREFS_UUID, Context.MODE_PRIVATE);
        mCurrentUuid = mUuidPrefs.getString(KEY_LAST_UUID, null);

        Document initDoc = mManager.requestInitialAudioScene();
        if (initDoc != null) {
            buildUiFromParsedDoc(initDoc, mManager.getCurrentUuid(), false);
        }

        resetLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Log.d(TAG, "send reset action event");
                        mManager.sendActionEvent(viewResetXml);
                    }
                });

    }

    private void buildUiFromParsedDoc(@NonNull Document doc, @NonNull String uuid, boolean isFromCallback) {
        final PreferenceScreen screen = getPreferenceScreen();
        if (screen == null) {
            Log.e(TAG, "PreferenceScreen is null, skip UI update");
            return;
        }
        screen.removeAll();
        boolean mpegUpdatedFlag = mManager.getMpegUpdatedFlag();
        mIsFromCallback = isFromCallback || mManager.getMpegUpdatedFlag();
        Log.d(TAG, "mCurrentUuid: " + mCurrentUuid + ", mIsFromCallback: " + mIsFromCallback
                + ", mpegUpdatedFlag: " + mpegUpdatedFlag);

        // The update flag is done after reading, and it needs to be returned again to
        // receive the next update
        mManager.setMpegUpdatedFlagDefault();
        if (!uuid.equals(mCurrentUuid)) {
            clearCacheForUuid(mCurrentUuid);
            mCurrentUuid = uuid;
            SharedPreferences prefs = getContext().getSharedPreferences(PREFS_UUID, Context.MODE_PRIVATE);
            prefs.edit().putString(KEY_LAST_UUID, uuid).commit();
        }

        try {
            xpath = XPathFactory.newInstance().newXPath();
            PreferenceCategory subtitleCategory = new PreferenceCategory(getContext());
            subtitleCategory.setTitle(R.string.mpeg_ui_subtitle);
            screen.addPreference(subtitleCategory);

            addPresetSelector(screen, doc);

            Node activePreset = (Node) xpath.evaluate(
                    "//preset[@isActive='true']", doc, XPathConstants.NODE);

            if (activePreset != null) {
                addAudioElementsForPreset(screen, activePreset);
            }

            mResetPreference = new Preference(getContext());
            mResetPreference.setTitle(R.string.mpeg_reset_presets);
            mResetPreference.setOnPreferenceClickListener(preference -> {
                viewResetXml = generateXmlEvent(UI_EVENT_TYPE.RESET, 0, 0f);
                startResetActivity();
                return true;
            });
            screen.addPreference(mResetPreference);

        } catch (XPathExpressionException e) {
            Log.e(TAG, "XPath evaluation error", e);
        }
    }

    private void startResetActivity() {
        Intent intent = new Intent(getContext(), ResetAllActivity.class);
        intent.putExtra("EXTRA_TITLE", getString(R.string.mpeg_reset_view_title));
        intent.putExtra("EXTRA_DESC", getString(R.string.mpeg_reset_view_desc_title));
        resetLauncher.launch(intent);
    }

    private void addPresetSelector(PreferenceScreen screen, Document doc)
            throws XPathExpressionException {

        ListPreference presetPref = new ListPreference(getContext());
        presetPref.setTitle(R.string.mpeg_preset_subtitle);
        presetPref.setKey("mpeg_h_preset_selector");
        presetPref.setSummaryProvider(preference -> {
            ListPreference listPref = (ListPreference) preference;
            CharSequence entry = listPref.getEntry();
            return entry != null ? entry.toString() : "";
        });

        NodeList presetNodes = (NodeList) xpath.evaluate("//preset", doc, XPathConstants.NODESET);
        List<CharSequence> presetNodesEntries = new ArrayList<>();
        List<CharSequence> presetNodesEntryValues = new ArrayList<>();
        String defaultValue = null;

        for (int preset = 0; preset < presetNodes.getLength(); preset++) {
            Node presetNode = presetNodes.item(preset);
            String id = ((Element) presetNode).getAttribute("id");
            // String title = (String) xpath.evaluate(
            // "./customKind/description/text()", presetNode, XPathConstants.STRING);

            String title = null;
            NodeList descriptionNodes = (NodeList) xpath.evaluate(
                    "./customKind/description", presetNode, XPathConstants.NODESET);
            if (descriptionNodes != null && descriptionNodes.getLength() > 0) {
                for (int customKindItem = 0; customKindItem < descriptionNodes.getLength(); customKindItem++) {
                    Element descElement = (Element) descriptionNodes.item(customKindItem);
                    if ("true".equals(descElement.getAttribute("isPreferred"))) {
                        title = descElement.getTextContent();
                        break;
                    }
                }
                if (title == null) {
                    title = ((Element) descriptionNodes.item(0)).getTextContent();
                }
            }
            if (title == null || title.isEmpty()) {
                title = "Preset " + id;
            }

            String eventXml = generateXmlEvent(
                    UI_EVENT_TYPE.PRESET_SELECTED,
                    Integer.parseInt(id),
                    0f);

            presetNodesEntries.add(title);
            presetNodesEntryValues.add(eventXml);

            if ("true".equals(((Element) presetNode).getAttribute("isActive"))) {
                Log.d(TAG, "PresetSelector is active");
                defaultValue = eventXml;
            }
        }

        if (presetNodesEntries.isEmpty()) {
            Preference emptyPref = new Preference(getContext());
            emptyPref.setTitle(R.string.preset_empty);
            emptyPref.setEnabled(false);
            screen.addPreference(emptyPref);
            Log.d(TAG, "addPresetSelector entries null ");
            return;
        }

        Log.d(TAG, "PresetSelector defaultValue:" + defaultValue);
        presetPref.setEntries(presetNodesEntries.toArray(new CharSequence[0]));
        presetPref.setEntryValues(presetNodesEntryValues.toArray(new CharSequence[0]));
        if (defaultValue != null) {
            presetPref.setValue(defaultValue);
        } else if (presetNodesEntryValues.size() > 0) {
            presetPref.setValue(presetNodesEntryValues.get(0).toString());
        }

        presetPref.setOnPreferenceChangeListener((preference, newValue) -> {
            Log.d(TAG, "[onPreferenceTreeClick] preference = " + preference.getKey());

            int index = presetPref.findIndexOfValue((String) newValue);
            Log.d(TAG, "index=" + index + ",newValue=" + newValue);
            mManager.sendActionEvent((String) newValue);
            return true;
        });

        screen.addPreference(presetPref);
    }

    private void addAudioElementsForPreset(PreferenceScreen screen, Node presetNode)
            throws XPathExpressionException {

        NodeList audioNodes = (NodeList) xpath.evaluate(
                "./audioElementSwitch | ./audioElement",
                presetNode, XPathConstants.NODESET);

        for (int element = 0; element < audioNodes.getLength(); element++) {
            Node audioNode = audioNodes.item(element);
            String nodeType = audioNode.getNodeName();
            Log.d(TAG, "nodeType: " + nodeType);
            String elementId = ((Element) audioNode).getAttribute("id");
            // String title = (String) xpath.evaluate(
            // "./customKind/description/text()", audioNode, XPathConstants.STRING);

            String title = null;
            NodeList descriptionNodes = (NodeList) xpath.evaluate(
                    "./customKind/description", audioNode, XPathConstants.NODESET);
            if (descriptionNodes != null && descriptionNodes.getLength() > 0) {
                for (int customKind = 0; customKind < descriptionNodes.getLength(); customKind++) {
                    Element descElement = (Element) descriptionNodes.item(customKind);
                    if ("true".equals(descElement.getAttribute("isPreferred"))) {
                        title = descElement.getTextContent();
                        break;
                    }
                }
                if (title == null) {
                    title = ((Element) descriptionNodes.item(0)).getTextContent();
                }
            }
            if (title == null || title.isEmpty()) {
                title = "AudioElement " + elementId;
            }
            Log.d(TAG, "add elements title: " + title);

            PreferenceCategory audioElementsCategory = new PreferenceCategory(getContext());
            audioElementsCategory.setTitle(title);
            screen.addPreference(audioElementsCategory);

            Log.d(TAG, "add audio element");
            if ("audioElementSwitch".equals(nodeType)) {
                addAudioSwitchElement(audioElementsCategory, audioNode);
            } else {
                addStandardAudioElement(audioElementsCategory, audioNode);
            }
        }
    }

    private void addAudioSwitchElement(PreferenceCategory audioElementsCategory, Node switchNode)
            throws XPathExpressionException {

        String audioSwitchElementId = ((Element) switchNode).getAttribute("id");
        NodeList optionNodes = (NodeList) xpath.evaluate(
                "./audioElements/audioElement", switchNode, XPathConstants.NODESET);

        if (optionNodes == null || optionNodes.getLength() == 0) {
            Log.d(TAG, "optionNodes is null, return");
            return;
        }

        ListPreference audioSwitchElementListPref = new ListPreference(getContext());
        audioSwitchElementListPref.setKey("switch_" + audioSwitchElementId);

        audioSwitchElementListPref.setSummaryProvider(preference -> {
            ListPreference listPref = (ListPreference) preference;
            CharSequence entry = listPref.getEntry();
            return entry != null ? entry.toString() : "";
        });

        List<CharSequence> entries = new ArrayList<>();
        List<CharSequence> entryValues = new ArrayList<>();
        String defaultValue = null;

        for (int switchElement = 0; switchElement < optionNodes.getLength(); switchElement++) {
            Node optionNode = optionNodes.item(switchElement);
            String optionId = ((Element) optionNode).getAttribute("id");
            // String title = (String) xpath.evaluate(
            // "./customKind/description/text()", optionNode, XPathConstants.STRING);

            String title = null;
            NodeList descriptionNodes = (NodeList) xpath.evaluate(
                    "./customKind/description", optionNode, XPathConstants.NODESET);

            if (descriptionNodes != null && descriptionNodes.getLength() > 0) {
                for (int customKind = 0; customKind < descriptionNodes.getLength(); customKind++) {
                    Element descElement = (Element) descriptionNodes.item(customKind);
                    if ("true".equals(descElement.getAttribute("isPreferred"))) {
                        title = descElement.getTextContent();
                        break;
                    }
                }
                if (title == null) {
                    title = ((Element) descriptionNodes.item(0)).getTextContent();
                }
            }
            if (title == null || title.isEmpty()) {
                title = "AudioSwitchElement " + optionId;
            }

            String eventXml = generateXmlEvent(
                    UI_EVENT_TYPE.AUDIO_ELEMENT_SWITCH_SELECTED,
                    Integer.parseInt(audioSwitchElementId),
                    Float.parseFloat(optionId));
            Log.d(TAG, "title: " + title);
            entries.add(title);
            entryValues.add(eventXml);
            if ("true".equals(((Element) optionNode).getAttribute("isActive"))) {
                defaultValue = eventXml;
            }
        }

        String switchCacheKey = PREFIX_SWITCH + mCurrentUuid + "_" + audioSwitchElementId;
        String cachedValue = mAudioElementSharedPrefs.getString(switchCacheKey, null);
        String currentValue = null;
        Log.d(TAG, "audioElementSwitch defaultValue: " + defaultValue);
        if (mIsFromCallback) {
            Log.d(TAG, "audioElementSwitch using XML value from callback and " +
                    "saved switchCacheKey switch: " + defaultValue);
            currentValue = defaultValue;
            mAudioElementSharedPrefs.edit().putString(switchCacheKey, defaultValue).commit();
        } else {
            if (mAudioElementSharedPrefs.contains(switchCacheKey)) {
                currentValue = cachedValue;
                Log.d(TAG, "Using cached value for switch: " + cachedValue);
            } else {
                Log.d(TAG, "audioElementSwitch does not find from SharedPreference, the use of xml value");
                currentValue = defaultValue;
            }
        }

        audioSwitchElementListPref.setEntries(entries.toArray(new CharSequence[0]));
        audioSwitchElementListPref.setEntryValues(entryValues.toArray(new CharSequence[0]));
        if (currentValue != null) {
            audioSwitchElementListPref.setValue(currentValue);
        } else if (entryValues.size() > 0) {
            Log.d(TAG, "There is no active option, use the first one");
            audioSwitchElementListPref.setValue(entryValues.get(0).toString());
        }

        audioSwitchElementListPref.setOnPreferenceChangeListener((preference, newValue) -> {
            Log.d(TAG, "[onPreferenceTreeClick] preference = " + preference.getKey());

            int index = audioSwitchElementListPref.findIndexOfValue((String) newValue);
            Log.d(TAG, "index=" + index + ",newValue=" + newValue);

            mAudioElementSharedPrefs.edit().putString(switchCacheKey, (String) newValue).commit();
            mManager.sendActionEvent((String) newValue);
            return true;
        });
        Log.d(TAG, "add seekbar, audioElement title: ");
        audioElementsCategory.addPreference(audioSwitchElementListPref);

        // processing audioElementSwitch/prominenceLevelProp
        addAudioPropertyForSwitch(audioElementsCategory, switchNode, audioSwitchElementId);
    }

    /**
     * Handle properties under the audioElementSwitch node (e.g.
     * prominenceLevelProp)
     */
    private void addAudioPropertyForSwitch(PreferenceCategory category, Node switchNode, String elementId)
            throws XPathExpressionException {
        int idValue = Integer.parseInt(elementId);

        Log.d(TAG, "addAudioPropertyForSwitch: switchNode name = " + switchNode.getNodeName());

        // prominenceLevelProp
        addAudioProperty(
                category,
                switchNode,
                "prominenceLevelProp",
                UI_EVENT_TYPE.AUDIO_ELEMENT_SWITCH_PROMINENCE_LEVEL_CHANGED,
                getString(R.string.mpeg_prominence_level));

        // azimuthProp
        addAudioProperty(
                category,
                switchNode,
                "azimuthProp",
                UI_EVENT_TYPE.AUDIO_ELEMENT_SWITCH_AZIMUTH_CHANGED,
                getString(R.string.position_left_right));

        // elevationProp
        addAudioProperty(
                category,
                switchNode,
                "elevationProp",
                UI_EVENT_TYPE.AUDIO_ELEMENT_SWITCH_ELEVATION_CHANGED,
                getString(R.string.position_down_up));
    }

    private void addStandardAudioElement(PreferenceCategory audioElementsCategory, Node audioNode)
            throws XPathExpressionException {

        String elementId = ((Element) audioNode).getAttribute("id");
        int idValue = Integer.parseInt(elementId);
        boolean isAudioElementSwitch = "audioElementSwitch".equals(audioNode.getNodeName());

        // Handle volume properties
        addAudioProperty(audioElementsCategory, audioNode, "prominenceLevelProp",
                isAudioElementSwitch ? UI_EVENT_TYPE.AUDIO_ELEMENT_SWITCH_PROMINENCE_LEVEL_CHANGED
                        : UI_EVENT_TYPE.AUDIO_ELEMENT_PROMINENCE_LEVEL_CHANGED,
                getString(R.string.mpeg_prominence_level));

        // Handles azimuth attributes
        addAudioProperty(audioElementsCategory, audioNode, "azimuthProp",
                isAudioElementSwitch ? UI_EVENT_TYPE.AUDIO_ELEMENT_SWITCH_AZIMUTH_CHANGED
                        : UI_EVENT_TYPE.AUDIO_ELEMENT_AZIMUTH_CHANGED,
                getString(R.string.position_left_right));

        // Handle elevation attributes
        addAudioProperty(audioElementsCategory, audioNode, "elevationProp",
                isAudioElementSwitch ? UI_EVENT_TYPE.AUDIO_ELEMENT_SWITCH_ELEVATION_CHANGED
                        : UI_EVENT_TYPE.AUDIO_ELEMENT_ELEVATION_CHANGED,
                getString(R.string.position_down_up));

        // muteProps attributes
        NodeList muteProps = (NodeList) xpath.evaluate(
                "./mutingProp", audioNode, XPathConstants.NODESET);

        if (muteProps.getLength() > 0) {
            Element prop = (Element) muteProps.item(0);
            SwitchPreference mutingSwitchPref = new SwitchPreference(getContext());
            mutingSwitchPref.setKey("muting_prop_" + elementId);
            mutingSwitchPref.setTitle(getString(R.string.mpeg_mute));
            boolean isMuted = Boolean.parseBoolean(prop.getAttribute("val"));

            String mutingCacheKey = PREFIX_MUTING + mCurrentUuid + "_" + elementId;
            boolean cachedValue = mAudioElementSharedPrefs.getBoolean(mutingCacheKey, false);
            if (mIsFromCallback) {
                Log.d(TAG, "mutingProp using XML value from callback and saved mutingCacheKey: " + isMuted);
                mAudioElementSharedPrefs.edit().putBoolean(mutingCacheKey, isMuted).commit();
            } else {
                if (mAudioElementSharedPrefs.contains(mutingCacheKey)) {
                    isMuted = cachedValue;
                    Log.d(TAG, "Using cached muting value for mutingProp: " + cachedValue);
                } else {
                    Log.d(TAG, "muteProps does not find from SharedPreference, the use of xml value");
                }
            }

            mutingSwitchPref.setChecked(isMuted);

            mutingSwitchPref.setOnPreferenceChangeListener((pref, newValue) -> {
                Log.d(TAG, "mutingSwitch OnPreferenceChange, newValue:" + newValue);

                float value = (boolean) newValue ? 1f : 0f;
                String eventXml = generateXmlEvent(
                        UI_EVENT_TYPE.AUDIO_ELEMENT_SWITCH_MUTING_CHANGED,
                        idValue,
                        value);

                mAudioElementSharedPrefs.edit().putBoolean(mutingCacheKey, (Boolean) newValue).commit();
                mManager.sendActionEvent(eventXml);
                return true;
            });
            Log.d(TAG, "add seekbar, title mute");
            audioElementsCategory.addPreference(mutingSwitchPref);
        }
    }

    /**
     * Common attribute processing methods.
     */
    private void addAudioProperty(PreferenceCategory audioElementsCategory, Node audioNode,
            String propName, UI_EVENT_TYPE eventType, String title)
            throws XPathExpressionException {

        Log.d(TAG, "addAudioProperty, propName: " + propName + ", title: " + title);

        String elementId = ((Element) audioNode).getAttribute("id");
        int idValue = Integer.parseInt(elementId);

        NodeList props = (NodeList) xpath.evaluate(
                "./" + propName, audioNode, XPathConstants.NODESET);

        Log.d(TAG, "addAudioProperty: props length = " + props.getLength());
        if (props.getLength() > 0) {
            Element prop = (Element) props.item(0);
            boolean isActionAllowed = Boolean.parseBoolean(prop.getAttribute("isActionAllowed"));
            Log.d(TAG, "addAudioProperty, isActionAllowed: " + isActionAllowed);
            Log.d(TAG, "addAudioProperty: min = " + prop.getAttribute("min")
                    + ", max = " + prop.getAttribute("max")
                    + ", val = " + prop.getAttribute("val"));

            // Resolve attribute values
            float minVal = Float.parseFloat(prop.getAttribute("min"));
            float maxVal = Float.parseFloat(prop.getAttribute("max"));
            float currVal = Float.parseFloat(prop.getAttribute("val"));

            String cacheKey = getAudioPropertyCacheKey(propName, mCurrentUuid, elementId);
            float displayValue;
            if (mIsFromCallback) {
                displayValue = currVal;
                Log.d(TAG, "Using XML value from callback for " + cacheKey + ": " + displayValue);
                saveValueToCache(cacheKey, displayValue);
            } else {
                // Actively fetch and prioritize cached values
                if (mAudioElementSharedPrefs.contains(cacheKey)) {
                    displayValue = mAudioElementSharedPrefs.getFloat(cacheKey, currVal);
                    Log.d(TAG, "Using cached value for " + cacheKey + ": " + displayValue);
                } else {
                    displayValue = currVal;
                    Log.d(TAG, "Using XML value for " + cacheKey + ": " + displayValue);
                }
            }

            int scale = 10;
            boolean isAzimuth = "azimuthProp".equals(propName);
            boolean isElevation = "elevationProp".equals(propName);
            float stepSize = 0f;
            if (isAzimuth) {
                stepSize = 1.5f;
            } else if (isElevation) {
                stepSize = 3f;
            }

            if (isAzimuth || isElevation) {
                float minSteps = (float) Math.ceil(minVal / stepSize);
                float maxSteps = (float) Math.floor(maxVal / stepSize);
                minVal = minSteps * stepSize;
                maxVal = maxSteps * stepSize;
            }

            SeekBarPreference audioElementSwitchSeekBar = new SeekBarPreference(getContext());
            audioElementSwitchSeekBar.setKey("audio_property_" + title);
            audioElementSwitchSeekBar.setTitle(title);
            audioElementSwitchSeekBar.setEnabled(isActionAllowed);
            if (isAzimuth || isElevation) {
                int increment = Math.round(stepSize * scale);
                float dispMin = isAzimuth ? (-maxVal) : minVal;
                float dispMax = isAzimuth ? (-minVal) : maxVal;
                float dispValue = isAzimuth ? (-displayValue) : displayValue;
                int scaledMin = Math.round(dispMin * scale);
                int scaledMax = Math.round(dispMax * scale);
                int scaledValue = Math.round(dispValue * scale);
                if (scaledValue < scaledMin) {
                    scaledValue = scaledMin;
                }
                if (scaledValue > scaledMax) {
                    scaledValue = scaledMax;
                }
                audioElementSwitchSeekBar.setMin(scaledMin);
                audioElementSwitchSeekBar.setMax(scaledMax);
                audioElementSwitchSeekBar.setSeekBarIncrement(increment);
                audioElementSwitchSeekBar.setValue(scaledValue);
            } else {
                audioElementSwitchSeekBar.setMin((int) (minVal));
                audioElementSwitchSeekBar.setMax((int) (maxVal));
                audioElementSwitchSeekBar.setSeekBarIncrement(1);
                audioElementSwitchSeekBar.setValue((int) (displayValue));
            }
            Log.d(TAG, "correction value: min = " + minVal + ", max = " + maxVal + ", stepSize = " + stepSize);

            final float minBound = isAzimuth ? (-maxVal) : minVal;
            final float maxBound = isAzimuth ? (-minVal) : maxVal;

            audioElementSwitchSeekBar.setShowSeekBarValue(false);
            float shownValue = isAzimuth
                    ? (displayValue == 0.0f ? 0.0f : -displayValue)
                    : displayValue;
            audioElementSwitchSeekBar.setSummary(String.format(Locale.US,
                    "Range：%.1f ~ %.1f  |  Current value：%.1f",
                    minBound, maxBound, shownValue));

            audioElementSwitchSeekBar.setOnPreferenceChangeListener((pref, newValue) -> {
                float progress = ((Number) newValue).floatValue();
                float floatValue = (isAzimuth || isElevation) ? (progress / scale) : progress;

                float actualValue = isAzimuth ? (-floatValue) : floatValue;

                // Save to SharedPreferences
                saveValueToCache(cacheKey, actualValue);
                // Send an event
                String eventXml = generateXmlEvent(eventType, idValue, actualValue);
                Log.d(TAG, "Sending MPEG-H event: " + eventXml);
                mManager.sendActionEvent(eventXml);

                String currentChangedValue = String.format(Locale.US, "Range：%.1f ~ %.1f  |  Current value：%.1f",
                        minBound, maxBound, floatValue);
                audioElementSwitchSeekBar.setSummary(currentChangedValue);

                return true;
            });

            Log.d(TAG, "addAudioProperty: adding seekbar for " + propName);
            audioElementsCategory.addPreference(audioElementSwitchSeekBar);
        } else {
            Log.d(TAG, "addAudioProperty: no props found for " + propName);
        }
    }

    private void clearCacheForUuid(String uuid) {
        if (uuid == null) {
            Log.e(TAG, "uuid is null");
            return;
        }

        SharedPreferences.Editor editor = mAudioElementSharedPrefs.edit();
        Log.d(TAG, "AudioElementSharedPrefs getAll: " + mAudioElementSharedPrefs.getAll());
        if (mAudioElementSharedPrefs.getAll() == null) {
            return;
        }

        for (String key : mAudioElementSharedPrefs.getAll().keySet()) {
            if (key.startsWith(PREFIX_PROMINENCE + uuid) ||
                    key.startsWith(PREFIX_AZIMUTH + uuid) ||
                    key.startsWith(PREFIX_ELEVATION + uuid) ||
                    key.startsWith(PREFIX_SWITCH + uuid) ||
                    key.startsWith(PREFIX_MUTING + uuid)) {
                editor.remove(key);
                Log.d(TAG, "Removing cache key: " + key);
            }
        }
        editor.commit();
    }

    private String getAudioPropertyCacheKey(String propName, String uuid, String elementId) {
        if ("prominenceLevelProp".equals(propName)) {
            return PREFIX_PROMINENCE + uuid + "_" + elementId;
        } else if ("azimuthProp".equals(propName)) {
            return PREFIX_AZIMUTH + uuid + "_" + elementId;
        } else if ("elevationProp".equals(propName)) {
            return PREFIX_ELEVATION + uuid + "_" + elementId;
        }
        return null;
    }

    private void saveValueToCache(String cacheKey, float value) {
        if (cacheKey != null) {
            mAudioElementSharedPrefs.edit().putFloat(cacheKey, value).commit();
            Log.d(TAG, "Saved value for " + cacheKey + ": " + value);
        }
    }

    private String generateXmlEvent(UI_EVENT_TYPE type, int paramInt, float paramFloat) {
        return "<ActionEvent uuid=\"" + mCurrentUuid + "\"" +
                " version=\"" + UIMANAGER_VERSION + "\"" +
                " actionType=\"" + type.mValue + "\"" +
                " paramInt=\"" + paramInt + "\"" +
                " paramFloat=\"" + paramFloat + "\" />";
    }

    @Override
    public int getMetricsCategory() {
        return 0;
    }
}