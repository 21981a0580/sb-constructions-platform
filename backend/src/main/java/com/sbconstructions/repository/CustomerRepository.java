package com.sbconstructions.repository;

import com.sbconstructions.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    List<Customer> findByDeletedFalseOrderByCreatedAtDesc();
    Optional<Customer> findByIdAndDeletedFalse(UUID id);
    Optional<Customer> findByUserIdAndDeletedFalse(UUID userId);
    Optional<Customer> findByEmailIgnoreCaseAndDeletedFalse(String email);
    boolean existsByEmailIgnoreCaseAndDeletedFalse(String email);
    long countByDeletedFalse();
}
