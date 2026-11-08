package com.rimpilot.service;

import com.rimpilot.dto.*;
import com.rimpilot.model.SalesLead;
import com.rimpilot.repository.SalesLeadRepository;
import com.rimpilot.repository.SalesQuoteRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import java.math.BigDecimal;
import org.springframework.web.server.ResponseStatusException;

class SalesLeadServiceTest {
    private final SalesLeadRepository repository = mock(SalesLeadRepository.class);
    private final SalesQuoteRepository quoteRepository = mock(SalesQuoteRepository.class);
    private final SalesLeadService service = new SalesLeadService(repository,new IntakeAnalysisService(),quoteRepository);

    @Test
    void savesMissingInfoWithoutInventingPrices() {
        when(repository.save(any(SalesLead.class))).thenAnswer(i->i.getArgument(0));
        var response=service.create(new IntakeAnalysisRequest(
            "I'd like wheels for my BMW", "BMW", null,null,null,null,null,null,null,null));
        assertEquals("NEEDS_INFORMATION",response.status());
        assertNull(response.draftPrice());
        verify(repository).save(any(SalesLead.class));
    }

    @Test
    void rejectsSendingWithoutPrice() {
        SalesLead lead=new SalesLead();
        lead.setCustomerMessage("four 20-inch wheels");
        lead.setIntakeStatus("READY_FOR_CATALOG_LOOKUP");
        lead.setStatus("CATALOG_REVIEW");
        when(repository.findById(4L)).thenReturn(Optional.of(lead));
        assertThrows(ResponseStatusException.class, ()->service.review(4L,
            new LeadReviewRequest("SENT",null,null,null)));
    }

    @Test
    void acceptsHumanReviewedDraft() {
        SalesLead lead=new SalesLead();
        lead.setCustomerMessage("four 20-inch wheels");
        lead.setIntakeStatus("READY_FOR_CATALOG_LOOKUP");
        lead.setStatus("CATALOG_REVIEW");
        when(repository.findById(4L)).thenReturn(Optional.of(lead));
        when(repository.save(any(SalesLead.class))).thenAnswer(i->i.getArgument(0));
        var response=service.review(4L,
            new LeadReviewRequest("DRAFT","Example only",new BigDecimal("2499.00"),"USD"));
        assertEquals("DRAFT",response.status());
        assertEquals(new BigDecimal("2499.00"),response.draftPrice());
    }
    @Test
    void completionPreservesSalesStageAndCanBeReopened() {
        SalesLead lead=new SalesLead();
        lead.setCustomerMessage("Looking for wheels");
        lead.setStatus("SENT");
        lead.setIntakeStatus("READY_FOR_CATALOG_LOOKUP");
        when(repository.findById(7L)).thenReturn(Optional.of(lead));
        when(repository.save(any(SalesLead.class))).thenAnswer(i->i.getArgument(0));
        var completed=service.setCompleted(7L,true);
        assertNotNull(completed.completedAt());
        assertEquals("SENT",completed.status());
        var reopened=service.setCompleted(7L,false);
        assertNull(reopened.completedAt());
        assertEquals("SENT",reopened.status());
    }

    @Test
    void deletingAnInquiryRemovesTheSpecificRecord() {
        SalesLead lead=new SalesLead();
        when(repository.findById(9L)).thenReturn(Optional.of(lead));
        service.delete(9L);
        verify(repository).delete(lead);
    }

    @Test
    void cannotDeleteInquiryWithQuotes() {
        SalesLead lead=new SalesLead();
        when(repository.findById(15L)).thenReturn(Optional.of(lead));
        when(quoteRepository.existsByLeadId(15L)).thenReturn(true);
        assertThrows(ResponseStatusException.class,()->service.delete(15L));
        verify(repository,never()).delete(any(SalesLead.class));
    }

    @Test
    void deletingNonexistentInquiryReturnsNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.delete(999L));
        verify(repository,never()).delete(any(SalesLead.class));
    }

}
