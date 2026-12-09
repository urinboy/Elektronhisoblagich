package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.AppPreferences;
import uz.urinboydev.elektronhisoblagich.ui.common.AppBottomSheet;
import uz.urinboydev.elektronhisoblagich.ui.common.BaseActivity;
import uz.urinboydev.elektronhisoblagich.ui.common.LocaleHelper;
import uz.urinboydev.elektronhisoblagich.ui.scanner.ScannerActivity;

public class MainActivity extends BaseActivity implements MainNavigator {

    private ImageButton btnTopBack;
    private TextView tvTopTitle;
    private View btnLanguage;
    private ImageView ivTopLanguageFlag;
    private ImageButton btnSettings;

    private View navItemHome;
    private View navItemScan;
    private View navItemTariff;
    private View navItemAuthor;
    private View fragmentContainer;
    private ImageView ivNavHome;
    private TextView tvNavHome;
    private ImageView ivNavScan;
    private TextView tvNavScan;
    private ImageView ivNavTariff;
    private TextView tvNavTariff;
    private ImageView ivNavAuthor;
    private TextView tvNavAuthor;

    private final ActivityResultLauncher<Intent> scannerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    long meterId = result.getData().getLongExtra(ScannerActivity.EXTRA_METER_ID, -1L);
                    if (meterId > 0L) {
                        openHistory(meterId);
                    }
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View bottomNavBar = findViewById(R.id.bottomNavBar);
        fragmentContainer = findViewById(R.id.fragmentContainer);
        applySystemBarInsets(findViewById(R.id.mainRoot), bottomNavBar == null);
        if (bottomNavBar != null) {
            applyBottomNavInsets(bottomNavBar);
        }

        btnTopBack = findViewById(R.id.btnTopBack);
        tvTopTitle = findViewById(R.id.tvTopTitle);
        btnLanguage = findViewById(R.id.btnLanguage);
        ivTopLanguageFlag = findViewById(R.id.ivTopLanguageFlag);
        btnSettings = findViewById(R.id.btnSettings);

        if (savedInstanceState == null && appPreferences.isAutoMaskAccounts()) {
            appPreferences.clearRevealedAccounts();
        }

        navItemHome = findViewById(R.id.navItemHome);
        navItemScan = findViewById(R.id.navItemScan);
        navItemTariff = findViewById(R.id.navItemTariff);
        navItemAuthor = findViewById(R.id.navItemAuthor);
        ivNavHome = findViewById(R.id.ivNavHome);
        tvNavHome = findViewById(R.id.tvNavHome);
        ivNavScan = findViewById(R.id.ivNavScan);
        tvNavScan = findViewById(R.id.tvNavScan);
        ivNavTariff = findViewById(R.id.ivNavTariff);
        tvNavTariff = findViewById(R.id.tvNavTariff);
        ivNavAuthor = findViewById(R.id.ivNavAuthor);
        tvNavAuthor = findViewById(R.id.tvNavAuthor);

