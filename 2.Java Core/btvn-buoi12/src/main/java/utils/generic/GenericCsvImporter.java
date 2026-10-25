package utils.generic;

import entity.ImportResult;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp Generic Csv Importer xử lý import dữ liệu từ file CSV cho bất kỳ Entity T nào.
 * 
 * Áp dụng kiến thức Generic Buổi 12:
 * - Generic Class <T> độc lập với kiểu dữ liệu cụ thể (Account, Department,...).
 * - Sử dụng Functional Interface Generic (ICsvRowParser, ICsvRowValidator, IBatchSaver).
 * - Đọc file UTF-8 chuẩn xác (xử lý BOM tiếng Việt).
 * - Tách cột chuẩn RFC 4180 (hỗ trợ dấu ngoặc kép chứa dấu phẩy).
 * - Phân loại dòng hợp lệ và dòng lỗi.
 * - Lưu Batch dữ liệu hợp lệ trong Transaction.
 * - Xuất file [original_name]_errors.csv chứa toàn bộ dòng lỗi kèm lý do cụ thể.
 *
 * @param <T> Kiểu Entity
 */
public class GenericCsvImporter<T> {

    private final String entityName;
    private final String expectedHeader;
    private final ICsvRowParser<T> parser;
    private final ICsvRowValidator<T> validator;
    private final IBatchSaver<T> batchSaver;

    public GenericCsvImporter(String entityName,
                              String expectedHeader,
                              ICsvRowParser<T> parser,
                              ICsvRowValidator<T> validator,
                              IBatchSaver<T> batchSaver) {
        this.entityName = entityName;
        this.expectedHeader = expectedHeader;
        this.parser = parser;
        this.validator = validator;
        this.batchSaver = batchSaver;
    }

    public ImportResult importFromCSV(String filePath) throws Exception {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Đường dẫn file CSV không được để trống!");
        }

        File file = new File(filePath.trim());
        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("Không tìm thấy file CSV tại đường dẫn: " + filePath);
        }

        List<FailedRow> failedRows = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();
        List<T> validEntities = new ArrayList<>();
        int totalRows = 0;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                // Xử lý UTF-8 BOM ở dòng đầu tiên nếu có
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1).trim();
                }

                // Bỏ qua dòng trống
                if (line.isEmpty()) {
                    continue;
                }

                // Bỏ qua dòng tiêu đề (Header)
                if (lineNumber == 1 && isHeaderLine(line)) {
                    continue;
                }

                totalRows++;
                List<String> rowErrors = new ArrayList<>();

                // Tách cột theo chuẩn CSV
                String[] columns = parseCsvLine(line);

                T entity = null;
                try {
                    entity = parser.parse(columns, lineNumber);
                } catch (Exception e) {
                    rowErrors.add(e.getMessage());
                }

                // Nếu parse thành công, tiến hành validate nghiệp vụ
                if (entity != null && rowErrors.isEmpty()) {
                    try {
                        List<String> valErrors = validator.validate(entity, columns, lineNumber);
                        if (valErrors != null && !valErrors.isEmpty()) {
                            rowErrors.addAll(valErrors);
                        }
                    } catch (Exception e) {
                        rowErrors.add("Lỗi kiểm tra dữ liệu: " + e.getMessage());
                    }
                }

                if (rowErrors.isEmpty() && entity != null) {
                    validEntities.add(entity);
                } else {
                    String reason = String.join("; ", rowErrors);
                    failedRows.add(new FailedRow(lineNumber, line, columns, reason));
                    errorMessages.add("Dòng " + lineNumber + ": " + reason);
                }
            }
        }

        if (totalRows == 0) {
            throw new IllegalArgumentException("File CSV không có bản ghi nào để import!");
        }

        // 1. Lưu các bản ghi hợp lệ theo Batch & Transaction
        int successCount = 0;
        if (!validEntities.isEmpty() && batchSaver != null) {
            int[] results = batchSaver.saveBatch(validEntities);
            successCount = results != null ? results.length : validEntities.size();
        }

        // 2. Xuất file các dòng lỗi nếu có
        String errorFilePath = null;
        if (!failedRows.isEmpty()) {
            errorFilePath = exportErrorFile(filePath, failedRows);
        } else {
            cleanupOldErrorFile(filePath);
        }

        return new ImportResult(totalRows, successCount, failedRows.size(), errorFilePath, errorMessages);
    }

    private boolean isHeaderLine(String line) {
        String lower = line.toLowerCase();
        return lower.contains("email") || lower.contains("username") || lower.contains("name") || lower.contains("id");
    }

    private String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                tokens.add(cleanToken(sb.toString()));
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(cleanToken(sb.toString()));
        return tokens.toArray(new String[0]);
    }

    private String cleanToken(String token) {
        String trimmed = token.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() >= 2) {
            trimmed = trimmed.substring(1, trimmed.length() - 1).replace("\"\"", "\"");
        }
        return trimmed.trim();
    }

    private String generateErrorFilePath(String originalFilePath) {
        File file = new File(originalFilePath);
        File parent = file.getParentFile();
        String name = file.getName();
        String baseName = name;
        String extension = ".csv";
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex > 0) {
            baseName = name.substring(0, dotIndex);
            extension = name.substring(dotIndex);
        }
        String errorFileName = baseName + "_errors" + extension;
        return parent != null ? new File(parent, errorFileName).getPath() : errorFileName;
    }

    private void cleanupOldErrorFile(String originalFilePath) {
        String errorFilePath = generateErrorFilePath(originalFilePath);
        File oldErrorFile = new File(errorFilePath);
        if (oldErrorFile.exists()) {
            oldErrorFile.delete();
        }
    }

    private String exportErrorFile(String originalFilePath, List<FailedRow> failedRows) throws IOException {
        String errorFilePath = generateErrorFilePath(originalFilePath);
        File errorFile = new File(errorFilePath);

        File parentDir = errorFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(errorFile), StandardCharsets.UTF_8))) {
            // Ghi BOM UTF-8 để mở tiếng Việt không lỗi font trong Excel
            bw.write("\uFEFF");

            // Ghi Header dòng lỗi
            String header = expectedHeader != null ? expectedHeader : "RawData";
            bw.write(header + ",ErrorReason");
            bw.newLine();

            for (FailedRow row : failedRows) {
                StringBuilder lineBuilder = new StringBuilder();
                if (row.getColumns() != null && row.getColumns().length > 0) {
                    for (int i = 0; i < row.getColumns().length; i++) {
                        if (i > 0) lineBuilder.append(",");
                        lineBuilder.append(escapeCsv(row.getColumns()[i]));
                    }
                } else {
                    lineBuilder.append(escapeCsv(row.getRawLine()));
                }
                lineBuilder.append(",").append(escapeCsv(row.getReason()));

                bw.write(lineBuilder.toString());
                bw.newLine();
            }
        }
        return errorFile.getAbsolutePath();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Chứa thông tin của một dòng import bị lỗi.
     */
    public static class FailedRow {
        private final int lineNumber;
        private final String rawLine;
        private final String[] columns;
        private final String reason;

        public FailedRow(int lineNumber, String rawLine, String[] columns, String reason) {
            this.lineNumber = lineNumber;
            this.rawLine = rawLine;
            this.columns = columns;
            this.reason = reason;
        }

        public int getLineNumber() {
            return lineNumber;
        }

        public String getRawLine() {
            return rawLine;
        }

        public String[] getColumns() {
            return columns;
        }

        public String getReason() {
            return reason;
        }
    }
}
