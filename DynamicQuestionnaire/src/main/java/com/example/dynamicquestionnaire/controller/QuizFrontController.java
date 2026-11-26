package com.example.dynamicquestionnaire.controller;

import com.example.dynamicquestionnaire.dto.*;
import com.example.dynamicquestionnaire.service.AnswerService;
import com.example.dynamicquestionnaire.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/front/quiz")
public class QuizFrontController {

    @Autowired private QuizService quizService;
    @Autowired private AnswerService answerService;

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<Page<QuizResponseDto>>> getFrontQuizzes(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<QuizResponseDto> quizzes = quizService.searchQuizzes(title, startDate, endDate, true, page, size);
        return ResponseEntity.ok(ApiResponse.success("Success", quizzes));
    }

    // 👇 建議補上：讓前台使用者點進問卷頁面時，能拿到完整問卷資訊（標題、描述、時間與題目）
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuizResponseDto>> getFrontQuizById(@PathVariable("id") Long id) {
        QuizResponseDto quiz = quizService.getPublishedQuizById(id);
        return ResponseEntity.ok(ApiResponse.success("Success", quiz));
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<ApiResponse<List<QuestionResponse>>> getQuestions(@PathVariable("id") Long id) {
        List<QuestionResponse> questions = quizService.getPublishedQuestionsByQuizId(id);
        return ResponseEntity.ok(ApiResponse.success("Success", questions));
    }

    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<Void>> submitAnswers(@Valid @RequestBody SubmitAnswersRequest request) {
        answerService.submitAnswers(request);
        return ResponseEntity.ok(ApiResponse.success("Answers submitted successfully!!"));
    }

    @GetMapping("/{id}/statistics")
    public ResponseEntity<ApiResponse<QuizStatisticsResponse>> getPublicStatistics(@PathVariable("id") Long id) {
        QuizStatisticsResponse stats = answerService.getPublicQuizStatistics(id);
        return ResponseEntity.ok(ApiResponse.success("Success", stats));
    }
}
