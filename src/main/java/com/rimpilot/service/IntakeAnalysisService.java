package com.rimpilot.service;

import com.rimpilot.dto.IntakeAnalysisRequest;
import com.rimpilot.dto.IntakeAnalysisResult;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Deterministic guardrails after extraction by an external LLM/n8n.
 * It does not infer fitment, invent supplier inventory or calculate prices.
 */
@Service
public class IntakeAnalysisService {

    public IntakeAnalysisResult analyze(IntakeAnalysisRequest request) {
        validateNumericFields(request);

        List<String> missing = new ArrayList<>();
        if (blank(request.wheelModel()) && blank(request.wheelConstruction())) {
            missing.add("wheelModelOrConstruction");
        }
        if (request.diameterInches() == null) {
            missing.add("diameterInches");
        }
        if (blank(request.finish())) {
            missing.add("finish");
        }
        if (request.quantity() == null) {
            missing.add("quantity");
        }

        if (!missing.isEmpty()) {
            return new IntakeAnalysisResult(
                "NEEDS_INFORMATION",
                List.copyOf(missing),
                "ASK_CUSTOMER",
                buildEnglishQuestion(missing),
                true
            );
        }

        return new IntakeAnalysisResult(
            "READY_FOR_CATALOG_LOOKUP",
            List.of(),
            "CHECK_SUPPLIER_CATALOG_AND_PRICES",
            "Thanks for the details! I'll review the available options and prepare a quote for you.",
            true
        );
    }

    private void validateNumericFields(IntakeAnalysisRequest request) {
        if (request.quantity() != null && (request.quantity() < 1 || request.quantity() > 24)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "quantity must be between 1 and 24");
        }
        if (request.diameterInches() != null &&
                (request.diameterInches() < 12 || request.diameterInches() > 30)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "diameterInches is outside the supported demo range");
        }
        if (request.vehicleYear() != null &&
                (request.vehicleYear() < 1950 || request.vehicleYear() > 2100)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "vehicleYear is outside the supported range");
        }
    }

    private String buildEnglishQuestion(List<String> missing) {
        StringJoiner questions = new StringJoiner(" ");
        if (missing.contains("wheelModelOrConstruction")) {
            questions.add("Do you have a wheel model or construction style in mind?");
        }
        if (missing.contains("diameterInches")) {
            questions.add("What wheel diameter are you considering?");
        }
        if (missing.contains("finish")) {
            questions.add("What finish would you prefer?");
        }
        if (missing.contains("quantity")) {
            questions.add("How many wheels do you need?");
        }
        return "Thanks for reaching out! " + questions;
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
