package com.example.dynamicquestionnaire.dto;

import com.example.dynamicquestionnaire.constants.ValidationMsg;
import com.example.dynamicquestionnaire.enums.QuestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class QuestionRequest {
    @NotNull(message = ValidationMsg.QUESTION_NUM_REQUIRED)
    private Integer questionNum;

    @NotBlank(message = ValidationMsg.QUESTION_TITLE_REQUIRED)
    private String title;

    @NotNull(message = ValidationMsg.QUESTION_TYPE_REQUIRED)
    private QuestionType type;

    private Boolean isRequired = true;

    @Valid // 觸發 List 內每個 OptionRequest 物件的 @NotBlank 驗證
    private List<OptionRequest> options;

    // Getters and Setters
    public Integer getQuestionNum() { return questionNum; }
    public void setQuestionNum(Integer questionNum) { this.questionNum = questionNum; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public QuestionType getType() { return type; }
    public void setType(QuestionType type) { this.type = type; }
    public Boolean getIsRequired() { return isRequired; }
    public void setIsRequired(Boolean isRequired) { this.isRequired = isRequired; }
    public List<OptionRequest> getOptions() { return options; }
    public void setOptions(List<OptionRequest> options) { this.options = options; }
}
