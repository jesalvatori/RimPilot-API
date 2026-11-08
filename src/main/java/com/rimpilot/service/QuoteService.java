package com.rimpilot.service;

import com.rimpilot.dto.*;
import com.rimpilot.model.*;
import com.rimpilot.repository.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QuoteService {
    private static final Set<String> STATUSES=Set.of("DRAFT","INTERNAL_REVIEW","SENT","REVISION_REQUESTED","ACCEPTED","DECLINED","EXPIRED");
    private final SalesQuoteRepository quotes;
    private final QuoteRevisionRepository revisions;
    private final SalesLeadRepository leads;

    public QuoteService(SalesQuoteRepository quotes,QuoteRevisionRepository revisions,SalesLeadRepository leads){
        this.quotes=quotes;this.revisions=revisions;this.leads=leads;
    }
    public List<SalesQuote> list(){return quotes.findAllByOrderByIdDesc();}
    public SalesQuote get(long id){return find(id);}
    public List<QuoteRevision> revisions(long id){find(id);return revisions.findAllByQuoteIdOrderByVersionNumberDesc(id);}

    @Transactional
    public SalesQuote create(QuoteCreateRequest input){
        SalesLead lead=leads.findById(input.leadId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Inquiry not found"));
        if(lead.getCompletedAt()!=null)throw new ResponseStatusException(HttpStatus.CONFLICT,"Reopen the inquiry before creating a quote");
        if(lead.getIntakeStatus()==null || !"READY_FOR_CATALOG_LOOKUP".equals(lead.getIntakeStatus())){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Inquiry is missing required quote information");
        }
        SalesQuote quote=new SalesQuote();
        quote.setLeadId(lead.getId());
        quote.setCustomerName(lead.getCustomerName());
        quote.setVehicleDescription(String.join(" ",java.util.stream.Stream.of(
            lead.getVehicleBrand(),lead.getVehicleModel(),
            lead.getVehicleYear()==null?null:String.valueOf(lead.getVehicleYear()))
            .filter(x->x!=null&&!x.isBlank()).toList()));
        quote.setWheelDescription(input.wheelDescription().trim());
        quote.setWheelProductUrl(input.wheelProductUrl());
        quote.setWheelImageUrl(input.wheelImageUrl());
        quote.setAmount(input.amount());
        quote.setCurrency(input.currency());
        quote.setNotes(input.notes());
        quote.setValidUntil(input.validUntil());
        quote=quotes.save(quote);
        saveRevision(quote);
        return quote;
    }

    @Transactional
    public SalesQuote revise(long id,QuoteRevisionRequest input){
        SalesQuote quote=find(id);
        if(Set.of("ACCEPTED","DECLINED","EXPIRED").contains(quote.getStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Closed quote cannot be revised");
        quote.setVersionNumber(quote.getVersionNumber()+1);
        quote.setWheelDescription(input.wheelDescription().trim());
        quote.setWheelProductUrl(input.wheelProductUrl());
        quote.setWheelImageUrl(input.wheelImageUrl());
        quote.setAmount(input.amount());
        quote.setCurrency(input.currency());
        quote.setNotes(input.notes());
        quote.setValidUntil(input.validUntil());
        quote.setStatus("DRAFT"); // New revision must be reviewed and sent again.
        quote.setSentAt(null);
        quote=quotes.save(quote);
        saveRevision(quote);
        return quote;
    }

    @Transactional
    public SalesQuote changeStatus(long id,QuoteStatusRequest input){
        SalesQuote quote=find(id);
        if(!STATUSES.contains(input.status()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid quote status");
        String previous=quote.getStatus();
        String next=input.status();
        if(next.equals("ACCEPTED")&&!previous.equals("SENT"))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Only a sent quote can be accepted");
        if(next.equals("DECLINED")&&!previous.equals("SENT"))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Only a sent quote can be declined");
        if(next.equals("REVISION_REQUESTED")&&!previous.equals("SENT"))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Only a sent quote can request revision");
        if(next.equals("SENT")&&!Set.of("DRAFT","INTERNAL_REVIEW","SENT").contains(previous))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Revise the quote before sending again");
        if(Set.of("ACCEPTED","DECLINED","EXPIRED").contains(previous))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Quote is closed");
        if(next.equals("SENT")&&quote.getSentAt()==null)quote.setSentAt(LocalDateTime.now());
        quote.setStatus(next);
        return quotes.save(quote);
    }

    private void saveRevision(SalesQuote quote){
        QuoteRevision revision=new QuoteRevision();
        revision.setQuoteId(quote.getId());
        revision.setVersionNumber(quote.getVersionNumber());
        revision.setWheelDescription(quote.getWheelDescription());
        revision.setWheelProductUrl(quote.getWheelProductUrl());
        revision.setWheelImageUrl(quote.getWheelImageUrl());
        revision.setAmount(quote.getAmount());
        revision.setCurrency(quote.getCurrency());
        revision.setNotes(quote.getNotes());
        revisions.save(revision);
    }
    private SalesQuote find(long id){return quotes.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Quote not found"));}
}
