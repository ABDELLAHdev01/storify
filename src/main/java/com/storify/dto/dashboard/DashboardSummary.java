package com.storify.dto.dashboard;

import java.math.BigDecimal;

public record DashboardSummary(
        BigDecimal totalSales,
        long numberOfSales,
        long stockItems
) {}
