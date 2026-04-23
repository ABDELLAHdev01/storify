package com.storify.service;

import com.storify.dto.dashboard.DashboardSummary;
import com.storify.repository.tenant.ProductRepository;
import com.storify.repository.tenant.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(value = "tenantTransactionManager", readOnly = true)
public class DashboardService {

    private final SaleRepository saleRepo;
    private final ProductRepository productRepo;

    public DashboardService(SaleRepository saleRepo, ProductRepository productRepo) {
        this.saleRepo = saleRepo;
        this.productRepo = productRepo;
    }

    public DashboardSummary summary() {
        BigDecimal totalSales = saleRepo.sumTotalAmount();
        if (totalSales == null) totalSales = BigDecimal.ZERO;
        long numberOfSales = saleRepo.countAll();
        long stockItems = productRepo.sumStockQuantity();
        return new DashboardSummary(totalSales, numberOfSales, stockItems);
    }
}
