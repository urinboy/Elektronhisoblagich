package uz.urinboydev.elektronhisoblagich.ui.common;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import uz.urinboydev.elektronhisoblagich.data.AppPreferences;

public abstract class BaseActivity extends AppCompatActivity {

    protected AppPreferences appPreferences;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        appPreferences = new AppPreferences(this);
        appPreferences.applyThemeMode();
        super.onCreate(savedInstanceState);
        configureEdgeToEdge();
    }

    protected boolean hasDarkSystemBarBackground() {
        int nightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private void configureEdgeToEdge() {
        Window window = getWindow();
        WindowCompat.enableEdgeToEdge(window);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(false);
        }

        boolean darkBg = hasDarkSystemBarBackground();
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(window, window.getDecorView());
        // Dark icons on light background (!darkBg), light icons on dark background
        controller.setAppearanceLightStatusBars(!darkBg);
        controller.setAppearanceLightNavigationBars(!darkBg);
    }

    protected void applySystemBarInsets(@NonNull View rootView) {
        applySystemBarInsets(rootView, true);
    }

    protected void applySystemBarInsets(@NonNull View rootView, boolean includeBottom) {
        final int baseLeft = rootView.getPaddingLeft();
        final int baseTop = rootView.getPaddingTop();
        final int baseRight = rootView.getPaddingRight();
        final int baseBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    baseLeft + bars.left,
                    baseTop + bars.top,
                    baseRight + bars.right,
                    includeBottom ? baseBottom + bars.bottom : baseBottom
            );
            return insets;
        });
    }
}
