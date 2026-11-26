package com.example.dynamicquestionnaire.dao;

import com.example.dynamicquestionnaire.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionDao extends JpaRepository<Question, Long> {

    List<Question> findByQuizId(Long quizId);

    // 刪除整份問卷底下的所有題目
    @Modifying
    @Query(value = "DELETE FROM question WHERE quiz_id = :quizId", nativeQuery = true)
    void deleteByQuizId(@Param("quizId") Long quizId);

    // 自定義：新增題目
    @Modifying
    @Query(value = "INSERT INTO question (quiz_id, question_num, title, type, is_required) " +
            "VALUES (:quizId, :questionNum, :title, :type, :isRequired)", nativeQuery = true)
    void insertQuestion(@Param("quizId") Long quizId,
                        @Param("questionNum") Integer questionNum,
                        @Param("title") String title,
                        @Param("type") String type,
                        @Param("isRequired") Boolean isRequired);

    // 自定義：取得剛剛新增那筆資料的 ID (MySQL 專用寫法)
    @Query(value = "SELECT LAST_INSERT_ID()", nativeQuery = true)
    Long getLastInsertedId();
}