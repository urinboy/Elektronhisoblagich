package uz.urinboydev.elektronhisoblagich.ui.common;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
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
    private final Paint containerStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flapTopPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flapBottomPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flapStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint seamPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hingePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint digitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint kasrBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint kasrStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint kasrSeamPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint kasrDigitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unitPrimaryPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unitSecondaryPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF containerRect = new RectF();
    private final RectF cellRect = new RectF();
    private final RectF kasrRect = new RectF();

    private String digits = "00000";
    private String unitText = "";
    private float[] currentOffsets = new float[]{0f, 0f, 0f, 0f, 0f};
    private float[] targetOffsets = new float[]{0f, 0f, 0f, 0f, 0f};
    private ValueAnimator animator;

    private float density;
    private float cellCornerPx;
    private float outerCornerPx;
    private float paddingPx;
    private float gapPx;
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
        cellCornerPx = 7f * density;
        outerCornerPx = 15f * density;
        paddingPx = 8f * density;
        gapPx = 4.5f * density;

        containerPaint.setColor(ContextCompat.getColor(context, R.color.drum_bg));

        containerStrokePaint.setStyle(Paint.Style.STROKE);
        containerStrokePaint.setStrokeWidth(1.5f * density);
        containerStrokePaint.setColor(ContextCompat.getColor(context, R.color.drum_border));

        flapTopPaint.setColor(ContextCompat.getColor(context, R.color.drum_cell_center));
        flapBottomPaint.setColor(ContextCompat.getColor(context, R.color.drum_cell_edge));

        flapStrokePaint.setStyle(Paint.Style.STROKE);
        flapStrokePaint.setStrokeWidth(density);
        flapStrokePaint.setColor(ContextCompat.getColor(context, R.color.drum_flap_stroke));

        seamPaint.setColor(ContextCompat.getColor(context, R.color.drum_flap_seam));
        seamPaint.setStrokeWidth(1.5f * density);

        hingePaint.setColor(ContextCompat.getColor(context, R.color.drum_flap_hinge));

        Typeface monoBold = ResourcesCompat.getFont(context, R.font.martian_mono_bold);
        Typeface onestSemi = ResourcesCompat.getFont(context, R.font.onest_semibold);
        Typeface onestReg = ResourcesCompat.getFont(context, R.font.onest_regular);

        digitPaint.setColor(ContextCompat.getColor(context, R.color.drum_ink));
        digitPaint.setTextAlign(Paint.Align.CENTER);
        digitPaint.setTextSize(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 21f, context.getResources().getDisplayMetrics()));
        if (monoBold != null) {
            digitPaint.setTypeface(monoBold);
        }

        kasrBgPaint.setColor(ContextCompat.getColor(context, R.color.drum_kasr_bg));
        kasrStrokePaint.setStyle(Paint.Style.STROKE);
        kasrStrokePaint.setStrokeWidth(density);
        kasrStrokePaint.setColor(ContextCompat.getColor(context, R.color.drum_kasr_stroke));
        kasrSeamPaint.setColor(ContextCompat.getColor(context, R.color.drum_kasr_seam));
        kasrSeamPaint.setStrokeWidth(1.5f * density);

        kasrDigitPaint.setColor(ContextCompat.getColor(context, R.color.drum_kasr_ink));
        kasrDigitPaint.setTextAlign(Paint.Align.CENTER);
        if (monoBold != null) {
            kasrDigitPaint.setTypeface(monoBold);
        }

        unitPrimaryPaint.setColor(ContextCompat.getColor(context, R.color.drum_unit_primary));
        unitPrimaryPaint.setTextAlign(Paint.Align.CENTER);
        if (onestSemi != null) {
            unitPrimaryPaint.setTypeface(onestSemi);
        }

        unitSecondaryPaint.setColor(ContextCompat.getColor(context, R.color.drum_unit_secondary));
        unitSecondaryPaint.setTextAlign(Paint.Align.CENTER);
        if (onestReg != null) {
            unitSecondaryPaint.setTypeface(onestReg);
        }
    }

    public void setShowContainerBackground(boolean show) {
        this.showContainerBackground = show;
        invalidate();
    }

    public void setUnitText(@Nullable String unitText) {
        this.unitText = unitText != null ? unitText.trim() : "";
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
                float staggered = Math.min(1f, Math.max(0f,
                        (fraction - i * 0.05f) / (1f - Math.min(0.4f, i * 0.05f))));
                currentOffsets[i] = startOffsets[i] + (targetOffsets[i] - startOffsets[i]) * staggered;
            }
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredHeight = Math.round(66f * density);
        int desiredWidth = Math.round((digits.length() * 44f + (digits.length() - 1) * 4.5f + 104f) * density);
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
            float halfStroke = containerStrokePaint.getStrokeWidth() / 2f;
            containerRect.set(halfStroke, halfStroke, w - halfStroke, h - halfStroke);
            canvas.drawRoundRect(containerRect, outerCornerPx, outerCornerPx, containerPaint);
            canvas.drawRoundRect(containerRect, outerCornerPx, outerCornerPx, containerStrokePaint);
        }

        int count = digits.length();
        float pad = showContainerBackground ? paddingPx : 0f;
        boolean drawExtras = showContainerBackground;
        boolean drawUnit = drawExtras && !unitText.isEmpty();

        float unitW = drawUnit ? 40f * density : 0f;
        float unitGap = drawUnit ? 5f * density : 0f;
        float kasrW = drawExtras ? 40f * density : 0f;
        float kasrGap = drawExtras ? 6f * density : 0f;

        float availW = w - pad * 2f - unitW - unitGap - kasrW - kasrGap - gapPx * (count - 1);
        float maxCellW = 50f * density;
        float cellW = Math.min(maxCellW, Math.max(12f, availW / count));
        float groupW = cellW * count + gapPx * (count - 1) + kasrGap + kasrW + unitGap + unitW;
        float startX = Math.max(pad, (w - groupW) / 2f);
        float topY = pad;
        float cellH = Math.max(20f, h - pad * 2f);
        float midY = topY + cellH / 2f;

        float textSize = Math.min(21f * density, cellH * 0.46f);
        digitPaint.setTextSize(textSize);
        Paint.FontMetrics fm = digitPaint.getFontMetrics();
        float textBaselineOffset = -(fm.ascent + fm.descent) / 2f;

        float hingeW = 2.5f * density;
        float hingeHalfH = 2.5f * density;

        for (int i = 0; i < count; i++) {
            float left = startX + i * (cellW + gapPx);
            float right = left + cellW;
            cellRect.set(left, topY, right, topY + cellH);

            // Split-flap top & bottom shading
            canvas.drawRoundRect(cellRect, cellCornerPx, cellCornerPx, flapTopPaint);
            canvas.save();
            canvas.clipRect(left, midY, right, topY + cellH);
            canvas.drawRoundRect(cellRect, cellCornerPx, cellCornerPx, flapBottomPaint);
            canvas.restore();

            canvas.drawRoundRect(cellRect, cellCornerPx, cellCornerPx, flapStrokePaint);

            // Clipped rolling digits
            canvas.save();
            canvas.clipRect(cellRect);

            float offset = i < currentOffsets.length ? currentOffsets[i] : 0f;
            int baseDigit = (int) Math.floor(offset);
            float frac = offset - baseDigit;
            float centerX = left + cellW / 2f;
            float centerY = midY + textBaselineOffset;

            String dCurr = String.valueOf(((baseDigit % 10) + 10) % 10);
            String dNext = String.valueOf((((baseDigit + 1) % 10) + 10) % 10);

            canvas.drawText(dCurr, centerX, centerY - frac * cellH, digitPaint);
            if (frac > 0.001f) {
                canvas.drawText(dNext, centerX, centerY + (1f - frac) * cellH, digitPaint);
            }
            canvas.restore();

            // Mechanical split-seam + hinge pins
            canvas.drawLine(left + 1f, midY, right - 1f, midY, seamPaint);
            canvas.drawRect(left + 1f, midY - hingeHalfH, left + 1f + hingeW, midY + hingeHalfH, hingePaint);
            canvas.drawRect(right - 1f - hingeW, midY - hingeHalfH, right - 1f, midY + hingeHalfH, hingePaint);
        }

        if (drawExtras) {
            float digitsRight = startX + cellW * count + gapPx * (count - 1);
            float kx1 = digitsRight + kasrGap;
            float kx2 = kx1 + kasrW;
            kasrRect.set(kx1, topY, kx2, topY + cellH);

            canvas.drawRoundRect(kasrRect, cellCornerPx, cellCornerPx, kasrBgPaint);
            canvas.drawRoundRect(kasrRect, cellCornerPx, cellCornerPx, kasrStrokePaint);
            canvas.drawLine(kx1 + 1f, midY, kx2 - 1f, midY, kasrSeamPaint);

            kasrDigitPaint.setTextSize(Math.min(16f * density, cellH * 0.36f));
            Paint.FontMetrics kfm = kasrDigitPaint.getFontMetrics();
            float kasrY = midY - (kfm.ascent + kfm.descent) / 2f;
            canvas.drawText(",0", (kx1 + kx2) / 2f, kasrY, kasrDigitPaint);

            if (drawUnit) {
                float uxCenter = kx2 + unitGap + unitW / 2f;
                int dotIdx = unitText.indexOf('·');
                if (dotIdx > 0 && dotIdx < unitText.length() - 1) {
                    String topUnit = unitText.substring(0, dotIdx).trim();
                    String botUnit = unitText.substring(dotIdx + 1).trim();
                    unitPrimaryPaint.setTextSize(11.5f * density);
                    unitSecondaryPaint.setTextSize(10f * density);
                    Paint.FontMetrics u1 = unitPrimaryPaint.getFontMetrics();
                    Paint.FontMetrics u2 = unitSecondaryPaint.getFontMetrics();
                    canvas.drawText(topUnit, uxCenter, midY - 6.5f * density - (u1.ascent + u1.descent) / 2f, unitPrimaryPaint);
                    canvas.drawText(botUnit, uxCenter, midY + 7.5f * density - (u2.ascent + u2.descent) / 2f, unitSecondaryPaint);
                } else {
                    unitPrimaryPaint.setTextSize(12.5f * density);
                    Paint.FontMetrics u1 = unitPrimaryPaint.getFontMetrics();
                    canvas.drawText(unitText, uxCenter, midY - (u1.ascent + u1.descent) / 2f, unitPrimaryPaint);
                }
            }
        }
    }
}
