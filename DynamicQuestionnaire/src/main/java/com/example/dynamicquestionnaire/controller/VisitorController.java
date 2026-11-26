package com.example.dynamicquestionnaire.controller;

import com.example.dynamicquestionnaire.dto.ApiResponse;
import com.example.dynamicquestionnaire.dto.VisitorRequest;
import com.example.dynamicquestionnaire.entity.Visitor;
import com.example.dynamicquestionnaire.service.VisitorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/visitor") // 👈 路由為 /api/visitor
public class VisitorController {

    @Autowired
    private VisitorService visitorService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Visitor>> registerVisitor(@Valid @RequestBody VisitorRequest request) {
        Visitor visitor = visitorService.registerVisitor(request);
        return ResponseEntity.ok(ApiResponse.success("Visitor registered successfully!!", visitor));
    }
}