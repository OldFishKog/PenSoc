package com.android.pensoc;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.PathInterpolator;

/** Material 3 Expressive style switch (52x32dp track, 24dp thumb, springy feel). */
public class M3Switch extends View {
    public interface OnCheckedChangeListener {
        void onCheckedChanged(M3Switch view, boolean isChecked);
    }

    private static final float TRACK_W_DP = 52f;
    private static final float TRACK_H_DP = 32f;
    private static final float THUMB_DP = 24f;
    private static final float THUMB_OFF_DP = 16f;

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mTrackRect = new RectF();
    private final RectF mThumbRect = new RectF();
    private final float mDensity;

    private boolean mChecked;
    private float mProgress; // 0 = off, 1 = on
    private ValueAnimator mAnimator;
    private OnCheckedChangeListener mListener;

    private int mTrackOnColor;
    private int mTrackOffColor;
    private int mOutlineColor;
    private int mThumbOnColor;
    private int mThumbOffColor;

    public M3Switch(Context context) {
        this(context, null);
    }

    public M3Switch(Context context, AttributeSet attrs) {
        super(context, attrs);
        mDensity = getResources().getDisplayMetrics().density;
        mTrackOnColor = context.getColor(R.color.pen_switch_track_on);
        mTrackOffColor = context.getColor(R.color.pen_switch_track_off);
        mOutlineColor = context.getColor(R.color.pen_switch_outline);
        mThumbOnColor = context.getColor(R.color.pen_switch_thumb_on);
        mThumbOffColor = context.getColor(R.color.pen_switch_thumb_off);
        setClickable(true);
        setFocusable(true);
        setContentDescription(context.getString(R.string.always_show_title));
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        mListener = listener;
    }

    public boolean isChecked() {
        return mChecked;
    }

    /** Sets the state without notifying the listener. */
    public void setChecked(boolean checked) {
        if (mChecked == checked) return;
        mChecked = checked;
        if (mAnimator != null) mAnimator.cancel();
        if (isLaidOut()) {
            mAnimator = ValueAnimator.ofFloat(mProgress, checked ? 1f : 0f);
            mAnimator.setDuration(220);
            mAnimator.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
            mAnimator.addUpdateListener(a -> {
                mProgress = (float) a.getAnimatedValue();
                invalidate();
            });
            mAnimator.start();
        } else {
            mProgress = checked ? 1f : 0f;
            invalidate();
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        setChecked(!mChecked);
        if (mListener != null) mListener.onCheckedChanged(this, mChecked);
        performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
        return true;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension((int) dp(TRACK_W_DP), (int) dp(TRACK_H_DP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float trackH = dp(TRACK_H_DP);
        float trackW = Math.min(w, dp(TRACK_W_DP));
        float left = (w - trackW) / 2f;
        float top = (h - trackH) / 2f;
        mTrackRect.set(left, top, left + trackW, top + trackH);

        // Track color blend
        int trackColor = blend(mTrackOffColor, mTrackOnColor, mProgress);
        float radius = trackH / 2f;
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setColor(trackColor);
        canvas.drawRoundRect(mTrackRect, radius, radius, mPaint);

        if (mProgress < 1f) {
            mPaint.setStyle(Paint.Style.STROKE);
            mPaint.setStrokeWidth(dp(2f));
            mPaint.setColor(mOutlineColor);
            float inset = dp(1f);
            mTrackRect.inset(inset, inset);
            canvas.drawRoundRect(mTrackRect, radius - inset, radius - inset, mPaint);
            mTrackRect.inset(-inset, -inset);
        }

        // Thumb
        float thumbD = db(THUMB_OFF_DP, THUMB_DP, mProgress);
        float thumbR = thumbD / 2f;
        float offCx = left + trackH / 2f;
        float onCx = left + trackW - trackH / 2f;
        float cx = offCx + (onCx - offCx) * mProgress;
        float cy = top + trackH / 2f;
        mThumbRect.set(cx - thumbR, cy - thumbR, cx + thumbR, cy + thumbR);
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setColor(blend(mThumbOffColor, mThumbOnColor, mProgress));
        canvas.drawOval(mThumbRect, mPaint);
    }

    private float dp(float v) {
        return v * mDensity;
    }

    private float db(float from, float to, float t) {
        return from + (to - from) * t;
    }

    private static int blend(int a, int b, float t) {
        float it = 1f - t;
        int alpha = Math.round(((a >>> 24) & 0xff) * it + ((b >>> 24) & 0xff) * t);
        int red = Math.round(((a >> 16) & 0xff) * it + ((b >> 16) & 0xff) * t);
        int green = Math.round(((a >> 8) & 0xff) * it + ((b >> 8) & 0xff) * t);
        int blue = Math.round((a & 0xff) * it + (b & 0xff) * t);
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }
}
