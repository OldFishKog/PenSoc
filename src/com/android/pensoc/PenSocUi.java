package com.android.pensoc;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/** Fans the stylus state out to notifications, widget, QS tile and SystemUI. */
public final class PenSocUi {
    public static final String ACTION_PEN_STATE_CHANGED = "com.android.pensoc.action.PEN_STATE_CHANGED";
    public static final String EXTRA_SOC = "soc";
    public static final String EXTRA_PRESENT = "present";
    public static final String EXTRA_CHARGING = "charging";
    public static final String EXTRA_TOUCHING = "touching";

    private static final String CHANNEL_ID = "pen_soc";
    private static final int NOTIF_LOW = 1;
    private static final int NOTIF_CHARGING = 2;

    private PenSocUi() {}

    public static void onStateChanged(Context context, PenSocState st) {
        broadcastState(context, st);
        PenSocWidgetProvider.updateAll(context, st);
        updateNotifications(context, st);
    }

    /** Called when a preference changed (threshold / always-show): refresh UI + notifications. */
    public static void onSettingsChanged(Context context) {
        PenSocState st = PenSocState.read();
        broadcastState(context, st);
        PenSocWidgetProvider.updateAll(context, st);
        updateNotifications(context, st);
    }

    public static void broadcastState(Context context, PenSocState st) {
        Intent i = new Intent(ACTION_PEN_STATE_CHANGED)
                .putExtra(EXTRA_SOC, st.soc)
                .putExtra(EXTRA_PRESENT, st.present)
                .putExtra(EXTRA_CHARGING, st.charging)
                .putExtra(EXTRA_TOUCHING, st.touching)
                .setPackage("com.android.systemui");
        try {
            context.sendBroadcast(i);
        } catch (Throwable e) {
            android.util.Log.w("PenSoc", "broadcast failed", e);
        }
    }

    private static NotificationManager nm(Context c) {
        return c.getSystemService(NotificationManager.class);
    }

    private static void ensureChannel(Context c) {
        NotificationManager m = nm(c);
        if (m == null) return;
        if (m.getNotificationChannel(CHANNEL_ID) != null) return;
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                c.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW);
        ch.setDescription(c.getString(R.string.notif_channel_desc));
        ch.setShowBadge(false);
        m.createNotificationChannel(ch);
    }

    private static PendingIntent contentIntent(Context c) {
        Intent i = new Intent(c, PenSocActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(c, 0, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private static void updateNotifications(Context c, PenSocState st) {
        NotificationManager m = nm(c);
        if (m == null) return;
        ensureChannel(c);
        final int threshold = PenSocPrefs.getLowThreshold(c);
        final int progress = st.isValid() ? st.soc : 0;

        if (st.isLow(threshold)) {
            Notification n = new Notification.Builder(c, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_pen)
                    .setContentTitle(c.getString(R.string.notif_low_title))
                    .setContentText(c.getString(R.string.notif_low_text, st.soc))
                    .setContentIntent(contentIntent(c))
                    .setProgress(100, progress, false)
                    .setAutoCancel(true)
                    .setCategory(Notification.CATEGORY_STATUS)
                    .setVisibility(Notification.VISIBILITY_PUBLIC)
                    .build();
            m.notify(NOTIF_LOW, n);
        } else {
            m.cancel(NOTIF_LOW);
        }

        if (st.present || st.charging) {
            String title = st.charging ? c.getString(R.string.notif_charging_title)
                    : c.getString(R.string.notif_present_title);
            String text = st.isValid() ? c.getString(R.string.notif_charging_text, st.soc)
                    : c.getString(R.string.notif_charging_text_unknown);
            Notification n = new Notification.Builder(c, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_pen)
                    .setContentTitle(title)
                    .setContentText(text)
                    .setContentIntent(contentIntent(c))
                    .setProgress(100, progress, false)
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setCategory(Notification.CATEGORY_STATUS)
                    .setVisibility(Notification.VISIBILITY_PUBLIC)
                    .build();
            m.notify(NOTIF_CHARGING, n);
        } else {
            m.cancel(NOTIF_CHARGING);
        }
    }
}
