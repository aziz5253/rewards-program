package com.retailer.rewards.controller;

import com.retailer.rewards.dto.CustomerRewardsResponse;
import com.retailer.rewards.dto.RewardsResponse;
import com.retailer.rewards.service.RewardsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
/**
 * REST controller for rewards-related endpoints.
 *
 * <p>Provides endpoints for retrieving customer reward points
 * based on their purchase transactions.</p>
 */
@RestController
@RequestMapping("/api/rewards")
public class RewardsController {
    private static final int DEFAULT_MONTHS = 3;
    private final RewardsService rewardsService;
    public RewardsController(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }
    /**
     * Retrieves rewards for all customers.
     *
     * @param months number of months to look back (default: 3)
     * @return rewards data for all customers
     */
    @GetMapping
    public ResponseEntity<RewardsResponse> getAllRewards(
            @RequestParam(defaultValue = "3") int months) {
        return ResponseEntity.ok(rewardsService.getAllCustomerRewards(months));
    }
    /**
     * Retrieves rewards for a specific customer.
     *
     * @param customerId the customer's ID
     * @param months     number of months to look back (default: 3)
     * @return the customer's rewards data
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<CustomerRewardsResponse> getCustomerRewards(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "3") int months) {
        return ResponseEntity.ok(rewardsService.getCustomerRewards(customerId, months));
    }
    /**
     * Calculates points for a single transaction amount.
     * Useful for testing the points calculation logic.
     *
     * @param amount the transaction amount
     * @return the calculated points
     */
    @GetMapping("/calculate")
    public ResponseEntity<Integer> calculatePoints(@RequestParam double amount) {
        return ResponseEntity.ok(rewardsService.calculatePoints(
                java.math.BigDecimal.valueOf(amount)));
    }
}

