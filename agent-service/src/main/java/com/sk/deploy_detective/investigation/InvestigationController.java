package com.sk.deploy_detective.investigation;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/investigations")
public class InvestigationController {

    private final InvestigationService service;

    public InvestigationController(InvestigationService service) {
        this.service = service;
    }

    @PostMapping
    public InvestigationService.Analysis create(
            @RequestBody InvestigationService.ErrorReport report) {
        return service.investigate(report);
    }
}