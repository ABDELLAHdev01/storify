package com.storify.config.multitenancy;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/**
 * Tells Hibernate which tenant is active for the current thread.
 */
@Component
public class CurrentTenantIdentifierResolverImpl
        implements CurrentTenantIdentifierResolver<String> {

    /**
     * Used only during EMF bootstrap / schema validation when no tenant is set.
     * Any existing tenant DB would do; we keep bootstrap simple with a sentinel.
     */
    private static final String BOOTSTRAP_TENANT = "__bootstrap__";

    @Override
    public String resolveCurrentTenantIdentifier() {
        String t = TenantContext.getTenant();
        return t != null ? t : BOOTSTRAP_TENANT;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
