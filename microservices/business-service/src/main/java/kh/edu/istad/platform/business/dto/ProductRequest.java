package kh.edu.istad.platform.business.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

/** Details sent when creating or updating a product. The business is used only when creating. */
public record ProductRequest(
        @NotBlank @Size(max = 255) String name,
        @NotNull @DecimalMin("0.01") @Digits(integer = 6, fraction = 2) BigDecimal price,
        UUID businessId,
        @Size(max = 500)
        @Pattern(regexp = "(https?://|/(?!/))\\S+", message = "must be a web address or a path starting with /")
        String imageUrl
) {
    public ProductRequest {
        name = name == null ? null : name.strip();
    }
}
