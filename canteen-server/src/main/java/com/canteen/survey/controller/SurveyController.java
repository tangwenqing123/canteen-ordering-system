package com.canteen.survey.controller;

import com.canteen.common.response.Result;
import com.canteen.common.util.JwtUtil;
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
    private final JwtUtil jwtUtil;

    @GetMapping
    public Result<Map<String, List<SurveyVO>>> list(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        return Result.success(Map.of("list", surveyService.listSurveys(userId)));
    }

    @GetMapping("/{id}")
    public Result<SurveyVO.DetailVO> detail(@PathVariable Long id) {
        return Result.success(surveyService.getSurveyDetail(id));
    }

    @PostMapping("/{id}/submit")
    public Result<Void> submit(@RequestHeader("Authorization") String token,
                               @PathVariable Long id,
                               @Valid @RequestBody SurveySubmitRequest request) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        surveyService.submitSurvey(userId, id, request);
        return Result.success();
    }
}
