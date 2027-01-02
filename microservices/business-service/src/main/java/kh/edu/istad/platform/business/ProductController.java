package kh.edu.istad.platform.business;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private static final BigDecimal MAX_PRICE = new BigDecimal("999999.99");
    // The business that owns the existing ISTAD products, used when a request names none.
    private static final UUID DEFAULT_BUSINESS = UUID.fromString("7e465573-893f-45f9-848f-8679f98967a9");

    private final JdbcClient db;

    public ProductController(JdbcClient db) {
        this.db = db;
    }

    private static final String CATALOG = """
        SELECT product_id AS id, business_id AS businessId, product_name AS name,
               product_price AS price, 'USD' AS currency, product_image_url AS imageUrl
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Product create(@RequestBody ProductInput input) {
        ProductInput product = validate(input);
        UUID id = UUID.randomUUID();
        db.sql("""
                INSERT INTO businesses (business_id, product_id, business_active, product_name, product_price,
                                        product_image_url)
                VALUES (:business, :id, true, :name, :price, :imageUrl)
                """)
                .param("business", product.businessId() == null ? DEFAULT_BUSINESS : product.businessId())
                .param("id", id).param("name", product.name()).param("price", product.price())
                .param("imageUrl", product.imageUrl(), Types.VARCHAR).update();
        return get(id);
    }

    /** Replaces the name, price and image link. Existing orders keep the price they were placed with. */
    @PutMapping("/{id}")
    Product update(@PathVariable UUID id, @RequestBody ProductInput input) {
        ProductInput product = validate(input);
        db.sql("""
                UPDATE businesses
                SET product_name = :name, product_price = :price, product_image_url = :imageUrl
                WHERE product_id = :id AND business_active = true
                """)
                .param("name", product.name()).param("price", product.price())
                .param("imageUrl", product.imageUrl(), Types.VARCHAR).param("id", id).update();
        return get(id);
    }

    /** Hides the product from the store. The row stays, because earlier orders refer to it. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@PathVariable UUID id) {
        int removed = db.sql("""
                UPDATE businesses SET business_active = false WHERE product_id = :id AND business_active = true
                """).param("id", id).update();
        if (removed == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private static ProductInput validate(ProductInput product) {
        String name = product.name() == null ? "" : product.name().strip();
        if (name.isEmpty() || name.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must have 1 to 255 characters.");
        }
        BigDecimal price = product.price();
        if (price == null || price.signum() <= 0 || price.compareTo(MAX_PRICE) > 0
                || price.stripTrailingZeros().scale() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Price must be between 0.01 and 999999.99 with at most two decimals.");
        }
        String url = product.imageUrl();
        if (url != null && (url.length() > 500 || !url.matches("(https?://|/(?!/))\\S+"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Image URL must be a web address or a path starting with /, up to 500 characters.");
        }
        return new ProductInput(name, price, product.businessId(), url);
    }

    /** The business is used only when the product is created. */
    record ProductInput(String name, BigDecimal price, UUID businessId, String imageUrl) {}
    record Product(UUID id, UUID businessId, String name, BigDecimal price, String currency, String imageUrl) {}
}
