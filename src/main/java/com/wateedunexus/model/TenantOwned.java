package com.wateedunexus.model;

/**
 * Implemented by every tenant-owned entity (alongside its @TenantId-annotated schoolId field).
 *
 * Hibernate's @TenantId auto-filters JPQL/Criteria queries (findAll, derived finders like
 * findByStudentId) — verified working. It does NOT, however, filter single-row lookups by
 * primary key (JpaRepository#findById, and by extension #deleteById, which loads-then-deletes)
 * — verified NOT working, the hard way, in manual cross-tenant testing. So every id-based
 * lookup of a TenantOwned entity must explicitly check getSchoolId() against the caller's
 * tenant itself; see AbstractCrudController#ownedOrThrow for the shared implementation.
 */
public interface TenantOwned {
    Long getSchoolId();
    void setSchoolId(Long schoolId);
}
