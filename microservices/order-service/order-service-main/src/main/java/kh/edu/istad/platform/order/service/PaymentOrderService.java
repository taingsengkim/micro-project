package kh.edu.istad.platform.order.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;
import kh.edu.istad.platform.order.client.CustomerProfileClient;
import kh.edu.istad.platform.order.dto.CartItem;
import kh.edu.istad.platform.order.dto.CartRequest;
import kh.edu.istad.platform.order.dto.OrderResponse;
import kh.edu.istad.platform.order.dto.PaymentConfirmation;
import kh.edu.istad.platform.order.exception.InvalidCartException;
import kh.edu.istad.platform.order.exception.InvalidPaymentSecretException;
import kh.edu.istad.platform.order.exception.OrderNotFoundException;
import kh.edu.istad.platform.order.exception.PaymentMismatchException;
import kh.edu.istad.platform.order.model.OrderLine;
import kh.edu.istad.platform.order.repository.PaymentOrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Order and payment rules. */
@Service
public class PaymentOrderService {
    private final PaymentOrderRepository orders;
    private final CustomerProfileClient customers;
    private final String paymentSecret;

    public PaymentOrderService(PaymentOrderRepository orders, CustomerProfileClient customers,
                               @Value("${ORDER_PAYMENT_SECRET}") String paymentSecret) {
        this.orders = orders;
        this.customers = customers;
        this.paymentSecret = paymentSecret;
    }

    /** Prices come from the database. The website sends only product IDs and quantities. */
    @Transactional
    public Mono<OrderResponse> place(String username, String accessToken, CartRequest cart) {
        if (cart.items().stream().map(CartItem::productId).distinct().count() != cart.items().size()) {
            return Mono.error(new InvalidCartException("Duplicate products"));
        }
        return customers.findCustomerId(accessToken)
                .flatMap(customerId -> Flux.fromIterable(cart.items()).concatMap(this::price).collectList()
                        .flatMap(lines -> orders.insert(username, customerId, lines)));
    }

    public Mono<OrderResponse> get(UUID id, String username) {
        return orders.find(id, username).switchIfEmpty(Mono.error(() -> new OrderNotFoundException(id)));
    }

    /** An order becomes PAID only when the secret and the amount are correct. Repeating the same payment is safe. */
    public Mono<Void> markPaid(UUID id, String secret, PaymentConfirmation payment) {
        if (!isPaymentService(secret)) {
            return Mono.error(new InvalidPaymentSecretException());
        }
        return orders.markPaid(id, payment.paymentId(), payment.amount())
                .flatMap(updated -> updated ? Mono.empty() : Mono.error(new PaymentMismatchException(id)));
    }

    private Mono<OrderLine> price(CartItem item) {
        return orders.findPrice(item)
                .switchIfEmpty(Mono.error(() -> new InvalidCartException("Unknown product")));
    }

    private boolean isPaymentService(String secret) {
        // MessageDigest.isEqual takes the same time for every wrong secret, so the timing reveals nothing.
        return !paymentSecret.isBlank() && MessageDigest.isEqual(
                paymentSecret.getBytes(StandardCharsets.UTF_8), secret.getBytes(StandardCharsets.UTF_8));
    }
}
