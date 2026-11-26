package com.example.dynamicquestionnaire.constants;

/**
 * 驗證訊息常數類別 (ValidationMsg)
 *
 * 用途：
 * 1. 提供給 DTO (如 QuizRequest, QuestionRequest) 中的 JPA / Jakarta Validation 註解使用。
 * 2. 提供給 Service 層在拋出例外 (Exception) 時使用，確保全系統的錯誤提示訊息文字統一。
 */
public class ValidationMsg {
        // 問卷相關驗證訊息 (Quiz Validation Messages)
        public static final String QUIZ_TITLE_REQUIRED = "Quiz title cannot be blank!!";
        public static final String QUIZ_DESCRIPTION_REQUIRED = "Quiz description cannot be blank!!";
        public static final String QUIZ_START_DATE_REQUIRED = "Start date cannot be null!!";
        public static final String QUIZ_END_DATE_REQUIRED = "End date cannot be null!!";
        public static final String QUIZ_PUBLISHED_REQUIRED = "IsPublished status cannot be null!!";
        public static final String QUIZ_QUESTION_REQUIRED = "Quiz questions cannot be empty!!";

        // 👈 加在這裡（解決批量刪除或相關功能缺少的常數）
        public static final String QUIZ_IDS_REQUIRED = "Quiz IDs cannot be empty!!";

        public static final String QUIZ_START_DATE_INVALID = "Start date cannot be earlier than today!!";
        public static final String QUIZ_END_DATE_INVALID = "End date cannot be earlier than start date!!";
        public static final String QUIZ_CANNOT_MODIFY = "Cannot modify or delete quiz that is already in progress or ended!!";

        // 題目相關驗證訊息 (Question Validation Messages)
        public static final String QUESTION_NUM_REQUIRED = "Question number cannot be null!!";
        public static final String QUESTION_TITLE_REQUIRED = "Question title cannot be blank!!";
        public static final String QUESTION_TYPE_REQUIRED = "Question type cannot be null!!";
        public static final String QUESTION_IS_REQUIRED_NULL = "Question isRequired status cannot be null!!";

        // 選項相關驗證訊息 (Option Validation Messages)
        public static final String OPTION_CODE_REQUIRED = "Option code cannot be blank!!";
        public static final String OPTION_TEXT_REQUIRED = "Option text cannot be blank!!";

        // 作答相關驗證訊息 (Answer Validation Messages)
        public static final String ANSWER_LIST_EMPTY = "Answer list cannot be empty!!";
        public static final String ANSWER_QUESTION_ID_REQUIRED = "Question ID in answer cannot be null!!";
        public static final String ANSWER_TEXT_REQUIRED = "Answer content cannot be blank for required question!!";
        public static final String ANSWER_OPTION_REQUIRED = "Please select at least one option for this question!!";

        // 使用者相關驗證訊息 (User Validation Messages)
        public static final String USER_NAME_REQUIRED = "Name cannot be blank!!";
        public static final String USER_PHONE_REQUIRED = "Phone number cannot be blank!!";
        public static final String USER_EMAIL_REQUIRED = "Email cannot be blank!!";
        public static final String USER_EMAIL_INVALID = "Invalid email format!!";
        public static final String USER_ALREADY_SUBMITTED = "This email has already submitted responses for this quiz!!";

        // 新增會員登入/註冊密碼驗證訊息
        public static final String USER_PASSWORD_REQUIRED = "Password cannot be blank!!";
        public static final String USER_PASSWORD_INVALID = "Password format is invalid!!";
        public static final String USER_PASSWORD_LENGTH_INVALID = "Password must be between 8 and 12 characters!!";
        public static final String USER_EMAIL_EXISTS = "Email already exists!!";

}