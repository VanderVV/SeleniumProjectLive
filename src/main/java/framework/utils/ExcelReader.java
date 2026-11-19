package framework.utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Apache POI twin of {@link CsvReader}: reads an .xlsx/.xls from the classpath into the Object[][] a TestNG
 * @DataProvider expects. Row 1 is the header; blank rows and rows whose first cell starts with # are skipped.
 * Every cell comes back as the text Excel displays (so test_id 1 stays "1", not "1.0").
 * Row filtering (-Dcsv.rows=..., -Dcsv.rows.&lt;file&gt;=...) works exactly as for CSV.
 * Keep passwords OUT of the workbook - store a secret KEY and resolve it with Secrets.get(key).
 */
public final class ExcelReader {

    private ExcelReader() {
    }

    /** First sheet, filtered by csv.rows settings. */
    public static Object[][] readSelected(String classpathFile) {
        return readSelected(classpathFile, null);
    }

    /** Named sheet (null = first sheet), filtered by csv.rows settings. */
    public static Object[][] readSelected(String classpathFile, String sheetName) {
        return read(classpathFile, sheetName, RowFilter.selectionFor(classpathFile));
    }

    public static Object[][] read(String classpathFile) {
        return read(classpathFile, null, null);
    }

    public static Object[][] read(String classpathFile, String sheetName, String rows) {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(classpathFile)) {
            if (in == null) {
                throw new IllegalArgumentException("Test data file not found on classpath: " + classpathFile);
            }
            try (Workbook workbook = WorkbookFactory.create(in)) {
                Sheet sheet = sheetName == null ? workbook.getSheetAt(0) : workbook.getSheet(sheetName);
                if (sheet == null) {
                    throw new IllegalArgumentException("Sheet '" + sheetName + "' not found in " + classpathFile);
                }
                DataFormatter formatter = new DataFormatter();
                FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

                Row headerRow = sheet.getRow(sheet.getFirstRowNum());
                int width = headerRow.getLastCellNum();
                String[] header = new String[width];
                for (int c = 0; c < width; c++) header[c] = text(headerRow.getCell(c), formatter, evaluator);

                List<Object[]> data = new ArrayList<>();
                for (int r = sheet.getFirstRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;
                    String[] cells = new String[width];
                    boolean blank = true;
                    for (int c = 0; c < width; c++) {
                        cells[c] = text(row.getCell(c), formatter, evaluator);
                        if (!cells[c].isEmpty()) blank = false;
                    }
                    if (blank || cells[0].startsWith("#")) continue;
                    data.add(cells);
                }
                return RowFilter.apply(classpathFile, header, data.toArray(new Object[0][]), rows);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + classpathFile, e);
        }
    }

    private static String text(Cell cell, DataFormatter formatter, FormulaEvaluator evaluator) {
        return cell == null ? "" : formatter.formatCellValue(cell, evaluator).trim();
    }
}
