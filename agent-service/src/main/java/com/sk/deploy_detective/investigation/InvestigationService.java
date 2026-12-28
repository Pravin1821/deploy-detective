package com.sk.deploy_detective.investigation;

import org.springframework.stereotype.Service;

@Service
public class InvestigationService {

    public record ErrorReport(String service, String message) {}
    public record Result(String summary, String status) {}

    public Result investigate(ErrorReport report) {
        return new Result(
                "Received error from " + report.service() + ": " + report.message(),
                "PENDING");
    }
}
