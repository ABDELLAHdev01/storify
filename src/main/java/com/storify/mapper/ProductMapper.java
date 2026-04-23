package com.storify.mapper;

import com.storify.dto.product.ProductRequest;
import com.storify.dto.product.ProductResponse;
import com.storify.entity.tenant.Product;

public final class ProductMapper {
    private ProductMapper() {}

    public static Product toEntity(ProductRequest req) {
        Product p = new Product();
        p.setName(req.name());
        p.setDescription(req.description());
        p.setPrice(req.price());
        p.setStockQuantity(req.stockQuantity());
        return p;
    }

    public static void update(Product p, ProductRequest req) {
        p.setName(req.name());
        p.setDescription(req.description());
        p.setPrice(req.price());
        p.setStockQuantity(req.stockQuantity());
    }

    public static ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(),
                p.getPrice(), p.getStockQuantity(), p.getCreatedAt());
    }
}
