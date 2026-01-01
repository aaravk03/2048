package counselorai;

import java.util.ArrayList;
import java.util.List;

public final class EssayReview {
    public final TextStats stats;
    public final List<String> strengths;
    public final List<String> issues;
    public final List<String> suggestedEdits;
    public final String rewrittenOpeningSuggestion;

    public EssayReview(TextStats stats) {
        this.stats = stats;
        this.strengths = new ArrayList<>();
        this.issues = new ArrayList<>();
        this.suggestedEdits = new ArrayList<>();
        this.rewrittenOpeningSuggestion = "";
    }
}

