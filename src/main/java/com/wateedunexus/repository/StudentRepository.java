package com.wateedunexus.repository;

import com.wateedunexus.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);
    List<Student> findByGuardianId(Long guardianId);
    List<Student> findByClassNameIgnoreCase(String className);
}
