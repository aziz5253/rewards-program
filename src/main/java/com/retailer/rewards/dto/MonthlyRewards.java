package com.retailer.rewards.dto;
/**
 * DTO representing reward points earned in a specific month.
 */

public class MonthlyRewards {
    private String month;
    private int year;
    private int points;
    private int transactionCount;

    public MonthlyRewards() {
    }

    public MonthlyRewards(String month, int year, int points, int transactionCount) {
        this.month = month;
        this.year = year;
        this.points = points;
        this.transactionCount = transactionCount;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    public void setTransactionCount(int transactionCount) {
        this.transactionCount = transactionCount;
    }

    @Override
    public String toString() {
        return "MonthlyRewards{" +
                "month='" + month + '\'' +
                ", year=" + year +
                ", points=" + points +
                ", transactionCount=" + transactionCount +
                '}';
    }
}
