package com.sbconstructions.repository;

import com.sbconstructions.entity.ProjectAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ProjectAssignmentRepository extends JpaRepository<ProjectAssignment, UUID> {
    List<ProjectAssignment> findByProjectId(UUID projectId);
    List<ProjectAssignment> findByEmployeeId(UUID employeeId);
    boolean existsByProjectIdAndEmployeeId(UUID projectId, UUID employeeId);
    void deleteByProjectIdAndEmployeeId(UUID projectId, UUID employeeId);
}
