package com.storify.dto.invoice;

import java.time.LocalDateTime;

public record InvoiceResponse(Long id, Long saleId, String invoiceNumber, LocalDateTime createdAt) {}
