import java.io.IOException;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Runs the terminal menu and recommends varieties that
 * best matches a user's Preferences.
 */
public class AppleFinder {
    private static final int OUTPUT_WIDTH = 80;
    private static final int QUIT = 0; // Menu choices starts at 1, so readNumber() returns 0 for quit or end of input.
    private static final URI APPLES_FROM_NEW_YORK = URI.create("https://www.applesfromny.com/varieties/");

    public static void run(HttpClient client, Scanner in, PrintStream out)
            throws IOException, InterruptedException {
        run(client, APPLES_FROM_NEW_YORK, in, out);
    }

    public static void run(Path csvFile, Scanner in, PrintStream out) throws IOException {
        out.println("Welcome to Apple Finder!");
        List<TasteProfile> profiles = AppleDataCsv.loadProfiles(csvFile);
        runSession(profiles, in, out);
    }

    public static void run(HttpClient client, URI newYorkAppleUri, Scanner in, PrintStream out)
            throws IOException, InterruptedException {
        out.println("Welcome to Apple Finder!");
        out.println("Loading...");

        List<TasteProfile> profiles = AppleData.loadProfiles(client, newYorkAppleUri);
        runSession(profiles, in, out);
    }

    public static List<TasteProfile> recommand(List<TasteProfile> profiles, Preferences preferences) {
        if (profiles.isEmpty()) {
            throw new IllegalArgumentException("No varieties with taste profiles available.");
        }

        List<TasteProfile> matches = new ArrayList<>();
        int best = Integer.MAX_VALUE;

        for (TasteProfile profile : profiles) {
            int distance = markerDistance(profile, preferences);

            if (distance < best) {
                best = distance;
                matches.clear();
            }

            // A separate 'if' keeps the apple that sets a new best distance from being skipped. 
            if (distance == best) {
                matches.add(profile);
            }
        }
        return List.copyOf(matches);
    }

    private static int markerDistance(TasteProfile profile, Preferences preferences) {
        Taste taste = profile.getTaste();
        int sweet = Math.abs(taste.getSweetness() - preferences.sweetness());
        int tart = Math.abs(taste.getTartness() - preferences.tartness());
        return sweet + tart;
    }

    private static void runSession(List<TasteProfile> profiles, Scanner in,
                                   PrintStream out) throws IOException {
        while (true) {
            int sweetness = readNumber(in, out, "Preferred sweetness", 4, "exit AppleFinder");

            if (sweetness == QUIT) {
                break;
            }

            int tartness = readNumber(in, out, "Preferred tartness", 4, "exit AppleFinder");

            if (tartness == QUIT) {
                break;
            }

            Preferences preferences = new Preferences(sweetness, tartness);
            List<TasteProfile> matches = recommand(profiles, preferences);

            out.printf("%nYour preferences: sweetness %d/4, tartness %d/4.%n",
                    sweetness, tartness);

            if (markerDistance(matches.get(0), preferences) > 0) {
                out.println("Showing the closest profiles:");
            } else {
                out.println(matches.size() == 1 ? "Closest match:" : "Equally close matches:");
            }

            for (int i = 0; i < matches.size(); i++) {
                out.printf("%d. %s%n", i + 1, matches.get(i).getApple().getName());
            }

            while (true) {
                int choice = readNumber(in, out, "Choose a variety to read about",
                        matches.size(), "return to preferences");

                if (choice == QUIT) {
                    break;
                }

                printDescription(matches.get(choice - 1), out);
            }
        }
        out.println("Thank you!");
    }

    private static void printDescription(TasteProfile profile, PrintStream out) {
        Apple apple = profile.getApple();
        Taste taste = profile.getTaste();

        out.println();
        out.println("Recommended variety: " + apple.getName());
        out.printf("Taste: %s (sweetness %d/4, tartness %d/4).%n",
                taste.getLabel(), taste.getSweetness(), taste.getTartness());

        String url = apple.getPageUrl();

        if (url.isEmpty()) {
            out.println("Description:");
        } else {
            out.println("Description (" + url + "):");
        }

        for (String line : wrapText(apple.getDescription(), outputWidth())) {
            out.println(line);
        }
        out.println();
    }

    private static int outputWidth() {
        String columns = System.getenv("COLUMNS");

        if (columns != null) {
            try {
                int width = Integer.parseInt(columns.strip());
                if (width > 0) {
                    return width;
                }
            } catch (NumberFormatException e) {
                // Use default width when COLUMNS is not a number.
            }
        }
        return OUTPUT_WIDTH;
    }

    public static List<String> wrapText(String text, int width) {
        if (width < 1) {
            throw new IllegalArgumentException("Width must be positive.");
        }

        String remaining = text.strip().replaceAll("\\s+", " ");
        List<String> lines = new ArrayList<>();

        while (remaining.codePointCount(0, remaining.length()) > width) {
            // Count whole characters so a line break won't split an emoji or special symbol in half
            int limit = remaining.offsetByCodePoints(0, width);
            int end = remaining.lastIndexOf(' ', limit);

            if (end <= 0) {
                end = limit;
            }

            lines.add(remaining.substring(0, end));
            remaining = remaining.substring(end).stripLeading();
        }

        if (!remaining.isEmpty()) {
            lines.add(remaining);
        }
        return List.copyOf(lines);
    }

    private static int readNumber(Scanner in, PrintStream out, String prompt,
                                  int max, String quitAction) throws IOException {
        while (true) {
            out.printf("%s (1-%d, or q to %s): ", prompt, max, quitAction);
            out.flush();

            if (!in.hasNextLine()) {
                if (in.ioException() != null) {
                    throw new IOException("Could not read terminal input.", in.ioException());
                }
                return QUIT;
            }

            String answer = in.nextLine().strip();

            if (answer.equalsIgnoreCase("q") || answer.equalsIgnoreCase("quit")) {
                return QUIT;
            }

            try {
                int number = Integer.parseInt(answer);
                if (number >= 1 && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // Use the same retry message for Text and out-of-range numbers.
            }
            out.printf("Please enter a whole number from 1 to %d, or q to %s.%n",
                       max, quitAction);
        }
    }
}
