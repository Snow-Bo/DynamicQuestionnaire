package com.example.dynamicquestionnaire.dto;


import com.example.dynamicquestionnaire.constants.ValidationMsg;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserRequest {
    @NotBlank(message = ValidationMsg.USER_NAME_REQUIRED)
    private String name;

    @NotBlank(message = ValidationMsg.USER_PHONE_REQUIRED)
    private String phone;

    @NotBlank(message = ValidationMsg.USER_EMAIL_REQUIRED)
    @Email(message = ValidationMsg.USER_EMAIL_INVALID)
    private String email;

    @NotBlank(message = ValidationMsg.USER_PASSWORD_REQUIRED)
    @Size(min = 8, max = 12, message = ValidationMsg.USER_PASSWORD_LENGTH_INVALID) // 密碼必須 8~12 碼
    private String password;

    private Integer age;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}