        btnTopBack.setOnClickListener(v -> handleBackNavigation());
        btnSettings.setOnClickListener(v -> openSettings());
        setupLanguageButton();
        setupThemeButton();
        setupNavigation();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!handleBackNavigation()) {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        if (savedInstanceState == null) {
            openHome();
        }
    }

    private void applyBottomNavInsets(@NonNull View bottomBar) {
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) bottomBar.getLayoutParams();
        final int baseBottomMargin = lp.bottomMargin;
        final int containerBaseBottom = fragmentContainer != null ? fragmentContainer.getPaddingBottom() : 0;

        ViewCompat.setOnApplyWindowInsetsListener(bottomBar, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            params.bottomMargin = baseBottomMargin + bars.bottom;
            v.setLayoutParams(params);
            if (fragmentContainer != null) {
                fragmentContainer.setPadding(
                        fragmentContainer.getPaddingLeft(),
                        fragmentContainer.getPaddingTop(),
                        fragmentContainer.getPaddingRight(),
                        containerBaseBottom + bars.bottom
                );
            }
            return insets;
        });
    }

    private void setupLanguageButton() {
        updateLanguageFlag();
        btnLanguage.setOnClickListener(v ->
                AppBottomSheet.showLanguagePicker(this, appPreferences.getLanguage(), newLang -> {
                    if (!newLang.equals(appPreferences.getLanguage())) {
                        appPreferences.setLanguage(newLang);
                        recreate();
                    }
                }));
    }

    private void updateLanguageFlag() {
        ivTopLanguageFlag.setImageResource(
                LocaleHelper.getFlagDrawableRes(appPreferences.getLanguage()));
    }

    private void setupThemeButton() {
        findViewById(R.id.btnTheme).setOnClickListener(v -> {
            int nightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            boolean currentlyDark = nightMode == Configuration.UI_MODE_NIGHT_YES;
            appPreferences.setThemeMode(currentlyDark
                    ? AppPreferences.THEME_LIGHT
                    : AppPreferences.THEME_DARK);
            appPreferences.applyThemeMode();
        });
    }

    private void setupNavigation() {
        navItemHome.setOnClickListener(v -> {
            animateNavTap(v);
            openHome();
        });
        navItemScan.setOnClickListener(v -> {
            animateNavTap(v);
            openChooseMeter();
        });
        navItemTariff.setOnClickListener(v -> {
            animateNavTap(v);
            openTariff();
        });
        navItemAuthor.setOnClickListener(v -> {
            animateNavTap(v);
            openAuthor();
        });
    }

    private void animateNavTap(@NonNull View view) {
        view.animate()
                .scaleX(0.94f)
                .scaleY(0.94f)
                .setDuration(80L)
                .withEndAction(() -> view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(160L)
                        .setInterpolator(new OvershootInterpolator(1.6f))
                        .start())
                .start();
    }

    private void selectNavItem(int menuId) {
        int accent = ContextCompat.getColor(this, R.color.app_accent);
        int muted = ContextCompat.getColor(this, R.color.app_muted);

        boolean homeActive = menuId == R.id.nav_home;
        boolean scanActive = menuId == R.id.nav_scan;
        boolean tariffActive = menuId == R.id.nav_tariff;
        boolean authorActive = menuId == R.id.nav_author;

        navItemHome.setBackgroundResource(homeActive ? R.drawable.bg_nav_pill_active : 0);
        ivNavHome.setImageResource(homeActive ? R.drawable.ic_nav_home_filled : R.drawable.ic_nav_home);
        ivNavHome.setImageTintList(ColorStateList.valueOf(homeActive ? accent : muted));
        tvNavHome.setTextColor(homeActive ? accent : muted);

        navItemScan.setBackgroundResource(scanActive ? R.drawable.bg_nav_pill_active : 0);
        ivNavScan.setImageResource(scanActive ? R.drawable.ic_nav_scan_filled : R.drawable.ic_nav_scan);
        ivNavScan.setImageTintList(ColorStateList.valueOf(scanActive ? accent : muted));
        tvNavScan.setTextColor(scanActive ? accent : muted);

        navItemTariff.setBackgroundResource(tariffActive ? R.drawable.bg_nav_pill_active : 0);
        ivNavTariff.setImageResource(tariffActive ? R.drawable.ic_nav_tariff_filled : R.drawable.ic_nav_tariff);
        ivNavTariff.setImageTintList(ColorStateList.valueOf(tariffActive ? accent : muted));
        tvNavTariff.setTextColor(tariffActive ? accent : muted);

        navItemAuthor.setBackgroundResource(authorActive ? R.drawable.bg_nav_pill_active : 0);
        ivNavAuthor.setImageResource(authorActive ? R.drawable.ic_nav_author_filled : R.drawable.ic_nav_author);
        ivNavAuthor.setImageTintList(ColorStateList.valueOf(authorActive ? accent : muted));
        tvNavAuthor.setTextColor(authorActive ? accent : muted);
    }

    private boolean handleBackNavigation() {
        FragmentManager fm = getSupportFragmentManager();
        if (fm.getBackStackEntryCount() > 0) {
            fm.popBackStack();
            return true;
        }
        Fragment current = fm.findFragmentById(R.id.fragmentContainer);
        if (!(current instanceof HomeFragment)) {
            openHome();
            return true;
        }
        return false;
    }

    @Override
    public void updateTopBar(@NonNull String title, boolean showBack) {
        tvTopTitle.setText(title);
        btnTopBack.setVisibility(showBack ? View.VISIBLE : View.GONE);
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        btnSettings.setVisibility(current instanceof SettingsFragment ? View.GONE : View.VISIBLE);
        if (current instanceof TariffFragment) {
            selectNavItem(R.id.nav_tariff);
        } else if (current instanceof ChooseMeterFragment) {
            selectNavItem(R.id.nav_scan);
        } else if (current instanceof AuthorFragment) {
            selectNavItem(R.id.nav_author);
        } else if (current instanceof SettingsFragment) {
            selectNavItem(0);
        } else {
            selectNavItem(R.id.nav_home);
        }
    }

    private FragmentTransaction beginAnimatedTransaction() {
        return getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(
                        android.R.anim.fade_in,
                        android.R.anim.fade_out,
                        android.R.anim.fade_in,
                        android.R.anim.fade_out
                );
    }

    @Override
    public void openHome() {
        selectNavItem(R.id.nav_home);
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        beginAnimatedTransaction()
                .replace(R.id.fragmentContainer, new HomeFragment())
                .commit();
    }

    private void openChooseMeter() {
        selectNavItem(R.id.nav_scan);
        beginAnimatedTransaction()
                .replace(R.id.fragmentContainer, new ChooseMeterFragment())
                .addToBackStack("choose")
                .commit();
    }

    private void openTariff() {
        selectNavItem(R.id.nav_tariff);
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        beginAnimatedTransaction()
                .replace(R.id.fragmentContainer, new TariffFragment())
                .commit();
    }

    @Override
    public void openAuthor() {
        selectNavItem(R.id.nav_author);
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        beginAnimatedTransaction()
                .replace(R.id.fragmentContainer, new AuthorFragment())
                .commit();
    }

    @Override
    public void openSettings() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (current instanceof SettingsFragment) {
            return;
        }
        beginAnimatedTransaction()
                .replace(R.id.fragmentContainer, new SettingsFragment())
                .addToBackStack("settings")
                .commit();
    }

    @Override
    public void openAddMeter() {
        openAddMeter(null);
    }

    @Override
    public void openAddMeter(@Nullable String preselectedGroup) {
        selectNavItem(R.id.nav_home);
        beginAnimatedTransaction()
                .replace(R.id.fragmentContainer, AddMeterFragment.newInstance(preselectedGroup))
                .addToBackStack("add")
                .commit();
    }

    @Override
    public void openHistory(long meterId) {
        selectNavItem(R.id.nav_home);
        beginAnimatedTransaction()
                .replace(R.id.fragmentContainer, HistoryFragment.newInstance(meterId))
                .addToBackStack("history")
                .commit();
    }

    @Override
    public void launchScanner(long meterId) {
        Intent intent = new Intent(this, ScannerActivity.class);
        intent.putExtra(ScannerActivity.EXTRA_METER_ID, meterId);
        scannerLauncher.launch(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
