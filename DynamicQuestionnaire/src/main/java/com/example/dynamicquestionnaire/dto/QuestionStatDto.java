package com.example.dynamicquestionnaire.dto;

import com.example.dynamicquestionnaire.enums.QuestionType;

import java.util.List;

public class QuestionStatDto {
    private Long questionId;
    private Integer questionNum;
    private String title;
    private QuestionType type;
    private List<OptionStatDto> optionStats; // 包覆該題所有選項的統計列表

    // Getters and Setters
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public Integer getQuestionNum() { return questionNum; }
    public void setQuestionNum(Integer questionNum) { this.questionNum = questionNum; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public QuestionType getType() { return type; }
    public void setType(QuestionType type) { this.type = type; }
    public List<OptionStatDto> getOptionStats() { return optionStats; }
    public void setOptionStats(List<OptionStatDto> optionStats) { this.optionStats = optionStats; }
}