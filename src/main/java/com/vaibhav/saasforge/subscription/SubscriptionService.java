package com.vaibhav.saasforge.subscription;

import com.stripe.Stripe;
import com.stripe.model.Customer;
import com.stripe.model.checkout.Session;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import com.vaibhav.saasforge.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    @Value("${stripe.secret-key}")
    private String stripeSecretKey;

    private final SubscriptionRepository subscriptionRepository;

    public String createCheckoutSession(User user, String priceId) throws Exception {
        Stripe.apiKey = stripeSecretKey;

        // Create or reuse Stripe customer
        String customerId;
        Optional<Subscription> existing = subscriptionRepository.findByUserId(user.getId());

        if (existing.isPresent()) {
            customerId = existing.get().getStripeCustomerId();
        } else {
            CustomerCreateParams customerParams = CustomerCreateParams.builder()
                    .setEmail(user.getEmail())
                    .setName(user.getName())
                    .build();
            Customer customer = Customer.create(customerParams);
            customerId = customer.getId();
        }

        // Create checkout session
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                .setCustomer(customerId)
                .setSuccessUrl("http://localhost:3000/dashboard?success=true")
                .setCancelUrl("http://localhost:3000/pricing?cancelled=true")
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setPrice(priceId)
                                .setQuantity(1L)
                                .build()
                )
                .build();

        Session session = Session.create(params);
        return session.getUrl();
    }

    public Optional<Subscription> getSubscription(Long userId) {
        return subscriptionRepository.findByUserId(userId);
    }
}