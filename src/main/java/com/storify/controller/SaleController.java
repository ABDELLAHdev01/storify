package com.storify.controller;

import com.storify.dto.sale.SaleRequest;
import com.storify.dto.sale.SaleResponse;
import com.storify.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sales")
public class SaleController {

    private final SaleService service;

    public SaleController(SaleService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<SaleResponse> create(@Valid @RequestBody SaleRequest req) {
        return ResponseEntity.ok(service.create(req));
    }

    @GetMapping
    public List<SaleResponse> list() { return service.list(); }

    @GetMapping("/{id}")
    public SaleResponse get(@PathVariable Long id) { return service.get(id); }
}
