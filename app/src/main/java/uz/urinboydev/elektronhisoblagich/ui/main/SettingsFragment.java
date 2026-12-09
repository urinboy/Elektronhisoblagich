package uz.urinboydev.elektronhisoblagich.ui.main;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.materialswitch.MaterialSwitch;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.AppPreferences;
import uz.urinboydev.elektronhisoblagich.data.MeterRepository;
import uz.urinboydev.elektronhisoblagich.ui.common.AppBottomSheet;
import uz.urinboydev.elektronhisoblagich.ui.common.LocaleHelper;
import uz.urinboydev.elektronhisoblagich.ui.experiment.ExperimentActivity;
import uz.urinboydev.elektronhisoblagich.ui.onboarding.OnboardingActivity;

public class SettingsFragment extends Fragment {

    private AppPreferences appPreferences;
    private MeterRepository repository;

    private ImageView ivLangFlag;
    private TextView tvLangValue;
    private TextView btnThemeSystem;
    private TextView btnThemeLight;
    private TextView btnThemeDark;
    private TextView btnOcrMethodB;
    private TextView btnOcrMethodA;
    private TextView tvExperimentSubtitle;
    private TextView tvClearPhotosSubtitle;
    private MaterialSwitch switchAutoMask;

    private boolean updatingSwitch;
    private MeterRepository.PhotoCacheStats lastPhotoStats = new MeterRepository.PhotoCacheStats(0, 0L);

    @Nullable
    private MainNavigator navigator;

