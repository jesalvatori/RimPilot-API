package com.rimpilot.controller;

import com.rimpilot.dto.WheelMatchResponse;
import com.rimpilot.service.WheelConfigurationService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wheel-configurations")
public class WheelConfigurationController {
    private final WheelConfigurationService service;

    public WheelConfigurationController(WheelConfigurationService service) {
        this.service = service;
    }

    @GetMapping("/search")
    public List<WheelMatchResponse> search(
            @RequestParam int diameterInches,
            @RequestParam String construction,
            @RequestParam String finish) {
        return service.search(diameterInches, construction, finish);
    }
}
