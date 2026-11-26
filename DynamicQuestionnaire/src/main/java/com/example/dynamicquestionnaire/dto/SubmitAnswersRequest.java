package com.example.dynamicquestionnaire.dto;

import com.example.dynamicquestionnaire.constants.ValidationMsg;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class SubmitAnswersRequest {
    @NotNull
    private Long quizId;

    @Valid
    @NotNull
    private RespondentRequest user; // 改用 RespondentRequest

    @Valid
    @NotEmpty(message = ValidationMsg.ANSWER_LIST_EMPTY)
    private List<SingleAnswerRequest> answers;

    // Getters and Setters
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }

    public RespondentRequest getUser() { return user; }
    public void setUser(RespondentRequest user) { this.user = user; }

    public List<SingleAnswerRequest> getAnswers() { return answers; }
    public void setAnswers(List<SingleAnswerRequest> answers) { this.answers = answers; }
}