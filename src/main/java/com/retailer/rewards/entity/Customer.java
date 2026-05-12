package com.retailer.rewards.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a customer in the rewards program.
 *
 * <p>Each customer has a unique identifier and can have multiple transactions
 * associated with their account.</p>
 */

@Entity
@Table(name="customers")
public class Customer {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String name;

    @Column(nullable=false,unique=true)
    private String email;

    @OneToMany(mappedBy="customer",cascade = CascadeType.ALL,fetch=FetchType.LAZY)
    private List<Transaction> transactions=new ArrayList<>();

    public Customer() {
    }

    public Customer(Long id, String name, String email, List<Transaction> transactions) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.transactions = transactions;
    }

    /**
     * Creates a new customer with basic information.
     *
     * @param name  the customer's full name
     * @param email the customer's email address
     */
    public Customer(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }
}
