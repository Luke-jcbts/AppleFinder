import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

/**
 * Builds taste profiles by parsing HTML pages from the Apples from New York website.
 */
public final class AppleData {
    static List<TasteProfile> loadProfiles(HttpClient client, URI catalogUri)
            throws IOException, InterruptedException {
        Document doc = download(client, catalogUri);
        List<TasteProfile> profiles = new ArrayList<>();

        for (Element variety : doc.select(".apple-variety")) {
            Element heading = variety.selectFirst(".copy h2");
            if (heading == null || !heading.hasText()) {
                throw new IOException("Missing variety name on " + doc.location());
            }

            String name = heading.text();
            Taste taste = readTaste(variety, name);

            // A variety without a recognized marker has no ratings to compare with the user's preferences.
            if (taste != null) {
                Apple apple = readApple(client, variety, name);
                profiles.add(new TasteProfile(apple, taste));
            }
        }

        if (profiles.isEmpty()) {
            throw new IOException("No valid markers found on " + doc.location());
        }
        return profiles;
    }

    private static Apple readApple(HttpClient client, Element variety, String name)
            throws IOException, InterruptedException {
        Element link = variety.selectFirst(".copy a[href]:containsOwn(Learn More)");

        if (link == null || link.attr("href").isBlank()) {
            throw new IOException("Missing detail link for " + name + " on " + variety.baseUri());
        }

        String detailUrl = link.absUrl("href");

        if (detailUrl.isBlank()) {
            throw new IOException("Could not resolve the detail link for " + name + " on " + variety.baseUri());
        }

        Document detail;

        try {
            detail = download(client, URI.create(detailUrl));
        } catch (IllegalArgumentException ex) {
            throw new IOException("Invalid detail link for " + name + " on " + variety.baseUri(), ex);
        }

        String preview = variety.select(".copy > p").text();
        String description = parseDescription(detail, preview);

        return new Apple(name, detail.location(), description);
    }

    static String parseDescription(Document detail, String preview) throws IOException {
        Element heading = detail.selectFirst(".entry-content h1");
        List<String> paragraphs = new ArrayList<>();

        if (heading != null) {
            // The next heading starts a different section of the page and ends the variety description.
            for (Element sibling : heading.nextElementSiblings()) {
                if (sibling.is("h1, h2, h3, h4, h5, h6")) {
                    break;
                }

                if (sibling.normalName().equals("p") && sibling.hasText()) {
                    paragraphs.add(sibling.text());
                }
            }
        }

        if (paragraphs.isEmpty()) {
            if (!preview.isBlank()) {
                return preview;
            }
            throw new IOException("No description found on " + detail.location());
        }

        // Some detail pages repeat the preview before the full description.
        if (paragraphs.size() > 1 && paragraphs.get(0).equals(preview)) {
            paragraphs.remove(0);
        }

        return String.join(" ", paragraphs);
    }

    private static Taste readTaste(Element variety, String name) throws IOException {
        Taste taste = null;

        for (Element icon : variety.select(".sweet-tart-scale .scale-icon")) {
            for (int position = 1; position <= 10; position++) {
                // The position is encoded in a CSS class such as "scale-3".
                if (icon.hasClass("scale-" + position)) {
                    Taste markerTaste = Taste.fromMarkerPosition(position);

                    // Multiple markers are usable if they agree on the same taste category.
                    if (taste != null && taste != markerTaste) {
                        throw new IOException("Conflicting position markers for " + name);
                    }
                    taste = markerTaste;
                }
            }
        }
        return taste;
    }

    private static Document download(HttpClient client, URI uri)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "text/html")
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            String message = "Could not download " + uri;
            String reason = e.getMessage();

            if (reason != null && !reason.isBlank()) {
                message += " (" + reason + ")";
            }
            throw new IOException(message + ". Check your internet connection or use --csv <file> "
                    + "to load a local file.", e);
        }

        if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode() + " from " + uri);
        }

        // Use the final URL so jsoup can resolve relative links after redirects.
        return Jsoup.parse(response.body(), response.uri().toString());
    }
}
