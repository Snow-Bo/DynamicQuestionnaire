package com.example.dynamicquestionnaire.dao;

import com.example.dynamicquestionnaire.entity.QuizResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizResponseDao extends JpaRepository<QuizResponse, Long> {

    // 檢查同一個 Email 是否重複填寫同一張問卷 (防重複作答)
    boolean existsByQuizIdAndUserEmail(Long quizId, String userEmail);

    // 回饋列表：依填寫時間/編號倒序排列 (最新在最前)
    List<QuizResponse> findByQuizIdOrderByIdDesc(Long quizId);

    Page<QuizResponse> findByQuizIdOrderByIdDesc(Long quizId, Pageable pageable);

    // 計算該問卷總填寫人數
    long countByQuizId(Long quizId);

    @Modifying
    @Query("DELETE FROM QuizResponse r WHERE r.quizId = :quizId")
    void deleteByQuizId(@Param("quizId") Long quizId);
}
