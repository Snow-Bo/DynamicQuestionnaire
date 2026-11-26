package com.example.dynamicquestionnaire.dao;

import com.example.dynamicquestionnaire.entity.ResponseDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResponseDetailDao
        extends JpaRepository<ResponseDetail, Long> {

    List<ResponseDetail> findByResponseId(Long responseId);

    List<ResponseDetail> findByQuestionId(Long questionId);

    @Modifying
    @Query("DELETE FROM ResponseDetail d WHERE d.responseId IN (SELECT r.id FROM QuizResponse r WHERE r.quizId = :quizId)")
    void deleteByQuizId(@Param("quizId") Long quizId);
}
