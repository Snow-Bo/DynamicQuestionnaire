package com.example.dynamicquestionnaire.enums;

import com.fasterxml.jackson.annotation.JsonCreator;


/**
 * QuestionType Enum (問題類型列舉)
 * 英文對照：SINGLE (單選題), MULTI (多選題), TEXT (簡答題)
 */
public enum QuestionType {
    SINGLE("單選題"), // 只能單選的題目類型
    MULTI("多選題"),  // 可多選的題目類型
    TEXT("簡答題");   // 文字填寫的題目類型

    private final String type; // 儲存中文字串說明

    // 建構子 (Constructor)：初始化列舉的中文名稱
    private QuestionType(String type) {
        this.type = type;
    }

    // Getter：取得中文名稱
    public String getType() {
        return type;
    }

    /**
     * @JsonCreator: 當前端傳入 JSON 字串時（例如 "SINGLE" 或 "單選題"），
     * 此方法會自動執行轉換，防止前端傳入無效的字串。
     */
    @JsonCreator
    public static QuestionType fromString(String input) {
        // 防呆邏輯：若輸入為空則回傳 null
        if (input == null || input.isBlank()) {
            return null;
        }
        // 走訪所有列舉值進行比對 (不區分大小寫)
        for (QuestionType qType : QuestionType.values()) {
            if (qType.name().equalsIgnoreCase(input) || qType.getType().equalsIgnoreCase(input)) {
                return qType; // 比對成功，回傳對應的 Enum 物件
            }
        }
        // 若找不到匹配的類型，拋出非法參數例外
        throw new IllegalArgumentException("無效的問題類型: " + input);
    }
}