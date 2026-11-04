package com.rimpilot.dto;

import java.util.List;

/**
 * A decision about the next step, NOT a confirmed quote or fitment approval.
 */
public record IntakeAnalysisResult(
        String status,
        List<String> missingFields,
        String nextAction,
        String suggestedEnglishReply,
        boolean requiresHumanReview
) { }
