package com.rimpilot.service;
import com.rimpilot.dto.*;
import com.rimpilot.model.*;
import com.rimpilot.repository.*;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.web.server.ResponseStatusException;

class QuoteServiceTest {
    private final SalesQuoteRepository quotes=mock(SalesQuoteRepository.class);
    private final QuoteRevisionRepository revisions=mock(QuoteRevisionRepository.class);
    private final SalesLeadRepository leads=mock(SalesLeadRepository.class);
    private final QuoteService service=new QuoteService(quotes,revisions,leads);
    @Test void quoteNeedsCompleteInquiry(){
        SalesLead lead=new SalesLead();lead.setIntakeStatus("NEEDS_INFORMATION");
        when(leads.findById(1L)).thenReturn(Optional.of(lead));
        assertThrows(ResponseStatusException.class,()->service.create(new QuoteCreateRequest(1L,"20 inch custom wheels",null,null,new BigDecimal("4500"),"USD",null,null)));
        verify(quotes,never()).save(any());
    }
    @Test void sentMustBeRecordedManually(){
        SalesQuote quote=new SalesQuote();quote.setStatus("DRAFT");
        when(quotes.findById(3L)).thenReturn(Optional.of(quote));
        when(quotes.save(any())).thenAnswer(inv->inv.getArgument(0));
        var sent=service.changeStatus(3L,new QuoteStatusRequest("SENT"));
        assertEquals("SENT",sent.getStatus());
        assertNotNull(sent.getSentAt());
    }
    @Test void newRevisionResetsSentStatusAndPreservesHistory(){
        SalesQuote quote=new SalesQuote();quote.setStatus("SENT");quote.setVersionNumber(1);
        when(quotes.findById(3L)).thenReturn(Optional.of(quote));
        when(quotes.save(any())).thenAnswer(inv->inv.getArgument(0));
        var revised=service.revise(3L,new QuoteRevisionRequest("Polished 20 inch",null,null,new BigDecimal("4800"),"USD",null,null));
        assertEquals("DRAFT",revised.getStatus());
        assertEquals(2,revised.getVersionNumber());
        assertNull(revised.getSentAt());
        verify(revisions).save(argThat(r->r.getVersionNumber()==2));
    }
    @Test void cannotAcceptQuoteBeforeSending(){
        SalesQuote quote=new SalesQuote();quote.setStatus("DRAFT");
        when(quotes.findById(3L)).thenReturn(Optional.of(quote));
        assertThrows(ResponseStatusException.class,()->service.changeStatus(3L,new QuoteStatusRequest("ACCEPTED")));
    }
}
