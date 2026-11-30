import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.input.BOMInputStream;

/**
 * Loads name, taste, and description from a UTF-8 CSV. The source_url column is optional.
 */
final class AppleDataCsv {
    static List<TasteProfile> loadProfiles(Path file) throws IOException {
        // Let validateHeader report blank column names along with the other header errors.
        CSVFormat format = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true).get();

        // Count CSV records, including the header, because a quoted field can span lines.
        int recordNumber = 1;

        // Skip an optional byte-order mark so it doesn't become part of the first column name.
        try (Reader in = new InputStreamReader(BOMInputStream.builder().setPath(file).get(),
                     StandardCharsets.UTF_8.newDecoder());
             CSVParser csv = format.parse(in)) {
            List<String> header = validateHeader(csv.getHeaderNames());
            List<TasteProfile> profiles = new ArrayList<>();

            for (CSVRecord row : csv) {
                recordNumber++;
                profiles.add(readProfile(header, row, recordNumber));
            }

            if (profiles.isEmpty()) {
                throw new IOException("The CSV needs at least one variety below the header.");
            }
            return profiles;
        } catch (UncheckedIOException e) {
            // Commons CSV wraps read errors that happen while advancing the for-each loop.
            throw new IOException("CSV record " + (recordNumber + 1) + ": " + e.getCause().getMessage(), e.getCause());
        }
    }

    private static List<String> validateHeader(List<String> header) throws IOException {
        if (header.isEmpty()) {
            throw new IOException("CSV is empty. Expected a header with name,taste,description.");
        }

        List<String> columns = new ArrayList<>();

        for (String heading : header) {
            String columnName = heading.strip().toLowerCase(Locale.ROOT);

            if (columnName.isEmpty()) {
                throw new IOException("CSV column name is empty.");
            }

            // After normalization, headings like "Name" and " name " refer to the same column.
            if (columns.contains(columnName)) {
                throw new IOException("Duplicate CSV column: " + columnName);
            }
            columns.add(columnName);
        }

        for (String column : List.of("name", "taste", "description")) {
            if (!columns.contains(column)) {
                throw new IOException("CSV header is missing the '" + column + "' column.");
            }
        }
        return columns;
    }

    private static TasteProfile readProfile(List<String> header, CSVRecord row, int recordNumber)
            throws IOException {
        if (row.size() != header.size()) {
            throw new IOException("CSV record " + recordNumber + " has " + row.size()
                    + " fields. Expected " + header.size() + ".");
        }

        String name = row.get(header.indexOf("name")).strip();
        String description = row.get(header.indexOf("description")).strip();

        if (name.isEmpty() || description.isEmpty()) {
            throw new IOException("CSV record " + recordNumber + " needs both a name and a description.");
        }

        String text = row.get(header.indexOf("taste")).strip();
        Taste taste = parseTaste(text, recordNumber);

        int urlColumn = header.indexOf("source_url");
        String sourceUrl = urlColumn < 0 ? "" : row.get(urlColumn).strip();

        return new TasteProfile(new Apple(name, sourceUrl, description), taste);
    }

    private static Taste parseTaste(String text, int recordNumber) throws IOException {
        String enumName = text.replace(' ', '_');

        for (Taste taste : Taste.values()) {
            if (taste.name().equalsIgnoreCase(enumName) || taste.getLabel().equalsIgnoreCase(text)) {
                return taste;
            }
        }
        throw new IOException("CSV record " + recordNumber + " has unknown taste '" + text
                + "'. Use an enum name or valid display label.");
    }
}
