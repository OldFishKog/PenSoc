package com.android.pensoc;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Stylus battery page, opened from Settings > Connected devices > Stylus. */
public class PenSocActivity extends Activity {
    private static final int REQ_NOTIFICATIONS = 1;

    private TextView mSoc;
    private TextView mStatus;
    private TextView mHint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final boolean night = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller != null) {
            controller.setSystemBarsAppearance(
                    night ? 0 : WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        // Header row: back arrow + title
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageButton back = new ImageButton(this);
        back.setImageResource(R.drawable.ic_arrow_back);
        back.setBackground(null);
        back.setContentDescription(getString(R.string.back));
        back.setPadding(dp(8), dp(8), dp(8), dp(8));
        back.setOnClickListener(v -> finish());
        header.addView(back);
        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(dp(8), 0, 0, 0);
        header.addView(title);
        root.addView(header, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        mSoc = new TextView(this);
        mSoc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 72);
        mSoc.setTypeface(Typeface.DEFAULT_BOLD);
        mSoc.setGravity(Gravity.CENTER);
        mSoc.setPadding(0, dp(24), 0, 0);
        root.addView(mSoc);

        mStatus = new TextView(this);
        mStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        mStatus.setGravity(Gravity.CENTER);
        mStatus.setPadding(0, dp(8), 0, dp(24));
        root.addView(mStatus);

        mHint = new TextView(this);
        mHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        mHint.setAlpha(0.7f);
        mHint.setGravity(Gravity.CENTER);
        mHint.setText(R.string.page_hint);
        root.addView(mHint);

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        sv.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets in = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout());
            root.setPadding(dp(24) + in.left, dp(16) + in.top, dp(24) + in.right,
                    dp(24) + in.bottom);
            return insets;
        });
        setContentView(sv);
        refresh();
        ensureNotificationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void ensureNotificationPermission() {
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] {Manifest.permission.POST_NOTIFICATIONS},
                    REQ_NOTIFICATIONS);
        }
    }

    private void refresh() {
        PenSocState st = PenSocState.read();
        if (!st.isValid()) {
            mSoc.setText("--");
            mStatus.setText(R.string.status_unknown);
            return;
        }
        mSoc.setText(st.soc + "%");
        String status;
        if (st.charging) {
            status = getString(R.string.status_charging);
        } else if (st.present) {
            status = getString(R.string.status_attached);
        } else {
            status = getString(R.string.status_idle);
        }
        mStatus.setText(status + " · " + getString(R.string.threshold_note, PenSocState.LOW_THRESHOLD));
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics()));
    }
}
