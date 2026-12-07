package uz.urinboydev.elektronhisoblagich.ui.common;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Region;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import uz.urinboydev.elektronhisoblagich.R;

public class ScannerOverlayView extends View {

    private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint framePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sweepPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF targetRect = new RectF();
    private final Path clipPath = new Path();

    private float sweepProgress = 0f;
    private ValueAnimator sweepAnimator;
    private float density;

    public ScannerOverlayView(Context context) {
        super(context);
        init(context);
    }

    public ScannerOverlayView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ScannerOverlayView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(@NonNull Context context) {
        density = context.getResources().getDisplayMetrics().density;
        scrimPaint.setColor(Color.argb(145, 10, 13, 22));

        int cyan = ContextCompat.getColor(context, R.color.scanner_cyan);
        framePaint.setColor(cyan);
        framePaint.setStyle(Paint.Style.STROKE);
        framePaint.setStrokeWidth(2.5f * density);

        sweepPaint.setColor(cyan);
        sweepPaint.setStrokeWidth(2.5f * density);
        sweepPaint.setShadowLayer(10f * density, 0f, 0f, cyan);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startSweepAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (sweepAnimator != null) {
            sweepAnimator.cancel();
            sweepAnimator = null;
        }
        super.onDetachedFromWindow();
    }

    private void startSweepAnimation() {
        if (sweepAnimator != null) {
            sweepAnimator.cancel();
        }
        sweepAnimator = ValueAnimator.ofFloat(0f, 1f);
        sweepAnimator.setDuration(1800L);
        sweepAnimator.setRepeatCount(ValueAnimator.INFINITE);
        sweepAnimator.setRepeatMode(ValueAnimator.REVERSE);
        sweepAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        sweepAnimator.addUpdateListener(anim -> {
            sweepProgress = (float) anim.getAnimatedValue();
            invalidate();
        });
        sweepAnimator.start();
    }

    @NonNull
    public RectF getNormalizedCropRect() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return new RectF(0.12f, 0.35f, 0.88f, 0.65f);
        }
        computeTargetRect(w, h);
        return new RectF(
                targetRect.left / w,
                targetRect.top / h,
                targetRect.right / w,
                targetRect.bottom / h
        );
    }

    private void computeTargetRect(int w, int h) {
        float boxW = Math.min(w * 0.82f, 360f * density);
        float boxH = Math.min(h * 0.36f, 110f * density);
        float left = (w - boxW) / 2f;
        float top = (h - boxH) / 2f;
        targetRect.set(left, top, left + boxW, top + boxH);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        computeTargetRect(w, h);
        float corner = 16f * density;

        canvas.save();
        clipPath.reset();
        clipPath.addRoundRect(targetRect, corner, corner, Path.Direction.CW);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            canvas.clipOutPath(clipPath);
        } else {
            //noinspection deprecation
            canvas.clipPath(clipPath, Region.Op.DIFFERENCE);
        }
        canvas.drawRect(0f, 0f, w, h, scrimPaint);
        canvas.restore();

        canvas.drawRoundRect(targetRect, corner, corner, framePaint);

        float pad = 10f * density;
        float y = targetRect.top + pad + (targetRect.height() - pad * 2f) * sweepProgress;
        canvas.drawLine(targetRect.left + 8f * density, y, targetRect.right - 8f * density, y, sweepPaint);
    }
}
