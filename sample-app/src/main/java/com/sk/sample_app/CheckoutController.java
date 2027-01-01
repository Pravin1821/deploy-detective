package com.sk.sample_app;

import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
public class CheckoutController {

    public record Order(double amount, String couponCode) {}

    @PostMapping("/checkout")
    public Map<String, Object> checkout(@RequestBody Order order) {
        return Map.of("payable", order.amount());
    }
}