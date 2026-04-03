package com.vaibhav.saasforge.subscription;

import com.vaibhav.saasforge.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/subscription")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping("/checkout")
    public ResponseEntity<?> createCheckout(
            Authentication authentication,
            @RequestBody Map<String, String> body) {
        try {
            User user = (User) authentication.getPrincipal();
            String priceId = body.get("priceId");
            String url = subscriptionService.createCheckoutSession(user, priceId);
            return ResponseEntity.ok(Map.of("url", url));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/status")
    public ResponseEntity<?> getStatus(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(
                subscriptionService.getSubscription(user.getId())
                        .orElse(null)
        );
    }
}