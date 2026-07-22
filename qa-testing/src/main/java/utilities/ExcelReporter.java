package utilities;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelReporter {
    private static final String FILE_PATH = "Test Results/Excel/Automation_Test_Report.xlsx";
    private static List<TestResult> results = new ArrayList<>();

    public static class TestResult {
        public String id;
        public String name;
        public String status;
        public long durationMs;
        public String error;

        public TestResult(String id, String name, String status, long durationMs, String error) {
            this.id = id;
            this.name = name;
            this.status = status;
            this.durationMs = durationMs;
            this.error = error;
        }
    }

    public static synchronized void recordResult(String id, String name, String status, long durationMs, String error) {
        results.add(new TestResult(id, name, status, durationMs, error));
    }

    public static synchronized void generateReport() {
        File file = new File(FILE_PATH);
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Security Findings & Test Results");

            // Header Font & Style
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.CORNFLOWER_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // Columns
            String[] columns = {"Test ID", "Test Case Name", "Execution Status", "Duration (ms)", "Failure/Error Summary"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Styles for Pass / Fail
            CellStyle passStyle = workbook.createCellStyle();
            Font passFont = workbook.createFont();
            passFont.setColor(IndexedColors.GREEN.getIndex());
            passFont.setBold(true);
            passStyle.setFont(passFont);

            CellStyle failStyle = workbook.createCellStyle();
            Font failFont = workbook.createFont();
            failFont.setColor(IndexedColors.RED.getIndex());
            failFont.setBold(true);
            failStyle.setFont(failFont);

            int rowNum = 1;
            for (TestResult tr : results) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(tr.id);
                row.createCell(1).setCellValue(tr.name);
                
                Cell statusCell = row.createCell(2);
                statusCell.setCellValue(tr.status);
                if ("PASS".equalsIgnoreCase(tr.status)) {
                    statusCell.setCellStyle(passStyle);
                } else {
                    statusCell.setCellStyle(failStyle);
                }

                row.createCell(3).setCellValue(tr.durationMs);
                row.createCell(4).setCellValue(tr.error == null ? "" : tr.error);
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fileOut = new FileOutputStream(FILE_PATH)) {
                workbook.write(fileOut);
            }
            System.out.println("Excel Automation Report generated at: " + FILE_PATH);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
