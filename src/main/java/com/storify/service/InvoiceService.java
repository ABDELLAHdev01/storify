package com.storify.service;

import com.storify.dto.invoice.InvoiceResponse;
import com.storify.entity.tenant.Invoice;
import com.storify.exception.BadRequestException;
import com.storify.exception.NotFoundException;
import com.storify.repository.tenant.InvoiceRepository;
import com.storify.repository.tenant.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional("tenantTransactionManager")
public class InvoiceService {

    private final InvoiceRepository invoiceRepo;
    private final SaleRepository saleRepo;

    public InvoiceService(InvoiceRepository invoiceRepo, SaleRepository saleRepo) {
        this.invoiceRepo = invoiceRepo;
        this.saleRepo = saleRepo;
    }

    public InvoiceResponse generate(Long saleId) {
        if (!saleRepo.existsById(saleId)) {
            throw new NotFoundException("Sale not found: " + saleId);
        }
        if (invoiceRepo.existsBySaleId(saleId)) {
            throw new BadRequestException("Invoice already exists for sale " + saleId);
        }
        Invoice inv = new Invoice();
        inv.setSaleId(saleId);
        inv.setInvoiceNumber(generateNumber());
        return toDto(invoiceRepo.save(inv));
    }

    @Transactional(value = "tenantTransactionManager", readOnly = true)
    public List<InvoiceResponse> list() {
        return invoiceRepo.findAll().stream().map(InvoiceService::toDto).toList();
    }

    @Transactional(value = "tenantTransactionManager", readOnly = true)
    public InvoiceResponse get(Long id) {
        return toDto(invoiceRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Invoice not found: " + id)));
    }

    private static String generateNumber() {
        return "INV-" + LocalDate.now().getYear() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    static InvoiceResponse toDto(Invoice i) {
        return new InvoiceResponse(i.getId(), i.getSaleId(), i.getInvoiceNumber(), i.getCreatedAt());
    }
}
