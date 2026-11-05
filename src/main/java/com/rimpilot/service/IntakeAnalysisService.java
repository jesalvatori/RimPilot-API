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
                buildEnglishQuestion(request, missing),
                true
            );
        }

        return new IntakeAnalysisResult(
            "READY_FOR_CATALOG_LOOKUP",
            List.of(),
            "CHECK_SUPPLIER_CATALOG_AND_PRICES",
            "Thanks for the details! I'll review the available wheel options and confirm the specifications before discussing pricing.",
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

    /**
     * Recognizes design preferences without requiring the customer to name
     * a technical construction before we can explore suitable options.
     */
    private String buildEnglishQuestion(IntakeAnalysisRequest request, List<String> missing) {
        StringBuilder reply = new StringBuilder("Thanks for reaching out!");
        if (!blank(request.stylePreference())) {
            reply.append(" We can explore wheel designs with a ")
                 .append(request.stylePreference().trim()).append(" look");
            if (request.diameterInches() != null) {
                reply.append(" in ").append(request.diameterInches()).append("-inch");
            }
            if (!blank(request.vehicleBrand()) || !blank(request.vehicleModel())) {
                reply.append(" for your");
                if (request.vehicleYear() != null) reply.append(" ").append(request.vehicleYear());
                if (!blank(request.vehicleBrand())) reply.append(" ").append(request.vehicleBrand().trim());
                if (!blank(request.vehicleModel())) reply.append(" ").append(request.vehicleModel().trim());
            }
            reply.append(". We can review similar options and confirm specifications before quoting.");
        } else if (!blank(request.wheelModel())) {
            reply.append(" I'll check the options for the ").append(request.wheelModel().trim())
                 .append(" design and confirm availability and fitment.");
        } else {
            reply.append(" I'd be happy to help with your wheel project.");
        }
        StringJoiner questions = new StringJoiner(" ");
        if (missing.contains("wheelModelOrConstruction") && blank(request.stylePreference())) {
            questions.add("Are you looking for a particular design, or would you like some recommendations?");
        }
        if (missing.contains("diameterInches")) {
            questions.add("Do you have a wheel diameter in mind?");
        }
        if (missing.contains("finish")) {
            questions.add("Which finish would you prefer (for example, brushed silver, polished or black)?");
        }
        if (missing.contains("quantity")) {
            questions.add("Are you looking for a full set of four wheels or a different quantity?");
        }
        if (questions.length() > 0) reply.append(" ").append(questions);
        return reply.toString();
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
