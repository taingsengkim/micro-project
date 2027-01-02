package kh.edu.istad.platform.business.controller;

import kh.edu.istad.platform.business.dto.ProductRequest;
import kh.edu.istad.platform.business.dto.ProductResponse;
import kh.edu.istad.platform.business.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** HTTP only: reads the request, calls the service and returns the response. */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService products;

    @GetMapping
    List<ProductResponse> list() {
        return products.list();
    }

    @GetMapping("/{id}")
    ProductResponse get(@PathVariable UUID id) {
        return products.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return products.create(request);
    }

    @PutMapping("/{id}")
    ProductResponse update(@PathVariable UUID id, @Valid @RequestBody ProductRequest request) {
        return products.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@PathVariable UUID id) {
        products.remove(id);
    }
}
