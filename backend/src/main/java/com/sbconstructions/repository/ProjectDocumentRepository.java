package com.sbconstructions.repository;

import com.sbconstructions.entity.ProjectDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ProjectDocumentRepository extends JpaRepository<ProjectDocument, UUID> {
    List<ProjectDocument> findByProjectIdOrderByCreatedAtDesc(UUID projectId);
    List<ProjectDocument> findByProjectIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(UUID projectId);
    List<ProjectDocument> findByProjectCustomerIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(UUID customerId);
}
