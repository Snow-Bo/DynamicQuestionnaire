package com.example.dynamicquestionnaire.controller;

import com.example.dynamicquestionnaire.dto.ApiResponse;
import com.example.dynamicquestionnaire.dto.LoginRequest;
import com.example.dynamicquestionnaire.dto.LoginResponse;
import com.example.dynamicquestionnaire.dto.UserRequest;
import com.example.dynamicquestionnaire.dto.UserResponse;
import com.example.dynamicquestionnaire.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@Valid @RequestBody UserRequest request) {
        return ApiResponse.success("註冊成功", userService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return ApiResponse.success("登入成功", response);
    }
}
