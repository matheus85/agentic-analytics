package io.github.matheus85.agenticanalytics.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import io.github.matheus85.agenticanalytics.dto.AnalyticsRequest;
import io.github.matheus85.agenticanalytics.dto.AnalyticsResponse;
import io.github.matheus85.agenticanalytics.service.AnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalysisService analysisService;

    @PostMapping("/api/ask")
    public AnalyticsResponse ask(@Valid @RequestBody AnalyticsRequest request) {
        String answer = analysisService.analyse(request.question());
        return new AnalyticsResponse(answer);
    }
}
