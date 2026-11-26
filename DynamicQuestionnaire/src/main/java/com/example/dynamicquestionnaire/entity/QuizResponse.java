package com.example.dynamicquestionnaire.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * @UniqueConstraint: 是用來定義資料庫的「聯合唯一索引／約束」 name: 這組唯一約束在資料庫中的「索引／約束名稱」，名稱自定義，uk
 *                    通常是 Unique Key 的簡寫<br>
 *                    columnNames: 參與這組唯一約束的「資料庫欄位名稱 而非 類別中的屬性名稱」
 */
@Entity
@Table(name = "quiz_response", uniqueConstraints = {
        // 資料庫層級的複合唯一約束：同一張問卷 (quiz_id) 同一個 Email (user_email) 只能有一筆紀錄
        @UniqueConstraint(name = "uk_quiz_user", columnNames = { "quiz_id", "user_email" }) })
public class QuizResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quiz_id", nullable = false)
    private Long quizId;

    @Column(name = "user_email", nullable = false, length = 100)
    private String userEmail;

    @Column(name = "user_name", length = 50)
    private String userName;

    @Column(name = "user_phone", length = 20)
    private String userPhone;

    @Column(name = "user_age")
    private Integer userAge;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt = LocalDateTime.now(); // 預設提交時間為當下時間

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }
    public Integer getUserAge() { return userAge; }
    public void setUserAge(Integer userAge) { this.userAge = userAge; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
}
