package com.wateedunexus.repository;

import com.wateedunexus.model.BackupSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BackupScheduleRepository extends JpaRepository<BackupSchedule, Long> {
}
