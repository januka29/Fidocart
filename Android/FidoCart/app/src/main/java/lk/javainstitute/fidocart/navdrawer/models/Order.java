package lk.javainstitute.fidocart.navdrawer.models;

import com.google.firebase.Timestamp;
import java.util.List;

public class Order {
    private String orderId;
    private String userId;
    private String userName;
    private String userMobile;
    private String userAddress;
    private double totalPrice;
    private Timestamp orderDate;  // Use Timestamp instead of String
    private List<Product> orderItems;
    private String orderStatus;

    // Default constructor
    public Order() {
    }

    // Constructor with fields
    public Order(String orderId, String userId, String userName, String userMobile, String userAddress, double totalPrice, Timestamp orderDate, List<Product> orderItems, String orderStatus) {
        this.orderId = orderId;
        this.userId = userId;
        this.userName = userName;
        this.userMobile = userMobile;
        this.userAddress = userAddress;
        this.totalPrice = totalPrice;
        this.orderDate = orderDate;
        this.orderItems = orderItems;
        this.orderStatus = orderStatus;
    }

    // Getter and setter methods
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserMobile() {
        return userMobile;
    }

    public void setUserMobile(String userMobile) {
        this.userMobile = userMobile;
    }

    public String getUserAddress() {
        return userAddress;
    }

    public void setUserAddress(String userAddress) {
        this.userAddress = userAddress;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }

    public List<Product> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<Product> orderItems) {
        this.orderItems = orderItems;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
}


