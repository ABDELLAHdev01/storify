package com.storify.repository.master;

import com.storify.entity.master.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmailAndTenantId(String email, Long tenantId);
}
