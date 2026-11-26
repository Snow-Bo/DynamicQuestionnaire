package com.example.dynamicquestionnaire.dto;

import com.example.dynamicquestionnaire.constants.ValidationMsg;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginRequest {
    @NotBlank(message = ValidationMsg.USER_EMAIL_REQUIRED)
    @Email(message = ValidationMsg.USER_EMAIL_INVALID)
    private String email;

    @NotBlank(message = ValidationMsg.USER_PASSWORD_REQUIRED)
    @Size(min = 8, max = 12, message = ValidationMsg.USER_PASSWORD_LENGTH_INVALID) // 密碼必須 8~12 碼
    private String password;

    // Getters and Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
