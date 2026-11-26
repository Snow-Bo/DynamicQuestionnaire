package com.example.dynamicquestionnaire.service;

import com.example.dynamicquestionnaire.constants.ValidationMsg;
import com.example.dynamicquestionnaire.dao.*;
import com.example.dynamicquestionnaire.dto.*;
import com.example.dynamicquestionnaire.entity.*;
import com.example.dynamicquestionnaire.enums.QuestionType;
import com.example.dynamicquestionnaire.enums.QuizStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuizService {

    @Autowired private QuizDao quizDao;
    @Autowired private QuestionDao questionDao;
    @Autowired private QuestionOptionDao questionOptionDao;
    @Autowired private QuizResponseDao quizResponseDao;
    @Autowired private ResponseDetailDao responseDetailDao;

    @Transactional(rollbackFor = Exception.class)
    public void createQuiz(QuizRequest request, Long userId) {
        validateQuizTimeForCreate(request);

        // insert quiz 主檔（native insert 在 DAO）
        quizDao.insertQuiz(request.getTitle(), request.getDescription(),
                request.getStartDate(), request.getEndDate(),
                request.getIsPublished(), userId);

        Long newQuizId = quizDao.getLastInsertedId();
        saveQuestionsAndOptions(newQuizId, request.getQuestions());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateQuiz(QuizRequest request, Long userId) {
        Long id = request.getId();
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Quiz ID cannot be null or invalid.");
        }

        Quiz oldQuiz = quizDao.findQuizById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + id));

        // 嚴格檢查建立者
        if (oldQuiz.getUserId() != null && !oldQuiz.getUserId().equals(userId)) {
            throw new IllegalArgumentException("You are not authorized to modify this quiz.");
        }

        // 📝 編輯問卷依然需要阻擋，因為修改題目會影響已經填答的統計數據
        QuizStatus currentStatus = calculateStatus(oldQuiz.getIsPublished(),
                oldQuiz.getStartDate(), oldQuiz.getEndDate());
        if (currentStatus == QuizStatus.IN_PROGRESS || currentStatus == QuizStatus.ENDED) {
            throw new IllegalArgumentException(ValidationMsg.QUIZ_CANNOT_MODIFY);
        }

        validateQuizTimeForUpdate(request);

        int updatedRows = quizDao.updateQuiz(id, request.getTitle(), request.getDescription(),
                request.getStartDate(), request.getEndDate(), request.getIsPublished(), userId);
        if (updatedRows == 0) {
            throw new RuntimeException("Quiz not found or you do not have permission to update.");
        }

        // 先刪除舊題目與選項，再重新新增
        questionOptionDao.deleteByQuizId(id);
        questionDao.deleteByQuizId(id);
        saveQuestionsAndOptions(id, request.getQuestions());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteQuiz(Long id, Long userId) {
        Quiz quiz = quizDao.findQuizById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + id));

        // 1. 嚴格檢查是否為建立者本人
        if (!userId.equals(quiz.getUserId())) {
            throw new IllegalArgumentException("You are not authorized to delete this quiz.");
        }

        // 2. 嚴格檢查問卷狀態：進行中或尚未開始的問卷無法刪除
        QuizStatus status = calculateStatus(quiz.getIsPublished(), quiz.getStartDate(), quiz.getEndDate());
        if (status == QuizStatus.IN_PROGRESS || status == QuizStatus.NOT_STARTED) {
            throw new IllegalArgumentException("進行中或尚未開始的問卷無法刪除！");
        }

        // 先刪除填答明細與填答紀錄，再刪除問卷內容。
        responseDetailDao.deleteByQuizId(id);
        quizResponseDao.deleteByQuizId(id);
        questionOptionDao.deleteByQuizId(id);
        questionDao.deleteByQuizId(id);
        quizDao.deleteQuizByIdAndUserId(id, userId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteQuizzesBatch(List<Long> quizIds, Long userId) {
        if (CollectionUtils.isEmpty(quizIds)) return;
        for (Long id : quizIds) {
            deleteQuiz(id, userId);
        }
    }

    @Transactional(readOnly = true)
    public Page<QuizResponseDto> searchQuizzes(String title, LocalDate startDate,
                                               LocalDate endDate, Boolean isPublished,
                                               int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Quiz> quizPage = quizDao.searchQuizzes(title, startDate, endDate, isPublished, pageable);

        return quizPage.map(quiz -> {
            QuizResponseDto dto = new QuizResponseDto();
            dto.setId(quiz.getId());
            dto.setTitle(quiz.getTitle());
            dto.setDescription(quiz.getDescription());
            dto.setStartDate(quiz.getStartDate());
            dto.setEndDate(quiz.getEndDate());
            dto.setIsPublished(quiz.getIsPublished());
            dto.setStatus(calculateStatus(quiz.getIsPublished(), quiz.getStartDate(), quiz.getEndDate()));
            dto.setUserId(quiz.getUserId());
            return dto;
        });
    }

    @Transactional(readOnly = true)
    public Page<QuizResponseDto> searchQuizzesByUser(String title,
                                                     LocalDate startDate,
                                                     LocalDate endDate,
                                                     Long userId,
                                                     int page,
                                                     int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Quiz> quizPage = quizDao.searchQuizzesByUser(title, startDate, endDate, userId, pageable);

        return quizPage.map(quiz -> {
            QuizResponseDto dto = new QuizResponseDto();
            dto.setId(quiz.getId());
            dto.setTitle(quiz.getTitle());
            dto.setDescription(quiz.getDescription());
            dto.setStartDate(quiz.getStartDate());
            dto.setEndDate(quiz.getEndDate());
            dto.setIsPublished(quiz.getIsPublished());
            dto.setStatus(calculateStatus(quiz.getIsPublished(), quiz.getStartDate(), quiz.getEndDate()));
            dto.setUserId(quiz.getUserId());
            return dto;
        });
    }

    @Transactional(readOnly = true)
    public QuizResponseDto getQuizById(Long id) {
        return convertToQuizDto(findQuiz(id));
    }

    @Transactional(readOnly = true)
    public QuizResponseDto getPublishedQuizById(Long id) {
        return convertToQuizDto(requirePublishedQuiz(id));
    }

    @Transactional(readOnly = true)
    public QuizResponseDto getQuizByIdForUser(Long id, Long userId) {
        Quiz quiz = findQuiz(id);

        if (quiz.getUserId() != null && !quiz.getUserId().equals(userId)) {
            throw new IllegalArgumentException("You are not authorized to access this quiz.");
        }

        return convertToQuizDto(quiz);
    }

    private QuizResponseDto convertToQuizDto(Quiz quiz) {
        QuizResponseDto dto = new QuizResponseDto();
        dto.setId(quiz.getId());
        dto.setTitle(quiz.getTitle());
        dto.setDescription(quiz.getDescription());
        dto.setStartDate(quiz.getStartDate());
        dto.setEndDate(quiz.getEndDate());
        dto.setIsPublished(quiz.getIsPublished());
        dto.setStatus(calculateStatus(quiz.getIsPublished(), quiz.getStartDate(), quiz.getEndDate()));
        dto.setUserId(quiz.getUserId());

        dto.setQuestions(loadQuestions(quiz.getId()));

        return dto;
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> getPublishedQuestionsByQuizId(Long quizId) {
        return loadQuestions(requirePublishedQuiz(quizId).getId());
    }

    Quiz requirePublishedQuiz(Long id) {
        Quiz quiz = findQuiz(id);
        if (!Boolean.TRUE.equals(quiz.getIsPublished())) {
            throw new IllegalArgumentException("Quiz is not published.");
        }
        return quiz;
    }

    private Quiz findQuiz(Long id) {
        return quizDao.findQuizById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + id));
    }

    private List<QuestionResponse> loadQuestions(Long quizId) {
        List<Question> questions = questionDao.findByQuizId(quizId);
        return questions.stream().map(this::convertToQuestionDto).collect(Collectors.toList());
    }

    public QuizStatus calculateStatus(Boolean isPublished, LocalDate startDate, LocalDate endDate) {
        if (Boolean.FALSE.equals(isPublished)) return QuizStatus.DRAFT;
        LocalDate today = LocalDate.now();
        if (today.isBefore(startDate)) return QuizStatus.NOT_STARTED;
        else if (today.isAfter(endDate)) return QuizStatus.ENDED;
        else return QuizStatus.IN_PROGRESS;
    }

    private void saveQuestionsAndOptions(Long quizId, List<QuestionRequest> questionRequests) {
        if (CollectionUtils.isEmpty(questionRequests)) return;

        for (QuestionRequest qReq : questionRequests) {
            validateQuestionOptions(qReq);

            // insert question
            questionDao.insertQuestion(quizId, qReq.getQuestionNum(),
                    qReq.getTitle(), qReq.getType().name(), qReq.getIsRequired());
            Long newQuestionId = questionDao.getLastInsertedId();

            // insert options (若有)
            if (!CollectionUtils.isEmpty(qReq.getOptions())) {
                for (OptionRequest oReq : qReq.getOptions()) {
                    questionOptionDao.insertOption(newQuestionId,
                            oReq.getOptionCode(), oReq.getOptionText());
                }
            }
        }
    }

    private QuestionResponse convertToQuestionDto(Question question) {
        QuestionResponse qDto = new QuestionResponse();
        qDto.setId(question.getId());
        qDto.setQuestionNum(question.getQuestionNum());
        qDto.setTitle(question.getTitle());
        qDto.setType(question.getType());
        qDto.setIsRequired(question.getIsRequired());

        List<QuestionOption> options = questionOptionDao.findByQuestionIdOrderByIdAsc(question.getId());
        List<OptionResponse> oDtos = options.stream().map(o -> {
            OptionResponse oDto = new OptionResponse();
            oDto.setId(o.getId());
            oDto.setOptionCode(o.getOptionCode());
            oDto.setOptionText(o.getOptionText());
            return oDto;
        }).collect(Collectors.toList());

        qDto.setOptions(oDtos);
        return qDto;
    }

    private void validateQuizTimeForCreate(QuizRequest request) {
        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new IllegalArgumentException("Start date and end date are required.");
        }
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException(ValidationMsg.QUIZ_END_DATE_INVALID);
        }
        if (request.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(ValidationMsg.QUIZ_START_DATE_INVALID);
        }
    }

    private void validateQuizTimeForUpdate(QuizRequest request) {
        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new IllegalArgumentException("Start date and end date are required.");
        }
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException(ValidationMsg.QUIZ_END_DATE_INVALID);
        }
    }

    private void validateQuestionOptions(QuestionRequest qReq) {
        if (qReq == null) {
            throw new IllegalArgumentException("Question cannot be null.");
        }
        if (qReq.getType() != QuestionType.TEXT) {
            if (qReq.getOptions() == null || qReq.getOptions().isEmpty()) {
                throw new IllegalArgumentException("Question #" + qReq.getQuestionNum() + " requires at least one option!!");
            }
        }
    }
}
