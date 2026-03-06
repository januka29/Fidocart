package lk.javainstitute.fidocart;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lk.javainstitute.fidocart.navdrawer.MainDrawerActivity;
import lk.javainstitute.fidocart.navdrawer.adapters.CheckoutCartAdapter;
import lk.javainstitute.fidocart.navdrawer.models.CartItem;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;

public class CheckoutActivity extends AppCompatActivity {

    private TextView tvUserName, tvUserMobile, tvTotalPrice;
    private EditText edtAddress;
    private Button btnPlaceOrder;
    private RecyclerView recyclerViewCart;

    private FirebaseFirestore db;
    private String userId,orderId,firstName,lastName,mobile,email;
    private List<CartItem> cartItemList;
    private CheckoutCartAdapter checkoutCartAdapter;
    private double totalPrice = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_checkout);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.setStatusBarColor(getResources().getColor(R.color.primary_color));
        }

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Get user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = prefs.getString("user_id", null);
        firstName = prefs.getString("fname",null);
        lastName = prefs.getString("lname",null);
        mobile = prefs.getString("mobile",null);
        email = prefs.getString("email",null);

        // Initialize Views
        tvUserName = findViewById(R.id.tvUserName);
        tvUserMobile = findViewById(R.id.tvUserMobile);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        edtAddress = findViewById(R.id.edtAddress);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        recyclerViewCart = findViewById(R.id.recyclerViewCart);

        recyclerViewCart.setLayoutManager(new LinearLayoutManager(this));
        cartItemList = new ArrayList<>();
        checkoutCartAdapter = new CheckoutCartAdapter(cartItemList,CheckoutActivity.this);
        recyclerViewCart.setAdapter(checkoutCartAdapter);

        // Load User Info
        loadUserInfo();

        // Load Cart Items
        loadCartItems();

        // Place Order Button Click
        btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void loadUserInfo() {
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("fname") + " " + documentSnapshot.getString("lname");
                        String mobile = documentSnapshot.getString("mobile");
                        tvUserName.setText(name);
                        tvUserMobile.setText("Mobile: " + mobile);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load user info.", Toast.LENGTH_SHORT).show());
    }

    private void loadCartItems() {
        db.collection("cart")
                .document(userId)  // Access the cart document for the current user
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Clear the existing cart items list
                        cartItemList.clear();
                        totalPrice = 0.0;

                        // Get the 'items' array from the document
                        List<Map<String, Object>> items = (List<Map<String, Object>>) documentSnapshot.get("items");

                        if (items != null) {
                            for (Map<String, Object> itemMap : items) {
                                // Retrieve each item from the 'items' array
                                String productCategory = (String) itemMap.get("productCategory");
                                String productId = (String) itemMap.get("productId");
                                String productImageUrl = (String) itemMap.get("productImageUrl");
                                String productName = (String) itemMap.get("productName");
                                double productPrice = (Double) itemMap.get("productPrice");
                                int productQuantity = ((Long) itemMap.get("productQuantity")).intValue();  // Cast to int

                                // Create a CartItem object
                                CartItem cartItem = new CartItem(productId, productName, productPrice, productQuantity, productImageUrl, productCategory);

                                // Add the item to the cart item list
                                cartItemList.add(cartItem);

                                // Update the total price
                                totalPrice += productPrice * productQuantity;
                            }

                            // Update the total price display
                            tvTotalPrice.setText("Total: Rs. " + totalPrice);

                            // Notify the adapter that data has changed
                            checkoutCartAdapter.notifyDataSetChanged();
                        }
                    } else {
                        Toast.makeText(this, "No cart items found.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load cart.", Toast.LENGTH_SHORT).show();
                });
    }


    private void placeOrder(){
        String address = edtAddress.getText().toString().trim();
        if (address.isEmpty()) {
            Toast.makeText(this, "Please enter an address.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (cartItemList.isEmpty()) {
            Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        orderId = userId;

        InitRequest req = new InitRequest();
        req.setMerchantId("1222881");       // Merchant ID
        req.setCurrency("LKR");             // Currency code LKR/USD/GBP/EUR/AUD
        req.setAmount(totalPrice);             // Final Amount to be charged
        req.setOrderId(orderId);        // Unique Reference ID
        req.setItemsDescription("Fidocart");  // Item description title
        req.setCustom1("This is the custom message 1");
        req.setCustom2("This is the custom message 2");
        req.getCustomer().setFirstName(firstName);
        req.getCustomer().setLastName(lastName);
        req.getCustomer().setEmail(email);
        req.getCustomer().setPhone(mobile);
        req.getCustomer().getAddress().setAddress("No.1, Galle Road");
        req.getCustomer().getAddress().setCity("Colombo");
        req.getCustomer().getAddress().setCountry("Sri Lanka");

        Intent intent = new Intent(this, PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);
        startActivityForResult(intent, 11001);

    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 11001 && data != null && data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
            PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);
            if (resultCode == Activity.RESULT_OK) {
                String msg;
                if (response != null) {
                    if (response.isSuccess()) {
                        msg = "Activity result:" + response.getData().toString();
                        //successCustomToast("Payment Successful!", CheckoutActivity.this);
                        Toast.makeText(this, "Payment Successful", Toast.LENGTH_SHORT).show();
                        afterplaceOrder();

                    } else {
                        msg = "Result:" + response.toString();
                    }
                } else {
                    msg = "Result: no response";
                }

            } else if (resultCode == Activity.RESULT_CANCELED) {
                if (response != null) {



                } else {

                }

            }
        }
    }


    private void afterplaceOrder() {

        String address = edtAddress.getText().toString().trim();

        // Create Order Data
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("userId", userId);
        orderData.put("userName", tvUserName.getText().toString());
        orderData.put("userMobile", tvUserMobile.getText().toString().replace("Mobile: ", ""));
        orderData.put("userAddress", address);
        orderData.put("totalPrice", totalPrice);
        orderData.put("orderDate", Timestamp.now());
        orderData.put("orderStatus", "Pending");

        // Convert Cart Items to Firestore format
        List<Map<String, Object>> orderItems = new ArrayList<>();
        for (CartItem item : cartItemList) {
            Map<String, Object> productMap = new HashMap<>();
            productMap.put("name", item.getProductName());
            productMap.put("quantity", item.getProductQuantity());
            productMap.put("price", item.getProductPrice());
            orderItems.add(productMap);
        }
        orderData.put("orderItems", orderItems);

        // Save Order
        CollectionReference ordersRef = db.collection("orders");
        DocumentReference newOrderRef = ordersRef.document(); // Generate Order ID
        orderData.put("orderId", newOrderRef.getId());

        newOrderRef.set(orderData)
                .addOnSuccessListener(aVoid -> {
                    // Clear Cart after Order Placement
                    clearCart();
                    Toast.makeText(CheckoutActivity.this, "Order Placed Successfully!", Toast.LENGTH_SHORT).show();
                    Intent intentPayment = new Intent(CheckoutActivity.this, PaymentCompleteActivity.class);
                    startActivity(intentPayment);
                })
                .addOnFailureListener(e -> Toast.makeText(CheckoutActivity.this, "Failed to place order.", Toast.LENGTH_SHORT).show());
    }

    private void clearCart() {
        db.collection("cart").whereEqualTo("userId", userId).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    WriteBatch batch = db.batch();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        batch.delete(doc.getReference());
                    }
                    batch.commit();
                });
    }
}
