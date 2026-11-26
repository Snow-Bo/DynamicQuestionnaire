package com.example.dynamicquestionnaire.exception;

import com.example.dynamicquestionnaire.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * GlobalExceptionHandler (全域例外攔截器)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 攔截業務邏輯例外 (IllegalArgumentException / RuntimeException)[cite: 3, 4]
     */
    @ExceptionHandler({ IllegalArgumentException.class, RuntimeException.class })
    public ResponseEntity<ApiResponse<Void>> handleRuntimeException(Exception e) {
        // 回傳 HTTP 400 Bad Request，並帶入例外的 Message[cite: 3, 4]
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.failure(e.getMessage()));
    }

    /**
     * 攔截 @Valid 驗證失敗例外 (MethodArgumentNotValidException)[cite: 3, 4]
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException e) {
        // 抓取第一個欄位驗證失敗的預設訊息 (即 ValidationMsg 內定義的字串)[cite: 3, 4]
        String defaultMessage = e.getBindingResult().getFieldError() != null
                ? e.getBindingResult().getFieldError().getDefaultMessage()
                : "Validation error";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.failure(defaultMessage));
    }

    /**
     * 攔截未知的未預期例外 (System Exception)[cite: 3, 4]
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralException(Exception e) {
        // 回傳 HTTP 500 Internal Server Error[cite: 3, 4]
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.failure("Internal Server Error: " + e.getMessage()));
    }
}