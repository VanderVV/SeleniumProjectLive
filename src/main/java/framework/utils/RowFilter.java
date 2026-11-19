package framework.utils;

import framework.config.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Shared by CsvReader and ExcelReader: keeps only the rows picked by csv.rows (see {@link #apply}). */
final class RowFilter {

    private RowFilter() {
    }


    static String selectionFor(String file) {
        String name = file.substring(file.lastIndexOf('/') + 1);
        int dot = name.lastIndexOf('.');
        if (dot > 0) name = name.substring(0, dot);
        return Config.get("csv.rows." + name, Config.get("csv.rows"));
    }

    /**
     * Accepts "5", "2,5", "3-5", "1,4-6", or text found in the description column. Numbers match the "test_id"
     * column when the file has one, otherwise the 1-based row position (header not counted). Blank = every row.
     */
    static Object[][] apply(String file, String[] header, Object[][] all, String rows) {
        if (rows == null || rows.isBlank()) return all;

        List<String> cols = Arrays.asList(header);
        int idCol = cols.indexOf("test_id");
        int descCol = cols.indexOf("description");
        if (descCol < 0) descCol = idCol >= 0 ? 1 : 0;

        Set<Integer> wanted = new TreeSet<>();
        boolean numeric = rows.matches("[\\d,\\-\\s]+");
        if (numeric) {
            for (String part : rows.split(",")) {
                String[] range = part.trim().split("-");
                int from = Integer.parseInt(range[0].trim());
                int to = range.length > 1 ? Integer.parseInt(range[1].trim()) : from;
                for (int i = from; i <= to; i++) wanted.add(i);
            }
        }
        List<Object[]> picked = new ArrayList<>();
        for (int i = 0; i < all.length; i++) {
            boolean hit;
            if (numeric) {
                String id = idCol >= 0 ? String.valueOf(all[i][idCol]).trim() : String.valueOf(i + 1);
                hit = id.matches("\\d+") && wanted.contains(Integer.parseInt(id));
            } else {
                hit = String.valueOf(all[i][descCol]).toLowerCase().contains(rows.trim().toLowerCase());
            }
            if (hit) picked.add(all[i]);
        }
        if (picked.isEmpty()) {
            throw new IllegalArgumentException("csv.rows='" + rows + "' matched nothing in " + file
                    + " (it has " + all.length + " data rows)");
        }
        return picked.toArray(new Object[0][]);
    }
}
