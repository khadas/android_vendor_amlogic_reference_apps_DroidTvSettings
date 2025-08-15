/*
 * Copyright (c) 2014 Amlogic, Inc. All rights reserved.
 *
 * This source code is subject to the terms and conditions defined in the
 * file 'LICENSE' which is part of this source code package.
 *
 * Description:
 *     AMLOGIC OutputmodeActivity
 */

package com.droidlogic.tv.settings.display.outputmode;

import static android.hardware.display.DisplayManager.EVENT_TYPE_DISPLAY_ADDED;
import static android.hardware.display.DisplayManager.EVENT_TYPE_DISPLAY_CHANGED;
import static android.hardware.display.DisplayManager.EVENT_TYPE_DISPLAY_REMOVED;
import static android.hardware.display.DisplayManager.PRIVATE_EVENT_TYPE_DISPLAY_CONNECTION_CHANGED;
import static android.view.Display.INVALID_DISPLAY;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.hardware.display.DisplayManagerGlobal;
import android.os.Handler;
import android.os.SystemProperties;
import android.view.Display;
import android.view.Gravity;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Locale;

import static com.droidlogic.tv.settings.util.DroidUtils.logDebug;

/**
 * @author Amlgoic
 */
public class ExternalDisplaySettingsConfiguration {

    private static final String TAG = "ExternalDisplaySettingsConfiguration";
    private static final String VIRTUAL_DISPLAY_PACKAGE_NAME_SYSTEM_PROPERTY =
            "persist.demo.userrotation.package_name";

    private static volatile ExternalDisplaySettingsConfiguration mExternalDisplaySettingsConfiguration;
    private Context mContext;
    private DisplayManager mDisplayManager;

    public static ExternalDisplaySettingsConfiguration getExternalDisplaySettingsConfiguration(final Context context) {
        if (mExternalDisplaySettingsConfiguration == null) {
            synchronized (ExternalDisplaySettingsConfiguration.class) {
                if (mExternalDisplaySettingsConfiguration == null) {
                    mExternalDisplaySettingsConfiguration = new ExternalDisplaySettingsConfiguration(context);
                }
            }
        }
        return mExternalDisplaySettingsConfiguration;
    }

    private ExternalDisplaySettingsConfiguration(final Context context) {
        mContext = context;
        mDisplayManager = context.getSystemService(DisplayManager.class);
    }


    public boolean equalsByIdOrSpec(@NonNull Display.Mode mode1, @NonNull Display.Mode mode2) {
        try {
            if (mode1.getModeId() == mode2.getModeId()) {
                return true;
            }
        } catch (Throwable ignored) {}

        return mode2.matches(
                mode1.getPhysicalWidth(),
                mode1.getPhysicalHeight(),
                mode1.getRefreshRate());
    }

    public String buildModeKey(int displayId, Display.Mode mode) {
        return String.format(Locale.US, "%d:%dx%d@%s",
                displayId,
                mode.getPhysicalWidth(),
                mode.getPhysicalHeight(),
                trimRate(mode.getRefreshRate()));
    }

    public String buildModeTitle(Display.Mode mode) {
        return String.format(Locale.US, "%d x %d @ %s",
                mode.getPhysicalWidth(),
                mode.getPhysicalHeight(),
                trimRate(mode.getRefreshRate()));
    }

    public String trimRate(float rate) {
        // 60.0 → "60Hz";59.94 → "59.94Hz"
        final String s = (Math.abs(rate - Math.round(rate)) < 0.01f)
                ? String.valueOf(Math.round(rate))
                : String.format(Locale.US, "%.2f", rate);
        return s + "Hz";
    }

    /**
     * @return all displays including disabled.
     */
    public Display[] getConnectedDisplays() {
        return mDisplayManager.getDisplays();
    }

    private boolean isDisplayAllowed(Display display) {
        return display.getType() == Display.TYPE_EXTERNAL
                || display.getType() == Display.TYPE_OVERLAY
                || isVirtualDisplayAllowed(display);
    }

    private boolean isVirtualDisplayAllowed(@NonNull Display display) {
        var sysProp = SystemProperties.get(VIRTUAL_DISPLAY_PACKAGE_NAME_SYSTEM_PROPERTY);
        return !sysProp.isEmpty() && display.getType() == Display.TYPE_VIRTUAL
                && sysProp.equals(display.getOwnerPackageName());
    }

