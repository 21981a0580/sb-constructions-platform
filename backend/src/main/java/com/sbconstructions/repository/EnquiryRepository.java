package com.sbconstructions.repository;

import com.sbconstructions.entity.Enquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface EnquiryRepository extends JpaRepository<Enquiry, UUID> {
    List<Enquiry> findAllByOrderByCreatedAtDesc();
    List<Enquiry> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
    long countByStatusIn(List<String> statuses);
}
