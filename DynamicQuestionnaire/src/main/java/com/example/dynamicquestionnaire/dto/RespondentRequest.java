package com.example.dynamicquestionnaire.dto; // ⚠️請確認跟你的 package 一致

import com.example.dynamicquestionnaire.constants.ValidationMsg;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class RespondentRequest {

    @NotBlank(message = ValidationMsg.USER_NAME_REQUIRED)
    private String name;

    @NotBlank(message = ValidationMsg.USER_PHONE_REQUIRED)
    private String phone;

    @NotBlank(message = ValidationMsg.USER_EMAIL_REQUIRED)
    @Email(message = ValidationMsg.USER_EMAIL_INVALID)
    private String email;

    private Integer age;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}