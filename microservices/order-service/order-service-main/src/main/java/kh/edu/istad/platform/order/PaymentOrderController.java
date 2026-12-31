package kh.edu.istad.platform.order;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
public class PaymentOrderController {
    private final DatabaseClient db;
    private final String paymentSecret;
    private final WebClient customers = WebClient.create("http://localhost:9091");

    public PaymentOrderController(DatabaseClient db, @Value("${ORDER_PAYMENT_SECRET}") String paymentSecret) {
        this.db = db;
        this.paymentSecret = paymentSecret;
    }

    @PostMapping("/api/orders")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Mono<OrderTotal> place(@AuthenticationPrincipal Jwt user, @RequestBody Cart cart) {
        if (cart.items() == null || cart.items().isEmpty() || cart.items().size() > 50 ||
                cart.items().stream().anyMatch(item -> item == null || item.productId() == null
                        || item.quantity() < 1 || item.quantity() > 99)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid cart");
        }
        if (cart.items().stream().map(Item::productId).distinct().count() != cart.items().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate products");
        }
        return customers.get().uri("/api/customers/me")
                .headers(headers -> headers.setBearerAuth(user.getTokenValue()))
                .retrieve().bodyToMono(Profile.class)
                .flatMap(profile -> Flux.fromIterable(cart.items()).concatMap(this::price)
                        .collectList().flatMap(lines -> save(user.getSubject(), profile, lines)));
    }

    private Mono<Line> price(Item item) {
        return db.sql("SELECT product_price,business_id FROM businesses WHERE product_id=:id AND business_active")
                .bind("id", item.productId())
                .map((row, meta) -> new Line(item, row.get("product_price", BigDecimal.class),
                        row.get("business_id", UUID.class))).one()
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown product")));
    }

    private Mono<OrderTotal> save(String username, Profile profile, List<Line> lines) {
        UUID id = UUID.randomUUID();
        BigDecimal total = lines.stream().map(Line::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return db.sql("""
                INSERT INTO orders (id,business_id,customer_id,checkout_username,order_status,price,tracking_id)
                VALUES (:id,:business,:customer,:username,'PENDING',:total,:tracking)
                """).bind("id", id).bind("business", lines.getFirst().businessId())
                .bind("customer", profile.id()).bind("username", username)
                .bind("total", total).bind("tracking", UUID.randomUUID()).fetch().rowsUpdated()
                .thenMany(Flux.fromIterable(lines).index().concatMap(pair -> {
                    Line line = pair.getT2();
                    return db.sql("""
                            INSERT INTO order_items (id,order_id,product_id,quantity,price,sub_total)
                            VALUES (:id,:orderId,:product,:quantity,:price,:subtotal)
                            """).bind("id", pair.getT1().intValue()+1).bind("orderId", id)
                            .bind("product", line.item().productId()).bind("quantity", line.item().quantity())
                            .bind("price", line.price()).bind("subtotal", line.subtotal()).fetch().rowsUpdated();
                })).then(Mono.just(new OrderTotal(id, total, "USD", "PENDING")));
    }

    @GetMapping("/api/orders/{id}")
    public Mono<OrderTotal> getOrder(@PathVariable UUID id, @AuthenticationPrincipal Jwt user) {
        return db.sql("SELECT price,order_status FROM orders WHERE id=:id AND checkout_username=:username")
                .bind("id", id).bind("username", user.getSubject())
                .map((row, meta) -> new OrderTotal(id, row.get("price", BigDecimal.class), "USD",
                        row.get("order_status", String.class))).one()
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    @PostMapping("/internal/orders/{id}/paid")
    public Mono<Void> paid(@PathVariable UUID id, @RequestHeader("X-Payment-Secret") String secret,
                           @RequestBody Confirmation confirmation) {
        if (paymentSecret.isBlank() || !MessageDigest.isEqual(paymentSecret.getBytes(StandardCharsets.UTF_8),
                secret.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (!"USD".equals(confirmation.currency()) || confirmation.paymentId() == null ||
                confirmation.amount() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return db.sql("""
                UPDATE orders SET order_status='PAID', payment_id=:paymentId
                WHERE id=:id AND price=:price AND
                (order_status='PENDING' OR (order_status='PAID' AND payment_id=:paymentId))
                """).bind("id", id).bind("price", confirmation.amount())
                .bind("paymentId", confirmation.paymentId()).fetch().rowsUpdated()
                .flatMap(count -> count == 1 ? Mono.empty() :
                        Mono.error(new ResponseStatusException(HttpStatus.CONFLICT)));
    }

    record Cart(List<Item> items) {}
    record Item(UUID productId, int quantity) {}
    record Profile(UUID id) {}
    record Line(Item item, BigDecimal price, UUID businessId) {
        BigDecimal subtotal() { return price.multiply(BigDecimal.valueOf(item.quantity())); }
    }
    record OrderTotal(UUID id, BigDecimal price, String currency, String orderStatus) {}
    record Confirmation(String paymentId, BigDecimal amount, String currency) {}
}
