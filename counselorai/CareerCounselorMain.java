package counselorai;

import java.util.List;

/**
 * CLI entrypoint for a career counselor / college application assistant agent.
 *
 * Run:
 *   javac -cp . counselorai/*.java
 *   java  -cp . counselorai.CareerCounselorMain
 */
public final class CareerCounselorMain {
    public static void main(String[] args) {
        ConsoleIO io = new ConsoleIO();

        io.println("Career Counselor AI Agent (USA College Applications)");
        io.println("Note: guidance only; admissions are holistic and not guaranteed.");
        io.println("");

        LLMClient llm = maybeCreateOpenAIClient();
        EssayReviewService essayService = new EssayReviewService(llm);
        ActivitiesService activitiesService = new ActivitiesService(io);
        CollegeRecommender recommender = new CollegeRecommender();

        List<Activity> sessionActivities = List.of();

        while (true) {
            io.println("");
            io.println("Choose a feature:");
            io.println("1) Essay review + improvement");
            io.println("2) Activities builder (Common App / College Board style)");
            io.println("3) College list (reach / match / safety) from grades + activities");
            io.println("4) Quit");

            int choice = io.readInt("Enter choice", 1, 4, 4);

            if (choice == 4) {
                io.println("Good luck — you’ve got this.");
                return;
            }

            switch (choice) {
                case 1 -> runEssay(io, essayService);
                case 2 -> sessionActivities = activitiesService.runActivityBuilder();
                case 3 -> runCollegeList(io, recommender, sessionActivities);
                default -> io.println("Unknown choice.");
            }
        }
    }

    private static void runEssay(ConsoleIO io, EssayReviewService essayService) {
        io.println("=== Essay Review ===");
        String context = io.readLine("College/prompt context (optional): ");
        String essay = io.readMultiline("Paste your essay text");
        io.println("");
        io.println(essayService.review(context, essay));
    }

    private static void runCollegeList(ConsoleIO io, CollegeRecommender recommender, List<Activity> activities) {
        io.println("=== College List Builder (Reach/Match/Safety) ===");
        double gpa = io.readDouble("Unweighted GPA (0.0-4.0)", 0.0, 4.0, 3.7);
        String weightedRaw = io.readLine("Weighted GPA (optional; press Enter to skip): ");
        Double wgpa = weightedRaw.isBlank() ? null : parseDoubleOrNull(weightedRaw);

        String satRaw = io.readLine("SAT score (400-1600) (optional; press Enter to skip): ");
        Integer sat = satRaw.isBlank() ? null : parseIntOrNull(satRaw);
        String actRaw = io.readLine("ACT score (1-36) (optional; press Enter to skip): ");
        Integer act = actRaw.isBlank() ? null : parseIntOrNull(actRaw);

        int rigor = io.readInt("Approx # of AP/IB/Honors courses taken (total)", 0, 30, 8);

        if (activities == null || activities.isEmpty()) {
            io.println("No activities in this session yet. You can run (2) Activities builder first for better results.");
        }

        StudentProfile profile = new StudentProfile(gpa, wgpa, sat, act, rigor, activities);
        List<Recommendation> recs = recommender.recommend(profile, CollegeData.colleges());

        int perBucket = io.readInt("How many colleges per bucket to show", 1, 15, 7);
        io.println("");
        io.println(recommender.formatBuckets(recs, perBucket));
    }

    private static LLMClient maybeCreateOpenAIClient() {
        String key = System.getenv("OPENAI_API_KEY");
        if (key == null || key.isBlank()) {
            return null;
        }
        String model = System.getenv("OPENAI_MODEL");
        return new OpenAIChatClient(key.trim(), model);
    }

    private static Integer parseIntOrNull(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Double parseDoubleOrNull(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception ignored) {
            return null;
        }
    }
}

