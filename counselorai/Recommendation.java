package counselorai;

public final class Recommendation {
    public enum Category { REACH, MATCH, SAFETY }

    public final CollegeProfile college;
    public final Category category;
    public final String rationale;

    public Recommendation(CollegeProfile college, Category category, String rationale) {
        this.college = college;
        this.category = category;
        this.rationale = rationale;
    }
}

