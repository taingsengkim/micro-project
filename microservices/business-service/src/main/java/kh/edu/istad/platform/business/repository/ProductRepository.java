package kh.edu.istad.platform.business.repository;

import kh.edu.istad.platform.business.dto.ProductRequest;
import kh.edu.istad.platform.business.dto.ProductResponse;
import java.sql.Types;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The only class that reads and writes the businesses table. */
@Repository
@RequiredArgsConstructor
public class ProductRepository {
    private static final String COLUMNS = """
            product_id AS id, business_id AS businessId, product_name AS name,
            product_price AS price, 'USD' AS currency, product_image_url AS imageUrl
            """;

    private final JdbcClient db;

    public List<ProductResponse> findAllActive() {
        return db.sql("SELECT " + COLUMNS + " FROM businesses WHERE business_active = true ORDER BY product_name")
                .query(ProductResponse.class).list();
    }

    public Optional<ProductResponse> findActive(UUID id) {
        return db.sql("SELECT " + COLUMNS + " FROM businesses WHERE product_id = :id AND business_active = true")
                .param("id", id).query(ProductResponse.class).optional();
    }

    public ProductResponse insert(UUID id, UUID businessId, ProductRequest product) {
        return db.sql("""
                INSERT INTO businesses (business_id, product_id, business_active, product_name, product_price,
                                        product_image_url)
                VALUES (:businessId, :id, true, :name, :price, :imageUrl)
                RETURNING
                """ + COLUMNS)
                .param("businessId", businessId).param("id", id)
                .param("name", product.name()).param("price", product.price())
                .param("imageUrl", product.imageUrl(), Types.VARCHAR)
                .query(ProductResponse.class).single();
    }

    public Optional<ProductResponse> update(UUID id, ProductRequest product) {
        return db.sql("""
                UPDATE businesses
                SET product_name = :name, product_price = :price, product_image_url = :imageUrl
                WHERE product_id = :id AND business_active = true
                RETURNING
                """ + COLUMNS)
                .param("name", product.name()).param("price", product.price())
                .param("imageUrl", product.imageUrl(), Types.VARCHAR).param("id", id)
                .query(ProductResponse.class).optional();
    }

    /** Returns false when no active product has this ID. */
    public boolean deactivate(UUID id) {
        return db.sql("UPDATE businesses SET business_active = false WHERE product_id = :id AND business_active = true")
                .param("id", id).update() > 0;
    }
}
