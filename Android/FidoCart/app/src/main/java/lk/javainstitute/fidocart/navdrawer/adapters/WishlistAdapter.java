package lk.javainstitute.fidocart.navdrawer.adapters;

import static java.security.AccessController.getContext;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.SingleProductActivity;
import lk.javainstitute.fidocart.navdrawer.models.WishlistItem;

public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.WishlistViewHolder> {

    private List<WishlistItem> wishlistItems;
    private Context context;

    public WishlistAdapter(List<WishlistItem> wishlistItems, Context context) {
        this.wishlistItems = wishlistItems;
        this.context = context;
    }

    @Override
    public WishlistViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_wishlist, parent, false);
        return new WishlistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(WishlistViewHolder holder, int position) {
        WishlistItem item = wishlistItems.get(position);
        Glide.with(context)
                .load(item.getImageUrl())
                .into(holder.productImage);
        holder.productName.setText(item.getName());
        holder.productPrice.setText("Rs. " + item.getPrice());

        holder.productImage.setOnClickListener(v -> {
            Intent intent = new Intent(context, SingleProductActivity.class);
            intent.putExtra("productId",item.getProductId());
            context.startActivity(intent);
        });


        holder.removeButton.setOnClickListener(v -> {
            removeItemFromWishlist(item);
        });
    }

    @Override
    public int getItemCount() {
        return wishlistItems.size();
    }

    public class WishlistViewHolder extends RecyclerView.ViewHolder {

        ImageView productImage;
        TextView productName, productPrice;
        ImageButton removeButton;

        public WishlistViewHolder(View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImage);
            productName = itemView.findViewById(R.id.productName);
            productPrice = itemView.findViewById(R.id.productPrice);
            removeButton = itemView.findViewById(R.id.btnRemove);
        }
    }


    private void removeItemFromWishlist(WishlistItem item) {

        SharedPreferences sharedPreferences = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userId = sharedPreferences.getString("user_id", null);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("wishlist")
                .document(userId)
                .collection("products")
                .document(item.getProductId())
                .delete()
                .addOnSuccessListener(aVoid -> {

                    int position = wishlistItems.indexOf(item);
                    if (position != -1) {
                        wishlistItems.remove(position);
                        notifyItemRemoved(position);
                        Toast.makeText(context, "Item removed from wishlist", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to remove item", Toast.LENGTH_SHORT).show();
                });
    }

}

