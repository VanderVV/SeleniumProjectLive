package framework.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a CSV from the classpath into the Object[][] shape a TestNG @DataProvider expects.
 * The first line is a header and is skipped; blank lines and lines starting with # are ignored.
 * Keep passwords OUT of CSV files - put a secret KEY in the file and resolve it with Secrets.get(key).
 */
public final class CsvReader {

    private CsvReader() {
    }

    /** Same as {@link #read(String)} but keeps only the picked rows (see {@link RowFilter#apply}). */
    public static Object[][] read(String classpathFile, String rows) {
        return RowFilter.apply(classpathFile, readHeader(classpathFile), read(classpathFile), rows);
    }

    /**
     * Reads the file and applies the row filter for THIS file: -Dcsv.rows.&lt;file name without .csv&gt;=1,2,5
     * (e.g. csv.rows.login_users), falling back to the global -Dcsv.rows. Neither set = every row.
     */
    public static Object[][] readSelected(String classpathFile) {
        return read(classpathFile, RowFilter.selectionFor(classpathFile));
    }

    private static String[] readHeader(String classpathFile) {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(classpathFile);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String[] cells = reader.readLine().split(",", -1);
            for (int i = 0; i < cells.length; i++) cells[i] = cells[i].trim();
            return cells;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + classpathFile, e);
        }
    }

    public static Object[][] read(String classpathFile) {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(classpathFile)) {
            if (in == null) {
                throw new IllegalArgumentException("Test data file not found on classpath: " + classpathFile);
            }
            List<Object[]> rows = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                reader.readLine(); // header
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank() || line.startsWith("#")) continue;
                    String[] cells = line.split(",", -1);
                    for (int i = 0; i < cells.length; i++) cells[i] = cells[i].trim();
                    rows.add(cells);
                }
            }
            return rows.toArray(new Object[0][]);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + classpathFile, e);
        }
    }
}
