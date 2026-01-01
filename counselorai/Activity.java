package counselorai;

import java.util.Locale;

/**
 * A simplified activity entry similar to Common App / College Board activities sections.
 */
public final class Activity {
    public final String positionLeadership;
    public final String organization;
    public final String description;
    public final int gradesParticipatedStart; // 9-12
    public final int gradesParticipatedEnd;   // 9-12
    public final int hoursPerWeek;            // 0-80
    public final int weeksPerYear;            // 0-52

    public Activity(String positionLeadership,
                    String organization,
                    String description,
                    int gradesParticipatedStart,
                    int gradesParticipatedEnd,
                    int hoursPerWeek,
                    int weeksPerYear) {
        this.positionLeadership = Strings.collapseWhitespace(positionLeadership);
        this.organization = Strings.collapseWhitespace(organization);
        this.description = Strings.collapseWhitespace(description);
        this.gradesParticipatedStart = gradesParticipatedStart;
        this.gradesParticipatedEnd = gradesParticipatedEnd;
        this.hoursPerWeek = hoursPerWeek;
        this.weeksPerYear = weeksPerYear;
    }

    public String toCommonAppLine() {
        String grades = gradesParticipatedStart == gradesParticipatedEnd
                ? ("" + gradesParticipatedStart)
                : (gradesParticipatedStart + "-" + gradesParticipatedEnd);
        return positionLeadership + " — " + organization
                + " (" + grades + ", " + hoursPerWeek + " hrs/wk, " + weeksPerYear + " wks/yr): "
                + description;
    }

    public String toCsvRow() {
        return csv(positionLeadership) + ","
                + csv(organization) + ","
                + csv(description) + ","
                + gradesParticipatedStart + ","
                + gradesParticipatedEnd + ","
                + hoursPerWeek + ","
                + weeksPerYear;
    }

    private static String csv(String s) {
        String t = Strings.nullToEmpty(s);
        String escaped = t.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    public int estimatedImpactScore() {
        // Very rough heuristic: time + leadership keywords.
        int time = Math.min(80, Math.max(0, hoursPerWeek)) * Math.min(52, Math.max(0, weeksPerYear));
        int score = (int) Math.round(time / 40.0); // 0..~100 scaled down
        String p = (positionLeadership + " " + description).toLowerCase(Locale.ROOT);
        if (p.contains("president") || p.contains("founder") || p.contains("captain") || p.contains("lead")) {
            score += 8;
        }
        if (p.contains("state") || p.contains("national") || p.contains("international")) {
            score += 6;
        }
        return Math.max(0, score);
    }
}

