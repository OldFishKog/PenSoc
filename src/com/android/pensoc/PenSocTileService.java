package com.android.pensoc;

import android.app.PendingIntent;
import android.content.Intent;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class PenSocTileService extends TileService {
    @Override
    public void onStartListening() {
        super.onStartListening();
        PenSocState st = PenSocState.read();
        Tile t = getQsTile();
        if (t == null) return;
        t.setLabel(getString(R.string.tile_label));
        String sub;
        if (st.isValid()) {
            sub = st.soc + "%";
            if (st.charging) {
                sub += " · " + getString(R.string.status_charging);
            } else if (st.present) {
                sub += " · " + getString(R.string.status_attached);
            }
        } else {
            sub = getString(R.string.status_unknown);
        }
        t.setSubtitle(sub);
        t.setState((st.charging || st.present) ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        Intent i = new Intent(this, PenSocActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(this, 0, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        startActivityAndCollapse(pi);
    }
}
