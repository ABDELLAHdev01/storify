package com.storify.repository.tenant;

import com.storify.entity.tenant.Sale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @org.springframework.data.jpa.repository.Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s")
    BigDecimal sumTotalAmount();

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(s) FROM Sale s")
    long countAll();
}
