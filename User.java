package com.trading.simulator;

/** Encapsulates a simulated trader and their virtual cash account. */
public class User {
    private final String username;
    private double balance;
    private final Portfolio portfolio;

    public User(String username, double balance) {
        this.username = username;
        this.balance = balance;
        this.portfolio = new Portfolio();
    }
    public String getUsername() { return username; }
    public double getBalance() { return balance; }
    public Portfolio getPortfolio() { return portfolio; }
    public void credit(double amount) { balance += amount; }
    public boolean debit(double amount) {
        if (amount <= 0 || balance < amount) return false;
        balance -= amount;
        return true;
    }
}
