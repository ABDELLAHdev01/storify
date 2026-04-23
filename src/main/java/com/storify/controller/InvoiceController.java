package com.storify.controller;

import com.storify.dto.invoice.InvoiceResponse;
import com.storify.service.InvoiceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/invoices")
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) { this.service = service; }

    @PostMapping("/generate/{saleId}")
    public InvoiceResponse generate(@PathVariable Long saleId) { return service.generate(saleId); }

    @GetMapping
    public List<InvoiceResponse> list() { return service.list(); }

    @GetMapping("/{id}")
    public InvoiceResponse get(@PathVariable Long id) { return service.get(id); }
}
