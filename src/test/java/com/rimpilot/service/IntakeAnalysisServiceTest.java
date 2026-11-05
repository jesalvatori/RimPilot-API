package com.rimpilot.service;

import com.rimpilot.dto.IntakeAnalysisRequest;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class IntakeAnalysisServiceTest {

    private final IntakeAnalysisService service = new IntakeAnalysisService();

    @Test
    void incompleteMessageRequestsOnlyMissingFields() {
        var result = service.analyze(new IntakeAnalysisRequest(
            "I want 20-inch wheels for my BMW M4", "BMW", "M4", null,
            20, null, null, null, null, "aggressive"
        ));
        assertEquals("NEEDS_INFORMATION", result.status());
        assertTrue(result.missingFields().contains("finish"));
        assertTrue(result.missingFields().contains("quantity"));
        assertTrue(result.missingFields().contains("wheelModelOrConstruction"));
        assertFalse(result.missingFields().contains("vehicleYear"));
        assertTrue(result.requiresHumanReview());
    }

    @Test
    void completeConfigurationIsOnlyReadyForCatalogLookup() {
        var result = service.analyze(new IntakeAnalysisRequest(
            "I want four 20-inch 2-piece forged wheels with brushed finish",
            "BMW", "M4", 2022, 20, "2-piece", "brushed", 4, null, null
        ));
        assertEquals("READY_FOR_CATALOG_LOOKUP", result.status());
        assertTrue(result.missingFields().isEmpty());
        assertEquals("CHECK_SUPPLIER_CATALOG_AND_PRICES", result.nextAction());
    }

    @Test
    void namedWheelModelMayBeUsedInsteadOfConstruction() {
        var result = service.analyze(new IntakeAnalysisRequest(
            "Four 20-inch ZX-11 wheels in silver",
            null, null, null, 20, null, "silver", 4, "ZX-11", null
        ));
        assertEquals("READY_FOR_CATALOG_LOOKUP", result.status());
    }

    @Test
    void stylePreferenceLeadsToRelevantQuestionsWithoutDemandingWheelModel() {
        var result = service.analyze(new IntakeAnalysisRequest(
            "20 inch Hamann 18 spoke wheels for 2015 BMW 640i F13 Coupe",
            "BMW", "640i F13 Coupe", 2015, 20,
            null, null, null, null, "Hamann style (18 spoke)"
        ));
        assertEquals("NEEDS_INFORMATION", result.status());
        assertTrue(result.suggestedEnglishReply().contains("Hamann style"));
        assertTrue(result.suggestedEnglishReply().contains("2015 BMW 640i F13 Coupe"));
        assertFalse(result.suggestedEnglishReply().contains("wheel model or construction"));
        assertFalse(result.suggestedEnglishReply().contains("Are you looking for a particular design"));
        assertTrue(result.suggestedEnglishReply().contains("finish"));
        assertTrue(result.suggestedEnglishReply().contains("four wheels"));
    }

    @Test
    void invalidQuantityIsRejectedBeforeAnyPricing() {
        assertThrows(ResponseStatusException.class, () ->
            service.analyze(new IntakeAnalysisRequest("quote please",
                null, null, null, 20, "2-piece", "chrome", -1, null, null))
        );
    }

    @Test
    void unknownDimensionsRemainUnknown() {
        var result = service.analyze(new IntakeAnalysisRequest(
            "Can you suggest a wheel for my car?", null, null, null,
            null, null, null, null, null, null
        ));
        assertTrue(result.missingFields().contains("diameterInches"));
        assertEquals("ASK_CUSTOMER", result.nextAction());
    }
}
