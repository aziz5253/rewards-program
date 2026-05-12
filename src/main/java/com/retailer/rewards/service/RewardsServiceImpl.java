package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardsResponse;
import com.retailer.rewards.dto.MonthlyRewards;
import com.retailer.rewards.dto.RewardsResponse;
import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.exception.InvalidTransactionException;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of the rewards calculation service.
 *
 * <p>Calculates reward points based on the following rules:</p>
 * <ul>
 *   <li>2 points for every dollar spent over $100</li>
 *   <li>1 point for every dollar spent between $50 and $100</li>
 * </ul>
 */
@Service
public class RewardsServiceImpl implements RewardsService {
    private static final BigDecimal FIFTY_DOLLARS  = new BigDecimal("50");
    private static final BigDecimal HUNDRED_DOLLARS  = new BigDecimal("100");
    private static final int ONE_POINT  = 1;
    private static final int TWO_POINTS  = 2;
    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;

    public RewardsServiceImpl(TransactionRepository transactionRepository,
                              CustomerRepository customerRepository) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Example: A $120 purchase earns 2×$20 + 1×$50 = 90 points.</p>
     *
     * @throws InvalidTransactionException if the amount is negative
     */
    @Override
    public int calculatePoints(BigDecimal amount) {
        if(amount==null){
            throw new InvalidTransactionException("Transaction amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidTransactionException("Transaction amount cannot be negative: " + amount);
        }
        int points=0;
        int dollars=amount.intValue();

        if(dollars>HUNDRED_DOLLARS.intValue()){
            // Points for amount over $100 (2 points per dollar)
            points += (dollars-HUNDRED_DOLLARS.intValue())*TWO_POINTS;
            // Points for amount between $50 and $100 (1 point per dollar)
            points += (HUNDRED_DOLLARS.intValue()-FIFTY_DOLLARS.intValue())*ONE_POINT;

        }
        else if(dollars>FIFTY_DOLLARS.intValue()){
            // Points for amount between $50 and $100 (1 point per dollar)
            points+=(dollars-HUNDRED_DOLLARS.intValue())*TWO_POINTS;
        }

        return points;


    }

    /**
     * {@inheritDoc}
     *
     * @throws CustomerNotFoundException if the customer does not exist
     * @throws IllegalArgumentException  if months is less than 1
     */
    @Override
    public CustomerRewardsResponse getCustomerRewards(Long customerId, int months) {
        if (months < 1) {
            throw new IllegalArgumentException("Months must be at least 1");
        }
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(months).withDayOfMonth(1);
        List<Transaction> transactions = transactionRepository
                .findByCustomerIdAndDateRange(customerId, startDate, endDate);
        return buildCustomerRewardsResponse(customer, transactions);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if months is less than 1
     */

    @Override
    public RewardsResponse getAllCustomerRewards(int months) {
        if (months < 1) {
            throw new IllegalArgumentException("Months must be at least 1");
        }
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(months).withDayOfMonth(1);
        List<Customer> customers = customerRepository.findAll();
        List<CustomerRewardsResponse> customerRewards = new ArrayList<>();
        for (Customer customer : customers) {
            List<Transaction> transactions = transactionRepository
                    .findByCustomerIdAndDateRange(customer.getId(), startDate, endDate);
            customerRewards.add(buildCustomerRewardsResponse(customer, transactions));
        }
        return new RewardsResponse(startDate, endDate, customerRewards);
    }
    /**
     * Builds the rewards response for a single customer.
     *
     * @param customer     the customer entity
     * @param transactions the customer's transactions
     * @return the customer rewards response DTO
     */
    private CustomerRewardsResponse buildCustomerRewardsResponse(Customer customer, List<Transaction> transactions) {
        // Group transactions by year-month
        Map<YearMonth, List<Transaction>> transactionsByMonth = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(t.getTransactionDate())
                ));
        // Calculate monthly rewards
        List<MonthlyRewards> monthlyRewardsList = new ArrayList<>();
        int totalPoints = 0;
        // Sort months chronologically
        List<YearMonth> sortedMonths = new ArrayList<>(transactionsByMonth.keySet());
        Collections.sort(sortedMonths);
        for (YearMonth yearMonth : sortedMonths) {
            List<Transaction> monthTransactions = transactionsByMonth.get(yearMonth);
            int monthlyPoints = monthTransactions.stream()
                    .mapToInt(t -> calculatePoints(t.getAmount()))
                    .sum();
            String monthName = yearMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);

            monthlyRewardsList.add(new MonthlyRewards(
                    monthName,
                    yearMonth.getYear(),
                    monthlyPoints,
                    monthTransactions.size()
            ));
            totalPoints += monthlyPoints;
        }
        return new CustomerRewardsResponse(
                customer.getId(),
                customer.getName(),
                monthlyRewardsList,
                totalPoints
        );
    }
}
