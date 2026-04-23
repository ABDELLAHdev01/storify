package com.storify.config.security;

import com.storify.config.multitenancy.TenantContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT filter:
 *  1. parses Authorization: Bearer <jwt>
 *  2. extracts tenant claim and CRITICAL: validates it matches TenantContext (subdomain)
 *  3. sets SecurityContext authentication
 *
 * Runs AFTER TenantFilter.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }
        String token = header.substring(7);
        try {
            Claims claims = jwtService.parse(token);
            String jwtTenant = claims.get("tenant", String.class);
            String ctxTenant = TenantContext.getTenant();

            // CRITICAL tenant isolation rule (AUTHENTICATION & SECURITY §10)
            if (jwtTenant == null || (ctxTenant != null && !jwtTenant.equalsIgnoreCase(ctxTenant))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Tenant mismatch");
                return;
            }
            // Ensure TenantContext is set (e.g. calls via X-Tenant-less host)
            if (ctxTenant == null) {
                TenantContext.setTenant(jwtTenant);
            }

            String email = claims.getSubject();
            String role = claims.get("role", String.class);
            var auth = new UsernamePasswordAuthenticationToken(
                    email, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + (role == null ? "USER" : role))));
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);

        } catch (JwtException | IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
            return;
        }
        chain.doFilter(request, response);
    }
}
