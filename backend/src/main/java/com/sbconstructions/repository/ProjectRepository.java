package com.sbconstructions.repository;

import com.sbconstructions.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByDeletedFalseOrderByCreatedAtDesc();
    List<Project> findByCustomerIdAndDeletedFalseOrderByCreatedAtDesc(UUID customerId);
    Optional<Project> findByIdAndDeletedFalse(UUID id);
    Optional<Project> findByIdAndCustomerIdAndDeletedFalse(UUID id, UUID customerId);
    long countByDeletedFalse();
    long countByDeletedFalseAndStatusIgnoreCase(String status);
}
