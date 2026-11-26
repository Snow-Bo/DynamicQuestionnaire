package com.example.dynamicquestionnaire.service;

import com.example.dynamicquestionnaire.constants.ValidationMsg;
import com.example.dynamicquestionnaire.dao.*;
import com.example.dynamicquestionnaire.dto.*;
import com.example.dynamicquestionnaire.entity.*;
import com.example.dynamicquestionnaire.enums.QuestionType;
import com.example.dynamicquestionnaire.enums.QuizStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AnswerService {

    @Autowired private QuizDao quizDao;
    @Autowired private QuestionDao questionDao;
    @Autowired private QuestionOptionDao questionOptionDao;
    @Autowired private QuizResponseDao quizResponseDao;
    @Autowired private ResponseDetailDao responseDetailDao;
    @Autowired private UserDao userDao;
    @Autowired private QuizService quizService;

    // 注入 VisitorDao
    @Autowired private VisitorDao visitorDao;

    // =========================
    // 提交問卷答案
    // =========================
    @Transactional(rollbackFor = Exception.class)
    public void submitAnswers(SubmitAnswersRequest request) {
        Long quizId = request.getQuizId();
        RespondentRequest userReq = request.getUser();
        Quiz quiz = quizDao.findQuizById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + quizId));

        // 1. 檢查問卷是否正在進行
        QuizStatus status = quizService.calculateStatus(
                quiz.getIsPublished(), quiz.getStartDate(), quiz.getEndDate());
        if (status != QuizStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Quiz is not currently open for responses!!");
        }

        // 2. 防止同一個 Email 重複填寫同一份問卷
        if (quizResponseDao.existsByQuizIdAndUserEmail(quizId, userReq.getEmail())) {
            throw new IllegalArgumentException(ValidationMsg.USER_ALREADY_SUBMITTED);
        }

        // 3. 紀錄填答者資訊：先檢查是否為正式會員 (User)，若不是，則存入訪客表 (Visitor)
        if (userDao.findByEmail(userReq.getEmail()).isEmpty()) {
            visitorDao.findByEmail(userReq.getEmail()).orElseGet(() -> {
                Visitor newVisitor = new Visitor();
                newVisitor.setName(userReq.getName());
                newVisitor.setPhone(userReq.getPhone());
                newVisitor.setEmail(userReq.getEmail());
                newVisitor.setAge(userReq.getAge()); // 👈 已在此處補上寫入年齡
                return visitorDao.save(newVisitor);
            });
        }

        // 4. 建立這一次的填答紀錄
        QuizResponse response = new QuizResponse();
        response.setQuizId(quizId);
        response.setUserEmail(userReq.getEmail());
        response.setUserName(userReq.getName());
        response.setUserPhone(userReq.getPhone());
        response.setUserAge(userReq.getAge());
        QuizResponse savedResponse = quizResponseDao.save(response);

        // 5. 取得這份問卷的所有問題
        List<Question> questions = questionDao.findByQuizId(quizId);
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, Function.identity()));
        Set<Long> answeredQuestionIds = new HashSet<>();

        // 6. 處理每一題答案
        for (SingleAnswerRequest ansReq : request.getAnswers()) {
            Question question = questionMap.get(ansReq.getQuestionId());
            if (question == null) {
                throw new IllegalArgumentException("Invalid question ID: " + ansReq.getQuestionId());
            }
            if (!answeredQuestionIds.add(question.getId())) {
                throw new IllegalArgumentException("Question #" + question.getQuestionNum() + " has duplicate answers.");
            }

            // 必填檢查
            if (Boolean.TRUE.equals(question.getIsRequired())) {
                if (question.getType() == QuestionType.TEXT) {
                    if (ansReq.getAnswerText() == null || ansReq.getAnswerText().isBlank()) {
                        throw new IllegalArgumentException("Question #" + question.getQuestionNum() + " is required.");
                    }
                } else {
                    if (CollectionUtils.isEmpty(ansReq.getSelectedOptions())) {
                        throw new IllegalArgumentException("Question #" + question.getQuestionNum() + " requires selection.");
                    }
                }
            }

            // 建立答案明細
            if (question.getType() == QuestionType.TEXT) {
                ResponseDetail detail = new ResponseDetail();
                detail.setResponseId(savedResponse.getId());
                detail.setQuestionId(question.getId());
                detail.setAnswerText(ansReq.getAnswerText() != null ? ansReq.getAnswerText() : "");
                responseDetailDao.save(detail);
            } else {
                if (!CollectionUtils.isEmpty(ansReq.getSelectedOptions())) {
                    List<Long> selectedOptions = ansReq.getSelectedOptions();
                    if (question.getType() == QuestionType.SINGLE && selectedOptions.size() > 1) {
                        throw new IllegalArgumentException("Question #" + question.getQuestionNum() + " accepts only one option.");
                    }
                    if (new HashSet<>(selectedOptions).size() != selectedOptions.size()) {
                        throw new IllegalArgumentException("Question #" + question.getQuestionNum() + " has duplicate options.");
                    }
                    for (Long optionId : selectedOptions) {
                        QuestionOption option = questionOptionDao.findById(optionId)
                                .orElseThrow(() -> new IllegalArgumentException("Invalid option ID: " + optionId));
                        if (!option.getQuestionId().equals(question.getId())) {
                            throw new IllegalArgumentException("Option does not belong to this question.");
                        }
                        ResponseDetail detail = new ResponseDetail();
                        detail.setResponseId(savedResponse.getId());
                        detail.setQuestionId(question.getId());
                        detail.setOptionId(optionId);
                        responseDetailDao.save(detail);
                    }
                }
            }
        }
        for (Question question : questions) {
            if (Boolean.TRUE.equals(question.getIsRequired()) && !answeredQuestionIds.contains(question.getId())) {
                throw new IllegalArgumentException("Question #" + question.getQuestionNum() + " is required.");
            }
        }
    }

    // =========================
    // 查詢所有填答紀錄（前台）
    // =========================
    @Transactional(readOnly = true)
    public List<QuizResponse> getQuizResponses(Long quizId) {
        return quizResponseDao.findByQuizIdOrderByIdDesc(quizId);
    }

    // =========================
    // 統計（前台）
    // =========================
    @Transactional(readOnly = true)
    public QuizStatisticsResponse getPublicQuizStatistics(Long quizId) {
        return buildQuizStatistics(quizService.requirePublishedQuiz(quizId));
    }

    private QuizStatisticsResponse buildQuizStatistics(Quiz quiz) {
        Long quizId = quiz.getId();
        long totalRespondents = quizResponseDao.countByQuizId(quizId);

        QuizStatisticsResponse statResponse = new QuizStatisticsResponse();
        statResponse.setQuizId(quizId);
        statResponse.setTitle(quiz.getTitle());
        statResponse.setTotalRespondents(totalRespondents);

        List<Question> questions = questionDao.findByQuizId(quizId);
        List<QuestionStatDto> qStats = new ArrayList<>();

        for (Question q : questions) {
            QuestionStatDto qStat = new QuestionStatDto();
            qStat.setQuestionId(q.getId());
            qStat.setQuestionNum(q.getQuestionNum());
            qStat.setTitle(q.getTitle());
            qStat.setType(q.getType());

            if (q.getType() != QuestionType.TEXT) {
                List<ResponseDetail> details = responseDetailDao.findByQuestionId(q.getId());
                Map<Long, Set<Long>> respondentsByOption = new HashMap<>();
                for (ResponseDetail detail : details) {
                    if (detail.getOptionId() != null) {
                        respondentsByOption.computeIfAbsent(detail.getOptionId(), id -> new HashSet<>())
                                .add(detail.getResponseId());
                    }
                }
                List<OptionStatDto> optStats = new ArrayList<>();
                for (QuestionOption option : questionOptionDao.findByQuestionIdOrderByIdAsc(q.getId())) {
                    long count = respondentsByOption.getOrDefault(option.getId(), Collections.emptySet()).size();
                    double percentage = totalRespondents > 0
                            ? Math.round((count * 100.0 / totalRespondents) * 100.0) / 100.0
                            : 0.0;
                    optStats.add(new OptionStatDto(option.getOptionText(), count, percentage));
                }
                qStat.setOptionStats(optStats);
            }
            qStats.add(qStat);
        }
        statResponse.setQuestionStats(qStats);
        return statResponse;
    }

    // =========================
    // 後台專用：只能建立者本人查看填答紀錄
    // =========================
    @Transactional(readOnly = true)
    public List<QuizResponse> getQuizResponsesForUser(Long quizId, Long userId) {
        Quiz quiz = quizDao.findQuizById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + quizId));
        if (quiz.getUserId() == null || !quiz.getUserId().equals(userId)) {
            throw new IllegalArgumentException("You are not authorized to view responses for this quiz.");
        }
        return quizResponseDao.findByQuizIdOrderByIdDesc(quizId);
    }

    // =========================
    // 後台專用：只能建立者本人查看統計
    // =========================
    @Transactional(readOnly = true)
    public QuizStatisticsResponse getQuizStatisticsForUser(Long quizId, Long userId) {
        Quiz quiz = quizDao.findQuizById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + quizId));
        if (quiz.getUserId() == null || !quiz.getUserId().equals(userId)) {
            throw new IllegalArgumentException("You are not authorized to view statistics for this quiz.");
        }
        return buildQuizStatistics(quiz);
    }
}
