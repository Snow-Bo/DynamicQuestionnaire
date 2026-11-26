package com.example.dynamicquestionnaire.enums;

/**
 * 問卷狀態列舉 (QuizStatus)
 *
 * 用途：
 * 定義問卷在系統中的四種生命週期狀態。
 * 狀態會由問卷的「發布設定 (isPublished)」與「起訖日期 (startDate, endDate)」共同決定。
 */
/**
 * QuizStatus Enum (問卷狀態列舉)
 * 英文對照：DRAFT (草稿), NOT_STARTED (未開始), IN_PROGRESS (進行中), ENDED (已結束)
 */
public enum QuizStatus {
    DRAFT("草稿"),        // 未發布的草稿狀態
    NOT_STARTED("未開始"), // 已發布，但未到開始日期
    IN_PROGRESS("進行中"), // 已發布，且處於開始與結束日期之間
    ENDED("已結束");       // 已過結束日期

    private final String label; // 顯示用的中文標籤

    QuizStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
