package com.wateedunexus.repository;

import com.wateedunexus.model.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStudentIdAndTerm(Long studentId, String term);
    List<Grade> findByStudentId(Long studentId);
}
