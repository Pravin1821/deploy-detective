package com.sk.deploy_detective.investigation;

import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class InvestigationService {

    public record ErrorReport(String service, String message) {}
    public record Analysis(String likelyCause, String severity, List<String> nextChecks) {}

    private final ChatClient chatClient;

    public InvestigationService(ChatClient.Builder builder) {
        this.chatClient = builder
            .defaultSystem("""
                You investigate production errors.
                You only see the error text, so state uncertainty.
                severity must be LOW, MEDIUM or HIGH.
                """)
            .build();
    }

    public Analysis investigate(ErrorReport report) {
        return chatClient.prompt()
            .user("Service: " + report.service() + "\nError: " + report.message())
            .call()
            .entity(Analysis.class);
    }
}