package com.rimpilot.service;

import com.rimpilot.dto.WheelMatchResponse;
import com.rimpilot.repository.WheelConfigurationRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WheelConfigurationService {
    private final WheelConfigurationRepository repository;

    public WheelConfigurationService(WheelConfigurationRepository repository) {
        this.repository = repository;
    }

    public List<WheelMatchResponse> search(int diameterInches, String construction, String finish) {
        if (diameterInches < 12 || diameterInches > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "diameterInches must be between 12 and 30");
        }
        String normalizedConstruction = normalize(construction, "construction");
        String normalizedFinish = normalize(finish, "finish");

        return repository.findExactMatches(diameterInches, normalizedConstruction, normalizedFinish)
            .stream()
            .map(config -> new WheelMatchResponse(
                config.getId(), config.getProductId(), config.getSupplierId(),
                config.getDiameterInches(), config.getConstruction(), config.getFinish(),
                "REQUIRES_CONFIGURATION_PRICE_VERIFICATION"
            ))
            .toList();
    }

    private String normalize(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must contain 1-100 characters");
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }
}
