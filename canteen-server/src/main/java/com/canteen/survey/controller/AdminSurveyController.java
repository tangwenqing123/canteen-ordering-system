package com.canteen.survey.controller;

import com.canteen.common.response.Result;
import com.canteen.survey.dto.SurveyRequest;
import com.canteen.survey.dto.SurveyVO;
import com.canteen.survey.service.SurveyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/surveys")
@RequiredArgsConstructor
public class AdminSurveyController {

    private final SurveyService surveyService;

    @GetMapping
    public Result<Map<String, List<SurveyVO>>> list() {
        return Result.success(Map.of("list", surveyService.listAllSurveys()));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody SurveyRequest request) {
        surveyService.createSurvey(request);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody SurveyRequest request) {
        surveyService.updateSurvey(id, request);
        return Result.success();
    }

    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        surveyService.publishSurvey(id);
        return Result.success();
    }

    @GetMapping("/{id}/statistics")
    public Result<Map<String, Object>> statistics(@PathVariable Long id) {
        return Result.success(surveyService.getStatistics(id));
    }
}
