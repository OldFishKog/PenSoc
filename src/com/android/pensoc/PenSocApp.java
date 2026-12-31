package com.android.pensoc;

import android.app.Application;
import android.content.Context;

/** Persistent system app that mirrors the stylus battery state to UI surfaces. */
public class PenSocApp extends Application {
    private static final String TAG = "PenSoc";
    private static final long POLL_MS = 3000;
    private static final long TOUCH_POLL_MS = 150;

    private static volatile Context sAppCtx;
    private static volatile boolean sStarted;

    @Override
    public void onCreate() {
        super.onCreate();
        init(getApplicationContext());
    }

    public static synchronized void ensureStarted(Context context) {
        init(context.getApplicationContext());
    }

    private static synchronized void init(Context appCtx) {
        if (sStarted) return;
        sStarted = true;
        sAppCtx = appCtx;
        Thread t = new Thread(() -> {
            PenSocState last = null;
            while (true) {
                PenSocState st = PenSocState.read();
                if (last == null || !st.sameAs(last)) {
                    last = st;
                    try {
                        PenSocUi.onStateChanged(sAppCtx, st);
                    } catch (Throwable e) {
                        android.util.Log.w(TAG, "onStateChanged failed", e);
                    }
                }
                try {
                    Thread.sleep(POLL_MS);
                } catch (InterruptedException e) {
                    // ignore
                }
            }
        }, "pen-soc-poller");
        t.setDaemon(true);
        t.start();

        // Pen-tip contact (BTN_TOUCH) changes must reach SystemUI quickly so that
        // the "only while touching" status bar mode reacts immediately.
        Thread touchWatcher = new Thread(() -> {
            boolean last = false;
            while (true) {
                boolean touching = "1".equals(
                        android.os.SystemProperties.get("persist.sys.pen_touching", "0"));
                if (touching != last) {
                    last = touching;
                    try {
                        PenSocUi.broadcastState(sAppCtx, PenSocState.read());
                    } catch (Throwable e) {
                        android.util.Log.w(TAG, "touch broadcast failed", e);
                    }
                }
                try {
                    Thread.sleep(TOUCH_POLL_MS);
                } catch (InterruptedException e) {
                    // ignore
                }
            }
        }, "pen-soc-touch");
        touchWatcher.setDaemon(true);
        touchWatcher.start();
    }
}
