package com.example.dynamicquestionnaire.dao;

import com.example.dynamicquestionnaire.entity.Quiz;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface QuizDao extends JpaRepository<Quiz, Long> {

    Optional<Quiz> findQuizById(Long id);

    // 新增問卷主檔
    @Modifying
    @Query(value = "INSERT INTO quiz (title, description, start_date, end_date, is_published, user_id) " +
            "VALUES (:title, :description, :startDate, :endDate, :isPublished, :userId)", nativeQuery = true)
    void insertQuiz(@Param("title") String title,
                    @Param("description") String description,
                    @Param("startDate") LocalDate startDate,
                    @Param("endDate") LocalDate endDate,
                    @Param("isPublished") Boolean isPublished,
                    @Param("userId") Long userId);

    // 取得剛剛新增的 ID
    @Query(value = "SELECT LAST_INSERT_ID()", nativeQuery = true)
    Long getLastInsertedId();

    // 更新問卷（只能建立者修改）
    @Modifying
    @Query("UPDATE Quiz q SET q.title = :title, q.description = :description, " +
            "q.startDate = :startDate, q.endDate = :endDate, q.isPublished = :isPublished " +
            "WHERE q.id = :id AND q.userId = :userId")
    int updateQuiz(@Param("id") Long id,
                   @Param("title") String title,
                   @Param("description") String description,
                   @Param("startDate") LocalDate startDate,
                   @Param("endDate") LocalDate endDate,
                   @Param("isPublished") Boolean isPublished,
                   @Param("userId") Long userId);

    // 刪除問卷（只能建立者刪除）
    @Modifying
    @Query("DELETE FROM Quiz q WHERE q.id = :id AND q.userId = :userId")
    void deleteQuizByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    // 前台用：多條件搜尋問卷分頁（不限制 userId）
    @Query("SELECT q FROM Quiz q WHERE " +
            "(:title IS NULL OR q.title LIKE CONCAT('%', :title, '%')) AND " +
            "(:startDate IS NULL OR q.startDate >= :startDate) AND " +
            "(:endDate IS NULL OR q.endDate <= :endDate) AND " +
            "(:isPublished IS NULL OR q.isPublished = :isPublished)")
    Page<Quiz> searchQuizzes(@Param("title") String title,
                             @Param("startDate") LocalDate startDate,
                             @Param("endDate") LocalDate endDate,
                             @Param("isPublished") Boolean isPublished,
                             Pageable pageable);

    // 後台用：只查詢自己建立的問卷
    @Query("SELECT q FROM Quiz q WHERE q.userId = :userId AND " +
            "(:title IS NULL OR q.title LIKE CONCAT('%', :title, '%')) AND " +
            "(:startDate IS NULL OR q.startDate >= :startDate) AND " +
            "(:endDate IS NULL OR q.endDate <= :endDate)")
    Page<Quiz> searchQuizzesByUser(@Param("title") String title,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate,
                                   @Param("userId") Long userId,
                                   Pageable pageable);
}
