package com.storify.service;

import com.storify.dto.customer.CustomerRequest;
import com.storify.dto.customer.CustomerResponse;
import com.storify.entity.tenant.Customer;
import com.storify.exception.NotFoundException;
import com.storify.repository.tenant.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional("tenantTransactionManager")
public class CustomerService {

    private final CustomerRepository repo;

    public CustomerService(CustomerRepository repo) { this.repo = repo; }

    public CustomerResponse create(CustomerRequest req) {
        Customer c = new Customer();
        c.setName(req.name());
        c.setPhone(req.phone());
        c.setAddress(req.address());
        return toDto(repo.save(c));
    }

    @Transactional(value = "tenantTransactionManager", readOnly = true)
    public List<CustomerResponse> list() {
        return repo.findAll().stream().map(CustomerService::toDto).toList();
    }

    @Transactional(value = "tenantTransactionManager", readOnly = true)
    public CustomerResponse get(Long id) {
        return toDto(repo.findById(id).orElseThrow(() -> new NotFoundException("Customer not found: " + id)));
    }

    static CustomerResponse toDto(Customer c) {
        return new CustomerResponse(c.getId(), c.getName(), c.getPhone(), c.getAddress(), c.getCreatedAt());
    }
}
