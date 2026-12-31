package com.android.pensoc;

import android.os.SystemClock;
import android.os.SystemProperties;

/** Snapshot of the stylus battery state published by the pen-soc daemon. */
public final class PenSocState {
    public static final int LOW_THRESHOLD = 15;

    /** 0..100, or -1 when unknown. */
    public final int soc;
    /** Pen attached to the magnetic charger. */
    public final boolean present;
    /** Reverse wireless charging active. */
    public final boolean charging;
    public final long updatedAt;

    public PenSocState(int soc, boolean present, boolean charging) {
        this.soc = soc;
        this.present = present;
        this.charging = charging;
        this.updatedAt = SystemClock.uptimeMillis();
    }

    public boolean isValid() {
        return soc >= 0;
    }

    public boolean isLow() {
        return soc >= 0 && soc <= LOW_THRESHOLD;
    }

    public boolean sameAs(PenSocState o) {
        return o != null && o.soc == soc && o.present == present && o.charging == charging;
    }

    public static PenSocState read() {
        int soc = -1;
        boolean present = false;
        boolean charging = false;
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
        } catch (Throwable t) {
            // Property service not ready yet; treat as unknown.
        }
        return new PenSocState(soc, present, charging);
    }
}
