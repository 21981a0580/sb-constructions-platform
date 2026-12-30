package com.sbconstructions.repository;

import com.sbconstructions.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {
    List<Expense> findAllByOrderByExpenseDateDesc();
    List<Expense> findByProjectIdOrderByExpenseDateDesc(UUID projectId);
}
