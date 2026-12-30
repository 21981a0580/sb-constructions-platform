package com.sbconstructions.repository;

import com.sbconstructions.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    List<Employee> findByDeletedFalseOrderByCreatedAtDesc();
    List<Employee> findByDeletedFalseAndStatusIgnoreCaseOrderByFullNameAsc(String status);
    Optional<Employee> findByIdAndDeletedFalse(UUID id);
    boolean existsByEmailIgnoreCaseAndDeletedFalse(String email);
    long countByDeletedFalse();
}
