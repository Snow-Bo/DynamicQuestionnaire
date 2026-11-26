package com.example.dynamicquestionnaire.dao;

import com.example.dynamicquestionnaire.entity.QuestionOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionOptionDao extends JpaRepository<QuestionOption, Long> {

    List<QuestionOption> findByQuestionIdOrderByIdAsc(Long questionId);

    // 刪除整份問卷底下的所有選項 (透過子查詢)
    @Modifying
    @Query(value = "DELETE FROM question_option WHERE question_id IN (SELECT id FROM question WHERE quiz_id = :quizId)", nativeQuery = true)
    void deleteByQuizId(@Param("quizId") Long quizId);

    // 自定義：新增選項
    @Modifying
    @Query(value = "INSERT INTO question_option (question_id, option_code, option_text) " +
            "VALUES (:questionId, :optionCode, :optionText)", nativeQuery = true)
    void insertOption(@Param("questionId") Long questionId,
                      @Param("optionCode") String optionCode,
                      @Param("optionText") String optionText);
}
