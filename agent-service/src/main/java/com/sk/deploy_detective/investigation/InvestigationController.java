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
        String message = report.message().replaceAll(
                "(?i)(password|secret|token|api[_-]?key)(\\s*[=:]\\s*)\\S+", "$1$2****");
        var safe = new InvestigationService.ErrorReport(report.service(), message);
        return reviews.create(service.investigate(safe));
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