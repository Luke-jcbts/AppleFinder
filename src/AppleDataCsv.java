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
 * Builds taste profiles from a UTF-8 CSV file.
 *
 * The required columns are name, taste, and description.
 * The source_url column is optional and may be left empty.
 *
 * Add --csv <file> to the end of the command line, where
 * <file> is the path to your CSV file. 
 */
final class AppleDataCsv {
    static List<TasteProfile> loadProfiles(Path file) throws IOException {
        // Let validateHeader report blank column names along with the other header errors.
        CSVFormat format = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true).get();

        int records = 1; // The header is the first record. A quoted field can span multiple lines in one record. 

        // Removes an invisible marker (\uFEFF) that some programs, including Excel, may add at the beginning of a UTF-8 CSV file.  
        try (Reader in = new InputStreamReader(BOMInputStream.builder().setPath(file).get(),
                     StandardCharsets.UTF_8.newDecoder());
             CSVParser csv = format.parse(in)) {
            List<String> header = validateHeader(csv.getHeaderNames());
            List<TasteProfile> profiles = new ArrayList<>();

            for (CSVRecord row : csv) {
                records++;
                profiles.add(readProfile(header, row, records));
            }

            if (profiles.isEmpty()) {
                throw new IOException("The CSV needs at least one variety below the header.");
            }
            return List.copyOf(profiles);
        } catch (UncheckedIOException e) {
            // Commons CSV wraps read errors that happen while advancing the for-each loop.
            throw new IOException("CSV record " + (records + 1) + ": " + e.getCause().getMessage(), e.getCause());
        }
    }

    private static List<String> validateHeader(List<String> header) throws IOException {
        if (header.isEmpty()) {
            throw new IOException("CSV is empty. Expected a header with name,taste,description.");
        }

        List<String> columns = new ArrayList<>();

        for (String heading : header) {
            String col = heading.strip().toLowerCase(Locale.ROOT); 

            if (col.isEmpty()) {
                throw new IOException("CSV column name is empty.");
            }
            
            // After normalization, headings like "Name" and " name " refer to the same column.
            if (columns.contains(col)) {
                throw new IOException("Duplicate CSV column: " + col);
            }
            columns.add(col);
        }

        for (String column : List.of("name", "taste", "description")) {
            if (!columns.contains(column)) {
                throw new IOException("CSV header is missing the '" + column + "' column.");
            }
        }
        return columns;
    }

    private static TasteProfile readProfile(List<String> header, CSVRecord row, int record)
            throws IOException {
        // The header determines how many fields to expect per row. 
        if (row.size() != header.size()) {
            throw new IOException("CSV record " + record + " has " + row.size()
                    + " fields. Expected " + header.size() + ".");
        }

        String name = row.get(header.indexOf("name")).strip();
        String description = row.get(header.indexOf("description")).strip();

        // name and description are required columns, so they cannot be empty. 
        if (name.isEmpty() || description.isEmpty()) {
            throw new IOException("CSV record " + record + " needs both a name and a description.");
        }

        String tasteText = row.get(header.indexOf("taste")).strip();
        Taste taste = parseTaste(tasteText, record);

        // Initializing an Apple object requires the url, so we need to check whether the source_url is missing.
        int urlColumn = header.indexOf("source_url");
        String url = urlColumn < 0 ? "" : row.get(urlColumn).strip();  
                
        return new TasteProfile(new Apple(name, url, description), taste);
    }

    private static Taste parseTaste(String text, int record) throws IOException {
        for (Taste t : Taste.values()) {
            // Accepts the enum name and display label; ignores case.
            if (t.name().equalsIgnoreCase(text.replace(' ', '_'))
                    || t.getLabel().equalsIgnoreCase(text)) {
                return t;
            }
        }
        throw new IOException("CSV record " + record + " has unknown taste '" + text
                + "'. Use an enum name or valid display label.");
    }
}
