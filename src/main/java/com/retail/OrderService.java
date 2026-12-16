package com.retail;
 
public class OrderService {
 
    public double calculateTotal(double price, int quantity) {
 
        if (price < 0 || quantity < 0) {
            throw new IllegalArgumentException(
                "Price and quantity cannot be negative"
            );
        }
 
        return price * quantity;
    }
 
    public double applyDiscount(double amount, double percentage) {
 
        if (amount < 0 || percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException(
                "Invalid discount"
            );
        }
 
        return amount - (amount * percentage / 100);
    }
 
    public boolean isEligibleForFreeShipping(double amount) {
 
        return amount >= 1000;
    }
}
