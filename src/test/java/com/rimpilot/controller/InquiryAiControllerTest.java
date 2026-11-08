package com.rimpilot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class InquiryAiControllerTest {
    @Test void missingKeyFailsWithoutCallingOpenAi() {
        InquiryAiController controller=new InquiryAiController(new ObjectMapper());
        ReflectionTestUtils.setField(controller,"apiKey","");
        ResponseStatusException error=assertThrows(ResponseStatusException.class,
            ()->controller.analyze(new InquiryAiController.AnalyzeRequest("I need wheels for a BMW")));
        assertEquals(503,error.getStatusCode().value());
    }
}
