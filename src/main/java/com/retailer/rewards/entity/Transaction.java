package com.retailer.rewards.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="customer_id",nullable = false)
    private Customer customer;

    @Column(nullable=false,precision=10,scale=2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate transactionDate;

    public Transaction() {
    }

    /**
     * Creates a new transaction.
     *
     * @param customer        the customer who made the purchase
     * @param amount          the transaction amount in dollars
     * @param transactionDate the date of the transaction
     */

    public Transaction(Customer customer, BigDecimal amount, LocalDate transactionDate) {
        this.customer = customer;
        this.amount = amount;
        this.transactionDate = transactionDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", customer=" + customer +
                ", amount=" + amount +
                ", transactionDate=" + transactionDate +
                '}';
    }
}
