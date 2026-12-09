package uz.urinboydev.elektronhisoblagich.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public final class MeterHelper {

    public static final String SAMPLE_GROUP_HOME = "sample_home";

    private MeterHelper() {
    }

    @NonNull
    public static String maskAccountNumber(@Nullable String accountNumber) {
        if (accountNumber == null) {
            return "";
        }
        String trimmed = accountNumber.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        if (trimmed.length() <= 4) {
            return "••••";
        }
        return "•••• " + trimmed.substring(trimmed.length() - 4);
    }

    @NonNull
    public static String formatAccountDisplay(@Nullable String accountNumber, boolean revealed) {
        if (accountNumber == null) {
            return "";
        }
        String trimmed = accountNumber.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        return revealed ? trimmed : maskAccountNumber(trimmed);
    }

    @NonNull
    public static String normalizeGroupKey(@Nullable String rawInput, @NonNull String localizedSampleHome) {
        if (rawInput == null) {
            return "";
        }
        String trimmed = rawInput.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        if (SAMPLE_GROUP_HOME.equalsIgnoreCase(trimmed)
                || localizedSampleHome.trim().equalsIgnoreCase(trimmed)) {
            return SAMPLE_GROUP_HOME;
        }
        return trimmed;
    }
}
