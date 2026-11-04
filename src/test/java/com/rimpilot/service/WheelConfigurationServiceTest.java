package com.rimpilot.service;

import com.rimpilot.repository.WheelConfigurationRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WheelConfigurationServiceTest {
    private final WheelConfigurationRepository repository = mock(WheelConfigurationRepository.class);
    private final WheelConfigurationService service = new WheelConfigurationService(repository);

    @Test
    void normalizesInputAndDoesNotInventMatches() {
        when(repository.findExactMatches(20, "2-piece forged", "brushed silver"))
            .thenReturn(List.of());
        var matches = service.search(20, " 2-PIECE FORGED ", " BRUSHED SILVER ");
        assertTrue(matches.isEmpty());
        verify(repository).findExactMatches(20, "2-piece forged", "brushed silver");
    }

    @Test
    void rejectsMissingFinish() {
        assertThrows(ResponseStatusException.class,
            () -> service.search(20, "2-piece forged", " "));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsUnsupportedDiameter() {
        assertThrows(ResponseStatusException.class,
            () -> service.search(35, "2-piece forged", "brushed"));
        verifyNoInteractions(repository);
    }
}
