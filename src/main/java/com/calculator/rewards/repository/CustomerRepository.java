package com.calculator.rewards.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.calculator.rewards.entity.Customer;

/**
 * Repository interface for customer data operations.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}