package com.quoteflow.controller;
import com.quoteflow.dto.QuoteRequest;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    @PostMapping
    public Map<String, String> criarOrcamento(
            @Valid @RequestBody QuoteRequest request) {

        return Map.of(
            "status", "received",
            "message", request.customerMessage()
        );
    }
}
