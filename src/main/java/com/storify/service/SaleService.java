package com.storify.service;

import com.storify.dto.sale.SaleRequest;
import com.storify.dto.sale.SaleResponse;
import com.storify.entity.tenant.*;
import com.storify.exception.BadRequestException;
import com.storify.exception.NotFoundException;
import com.storify.repository.tenant.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Sales service — per API DESIGN §9:
 *   Controller → SaleService →
 *     check stock → create sale → create items → update stock → (invoice generated separately)
 */
@Service
@Transactional("tenantTransactionManager")
public class SaleService {

    private final SaleRepository saleRepo;
    private final ProductRepository productRepo;
    private final CustomerRepository customerRepo;
    private final StockMovementRepository stockRepo;

    public SaleService(SaleRepository saleRepo,
                       ProductRepository productRepo,
                       CustomerRepository customerRepo,
                       StockMovementRepository stockRepo) {
        this.saleRepo = saleRepo;
        this.productRepo = productRepo;
        this.customerRepo = customerRepo;
        this.stockRepo = stockRepo;
    }

    public SaleResponse create(SaleRequest req) {
        if (req.customerId() != null && !customerRepo.existsById(req.customerId())) {
            throw new NotFoundException("Customer not found: " + req.customerId());
        }

        Sale sale = new Sale();
        sale.setCustomerId(req.customerId());
        sale.setTotalAmount(BigDecimal.ZERO);

        BigDecimal total = BigDecimal.ZERO;
        for (SaleRequest.Item line : req.items()) {
            Product p = productRepo.findById(line.productId())
                    .orElseThrow(() -> new NotFoundException("Product not found: " + line.productId()));
            if (p.getStockQuantity() < line.quantity()) {
                throw new BadRequestException("Insufficient stock for product " + p.getId()
                        + " (have " + p.getStockQuantity() + ", need " + line.quantity() + ")");
            }

            // Decrement stock
            p.setStockQuantity(p.getStockQuantity() - line.quantity());
            productRepo.save(p);

            // Stock movement
            StockMovement mv = new StockMovement();
            mv.setProductId(p.getId());
            mv.setChangeQuantity(-line.quantity());
            mv.setType(StockMovement.Type.SALE);
            stockRepo.save(mv);

            // Sale item with price snapshot
            SaleItem item = new SaleItem();
            item.setSale(sale);
            item.setProductId(p.getId());
            item.setQuantity(line.quantity());
            item.setPrice(p.getPrice());
            sale.getItems().add(item);

            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }
        sale.setTotalAmount(total);

        Sale saved = saleRepo.save(sale);
        return toResponse(saved);
    }

    @Transactional(value = "tenantTransactionManager", readOnly = true)
    public List<SaleResponse> list() {
        return saleRepo.findAll().stream().map(SaleService::toResponse).toList();
    }

    @Transactional(value = "tenantTransactionManager", readOnly = true)
    public SaleResponse get(Long id) {
        return toResponse(saleRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Sale not found: " + id)));
    }

    static SaleResponse toResponse(Sale s) {
        List<SaleResponse.Item> items = s.getItems().stream()
                .map(i -> new SaleResponse.Item(i.getId(), i.getProductId(), i.getQuantity(), i.getPrice()))
                .toList();
        return new SaleResponse(s.getId(), s.getCustomerId(), s.getTotalAmount(), s.getCreatedAt(), items);
    }
}
