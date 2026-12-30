package com.sbconstructions.repository;

import com.sbconstructions.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    List<Payment> findAllByOrderByPaymentDateDesc();
    List<Payment> findByCustomerIdOrderByPaymentDateDesc(UUID customerId);
}
