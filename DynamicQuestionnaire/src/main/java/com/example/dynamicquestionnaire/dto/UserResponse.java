package com.example.dynamicquestionnaire.dto;

public class UserResponse {
    private Long id;
    private String name;
    private String phone;
    private String email;
    private Integer age;

    public UserResponse() {}

    public UserResponse(Long id, String name, String phone, String email, Integer age) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.age = age;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}
