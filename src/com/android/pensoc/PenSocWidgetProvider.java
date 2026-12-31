package com.android.pensoc;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class PenSocWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        PenSocState st = PenSocState.read();
        RemoteViews views = buildViews(context, st);
        for (int id : appWidgetIds) {
            appWidgetManager.updateAppWidget(id, views);
        }
    }

    public static void updateAll(Context context, PenSocState st) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        if (mgr == null) return;
        int[] ids = mgr.getAppWidgetIds(new ComponentName(context, PenSocWidgetProvider.class));
        if (ids == null || ids.length == 0) return;
        mgr.updateAppWidget(ids, buildViews(context, st));
    }

    private static RemoteViews buildViews(Context context, PenSocState st) {
        RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget_pen);
        v.setTextViewText(R.id.widget_soc, st.isValid() ? (st.soc + "%") : "--");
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
        v.setImageViewResource(R.id.widget_icon,
                (st.charging || st.present) ? R.drawable.ic_pen_charge : R.drawable.ic_pen);
        Intent i = new Intent(context, PenSocActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(context, 0, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.widget_root, pi);
        return v;
    }
}
