package com.android.pensoc;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class PenSocBootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        PenSocApp.ensureStarted(context);
    }
}
