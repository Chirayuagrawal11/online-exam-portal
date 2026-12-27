package com.example.online_exam_portal.service;

import com.example.online_exam_portal.entity.Exam;
import com.example.online_exam_portal.entity.Question;
import com.example.online_exam_portal.reposirty.ExamRepository;
import com.example.online_exam_portal.reposirty.QuestionRepository;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class QuestionExcelService {

    private static final int MAX_QUESTIONS_PER_UPLOAD = 500;

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;

    public QuestionExcelService(ExamRepository examRepository,
                                QuestionRepository questionRepository) {
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
    }

    @Transactional
    public int importQuestions(Long examId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please select an Excel file.");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only .xlsx Excel files are supported.");
        }

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exam not found: " + examId));

        List<Question> questions = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The Excel file has no worksheet.");
            }

            Sheet sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(0);
            validateHeader(header, formatter);

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (isBlankRow(row, formatter)) {
                    continue;
                }

                int excelRow = rowIndex + 1;
                String questionTitle = cell(row, 0, formatter);
                String optionA = cell(row, 1, formatter);
                String optionB = cell(row, 2, formatter);
                String optionC = cell(row, 3, formatter);
                String optionD = cell(row, 4, formatter);
                String correctAnswer = cell(row, 5, formatter).trim().toUpperCase(Locale.ROOT);

                if (questionTitle.isBlank() || optionA.isBlank() || optionB.isBlank()
                        || optionC.isBlank() || optionD.isBlank() || correctAnswer.isBlank()) {
                    throw rowError(excelRow, "All six columns are required.");
                }

                if (!List.of("A", "B", "C", "D").contains(correctAnswer)) {
                    throw rowError(excelRow, "Correct Answer must be A, B, C, or D.");
                }

                Question question = new Question();
                question.setQuestionTitle(questionTitle);
                question.setOptionA(optionA);
                question.setOptionB(optionB);
                question.setOptionC(optionC);
                question.setOptionD(optionD);
                question.setCorrectAnswer(correctAnswer);
                question.setExam(exam);
                questions.add(question);

                if (questions.size() > MAX_QUESTIONS_PER_UPLOAD) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "A maximum of " + MAX_QUESTIONS_PER_UPLOAD + " questions can be uploaded at once.");
                }
            }
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unable to read the Excel file. Please use the provided .xlsx template.", exception);
        }

        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No question rows were found in the Excel file.");
        }

        questionRepository.saveAll(questions);
        return questions.size();
    }

    private void validateHeader(Row header, DataFormatter formatter) {
        String[] expected = {
                "Question", "Option A", "Option B", "Option C", "Option D", "Correct Answer"
        };
        if (header == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The first row must contain the template headers.");
        }
        for (int i = 0; i < expected.length; i++) {
            String actual = cell(header, i, formatter).trim();
            if (!expected[i].equalsIgnoreCase(actual)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Invalid Excel header in column " + (i + 1) + ". Expected: " + expected[i]);
            }
        }
    }

    private boolean isBlankRow(Row row, DataFormatter formatter) {
        if (row == null) return true;
        for (int i = 0; i < 6; i++) {
            if (!cell(row, i, formatter).isBlank()) return false;
        }
        return true;
    }

    private String cell(Row row, int column, DataFormatter formatter) {
        if (row == null || row.getCell(column) == null) return "";
        return formatter.formatCellValue(row.getCell(column)).trim();
    }

    private ResponseStatusException rowError(int row, String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Excel row " + row + ": " + message);
    }
}
