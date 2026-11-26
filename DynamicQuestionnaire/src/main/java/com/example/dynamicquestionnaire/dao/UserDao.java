package com.example.dynamicquestionnaire.dao;

import com.example.dynamicquestionnaire.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserDao extends JpaRepository<User, Long> {

    // 依 Email 尋找使用者
    Optional<User> findByEmail(String email);
}