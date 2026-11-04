package com.rimpilot.controller;

import com.rimpilot.dto.IntakeAnalysisRequest;
import com.rimpilot.dto.IntakeAnalysisResult;
import com.rimpilot.service.IntakeAnalysisService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Receives structured extraction from an n8n LLM workflow and validates the
 * next action. No data is stored and no message is sent to a customer here.
 */
@RestController
@RequestMapping("/api/intake")
public class IntakeAnalysisController {

    private final IntakeAnalysisService service;

    public IntakeAnalysisController(IntakeAnalysisService service) {
        this.service = service;
    }

    @PostMapping("/analyze")
    public IntakeAnalysisResult analyze(@Valid @RequestBody IntakeAnalysisRequest request) {
        return service.analyze(request);
    }
}
