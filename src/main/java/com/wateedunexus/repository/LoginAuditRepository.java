package com.wateedunexus.repository;

import com.wateedunexus.model.LoginAudit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface LoginAuditRepository extends JpaRepository<LoginAudit, Long> {

    // Each nullable param is explicitly cast: left bare, a parameter that's only ever compared
    // via "IS NULL" gives Postgres' wire protocol no type to infer for its first occurrence —
    // "could not determine data type of parameter $1" — even though Hibernate knows the type
    // from the entity mapping used a few tokens later.
    @Query("""
            SELECT a FROM LoginAudit a
            WHERE (cast(:from as timestamp) IS NULL OR a.createdAt >= :from)
              AND (cast(:to as timestamp) IS NULL OR a.createdAt <= :to)
              AND (cast(:email as string) IS NULL OR LOWER(a.userEmail) LIKE LOWER(CONCAT('%', :email, '%')))
              AND (cast(:schoolId as long) IS NULL OR a.schoolId = :schoolId)
            ORDER BY a.createdAt DESC
            """)
    List<LoginAudit> search(@Param("from") Instant from, @Param("to") Instant to,
                            @Param("email") String email, @Param("schoolId") Long schoolId,
                            Pageable pageable);
}
