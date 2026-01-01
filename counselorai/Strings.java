package counselorai;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Strings {
    private Strings() {}

    public static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    public static String collapseWhitespace(String s) {
        return nullToEmpty(s).trim().replaceAll("\\s+", " ");
    }

    public static List<String> splitWordsLower(String s) {
        String cleaned = nullToEmpty(s).toLowerCase(Locale.ROOT);
        String[] parts = cleaned.split("[^a-z0-9']+");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            if (!p.isBlank()) {
                out.add(p);
            }
        }
        return out;
    }

    public static int countOccurrencesIgnoreCase(String haystack, String needle) {
        if (haystack == null || needle == null || needle.isEmpty()) {
            return 0;
        }
        String h = haystack.toLowerCase(Locale.ROOT);
        String n = needle.toLowerCase(Locale.ROOT);
        int count = 0;
        int idx = 0;
        while ((idx = h.indexOf(n, idx)) >= 0) {
            count++;
            idx += n.length();
        }
        return count;
    }

    public static String clampLength(String s, int maxChars) {
        if (s == null) {
            return "";
        }
        if (s.length() <= maxChars) {
            return s;
        }
        return s.substring(0, Math.max(0, maxChars - 3)) + "...";
    }
}

