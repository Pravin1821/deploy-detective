package com.sk.deploy_detective.investigation;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReviewService {

    public enum Status { PENDING_REVIEW, APPROVED, REJECTED }
    public record Review(String id, Status status, InvestigationService.Result result) {}

    private final Map<String, Review> reviews = new ConcurrentHashMap<>();

    public Review create(InvestigationService.Result result) {
        Review review = new Review(UUID.randomUUID().toString(), Status.PENDING_REVIEW, result);
        reviews.put(review.id(), review);
        return review;
    }

    public Review get(String id) {
        Review review = reviews.get(id);
        if (review == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown investigation");
        }
        return review;
    }

    public synchronized Review decide(String id, Status decision) {
        Review review = get(id);
        if (review.status() != Status.PENDING_REVIEW) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already reviewed");
        }
        Review updated = new Review(id, decision, review.result());
        reviews.put(id, updated);
        return updated;
    }
}