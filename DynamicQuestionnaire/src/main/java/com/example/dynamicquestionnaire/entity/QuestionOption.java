package com.example.dynamicquestionnaire.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "question_option")
public class QuestionOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_id", nullable = false) // 關聯至 question.id
    private Long questionId;

    @Column(name = "option_code", length = 10) // 選項代號 (如 "A", "B", "C")
    private String optionCode;

    @Column(name = "option_text", nullable = false) // 選項內容文字
    private String optionText;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public String getOptionCode() { return optionCode; }
    public void setOptionCode(String optionCode) { this.optionCode = optionCode; }
    public String getOptionText() { return optionText; }
    public void setOptionText(String optionText) { this.optionText = optionText; }
}