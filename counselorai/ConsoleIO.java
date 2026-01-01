package counselorai;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/** Simple console I/O helpers for interactive CLI flows. */
public final class ConsoleIO {
    private final BufferedReader in;

    public ConsoleIO() {
        this.in = new BufferedReader(new InputStreamReader(System.in));
    }

    public void println(String s) {
        System.out.println(s);
    }

    public void print(String s) {
        System.out.print(s);
    }

    public String readLine(String prompt) {
        try {
            print(prompt);
            String line = in.readLine();
            return line == null ? "" : line.trim();
        } catch (IOException e) {
            throw new RuntimeException("Failed reading from stdin", e);
        }
    }

    public int readInt(String prompt, int minInclusive, int maxInclusive, int defaultValue) {
        while (true) {
            String raw = readLine(prompt + " [" + minInclusive + "-" + maxInclusive + "] (default " + defaultValue + "): ");
            if (raw.isEmpty()) {
                return defaultValue;
            }
            try {
                int v = Integer.parseInt(raw);
                if (v < minInclusive || v > maxInclusive) {
                    println("Please enter a number in range " + minInclusive + " to " + maxInclusive + ".");
                    continue;
                }
                return v;
            } catch (NumberFormatException ignored) {
                println("Please enter a valid integer.");
            }
        }
    }

    public double readDouble(String prompt, double minInclusive, double maxInclusive, double defaultValue) {
        while (true) {
            String raw = readLine(prompt + " [" + minInclusive + "-" + maxInclusive + "] (default " + defaultValue + "): ");
            if (raw.isEmpty()) {
                return defaultValue;
            }
            try {
                double v = Double.parseDouble(raw);
                if (v < minInclusive || v > maxInclusive) {
                    println("Please enter a number in range " + minInclusive + " to " + maxInclusive + ".");
                    continue;
                }
                return v;
            } catch (NumberFormatException ignored) {
                println("Please enter a valid number.");
            }
        }
    }

    /**
     * Read a multi-line input block. User ends input by typing a single line:
     * END
     */
    public String readMultiline(String headerPrompt) {
        println(headerPrompt);
        println("(Paste/type your text. Finish with a line containing exactly: END)");
        StringBuilder sb = new StringBuilder();
        while (true) {
            String line;
            try {
                line = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException("Failed reading from stdin", e);
            }
            if (line == null) {
                break;
            }
            if (line.trim().equals("END")) {
                break;
            }
            sb.append(line).append('\n');
        }
        return sb.toString().trim();
    }
}

