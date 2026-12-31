package com.android.pensoc;

import android.content.Context;
import android.provider.Settings;

/** User preferences for the stylus battery UI, stored in Settings.System. */
public final class PenSocPrefs {
    /** 1 = always show the status bar battery indicator; 0 = only while the tip touches the screen. */
    public static final String KEY_ALWAYS_SHOW = "pen_always_show_battery";
    /** Low battery alert threshold in percent (one of THRESHOLD_OPTIONS). */
    public static final String KEY_LOW_THRESHOLD = "pen_low_battery_threshold";

    public static final int DEFAULT_ALWAYS_SHOW = 1;
    public static final int DEFAULT_LOW_THRESHOLD = 15;
    public static final int[] THRESHOLD_OPTIONS = {5, 10, 15, 20};

    private PenSocPrefs() {}

    static boolean isValidThreshold(int value) {
        for (int option : THRESHOLD_OPTIONS) {
            if (option == value) return true;
        }
        return false;
    }

    public static boolean isAlwaysShow(Context context) {
        try {
            return Settings.System.getInt(context.getContentResolver(), KEY_ALWAYS_SHOW,
                    DEFAULT_ALWAYS_SHOW) != 0;
        } catch (Throwable t) {
            return DEFAULT_ALWAYS_SHOW != 0;
        }
    }

    public static void setAlwaysShow(Context context, boolean on) {
        try {
            Settings.System.putInt(context.getContentResolver(), KEY_ALWAYS_SHOW, on ? 1 : 0);
        } catch (Throwable t) {
            android.util.Log.w("PenSoc", "setAlwaysShow failed", t);
        }
    }

    public static int getLowThreshold(Context context) {
        try {
            int value = Settings.System.getInt(context.getContentResolver(), KEY_LOW_THRESHOLD,
                    DEFAULT_LOW_THRESHOLD);
            return isValidThreshold(value) ? value : DEFAULT_LOW_THRESHOLD;
        } catch (Throwable t) {
            return DEFAULT_LOW_THRESHOLD;
        }
    }

    public static void setLowThreshold(Context context, int value) {
        if (!isValidThreshold(value)) return;
        try {
            Settings.System.putInt(context.getContentResolver(), KEY_LOW_THRESHOLD, value);
        } catch (Throwable t) {
            android.util.Log.w("PenSoc", "setLowThreshold failed", t);
        }
    }
}
