package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardsResponse;
import com.retailer.rewards.dto.RewardsResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

public interface RewardsService {
    /**
     * Calculates reward points for a single transaction amount.
     *
     * @param amount the transaction amount
     * @return the calculated reward points
     */
    int calculatePoints(BigDecimal amount);
    /**
     * Gets rewards for a specific customer over the last N months.
     *
     * @param customerId the customer's ID
     * @param months     number of months to look back
     * @return the customer's rewards data
     */
    CustomerRewardsResponse getCustomerRewards(Long customerId, int months);
    /**
     * Gets rewards for all customers over the last N months.
     *
     * @param months number of months to look back
     * @return rewards data for all customers
     */
    RewardsResponse getAllCustomerRewards(int months);



}
