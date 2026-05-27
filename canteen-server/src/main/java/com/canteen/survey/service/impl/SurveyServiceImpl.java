package com.canteen.survey.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.canteen.common.exception.BusinessException;
import com.canteen.survey.dto.SurveyRequest;
import com.canteen.survey.dto.SurveySubmitRequest;
import com.canteen.survey.dto.SurveyVO;
import com.canteen.survey.entity.Survey;
import com.canteen.survey.entity.SurveyAnswer;
import com.canteen.survey.entity.SurveyQuestion;
import com.canteen.survey.mapper.SurveyAnswerMapper;
import com.canteen.survey.mapper.SurveyMapper;
import com.canteen.survey.mapper.SurveyQuestionMapper;
import com.canteen.survey.service.SurveyService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SurveyServiceImpl implements SurveyService {

    private final SurveyMapper surveyMapper;
    private final SurveyQuestionMapper questionMapper;
    private final SurveyAnswerMapper answerMapper;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<SurveyVO> listSurveys(Long userId) {
        List<Survey> surveys = surveyMapper.selectList(new LambdaQueryWrapper<Survey>()
                .eq(Survey::getStatus, 1)
                .orderByDesc(Survey::getCreatedAt));

        if (surveys.isEmpty()) return Collections.emptyList();

        List<Long> surveyIds = surveys.stream().map(Survey::getId).toList();
        List<Long> submittedIds = answerMapper.selectList(
                new LambdaQueryWrapper<SurveyAnswer>()
                        .in(SurveyAnswer::getSurveyId, surveyIds)
                        .eq(SurveyAnswer::getUserId, userId))
                .stream().map(SurveyAnswer::getSurveyId).distinct().toList();

        return surveys.stream().map(s -> {
            SurveyVO vo = new SurveyVO();
            vo.setId(s.getId());
            vo.setTitle(s.getTitle());
            vo.setDescription(s.getDescription());
            vo.setStartTime(s.getStartTime());
            vo.setEndTime(s.getEndTime());
            vo.setStatus(s.getStatus());
            vo.setSubmitted(submittedIds.contains(s.getId()));
            return vo;
        }).toList();
    }

    @Override
    public SurveyVO.DetailVO getSurveyDetail(Long surveyId) {
        Survey survey = surveyMapper.selectById(surveyId);
        if (survey == null) throw new BusinessException(404, "问卷不存在");

        List<SurveyQuestion> questions = questionMapper.selectList(
                new LambdaQueryWrapper<SurveyQuestion>()
                        .eq(SurveyQuestion::getSurveyId, surveyId)
                        .orderByAsc(SurveyQuestion::getSortOrder));

        SurveyVO.DetailVO vo = new SurveyVO.DetailVO();
        vo.setId(survey.getId());
        vo.setTitle(survey.getTitle());
        vo.setDescription(survey.getDescription());
        vo.setStartTime(survey.getStartTime());
        vo.setEndTime(survey.getEndTime());
        vo.setStatus(survey.getStatus());
        vo.setQuestions(questions.stream().map(q -> {
            SurveyVO.QuestionVO qv = new SurveyVO.QuestionVO();
            qv.setId(q.getId());
            qv.setTitle(q.getTitle());
            qv.setQuestionType(q.getQuestionType());
            qv.setIsRequired(q.getIsRequired());
            qv.setSortOrder(q.getSortOrder());
            qv.setOptions(parseOptions(q.getOptions()));
            return qv;
        }).toList());
        return vo;
    }

    @Override
    @Transactional
    public void submitSurvey(Long userId, Long surveyId, SurveySubmitRequest request) {
        Survey survey = surveyMapper.selectById(surveyId);
        if (survey == null) throw new BusinessException(404, "问卷不存在");
        if (survey.getStatus() != 1) throw new BusinessException(400, "问卷未在进行中");
        if (survey.getEndTime() != null && survey.getEndTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(400, "问卷已截止");
        }

        boolean submitted = answerMapper.exists(new LambdaQueryWrapper<SurveyAnswer>()
                .eq(SurveyAnswer::getSurveyId, surveyId)
                .eq(SurveyAnswer::getUserId, userId));
        if (submitted) throw new BusinessException(409, "您已提交过该问卷");

        List<SurveyQuestion> questions = questionMapper.selectList(
                new LambdaQueryWrapper<SurveyQuestion>().eq(SurveyQuestion::getSurveyId, surveyId));

        for (SurveySubmitRequest.AnswerItem ai : request.getAnswers()) {
            SurveyQuestion q = questions.stream()
                    .filter(qq -> qq.getId().equals(ai.getQuestionId())).findFirst().orElse(null);
            if (q == null) throw new BusinessException(400, "题目不存在: " + ai.getQuestionId());
            if (q.getIsRequired() != null && q.getIsRequired() == 1
                    && (ai.getAnswer() == null || ai.getAnswer().isBlank())) {
                throw new BusinessException(400, "必填题目: " + q.getTitle());
            }
            SurveyAnswer answer = new SurveyAnswer();
            answer.setSurveyId(surveyId);
            answer.setQuestionId(ai.getQuestionId());
            answer.setUserId(userId);
            answer.setAnswer(ai.getAnswer());
            answerMapper.insert(answer);
        }
    }

    @Override
    public List<SurveyVO> listAllSurveys() {
        return surveyMapper.selectList(new LambdaQueryWrapper<Survey>().orderByDesc(Survey::getCreatedAt))
                .stream().map(s -> {
                    SurveyVO vo = new SurveyVO();
                    vo.setId(s.getId());
                    vo.setTitle(s.getTitle());
                    vo.setDescription(s.getDescription());
                    vo.setStartTime(s.getStartTime());
                    vo.setEndTime(s.getEndTime());
                    vo.setStatus(s.getStatus());
                    return vo;
                }).toList();
    }

    @Override
    @Transactional
    public void createSurvey(SurveyRequest request) {
        Survey survey = new Survey();
        survey.setTitle(request.getTitle());
        survey.setDescription(request.getDescription());
        survey.setStartTime(request.getStartTime());
        survey.setEndTime(request.getEndTime());
        survey.setStatus(0);
        surveyMapper.insert(survey);

        for (SurveyRequest.QuestionReq qr : request.getQuestions()) {
            SurveyQuestion q = new SurveyQuestion();
            q.setSurveyId(survey.getId());
            q.setTitle(qr.getTitle());
            q.setQuestionType(qr.getQuestionType());
            q.setIsRequired(qr.getIsRequired() != null ? qr.getIsRequired() : 1);
            q.setSortOrder(qr.getSortOrder() != null ? qr.getSortOrder() : 0);
            q.setOptions(toJson(qr.getOptions()));
            questionMapper.insert(q);
        }
    }

    @Override
    @Transactional
    public void updateSurvey(Long id, SurveyRequest request) {
        Survey survey = surveyMapper.selectById(id);
        if (survey == null) throw new BusinessException(404, "问卷不存在");
        if (survey.getStatus() == 1) throw new BusinessException(400, "已发布的问卷不可编辑");

        survey.setTitle(request.getTitle());
        survey.setDescription(request.getDescription());
        survey.setStartTime(request.getStartTime());
        survey.setEndTime(request.getEndTime());
        surveyMapper.updateById(survey);

        questionMapper.delete(new LambdaQueryWrapper<SurveyQuestion>().eq(SurveyQuestion::getSurveyId, id));
        for (SurveyRequest.QuestionReq qr : request.getQuestions()) {
            SurveyQuestion q = new SurveyQuestion();
            q.setSurveyId(id);
            q.setTitle(qr.getTitle());
            q.setQuestionType(qr.getQuestionType());
            q.setIsRequired(qr.getIsRequired() != null ? qr.getIsRequired() : 1);
            q.setSortOrder(qr.getSortOrder() != null ? qr.getSortOrder() : 0);
            q.setOptions(toJson(qr.getOptions()));
            questionMapper.insert(q);
        }
    }

    @Override
    public void publishSurvey(Long id) {
        Survey survey = surveyMapper.selectById(id);
        if (survey == null) throw new BusinessException(404, "问卷不存在");
        if (survey.getStatus() == 1) throw new BusinessException(400, "问卷已发布");
        survey.setStatus(1);
        surveyMapper.updateById(survey);
    }

    @Override
    public Map<String, Object> getStatistics(Long surveyId) {
        Survey survey = surveyMapper.selectById(surveyId);
        if (survey == null) throw new BusinessException(404, "问卷不存在");

        List<SurveyQuestion> questions = questionMapper.selectList(
                new LambdaQueryWrapper<SurveyQuestion>().eq(SurveyQuestion::getSurveyId, surveyId));
        List<SurveyAnswer> answers = answerMapper.selectList(
                new LambdaQueryWrapper<SurveyAnswer>().eq(SurveyAnswer::getSurveyId, surveyId));

        long totalCount = answers.stream().map(SurveyAnswer::getUserId).distinct().count();

        List<Map<String, Object>> questionStats = questions.stream().map(q -> {
            Map<String, Object> stat = new LinkedHashMap<>();
            stat.put("questionId", q.getId());
            stat.put("title", q.getTitle());
            if (q.getQuestionType() == 1 || q.getQuestionType() == 2) {
                Map<String, Long> distribution = answers.stream()
                        .filter(a -> a.getQuestionId().equals(q.getId()))
                        .collect(Collectors.groupingBy(SurveyAnswer::getAnswer, Collectors.counting()));
                stat.put("distribution", distribution);
            } else {
                List<String> textAnswers = answers.stream()
                        .filter(a -> a.getQuestionId().equals(q.getId()))
                        .map(SurveyAnswer::getAnswer).toList();
                stat.put("textAnswers", textAnswers);
            }
            return stat;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCount", totalCount);
        result.put("questions", questionStats);
        return result;
    }

    private List<String> parseOptions(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, List.class);
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }

    private String toJson(List<String> options) {
        if (options == null || options.isEmpty()) return "[]";
        try {
            return objectMapper.writeValueAsString(options);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }
}
