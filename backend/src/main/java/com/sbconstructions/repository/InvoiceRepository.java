package com.sbconstructions.repository;

import com.sbconstructions.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
    List<Invoice> findAllByOrderByCreatedAtDesc();
    List<Invoice> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
    Optional<Invoice> findByIdAndCustomerId(UUID id, UUID customerId);
}
