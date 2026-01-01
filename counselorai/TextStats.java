package counselorai;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lightweight text stats for offline essay feedback. */
public final class TextStats {
    public final int charCount;
    public final int wordCount;
    public final int sentenceCount;
    public final double avgSentenceWords;
    public final double fleschReadingEase;
    public final Map<String, Integer> topWords;

    private TextStats(int charCount,
                      int wordCount,
                      int sentenceCount,
                      double avgSentenceWords,
                      double fleschReadingEase,
                      Map<String, Integer> topWords) {
        this.charCount = charCount;
        this.wordCount = wordCount;
        this.sentenceCount = sentenceCount;
        this.avgSentenceWords = avgSentenceWords;
        this.fleschReadingEase = fleschReadingEase;
        this.topWords = topWords;
    }

    public static TextStats analyze(String text) {
        String t = Strings.nullToEmpty(text).trim();
        int chars = t.length();

        List<String> words = Strings.splitWordsLower(t);
        int wc = words.size();

        int sc = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '.' || c == '!' || c == '?') {
                sc++;
            }
        }
        if (sc == 0 && wc > 0) {
            sc = 1;
        }

        double avg = sc == 0 ? 0.0 : ((double) wc) / sc;

        int syllables = 0;
        for (String w : words) {
            syllables += estimateSyllables(w);
        }
        // Flesch Reading Ease:
        // 206.835 - 1.015*(words/sentences) - 84.6*(syllables/words)
        double fre = 0.0;
        if (wc > 0 && sc > 0) {
            fre = 206.835 - 1.015 * (((double) wc) / sc) - 84.6 * (((double) syllables) / wc);
        }

        Map<String, Integer> freq = new HashMap<>();
        for (String w : words) {
            if (w.length() <= 2) {
                continue;
            }
            freq.put(w, freq.getOrDefault(w, 0) + 1);
        }
        Map<String, Integer> top = topN(freq, 8);

        return new TextStats(chars, wc, sc, avg, fre, top);
    }

    private static int estimateSyllables(String word) {
        String w = Strings.nullToEmpty(word).toLowerCase();
        if (w.isBlank()) {
            return 0;
        }
        int count = 0;
        boolean prevVowel = false;
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            boolean isVowel = "aeiouy".indexOf(c) >= 0;
            if (isVowel && !prevVowel) {
                count++;
            }
            prevVowel = isVowel;
        }
        // silent 'e'
        if (w.endsWith("e") && count > 1 && !w.endsWith("le")) {
            count--;
        }
        return Math.max(1, count);
    }

    private static Map<String, Integer> topN(Map<String, Integer> freq, int n) {
        Map<String, Integer> out = new HashMap<>();
        for (int i = 0; i < n; i++) {
            String bestK = null;
            int bestV = -1;
            for (Map.Entry<String, Integer> e : freq.entrySet()) {
                if (out.containsKey(e.getKey())) {
                    continue;
                }
                if (e.getValue() > bestV) {
                    bestV = e.getValue();
                    bestK = e.getKey();
                }
            }
            if (bestK == null) {
                break;
            }
            out.put(bestK, bestV);
        }
        return out;
    }
}

