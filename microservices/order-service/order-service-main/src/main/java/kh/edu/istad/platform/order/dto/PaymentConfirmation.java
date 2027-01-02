package kh.edu.istad.platform.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PaymentConfirmation(
        @NotBlank @Size(max = 64) String paymentId,
        @NotNull BigDecimal amount,
        @NotNull @Pattern(regexp = "USD") String currency
) {}
