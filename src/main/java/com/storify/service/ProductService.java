package com.storify.service;

import com.storify.dto.product.ProductRequest;
import com.storify.dto.product.ProductResponse;
import com.storify.entity.tenant.Product;
import com.storify.exception.NotFoundException;
import com.storify.mapper.ProductMapper;
import com.storify.repository.tenant.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional("tenantTransactionManager")
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) { this.repo = repo; }

    public ProductResponse create(ProductRequest req) {
        Product saved = repo.save(ProductMapper.toEntity(req));
        return ProductMapper.toResponse(saved);
    }

    @Transactional(value = "tenantTransactionManager", readOnly = true)
    public List<ProductResponse> list() {
        return repo.findAll().stream().map(ProductMapper::toResponse).toList();
    }

    @Transactional(value = "tenantTransactionManager", readOnly = true)
    public ProductResponse get(Long id) {
        return ProductMapper.toResponse(findOrThrow(id));
    }

    public ProductResponse update(Long id, ProductRequest req) {
        Product p = findOrThrow(id);
        ProductMapper.update(p, req);
        return ProductMapper.toResponse(repo.save(p));
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) throw new NotFoundException("Product not found: " + id);
        repo.deleteById(id);
    }

    private Product findOrThrow(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }
}
