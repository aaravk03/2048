package counselorai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class EssayReviewService {
    private final LLMClient llm; // may be null

    public EssayReviewService(LLMClient llm) {
        this.llm = llm;
    }

    public String review(String collegeOrPromptContext, String essayText) {
        String essay = Strings.nullToEmpty(essayText).trim();
        if (essay.isEmpty()) {
            return "No essay text provided.";
        }

        TextStats stats = TextStats.analyze(essay);

        List<String> strengths = new ArrayList<>();
        List<String> issues = new ArrayList<>();
        List<String> edits = new ArrayList<>();

        // Basic checks
        if (stats.wordCount < 250) {
            issues.add("Essay is short (" + stats.wordCount + " words). If the prompt allows, add one concrete scene and a reflection paragraph.");
        } else if (stats.wordCount > 750) {
            issues.add("Essay is long (" + stats.wordCount + " words). Consider trimming repetition and tightening the opening.");
        } else {
            strengths.add("Word count is in a typical range (" + stats.wordCount + " words).");
        }

        if (stats.avgSentenceWords > 24) {
            issues.add("Average sentence length is high (" + round1(stats.avgSentenceWords) + " words). Shorten or split a few long sentences for clarity.");
        } else if (stats.avgSentenceWords > 0) {
            strengths.add("Average sentence length is reasonable (" + round1(stats.avgSentenceWords) + " words).");
        }

        if (stats.fleschReadingEase < 45 && stats.wordCount > 120) {
            issues.add("Readability is dense (Flesch ≈ " + round1(stats.fleschReadingEase) + "). Reduce nested clauses; swap a few abstract nouns for concrete actions.");
        }

        // Repetition / overuse
        if (!stats.topWords.isEmpty()) {
            StringBuilder sb = new StringBuilder("Most frequent words (excluding short words): ");
            stats.topWords.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                    .limit(8)
                    .forEach(e -> sb.append(e.getKey()).append("×").append(e.getValue()).append("  "));
            edits.add(sb.toString().trim());
        }

        int iCount = Strings.countOccurrencesIgnoreCase(essay, " I ");
        iCount += Strings.countOccurrencesIgnoreCase(" " + essay, " i ");
        if (iCount > 30 && stats.wordCount > 500) {
            issues.add("The essay uses “I” frequently. That’s normal, but try varying sentence structure and focusing on actions/details to avoid sounding repetitive.");
        }

        // Clichés
        String lower = essay.toLowerCase(Locale.ROOT);
        List<String> cliches = List.of(
                "since i was young",
                "ever since i was a child",
                "it all started when",
                "i learned a lot",
                "changed my life",
                "step out of my comfort zone",
                "make a difference",
                "pushed me to my limits",
                "at the end of the day"
        );
        Set<String> foundCliches = new HashSet<>();
        for (String c : cliches) {
            if (lower.contains(c)) {
                foundCliches.add(c);
            }
        }
        if (!foundCliches.isEmpty()) {
            issues.add("Potential cliché phrases detected: " + String.join(", ", foundCliches) + ". Consider replacing with a specific moment, image, or detail.");
        }

        // Passive voice heuristic: "was|were|is|are|been" + "ed"
        int passiveHits = 0;
        for (String marker : List.of(" was ", " were ", " is ", " are ", " been ")) {
            int idx = 0;
            String h = " " + lower + " ";
            while ((idx = h.indexOf(marker, idx)) >= 0) {
                int start = idx + marker.length();
                int end = Math.min(h.length(), start + 20);
                String window = h.substring(start, end);
                if (window.matches("[a-z\\-]+ed\\b.*")) {
                    passiveHits++;
                }
                idx = start;
            }
        }
        if (passiveHits >= 6 && stats.wordCount > 250) {
            edits.add("Consider converting some passive constructions to active voice (I did X / we built Y / I chose Z) to strengthen ownership.");
        }

        // Opening paragraph note
        String opening = firstParagraph(essay);
        if (opening.length() < 120) {
            issues.add("Opening is very brief. Consider starting with a concrete “scene” (time/place/action) before explaining context.");
        } else {
            strengths.add("You have an identifiable opening paragraph; make sure it clearly sets the tone and stakes.");
        }

        // Build offline report
        StringBuilder report = new StringBuilder();
        report.append("=== Essay Review (USA college apps) ===\n");
        if (!Strings.nullToEmpty(collegeOrPromptContext).isBlank()) {
            report.append("Context: ").append(Strings.clampLength(collegeOrPromptContext.trim(), 140)).append("\n");
        }
        report.append("\n");
        report.append("Stats:\n");
        report.append("- Words: ").append(stats.wordCount).append("\n");
        report.append("- Sentences: ").append(stats.sentenceCount).append("\n");
        report.append("- Avg sentence length: ").append(round1(stats.avgSentenceWords)).append(" words\n");
        report.append("- Readability (Flesch): ").append(round1(stats.fleschReadingEase)).append("\n");
        report.append("\n");

        if (!strengths.isEmpty()) {
            report.append("Strengths:\n");
            for (String s : strengths) {
                report.append("- ").append(s).append("\n");
            }
            report.append("\n");
        }

        if (!issues.isEmpty()) {
            report.append("High-impact improvements:\n");
            for (String s : issues) {
                report.append("- ").append(s).append("\n");
            }
            report.append("\n");
        }

        if (!edits.isEmpty()) {
            report.append("Line-level / style notes:\n");
            for (String s : edits) {
                report.append("- ").append(s).append("\n");
            }
            report.append("\n");
        }

        report.append("Suggested revision plan (fast):\n");
        report.append("- Make the opening a specific scene (2–5 sentences) → then reflection.\n");
        report.append("- Add 1–2 “proof” details (numbers, names of roles, what you built/changed).\n");
        report.append("- End with a forward-looking sentence tying values → college environment.\n");

        // Optional LLM enhancement
        if (llm != null) {
            try {
                report.append("\n");
                report.append("=== Optional AI rewrite suggestions (LLM) ===\n");
                String sys = "You are a US college admissions essay coach. Be kind, specific, and practical. "
                        + "Do not fabricate facts. Keep the student's voice. Provide actionable edits and a rewritten opening.";
                String user = "Prompt/college context: " + Strings.nullToEmpty(collegeOrPromptContext).trim() + "\n\n"
                        + "Essay:\n" + essay + "\n\n"
                        + "Return:\n"
                        + "1) 5-8 bullet points of the highest-impact edits\n"
                        + "2) A rewritten opening paragraph (<= 120 words) that preserves meaning\n"
                        + "3) 3 sentence-level edits (quote original sentence then improved version)\n";
                String llmOut = llm.complete(sys, user);
                report.append(llmOut.trim()).append("\n");
            } catch (RuntimeException e) {
                report.append("\n(LLM call failed; showing offline feedback only.)\n");
            }
        }

        return report.toString().trim();
    }

    private static String firstParagraph(String essay) {
        String[] parts = Strings.nullToEmpty(essay).trim().split("\\n\\s*\\n");
        if (parts.length == 0) {
            return "";
        }
        return parts[0].trim();
    }

    private static String round1(double v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }
}