    /**
     * @param displayId which must be returned
     * @return display object for the displayId, or null if display is not a connected display,
     * the ID was not found, or the ID was invalid
     */
    public Display getDisplay(int displayId) {
        if (displayId == INVALID_DISPLAY) {
            logDebug(TAG,true, "getDisplay: invalid displayId: " + displayId);
            return null;
        }
        var display = mDisplayManager.getDisplay(displayId);
        if (display == null || !isDisplayAllowed(display)) {
            logDebug(TAG,true, "getDisplay: is not allowed displayId: " + displayId);
            return null;
        }
        return display;
    }

    /**
     * Enable connected display.
     */
    public void enableConnectedDisplay(int displayId) {
        mDisplayManager.enableConnectedDisplay(displayId);
    }

    /**
     * Disable connected display.
     */
    public void disableConnectedDisplay(int displayId) {
        mDisplayManager.disableConnectedDisplay(displayId);
    }

    /**
     * Enforce display mode on the given display.
     */
    public void setUserPreferredDisplayMode(int displayId, @NonNull Display.Mode mode) {
        DisplayManagerGlobal.getInstance().setUserPreferredDisplayMode(displayId, mode);
    }

    public void setUserPreferredExternalDisplayMode(int displayId, Display.Mode userSetMode,
                                                    String userSetModeTitle) {
        Display.Mode[] supportedModes = mDisplayManager.getDisplay(displayId).getSupportedModes();

        if (checkUserPreferredMode(supportedModes, userSetMode, userSetModeTitle)) {
            DisplayManagerGlobal.getInstance()
                    .setUserPreferredDisplayMode(displayId, userSetMode);
        } else {
            logDebug(TAG, true, " not supported by the system: " + userSetMode);
        }
    }

    private boolean checkUserPreferredMode(Display.Mode[] modeArr, Display.Mode mode, String userSetMode) {
        for (Display.Mode mode2 : modeArr) {
            if (mode2.matches(mode.getPhysicalWidth(), mode.getPhysicalHeight(), mode.getRefreshRate())) {
                return true;
            }
        }

        logDebug(TAG, true, "matcherMode failed, framework supportedModes: " + Arrays.toString(modeArr));
        showToast(userSetMode);
        return false;
    }

    /**
     * When the switched resolution does not exist in the framework,
     * show comes out with a friendly prompt.
     */
    private void showToast(String userSetMode) {
        Toast toast = Toast.makeText(mContext, userSetMode + " is not supported by the system",
                Toast.LENGTH_LONG);
        toast.setGravity(Gravity.CENTER, 0, 0);
        toast.show();
    }

    /**
     * Register display listener.
     */
    public void registerDisplayListener(@NonNull DisplayManager.DisplayListener listener, @NonNull Handler handler) {
        mDisplayManager.registerDisplayListener(listener, handler, EVENT_TYPE_DISPLAY_ADDED
                        | EVENT_TYPE_DISPLAY_CHANGED | EVENT_TYPE_DISPLAY_REMOVED,
                PRIVATE_EVENT_TYPE_DISPLAY_CONNECTION_CHANGED);
    }

    /**
     * Unregister display listener.
     */
    public void unregisterDisplayListener(@NonNull DisplayManager.DisplayListener listener) {
        mDisplayManager.unregisterDisplayListener(listener);
    }

    public abstract static class DisplayListener implements DisplayManager.DisplayListener {
        @Override
        public void onDisplayAdded(int displayId) {
            update(displayId);
        }

        @Override
        public void onDisplayRemoved(int displayId) {
            update(displayId);
        }

        @Override
        public void onDisplayChanged(int displayId) {
            logDebug(TAG, true, " onDisplayChanged display id: " + displayId);
            update(displayId);
        }

        @Override
        public void onDisplayConnected(int displayId) {
            update(displayId);
        }

        @Override
        public void onDisplayDisconnected(int displayId) {
            update(displayId);
        }

        /**
         * Called from other listener methods to trigger update of the settings page.
         */
        public abstract void update(int displayId);
    }

}


