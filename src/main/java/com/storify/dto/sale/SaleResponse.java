package com.storify.dto.sale;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(
        Long id,
        Long customerId,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        List<Item> items
) {
    public record Item(Long id, Long productId, Integer quantity, BigDecimal price) {}
}
