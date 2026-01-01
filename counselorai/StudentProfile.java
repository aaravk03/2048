package counselorai;

import java.util.ArrayList;
import java.util.List;

public final class StudentProfile {
    public final double gpaUnweighted; // 0.0-4.0
    public final Double gpaWeighted;   // may be null
    public final Integer sat;          // 400-1600, may be null
    public final Integer act;          // 1-36, may be null
    public final int apIbHonorsCount;  // rough rigor proxy
    public final List<Activity> activities;

    public StudentProfile(double gpaUnweighted,
                          Double gpaWeighted,
                          Integer sat,
                          Integer act,
                          int apIbHonorsCount,
                          List<Activity> activities) {
        this.gpaUnweighted = gpaUnweighted;
        this.gpaWeighted = gpaWeighted;
        this.sat = sat;
        this.act = act;
        this.apIbHonorsCount = apIbHonorsCount;
        this.activities = activities == null ? new ArrayList<>() : new ArrayList<>(activities);
    }

    public double academicIndex01() {
        double g = clamp01((gpaUnweighted - 2.0) / 2.0);
        double s = sat01();
        // weight GPA slightly more than tests (many schools are test-optional)
        return clamp01(0.65 * g + 0.35 * s);
    }

    public double rigorIndex01() {
        // 0 courses -> 0.1, 12+ -> ~1.0
        double v = 0.1 + Math.min(12, Math.max(0, apIbHonorsCount)) / 12.0 * 0.9;
        return clamp01(v);
    }

    public double extracurricularIndex01() {
        if (activities.isEmpty()) {
            return 0.2;
        }
        int total = 0;
        for (Activity a : activities) {
            total += a.estimatedImpactScore();
        }
        double avg = (double) total / activities.size();
        // avg 0..~25+ -> map to 0..1
        return clamp01(avg / 25.0);
    }

    private double sat01() {
        Integer s = sat;
        if (s == null && act != null) {
            // rough ACT->SAT mapping midpoint
            s = 800 + act * 20;
        }
        if (s == null) {
            return 0.55; // neutral default if test optional / not provided
        }
        return clamp01((s - 900.0) / 700.0);
    }

    private static double clamp01(double v) {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }
}

