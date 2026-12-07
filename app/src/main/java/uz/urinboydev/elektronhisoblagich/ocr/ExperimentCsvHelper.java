package uz.urinboydev.elektronhisoblagich.ocr;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.Locale;

import uz.urinboydev.elektronhisoblagich.data.db.ExperimentRecordEntity;

public final class ExperimentCsvHelper {

    public static final String KIND_MECHANICAL = "mexanik";
    public static final String KIND_ELECTRONIC = "elektron";
    public static final String LIGHT_BRIGHT = "yorug";
    public static final String LIGHT_DIM = "xira";

    public static final String CSV_HEADER =
            "surat_nomi,tur,yoruglik,haqiqiy_qiymat,a_natija,b_natija,"
                    + "a_togri,b_togri,raqam_aniqligi_a,raqam_aniqligi_b,"
                    + "vaqt_a_ms,vaqt_b_ms,qolda_tuzatish_a,qolda_tuzatish_b";

    public static final class Summary {
        public final int totalCount;
        public final int exactCountA;
        public final int exactCountB;
        public final double exactRateA;
        public final double exactRateB;
        public final double avgDigitAccuracyA;
        public final double avgDigitAccuracyB;
        public final double avgTimeAMs;
        public final double avgTimeBMs;
        public final double manualFixRateA;
        public final double manualFixRateB;

        public Summary(int totalCount,
                       int exactCountA,
                       int exactCountB,
                       double exactRateA,
                       double exactRateB,
                       double avgDigitAccuracyA,
                       double avgDigitAccuracyB,
                       double avgTimeAMs,
                       double avgTimeBMs,
                       double manualFixRateA,
                       double manualFixRateB) {
            this.totalCount = totalCount;
            this.exactCountA = exactCountA;
            this.exactCountB = exactCountB;
            this.exactRateA = exactRateA;
            this.exactRateB = exactRateB;
            this.avgDigitAccuracyA = avgDigitAccuracyA;
            this.avgDigitAccuracyB = avgDigitAccuracyB;
            this.avgTimeAMs = avgTimeAMs;
            this.avgTimeBMs = avgTimeBMs;
            this.manualFixRateA = manualFixRateA;
            this.manualFixRateB = manualFixRateB;
        }
    }

    private ExperimentCsvHelper() {
    }

    public static boolean isExactMatch(@Nullable String actualValue, @Nullable String recognizedValue) {
        String a = safeTrim(actualValue);
        String r = safeTrim(recognizedValue);
        if (a.isEmpty() || r.isEmpty()) {
            return false;
        }
        return a.equals(r);
    }

    public static boolean needsManualCorrection(@Nullable String actualValue, @Nullable String recognizedValue) {
        return !isExactMatch(actualValue, recognizedValue);
    }

    public static double calculateDigitAccuracyPercent(@Nullable String actualValue,
                                                       @Nullable String recognizedValue) {
        String a = safeTrim(actualValue);
        String r = safeTrim(recognizedValue);
        if (a.isEmpty() || r.isEmpty()) {
            return 0.0;
        }
        int distance = levenshteinDistance(a, r);
        int maxLen = Math.max(a.length(), r.length());
        if (maxLen == 0) {
            return 0.0;
        }
        double ratio = 1.0 - ((double) distance / maxLen);
        return Math.max(0.0, ratio * 100.0);
    }

    public static int levenshteinDistance(@NonNull String s1, @NonNull String s2) {
        int n = s1.length();
        int m = s2.length();
        if (n == 0) {
            return m;
        }
        if (m == 0) {
            return n;
        }
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        for (int j = 0; j <= m; j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            char c1 = s1.charAt(i - 1);
            for (int j = 1; j <= m; j++) {
                int cost = (c1 == s2.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(
                        Math.min(curr[j - 1] + 1, prev[j] + 1),
                        prev[j - 1] + cost
                );
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[m];
    }

    @NonNull
    public static String buildCsv(@NonNull List<ExperimentRecordEntity> records) {
        StringBuilder sb = new StringBuilder();
        sb.append(CSV_HEADER).append('\n');
        for (ExperimentRecordEntity r : records) {
            boolean exactA = isExactMatch(r.actualValue, r.resultA);
            boolean exactB = isExactMatch(r.actualValue, r.resultB);
            double accA = calculateDigitAccuracyPercent(r.actualValue, r.resultA);
            double accB = calculateDigitAccuracyPercent(r.actualValue, r.resultB);
            boolean fixA = needsManualCorrection(r.actualValue, r.resultA);
            boolean fixB = needsManualCorrection(r.actualValue, r.resultB);

            sb.append(escapeCsv(r.photoName)).append(',')
                    .append(escapeCsv(r.meterKind)).append(',')
                    .append(escapeCsv(r.lighting)).append(',')
                    .append(escapeCsv(r.actualValue)).append(',')
                    .append(escapeCsv(r.resultA)).append(',')
                    .append(escapeCsv(r.resultB)).append(',')
                    .append(exactA).append(',')
                    .append(exactB).append(',')
                    .append(String.format(Locale.US, "%.1f", accA)).append(',')
                    .append(String.format(Locale.US, "%.1f", accB)).append(',')
                    .append(r.timeAMs).append(',')
                    .append(r.timeBMs).append(',')
                    .append(fixA).append(',')
                    .append(fixB).append('\n');
        }
        return sb.toString();
    }

    @NonNull
    public static Summary computeSummary(@NonNull List<ExperimentRecordEntity> records) {
        int total = records.size();
        if (total == 0) {
            return new Summary(0, 0, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        }
        int exactA = 0;
        int exactB = 0;
        double sumAccA = 0.0;
        double sumAccB = 0.0;
        long sumTimeA = 0L;
        long sumTimeB = 0L;
        int fixA = 0;
        int fixB = 0;

        for (ExperimentRecordEntity r : records) {
            if (isExactMatch(r.actualValue, r.resultA)) {
                exactA++;
            } else {
                fixA++;
            }
            if (isExactMatch(r.actualValue, r.resultB)) {
                exactB++;
            } else {
                fixB++;
            }
            sumAccA += calculateDigitAccuracyPercent(r.actualValue, r.resultA);
            sumAccB += calculateDigitAccuracyPercent(r.actualValue, r.resultB);
            sumTimeA += r.timeAMs;
            sumTimeB += r.timeBMs;
        }

        return new Summary(
                total,
                exactA,
                exactB,
                (exactA * 100.0) / total,
                (exactB * 100.0) / total,
                sumAccA / total,
                sumAccB / total,
                (double) sumTimeA / total,
                (double) sumTimeB / total,
                (fixA * 100.0) / total,
                (fixB * 100.0) / total
        );
    }

    @NonNull
    public static String escapeCsv(@Nullable String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    @NonNull
    private static String safeTrim(@Nullable String s) {
        return s == null ? "" : s.trim();
    }
}
