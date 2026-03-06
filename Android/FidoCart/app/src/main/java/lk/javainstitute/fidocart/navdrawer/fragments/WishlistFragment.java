package lk.javainstitute.fidocart.navdrawer.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.UserSigninActivity;
import lk.javainstitute.fidocart.navdrawer.adapters.WishlistAdapter;
import lk.javainstitute.fidocart.navdrawer.models.WishlistItem;

public class WishlistFragment extends Fragment {

    private RecyclerView recyclerViewWishlist;
    private WishlistAdapter wishlistAdapter;
    private List<WishlistItem> wishlistItemList;
    private FirebaseFirestore db;
    private String userId;

    public WishlistFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_wishlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        db = FirebaseFirestore.getInstance();
        recyclerViewWishlist = view.findViewById(R.id.recyclerViewWishlist);
        recyclerViewWishlist.setLayoutManager(new LinearLayoutManager(getContext()));


        wishlistItemList = new ArrayList<>();
        wishlistAdapter = new WishlistAdapter(wishlistItemList, getContext());
        recyclerViewWishlist.setAdapter(wishlistAdapter);


        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userId = sharedPreferences.getString("user_id", null);


        if (userId!=null) {
            fetchWishlistItems();
        }else{
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchWishlistItems1() {
        db.collection("wishlist")
                .document(userId)
                .collection("products")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null) {
                            wishlistItemList.clear();
                            Log.i("fidocartLog","wishlist loaded");
                            for (DocumentSnapshot document : querySnapshot.getDocuments()) {

                                String productId = document.getId();
                                String name = document.getString("name");
                                String imageUrl = document.getString("imageUrl");
                                double price = document.getDouble("price");
                                WishlistItem wishlistItem = new WishlistItem(productId, name, imageUrl, price);
                                wishlistItemList.add(wishlistItem);
                            }


                            wishlistAdapter.notifyDataSetChanged();
                        }
                    } else {
                        Toast.makeText(getContext(), "Error fetching wishlist", Toast.LENGTH_SHORT).show();
                    }
                });
    }



    private void fetchWishlistItems() {
        db.collection("wishlist")
                .document(userId)
                .collection("products")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null && !querySnapshot.isEmpty()) {
                            wishlistItemList.clear();
                            Log.i("fidocartLog", "Wishlist loaded with " + querySnapshot.size() + " items.");


                            for (DocumentSnapshot document : querySnapshot.getDocuments()) {

                                String productId = document.getId();
                                String name = document.getString("name");
                                String imageUrl = document.getString("imageUrl");
                                double price = document.getDouble("price") != null ? document.getDouble("price") : 0.0;


                                Log.i("fidocartLog", "Product ID: " + productId + ", Name: " + name + ", Price: " + price);


                                WishlistItem wishlistItem = new WishlistItem(productId, name, imageUrl, price);
                                wishlistItemList.add(wishlistItem);
                            }


                            wishlistAdapter.notifyDataSetChanged();
                        } else {
                            Log.i("fidocartLog", "No products found in wishlist.");
                            Toast.makeText(getContext(), "No products in wishlist.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e("fidocartLog", "Error fetching wishlist: " + task.getException().getMessage());
                        Toast.makeText(getContext(), "Error fetching wishlist", Toast.LENGTH_SHORT).show();
                    }
                });
    }



}
