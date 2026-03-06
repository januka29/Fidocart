package lk.javainstitute.fidocart.navdrawer.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import lk.javainstitute.fidocart.CheckoutActivity;
import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.navdrawer.adapters.CartAdapter;
import lk.javainstitute.fidocart.navdrawer.models.CartItem;
import lk.javainstitute.fidocart.navdrawer.models.Product;

public class CartFragment extends Fragment {

    private RecyclerView recyclerViewCart;
    private TextView tvTotalPrice;
    private Button btnCheckout;
    private List<CartItem> cartProducts = new ArrayList<>();

    private CartAdapter cartAdapter;
    private FirebaseFirestore db;
    private double totalPrice = 0;

    public CartFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View rootView = inflater.inflate(R.layout.fragment_cart, container, false);

        recyclerViewCart = rootView.findViewById(R.id.recyclerViewCart);
        tvTotalPrice = rootView.findViewById(R.id.tvTotalPrice);
        btnCheckout = rootView.findViewById(R.id.btnCheckout);

        db = FirebaseFirestore.getInstance();
        cartAdapter = new CartAdapter(cartProducts, getContext());
        recyclerViewCart.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewCart.setAdapter(cartAdapter);

        loadCartProducts();

        btnCheckout.setOnClickListener(view -> {
            Toast.makeText(getActivity(), "Checkout clicked", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getContext(), CheckoutActivity.class);
            startActivity(intent);
        });

        return rootView;
    }

    private void loadCartProducts() {

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userId = sharedPreferences.getString("user_id", null);

        if (userId != null) {
            db.collection("cart").document(userId).get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            DocumentSnapshot doc = task.getResult();
                            if (doc.exists()) {
                                List<HashMap<String, Object>> items = (List<HashMap<String, Object>>) doc.get("items");
                                if (items != null) {
                                    cartProducts.clear();
                                    totalPrice = 0;

                                    for (HashMap<String, Object> itemMap : items) {

                                        String productId = (String) itemMap.get("productId");
                                        String productCategory = (String) itemMap.get("productCategory");
                                        String productImageUrl = (String) itemMap.get("productImageUrl");
                                        String productName = (String) itemMap.get("productName");
                                        double productPrice = (double) itemMap.get("productPrice");
                                        int productQuantity = ((Long) itemMap.get("productQuantity")).intValue();


                                        CartItem cartItem = new CartItem(productId, productName, productPrice, productQuantity, productImageUrl, productCategory);

                                        cartProducts.add(cartItem);
                                        totalPrice += productPrice * productQuantity;
                                    }

                                    tvTotalPrice.setText("Total: Rs. " + totalPrice);
                                    cartAdapter.notifyDataSetChanged();
                                }
                            }
                        } else {
                            Toast.makeText(getActivity(), "Failed to load cart products", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {

            Toast.makeText(getActivity(), "User not logged in", Toast.LENGTH_SHORT).show();
        }
    }


}
