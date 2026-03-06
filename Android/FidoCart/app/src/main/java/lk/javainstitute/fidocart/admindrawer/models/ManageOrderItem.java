package lk.javainstitute.fidocart.admindrawer.models;

public class ManageOrderItem {
    private String productName;
    private int quantity;

    public ManageOrderItem(String productName, int quantity) {
        this.productName = productName;
        this.quantity = quantity;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }
}

