package com.wateedunexus.security;

/**
 * Holds the current request's school id (thread-local — the app runs on a plain servlet
 * thread pool, so this must be cleared at the end of every request to avoid leaking one
 * caller's tenant into the next request served by the same pooled thread).
 *
 * Populated by {@link JwtAuthFilter} from the caller's JWT (or, for SUPERADMIN, from the
 * X-School-Id header); read by {@link TenantIdentifierResolver} to scope every
 * {@code @TenantId}-annotated entity query/insert to the right school.
 */
public final class TenantContext {

    private static final ThreadLocal<Long> CURRENT = new ThreadLocal<>();

    private TenantContext() {}

    public static void set(Long schoolId) {
        CURRENT.set(schoolId);
    }

    public static Long currentSchoolId() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
