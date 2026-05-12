package com.retailer.rewards.controller;

import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
/**
 * Integration tests for the Rewards API.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RewardsIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    private Customer customer1;
    private Customer customer2;
    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        customerRepository.deleteAll();
        customer1 = customerRepository.save(new Customer("Integration Test User 1", "test1@email.com"));
        customer2 = customerRepository.save(new Customer("Integration Test User 2", "test2@email.com"));
        LocalDate today = LocalDate.now();
        // Customer 1 transactions
        transactionRepository.save(new Transaction(customer1, new BigDecimal("120.00"), today.minusDays(5)));
        transactionRepository.save(new Transaction(customer1, new BigDecimal("75.00"), today.minusDays(15)));
        transactionRepository.save(new Transaction(customer1, new BigDecimal("200.00"), today.minusMonths(1).minusDays(10)));
        // Customer 2 transactions
        transactionRepository.save(new Transaction(customer2, new BigDecimal("50.00"), today.minusDays(3)));
        transactionRepository.save(new Transaction(customer2, new BigDecimal("150.00"), today.minusMonths(1).minusDays(5)));
    }
    @Test
    @DisplayName("Integration: GET /api/rewards should return all customers' rewards")
    void getAllRewards_shouldReturnAllCustomerRewards() throws Exception {
        mockMvc.perform(get("/api/rewards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerRewards", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.startDate").exists())
                .andExpect(jsonPath("$.endDate").exists());
    }
    @Test
    @DisplayName("Integration: GET /api/rewards/customer/{id} should return correct rewards")
    void getCustomerRewards_shouldReturnCorrectCalculation() throws Exception {
        // Customer 1: $120 (90pts) + $75 (25pts) + $200 (250pts) = 365 total
        mockMvc.perform(get("/api/rewards/customer/" + customer1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(customer1.getId()))
                .andExpect(jsonPath("$.customerName").value("Integration Test User 1"))
                .andExpect(jsonPath("$.totalPoints").value(365))
                .andExpect(jsonPath("$.monthlyRewards", hasSize(2)));
    }
    @Test
    @DisplayName("Integration: Edge case - $50 purchase should earn 0 points")
    void getCustomerRewards_fiftyDollarPurchase_shouldEarnZeroPoints() throws Exception {
        // Customer 2: $50 (0pts) + $150 (150pts) = 150 total
        mockMvc.perform(get("/api/rewards/customer/" + customer2.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPoints").value(150));
    }
    @Test
    @DisplayName("Integration: Non-existent customer should return 404")
    void getCustomerRewards_nonExistent_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/rewards/customer/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
    @Test
    @DisplayName("Integration: Calculate endpoint should return correct points")
    void calculatePoints_shouldReturnCorrectValue() throws Exception {
        mockMvc.perform(get("/api/rewards/calculate").param("amount", "120"))
                .andExpect(status().isOk())
                .andExpect(content().string("90"));
    }
    @Test
    @DisplayName("Integration: Custom months parameter should filter correctly")
    void getAllRewards_withCustomMonths_shouldFilterTransactions() throws Exception {
        mockMvc.perform(get("/api/rewards").param("months", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerRewards").isArray());
    }
}

