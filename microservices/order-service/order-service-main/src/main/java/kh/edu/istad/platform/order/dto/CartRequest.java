package kh.edu.istad.platform.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CartRequest(@NotEmpty @Size(max = 50) List<@NotNull @Valid CartItem> items) {}
