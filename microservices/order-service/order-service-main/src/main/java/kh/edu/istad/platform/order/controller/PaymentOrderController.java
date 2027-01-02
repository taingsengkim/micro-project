package kh.edu.istad.platform.order.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import kh.edu.istad.platform.order.dto.CartRequest;
import kh.edu.istad.platform.order.dto.OrderResponse;
import kh.edu.istad.platform.order.dto.PaymentConfirmation;
import kh.edu.istad.platform.order.service.PaymentOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

/** HTTP only: reads the request, calls the service and returns the response. */
@RestController
@RequiredArgsConstructor
public class PaymentOrderController {
    private final PaymentOrderService orders;

    @PostMapping("/api/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<OrderResponse> place(@AuthenticationPrincipal Jwt user, @Valid @RequestBody CartRequest cart) {
        return orders.place(user.getSubject(), user.getTokenValue(), cart);
    }

    @GetMapping("/api/orders/{id}")
    public Mono<OrderResponse> get(@PathVariable UUID id, @AuthenticationPrincipal Jwt user) {
        return orders.get(id, user.getSubject());
    }

    /** Called by the payment service, not by the website. */
    @PostMapping("/internal/orders/{id}/paid")
    public Mono<Void> paid(@PathVariable UUID id, @RequestHeader("X-Payment-Secret") String secret,
                           @Valid @RequestBody PaymentConfirmation payment) {
        return orders.markPaid(id, secret, payment);
    }
}
