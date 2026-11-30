import java.io.IOException;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Runs the terminal menu for choosing and reading about recommended varieties.
 */
public class AppleFinder {
    private static final int QUIT = 0; // Menu choices start at 1, so 0 can signal quit or end of input. 
    private static final URI APPLES_FROM_NEW_YORK = URI.create("https://www.applesfromny.com/varieties/");

    public static void run(HttpClient client, Scanner in, PrintStream out)
            throws IOException, InterruptedException {
        run(client, APPLES_FROM_NEW_YORK, in, out);
    }

    public static void run(Path csvFile, Scanner in, PrintStream out) throws IOException {
        out.println("Welcome to Apple Finder!");
        out.println("Loading...");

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

    public static List<TasteProfile> recommend(List<TasteProfile> profiles, Preferences preferences) {
        if (profiles.isEmpty()) {
            throw new IllegalArgumentException("No varieties with taste profiles available.");
        }

        List<TasteProfile> matches = new ArrayList<>();
        int best = Integer.MAX_VALUE;

        for (TasteProfile profile : profiles) {
            int distance = markerDistance(profile, preferences);

            if (distance > best) {
                continue;
            }

            if (distance < best) {
                matches.clear();
                best = distance;
            }
            matches.add(profile);
        }
        return matches;
    }

    private static int markerDistance(TasteProfile profile, Preferences preferences) {
        Taste taste = profile.getTaste();
        int sweet = Math.abs(taste.getSweet() - preferences.getSweet());
        int tart = Math.abs(taste.getTart() - preferences.getTart());

        // Each preference carries equal weight. An exact match scores zero.
        return sweet + tart;
    }

    private static void runSession(List<TasteProfile> profiles, Scanner in,
                                   PrintStream out) throws IOException {
        while (true) {
            int sweet = readNumber(in, out, "Preferred sweetness", 4, "exit AppleFinder");

            if (sweet == QUIT) {
                break;
            }

            int tart = readNumber(in, out, "Preferred tartness", 4, "exit AppleFinder");

            if (tart == QUIT) {
                break;
            }

            Preferences preferences = new Preferences(sweet, tart);
            List<TasteProfile> matches = recommend(profiles, preferences);

            out.printf("%nYour preferences: sweetness %d/4, tartness %d/4.%n",
                    sweet, tart);

            if (markerDistance(matches.get(0), preferences) > 0) {
                out.println("Showing the closest profiles:");
            } else {
                out.println(matches.size() == 1 ? "Closest match:" : "Equally close matches:");
            }

            browseMatches(matches, in, out);
        }
        out.println("Thank you!");
    }

    private static void browseMatches(List<TasteProfile> matches, Scanner in, PrintStream out)
            throws IOException {
        for (int i = 0; i < matches.size(); i++) {
            out.printf("%d. %s%n", i + 1, matches.get(i).getApple().getName());
        }

        while (true) {
            int choice = readNumber(in, out, "Choose a variety to read about",
                    matches.size(), "return to preferences");

            if (choice == QUIT) {
                return;
            }
            printDescription(matches.get(choice - 1), out);
        }
    }

    private static void printDescription(TasteProfile profile, PrintStream out) {
        Apple apple = profile.getApple();
        Taste taste = profile.getTaste();

        out.println();
        out.println("Recommended variety: " + apple.getName());
        out.printf("Taste: %s (sweetness %d/4, tartness %d/4).%n",
                taste.getLabel(), taste.getSweet(), taste.getTart());

        String url = apple.getPageUrl();

        if (url.isEmpty()) {
            out.println("Description:");
        } else {
            out.println("Description (" + url + "):");
        }

        out.println(apple.getDescription());
        out.println();
    }

    private static int readNumber(Scanner in, PrintStream out, String prompt,
                                  int max, String quitAction) throws IOException {
        while (true) {
            out.printf("%s (1-%d, or q to %s): ", prompt, max, quitAction);
            out.flush();

            // Scanner reports both end of input and a read failure. Only a read failure has an exception.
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
                // Use the same retry message for text and out-of-range numbers.
            }
            out.printf("Please enter a whole number from 1 to %d, or q to %s.%n",
                    max, quitAction);
        }
    }
}
