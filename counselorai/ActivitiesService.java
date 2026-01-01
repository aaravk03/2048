package counselorai;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ActivitiesService {
    private final ConsoleIO io;

    public ActivitiesService(ConsoleIO io) {
        this.io = io;
    }

    public List<Activity> runActivityBuilder() {
        io.println("=== Activities Builder (Common App / College Board style) ===");
        List<Activity> activities = new ArrayList<>();
        while (true) {
            String add = io.readLine("Add an activity? (y/n): ").toLowerCase();
            if (add.startsWith("n")) {
                break;
            }
            String role = io.readLine("Position/Leadership (e.g., Founder, Captain, Member): ");
            String org = io.readLine("Organization/Club/Workplace: ");
            String desc = io.readLine("Description (what you did + impact, <= 150 chars ideal): ");
            int gStart = io.readInt("Start grade", 9, 12, 9);
            int gEnd = io.readInt("End grade", 9, 12, Math.max(gStart, 12));
            int hrs = io.readInt("Hours per week", 0, 80, 3);
            int wks = io.readInt("Weeks per year", 0, 52, 30);

            Activity a = new Activity(role, org, desc, gStart, gEnd, hrs, wks);
            activities.add(a);
            io.println("Added: " + a.toCommonAppLine());
            io.println("");
        }

        if (activities.isEmpty()) {
            io.println("No activities entered.");
            return activities;
        }

        io.println("Preview (Common App-style lines):");
        for (int i = 0; i < activities.size(); i++) {
            io.println((i + 1) + ". " + activities.get(i).toCommonAppLine());
        }
        io.println("");

        String outPath = io.readLine("Save to CSV file (enter path, or blank to skip): ");
        if (!outPath.isBlank()) {
            try {
                writeCsv(Path.of(outPath.trim()), activities);
                io.println("Saved activities CSV to: " + outPath.trim());
            } catch (IOException e) {
                io.println("Failed to write file: " + e.getMessage());
            }
        }

        return activities;
    }

    private void writeCsv(Path path, List<Activity> activities) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("\"Position/Leadership\",\"Organization\",\"Description\",\"GradeStart\",\"GradeEnd\",\"HoursPerWeek\",\"WeeksPerYear\"\n");
        for (Activity a : activities) {
            sb.append(a.toCsvRow()).append("\n");
        }
        Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
    }
}

