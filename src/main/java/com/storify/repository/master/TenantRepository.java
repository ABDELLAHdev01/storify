package com.storify.repository.master;

import com.storify.entity.master.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TenantRepository extends JpaRepository<TenantEntity, Long> {
    Optional<TenantEntity> findBySubdomain(String subdomain);
    boolean existsBySubdomain(String subdomain);
}
