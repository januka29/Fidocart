package lk.javainstitute.fidocart.admindrawer.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.admindrawer.adapters.ManageOrderAdapter;
import lk.javainstitute.fidocart.admindrawer.models.ManageOrder;
import lk.javainstitute.fidocart.admindrawer.models.ManageOrderItem;

public class ManageOrdersFragment extends Fragment {
    private RecyclerView ordersRecyclerView;
    private ManageOrderAdapter manageOrderAdapter;
    private List<ManageOrder> manageOrderList = new ArrayList<>();
    private FirebaseFirestore db;
    private CollectionReference ordersCollection;
    private ListenerRegistration ordersListener;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_manage_orders, container, false);

        db = FirebaseFirestore.getInstance();
        ordersCollection = db.collection("orders");

        ordersRecyclerView = view.findViewById(R.id.ordersRecyclerView);
        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        manageOrderAdapter = new ManageOrderAdapter(manageOrderList, (manageOrder, position) -> {
            Toast.makeText(getContext(), "Order clicked: " + manageOrder.getOrderId(), Toast.LENGTH_SHORT).show();
        });

        ordersRecyclerView.setAdapter(manageOrderAdapter);

        loadOrders();

        return view;
    }

    private void loadOrders() {
        ordersListener = ordersCollection.orderBy("orderDate", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .addSnapshotListener((querySnapshot, e) -> {
                    if (e != null) {
                        Toast.makeText(getContext(), "Error fetching orders: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (querySnapshot != null) {
                        manageOrderList.clear();
                        for (QueryDocumentSnapshot document : querySnapshot) {
                            String orderId = document.getId();
                            Timestamp orderDateTimeStamp = document.getTimestamp("orderDate");
                            String orderDate = orderDateTimeStamp != null
                                    ? new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(orderDateTimeStamp.toDate())
                                    : "Unknown Date";

                            String userName = document.getString("userName");
                            String userAddress = document.getString("userAddress");
                            String userMobile = document.getString("userMobile");
                            double totalPrice = document.getDouble("totalPrice") != null ? document.getDouble("totalPrice") : 0;
                            String orderStatus = document.getString("orderStatus");

                            List<ManageOrderItem> orderItems = new ArrayList<>();
                            List<Map<String, Object>> orderItemsArray = (List<Map<String, Object>>) document.get("orderItems");

                            if (orderItemsArray != null) {
                                for (Map<String, Object> item : orderItemsArray) {
                                    String productName = (String) item.get("name");
                                    int quantity = item.get("quantity") instanceof Long
                                            ? ((Long) item.get("quantity")).intValue()
                                            : 0;

                                    orderItems.add(new ManageOrderItem(productName, quantity));
                                }
                            }

                            manageOrderList.add(new ManageOrder(orderId, orderDate, userName, userAddress, userMobile, totalPrice, orderStatus, orderItems));
                        }

                        manageOrderAdapter.notifyDataSetChanged();
                    }
                });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (ordersListener != null) {
            ordersListener.remove();
        }
    }
}
