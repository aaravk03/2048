package counselorai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class CollegeRecommender {
    public List<Recommendation> recommend(StudentProfile student, List<CollegeProfile> colleges) {
        List<Recommendation> out = new ArrayList<>();

        double a = student.academicIndex01();
        double r = student.rigorIndex01();
        double e = student.extracurricularIndex01();

        for (CollegeProfile c : colleges) {
            double bar = c.academicBar01();

            // Base delta: how far above/below the school's academic bar the student is.
            double delta = a - bar;

            // Adjustments:
            // - Strong rigor helps slightly at selective schools.
            // - Extracurriculars help more for highly selective schools (holistic review).
            double adj = 0.0;
            if (c.highlySelective) {
                adj += (r - 0.5) * 0.08;
                adj += (e - 0.5) * 0.10;
            } else {
                adj += (r - 0.5) * 0.04;
                adj += (e - 0.5) * 0.04;
            }

            double finalDelta = delta + adj;

            Recommendation.Category cat;
            if (finalDelta >= 0.12) {
                cat = Recommendation.Category.SAFETY;
            } else if (finalDelta >= -0.08) {
                cat = Recommendation.Category.MATCH;
            } else {
                cat = Recommendation.Category.REACH;
            }

            // Highly selective schools are almost always reaches; keep realism.
            if (c.highlySelective && cat == Recommendation.Category.SAFETY) {
                cat = Recommendation.Category.MATCH;
            }
            if (c.highlySelective && cat == Recommendation.Category.MATCH && finalDelta < 0.05) {
                cat = Recommendation.Category.REACH;
            }

            String rationale = buildRationale(student, c, finalDelta);
            out.add(new Recommendation(c, cat, rationale));
        }

        // Sort by category then by "closest match" (abs delta)
        out.sort(Comparator
                .comparing((Recommendation rec) -> rec.category)
                .thenComparing(rec -> Math.abs(scoreDelta(student, rec.college))));
        return out;
    }

    public String formatBuckets(List<Recommendation> recs, int perBucket) {
        List<Recommendation> reach = new ArrayList<>();
        List<Recommendation> match = new ArrayList<>();
        List<Recommendation> safety = new ArrayList<>();
        for (Recommendation r : recs) {
            switch (r.category) {
                case REACH -> reach.add(r);
                case MATCH -> match.add(r);
                case SAFETY -> safety.add(r);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== College List (starter dataset) ===\n\n");
        sb.append("Reach:\n");
        appendTop(sb, reach, perBucket);
        sb.append("\nMatch:\n");
        appendTop(sb, match, perBucket);
        sb.append("\nSafety:\n");
        appendTop(sb, safety, perBucket);
        return sb.toString().trim();
    }

    private void appendTop(StringBuilder sb, List<Recommendation> list, int n) {
        int limit = Math.min(n, list.size());
        if (limit == 0) {
            sb.append("- (none from current dataset)\n");
            return;
        }
        for (int i = 0; i < limit; i++) {
            Recommendation r = list.get(i);
            sb.append("- ").append(r.college.name)
                    .append(" (").append(r.college.state).append(")")
                    .append(": ").append(r.rationale).append("\n");
        }
    }

    private static String buildRationale(StudentProfile s, CollegeProfile c, double finalDelta) {
        StringBuilder sb = new StringBuilder();
        if (c.medianSat > 0 && s.sat != null) {
            int diff = s.sat - c.medianSat;
            if (diff >= 60) {
                sb.append("SAT above median; ");
            } else if (diff <= -60) {
                sb.append("SAT below median; ");
            } else {
                sb.append("SAT near median; ");
            }
        }
        if (c.typicalGpa > 0) {
            double diff = s.gpaUnweighted - c.typicalGpa;
            if (diff >= 0.15) {
                sb.append("GPA above typical; ");
            } else if (diff <= -0.15) {
                sb.append("GPA below typical; ");
            } else {
                sb.append("GPA near typical; ");
            }
        }
        if (c.testOptionalCommon && s.sat == null && s.act == null) {
            sb.append("test optional can help; ");
        }
        if (c.highlySelective) {
            sb.append("very selective; ");
        }
        sb.append("fit score Δ=").append(String.format(Locale.ROOT, "%.2f", finalDelta));
        return sb.toString().trim();
    }

    private static double scoreDelta(StudentProfile s, CollegeProfile c) {
        double a = s.academicIndex01();
        double bar = c.academicBar01();
        return a - bar;
    }
}

