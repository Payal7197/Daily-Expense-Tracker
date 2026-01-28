package com.example.dailyexpensetracker.model;

import java.util.Date;

/**
 * Expense Model Class
 * This class represents a single expense entry with all its details
 */
public class Expense {
    private String id;
    private String title;
    private double amount;
    private String category;
    private Date date;

    // Constructor
    public Expense(String title, double amount, String category) {
        this.id = String.valueOf(System.currentTimeMillis());
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = new Date();
    }

    // Full constructor with all fields
    public Expense(String id, String title, double amount, String category, Date date) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}