    private final ActivityResultLauncher<String> exportBackupLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"), uri -> {
                if (uri == null || !isAdded()) {
                    return;
                }
                repository.exportBackupJson(uri, ok -> {
                    if (!isAdded()) {
                        return;
                    }
                    Toast.makeText(
                            requireContext(),
                            ok ? R.string.toast_backup_exported : R.string.toast_backup_export_failed,
                            Toast.LENGTH_SHORT
                    ).show();
                });
            });

    private final ActivityResultLauncher<String[]> importBackupLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null || !isAdded()) {
                    return;
                }
                AppBottomSheet.showConfirm(
                        requireContext(),
                        getString(R.string.settings_backup_import_confirm_title),
                        getString(R.string.settings_backup_import_confirm_msg),
                        getString(R.string.btn_confirm_import),
                        getString(R.string.btn_cancel),
                        false,
                        () -> repository.importBackupJson(uri, ok -> {
                            if (!isAdded()) {
                                return;
                            }
                            if (ok) {
                                Toast.makeText(requireContext(), R.string.toast_backup_imported, Toast.LENGTH_SHORT).show();
                                refreshPhotoCacheStats();
                                if (navigator != null) {
                                    navigator.openHome();
                                }
                            } else {
                                Toast.makeText(requireContext(), R.string.toast_backup_import_failed, Toast.LENGTH_SHORT).show();
                            }
                        })
                );
            });

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof MainNavigator) {
            navigator = (MainNavigator) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        appPreferences = new AppPreferences(requireContext());
        repository = new MeterRepository(requireContext());

        if (getResources().getBoolean(R.bool.is_tablet)) {
            View narrow = view.findViewById(R.id.narrowContainer);
            if (narrow != null) {
                ViewGroup.LayoutParams lp = narrow.getLayoutParams();
                lp.width = getResources().getDimensionPixelSize(R.dimen.max_narrow_width);
                narrow.setLayoutParams(lp);
            }
        }

        ivLangFlag = view.findViewById(R.id.ivSettingsLangFlag);
        tvLangValue = view.findViewById(R.id.tvSettingsLangValue);
        btnThemeSystem = view.findViewById(R.id.btnThemeSystem);
        btnThemeLight = view.findViewById(R.id.btnThemeLight);
        btnThemeDark = view.findViewById(R.id.btnThemeDark);
        btnOcrMethodB = view.findViewById(R.id.btnOcrMethodB);
        btnOcrMethodA = view.findViewById(R.id.btnOcrMethodA);
        tvExperimentSubtitle = view.findViewById(R.id.tvExperimentSubtitle);
        tvClearPhotosSubtitle = view.findViewById(R.id.tvClearPhotosSubtitle);
        switchAutoMask = view.findViewById(R.id.switchAutoMask);

        view.findViewById(R.id.rowSettingsLanguage).setOnClickListener(v ->
                AppBottomSheet.showLanguagePicker(requireContext(), appPreferences.getLanguage(), newLang -> {
                    if (!newLang.equals(appPreferences.getLanguage())) {
                        appPreferences.setLanguage(newLang);
                        requireActivity().recreate();
                    }
                }));

        btnThemeSystem.setOnClickListener(v -> selectTheme(AppPreferences.THEME_SYSTEM));
        btnThemeLight.setOnClickListener(v -> selectTheme(AppPreferences.THEME_LIGHT));
        btnThemeDark.setOnClickListener(v -> selectTheme(AppPreferences.THEME_DARK));

        btnOcrMethodB.setOnClickListener(v -> selectOcrMethod(AppPreferences.OCR_METHOD_B));
        btnOcrMethodA.setOnClickListener(v -> selectOcrMethod(AppPreferences.OCR_METHOD_A));

        view.findViewById(R.id.rowOpenExperiment).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ExperimentActivity.class)));

        updatingSwitch = true;
        switchAutoMask.setChecked(appPreferences.isAutoMaskAccounts());
        updatingSwitch = false;
        switchAutoMask.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!updatingSwitch) {
                appPreferences.setAutoMaskAccounts(isChecked);
            }
        });
        view.findViewById(R.id.rowAutoMask).setOnClickListener(v ->
                switchAutoMask.setChecked(!switchAutoMask.isChecked()));

        view.findViewById(R.id.rowBackup).setOnClickListener(v -> showBackupOptions());
        view.findViewById(R.id.rowClearPhotos).setOnClickListener(v -> confirmClearPhotos());
        view.findViewById(R.id.rowResetSample).setOnClickListener(v -> confirmResetSample());

        view.findViewById(R.id.rowReplayOnboarding).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), OnboardingActivity.class);
            intent.putExtra(OnboardingActivity.EXTRA_REPLAY, true);
            startActivity(intent);
        });

        TextView tvAboutSubtitle = view.findViewById(R.id.tvSettingsAboutSubtitle);
        String versionBadge = getString(R.string.author_version_badge, getAppVersionName(requireContext()));
        tvAboutSubtitle.setText(getString(R.string.settings_about_subtitle, versionBadge));
        view.findViewById(R.id.rowAboutAuthor).setOnClickListener(v -> {
            if (navigator != null) {
                navigator.openAuthor();
            }
        });

        refreshAppearanceState();
        refreshOcrMethodState();
        tvExperimentSubtitle.setText(getString(R.string.experiment_card_subtitle, 0));
        tvClearPhotosSubtitle.setText(R.string.settings_clear_photos_empty);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (navigator != null) {
            navigator.updateTopBar(getString(R.string.title_settings), false);
        }
        refreshAppearanceState();
        refreshOcrMethodState();
        refreshExperimentCount();
        refreshPhotoCacheStats();
    }

    private void selectTheme(@NonNull String mode) {
        if (mode.equals(appPreferences.getThemeMode())) {
            return;
        }
        appPreferences.setThemeMode(mode);
        refreshAppearanceState();
        appPreferences.applyThemeMode();
    }

    private void selectOcrMethod(@NonNull String method) {
        if (method.equals(appPreferences.getOcrMethod())) {
            return;
        }
        appPreferences.setOcrMethod(method);
        refreshOcrMethodState();
    }

    private void refreshAppearanceState() {
        String lang = appPreferences.getLanguage();
        ivLangFlag.setImageResource(LocaleHelper.getFlagDrawableRes(lang));
        if (AppPreferences.LANG_KAA.equals(lang)) {
            tvLangValue.setText(R.string.settings_lang_kaa);
        } else if (AppPreferences.LANG_RU.equals(lang)) {
            tvLangValue.setText(R.string.settings_lang_ru);
        } else {
            tvLangValue.setText(R.string.settings_lang_uz);
        }

        String themeMode = appPreferences.getThemeMode();
        styleSegment(btnThemeSystem, AppPreferences.THEME_SYSTEM.equals(themeMode));
        styleSegment(btnThemeLight, AppPreferences.THEME_LIGHT.equals(themeMode));
        styleSegment(btnThemeDark, AppPreferences.THEME_DARK.equals(themeMode));
    }

    private void refreshOcrMethodState() {
        String method = appPreferences.getOcrMethod();
        styleSegment(btnOcrMethodB, !AppPreferences.OCR_METHOD_A.equals(method));
        styleSegment(btnOcrMethodA, AppPreferences.OCR_METHOD_A.equals(method));
    }

    private void styleSegment(@NonNull TextView pill, boolean active) {
        int accent = ContextCompat.getColor(requireContext(), R.color.app_accent);
        int onAccent = ContextCompat.getColor(requireContext(), R.color.app_on_accent);
        int muted = ContextCompat.getColor(requireContext(), R.color.app_muted);

        if (active) {
            pill.setBackgroundResource(R.drawable.bg_chip);
            pill.setBackgroundTintList(ColorStateList.valueOf(accent));
            pill.setTextColor(onAccent);
        } else {
            pill.setBackground(null);
            pill.setBackgroundTintList(null);
            pill.setTextColor(muted);
        }
    }

    private void refreshExperimentCount() {
        repository.loadExperimentCount(count -> {
            if (!isAdded() || tvExperimentSubtitle == null) {
                return;
            }
            tvExperimentSubtitle.setText(getString(R.string.experiment_card_subtitle, count));
        });
    }

    private void refreshPhotoCacheStats() {
        repository.loadPhotoCacheStats(stats -> {
            if (!isAdded() || tvClearPhotosSubtitle == null) {
                return;
            }
            lastPhotoStats = stats;
            if (stats.fileCount <= 0) {
                tvClearPhotosSubtitle.setText(R.string.settings_clear_photos_empty);
            } else {
                tvClearPhotosSubtitle.setText(getString(
                        R.string.settings_clear_photos_stats,
                        stats.fileCount,
                        formatBytes(stats.totalBytes)
                ));
            }
        });
    }

    private void showBackupOptions() {
        String dateStamp = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        String defaultFileName = "elektron_hisoblagich_" + dateStamp + ".json";
        AppBottomSheet.showOptions(
                requireContext(),
                getString(R.string.settings_backup_sheet_title),
                new AppBottomSheet.OptionItem(
                        R.drawable.ic_backup,
                        getString(R.string.settings_backup_export),
                        () -> exportBackupLauncher.launch(defaultFileName)
                ),
                new AppBottomSheet.OptionItem(
                        R.drawable.ic_restore,
                        getString(R.string.settings_backup_import),
                        () -> importBackupLauncher.launch(new String[]{"application/json", "text/plain", "*/*"})
                )
        );
    }

    private void confirmClearPhotos() {
        if (lastPhotoStats.fileCount <= 0) {
            Toast.makeText(requireContext(), R.string.settings_clear_photos_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        AppBottomSheet.showConfirm(
                requireContext(),
                getString(R.string.settings_clear_photos_title),
                getString(R.string.settings_clear_photos_confirm_msg, formatBytes(lastPhotoStats.totalBytes)),
                getString(R.string.btn_confirm_clear),
                getString(R.string.btn_cancel),
                true,
                () -> repository.clearCachedReadingPhotos(deleted -> {
                    if (!isAdded()) {
                        return;
                    }
                    Toast.makeText(requireContext(), R.string.toast_photos_cleared, Toast.LENGTH_SHORT).show();
                    refreshPhotoCacheStats();
                })
        );
    }

    private void confirmResetSample() {
        AppBottomSheet.showConfirm(
                requireContext(),
                getString(R.string.reset_confirm_title),
                getString(R.string.reset_confirm_message),
                getString(R.string.btn_confirm_reset),
                getString(R.string.btn_cancel),
                true,
                () -> repository.resetToSampleData(unused -> {
                    if (!isAdded()) {
                        return;
                    }
                    Toast.makeText(requireContext(), R.string.toast_sample_restored, Toast.LENGTH_SHORT).show();
                    refreshPhotoCacheStats();
                    if (navigator != null) {
                        navigator.openHome();
                    }
                })
        );
    }

    @NonNull
    private String formatBytes(long bytes) {
        if (bytes < 1024L) {
            return bytes + " B";
        }
        long kb = Math.max(1L, Math.round(bytes / 1024.0));
        if (kb < 1024L) {
            return kb + " KB";
        }
        double mb = bytes / (1024.0 * 1024.0);
        return String.format(Locale.US, "%.1f MB", mb);
    }

    @NonNull
    private String getAppVersionName(@NonNull Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            String packageName = context.getPackageName();
            PackageInfo info = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
                    : pm.getPackageInfo(packageName, 0);
            if (info.versionName != null && !info.versionName.isEmpty()) {
                return info.versionName;
            }
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        return "1.0.0";
    }
}
