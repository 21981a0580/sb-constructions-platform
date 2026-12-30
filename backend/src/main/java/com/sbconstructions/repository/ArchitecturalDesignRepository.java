package com.sbconstructions.repository;

import com.sbconstructions.entity.ArchitecturalDesign;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ArchitecturalDesignRepository extends JpaRepository<ArchitecturalDesign, UUID> {
    List<ArchitecturalDesign> findByProjectIdOrderByCreatedAtDesc(UUID projectId);
    List<ArchitecturalDesign> findByProjectIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(UUID projectId);
    List<ArchitecturalDesign> findByProjectCustomerIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(UUID customerId);
    List<ArchitecturalDesign> findAllByOrderByCreatedAtDesc();
}
