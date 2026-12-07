package uz.urinboydev.elektronhisoblagich.ocr;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts and scores meter reading digit sequences from ML Kit OCR text.
 * Used by Method B (cropped + preprocessed image + digit filtering rules).
 */
public final class MeterDigitFilter {

    private static final Pattern DIGIT_RUN_PATTERN = Pattern.compile("\\d+");
    private static final Pattern MODEL_CODE_PATTERN = Pattern.compile(".*[A-Za-z]{2,}\\d+.*");

    private MeterDigitFilter() {
    }

    /**
     * Method A simple extraction: keeps digits from raw OCR output.
     */
    @NonNull
    public static String extractRawDigits(@Nullable String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return "";
        }
        Matcher m = DIGIT_RUN_PATTERN.matcher(rawText);
        String best = "";
        while (m.find()) {
            String candidate = m.group();
            if (candidate.length() > best.length() && candidate.length() <= 8) {
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Method B filtered extraction:
     * 1. Normalizes common OCR character confusions inside numeric tokens (O->0, I/l->1, S->5, B->8).
     * 2. Penalizes obvious non-reading lines (220V, 50Hz, dates, serial/model codes).
     * 3. Boosts lines containing meter units (kWh, m3, etc.) and typical 4..7 digit runs.
     */
    @NonNull
    public static String extractBestReading(@Nullable String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return "";
        }

        String[] lines = rawText.split("\\r?\\n");
        List<Candidate> candidates = new ArrayList<>();

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String lower = trimmed.toLowerCase();
            boolean isSpecLine = lower.contains("hz")
                    || lower.contains("220v")
                    || lower.contains("230v")
                    || lower.contains("380v")
                    || lower.contains("gost")
                    || lower.contains("no.")
                    || lower.contains("№")
                    || MODEL_CODE_PATTERN.matcher(trimmed).matches()
                    || lower.matches(".*\\b\\d{2}\\.\\d{2}\\.\\d{4}\\b.*");

            boolean hasMeterUnit = lower.contains("kwh")
                    || lower.contains("kvt")
                    || lower.contains("квт")
                    || lower.contains("m3")
                    || lower.contains("m³")
                    || lower.contains("м3")
                    || lower.contains("м³");

            String collapsedSpaces = collapseDigitSpaces(trimmed);
            String normalized = normalizeLookalikeDigits(collapsedSpaces);

            Matcher matcher = DIGIT_RUN_PATTERN.matcher(normalized);
            while (matcher.find()) {
                String digits = matcher.group();
                if (digits.length() < 3 || digits.length() > 8) {
                    continue;
                }
                int score = scoreCandidate(digits, isSpecLine, hasMeterUnit);
                candidates.add(new Candidate(digits, score));
            }
        }

        if (candidates.isEmpty()) {
            return extractRawDigits(normalizeLookalikeDigits(rawText));
        }

        Candidate best = candidates.get(0);
        for (int i = 1; i < candidates.size(); i++) {
            Candidate current = candidates.get(i);
            if (current.score > best.score) {
                best = current;
            }
        }
        return best.digits;
    }

    @NonNull
    static String collapseDigitSpaces(@NonNull String input) {
        return input.replaceAll("(?<=\\d)\\s+(?=\\d)", "");
    }

    @NonNull
    static String normalizeLookalikeDigits(@NonNull String input) {
        String[] tokens = input.split("\\s+");
        StringBuilder out = new StringBuilder();
        for (String token : tokens) {
            if (out.length() > 0) {
                out.append(' ');
            }
            if (token.matches("^[A-Za-z]{2,}.*")) {
                out.append(token);
                continue;
            }
            int digitCount = 0;
            int confusableCount = 0;
            for (int i = 0; i < token.length(); i++) {
                char c = token.charAt(i);
                if (Character.isDigit(c)) {
                    digitCount++;
                } else if (isLookalike(c)) {
                    confusableCount++;
                }
            }
            if (digitCount >= 2 && (digitCount + confusableCount) == token.length()) {
                for (int i = 0; i < token.length(); i++) {
                    out.append(mapLookalike(token.charAt(i)));
                }
            } else {
                out.append(token);
            }
        }
        return out.toString();
    }

    private static boolean isLookalike(char c) {
        return c == 'O' || c == 'o' || c == 'D'
                || c == 'I' || c == 'l' || c == '|'
                || c == 'S' || c == 's'
                || c == 'B'
                || c == 'Z' || c == 'z';
    }

    private static char mapLookalike(char c) {
        switch (c) {
            case 'O':
            case 'o':
            case 'D':
                return '0';
            case 'I':
            case 'l':
            case '|':
                return '1';
            case 'S':
            case 's':
                return '5';
            case 'B':
                return '8';
            case 'Z':
            case 'z':
                return '2';
            default:
                return c;
        }
    }

    private static int scoreCandidate(@NonNull String digits, boolean isSpecLine, boolean hasMeterUnit) {
        int len = digits.length();
        int score = 0;
        if (len == 5) {
            score += 50;
        } else if (len == 6) {
            score += 48;
        } else if (len == 4) {
            score += 42;
        } else if (len == 7) {
            score += 36;
        } else if (len == 3) {
            score += 24;
        } else {
            score += 15;
        }
        if (hasMeterUnit) {
            score += 25;
        }
        if (isSpecLine) {
            score -= 35;
        }
        return score;
    }

    private static final class Candidate {
        final String digits;
        final int score;

        Candidate(String digits, int score) {
            this.digits = digits;
            this.score = score;
        }
    }
}
