package lk.javainstitute.fidocart.admindrawer.models;

import java.util.List;

public class ManageOrder {
    private String orderId;
    private String orderDate;
    private String userName;
    private String userAddress;
    private String userMobile;
    private String orderStatus;
    private double totalPrice;
    private List<ManageOrderItem> orderItems;

    public ManageOrder(String orderId, String orderDate, String userName, String userAddress, String userMobile, double totalPrice, String orderStatus, List<ManageOrderItem> orderItems) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.userName = userName;
        this.userAddress = userAddress;
        this.userMobile = userMobile;
        this.orderStatus = orderStatus;
        this.totalPrice = totalPrice;
        this.orderItems = orderItems;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserAddress() {
        return userAddress;
    }

    public String getUserMobile() {
        return userMobile;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public List<ManageOrderItem> getOrderItems() {
        return orderItems;
    }
}

