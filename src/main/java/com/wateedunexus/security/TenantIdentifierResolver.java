package com.wateedunexus.security;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/**
 * Tells Hibernate which school id (see {@link com.wateedunexus.model.School}) to use for
 * every {@code @TenantId}-annotated entity on the current thread. Hibernate calls this
 * whenever it opens a Session — automatically appending "school_id = :tenant" to every
 * query and stamping new rows with it, so entities like {@code Student} or {@code Grade}
 * never need per-query tenant filtering by hand.
 */
@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<Long> {

    /**
     * Sentinel returned when no tenant is resolvable (no request in flight — e.g. a
     * SUPERADMIN who hasn't picked a school yet). Matches no real row (schools start at 1),
     * so unscoped access fails closed (empty results) instead of leaking or crashing.
     */
    public static final Long NONE = 0L;

    @Override
    public Long resolveCurrentTenantIdentifier() {
        Long id = TenantContext.currentSchoolId();
        return id != null ? id : NONE;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
