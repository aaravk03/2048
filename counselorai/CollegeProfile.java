package counselorai;

public final class CollegeProfile {
    public final String name;
    public final String state;
    public final int medianSat;      // 400-1600 (0 if unknown)
    public final double typicalGpa;  // 0.0-4.0 (0 if unknown)
    public final boolean highlySelective;
    public final boolean testOptionalCommon;

    public CollegeProfile(String name,
                          String state,
                          int medianSat,
                          double typicalGpa,
                          boolean highlySelective,
                          boolean testOptionalCommon) {
        this.name = name;
        this.state = state;
        this.medianSat = medianSat;
        this.typicalGpa = typicalGpa;
        this.highlySelective = highlySelective;
        this.testOptionalCommon = testOptionalCommon;
    }

    public double academicBar01() {
        double g = typicalGpa <= 0 ? 0.8 : clamp01((typicalGpa - 2.0) / 2.0);
        double s = medianSat <= 0 ? 0.75 : clamp01((medianSat - 900.0) / 700.0);
        return clamp01(0.60 * g + 0.40 * s);
    }

    private static double clamp01(double v) {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }
}

