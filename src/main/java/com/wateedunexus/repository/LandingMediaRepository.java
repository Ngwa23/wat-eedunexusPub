package com.wateedunexus.repository;

import com.wateedunexus.model.LandingMedia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LandingMediaRepository extends JpaRepository<LandingMedia, Long> {
    List<LandingMedia> findAllByOrderBySortOrderAscIdAsc();
}
