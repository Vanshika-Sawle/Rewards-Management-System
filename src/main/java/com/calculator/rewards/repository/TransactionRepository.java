package com.calculator.rewards.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calculator.rewards.entity.Transaction;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for transaction related operations.
 */	
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCustomerIdAndTransactionDateBetween(
            Long customerId,
            LocalDate startDate,
            LocalDate endDate
    );
}