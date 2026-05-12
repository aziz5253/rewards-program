package com.retailer.rewards.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO for the complete rewards response containing all customers' reward data.
 */
public class RewardsResponse {
    private LocalDate startDate;
    private LocalDate endDate;
    private List<CustomerRewardsResponse> customerRewards;

    public RewardsResponse() {
    }

    public RewardsResponse(LocalDate startDate, LocalDate endDate, List<CustomerRewardsResponse> customerRewards) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.customerRewards = customerRewards;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public List<CustomerRewardsResponse> getCustomerRewards() {
        return customerRewards;
    }

    public void setCustomerRewards(List<CustomerRewardsResponse> customerRewards) {
        this.customerRewards = customerRewards;
    }

    @Override
    public String toString() {
        return "RewardsResponse{" +
                "startDate=" + startDate +
                ", endDate=" + endDate +
                ", customerRewards=" + customerRewards +
                '}';
    }
}
