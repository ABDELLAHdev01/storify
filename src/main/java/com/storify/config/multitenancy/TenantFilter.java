package com.storify.config.multitenancy;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Extracts the tenant (subdomain) from the Host header and populates TenantContext.
 *
 * Supports:
 *   - <tenant>.storify.ma  (production)
 *   - X-Tenant header      (local dev / Postman)
 *
 * Must run before the JWT filter so that authentication can be scoped by tenant.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class TenantFilter extends OncePerRequestFilter {

    @Value("${storify.root-domain}")
    private String rootDomain;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            String tenant = resolveTenant(request);
            if (tenant != null) {
                TenantContext.setTenant(tenant);
            }
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private String resolveTenant(HttpServletRequest req) {
        // 1. Header override (dev / Postman)
        String headerTenant = req.getHeader("X-Tenant");
        if (headerTenant != null && !headerTenant.isBlank()) {
            return headerTenant.trim().toLowerCase();
        }

        // 2. Subdomain extraction
        String host = req.getServerName();
        if (host == null || host.equalsIgnoreCase("localhost")) return null;

        // Strip the root domain suffix
        String rd = rootDomain == null ? "" : rootDomain.toLowerCase();
        host = host.toLowerCase();
        if (!rd.isEmpty() && host.endsWith("." + rd)) {
            return host.substring(0, host.length() - rd.length() - 1);
        }

        // Generic fallback: first label (host = "watcheslux.something")
        int dot = host.indexOf('.');
        return dot > 0 ? host.substring(0, dot) : null;
    }
}
