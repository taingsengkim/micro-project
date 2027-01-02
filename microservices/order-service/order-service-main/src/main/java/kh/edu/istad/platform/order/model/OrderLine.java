package kh.edu.istad.platform.order.model;

import java.math.BigDecimal;
import java.util.UUID;

/** A cart item with the price read from the database. */
public record OrderLine(UUID productId, int quantity, BigDecimal price, UUID businessId) {
    public BigDecimal subtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
