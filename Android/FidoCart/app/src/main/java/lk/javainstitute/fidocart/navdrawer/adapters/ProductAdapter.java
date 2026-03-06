package lk.javainstitute.fidocart.navdrawer.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import lk.javainstitute.fidocart.R;
import lk.javainstitute.fidocart.SingleProductActivity;
import lk.javainstitute.fidocart.navdrawer.models.Product;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> productList;

    private List<Product> filteredList;

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;

        this.filteredList = new ArrayList<>(productList);
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {

        Product product = filteredList.get(position);


        holder.tvProductName.setText(product.getName());
        holder.tvProductPrice.setText("Rs." + product.getPrice());


        if (product.getImages() != null && !product.getImages().isEmpty()) {
            Glide.with(context).load(product.getImages().get(0)).into(holder.ivProductImage);
        } else {

            holder.ivProductImage.setImageResource(R.drawable.ic_success);
        }

        holder.ivProductImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent productIntent = new Intent(context, SingleProductActivity.class);
                productIntent.putExtra("productId",product.getProductId());
                context.startActivity(productIntent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }


    public void filter(String query) {
        query = query.toLowerCase();
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(productList);
        } else {
            for (Product product : productList) {
                if (product.getName().toLowerCase().contains(query)) {
                    filteredList.add(product);
                }
            }
        }
        notifyDataSetChanged();
    }

    public class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvProductPrice;
        ImageView ivProductImage;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
        }
    }
}
