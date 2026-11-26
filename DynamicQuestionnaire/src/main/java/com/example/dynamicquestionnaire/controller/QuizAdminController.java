package com.example.dynamicquestionnaire.controller;

import com.example.dynamicquestionnaire.dto.*;
import com.example.dynamicquestionnaire.entity.QuizResponse;
import com.example.dynamicquestionnaire.service.AnswerService;
import com.example.dynamicquestionnaire.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/quiz")
public class QuizAdminController {

    @Autowired private QuizService quizService;
    @Autowired private AnswerService answerService;

    // 從 SecurityContext 取得當前登入者的 UserId
    private Long getCurrentUserId(Authentication authentication) {
        if (authentication != null && authentication.getCredentials() instanceof Long) {
            return (Long) authentication.getCredentials();
        }
        throw new RuntimeException("Unauthorized user or missing token.");
    }

    // 🌟 顯示系統內「所有人」建立的問卷
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<Page<QuizResponseDto>>> getAdminQuizzes(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 呼叫 searchQuizzes 撈取全部資料，傳入 null 代表不過濾 isPublished 狀態
        Page<QuizResponseDto> quizzes = quizService.searchQuizzes(title, startDate, endDate, null, page, size);
        return ResponseEntity.ok(ApiResponse.success("Success", quizzes));
    }

    // 🌟 允許大家「查看」任何單筆問卷的詳細內容
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuizResponseDto>> getQuizById(@PathVariable("id") Long id) {
        // 使用 getQuizById (不檢查擁有者)，讓登入者可以正常查看別人的問卷
        QuizResponseDto quiz = quizService.getQuizById(id);
        return ResponseEntity.ok(ApiResponse.success("Success", quiz));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Void>> createQuiz(@Valid @RequestBody QuizRequest request,
                                                        Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        quizService.createQuiz(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Quiz created successfully!!"));
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponse<Void>> updateQuiz(@Valid @RequestBody QuizRequest request,
                                                        Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        quizService.updateQuiz(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Quiz updated successfully!!"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteQuiz(@PathVariable("id") Long id,
                                                        Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        quizService.deleteQuiz(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Quiz deleted successfully!!"));
    }

    @DeleteMapping("/batch")
    public ResponseEntity<ApiResponse<Void>> deleteQuizzesBatch(@Valid @RequestBody QuizDeleteRequest request,
                                                                Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        quizService.deleteQuizzesBatch(request.getQuizIds(), userId);
        return ResponseEntity.ok(ApiResponse.success("Quizzes deleted successfully!!"));
    }

    @GetMapping("/{id}/responses")
    public ResponseEntity<ApiResponse<List<QuizResponse>>> getQuizResponses(@PathVariable("id") Long id,
                                                                            Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        List<QuizResponse> responses = answerService.getQuizResponsesForUser(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Success", responses));
    }

    @GetMapping("/{id}/statistics")
    public ResponseEntity<ApiResponse<QuizStatisticsResponse>> getQuizStatistics(@PathVariable("id") Long id,
                                                                                 Authentication authentication) {
        Long userId = getCurrentUserId(authentication);
        QuizStatisticsResponse stats = answerService.getQuizStatisticsForUser(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Success", stats));
    }
}