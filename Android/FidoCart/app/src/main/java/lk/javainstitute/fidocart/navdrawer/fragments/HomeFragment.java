package lk.javainstitute.fidocart.navdrawer.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.appcompat.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.navdrawer.models.Product;
import lk.javainstitute.fidocart.navdrawer.adapters.ProductAdapter;

public class HomeFragment extends Fragment {

    private SearchView searchView;
    private LottieAnimationView lottieAnimationView;
    private Button btnCategory1, btnCategory2, btnCategory3, btnCategory4;
    private RecyclerView recyclerViewProducts;
    private ProductAdapter productAdapter;
    private List<Product> productList = new ArrayList<>();
    private FirebaseFirestore db;

    public HomeFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);


        db = FirebaseFirestore.getInstance();


        searchView = view.findViewById(R.id.searchView);
        lottieAnimationView = view.findViewById(R.id.lottieAnimationView);
        btnCategory1 = view.findViewById(R.id.btnCategory1);
        btnCategory2 = view.findViewById(R.id.btnCategory2);
        btnCategory3 = view.findViewById(R.id.btnCategory3);
        btnCategory4 = view.findViewById(R.id.btnCategory4);
        recyclerViewProducts = view.findViewById(R.id.recyclerViewProducts);



        recyclerViewProducts.setLayoutManager(new GridLayoutManager(getContext(), 2));
        productAdapter = new ProductAdapter(getContext(), productList);
        recyclerViewProducts.setAdapter(productAdapter);


        loadCategories();


        loadProducts();



        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                productAdapter.filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                productAdapter.filter(newText);
                return false;
            }
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


    }

    private void loadCategories() {
        CollectionReference categoriesRef = db.collection("categories");

        categoriesRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                int index = 0;
                for (QueryDocumentSnapshot document : task.getResult()) {
                    String categoryName = document.getString("name");
//                    if (index == 0) btnCategory1.setText(categoryName);
//                    else if (index == 1) btnCategory2.setText(categoryName);
//                    else if (index == 2) btnCategory3.setText(categoryName);
//                    else if (index == 3) btnCategory4.setText(categoryName);

//                    if (index == 0) {
//                        //btnCategory1.setText(categoryName);
//                        btnCategory1.setHint(categoryName);
//                    } else if (index == 1) {
//                        //btnCategory2.setText(categoryName);
//                        btnCategory2.setHint(categoryName);
//                    } else if (index == 2) {
//                        //btnCategory3.setText(categoryName);
//                        btnCategory3.setHint(categoryName);
//                    } else if (index == 3) {
//                        //btnCategory4.setText(categoryName);
//                        btnCategory4.setHint(categoryName);
//                    }

                    index++;
                    if (index >= 4) break;
                }
            } else {
                Toast.makeText(getContext(), "Failed to load categories", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProducts() {
        db.collection("products").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                productList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Product product = document.toObject(Product.class);
                    productList.add(product);
                    Log.i("FidocartLog","Product load");
                }
                productAdapter.filter("");
                productAdapter.notifyDataSetChanged();
            } else {
                Toast.makeText(getContext(), "Failed to load products", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
