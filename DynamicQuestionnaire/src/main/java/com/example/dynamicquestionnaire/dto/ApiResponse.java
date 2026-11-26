package com.example.dynamicquestionnaire.dto;

/**
 * ApiResponse (通用 API 回應封裝物件)
 * 英文對照：泛型 T 代表回傳的實際資料 (Data)
 */
public class ApiResponse<T> {
  private boolean success; // 請求是否成功 (true/false)
  private String message;  // 回應訊息 (如 "Success" 或錯誤原因)
  private T data;          // 實際夾帶的資料內容 (DTO 或 List)

  // 全參建構子
  public ApiResponse(boolean success, String message, T data) {
    this.success = success;
    this.message = message;
    this.data = data;
  }

  // 靜態工廠方法：成功帶資料
  public static <T> ApiResponse<T> success(String message, T data) {
    return new ApiResponse<>(true, message, data);
  }

  // 靜態工廠方法：成功不帶資料
  public static <T> ApiResponse<T> success(String message) {
    return new ApiResponse<>(true, message, null);
  }

  // 靜態工廠方法：失敗
  public static <T> ApiResponse<T> failure(String message) {
    return new ApiResponse<>(false, message, null);
  }

  // Getters & Setters
  public boolean isSuccess() { return success; }
  public void setSuccess(boolean success) { this.success = success; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
  public T getData() { return data; }
  public void setData(T data) { this.data = data; }
}
