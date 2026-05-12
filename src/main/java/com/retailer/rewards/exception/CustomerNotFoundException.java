package com.retailer.rewards.exception;
/**
 * Exception thrown when a requested customer does not exist.
 */
public class CustomerNotFoundException extends RuntimeException{
    public CustomerNotFoundException(Long customerId){
        super("Customer not found with ID: " + customerId);
    }

    public CustomerNotFoundException(String message) {
        super(message);
    }
}
