package lk.javainstitute.fidocart.navdrawer.models;

public class WishlistItem {
    private String productId;
    private String name;
    private String imageUrl;
    private double price;

    // Constructor
    public WishlistItem(String productId, String name, String imageUrl, double price) {
        this.productId = productId;
        this.name = name;
        this.imageUrl = imageUrl;
        this.price = price;
    }

    // Getters
    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public double getPrice() {
        return price;
    }
}

