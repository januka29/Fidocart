package lk.javainstitute.fidocart.admindrawer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.admindrawer.models.ManageOrder;

public class ManageOrderAdapter extends RecyclerView.Adapter<ManageOrderAdapter.ManageOrderViewHolder> {
    private final List<ManageOrder> manageOrderList;
    private final OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(ManageOrder manageOrder, int position);
    }

    public ManageOrderAdapter(List<ManageOrder> manageOrderList, OnOrderClickListener listener) {
        this.manageOrderList = manageOrderList;
        this.listener = listener;
    }

    @Override
    public ManageOrderViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manage_orders, parent, false);
        return new ManageOrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ManageOrderViewHolder holder, int position) {
        holder.bind(manageOrderList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return manageOrderList.size();
    }

    public static class ManageOrderViewHolder extends RecyclerView.ViewHolder {
        TextView orderId, orderDate, userName, userAddress, userMobile, totalPrice;
        RecyclerView orderItemsRecyclerView;
        Button btnPending, btnProcessing, btnDelivered;
        LinearLayout buttonsLayout;

        public ManageOrderViewHolder(View itemView) {
            super(itemView);
            orderId = itemView.findViewById(R.id.orderId);
            orderDate = itemView.findViewById(R.id.orderDate);
            userName = itemView.findViewById(R.id.userName);
            userAddress = itemView.findViewById(R.id.userAddress);
            userMobile = itemView.findViewById(R.id.userMobile);
            totalPrice = itemView.findViewById(R.id.totalPrice);
            orderItemsRecyclerView = itemView.findViewById(R.id.orderItemsRecyclerView);
            buttonsLayout = itemView.findViewById(R.id.buttonsLayout);
            btnPending = itemView.findViewById(R.id.btnPending);
            btnProcessing = itemView.findViewById(R.id.btnProcessing);
            btnDelivered = itemView.findViewById(R.id.btnDelivered);

            orderItemsRecyclerView.setLayoutManager(new LinearLayoutManager(itemView.getContext()));
        }

        public void bind(final ManageOrder manageOrder, final OnOrderClickListener listener) {
            orderId.setText("Order ID: " + manageOrder.getOrderId());
            orderDate.setText("Order Date: " + manageOrder.getOrderDate());
            userName.setText("User Name: " + manageOrder.getUserName());
            userAddress.setText("Address: " + manageOrder.getUserAddress());
            userMobile.setText("Mobile: " + manageOrder.getUserMobile());
            totalPrice.setText("Total Price: Rs." + manageOrder.getTotalPrice());

            ManageOrderItemAdapter orderItemAdapter = new ManageOrderItemAdapter(manageOrder.getOrderItems());
            orderItemsRecyclerView.setAdapter(orderItemAdapter);


            itemView.setOnClickListener(v -> {
                boolean isVisible = orderItemsRecyclerView.getVisibility() == View.VISIBLE;
                orderItemsRecyclerView.setVisibility(isVisible ? View.GONE : View.VISIBLE);
                buttonsLayout.setVisibility(isVisible ? View.GONE : View.VISIBLE);
            });


            setButtonStatus(manageOrder.getOrderStatus());

            btnPending.setOnClickListener(v -> updateOrderStatus(manageOrder, "Pending"));
            btnProcessing.setOnClickListener(v -> updateOrderStatus(manageOrder, "Processing"));
            btnDelivered.setOnClickListener(v -> updateOrderStatus(manageOrder, "Delivered"));

            listener.onOrderClick(manageOrder, getAdapterPosition());
        }


        private void updateOrderStatus(ManageOrder manageOrder, String status) {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("orders").document(manageOrder.getOrderId())
                    .update("orderStatus", status)
                    .addOnSuccessListener(aVoid -> {
                        // Update button color
//                        updateButtonColors(status);
                        setButtonStatus(status);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(itemView.getContext(), "Error updating status", Toast.LENGTH_SHORT).show();
                    });
        }


        private void updateButtonColors(String status) {
            int primaryColor = itemView.getContext().getResources().getColor(R.color.primary_color);


            btnPending.setBackgroundTintList(itemView.getContext().getColorStateList(android.R.color.darker_gray));
            btnProcessing.setBackgroundTintList(itemView.getContext().getColorStateList(android.R.color.darker_gray));
            btnDelivered.setBackgroundTintList(itemView.getContext().getColorStateList(android.R.color.darker_gray));


            switch (status) {
                case "Pending":
                    btnPending.setBackgroundTintList(itemView.getContext().getColorStateList(primaryColor));
                    break;
                case "Processing":
                    btnProcessing.setBackgroundTintList(itemView.getContext().getColorStateList(primaryColor));
                    break;
                case "Delivered":
                    btnDelivered.setBackgroundTintList(itemView.getContext().getColorStateList(primaryColor));
                    break;
            }
        }



        private void setButtonStatus(String orderStatus) {
            //String orderStatus = manageOrder.getOrderStatus();


            int primaryColor = ContextCompat.getColor(itemView.getContext(), R.color.primary_color);


            btnPending.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.darker_gray));
            btnProcessing.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.darker_gray));
            btnDelivered.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.darker_gray));


            switch (orderStatus) {
                case "Pending":
                    btnPending.setBackgroundColor(primaryColor);
                    break;
                case "Processing":
                    btnProcessing.setBackgroundColor(primaryColor);
                    break;
                case "Delivered":
                    btnDelivered.setBackgroundColor(primaryColor);
                    break;
            }
        }





    }

}
