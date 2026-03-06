package lk.javainstitute.fidocart.admindrawer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.admindrawer.models.ManageOrderItem;

public class ManageOrderItemAdapter extends RecyclerView.Adapter<ManageOrderItemAdapter.ManageOrderItemViewHolder> {
    private List<ManageOrderItem> orderItemList;

    public ManageOrderItemAdapter(List<ManageOrderItem> orderItemList) {
        this.orderItemList = orderItemList;
    }

    @Override
    public ManageOrderItemViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manage_orders_products, parent, false);
        return new ManageOrderItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ManageOrderItemViewHolder holder, int position) {
        ManageOrderItem orderItem = orderItemList.get(position);
        holder.bind(orderItem);
    }

    @Override
    public int getItemCount() {
        return orderItemList.size();
    }

    public static class ManageOrderItemViewHolder extends RecyclerView.ViewHolder {
        TextView productName, productQty;

        public ManageOrderItemViewHolder(View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.productName);
            productQty = itemView.findViewById(R.id.productQty);
        }

        public void bind(ManageOrderItem orderItem) {
            productName.setText(orderItem.getProductName());
            productQty.setText(String.valueOf(orderItem.getQuantity()));
        }
    }
}

