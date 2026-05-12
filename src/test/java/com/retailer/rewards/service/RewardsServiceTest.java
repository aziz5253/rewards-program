package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardsResponse;
import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.exception.InvalidTransactionException;

import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
/**
 * Unit tests for RewardsServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class RewardsServiceTest {
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private CustomerRepository customerRepository;
    @InjectMocks
    private RewardsServiceImpl rewardsService;
    private Customer testCustomer;
    @BeforeEach
    void setUp() {
        testCustomer = new Customer("Test User", "test@email.com");
        testCustomer.setId(1L);
    }
    @Nested
    @DisplayName("Points Calculation Tests")
    class CalculatePointsTests {
        @Test
        @DisplayName("Should return 0 points for $50 purchase")
        void calculatePoints_exactlyFifty_returnsZero() {
            assertEquals(0, rewardsService.calculatePoints(new BigDecimal("50.00")));
        }
        @Test
        @DisplayName("Should return 0 points for purchases under $50")
        void calculatePoints_underFifty_returnsZero() {
            assertEquals(0, rewardsService.calculatePoints(new BigDecimal("25.00")));
            assertEquals(0, rewardsService.calculatePoints(new BigDecimal("49.99")));
            assertEquals(0, rewardsService.calculatePoints(BigDecimal.ZERO));
        }
        @Test
        @DisplayName("Should return correct points for purchases between $50 and $100")
        void calculatePoints_betweenFiftyAndHundred_returnsCorrectPoints() {
            assertEquals(1, rewardsService.calculatePoints(new BigDecimal("51.00")));
            assertEquals(25, rewardsService.calculatePoints(new BigDecimal("75.00")));
            assertEquals(50, rewardsService.calculatePoints(new BigDecimal("100.00")));
        }
        @Test
        @DisplayName("Should return correct points for $120 purchase (90 points)")
        void calculatePoints_oneHundredTwenty_returnsNinety() {
            // 2×$20 + 1×$50 = 40 + 50 = 90
            assertEquals(90, rewardsService.calculatePoints(new BigDecimal("120.00")));
        }
        @Test
        @DisplayName("Should return correct points for purchases over $100")
        void calculatePoints_overHundred_returnsCorrectPoints() {
            // $101: 2×1 + 1×50 = 52
            assertEquals(52, rewardsService.calculatePoints(new BigDecimal("101.00")));

            // $150: 2×50 + 1×50 = 150
            assertEquals(150, rewardsService.calculatePoints(new BigDecimal("150.00")));

            // $200: 2×100 + 1×50 = 250
            assertEquals(250, rewardsService.calculatePoints(new BigDecimal("200.00")));
        }
        @Test
        @DisplayName("Should handle large transaction amounts")
        void calculatePoints_largeAmount_returnsCorrectPoints() {
            // $1000: 2×900 + 1×50 = 1850
            assertEquals(1850, rewardsService.calculatePoints(new BigDecimal("1000.00")));
        }
        @Test
        @DisplayName("Should throw exception for null amount")
        void calculatePoints_nullAmount_throwsException() {
            assertThrows(InvalidTransactionException.class,
                    () -> rewardsService.calculatePoints(null));
        }
        @Test
        @DisplayName("Should throw exception for negative amount")
        void calculatePoints_negativeAmount_throwsException() {
            assertThrows(InvalidTransactionException.class,
                    () -> rewardsService.calculatePoints(new BigDecimal("-10.00")));
        }
        @Test
        @DisplayName("Should truncate decimal cents (not round)")
        void calculatePoints_withCents_truncatesDecimals() {
            // $120.99 should be calculated as $120 = 90 points
            assertEquals(90, rewardsService.calculatePoints(new BigDecimal("120.99")));
        }
    }
    @Nested
    @DisplayName("Customer Rewards Tests")
    class GetCustomerRewardsTests {
        @Test
        @DisplayName("Should return rewards for existing customer")
        void getCustomerRewards_existingCustomer_returnsRewards() {
            LocalDate today = LocalDate.now();
            Transaction t1 = new Transaction(testCustomer, new BigDecimal("120.00"), today.minusDays(5));
            Transaction t2 = new Transaction(testCustomer, new BigDecimal("75.00"), today.minusDays(10));
            when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
            when(transactionRepository.findByCustomerIdAndDateRange(eq(1L), any(), any()))
                    .thenReturn(Arrays.asList(t1, t2));
            CustomerRewardsResponse response = rewardsService.getCustomerRewards(1L, 3);
            assertNotNull(response);
            assertEquals(1L, response.getCustomerId());
            assertEquals("Test User", response.getCustomerName());
            assertEquals(115, response.getTotalPoints()); // 90 + 25
        }
        @Test
        @DisplayName("Should throw exception for non-existent customer")
        void getCustomerRewards_nonExistentCustomer_throwsException() {
            when(customerRepository.findById(999L)).thenReturn(Optional.empty());
            assertThrows(CustomerNotFoundException.class,
                    () -> rewardsService.getCustomerRewards(999L, 3));
        }
        @Test
        @DisplayName("Should throw exception for invalid months parameter")
        void getCustomerRewards_invalidMonths_throwsException() {
            assertThrows(IllegalArgumentException.class,
                    () -> rewardsService.getCustomerRewards(1L, 0));
            assertThrows(IllegalArgumentException.class,
                    () -> rewardsService.getCustomerRewards(1L, -1));
        }
        @Test
        @DisplayName("Should return zero total for customer with no transactions")
        void getCustomerRewards_noTransactions_returnsZeroTotal() {
            when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
            when(transactionRepository.findByCustomerIdAndDateRange(eq(1L), any(), any()))
                    .thenReturn(Collections.emptyList());
            CustomerRewardsResponse response = rewardsService.getCustomerRewards(1L, 3);
            assertEquals(0, response.getTotalPoints());
            assertTrue(response.getMonthlyRewards().isEmpty());
        }
        @Test
        @DisplayName("Should correctly group transactions by month")
        void getCustomerRewards_multipleMonths_groupsCorrectly() {
            LocalDate today = LocalDate.now();
            Transaction t1 = new Transaction(testCustomer, new BigDecimal("120.00"), today.minusDays(5));
            Transaction t2 = new Transaction(testCustomer, new BigDecimal("200.00"), today.minusMonths(1).minusDays(5));
            Transaction t3 = new Transaction(testCustomer, new BigDecimal("150.00"), today.minusMonths(2).minusDays(5));
            when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
            when(transactionRepository.findByCustomerIdAndDateRange(eq(1L), any(), any()))
                    .thenReturn(Arrays.asList(t1, t2, t3));
            CustomerRewardsResponse response = rewardsService.getCustomerRewards(1L, 3);
            assertEquals(3, response.getMonthlyRewards().size());
            assertEquals(490, response.getTotalPoints());
        }
    }
}

