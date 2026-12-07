package uz.urinboydev.elektronhisoblagich.ui.common;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import java.util.ArrayList;
import java.util.List;

import uz.urinboydev.elektronhisoblagich.R;

public class MonthlyBarChartView extends View {

    public static class BarEntry {
        public final long value;
        public final String label;

        public BarEntry(long value, @NonNull String label) {
            this.value = value;
            this.label = label;
        }
    }

    private final List<BarEntry> entries = new ArrayList<>();
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();

    private float density;
    private float growProgress = 1f;
    private ValueAnimator growAnimator;

    public MonthlyBarChartView(Context context) {
        super(context);
        init(context);
    }

    public MonthlyBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public MonthlyBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(@NonNull Context context) {
        density = context.getResources().getDisplayMetrics().density;
        barPaint.setColor(ContextCompat.getColor(context, R.color.app_accent));

        valuePaint.setColor(ContextCompat.getColor(context, R.color.app_ink));
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setTextSize(12f * density);

        labelPaint.setColor(ContextCompat.getColor(context, R.color.app_muted));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(11.5f * density);

        Typeface bold = ResourcesCompat.getFont(context, R.font.onest_bold);
        Typeface regular = ResourcesCompat.getFont(context, R.font.onest_regular);
        if (bold != null) {
            valuePaint.setTypeface(bold);
        }
        if (regular != null) {
            labelPaint.setTypeface(regular);
        }
    }

    public void setBarColor(@ColorInt int color) {
        barPaint.setColor(color);
        invalidate();
    }

    public void setEntries(@NonNull List<BarEntry> newEntries) {
        entries.clear();
        entries.addAll(newEntries);
        if (growAnimator != null) {
            growAnimator.cancel();
        }
        growProgress = 0f;
        growAnimator = ValueAnimator.ofFloat(0f, 1f);
        growAnimator.setDuration(650L);
        growAnimator.setInterpolator(new DecelerateInterpolator(2f));
        growAnimator.addUpdateListener(anim -> {
            growProgress = (float) anim.getAnimatedValue();
            invalidate();
        });
        growAnimator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (growAnimator != null) {
            growAnimator.cancel();
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (entries.isEmpty()) {
            return;
        }

        int w = getWidth();
        int h = getHeight();
        float topArea = 22f * density;
        float bottomArea = 22f * density;
        float maxBarH = Math.max(16f, h - topArea - bottomArea);

        long maxVal = 1L;
        for (BarEntry e : entries) {
            if (e.value > maxVal) {
                maxVal = e.value;
            }
        }

        int count = entries.size();
        float slotW = w / (float) count;
        float barW = Math.min(44f * density, slotW * 0.62f);
        float radius = 8f * density;

        for (int i = 0; i < count; i++) {
            BarEntry entry = entries.get(i);
            float centerX = slotW * i + slotW / 2f;
            float ratio = entry.value / (float) maxVal;
            float targetH = Math.max(6f * density, ratio * maxBarH);
            float barH = Math.max(4f * density, targetH * growProgress);
            float bottom = h - bottomArea;
            float top = bottom - barH;

            barRect.set(centerX - barW / 2f, top, centerX + barW / 2f, bottom);
            canvas.drawRoundRect(barRect, radius, radius, barPaint);

            if (growProgress > 0.35f) {
                canvas.drawText(String.valueOf(entry.value), centerX, top - 6f * density, valuePaint);
            }
            canvas.drawText(entry.label, centerX, h - 4f * density, labelPaint);
        }
    }
}
