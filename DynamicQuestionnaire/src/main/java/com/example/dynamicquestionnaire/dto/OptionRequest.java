package com.example.dynamicquestionnaire.dto;

import com.example.dynamicquestionnaire.constants.ValidationMsg;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;

public class OptionRequest {
    @JsonAlias({"code"}) // 允許前端傳入 JSON 鍵名為 "code" 或 "optionCode"
    @NotBlank(message = ValidationMsg.OPTION_CODE_REQUIRED) // 使用常數提示字串[cite: 3, 4]
    private String optionCode;

    @JsonAlias({"optionName"}) // 允許前端傳入 JSON 鍵名為 "optionName" 或 "optionText"
    @NotBlank(message = ValidationMsg.OPTION_TEXT_REQUIRED)
    private String optionText;

    // Getters and Setters
    public String getOptionCode() { return optionCode; }
    public void setOptionCode(String optionCode) { this.optionCode = optionCode; }
    public String getOptionText() { return optionText; }
    public void setOptionText(String optionText) { this.optionText = optionText; }
}