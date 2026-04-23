package com.storify.repository.tenant;

import com.storify.entity.tenant.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findBySaleId(Long saleId);
    boolean existsBySaleId(Long saleId);
}
