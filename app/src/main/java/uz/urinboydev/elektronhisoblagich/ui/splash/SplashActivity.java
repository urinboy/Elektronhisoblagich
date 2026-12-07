package uz.urinboydev.elektronhisoblagich.ui.splash;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.Nullable;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.ui.common.BaseActivity;
import uz.urinboydev.elektronhisoblagich.ui.common.DrumCounterView;
import uz.urinboydev.elektronhisoblagich.ui.main.MainActivity;
import uz.urinboydev.elektronhisoblagich.ui.onboarding.OnboardingActivity;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends BaseActivity {

    private static final long SPLASH_DURATION_MS = 2500L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean navigated = false;
    private final Runnable navigateRunnable = this::navigateNext;
    private AnimatorSet pulseSet;

    @Override
    protected boolean hasDarkSystemBarBackground() {
        return true;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        applySystemBarInsets(findViewById(R.id.splashRoot));

        View ringOuter = findViewById(R.id.splashRingOuter);
        View ringInner = findViewById(R.id.splashRingInner);
        DrumCounterView drum = findViewById(R.id.drumSplash);
        View title = findViewById(R.id.tvSplashTitle);
        View subtitle = findViewById(R.id.tvSplashSubtitle);
        LinearProgressIndicator progress = findViewById(R.id.progressSplash);

        startRingPulse(ringOuter, ringInner);

        drum.setShowContainerBackground(false);
        drum.setValue(12655L, true);
        drum.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(550L)
                .setInterpolator(new OvershootInterpolator(1.3f))
                .start();

        title.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(320L)
                .setDuration(520L)
                .setInterpolator(new DecelerateInterpolator(2f))
                .start();

        subtitle.animate()
                .alpha(0.8f)
                .translationY(0f)
                .setStartDelay(500L)
                .setDuration(520L)
                .setInterpolator(new DecelerateInterpolator(2f))
                .start();

        progress.animate()
                .alpha(1f)
                .setStartDelay(550L)
                .setDuration(350L)
                .start();

        ObjectAnimator progressAnim = ObjectAnimator.ofInt(progress, "progress", 0, 100);
        progressAnim.setDuration(SPLASH_DURATION_MS);
        progressAnim.setInterpolator(new LinearInterpolator());
        progressAnim.start();

        findViewById(R.id.splashRoot).setOnClickListener(v -> navigateNext());
        handler.postDelayed(navigateRunnable, SPLASH_DURATION_MS);
    }

    private void startRingPulse(View outer, View inner) {
        ObjectAnimator oScaleX = ObjectAnimator.ofFloat(outer, View.SCALE_X, 0.94f, 1.08f);
        ObjectAnimator oScaleY = ObjectAnimator.ofFloat(outer, View.SCALE_Y, 0.94f, 1.08f);
        oScaleX.setRepeatCount(ValueAnimator.INFINITE);
        oScaleX.setRepeatMode(ValueAnimator.REVERSE);
        oScaleY.setRepeatCount(ValueAnimator.INFINITE);
        oScaleY.setRepeatMode(ValueAnimator.REVERSE);
        oScaleX.setDuration(2200L);
        oScaleY.setDuration(2200L);

        ObjectAnimator iScaleX = ObjectAnimator.ofFloat(inner, View.SCALE_X, 1.04f, 0.92f);
        ObjectAnimator iScaleY = ObjectAnimator.ofFloat(inner, View.SCALE_Y, 1.04f, 0.92f);
        iScaleX.setRepeatCount(ValueAnimator.INFINITE);
        iScaleX.setRepeatMode(ValueAnimator.REVERSE);
        iScaleY.setRepeatCount(ValueAnimator.INFINITE);
        iScaleY.setRepeatMode(ValueAnimator.REVERSE);
        iScaleX.setDuration(1800L);
        iScaleY.setDuration(1800L);

        pulseSet = new AnimatorSet();
        pulseSet.setInterpolator(new AccelerateDecelerateInterpolator());
        pulseSet.playTogether(oScaleX, oScaleY, iScaleX, iScaleY);
        pulseSet.start();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigateRunnable);
        if (pulseSet != null) {
            pulseSet.cancel();
        }
        super.onDestroy();
    }

    private void navigateNext() {
        if (navigated || isFinishing()) {
            return;
        }
        navigated = true;
        handler.removeCallbacks(navigateRunnable);

        Class<?> target = appPreferences.isOnboardingDone()
                ? MainActivity.class
                : OnboardingActivity.class;
        startActivity(new Intent(this, target));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
