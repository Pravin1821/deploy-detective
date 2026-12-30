package com.sk.deploy_detective.rag;

import java.util.List;
import java.util.UUID;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class IncidentLoader implements ApplicationRunner {

    private final VectorStore store;

    public IncidentLoader(VectorStore store) {
        this.store = store;
    }

    @Override
    public void run(ApplicationArguments args) {
        store.add(List.of(
            incident("INC-001", "payment-api NullPointerException at checkout. Cause: a release added a coupon field that was null for orders without coupons. Fix: added a null check."),
            incident("INC-002", "order-api connection timeout. Cause: database connection pool exhausted. Fix: closed leaked connections."),
            incident("INC-003", "auth-service returns 401 for all users. Cause: wrong JWT secret in deployment config. Fix: restored the secret.")
        ));
    }

    private Document incident(String id, String text) {
        // same ID on every restart, so no duplicates
        return Document.builder()
            .id(UUID.nameUUIDFromBytes(id.getBytes()).toString())
            .text(text)
            .metadata("incidentId", id)
            .build();
    }
}