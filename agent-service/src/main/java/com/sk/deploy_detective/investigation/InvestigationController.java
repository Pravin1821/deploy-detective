package com.sk.deploy_detective.investigation;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/investigations")
public class InvestigationController {

    private final InvestigationService service;
    private final ReviewService reviews;

    public InvestigationController(InvestigationService service, ReviewService reviews) {
        this.service = service;
        this.reviews = reviews;
    }

    @PostMapping
    public ReviewService.Review create(
            @RequestBody InvestigationService.ErrorReport report) {
        return reviews.create(service.investigate(report));
    }

    @GetMapping("/{id}")
    public ReviewService.Review get(@PathVariable String id) {
        return reviews.get(id);
    }

    @PostMapping("/{id}/approve")
    public ReviewService.Review approve(@PathVariable String id) {
        return reviews.decide(id, ReviewService.Status.APPROVED);
    }

    @PostMapping("/{id}/reject")
    public ReviewService.Review reject(@PathVariable String id) {
        return reviews.decide(id, ReviewService.Status.REJECTED);
    }
}