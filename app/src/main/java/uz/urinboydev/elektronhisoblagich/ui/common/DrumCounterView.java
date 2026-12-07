package uz.urinboydev.elektronhisoblagich.ui.common;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.model.TariffCalculator;

public class DrumCounterView extends View {

    private final Paint containerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint digitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF containerRect = new RectF();
    private final RectF cellRect = new RectF();

    private String digits = "00000";
    private float[] currentOffsets = new float[]{0f, 0f, 0f, 0f, 0f};
    private float[] targetOffsets = new float[]{0f, 0f, 0f, 0f, 0f};
    private ValueAnimator animator;

    private float density;
    private int cellCornerPx;
    private int outerCornerPx;
    private int paddingPx;
    private int gapPx;
    private boolean showContainerBackground = true;

    public DrumCounterView(Context context) {
        super(context);
        init(context);
    }

    public DrumCounterView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public DrumCounterView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(@NonNull Context context) {
        density = context.getResources().getDisplayMetrics().density;
        cellCornerPx = Math.round(7f * density);
        outerCornerPx = Math.round(14f * density);
        paddingPx = Math.round(8f * density);
        gapPx = Math.round(4f * density);

        containerPaint.setColor(ContextCompat.getColor(context, R.color.drum_bg));

        digitPaint.setColor(ContextCompat.getColor(context, R.color.drum_ink));
        digitPaint.setTextAlign(Paint.Align.CENTER);
        digitPaint.setTextSize(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 22f, context.getResources().getDisplayMetrics()));
        Typeface mono = ResourcesCompat.getFont(context, R.font.martian_mono_bold);
        if (mono != null) {
            digitPaint.setTypeface(mono);
        }
    }

    public void setShowContainerBackground(boolean show) {
        this.showContainerBackground = show;
        invalidate();
    }

    public void setValue(long value, boolean animate) {
        String padded = TariffCalculator.padReading(value);
        setDigits(padded, animate);
    }

    public void setDigits(@NonNull String newDigits, boolean animate) {
        this.digits = newDigits.isEmpty() ? "00000" : newDigits;
        int count = this.digits.length();
        if (currentOffsets.length != count) {
            currentOffsets = new float[count];
            targetOffsets = new float[count];
        }
        float[] startOffsets = new float[count];
        for (int i = 0; i < count; i++) {
            char ch = this.digits.charAt(i);
            int d = Character.isDigit(ch) ? (ch - '0') : 0;
            startOffsets[i] = animate ? 0f : d;
            targetOffsets[i] = d;
            if (!animate) {
                currentOffsets[i] = d;
            }
        }
        requestLayout();

        if (animator != null) {
            animator.cancel();
        }
        if (!animate) {
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(850L);
        animator.setInterpolator(new DecelerateInterpolator(1.8f));
        animator.addUpdateListener(anim -> {
            float fraction = (float) anim.getAnimatedValue();
            for (int i = 0; i < count; i++) {
                float staggered = Math.min(1f, Math.max(0f, (fraction - i * 0.05f) / (1f - Math.min(0.4f, i * 0.05f))));
                currentOffsets[i] = startOffsets[i] + (targetOffsets[i] - startOffsets[i]) * staggered;
            }
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredHeight = Math.round(62f * density);
        int desiredWidth = Math.round((digits.length() * 44f + (digits.length() - 1) * 4f + 16f) * density);
        int w = resolveSize(desiredWidth, widthMeasureSpec);
        int h = resolveSize(desiredHeight, heightMeasureSpec);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        if (showContainerBackground) {
            containerRect.set(0f, 0f, w, h);
            canvas.drawRoundRect(containerRect, outerCornerPx, outerCornerPx, containerPaint);
        }

        int count = digits.length();
        float pad = showContainerBackground ? paddingPx : 0f;
        float availW = w - pad * 2f - gapPx * (count - 1);
        float maxCellW = 44f * density;
        float cellW = Math.min(maxCellW, Math.max(12f, availW / count));
        float totalCellsW = cellW * count + gapPx * (count - 1);
        float startX = (w - totalCellsW) / 2f;
        float topY = pad;
        float cellH = Math.max(20f, h - pad * 2f);

        int edgeColor = ContextCompat.getColor(getContext(), R.color.drum_cell_edge);
        int centerColor = ContextCompat.getColor(getContext(), R.color.drum_cell_center);

        float textSize = Math.min(22f * density, cellH * 0.48f);
        digitPaint.setTextSize(textSize);
        Paint.FontMetrics fm = digitPaint.getFontMetrics();
        float textBaselineOffset = -(fm.ascent + fm.descent) / 2f;

        for (int i = 0; i < count; i++) {
            float left = startX + i * (cellW + gapPx);
            cellRect.set(left, topY, left + cellW, topY + cellH);

            cellPaint.setShader(new LinearGradient(
                    0f, topY, 0f, topY + cellH,
                    new int[]{edgeColor, centerColor, centerColor, edgeColor},
                    new float[]{0f, 0.45f, 0.55f, 1f},
                    Shader.TileMode.CLAMP
            ));
            canvas.drawRoundRect(cellRect, cellCornerPx, cellCornerPx, cellPaint);

            canvas.save();
            canvas.clipRect(cellRect);

            float offset = i < currentOffsets.length ? currentOffsets[i] : 0f;
            int baseDigit = (int) Math.floor(offset);
            float frac = offset - baseDigit;
            float centerX = left + cellW / 2f;
            float centerY = topY + cellH / 2f + textBaselineOffset;

            String dCurr = String.valueOf(((baseDigit % 10) + 10) % 10);
            String dNext = String.valueOf((((baseDigit + 1) % 10) + 10) % 10);

            canvas.drawText(dCurr, centerX, centerY - frac * cellH, digitPaint);
            if (frac > 0.001f) {
                canvas.drawText(dNext, centerX, centerY + (1f - frac) * cellH, digitPaint);
            }
            canvas.restore();
        }
    }
}
