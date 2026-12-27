package com.example.online_exam_portal.controller;

import com.example.online_exam_portal.service.QuestionExcelService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/teacher")
@CrossOrigin(origins = "*")
public class QuestionBulkUploadController {

    private final QuestionExcelService questionExcelService;

    public QuestionBulkUploadController(QuestionExcelService questionExcelService) {
        this.questionExcelService = questionExcelService;
    }

    @PostMapping(value = "/exams/{examId}/questions/bulk-upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadQuestions(
            @PathVariable Long examId,
            @RequestParam("file") MultipartFile file) {

        int importedCount = questionExcelService.importQuestions(examId, file);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("examId", examId);
        response.put("importedCount", importedCount);
        response.put("message", importedCount + " questions uploaded successfully.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/question-template")
    public ResponseEntity<byte[]> downloadTemplate() throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Questions");
            String[] headers = {"Question", "Option A", "Option B", "Option C", "Option D", "Correct Answer"};

            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, i == 0 ? 11000 : 6500);
            }

            Row sample = sheet.createRow(1);
            sample.createCell(0).setCellValue("Which keyword is used to inherit a class in Java?");
            sample.createCell(1).setCellValue("implements");
            sample.createCell(2).setCellValue("extends");
            sample.createCell(3).setCellValue("inherits");
            sample.createCell(4).setCellValue("super");
            sample.createCell(5).setCellValue("B");

            Sheet instructions = workbook.createSheet("Instructions");
            String[] lines = {
                    "Bulk Question Upload Instructions",
                    "1. Add one question per row in the Questions sheet.",
                    "2. Keep the six column headers unchanged.",
                    "3. Fill Question, Option A, Option B, Option C, Option D, and Correct Answer.",
                    "4. Correct Answer must be A, B, C, or D.",
                    "5. Delete or replace the sample row before uploading.",
                    "6. Save as .xlsx. Maximum 500 questions per upload."
            };
            for (int i = 0; i < lines.length; i++) {
                instructions.createRow(i).createCell(0).setCellValue(lines[i]);
            }
            instructions.setColumnWidth(0, 18000);

            workbook.write(output);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=question-upload-template.xlsx")
                    .contentType(MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(output.toByteArray());
        }
    }
}
