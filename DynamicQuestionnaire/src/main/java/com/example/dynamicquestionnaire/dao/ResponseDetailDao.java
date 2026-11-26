package com.example.dynamicquestionnaire.dao;

import com.example.dynamicquestionnaire.entity.ResponseDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResponseDetailDao
        extends JpaRepository<ResponseDetail, Long> {

    List<ResponseDetail> findByResponseId(Long responseId);

    List<ResponseDetail> findByQuestionId(Long questionId);
}