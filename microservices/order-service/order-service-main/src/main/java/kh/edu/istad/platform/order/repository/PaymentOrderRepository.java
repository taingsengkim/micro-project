package kh.edu.istad.platform.order.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import kh.edu.istad.platform.order.dto.CartItem;
import kh.edu.istad.platform.order.dto.OrderResponse;
import kh.edu.istad.platform.order.model.OrderLine;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** SQL for the orders that the store places and the payment service confirms. */
@Repository
@RequiredArgsConstructor
public class PaymentOrderRepository {
    private static final String CURRENCY = "USD";

    private final DatabaseClient db;

    /** Empty when the product does not exist or was removed from the store. */
    public Mono<OrderLine> findPrice(CartItem item) {
        return db.sql("SELECT product_price, business_id FROM businesses WHERE product_id = :id AND business_active")
                .bind("id", item.productId())
                .map((row, meta) -> new OrderLine(item.productId(), item.quantity(),
                        row.get("product_price", BigDecimal.class), row.get("business_id", UUID.class)))
                .one();
    }

    public Mono<OrderResponse> insert(String username, UUID customerId, List<OrderLine> lines) {
        UUID id = UUID.randomUUID();
        BigDecimal total = lines.stream().map(OrderLine::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return db.sql("""
                INSERT INTO orders (id, business_id, customer_id, checkout_username, order_status, price, tracking_id)
                VALUES (:id, :business, :customer, :username, 'PENDING', :total, :tracking)
                """)
                .bind("id", id).bind("business", lines.getFirst().businessId())
                .bind("customer", customerId).bind("username", username)
                .bind("total", total).bind("tracking", UUID.randomUUID())
                .fetch().rowsUpdated()
                .thenMany(Flux.fromIterable(lines).index()
                        .concatMap(line -> insertLine(id, line.getT1().intValue() + 1, line.getT2())))
                .then(Mono.just(new OrderResponse(id, total, CURRENCY, "PENDING")));
    }

    private Mono<Long> insertLine(UUID orderId, int number, OrderLine line) {
        return db.sql("""
                INSERT INTO order_items (id, order_id, product_id, quantity, price, sub_total)
                VALUES (:id, :orderId, :product, :quantity, :price, :subtotal)
                """)
                .bind("id", number).bind("orderId", orderId)
                .bind("product", line.productId()).bind("quantity", line.quantity())
                .bind("price", line.price()).bind("subtotal", line.subtotal())
                .fetch().rowsUpdated();
    }

    /** Customers can read only their own orders. */
    public Mono<OrderResponse> find(UUID id, String username) {
        return db.sql("SELECT price, order_status FROM orders WHERE id = :id AND checkout_username = :username")
                .bind("id", id).bind("username", username)
                .map((row, meta) -> new OrderResponse(id, row.get("price", BigDecimal.class), CURRENCY,
                        row.get("order_status", String.class)))
                .one();
    }

    /** Returns false when the amount is wrong or another payment already paid the order. */
    public Mono<Boolean> markPaid(UUID id, String paymentId, BigDecimal amount) {
        return db.sql("""
                UPDATE orders SET order_status = 'PAID', payment_id = :paymentId
                WHERE id = :id AND price = :amount
                  AND (order_status = 'PENDING' OR (order_status = 'PAID' AND payment_id = :paymentId))
                """)
                .bind("id", id).bind("amount", amount).bind("paymentId", paymentId)
                .fetch().rowsUpdated().map(count -> count == 1);
    }
}
