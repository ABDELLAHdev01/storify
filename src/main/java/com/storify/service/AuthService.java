package com.storify.service;

import com.storify.config.multitenancy.TenantContext;
import com.storify.config.security.JwtService;
import com.storify.dto.auth.LoginRequest;
import com.storify.dto.auth.LoginResponse;
import com.storify.dto.auth.SignupRequest;
import com.storify.entity.master.TenantEntity;
import com.storify.entity.master.UserEntity;
import com.storify.exception.BadRequestException;
import com.storify.provisioning.TenantProvisioningService;
import com.storify.repository.master.TenantRepository;
import com.storify.repository.master.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final TenantProvisioningService provisioningService;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(TenantProvisioningService provisioningService,
                       TenantRepository tenantRepository,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.provisioningService = provisioningService;
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public void signup(SignupRequest req) {
        provisioningService.createTenant(
                req.businessName(), req.subdomain(), req.email(), req.password());
    }

    public LoginResponse login(LoginRequest req) {
        String tenantSub = TenantContext.getTenant();
        if (tenantSub == null || tenantSub.isBlank()) {
            throw new BadRequestException("Tenant not resolved. Use <subdomain>.storify.ma or X-Tenant header.");
        }
        TenantEntity tenant = tenantRepository.findBySubdomain(tenantSub)
                .orElseThrow(() -> new BadRequestException("Unknown tenant: " + tenantSub));

        UserEntity user = userRepository.findByEmailAndTenantId(req.email(), tenant.getId())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new BadRequestException("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), tenant.getSubdomain(), user.getRole());
        return new LoginResponse(token, tenant.getSubdomain());
    }
}
