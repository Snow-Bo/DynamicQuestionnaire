package com.example.dynamicquestionnaire.service;

import com.example.dynamicquestionnaire.constants.ValidationMsg;
import com.example.dynamicquestionnaire.dao.UserDao;
import com.example.dynamicquestionnaire.dto.LoginRequest;
import com.example.dynamicquestionnaire.dto.LoginResponse;
import com.example.dynamicquestionnaire.dto.UserRequest;
import com.example.dynamicquestionnaire.dto.UserResponse;
import com.example.dynamicquestionnaire.entity.User;
import com.example.dynamicquestionnaire.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserDao userDao;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public UserResponse register(UserRequest request) {
        if (userDao.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException(ValidationMsg.USER_EMAIL_EXISTS);
        }
        if (request.getPassword().length() < 8 || request.getPassword().length() > 12) {
            throw new IllegalArgumentException(ValidationMsg.USER_PASSWORD_LENGTH_INVALID);
        }

        User user = new User();
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setAge(request.getAge());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        return toResponse(userDao.save(user));
    }

    public LoginResponse login(LoginRequest request) {
        User user = userDao.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // 產生 JWT Token
        String token = jwtUtil.generateToken(user.getEmail(), user.getId());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUser(toResponse(user));
        return response;
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getPhone(), user.getEmail(), user.getAge());
    }
}
