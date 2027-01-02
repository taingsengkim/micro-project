package kh.edu.istad.platform.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderResponse(UUID id, BigDecimal price, String currency, String orderStatus) {}
