package lk.javainstitute.fidocart.navdrawer.adapters;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.navdrawer.models.CartItem;

public class CheckoutCartAdapter extends RecyclerView.Adapter<CheckoutCartAdapter.ViewHolder> {
    private List<CartItem> cartItemList;
    private Context context;

    public CheckoutCartAdapter(List<CartItem> cartItemList, Context context) {
        this.cartItemList = cartItemList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_checkout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = cartItemList.get(position);
        holder.tvProductName.setText(item.getProductName());
        holder.tvProductQty.setText("Qty: " + item.getProductQuantity());
        holder.tvProductPrice.setText("Rs. " + item.getProductPrice());
        Glide.with(context).load(item.getProductImageUrl()).into(holder.tvProductImage);
    }

    @Override
    public int getItemCount() {
        return cartItemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvProductQty, tvProductPrice;
        ImageView tvProductImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductQty = itemView.findViewById(R.id.tvProductQty);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvProductImage = itemView.findViewById(R.id.imgProduct);
        }
    }
}
