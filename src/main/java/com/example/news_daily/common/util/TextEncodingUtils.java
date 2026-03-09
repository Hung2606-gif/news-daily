package com.example.news_daily.common.util;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class TextEncodingUtils {

    private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");
    private static final String[] MOJIBAKE_MARKERS = {
            "Ã", "Â", "Æ’", "â€", "â‚¬", "�"
    };

    private TextEncodingUtils() {
    }

    public static String repairUtf8Mojibake(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }

        String current = value;
        for (int i = 0; i < 3; i++) {
            int currentScore = mojibakeScore(current);
            if (currentScore == 0) {
                break;
            }

            String repairedIso = decodeAsUtf8(current, StandardCharsets.ISO_8859_1);
            String repairedWin = decodeAsUtf8(current, WINDOWS_1252);

            String best = current;
            if (mojibakeScore(repairedIso) < mojibakeScore(best)) {
                best = repairedIso;
            }
            if (mojibakeScore(repairedWin) < mojibakeScore(best)) {
                best = repairedWin;
            }
            if (best.equals(current)) {
                break;
            }
            current = best;
        }
        return current;
    }

    public static String sanitizeTitle(String value) {
        String repaired = repairUtf8Mojibake(value);
        if (repaired == null) {
            return null;
        }
        return repaired.replaceAll("^[\\s\"'`“”‘’]+|[\\s\"'`“”‘’]+$", "");
    }

    public static String normalizeNotificationMessage(String value) {
        if (value == null || value.isBlank()) {
            return "Bài viết mới";
        }

        String repaired = repairUtf8Mojibake(value);
        boolean corrupted = looksLikeMojibake(value) || looksLikeMojibake(repaired);

        if (!corrupted) {
            return repaired;
        }

        int separator = repaired.indexOf(':');
        if (separator < 0) {
            return "Bài viết mới";
        }

        String title = sanitizeTitle(repaired.substring(separator + 1));
        if (title == null || title.isBlank()) {
            return "Bài viết mới";
        }
        return "Bài viết mới: " + title;
    }

    public static boolean looksLikeMojibake(String value) {
        return mojibakeScore(value) > 0;
    }

    private static String decodeAsUtf8(String value, Charset sourceCharset) {
        return new String(value.getBytes(sourceCharset), StandardCharsets.UTF_8);
    }

    private static int mojibakeScore(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }

        int score = 0;
        for (String marker : MOJIBAKE_MARKERS) {
            score += countOccurrences(value, marker);
        }

        String lower = value.toLowerCase(Locale.ROOT);
        if (lower.contains("mãƒ") || lower.contains("viã")) {
            score += 2;
        }
        return score;
    }

    private static int countOccurrences(String text, String token) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(token, index)) >= 0) {
            count++;
            index += token.length();
        }
        return count;
    }
}
