package com.wateedunexus.controller;

import com.wateedunexus.model.Identifiable;
import com.wateedunexus.model.TenantOwned;
import com.wateedunexus.security.TenantContext;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static com.wateedunexus.config.CacheNames.*;

/**
 * Generic CRUD controller. Subclasses just wire a repository and a base path.
 * Update uses full-replace semantics (id from the path is applied to the body).
 *
 * Tenant isolation: {@code list()} relies on Hibernate's @TenantId auto-filtering every
 * findAll()/derived-query call — verified correct. Every id-based lookup (get/update/delete)
 * does NOT rely on that: JpaRepository#findById (and #deleteById, which loads-then-deletes
 * internally) was verified, by hand, to load a row belonging to ANY school regardless of the
 * caller's tenant — so those go through {@link #ownedOrThrow} instead, which checks the
 * loaded row's schoolId against the caller's tenant itself and 404s on a mismatch, same as a
 * genuinely nonexistent id.
 */
public abstract class AbstractCrudController<T extends Identifiable & TenantOwned> {

    protected final JpaRepository<T, Long> repository;

    protected AbstractCrudController(JpaRepository<T, Long> repository) {
        this.repository = repository;
    }

    /** Loads a row by id and confirms it belongs to the caller's current tenant, or 404s. */
    protected T ownedOrThrow(Long id) {
        T entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + id));
        Long tenant = TenantContext.currentSchoolId();
        if (tenant == null || !tenant.equals(entity.getSchoolId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + id);
        }
        return entity;
    }

    protected Long requireTenant() {
        Long tenant = TenantContext.currentSchoolId();
        if (tenant == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Select a school first (X-School-Id header).");
        }
        return tenant;
    }

    @GetMapping
    // Keyed by tenant too: entities are already scoped per-school by Hibernate (@TenantId), but
    // the Redis cache sits in front of that — without the school id in the key, one school's
    // cached list would be served straight back to another school's request.
    @Cacheable(cacheNames = ENTITY_LISTS,
            key = "#root.targetClass.simpleName + ':' + T(com.wateedunexus.security.TenantContext).currentSchoolId()")
    public List<T> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public T get(@PathVariable Long id) {
        return ownedOrThrow(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @CacheEvict(cacheNames = { ENTITY_LISTS, STATS, REPORT_CARDS }, allEntries = true)
    public T create(@RequestBody T body) {
        body.setId(null);
        body.setSchoolId(requireTenant());
        return repository.save(body);
    }

    @PutMapping("/{id}")
    @CacheEvict(cacheNames = { ENTITY_LISTS, STATS, REPORT_CARDS }, allEntries = true)
    public T update(@PathVariable Long id, @RequestBody T body) {
        T existing = ownedOrThrow(id);
        body.setId(id);
        body.setSchoolId(existing.getSchoolId());
        return repository.save(body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @CacheEvict(cacheNames = { ENTITY_LISTS, STATS, REPORT_CARDS }, allEntries = true)
    public void delete(@PathVariable Long id) {
        ownedOrThrow(id);
        repository.deleteById(id);
    }
}
