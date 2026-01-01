package counselorai;

import java.util.List;

/**
 * Small starter dataset (expand as needed).
 *
 * Values are approximate and intended for demonstration only.
 */
public final class CollegeData {
    private CollegeData() {}

    public static List<CollegeProfile> colleges() {
        return List.of(
                new CollegeProfile("Harvard University", "MA", 1520, 3.9, true, true),
                new CollegeProfile("Stanford University", "CA", 1520, 3.9, true, true),
                new CollegeProfile("MIT", "MA", 1540, 3.9, true, true),
                new CollegeProfile("Princeton University", "NJ", 1530, 3.9, true, true),
                new CollegeProfile("Yale University", "CT", 1520, 3.9, true, true),
                new CollegeProfile("Columbia University", "NY", 1510, 3.9, true, true),
                new CollegeProfile("University of Chicago", "IL", 1530, 3.9, true, true),
                new CollegeProfile("Duke University", "NC", 1510, 3.9, true, true),
                new CollegeProfile("Northwestern University", "IL", 1490, 3.9, true, true),
                new CollegeProfile("Brown University", "RI", 1500, 3.9, true, true),
                new CollegeProfile("Cornell University", "NY", 1480, 3.8, true, true),
                new CollegeProfile("University of Pennsylvania", "PA", 1500, 3.9, true, true),
                new CollegeProfile("Johns Hopkins University", "MD", 1520, 3.9, true, true),
                new CollegeProfile("Caltech", "CA", 1550, 3.9, true, true),

                new CollegeProfile("University of California, Berkeley", "CA", 1410, 3.8, true, true),
                new CollegeProfile("University of California, Los Angeles", "CA", 1400, 3.8, true, true),
                new CollegeProfile("University of Michigan—Ann Arbor", "MI", 1430, 3.8, true, true),
                new CollegeProfile("University of Virginia", "VA", 1410, 3.8, true, true),
                new CollegeProfile("University of North Carolina at Chapel Hill", "NC", 1380, 3.7, true, true),
                new CollegeProfile("Georgia Institute of Technology", "GA", 1460, 3.8, true, true),
                new CollegeProfile("Carnegie Mellon University", "PA", 1510, 3.9, true, true),
                new CollegeProfile("University of Southern California", "CA", 1450, 3.8, true, true),
                new CollegeProfile("New York University", "NY", 1480, 3.7, true, true),

                new CollegeProfile("Pennsylvania State University (University Park)", "PA", 1280, 3.6, false, true),
                new CollegeProfile("Rutgers University—New Brunswick", "NJ", 1310, 3.6, false, true),
                new CollegeProfile("University of Massachusetts Amherst", "MA", 1330, 3.6, false, true),
                new CollegeProfile("University of Washington", "WA", 1350, 3.7, false, true),
                new CollegeProfile("University of Wisconsin—Madison", "WI", 1360, 3.7, false, true),
                new CollegeProfile("Ohio State University", "OH", 1340, 3.6, false, true),
                new CollegeProfile("Purdue University", "IN", 1330, 3.6, false, true),
                new CollegeProfile("University of Maryland—College Park", "MD", 1370, 3.7, false, true),

                new CollegeProfile("Arizona State University", "AZ", 1210, 3.4, false, true),
                new CollegeProfile("University of Arizona", "AZ", 1230, 3.4, false, true),
                new CollegeProfile("University of Alabama", "AL", 1180, 3.4, false, true),
                new CollegeProfile("Iowa State University", "IA", 1190, 3.4, false, true)
        );
    }
}

