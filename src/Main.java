import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Scanner;

/**
 * Starts a session using a local CSV file or the online HTML data.
 */
public class Main {
    private static final String USAGE = "Usage: java -jar dist/Apple_Finder.jar [--csv <data.csv>]";

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);

        if (args.length == 1 && args[0].equals("--help")) {
            out.println(USAGE);
            out.println("Required CSV columns: name, taste, description.");
            out.println("The source_url column may be omitted or left blank.");
            return;
        }

        boolean useCsv = args.length == 2 && args[0].equals("--csv") && !args[1].isBlank();

        if (args.length != 0 && !useCsv) {
            err.println(USAGE);
            System.exit(2);
            return;
        }

        try (Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
            if (useCsv) {
                AppleFinder.run(Path.of(args[1]), input, out);
                return;
            }

            try (HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build()) {
                AppleFinder.run(client, input, out);
            }
        } catch (InterruptedException e) {
            // An interrupted request clears the thread's interrupt flag. Restore it before exiting. 
            Thread.currentThread().interrupt();
            err.println("Interrupted while loading apple data.");
            System.exit(1);
        } catch (IOException | UncheckedIOException | IllegalArgumentException e) {
            err.println("Could not load data or read input: " + e.getMessage());
            System.exit(1);
        }
    }
}
