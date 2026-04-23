package com.storify.repository.tenant;

import com.storify.entity.tenant.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
