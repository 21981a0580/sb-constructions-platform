package com.sbconstructions.repository;

import com.sbconstructions.entity.Quotation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuotationRepository extends JpaRepository<Quotation, UUID> {
    List<Quotation> findAllByOrderByCreatedAtDesc();
    List<Quotation> findByCustomerIdAndSharedWithCustomerTrueOrderByCreatedAtDesc(UUID customerId);
    Optional<Quotation> findByIdAndCustomerIdAndSharedWithCustomerTrue(UUID id, UUID customerId);
    long countByStatusIn(List<String> statuses);
}
