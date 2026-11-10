package com.estateconnect.app.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

/**
 * Turns rows of values into an Excel workbook ({@code .xlsx}) with Apache POI.
 *
 * <p>What the file looks like: one sheet, a bold header row that stays visible
 * while scrolling, a filter button on every column, and columns wide enough for
 * their content. Numbers stay numbers and dates stay dates, so Excel can sort,
 * filter and sum them.</p>
 *
 * <p><b>Why {@link SXSSFWorkbook}.</b> The "streaming" workbook keeps only the
 * last {@value #ROWS_IN_MEMORY} rows in memory and writes older ones to a
 * temporary file, so an export of tens of thousands of rows does not fill the
 * server's memory. The temporary file is deleted at the end.</p>
 *
 * <p><b>No formula injection.</b> Text is always written as a text cell, never
 * as a formula, so a message such as {@code =HYPERLINK(...)} is shown as plain
 * text and never runs when the admin opens the file.</p>
 */
public final class ExcelExporter {

    /** Rows kept in memory while writing; older rows go to a temporary file. */
    static final int ROWS_IN_MEMORY = 200;
    /** Column width limits, in characters. */
    static final int MIN_COLUMN_CHARS = 8;
    static final int MAX_COLUMN_CHARS = 60;
    /** Excel measures column width in 1/256ths of a character. */
    static final int WIDTH_UNITS_PER_CHAR = 256;
    static final String DATE_FORMAT = "yyyy-mm-dd";

    private ExcelExporter() {
        // static helpers only
    }

    /**
     * Builds the workbook.
     *
     * @param sheetName name of the sheet tab, e.g. "Inquiries"
     * @param headers   column titles
     * @param rows      the values of each row, in the same order as the headers.
     *                  Supported: {@link Number}, {@link LocalDate},
     *                  anything else as text;
     *                  null becomes an empty cell
     * @return the {@code .xlsx} file as bytes
     */
    public static byte[] toXlsx(String sheetName, List<String> headers, List<List<Object>> rows) {
        SXSSFWorkbook workbook = new SXSSFWorkbook(ROWS_IN_MEMORY);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            SXSSFSheet sheet = workbook.createSheet(sheetName);
            Styles styles = new Styles(workbook);
            int[] widths = new int[headers.size()];

            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < headers.size(); col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(headers.get(col));
                cell.setCellStyle(styles.header);
                widths[col] = headers.get(col).length();
            }

            for (int r = 0; r < rows.size(); r++) {
                Row row = sheet.createRow(r + 1);
                List<Object> values = rows.get(r);
                for (int col = 0; col < values.size() && col < headers.size(); col++) {
                    int length = writeCell(row.createCell(col), values.get(col), styles);
                    widths[col] = Math.max(widths[col], length);
                }
            }

            for (int col = 0; col < widths.length; col++) {
                int chars = Math.min(Math.max(widths[col] + 2, MIN_COLUMN_CHARS), MAX_COLUMN_CHARS);
                sheet.setColumnWidth(col, chars * WIDTH_UNITS_PER_CHAR);
            }
            sheet.createFreezePane(0, 1);
            sheet.setAutoFilter(new CellRangeAddress(0, Math.max(rows.size(), 1), 0, headers.size() - 1));

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not build the Excel file", exception);
        } finally {
            workbook.dispose();
            closeQuietly(workbook);
        }
    }

    /**
     * Writes one value with the right cell type.
     *
     * @return roughly how many characters wide the value is, for the column width
     */
    private static int writeCell(Cell cell, Object value, Styles styles) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number number) {
            cell.setCellValue(number.doubleValue());
            return number.toString().length();
        }
        if (value instanceof LocalDate date) {
            cell.setCellValue(date);
            cell.setCellStyle(styles.date);
            return DATE_FORMAT.length();
        }
        String text = value.toString();
        cell.setCellValue(text);
        return text.length();
    }

    private static void closeQuietly(SXSSFWorkbook workbook) {
        try {
            workbook.close();
        } catch (IOException ignored) {
            // The bytes are already written; nothing useful to do here.
        }
    }

    /** The cell styles of one workbook (a style belongs to the workbook that created it). */
    private static final class Styles {
        private final CellStyle header;
        private final CellStyle date;

        Styles(SXSSFWorkbook workbook) {
            Font bold = workbook.createFont();
            bold.setBold(true);
            header = workbook.createCellStyle();
            header.setFont(bold);

            short dateFormat = workbook.createDataFormat().getFormat(DATE_FORMAT);
            date = workbook.createCellStyle();
            date.setDataFormat(dateFormat);
        }
    }
}
