package lk.javainstitute.fidocart.navdrawer.models;

public class CartItem {
    private String productId;
    private String productName;
    private double productPrice;
    private int productQuantity;
    private String productImageUrl;
    private String productCategory;

    public CartItem() {
    }

    // Constructor
    public CartItem(String productId, String productName, double productPrice, int productQuantity, String productImageUrl, String productCategory) {
        this.productId = productId;
        this.productName = productName;
        this.productPrice = productPrice;
        this.productQuantity = productQuantity;
        this.productImageUrl = productImageUrl;
        this.productCategory = productCategory;
    }

    // Getters and Setters
    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getProductPrice() {
        return productPrice;
    }

    public int getProductQuantity() {
        return productQuantity;
    }

    public void setProductQuantity(int productQuantity) {
        this.productQuantity = productQuantity;
    }

    public String getProductImageUrl() {
        return productImageUrl;
    }

    public String getProductCategory() {
        return productCategory;
    }
}


