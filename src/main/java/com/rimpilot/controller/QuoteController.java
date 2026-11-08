package com.rimpilot.controller;

import com.rimpilot.dto.*;
import com.rimpilot.model.*;
import com.rimpilot.service.QuoteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {
    private final QuoteService service;
    public QuoteController(QuoteService service){this.service=service;}
    @GetMapping public List<SalesQuote> list(){return service.list();}
    @GetMapping("/{id}") public SalesQuote get(@PathVariable long id){return service.get(id);}
    @GetMapping("/{id}/revisions") public List<QuoteRevision> revisions(@PathVariable long id){return service.revisions(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public SalesQuote create(@Valid @RequestBody QuoteCreateRequest request){return service.create(request);}
    @PostMapping("/{id}/revisions") @ResponseStatus(HttpStatus.CREATED)
    public SalesQuote revise(@PathVariable long id,@Valid @RequestBody QuoteRevisionRequest request){return service.revise(id,request);}
    @PatchMapping("/{id}/status")
    public SalesQuote status(@PathVariable long id,@Valid @RequestBody QuoteStatusRequest request){return service.changeStatus(id,request);}
}
