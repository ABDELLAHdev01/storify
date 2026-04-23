package com.storify.controller;

import com.storify.config.multitenancy.TenantContext;
import com.storify.dto.auth.LoginRequest;
import com.storify.dto.auth.LoginResponse;
import com.storify.dto.auth.MeResponse;
import com.storify.dto.auth.SignupRequest;
import com.storify.entity.master.TenantEntity;
import com.storify.entity.master.UserEntity;
import com.storify.exception.NotFoundException;
import com.storify.repository.master.TenantRepository;
import com.storify.repository.master.UserRepository;
import com.storify.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;

    public AuthController(AuthService authService, UserRepository userRepository, TenantRepository tenantRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest req) {
        authService.signup(req);
        return ResponseEntity.ok(Map.of(
                "message", "Tenant created",
                "subdomain", req.subdomain()));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/me")
    public MeResponse me(Authentication authentication) {
        String email = (String) authentication.getPrincipal();
        String tenantSub = TenantContext.getTenant();
        TenantEntity tenant = tenantRepository.findBySubdomain(tenantSub)
                .orElseThrow(() -> new NotFoundException("Tenant not found"));
        UserEntity user = userRepository.findByEmailAndTenantId(email, tenant.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));
        return new MeResponse(user.getId(), user.getEmail(), tenant.getSubdomain(), user.getRole());
    }
}
