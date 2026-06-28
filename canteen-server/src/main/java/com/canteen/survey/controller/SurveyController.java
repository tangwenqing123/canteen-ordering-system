package com.canteen.survey.controller;

import com.canteen.common.annotation.RequireAuth;
import com.canteen.common.resolver.AuthUser;
import com.canteen.common.response.Result;
import com.canteen.survey.dto.SurveySubmitRequest;
import com.canteen.survey.dto.SurveyVO;
import com.canteen.survey.service.SurveyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/surveys")
@RequiredArgsConstructor
public class SurveyController {

    private final SurveyService surveyService;

    @GetMapping
    public Result<Map<String, List<SurveyVO>>> list(@RequireAuth AuthUser authUser) {
        return Result.success(Map.of("list", surveyService.listSurveys(authUser.getId())));
    }

    @GetMapping("/{id}")
    public Result<SurveyVO.DetailVO> detail(@PathVariable Long id) {
        return Result.success(surveyService.getSurveyDetail(id));
    }

    @PostMapping("/{id}/submit")
    public Result<Void> submit(@RequireAuth AuthUser authUser,
                               @PathVariable Long id,
                               @Valid @RequestBody SurveySubmitRequest request) {
        surveyService.submitSurvey(authUser.getId(), id, request);
        return Result.success();
    }
}
