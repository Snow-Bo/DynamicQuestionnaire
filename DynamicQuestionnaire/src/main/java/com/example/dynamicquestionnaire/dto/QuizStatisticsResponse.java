package com.example.dynamicquestionnaire.dto;

import java.util.List;

public class QuizStatisticsResponse {
    private Long quizId;
    private String title;
    private long totalRespondents; // 總填寫人數
    private List<QuestionStatDto> questionStats; // 包覆所有題目的統計數據

    // Getters and Setters
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public long getTotalRespondents() { return totalRespondents; }
    public void setTotalRespondents(long totalRespondents) { this.totalRespondents = totalRespondents; }
    public List<QuestionStatDto> getQuestionStats() { return questionStats; }
    public void setQuestionStats(List<QuestionStatDto> questionStats) { this.questionStats = questionStats; }
}