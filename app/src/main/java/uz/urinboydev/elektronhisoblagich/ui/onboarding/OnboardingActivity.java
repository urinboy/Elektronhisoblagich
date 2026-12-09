package uz.urinboydev.elektronhisoblagich.ui.onboarding;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.AppPreferences;
import uz.urinboydev.elektronhisoblagich.ui.common.BaseActivity;
import uz.urinboydev.elektronhisoblagich.ui.main.MainActivity;

public class OnboardingActivity extends BaseActivity {

    private static final String STATE_STEP = "onboarding_step";
    private static final int STEP_LANGUAGE = 0;
    private static final int STEP_SLIDES = 1;
    private static final int STEP_DONE = 2;

    private int currentStep = STEP_LANGUAGE;

    private View stepLanguage;
    private View stepSlides;
    private View stepDone;
    private View doneCheckCircle;
    private View tvDoneTitle;
    private View tvDoneDesc;

    private MaterialCardView cardUz;
    private MaterialCardView cardKaa;
    private MaterialCardView cardRu;
    private MaterialCardView flagUz;
    private MaterialCardView flagKaa;
    private MaterialCardView flagRu;
    private ImageView checkUz;
    private ImageView checkKaa;
    private ImageView checkRu;

    private ViewPager2 viewPager;
    private MaterialButton btnPrev;
    private MaterialButton btnNext;
    private View[] dots;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);
        applySystemBarInsets(findViewById(R.id.onboardingRoot));

        if (savedInstanceState != null) {
            currentStep = savedInstanceState.getInt(STATE_STEP, STEP_LANGUAGE);
        }

        configureTabletCard();
        bindViews();
        updateLanguageCards();
        showStep(currentStep, false);
    }

    private void configureTabletCard() {
        boolean isTablet = getResources().getBoolean(R.bool.is_tablet);
        if (!isTablet) {
            return;
        }
        MaterialCardView card = findViewById(R.id.onboardingCard);
        float density = getResources().getDisplayMetrics().density;
        int w = Math.round(420f * density);
        int h = Math.round(760f * density);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(w, h);
        params.gravity = android.view.Gravity.CENTER;
        card.setLayoutParams(params);
        card.setRadius(32f * density);
        card.setStrokeWidth(Math.round(density));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.app_line));
        card.setCardElevation(12f * density);
    }

    private void bindViews() {
        stepLanguage = findViewById(R.id.stepLanguage);
        stepSlides = findViewById(R.id.stepSlides);
        stepDone = findViewById(R.id.stepDone);
        doneCheckCircle = findViewById(R.id.doneCheckCircle);
        tvDoneTitle = findViewById(R.id.tvDoneTitle);
        tvDoneDesc = findViewById(R.id.tvDoneDesc);

        cardUz = findViewById(R.id.cardLangUz);
        cardKaa = findViewById(R.id.cardLangKaa);
        cardRu = findViewById(R.id.cardLangRu);
        flagUz = findViewById(R.id.flagLangCardUz);
        flagKaa = findViewById(R.id.flagLangCardKaa);
        flagRu = findViewById(R.id.flagLangCardRu);
        checkUz = findViewById(R.id.ivLangCheckUz);
        checkKaa = findViewById(R.id.ivLangCheckKaa);
        checkRu = findViewById(R.id.ivLangCheckRu);

        cardUz.setOnClickListener(v -> selectLanguage(cardUz, AppPreferences.LANG_UZ));
        cardKaa.setOnClickListener(v -> selectLanguage(cardKaa, AppPreferences.LANG_KAA));
        cardRu.setOnClickListener(v -> selectLanguage(cardRu, AppPreferences.LANG_RU));

        findViewById(R.id.btnLangContinue).setOnClickListener(v -> showStep(STEP_SLIDES, true));

        viewPager = findViewById(R.id.viewPagerSlides);
        viewPager.setAdapter(new OnboardingPagerAdapter());
        viewPager.setPageTransformer((page, position) -> {
            float absPos = Math.abs(position);
            page.setAlpha(1f - Math.min(0.45f, absPos * 0.45f));
            float scale = 1f - Math.min(0.08f, absPos * 0.08f);
            page.setScaleX(scale);
            page.setScaleY(scale);

            View art = page.findViewById(R.id.slideArtBox);
            if (art != null) {
                art.setTranslationX(-position * page.getWidth() * 0.14f);
            }
        });

        btnPrev = findViewById(R.id.btnSlidePrev);
        btnNext = findViewById(R.id.btnSlideNext);
        dots = new View[]{
                findViewById(R.id.dot0),
                findViewById(R.id.dot1),
                findViewById(R.id.dot2)
        };

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateSlideControls(position, true);
            }
        });

        btnPrev.setOnClickListener(v -> {
            int pos = viewPager.getCurrentItem();
            if (pos > 0) {
                viewPager.setCurrentItem(pos - 1, true);
            }
        });
        btnNext.setOnClickListener(v -> {
            int pos = viewPager.getCurrentItem();
            if (pos < 2) {
                viewPager.setCurrentItem(pos + 1, true);
            } else {
                showStep(STEP_DONE, true);
            }
        });
        findViewById(R.id.btnSlideSkip).setOnClickListener(v -> showStep(STEP_DONE, true));

        findViewById(R.id.btnOpenApp).setOnClickListener(v -> finishOnboarding());
        findViewById(R.id.btnWatchAgain).setOnClickListener(v -> {
            viewPager.setCurrentItem(0, false);
            showStep(STEP_LANGUAGE, true);
        });
    }

    private void selectLanguage(@NonNull View card, @NonNull String lang) {
        card.animate()
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(90L)
                .withEndAction(() -> card.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(140L)
                        .setInterpolator(new OvershootInterpolator(1.6f))
                        .withEndAction(() -> {
                            if (!lang.equals(appPreferences.getLanguage())) {
                                appPreferences.setLanguage(lang);
                                recreate();
                            } else {
                                updateLanguageCards();
                            }
                        })
                        .start())
                .start();
    }

    private void updateLanguageCards() {
        String lang = appPreferences.getLanguage();
        styleLanguageCard(cardUz, flagUz, checkUz, AppPreferences.LANG_UZ.equals(lang));
        styleLanguageCard(cardKaa, flagKaa, checkKaa, AppPreferences.LANG_KAA.equals(lang));
        styleLanguageCard(cardRu, flagRu, checkRu, AppPreferences.LANG_RU.equals(lang));
    }

    private void styleLanguageCard(MaterialCardView card,
                                   MaterialCardView flagCard,
                                   ImageView checkIcon,
                                   boolean selected) {
        float density = getResources().getDisplayMetrics().density;
        int accent = ContextCompat.getColor(this, R.color.app_accent);
        int line = ContextCompat.getColor(this, R.color.app_line);
        int soft = ContextCompat.getColor(this, R.color.app_soft);
        int pillActive = ContextCompat.getColor(this, R.color.nav_pill_active);
        card.setStrokeColor(selected ? accent : line);
        card.setStrokeWidth(Math.round((selected ? 2f : 1f) * density));
        card.setCardBackgroundColor(selected ? pillActive : soft);
        flagCard.setStrokeColor(selected ? accent : line);
        checkIcon.setVisibility(selected ? View.VISIBLE : View.GONE);
    }

    private void showStep(int step, boolean animate) {
        currentStep = step;
        View targetView = step == STEP_LANGUAGE ? stepLanguage
                : (step == STEP_SLIDES ? stepSlides : stepDone);

        stepLanguage.setVisibility(step == STEP_LANGUAGE ? View.VISIBLE : View.GONE);
        stepSlides.setVisibility(step == STEP_SLIDES ? View.VISIBLE : View.GONE);
        stepDone.setVisibility(step == STEP_DONE ? View.VISIBLE : View.GONE);

        if (animate) {
            targetView.setAlpha(0f);
            targetView.setTranslationY(24f);
            targetView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(320L)
                    .setInterpolator(new DecelerateInterpolator(2f))
                    .start();
        }

        if (step == STEP_SLIDES) {
            updateSlideControls(viewPager.getCurrentItem(), false);
        } else if (step == STEP_DONE) {
            animateDoneScreen();
        }
    }

    private void animateDoneScreen() {
        doneCheckCircle.setScaleX(0.4f);
        doneCheckCircle.setScaleY(0.4f);
        doneCheckCircle.setAlpha(0f);
        doneCheckCircle.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(480L)
                .setInterpolator(new OvershootInterpolator(1.7f))
                .start();

        tvDoneTitle.setAlpha(0f);
        tvDoneTitle.setTranslationY(18f);
        tvDoneTitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(160L)
                .setDuration(380L)
                .setInterpolator(new DecelerateInterpolator(2f))
                .start();

        tvDoneDesc.setAlpha(0f);
        tvDoneDesc.setTranslationY(18f);
        tvDoneDesc.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(250L)
                .setDuration(380L)
                .setInterpolator(new DecelerateInterpolator(2f))
                .start();
    }

    private void updateSlideControls(int position, boolean animateDots) {
        btnPrev.setVisibility(position > 0 ? View.VISIBLE : View.INVISIBLE);
        btnNext.setText(position == 2 ? R.string.btn_start : R.string.btn_next);

        float density = getResources().getDisplayMetrics().density;
        int activeColor = ContextCompat.getColor(this, R.color.app_accent);
        int inactiveColor = ContextCompat.getColor(this, R.color.app_line);

        for (int i = 0; i < dots.length; i++) {
            final View dot = dots[i];
            int targetWidth = Math.round((i == position ? 26f : 8f) * density);
            dot.setBackgroundTintList(ColorStateList.valueOf(i == position ? activeColor : inactiveColor));

            if (!animateDots) {
                ViewGroup.LayoutParams lp = dot.getLayoutParams();
                lp.width = targetWidth;
                dot.setLayoutParams(lp);
            } else {
                int startWidth = dot.getLayoutParams().width;
                if (startWidth != targetWidth) {
                    ValueAnimator anim = ValueAnimator.ofInt(startWidth, targetWidth);
                    anim.setDuration(240L);
                    anim.setInterpolator(new DecelerateInterpolator());
                    anim.addUpdateListener(a -> {
                        ViewGroup.LayoutParams lp = dot.getLayoutParams();
                        lp.width = (int) a.getAnimatedValue();
                        dot.setLayoutParams(lp);
                    });
                    anim.start();
                }
            }
        }
    }

    private void finishOnboarding() {
        appPreferences.setOnboardingDone(true);
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_STEP, currentStep);
    }
}
