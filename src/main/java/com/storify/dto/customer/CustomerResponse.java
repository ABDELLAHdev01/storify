package com.storify.dto.customer;

import java.time.LocalDateTime;

public record CustomerResponse(Long id, String name, String phone, String address, LocalDateTime createdAt) {}
