package com.retailer.rewards.controller;

import com.retailer.rewards.dto.CustomerRewardsResponse;
import com.retailer.rewards.dto.MonthlyRewards;
import com.retailer.rewards.dto.RewardsResponse;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.service.RewardsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
/**
 * Controller unit tests for RewardsController.
 */
@WebMvcTest(RewardsController.class)
class RewardsControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private RewardsService rewardsService;
    @Test
    @DisplayName("GET /api/rewards - should return all customer rewards")
    void getAllRewards_shouldReturnRewardsResponse() throws Exception {
        CustomerRewardsResponse customerRewards = new CustomerRewardsResponse(
                1L, "John Doe",
                Collections.singletonList(new MonthlyRewards("January", 2024, 90, 1)),
                90
        );
        RewardsResponse response = new RewardsResponse(
                LocalDate.now().minusMonths(3),
                LocalDate.now(),
                Collections.singletonList(customerRewards)
        );
        when(rewardsService.getAllCustomerRewards(3)).thenReturn(response);
        mockMvc.perform(get("/api/rewards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerRewards").isArray())
                .andExpect(jsonPath("$.customerRewards[0].customerId").value(1))
                .andExpect(jsonPath("$.customerRewards[0].totalPoints").value(90));
    }
    @Test
    @DisplayName("GET /api/rewards?months=6 - should accept custom months parameter")
    void getAllRewards_withCustomMonths_shouldUseParameter() throws Exception {
        RewardsResponse response = new RewardsResponse(
                LocalDate.now().minusMonths(6),
                LocalDate.now(),
                Collections.emptyList()
        );
        when(rewardsService.getAllCustomerRewards(6)).thenReturn(response);
        mockMvc.perform(get("/api/rewards").param("months", "6"))
                .andExpect(status().isOk());
    }
    @Test
    @DisplayName("GET /api/rewards/customer/{id} - should return customer rewards")
    void getCustomerRewards_existingCustomer_shouldReturnRewards() throws Exception {
        CustomerRewardsResponse response = new CustomerRewardsResponse(
                1L, "John Doe",
                Arrays.asList(
                        new MonthlyRewards("January", 2024, 90, 2),
                        new MonthlyRewards("February", 2024, 150, 3)
                ),
                240
        );
        when(rewardsService.getCustomerRewards(1L, 3)).thenReturn(response);
        mockMvc.perform(get("/api/rewards/customer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("John Doe"))
                .andExpect(jsonPath("$.totalPoints").value(240))
                .andExpect(jsonPath("$.monthlyRewards").isArray())
                .andExpect(jsonPath("$.monthlyRewards.length()").value(2));
    }
    @Test
    @DisplayName("GET /api/rewards/customer/{id} - should return 404 for non-existent customer")
    void getCustomerRewards_nonExistentCustomer_shouldReturn404() throws Exception {
        when(rewardsService.getCustomerRewards(eq(999L), anyInt()))
                .thenThrow(new CustomerNotFoundException(999L));
        mockMvc.perform(get("/api/rewards/customer/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Customer not found with ID: 999"));
    }
    @Test
    @DisplayName("GET /api/rewards/calculate - should calculate points for amount")
    void calculatePoints_shouldReturnPoints() throws Exception {
        when(rewardsService.calculatePoints(new BigDecimal("120.0"))).thenReturn(90);
        mockMvc.perform(get("/api/rewards/calculate").param("amount", "120"))
                .andExpect(status().isOk())
                .andExpect(content().string("90"));
    }
    @Test
    @DisplayName("GET /api/rewards/calculate - should return 0 for low amount")
    void calculatePoints_lowAmount_shouldReturnZero() throws Exception {
        when(rewardsService.calculatePoints(new BigDecimal("25.0"))).thenReturn(0);
        mockMvc.perform(get("/api/rewards/calculate").param("amount", "25"))
                .andExpect(status().isOk())
                .andExpect(content().string("0"));
    }
}

