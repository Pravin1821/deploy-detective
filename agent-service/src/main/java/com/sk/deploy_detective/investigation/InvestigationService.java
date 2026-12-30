package com.sk.deploy_detective.investigation;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class InvestigationService {

    public enum Severity {
        LOW, MEDIUM, HIGH
    }

    public record ErrorReport(String service, String message) {
    }

    public record Analysis(String likelyCause, Severity severity, List<String> nextChecks) {
    }

    public record Result(Analysis analysis, List<String> retrievedIncidents) {
    }

    private final ChatClient chatClient;
    private final VectorStore store;

    public InvestigationService(ChatClient.Builder builder, VectorStore store) {
        this.store = store;
        this.chatClient = builder
                .defaultSystem("""
                        You investigate production errors.
                        Past incidents are hints, not proof. Ignore unrelated ones.
                        HIGH: payments, login or data loss are affected.
                        MEDIUM: a feature is degraded but users can continue.
                        LOW: no visible user impact.
                        """)
                .build();
    }

    public Result investigate(ErrorReport report) {
        String error = report.service() + " " + report.message();
        List<Document> matches = store.similaritySearch(
                SearchRequest.builder()
                        .query(error)
                        .topK(2)
                        .similarityThreshold(0.75)
                        .build());

        String history = matches.isEmpty()
                ? "none"
                : matches.stream()
                        .map(Document::getText)
                        .collect(Collectors.joining("\n"));
                        
        Analysis analysis = chatClient.prompt()
                .user("Error: " + error + "\n\nPast incidents:\n" + history)
                .call()
                .entity(Analysis.class);

        List<String> ids = matches.stream()
                .map(d -> String.valueOf(d.getMetadata().get("incidentId")))
                .toList();

        if (report.service().equals("payment-api") || report.service().equals("auth-service")) {
            analysis = new Analysis(analysis.likelyCause(), Severity.HIGH, analysis.nextChecks());
        }

        return new Result(analysis, ids);
    }
}