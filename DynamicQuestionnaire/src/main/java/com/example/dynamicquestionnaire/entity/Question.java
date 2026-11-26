package com.example.dynamicquestionnaire.entity;

import com.example.dynamicquestionnaire.enums.QuestionType;
import jakarta.persistence.*;

@Entity
@Table(name = "question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quiz_id", nullable = false) // 外鍵概念：關聯至 quiz.id
    private Long quizId;

    @Column(name = "question_num", nullable = false) // 題號 (例如第 1 題、第 2 題)
    private Integer questionNum;

    @Column(name = "title", nullable = false) // 題目抬頭
    private String title;

    @Enumerated(EnumType.STRING) // 告知 JPA 在資料庫中儲存 Enum 的「字串名稱」(如 "SINGLE") 而非數字索引
    @Column(name = "type", nullable = false, length = 20)
    private QuestionType type;

    @Column(name = "is_required", nullable = false) // 是否必填 (預設 true)
    private Boolean isRequired = true;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public Integer getQuestionNum() { return questionNum; }
    public void setQuestionNum(Integer questionNum) { this.questionNum = questionNum; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public QuestionType getType() { return type; }
    public void setType(QuestionType type) { this.type = type; }
    public Boolean getIsRequired() { return isRequired; }
    public void setIsRequired(Boolean isRequired) { this.isRequired = isRequired; }
}
