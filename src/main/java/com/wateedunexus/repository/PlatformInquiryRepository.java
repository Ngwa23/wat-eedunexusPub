package com.wateedunexus.repository;

import com.wateedunexus.model.PlatformInquiry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlatformInquiryRepository extends JpaRepository<PlatformInquiry, Long> {
    List<PlatformInquiry> findAllByOrderByCreatedAtDesc();
}
