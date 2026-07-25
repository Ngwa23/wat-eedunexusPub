package com.wateedunexus.repository;

import com.wateedunexus.model.StoredBackup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoredBackupRepository extends JpaRepository<StoredBackup, Long> {
    List<StoredBackup> findAllByOrderByCreatedAtDesc();
}
