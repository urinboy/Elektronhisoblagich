package uz.urinboydev.elektronhisoblagich.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;

public class AppPreferences {

    private static final String PREFS_NAME = "elektron_hisoblagich_prefs";
    private static final String KEY_LANG = "app_lang";
    private static final String KEY_THEME = "app_theme";
    private static final String KEY_ONBOARDING_DONE = "onboarding_done";
    private static final String KEY_SEEDED = "db_seeded";
    private static final String KEY_OCR_METHOD = "ocr_method";
    private static final String KEY_REVEALED_ACCOUNTS = "revealed_account_meter_ids";
    private static final String KEY_AUTO_MASK_ACCOUNTS = "auto_mask_accounts";

    public static final String LANG_UZ = "uz";
    public static final String LANG_KAA = "kaa";
    public static final String LANG_RU = "ru";

    public static final String THEME_SYSTEM = "system";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";

    public static final String OCR_METHOD_A = "A";
    public static final String OCR_METHOD_B = "B";

    private final SharedPreferences prefs;

    public AppPreferences(@NonNull Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @NonNull
    public String getLanguage() {
        return prefs.getString(KEY_LANG, LANG_UZ);
    }

    public void setLanguage(@NonNull String lang) {
        prefs.edit().putString(KEY_LANG, lang).apply();
    }

    @NonNull
    public String getThemeMode() {
        return prefs.getString(KEY_THEME, THEME_SYSTEM);
    }

    public void setThemeMode(@NonNull String themeMode) {
        prefs.edit().putString(KEY_THEME, themeMode).apply();
    }

    public void applyThemeMode() {
        String mode = getThemeMode();
        if (THEME_LIGHT.equals(mode)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else if (THEME_DARK.equals(mode)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    public boolean isOnboardingDone() {
        return prefs.getBoolean(KEY_ONBOARDING_DONE, false);
    }

    public void setOnboardingDone(boolean done) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply();
    }

    public boolean isDbSeeded() {
        return prefs.getBoolean(KEY_SEEDED, false);
    }

    public void setDbSeeded(boolean seeded) {
        prefs.edit().putBoolean(KEY_SEEDED, seeded).apply();
    }

    @NonNull
    public String getOcrMethod() {
        return prefs.getString(KEY_OCR_METHOD, OCR_METHOD_B);
    }

    public void setOcrMethod(@NonNull String method) {
        prefs.edit().putString(KEY_OCR_METHOD, method).apply();
    }

    public boolean isAccountRevealed(long meterId) {
        java.util.Set<String> set = prefs.getStringSet(KEY_REVEALED_ACCOUNTS, null);
        return set != null && set.contains(String.valueOf(meterId));
    }

    public boolean toggleAccountRevealed(long meterId) {
        java.util.Set<String> existing = prefs.getStringSet(KEY_REVEALED_ACCOUNTS, null);
        java.util.Set<String> updated = existing != null
                ? new java.util.HashSet<>(existing)
                : new java.util.HashSet<>();
        String key = String.valueOf(meterId);
        boolean nowRevealed;
        if (updated.contains(key)) {
            updated.remove(key);
            nowRevealed = false;
        } else {
            updated.add(key);
            nowRevealed = true;
        }
        prefs.edit().putStringSet(KEY_REVEALED_ACCOUNTS, updated).apply();
        return nowRevealed;
    }

    public boolean isAutoMaskAccounts() {
        return prefs.getBoolean(KEY_AUTO_MASK_ACCOUNTS, false);
    }

    public void setAutoMaskAccounts(boolean enabled) {
        SharedPreferences.Editor editor = prefs.edit().putBoolean(KEY_AUTO_MASK_ACCOUNTS, enabled);
        if (enabled) {
            editor.remove(KEY_REVEALED_ACCOUNTS);
        }
        editor.apply();
    }

    public void clearRevealedAccounts() {
        prefs.edit().remove(KEY_REVEALED_ACCOUNTS).apply();
    }
}
