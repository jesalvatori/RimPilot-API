package com.rimpilot.service;

import com.rimpilot.dto.*;
import com.rimpilot.model.SalesLead;
import com.rimpilot.repository.SalesLeadRepository;
import com.rimpilot.repository.SalesQuoteRepository;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Set;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SalesLeadService {
    private static final Set<String> STATUSES = Set.of(
        "NEEDS_INFORMATION","CATALOG_REVIEW","DRAFT","SENT","ACCEPTED","REJECTED");
    private final SalesLeadRepository repository;
    private final SalesQuoteRepository quotes;
    private final IntakeAnalysisService intakeService;

    public SalesLeadService(SalesLeadRepository repository, IntakeAnalysisService intakeService, SalesQuoteRepository quotes) {
        this.repository = repository;
        this.intakeService = intakeService;
        this.quotes = quotes;
    }

    @Transactional
    public LeadResponse createWithContact(LeadCreateWithContactRequest input) {
        return createInternal(input.intake(), input.customerName(),
            input.customerEmail(), input.customerPhone());
    }

    @Transactional
    public LeadResponse create(IntakeAnalysisRequest request) {
        return createInternal(request, null, null, null);
    }

    private LeadResponse createInternal(IntakeAnalysisRequest request,
                                        String name, String email, String phone) {
        IntakeAnalysisResult intake = intakeService.analyze(request);
        SalesLead lead = new SalesLead();
        lead.setCustomerMessage(request.customerMessage());
        lead.setCustomerName(normalize(name));
        lead.setCustomerEmail(normalize(email));
        lead.setCustomerPhone(normalize(phone));
        lead.setVehicleBrand(request.vehicleBrand());
        lead.setVehicleModel(request.vehicleModel());
        lead.setVehicleYear(request.vehicleYear());
        lead.setDiameterInches(request.diameterInches());
        lead.setWheelConstruction(request.wheelConstruction());
        lead.setFinish(request.finish());
        lead.setQuantity(request.quantity());
        lead.setWheelModel(request.wheelModel());
        lead.setStylePreference(request.stylePreference());
        lead.setIntakeStatus(intake.status());
        lead.setStatus(intake.status().equals("NEEDS_INFORMATION") ?
            "NEEDS_INFORMATION" : "CATALOG_REVIEW");
        return LeadResponse.of(repository.save(lead), intake);
    }

    @Transactional
    public LeadResponse updateContact(long id, LeadContactRequest input) {
        SalesLead lead = find(id);
        lead.setCustomerName(normalize(input.customerName()));
        lead.setCustomerEmail(normalize(input.customerEmail()));
        lead.setCustomerPhone(normalize(input.customerPhone()));
        return toResponse(repository.save(lead));
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public List<LeadResponse> list() {
        return repository.findAllByOrderByIdDesc().stream().map(this::toResponse).toList();
    }

    public LeadResponse get(long id) { return toResponse(find(id)); }

    @Transactional
    public LeadResponse setCompleted(long id, boolean completed) {
        SalesLead lead = find(id);
        lead.setCompletedAt(completed ? (lead.getCompletedAt() == null ? LocalDateTime.now() : lead.getCompletedAt()) : null);
        return toResponse(repository.save(lead));
    }

    @Transactional
    public void delete(long id) {
        SalesLead lead = find(id);
        if (quotes.existsByLeadId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"This inquiry has linked quotes. Keep it for the quotation history.");
        }
        repository.delete(lead);
    }


    @Transactional
    public LeadResponse review(long id, LeadReviewRequest review) {
        SalesLead lead = find(id);
        if (review.status() == null || !STATUSES.contains(review.status())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid status");
        }
        if (review.draftPrice() != null && (review.draftPrice().signum() < 0 ||
            review.draftPrice().scale() > 2 ||
            review.draftPrice().compareTo(new BigDecimal("9999999999.99")) > 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid draft price");
        }
        if (review.draftPrice() != null &&
             (review.draftCurrency()==null || !review.draftCurrency().matches("[A-Z]{3}"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Use 3-letter uppercase currency");
        }
        if (review.draftPrice() == null && review.draftCurrency() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Currency requires a draft price");
        }
        if (Set.of("SENT","ACCEPTED").contains(review.status()) &&
            (review.draftPrice() == null && lead.getDraftPrice() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"A manually reviewed draft price is required");
        }
        lead.setStatus(review.status());
        lead.setInternalNote(review.internalNote());
        if (review.draftPrice() != null) {
            lead.setDraftPrice(review.draftPrice());
            lead.setDraftCurrency(review.draftCurrency());
        }
        return toResponse(repository.save(lead));
    }

    private SalesLead find(long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND,"Lead not found"));
    }

    private LeadResponse toResponse(SalesLead lead) {
        var request = new IntakeAnalysisRequest(lead.getCustomerMessage(),
            lead.getVehicleBrand(),lead.getVehicleModel(),lead.getVehicleYear(),
            lead.getDiameterInches(),lead.getWheelConstruction(),lead.getFinish(),
            lead.getQuantity(),lead.getWheelModel(),lead.getStylePreference());
        return LeadResponse.of(lead,intakeService.analyze(request));
    }
}
