package uz.urinboydev.elektronhisoblagich.ui.common;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import uz.urinboydev.elektronhisoblagich.R;
import uz.urinboydev.elektronhisoblagich.data.AppPreferences;

public final class AppBottomSheet {

    public interface LanguageCallback {
        void onLanguageSelected(@NonNull String languageCode);
    }

    public static final class OptionItem {
        @DrawableRes
        public final int iconRes;
        public final String title;
        public final Runnable action;

        public OptionItem(@DrawableRes int iconRes, @NonNull String title, @NonNull Runnable action) {
            this.iconRes = iconRes;
            this.title = title;
            this.action = action;
        }
    }

    private AppBottomSheet() {
    }

    private static BottomSheetDialog createDialog(@NonNull Context context, @NonNull View contentView) {
        BottomSheetDialog dialog = new BottomSheetDialog(
                context, R.style.ThemeOverlay_ElektronHisoblagich_BottomSheet);
        dialog.setContentView(contentView);

        final int baseBottom = contentView.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(contentView, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), baseBottom + bars.bottom);
            return insets;
        });

        dialog.setOnShowListener(d -> {
            FrameLayout sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (sheet != null) {
                sheet.setBackgroundColor(Color.TRANSPARENT);
                BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(sheet);
                behavior.setSkipCollapsed(true);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        return dialog;
    }

    public static void showLanguagePicker(@NonNull Context context,
                                          @NonNull String currentLang,
                                          @NonNull LanguageCallback callback) {
        View view = LayoutInflater.from(context).inflate(R.layout.sheet_language_picker, null);
        BottomSheetDialog dialog = createDialog(context, view);

        bindLangOption(context, dialog,
                view.findViewById(R.id.sheetLangUz),
                view.findViewById(R.id.tvCodeUz),
                view.findViewById(R.id.ivCheckUz),
                AppPreferences.LANG_UZ,
                AppPreferences.LANG_UZ.equals(currentLang),
                callback);

        bindLangOption(context, dialog,
                view.findViewById(R.id.sheetLangKaa),
                view.findViewById(R.id.tvCodeKaa),
                view.findViewById(R.id.ivCheckKaa),
                AppPreferences.LANG_KAA,
                AppPreferences.LANG_KAA.equals(currentLang),
                callback);

        bindLangOption(context, dialog,
                view.findViewById(R.id.sheetLangRu),
                view.findViewById(R.id.tvCodeRu),
                view.findViewById(R.id.ivCheckRu),
                AppPreferences.LANG_RU,
                AppPreferences.LANG_RU.equals(currentLang),
                callback);

        dialog.show();
    }

    private static void bindLangOption(@NonNull Context context,
                                       @NonNull BottomSheetDialog dialog,
                                       @NonNull MaterialCardView card,
                                       @NonNull TextView tvCode,
                                       @NonNull ImageView ivCheck,
                                       @NonNull String langCode,
                                       boolean selected,
                                       @NonNull LanguageCallback callback) {
        int accent = ContextCompat.getColor(context, R.color.app_accent);
        int line = ContextCompat.getColor(context, R.color.app_line);
        int soft = ContextCompat.getColor(context, R.color.app_soft);
        int pillActive = ContextCompat.getColor(context, R.color.nav_pill_active);
        int muted = ContextCompat.getColor(context, R.color.app_muted);

        float density = context.getResources().getDisplayMetrics().density;
        card.setStrokeWidth(Math.round((selected ? 1.8f : 1f) * density));
        card.setStrokeColor(selected ? accent : line);
        card.setCardBackgroundColor(selected ? pillActive : soft);
        tvCode.setTextColor(selected ? accent : muted);
        ivCheck.setVisibility(selected ? View.VISIBLE : View.GONE);

        card.setOnClickListener(v -> {
            dialog.dismiss();
            callback.onLanguageSelected(langCode);
        });
    }

    public static void showConfirm(@NonNull Context context,
                                   @NonNull String title,
                                   @NonNull String message,
                                   @NonNull String confirmText,
                                   @NonNull String cancelText,
                                   boolean destructive,
                                   @NonNull Runnable onConfirm) {
        View view = LayoutInflater.from(context).inflate(R.layout.sheet_confirm_action, null);
        BottomSheetDialog dialog = createDialog(context, view);

        View badge = view.findViewById(R.id.badgeSheetIcon);
        ImageView ivIcon = view.findViewById(R.id.ivSheetIcon);
        TextView tvTitle = view.findViewById(R.id.tvSheetTitle);
        TextView tvMessage = view.findViewById(R.id.tvSheetMessage);
        MaterialButton btnCancel = view.findViewById(R.id.btnSheetCancel);
        MaterialButton btnConfirm = view.findViewById(R.id.btnSheetConfirm);

        tvTitle.setText(title);
        tvMessage.setText(message);
        btnCancel.setText(cancelText);
        btnConfirm.setText(confirmText);

        int iconBg = ContextCompat.getColor(context, destructive ? R.color.danger_bg : R.color.warn_bg);
        int iconTint = ContextCompat.getColor(context, destructive ? R.color.danger_text : R.color.warn_text);
        int btnBg = ContextCompat.getColor(context, destructive ? R.color.danger_text : R.color.app_accent);
        int btnText = ContextCompat.getColor(context, destructive ? R.color.white : R.color.app_on_accent);

        badge.setBackgroundTintList(ColorStateList.valueOf(iconBg));
        ivIcon.setImageResource(destructive ? R.drawable.ic_trash : R.drawable.ic_warning);
        ivIcon.setImageTintList(ColorStateList.valueOf(iconTint));
        btnConfirm.setBackgroundTintList(ColorStateList.valueOf(btnBg));
        btnConfirm.setTextColor(btnText);

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
            onConfirm.run();
        });

        dialog.show();
    }

    public static void showPhotoPreview(@NonNull Context context,
                                        @NonNull String title,
                                        @NonNull Bitmap bitmap,
                                        @Nullable String deleteText,
                                        @Nullable Runnable onDelete) {
        View view = LayoutInflater.from(context).inflate(R.layout.sheet_photo_preview, null);
        BottomSheetDialog dialog = createDialog(context, view);

        TextView tvTitle = view.findViewById(R.id.tvSheetPhotoTitle);
        ImageView ivPhoto = view.findViewById(R.id.ivSheetPhoto);
        MaterialButton btnDelete = view.findViewById(R.id.btnSheetPhotoDelete);
        MaterialButton btnClose = view.findViewById(R.id.btnSheetPhotoClose);

        tvTitle.setText(title);
        ivPhoto.setImageBitmap(bitmap);

        if (deleteText != null && onDelete != null) {
            btnDelete.setVisibility(View.VISIBLE);
            btnDelete.setText(deleteText);
            btnDelete.setOnClickListener(v -> {
                dialog.dismiss();
                onDelete.run();
            });
        } else {
            btnDelete.setVisibility(View.GONE);
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    public static void showOptions(@NonNull Context context,
                                   @NonNull String title,
                                   @NonNull OptionItem... items) {
        View view = LayoutInflater.from(context).inflate(R.layout.sheet_choice_options, null);
        BottomSheetDialog dialog = createDialog(context, view);

        TextView tvTitle = view.findViewById(R.id.tvSheetOptionsTitle);
        LinearLayout container = view.findViewById(R.id.sheetOptionsContainer);
        tvTitle.setText(title);

        LayoutInflater inflater = LayoutInflater.from(context);
        for (int i = 0; i < items.length; i++) {
            OptionItem item = items[i];
            View row = inflater.inflate(R.layout.item_sheet_option, container, false);
            if (i == items.length - 1) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) row.getLayoutParams();
                lp.bottomMargin = 0;
                row.setLayoutParams(lp);
            }
            ImageView iv = row.findViewById(R.id.ivOptionIcon);
            TextView tv = row.findViewById(R.id.tvOptionTitle);
            iv.setImageResource(item.iconRes);
            tv.setText(item.title);
            row.setOnClickListener(v -> {
                dialog.dismiss();
                item.action.run();
            });
            container.addView(row);
        }

        dialog.show();
    }

    public interface EditMeterCallback {
        void onSave(@NonNull String name, @NonNull String accountNumber, @NonNull String groupKey);
    }

    public static void showEditMeter(@NonNull Context context,
                                     @NonNull String currentName,
                                     @NonNull String currentAccountNumber,
                                     @NonNull String currentGroupKey,
                                     @NonNull java.util.List<String> existingGroups,
                                     @NonNull EditMeterCallback callback) {
        View view = LayoutInflater.from(context).inflate(R.layout.sheet_edit_meter, null);
        BottomSheetDialog dialog = createDialog(context, view);

        android.widget.EditText etName = view.findViewById(R.id.etSheetMeterName);
        android.widget.EditText etAccount = view.findViewById(R.id.etSheetAccountNumber);
        android.widget.EditText etGroup = view.findViewById(R.id.etSheetGroupName);
        TextView tvNameError = view.findViewById(R.id.tvSheetNameError);
        View hsvGroups = view.findViewById(R.id.hsvSheetGroupChips);
        LinearLayout llGroupChips = view.findViewById(R.id.llSheetGroupChips);
        MaterialButton btnCancel = view.findViewById(R.id.btnSheetCancel);
        MaterialButton btnSave = view.findViewById(R.id.btnSheetSave);

        String sampleHomeDisplay = context.getString(R.string.sample_group_home);
        etName.setText(currentName);
        etAccount.setText(currentAccountNumber);
        etGroup.setText(LocaleHelper.getDisplayGroupName(context, currentGroupKey));

        java.util.LinkedHashSet<String> chipKeys = new java.util.LinkedHashSet<>();
        chipKeys.add(uz.urinboydev.elektronhisoblagich.model.MeterHelper.SAMPLE_GROUP_HOME);
        chipKeys.addAll(existingGroups);

        if (!chipKeys.isEmpty()) {
            hsvGroups.setVisibility(View.VISIBLE);
            LayoutInflater inflater = LayoutInflater.from(context);
            for (String key : chipKeys) {
                if (key == null || key.trim().isEmpty()) {
                    continue;
                }
                TextView chip = (TextView) inflater.inflate(R.layout.item_group_chip, llGroupChips, false);
                String display = LocaleHelper.getDisplayGroupName(context, key);
                chip.setText(display);
                chip.setOnClickListener(v -> {
                    String currentText = etGroup.getText().toString().trim();
                    if (display.equalsIgnoreCase(currentText)) {
                        etGroup.setText("");
                    } else {
                        etGroup.setText(display);
                        etGroup.setSelection(display.length());
                    }
                    refreshSheetGroupChips(context, llGroupChips, etGroup.getText().toString());
                });
                llGroupChips.addView(chip);
            }
            refreshSheetGroupChips(context, llGroupChips, etGroup.getText().toString());
            etGroup.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    refreshSheetGroupChips(context, llGroupChips, s != null ? s.toString() : "");
                }

                @Override
                public void afterTextChanged(android.text.Editable s) {
                }
            });
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            if (newName.isEmpty()) {
                tvNameError.setVisibility(View.VISIBLE);
                return;
            }
            tvNameError.setVisibility(View.GONE);
            String newAccount = etAccount.getText().toString().trim();
            String newGroup = uz.urinboydev.elektronhisoblagich.model.MeterHelper.normalizeGroupKey(
                    etGroup.getText().toString(), sampleHomeDisplay);
            dialog.dismiss();
            callback.onSave(newName, newAccount, newGroup);
        });

        dialog.show();
    }

    private static void refreshSheetGroupChips(@NonNull Context context,
                                               @NonNull LinearLayout container,
                                               @NonNull String activeText) {
        String trimmed = activeText.trim();
        int accent = ContextCompat.getColor(context, R.color.app_accent);
        int onAccent = ContextCompat.getColor(context, R.color.app_on_accent);
        int soft = ContextCompat.getColor(context, R.color.app_soft);
        int muted = ContextCompat.getColor(context, R.color.app_muted);

        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                boolean selected = !trimmed.isEmpty() && trimmed.equalsIgnoreCase(tv.getText().toString().trim());
                tv.setBackgroundTintList(ColorStateList.valueOf(selected ? accent : soft));
                tv.setTextColor(selected ? onAccent : muted);
            }
        }
    }
}
