package lk.javainstitute.fidocart.navdrawer.models;

import java.util.List;

public class Cart {
    private String userId;
    private List<CartItem> items;
    private double totalPrice;

    public Cart() {
    }

    // Constructor, Getters, and Setters
    public Cart(String userId, List<CartItem> items, double totalPrice) {
        this.userId = userId;
        this.items = items;
        this.totalPrice = totalPrice;
    }

    public String getUserId() {
        return userId;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getTotalPrice() {
        return totalPrice;
    }
}

