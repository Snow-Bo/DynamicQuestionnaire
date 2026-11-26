package com.example.dynamicquestionnaire.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class VisitorRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private String phone;

    @Email(message = "Invalid email format")
    private String email;

    private Integer age; // 👈 年齡欄位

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