package kh.edu.istad.platform.business.service;

import kh.edu.istad.platform.business.dto.ProductRequest;
import kh.edu.istad.platform.business.dto.ProductResponse;
import kh.edu.istad.platform.business.exception.ProductNotFoundException;
import kh.edu.istad.platform.business.repository.ProductRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Product rules. */
@Service
@RequiredArgsConstructor
public class ProductService {
    // The business that owns the existing ISTAD products, used when a request names none.
    private static final UUID DEFAULT_BUSINESS = UUID.fromString("7e465573-893f-45f9-848f-8679f98967a9");

    private final ProductRepository repository;

    public List<ProductResponse> list() {
        return repository.findAllActive();
    }

    public ProductResponse get(UUID id) {
        return repository.findActive(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public ProductResponse create(ProductRequest request) {
        UUID businessId = request.businessId() == null ? DEFAULT_BUSINESS : request.businessId();
        return repository.insert(UUID.randomUUID(), businessId, request);
    }

    /** Replaces the name, price and image link. Existing orders keep the price they were placed with. */
    public ProductResponse update(UUID id, ProductRequest request) {
        return repository.update(id, request).orElseThrow(() -> new ProductNotFoundException(id));
    }

    /** Hides the product from the store. The row stays, because earlier orders refer to it. */
    public void remove(UUID id) {
        if (!repository.deactivate(id)) {
            throw new ProductNotFoundException(id);
        }
    }
}
