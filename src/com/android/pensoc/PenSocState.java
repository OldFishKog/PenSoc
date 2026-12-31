package com.android.pensoc;

import android.os.SystemClock;
import android.os.SystemProperties;

/** Snapshot of the stylus state published by the pen-soc daemon. */
public final class PenSocState {
    /** 0..100, or -1 when unknown. */
    public final int soc;
    /** Pen attached to the magnetic charger. */
    public final boolean present;
    /** Reverse wireless charging active. */
    public final boolean charging;
    /** Pen tip currently in contact with the screen (BTN_TOUCH). */
    public final boolean touching;
    public final long updatedAt;

    public PenSocState(int soc, boolean present, boolean charging, boolean touching) {
        this.soc = soc;
        this.present = present;
        this.charging = charging;
        this.touching = touching;
        this.updatedAt = SystemClock.uptimeMillis();
    }

    public boolean isValid() {
        return soc >= 0 && soc <= 100;
    }

    public boolean isLow(int threshold) {
        return isValid() && soc <= threshold;
    }

    public boolean sameAs(PenSocState o) {
        return o != null && o.soc == soc && o.present == present && o.charging == charging
                && o.touching == touching;
    }

    public static PenSocState read() {
        int soc = -1;
        boolean present = false;
        boolean charging = false;
        boolean touching = false;
        try {
            String s = SystemProperties.get("persist.sys.pen_soc", "-1");
            if (s != null) {
                try {
                    soc = Integer.parseInt(s.trim());
                } catch (NumberFormatException e) {
                    soc = -1;
                }
            }
            if (soc < 0 || soc > 100) soc = -1;
            present = "1".equals(SystemProperties.get("persist.sys.pen_present", "0"));
            charging = "1".equals(SystemProperties.get("persist.sys.pen_charging", "0"));
            touching = "1".equals(SystemProperties.get("persist.sys.pen_touching", "0"));
        } catch (Throwable t) {
            // Property service not ready yet; treat as unknown.
        }
        return new PenSocState(soc, present, charging, touching);
    }
}
