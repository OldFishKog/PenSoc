package com.android.pensoc;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.RemoteViews;

public class PenSocWidgetProvider extends AppWidgetProvider {
    private static final int COMPACT_MIN_WIDTH_DP = 110;
    private static final int COMPACT_MIN_HEIGHT_DP = 60;

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        PenSocState st = PenSocState.read();
        for (int id : appWidgetIds) {
            Bundle options = appWidgetManager.getAppWidgetOptions(id);
            appWidgetManager.updateAppWidget(id, buildViews(context, st, isCompact(options)));
        }
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager,
            int appWidgetId, Bundle newOptions) {
        PenSocState st = PenSocState.read();
        appWidgetManager.updateAppWidget(appWidgetId,
                buildViews(context, st, isCompact(newOptions)));
    }

    public static void updateAll(Context context, PenSocState st) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        if (mgr == null) return;
        int[] ids = mgr.getAppWidgetIds(new ComponentName(context, PenSocWidgetProvider.class));
        if (ids == null || ids.length == 0) return;
        for (int id : ids) {
            mgr.updateAppWidget(id, buildViews(context, st, isCompact(mgr.getAppWidgetOptions(id))));
        }
    }

    private static boolean isCompact(Bundle options) {
        if (options == null) return false;
        int minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0);
        return (minW > 0 && minW < COMPACT_MIN_WIDTH_DP) || (minH > 0 && minH < COMPACT_MIN_HEIGHT_DP);
    }

    private static RemoteViews buildViews(Context context, PenSocState st, boolean compact) {
        int layout = compact ? R.layout.widget_pen_small : R.layout.widget_pen;
        RemoteViews v = new RemoteViews(context.getPackageName(), layout);

        v.setTextViewText(R.id.widget_soc, st.isValid() ? (st.soc + "%") : "--");
        boolean active = st.charging || st.present;
        v.setImageViewResource(R.id.widget_icon,
                active ? R.drawable.ic_pen_charge : R.drawable.ic_pen);

        if (!compact) {
            String status;
            if (st.charging) {
                status = context.getString(R.string.status_charging);
            } else if (st.present) {
                status = context.getString(R.string.status_attached);
            } else if (st.isValid()) {
                status = context.getString(R.string.status_idle);
            } else {
                status = context.getString(R.string.status_unknown);
            }
            v.setTextViewText(R.id.widget_status, status);
            v.setProgressBar(R.id.widget_progress, 100,
                    st.isValid() ? Math.max(0, Math.min(100, st.soc)) : 0, false);
        }

        Intent i = new Intent(context, PenSocActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(context, 0, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.widget_root, pi);
        return v;
    }
}
