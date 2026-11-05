package com.rimpilot.controller;

import com.rimpilot.dto.*;
import com.rimpilot.service.SalesLeadService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leads")
public class SalesLeadController {
    private final SalesLeadService service;
    public SalesLeadController(SalesLeadService service) {this.service=service;}

    @GetMapping public List<LeadResponse> list(){return service.list();}
    @GetMapping("/{id}") public LeadResponse get(@PathVariable long id){return service.get(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public LeadResponse create(@Valid @RequestBody IntakeAnalysisRequest request){
        return service.create(request);
    }
    @PostMapping("/with-contact")
    @ResponseStatus(HttpStatus.CREATED)
    public LeadResponse createWithContact(@Valid @RequestBody LeadCreateWithContactRequest request) {
        return service.createWithContact(request);
    }

    @PatchMapping("/{id}/contact")
    public LeadResponse updateContact(@PathVariable long id,
                                      @Valid @RequestBody LeadContactRequest request) {
        return service.updateContact(id, request);
    }

    public record CompletionRequest(boolean completed) {}

    @PatchMapping("/{id}/completion")
    public LeadResponse setCompleted(@PathVariable long id,
                                      @RequestBody CompletionRequest request) {
        return service.setCompleted(id, request.completed());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }

    @PatchMapping("/{id}")
    public LeadResponse review(@PathVariable long id,@Valid @RequestBody LeadReviewRequest request){
        return service.review(id,request);
    }
}
