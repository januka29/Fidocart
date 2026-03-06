package lk.javainstitute.fidocart.navdrawer.adapters;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.List;

import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.SingleProductActivity;
import lk.javainstitute.fidocart.navdrawer.models.CartItem;
import lk.javainstitute.fidocart.navdrawer.models.Product;
import lk.javainstitute.fidocart.navdrawer.models.WishlistItem;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<CartItem> productList = new ArrayList<>();
    private Context context;

    public CartAdapter(List<CartItem> productList, Context context) {
        if (productList != null) {
            this.productList = productList;
        } else {
            this.productList = new ArrayList<>();
        }
        this.context = context;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart_product, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem product = productList.get(position);

        // Load product image using Glide
        Glide.with(context).load(product.getProductImageUrl()).into(holder.imgProduct);

        // Set product name and price
        holder.tvProductName.setText(product.getProductName());
        holder.tvProductPrice.setText("Rs. " + String.valueOf(product.getProductPrice()));
        holder.tvQuantity.setText(String.valueOf(product.getProductQuantity()));

        holder.imgProduct.setOnClickListener(v -> {
            Intent intent = new Intent(context, SingleProductActivity.class);
            intent.putExtra("productId",product.getProductId());
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {

            productList.remove(position);
            removeItemFromCart(product);

            notifyItemRemoved(position);
            notifyItemRangeChanged(position, productList.size());


            Toast.makeText(context, "Product removed from cart", Toast.LENGTH_SHORT).show();

        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    private void removeItemFromCart(CartItem item) {

        SharedPreferences sharedPreferences = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userId = sharedPreferences.getString("user_id", null);

        if (userId != null) {
            FirebaseFirestore db = FirebaseFirestore.getInstance();


            db.collection("cart")
                    .document(userId)
                    .update("items", FieldValue.arrayRemove(item))
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(context, "Item removed from cart", Toast.LENGTH_SHORT).show();

                        } else {
                            Toast.makeText(context, "Failed to remove item", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show();
        }
    }


    public static class CartViewHolder extends RecyclerView.ViewHolder {

        RoundedImageView imgProduct;
        TextView tvProductName, tvProductPrice, tvQuantity;
        ImageButton btnDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);


            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
