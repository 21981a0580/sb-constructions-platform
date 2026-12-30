package com.sbconstructions.repository;

import com.sbconstructions.entity.ServiceOffering;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, UUID> {
    List<ServiceOffering> findByPublishedTrueOrderByDisplayOrderAsc();
    List<ServiceOffering> findAllByOrderByDisplayOrderAsc();
    Optional<ServiceOffering> findBySlug(String slug);
}
