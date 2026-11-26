package com.example.dynamicquestionnaire.dto;

public class OptionStatDto {
    private String optionText; // 選項名稱
    private long count;        // 被選擇的總次數
    private double percentage; // 所佔百分比 (%)

    public OptionStatDto(String optionText, long count, double percentage) {
        this.optionText = optionText;
        this.count = count;
        this.percentage = percentage;
    }

    // Getters and Setters
    public String getOptionText() { return optionText; }
    public void setOptionText(String optionText) { this.optionText = optionText; }
    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }
}