package com.android.pensoc;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Stylus battery page, opened from Settings > Connected devices > Stylus.
 * Styled with Material 3 Expressive shapes, typography and dynamic (Material You) colors.
 */
public class PenSocActivity extends Activity {
    private static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);
    private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private static final Typeface REGULAR = Typeface.create("sans-serif", Typeface.NORMAL);

    private TextView mSoc;
    private TextView mStatusPill;
    private ProgressBar mProgress;
    private M3Switch mAlwaysShowSwitch;
    private TextView mThresholdValue;

    private int mTextColor;
    private int mTextColorVariant;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applySystemBars();
        mTextColor = color(R.color.pen_on_surface);
        mTextColorVariant = color(R.color.pen_on_surface_variant);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(color(R.color.pen_bg));
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(root, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets in = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout());
            root.setPadding(dp(20) + in.left, dp(10) + in.top, dp(20) + in.right,
                    dp(24) + in.bottom);
            return insets;
        });
        setContentView(scroll);

        root.addView(buildHeader());
        root.addView(buildHero(), marginLp(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 20, 0, 0, 0));
        root.addView(buildSectionTitle(R.string.section_prefs), marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                26, 0, 0, 10));
        root.addView(buildAlwaysShowRow());
        root.addView(buildThresholdRow(), marginLp(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 0, 12, 0, 0));
        root.addView(buildHint(), marginLp(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 16, 0, 0, 0));

        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    // ---------------------------------------------------------------- header

    private View buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageButton back = new ImageButton(this);
        back.setImageResource(R.drawable.ic_arrow_back);
        back.setImageTintList(ColorStateList.valueOf(mTextColor));
        back.setBackgroundResource(R.drawable.pen_icon_button);
        back.setContentDescription(getString(R.string.back));
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setOnClickListener(v -> finish());
        header.addView(back, new LinearLayout.LayoutParams(dp(44), dp(44)));

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        title.setTypeface(BOLD);
        title.setTextColor(mTextColor);
        title.setIncludeFontPadding(false);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.leftMargin = dp(12);
        header.addView(title, tlp);
        return header;
    }

    // ---------------------------------------------------------------- hero

    private View buildHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setBackgroundResource(R.drawable.pen_hero_bg);
        hero.setPadding(dp(24), dp(26), dp(24), dp(26));

        int onHero = color(R.color.pen_on_hero);

        ImageView glyph = new ImageView(this);
        glyph.setImageResource(R.drawable.ic_pen);
        glyph.setImageTintList(ColorStateList.valueOf(onHero));
        glyph.setBackgroundResource(R.drawable.pen_hero_icon_bg);
        glyph.setPadding(dp(14), dp(14), dp(14), dp(14));
        glyph.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        hero.addView(glyph, new LinearLayout.LayoutParams(dp(56), dp(56)));

        TextView caption = new TextView(this);
        caption.setText(R.string.hero_caption);
        caption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        caption.setTypeface(MEDIUM);
        caption.setTextColor(onHero);
        caption.setAlpha(0.85f);
        caption.setLetterSpacing(0.02f);
        caption.setIncludeFontPadding(false);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(12);
        hero.addView(caption, clp);

        mSoc = new TextView(this);
        mSoc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 84);
        mSoc.setTypeface(BOLD);
        mSoc.setTextColor(onHero);
        mSoc.setGravity(Gravity.CENTER);
        mSoc.setIncludeFontPadding(false);
        mSoc.setLetterSpacing(-0.02f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(4);
        hero.addView(mSoc, slp);

        mStatusPill = new TextView(this);
        mStatusPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        mStatusPill.setTypeface(MEDIUM);
        mStatusPill.setTextColor(color(R.color.pen_on_pill));
        mStatusPill.setBackgroundResource(R.drawable.pen_pill);
        mStatusPill.setPadding(dp(16), dp(6), dp(16), dp(6));
        mStatusPill.setIncludeFontPadding(false);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = dp(10);
        hero.addView(mStatusPill, plp);

        mProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        mProgress.setProgressDrawable(getDrawable(R.drawable.pen_progress));
        mProgress.setMax(100);
        LinearLayout.LayoutParams prlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
        prlp.topMargin = dp(20);
        hero.addView(mProgress, prlp);

        return hero;
    }

    // ---------------------------------------------------------------- settings rows

    private View buildSectionTitle(int res) {
        TextView tv = new TextView(this);
        tv.setText(res);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(MEDIUM);
        tv.setTextColor(mTextColorVariant);
        tv.setLetterSpacing(0.08f);
        tv.setPadding(dp(6), 0, 0, 0);
        return tv;
    }

    private LinearLayout newCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(R.drawable.pen_card_ripple);
        card.setPadding(dp(20), dp(18), dp(20), dp(18));
        return card;
    }

    private LinearLayout newRowTexts(int titleRes, int summaryRes) {
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText(titleRes);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(MEDIUM);
        title.setTextColor(mTextColor);
        title.setIncludeFontPadding(false);
        texts.addView(title);

        TextView summary = new TextView(this);
        summary.setText(summaryRes);
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summary.setTypeface(REGULAR);
        summary.setTextColor(mTextColorVariant);
        summary.setLineSpacing(0f, 1.15f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        texts.addView(summary, lp);
        return texts;
    }

    private View buildAlwaysShowRow() {
        LinearLayout card = newCard();
        card.addView(newRowTexts(R.string.always_show_title, R.string.always_show_summary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        mAlwaysShowSwitch = new M3Switch(this);
        mAlwaysShowSwitch.setOnCheckedChangeListener((view, checked) -> {
            PenSocPrefs.setAlwaysShow(this, checked);
            PenSocUi.onSettingsChanged(this);
        });
        LinearLayout.LayoutParams swlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swlp.leftMargin = dp(16);
        card.addView(mAlwaysShowSwitch, swlp);

        card.setOnClickListener(v -> mAlwaysShowSwitch.performClick());
        return card;
    }

    private View buildThresholdRow() {
        LinearLayout card = newCard();

        card.addView(newRowTexts(R.string.threshold_title, R.string.threshold_summary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        mThresholdValue = new TextView(this);
        mThresholdValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        mThresholdValue.setTypeface(BOLD);
        mThresholdValue.setTextColor(color(R.color.pen_on_pill));
        mThresholdValue.setBackgroundResource(R.drawable.pen_pill);
        mThresholdValue.setPadding(dp(14), dp(6), dp(14), dp(6));
        mThresholdValue.setIncludeFontPadding(false);
        mThresholdValue.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vlp.leftMargin = dp(12);
        card.addView(mThresholdValue, vlp);

        ImageView chevron = new ImageView(this);
        chevron.setImageResource(R.drawable.ic_chevron);
        chevron.setImageTintList(ColorStateList.valueOf(mTextColorVariant));
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams chlp = new LinearLayout.LayoutParams(dp(24), dp(24));
        chlp.leftMargin = dp(4);
        card.addView(chevron, chlp);

        card.setOnClickListener(v -> showThresholdDialog());
        return card;
    }

    private View buildHint() {
        TextView hint = new TextView(this);
        hint.setText(R.string.page_hint);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        hint.setTypeface(REGULAR);
        hint.setTextColor(mTextColorVariant);
        hint.setGravity(Gravity.CENTER);
        hint.setLineSpacing(0f, 1.2f);
        return hint;
    }

    // ---------------------------------------------------------------- threshold dialog

    private void showThresholdDialog() {
        final Dialog dialog = new Dialog(this, R.style.PenSocDialogTheme);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundResource(R.drawable.pen_dialog_bg);
        panel.setPadding(dp(24), dp(24), dp(24), dp(20));

        TextView title = new TextView(this);
        title.setText(R.string.threshold_dialog_title);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(BOLD);
        title.setTextColor(mTextColor);
        title.setIncludeFontPadding(false);
        panel.addView(title);

        TextView summary = new TextView(this);
        summary.setText(R.string.threshold_dialog_summary);
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summary.setTypeface(REGULAR);
        summary.setTextColor(mTextColorVariant);
        summary.setLineSpacing(0f, 1.15f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(6);
        panel.addView(summary, slp);

        LinearLayout options = new LinearLayout(this);
        options.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        olp.topMargin = dp(16);
        panel.addView(options, olp);

        final int current = PenSocPrefs.getLowThreshold(this);
        final List<LinearLayout> rows = new ArrayList<>();
        final List<ImageView> radios = new ArrayList<>();
        final int onColor = color(R.color.pen_on_option_selected);
        final int offColor = mTextColor;

        for (int option : PenSocPrefs.THRESHOLD_OPTIONS) {
            final int value = option;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundResource(R.drawable.pen_option_bg);
            row.setPadding(dp(18), 0, dp(18), 0);
            row.setClickable(true);

            TextView label = new TextView(this);
            label.setText(value + "%");
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            label.setTypeface(MEDIUM);
            label.setIncludeFontPadding(false);
            rows.add(row);
            row.addView(label, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            ImageView radio = new ImageView(this);
            radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            radios.add(radio);
            row.addView(radio, new LinearLayout.LayoutParams(dp(24), dp(24)));

            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
            if (options.getChildCount() > 0) rlp.topMargin = dp(6);
            options.addView(row, rlp);

            row.setOnClickListener(v -> {
                for (int i = 0; i < rows.size(); i++) {
                    boolean sel = PenSocPrefs.THRESHOLD_OPTIONS[i] == value;
                    rows.get(i).setSelected(sel);
                    radios.get(i).setImageResource(sel ? R.drawable.pen_radio_on : R.drawable.pen_radio_off);
                    ((TextView) rows.get(i).getChildAt(0)).setTextColor(sel ? onColor : offColor);
                }
                if (value != current) {
                    PenSocPrefs.setLowThreshold(this, value);
                    PenSocUi.onSettingsChanged(this);
                }
                refresh();
                dialog.dismiss();
            });
        }

        // initial selection state
        for (int i = 0; i < rows.size(); i++) {
            boolean sel = PenSocPrefs.THRESHOLD_OPTIONS[i] == current;
            rows.get(i).setSelected(sel);
            radios.get(i).setImageResource(sel ? R.drawable.pen_radio_on : R.drawable.pen_radio_off);
            ((TextView) rows.get(i).getChildAt(0)).setTextColor(sel ? onColor : offColor);
        }

        dialog.setContentView(panel);
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(dp(420), ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }
    }

    // ---------------------------------------------------------------- state

    private void refresh() {
        PenSocState st = PenSocState.read();
        mSoc.setText(st.isValid() ? (st.soc + "%") : "--");
        mProgress.setProgress(st.isValid() ? Math.max(0, Math.min(100, st.soc)) : 0);
        String status;
        if (st.charging) {
            status = getString(R.string.status_charging);
        } else if (st.present) {
            status = getString(R.string.status_attached);
        } else if (st.isValid()) {
            status = getString(R.string.status_idle);
        } else {
            status = getString(R.string.status_unknown);
        }
        mStatusPill.setText(status);
        mAlwaysShowSwitch.setChecked(PenSocPrefs.isAlwaysShow(this));
        mThresholdValue.setText(PenSocPrefs.getLowThreshold(this) + "%");
    }

    private void applySystemBars() {
        boolean night = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller == null) return;
        int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        controller.setSystemBarsAppearance(night ? 0 : mask, mask);
    }

    // ---------------------------------------------------------------- helpers

    private int color(int res) {
        return getColor(res);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private LinearLayout.LayoutParams marginLp(int w, int h, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
        lp.leftMargin = dp(left);
        lp.topMargin = dp(top);
        lp.rightMargin = dp(right);
        lp.bottomMargin = dp(bottom);
        return lp;
    }
}
