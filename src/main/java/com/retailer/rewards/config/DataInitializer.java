package com.retailer.rewards.config;

import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;
import java.time.LocalDate;
/**
 * Configuration class for initializing sample data.
 *
 * <p>Creates sample customers and transactions to demonstrate
 * the rewards calculation functionality.</p>
 */
@Configuration
public class DataInitializer {
    /**
     * Initializes the database with sample data on application startup.
     *
     * @param customerRepository    the customer repository
     * @param transactionRepository the transaction repository
     * @return command line runner for data initialization
     */
    @Bean
    CommandLineRunner initData(CustomerRepository customerRepository,
                               TransactionRepository transactionRepository) {
        return args -> {
            // Create customers
            Customer john = customerRepository.save(new Customer("John Smith", "john.smith@email.com"));
            Customer jane = customerRepository.save(new Customer("Jane Doe", "jane.doe@email.com"));
            Customer bob = customerRepository.save(new Customer("Bob Wilson", "bob.wilson@email.com"));
            Customer alice = customerRepository.save(new Customer("Alice Brown", "alice.brown@email.com"));
            LocalDate today = LocalDate.now();
            // John's transactions - varied amounts across 3 months
            transactionRepository.save(new Transaction(john, new BigDecimal("120.00"), today.minusDays(10)));
            transactionRepository.save(new Transaction(john, new BigDecimal("75.50"), today.minusDays(20)));
            transactionRepository.save(new Transaction(john, new BigDecimal("200.00"), today.minusMonths(1).minusDays(5)));
            transactionRepository.save(new Transaction(john, new BigDecimal("45.00"), today.minusMonths(1).minusDays(15)));
            transactionRepository.save(new Transaction(john, new BigDecimal("150.75"), today.minusMonths(2).minusDays(3)));
            transactionRepository.save(new Transaction(john, new BigDecimal("89.99"), today.minusMonths(2).minusDays(20)));
            // Jane's transactions - high spender
            transactionRepository.save(new Transaction(jane, new BigDecimal("350.00"), today.minusDays(5)));
            transactionRepository.save(new Transaction(jane, new BigDecimal("220.00"), today.minusDays(15)));
            transactionRepository.save(new Transaction(jane, new BigDecimal("180.00"), today.minusMonths(1).minusDays(10)));
            transactionRepository.save(new Transaction(jane, new BigDecimal("95.00"), today.minusMonths(1).minusDays(25)));
            transactionRepository.save(new Transaction(jane, new BigDecimal("450.00"), today.minusMonths(2).minusDays(8)));
            // Bob's transactions - low spender with some edge cases
            transactionRepository.save(new Transaction(bob, new BigDecimal("50.00"), today.minusDays(7)));
            transactionRepository.save(new Transaction(bob, new BigDecimal("50.01"), today.minusDays(14)));
            transactionRepository.save(new Transaction(bob, new BigDecimal("100.00"), today.minusMonths(1).minusDays(3)));
            transactionRepository.save(new Transaction(bob, new BigDecimal("100.01"), today.minusMonths(1).minusDays(18)));
            transactionRepository.save(new Transaction(bob, new BigDecimal("25.00"), today.minusMonths(2).minusDays(5)));
            // Alice's transactions - mixed spending patterns
            transactionRepository.save(new Transaction(alice, new BigDecimal("55.00"), today.minusDays(3)));
            transactionRepository.save(new Transaction(alice, new BigDecimal("110.00"), today.minusDays(12)));
            transactionRepository.save(new Transaction(alice, new BigDecimal("175.00"), today.minusDays(22)));
            transactionRepository.save(new Transaction(alice, new BigDecimal("63.25"), today.minusMonths(1).minusDays(7)));
            transactionRepository.save(new Transaction(alice, new BigDecimal("299.99"), today.minusMonths(1).minusDays(21)));
            transactionRepository.save(new Transaction(alice, new BigDecimal("42.50"), today.minusMonths(2).minusDays(4)));
            transactionRepository.save(new Transaction(alice, new BigDecimal("88.88"), today.minusMonths(2).minusDays(16)));
            System.out.println("Sample data initialized successfully!");
        };
    }
}

