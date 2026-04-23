package com.storify.controller;

import com.storify.dto.customer.CustomerRequest;
import com.storify.dto.customer.CustomerResponse;
import com.storify.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) { this.service = service; }

    @PostMapping
    public CustomerResponse create(@Valid @RequestBody CustomerRequest req) { return service.create(req); }

    @GetMapping
    public List<CustomerResponse> list() { return service.list(); }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) { return service.get(id); }
}
