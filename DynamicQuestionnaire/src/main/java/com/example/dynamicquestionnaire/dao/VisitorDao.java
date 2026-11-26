package com.example.dynamicquestionnaire.dao;

import com.example.dynamicquestionnaire.entity.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VisitorDao extends JpaRepository<Visitor, Long> {
    Optional<Visitor> findByEmail(String email);
}
