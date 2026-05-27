package com.canteen.survey.service;

import com.canteen.survey.dto.SurveyRequest;
import com.canteen.survey.dto.SurveySubmitRequest;
import com.canteen.survey.dto.SurveyVO;

import java.util.List;
import java.util.Map;

public interface SurveyService {
    List<SurveyVO> listSurveys(Long userId);
    SurveyVO.DetailVO getSurveyDetail(Long surveyId);
    void submitSurvey(Long userId, Long surveyId, SurveySubmitRequest request);
    List<SurveyVO> listAllSurveys();
    void createSurvey(SurveyRequest request);
    void updateSurvey(Long id, SurveyRequest request);
    void publishSurvey(Long id);
    Map<String, Object> getStatistics(Long surveyId);
}
