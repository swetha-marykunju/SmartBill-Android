package com.example.expensetracker;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transactions_tb")
public class Transaction {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private double amount;
    private String category;
    private long date;

    public Transaction(String title, double amount, String category, long date) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public void setId(int id) { this.id = id; }
    public int getId() { return id; }
    public String getTitle() { return title; }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getAmount() { return amount; }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public String getCategory() { return category; }
    public long getDate() { return date; }
}
