package com.calculator.rewards.exception;

/**
 * Exception thrown when customer is not found.
 */
public class CustomerNotFoundException extends RuntimeException {

	public CustomerNotFoundException(Long customerId) {
        super("Customer not found with id: " + customerId);
    }
}