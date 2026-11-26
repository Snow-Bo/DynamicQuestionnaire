package com.example.dynamicquestionnaire.dto;

import com.example.dynamicquestionnaire.enums.QuizStatus;

import java.time.LocalDate;
import java.util.List;

public class QuizResponseDto {
    private Long id;
    private String title;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isPublished;
    private QuizStatus status; // 動態計算後的問卷狀態 (草稿/未開始/進行中/已結束)
    private List<QuestionResponse> questions;

    // 👇 新增欄位：記錄這份問卷的建立者 ID，讓前端可以用來判斷編輯/刪除權限
    private Long userId;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public Boolean getIsPublished() { return isPublished; }
    public void setIsPublished(Boolean isPublished) { this.isPublished = isPublished; }
    public QuizStatus getStatus() { return status; }
    public void setStatus(QuizStatus status) { this.status = status; }
    public List<QuestionResponse> getQuestions() { return questions; }
    public void setQuestions(List<QuestionResponse> questions) { this.questions = questions; }

    // 👇 新增的 Getter 與 Setter
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}