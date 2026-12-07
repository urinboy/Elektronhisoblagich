package uz.urinboydev.elektronhisoblagich.model;

import androidx.annotation.NonNull;

import java.util.Locale;

public final class TariffCalculator {

    private TariffCalculator() {
    }

    public static long calculatePayment(long usage, long price1, long limit1, long price2) {
        if (usage <= 0) {
            return 0L;
        }
        long safePrice1 = Math.max(0L, price1);
        long safePrice2 = Math.max(0L, price2);
        long safeLimit = Math.max(0L, limit1);

        if (safeLimit == 0L) {
            return usage * safePrice1;
        }
        long tier1Units = Math.min(usage, safeLimit);
        long tier2Units = Math.max(usage - safeLimit, 0L);
        return tier1Units * safePrice1 + tier2Units * safePrice2;
    }

    public static long calculateUsage(long previousValue, long currentValue) {
        if (currentValue < previousValue) {
            return -1L;
        }
        return currentValue - previousValue;
    }

    @NonNull
    public static String padReading(long value) {
        long clamped = Math.max(0L, value);
        String str = String.valueOf(clamped);
        if (str.length() >= 5) {
            return str;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = str.length(); i < 5; i++) {
            sb.append('0');
        }
        sb.append(str);
        return sb.toString();
    }

    @NonNull
    public static String formatSpacedNumber(long value) {
        String raw = String.valueOf(Math.abs(value));
        StringBuilder sb = new StringBuilder();
        int len = raw.length();
        for (int i = 0; i < len; i++) {
            if (i > 0 && (len - i) % 3 == 0) {
                sb.append(' ');
            }
            sb.append(raw.charAt(i));
        }
        if (value < 0) {
            sb.insert(0, '-');
        }
        return sb.toString();
    }

    @NonNull
    public static String formatMoney(long amount, @NonNull String currencySuffix) {
        return String.format(Locale.US, "%s %s", formatSpacedNumber(amount), currencySuffix);
    }
}
