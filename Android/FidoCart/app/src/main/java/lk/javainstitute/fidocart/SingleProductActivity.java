package lk.javainstitute.fidocart;

import static java.security.AccessController.getContext;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.navdrawer.models.Cart;
import lk.javainstitute.fidocart.navdrawer.models.CartItem;
import lk.javainstitute.fidocart.navdrawer.models.Product;
import lk.javainstitute.fidocart.navdrawer.models.WishlistItem;

public class SingleProductActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvProductName, tvProductPrice, tvCategory, tvAvailableQty, tvDescription, tvQuantity;
    private Button btnDecrease, btnIncrease, btnAddToCart, btnAddToWishlist;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;

    private int quantity = 1;
    private Product product;

    private String userId;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_product);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.setStatusBarColor(getResources().getColor(R.color.primary_color));
        }

        // Initialize Views
        btnBack = findViewById(R.id.btnBack);
        tvProductName = findViewById(R.id.tvProductName);
        tvProductPrice = findViewById(R.id.tvProductPrice);
        tvCategory = findViewById(R.id.tvCategory);
        tvAvailableQty = findViewById(R.id.tvAvailableQty);
        tvDescription = findViewById(R.id.tvDescription);
        tvQuantity = findViewById(R.id.tvQuantity);
        btnDecrease = findViewById(R.id.btnDecrease);
        btnIncrease = findViewById(R.id.btnIncrease);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnAddToWishlist = findViewById(R.id.btnAddToWishlist);
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);

        db = FirebaseFirestore.getInstance();

        // Set up toolbar back button
        btnBack.setOnClickListener(v -> onBackPressed());

        // Get productId from Intent
        Intent productIntent = getIntent();
        String productId = productIntent.getStringExtra("productId");

        if (productId != null) {
            if (isConnected()) {
                fetchProductDetails(productId);
            } else {
                showNoConnectionDialog();
            }
//            fetchProductDetails(productId);
        }

        // Set up ViewPager for image slider
        setupViewPager();

        // Handle quantity stepper
        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
            }
        });

        btnIncrease.setOnClickListener(v -> {
            if (product.getQuantity()>quantity) {
                quantity++;
                tvQuantity.setText(String.valueOf(quantity));
            }
        });

        // Handle Add to Cart button
        btnAddToCart.setOnClickListener(v -> {
            // Add product to cart logic (e.g., Firebase, local DB, etc.)
            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            userId = sharedPreferences.getString("user_id",null);
            if (userId!=null) {
                addToCart(userId);
            }else{
                //Toast.makeText(this, "Sign In to access cart", Toast.LENGTH_SHORT).show();
                customToast2("Sign In to access cart");
            }

        });

        // Handle Add to Wishlist button
        btnAddToWishlist.setOnClickListener(v -> {
            // Ensure the product object is not null
            SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            userId = sharedPreferences.getString("user_id",null);
            if (userId == null) {
                customToast2("Sign In to access wishlist");
                return;
            }
            if (product != null) {
                // Get the product details
//                String productId = product.getProductId();
                String productName = product.getName();
                String productImageUrl = product.getImages() != null && !product.getImages().isEmpty() ? product.getImages().get(0) : "";  // First image as product image
                double productPrice = product.getPrice();  // Assuming price is a string in the product model, convert it to double

                // Create a WishlistItem object to store in Firestore
                WishlistItem wishlistItem = new WishlistItem(productId, productName, productImageUrl, productPrice);


                //SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                userId = sharedPreferences.getString("user_id",null);

                // Reference to Firestore
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                // Add the product to the user's wishlist collection
                db.collection("wishlist")
                        .document(userId)  // User's document
                        .collection("products")  // Wishlist subcollection
                        .document(productId)  // Unique document ID for the product
                        .set(wishlistItem)  // Set the WishlistItem object
                        .addOnSuccessListener(aVoid -> {
                            // Notify the user that the product has been added to the wishlist
                            //Toast.makeText(SingleProductActivity.this, "Product added to wishlist", Toast.LENGTH_SHORT).show();
                            customToast1("Product added to wishlist");
                        })
                        .addOnFailureListener(e -> {
                            // Handle error
                            //Toast.makeText(SingleProductActivity.this, "Failed to add product to wishlist", Toast.LENGTH_SHORT).show();
                            customToast2("Failed to add product to wishlist");
                        });
            }
        });

    }


    private boolean isConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

    private void showNoConnectionDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_no_connection);
        dialog.setCancelable(false);

        Button btnRetry = dialog.findViewById(R.id.btnRetry);
        btnRetry.setOnClickListener(v -> {
            if (isConnected()) {
                dialog.dismiss();
                Intent intent = getIntent();
                finish();
                startActivity(intent);
            }
        });

        dialog.show();
    }



    private void fetchProductDetails(String productId) {
        db.collection("products").document(productId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        product = documentSnapshot.toObject(Product.class);
                        setProductDetails();
                        setupViewPager();
                    }
                })
                .addOnFailureListener(e -> {
                    // Handle failure (e.g., show an error message)
                });
    }



    private void setupViewPager() {
        if (product != null && product.getImages() != null) {
            ProductImageAdapter adapter = new ProductImageAdapter(product.getImages());
            viewPager.setAdapter(adapter);
            new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
                @Override
                public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                }
            }).attach();        }
    }

    private void setProductDetails() {
        if (product != null) {
            tvProductName.setText(product.getName());
            tvProductPrice.setText("Rs. " + product.getPrice());
            tvCategory.setText("Category: " + product.getCategory());
            tvAvailableQty.setText("Available: " + product.getQuantity());
            tvDescription.setText(product.getDescription());
        }
    }



    private void addToCart(String userId) {


        String productId = product.getProductId();
        String productName = product.getName();
        double productPrice = product.getPrice();
        String productImageUrl = product.getImages().get(0); // Assuming the first image is the main one
        String productCategory = product.getCategory();
        int productQuantity = quantity; // Quantity selected by the user

        // Create a new product item for the cart
        CartItem newItem = new CartItem(productId, productName, productPrice, productQuantity, productImageUrl, productCategory);

        // Get reference to the user's cart document
        DocumentReference cartRef = FirebaseFirestore.getInstance().collection("cart").document(userId);

        // Fetch the existing cart or create a new one if it doesn't exist
        cartRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();

                // If the cart already exists, update it
                if (document.exists()) {
                    List<Map<String, Object>> items = (List<Map<String, Object>>) document.get("items");

                    // Convert each map to a CartItem
                    List<CartItem> cartItems = new ArrayList<>();
                    for (Map<String, Object> itemMap : items) {
                        CartItem item = convertMapToCartItem(itemMap);
                        cartItems.add(item);
                    }

                    // Check if the item already exists in the cart
                    boolean itemExists = false;
                    for (CartItem item : cartItems) {
                        if (item.getProductId().equals(productId)) {
                            item.setProductQuantity(item.getProductQuantity() + productQuantity); // Update the quantity
                            itemExists = true;
                            customToast1("Quantity updated");
                            break;
                        }
                    }

                    // If the item is new, add it to the cart
                    if (!itemExists) {
                        cartItems.add(newItem);
                        customToast1("Product added to cart");
                    }

                    // Update the cart with the new items and recalculate the total price
                    double totalPrice = calculateTotalPrice(cartItems);
                    cartRef.update("items", cartItems, "totalPrice", totalPrice);

                } else {
                    // Create a new cart document for the user
                    List<CartItem> items = new ArrayList<>();
                    items.add(newItem);
                    double totalPrice = productPrice * productQuantity;

                    cartRef.set(new Cart(userId, items, totalPrice));

                    customToast1("Product added to cart");
                }
            } else {
                // Handle error
            }
        });
    }

    // Helper function to convert Map<String, Object> to CartItem
    private CartItem convertMapToCartItem(Map<String, Object> itemMap) {
        String productId = (String) itemMap.get("productId");
        String productName = (String) itemMap.get("productName");
        double productPrice = (double) itemMap.get("productPrice");
        int productQuantity = ((Long) itemMap.get("productQuantity")).intValue(); // Handle Long to int conversion
        String productImageUrl = (String) itemMap.get("productImageUrl");
        String productCategory = (String) itemMap.get("productCategory");

        return new CartItem(productId, productName, productPrice, productQuantity, productImageUrl, productCategory);
    }




    // Helper function to calculate the total price of all items in the cart
    private double calculateTotalPrice(List<CartItem> items) {
        double total = 0;
        for (CartItem item : items) {
            total += item.getProductPrice() * item.getProductQuantity();
        }
        return total;
    }






    // Adapter for ViewPager to show product images
    private static class ProductImageAdapter extends RecyclerView.Adapter<ProductImageAdapter.ImageViewHolder> {

        private List<String> imageUrls;

        public ProductImageAdapter(List<String> imageUrls) {
            this.imageUrls = imageUrls;
        }

        @Override
        public ImageViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_image, parent, false);
            return new ImageViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ImageViewHolder holder, int position) {
            String imageUrl = imageUrls.get(position);
            Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .into(holder.imageView);
        }

        @Override
        public int getItemCount() {
            return imageUrls.size();
        }

        public static class ImageViewHolder extends RecyclerView.ViewHolder {

            ImageView imageView;

            public ImageViewHolder(View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.product_image);
            }
        }
    }

    private void customToast1(String text){
        Toast t2 = new Toast(SingleProductActivity.this);

        LayoutInflater inflater2 = LayoutInflater.from(SingleProductActivity.this);
        View view2 = inflater2.inflate(R.layout.custom_toast2,null,false);
        TextView toastTextView2 = view2.findViewById(R.id.toast_text_2);
        t2.setView(view2);
        t2.setDuration(Toast.LENGTH_SHORT);
        t2.setGravity(Gravity.BOTTOM,0,200);

        toastTextView2.setText(text);
        t2.show();
    }

    private void customToast2(String text){
        Toast t = new Toast(SingleProductActivity.this);

        LayoutInflater inflater = LayoutInflater.from(SingleProductActivity.this);
        View view1 = inflater.inflate(R.layout.custom_toast1, null,false);
        TextView toastTextView = view1.findViewById(R.id.toast_text1);
        t.setView(view1);
        t.setDuration(Toast.LENGTH_SHORT);
        t.setGravity(Gravity.BOTTOM,0,200);

        //toastTextView.setTextSize(14);
        toastTextView.setText(text);
        t.show();
    }

}
