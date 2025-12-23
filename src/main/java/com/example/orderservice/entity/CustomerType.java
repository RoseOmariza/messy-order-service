package com.example.orderservice.entity;

public enum CustomerType {
    VIP (0.15),
    PREMIUM (0.10),
    REGULAR (0.05),
    NEW (0.02);

    private final double discountRate;

    CustomerType(double discountRate) { this.discountRate = discountRate; }

    public double getDiscountRate() { return discountRate; }
}
