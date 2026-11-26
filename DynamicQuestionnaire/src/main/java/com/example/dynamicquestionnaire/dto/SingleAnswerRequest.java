package com.example.dynamicquestionnaire.dto;

import com.example.dynamicquestionnaire.constants.ValidationMsg;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class SingleAnswerRequest {

    @NotNull(message = ValidationMsg.ANSWER_QUESTION_ID_REQUIRED)
    private Long questionId;

    private List<Long> selectedOptions;

    private String answerText;

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public List<Long> getSelectedOptions() {
        return selectedOptions;
    }

    public void setSelectedOptions(List<Long> selectedOptions) {
        this.selectedOptions = selectedOptions;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }
}