package kh.edu.istad.platform.business.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(UUID id, UUID businessId, String name, BigDecimal price, String currency, String imageUrl) {}
