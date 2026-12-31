package kh.edu.istad.platform.business;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final JdbcClient db;

    public ProductController(JdbcClient db) {
        this.db = db;
    }

    private static final String CATALOG = """
        SELECT product_id AS id, business_id AS businessId, product_name AS name,
               product_price AS price, 'USD' AS currency
        FROM businesses WHERE business_active = true
        """;

    @GetMapping
    List<Product> list() {
        return db.sql(CATALOG + " ORDER BY product_name").query(Product.class).list();
    }

    @GetMapping("/{id}")
    Product get(@PathVariable UUID id) {
        return db.sql(CATALOG + " AND product_id = :id").param("id", id).query(Product.class)
                .optional().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    record Product(UUID id, UUID businessId, String name, BigDecimal price, String currency) {}
}
