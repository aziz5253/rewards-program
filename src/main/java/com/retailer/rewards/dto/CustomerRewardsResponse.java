package com.retailer.rewards.dto;

import java.util.List;
/**
 * DTO containing complete rewards information for a single customer.
 */
public class CustomerRewardsResponse {
    private Long customerId;
    private String customerName;
    private List<MonthlyRewards> monthlyRewards;
    private int totalPoints;

    public CustomerRewardsResponse() {
    }

    public CustomerRewardsResponse(Long customerId, String customerName, List<MonthlyRewards> monthlyRewards, int totalPoints) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.monthlyRewards = monthlyRewards;
        this.totalPoints = totalPoints;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<MonthlyRewards> getMonthlyRewards() {
        return monthlyRewards;
    }

    public void setMonthlyRewards(List<MonthlyRewards> monthlyRewards) {
        this.monthlyRewards = monthlyRewards;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }
}
