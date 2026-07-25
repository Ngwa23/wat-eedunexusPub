package com.wateedunexus.repository;

import com.wateedunexus.model.FeeScheduleLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeeScheduleLineRepository extends JpaRepository<FeeScheduleLine, Long> {
    List<FeeScheduleLine> findAllByOrderBySortOrderAscIdAsc();
}
