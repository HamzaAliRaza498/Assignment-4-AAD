package com.hamzaaliraza.assignment4.adapters;

import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hamzaaliraza.assignment4.R;
import com.hamzaaliraza.assignment4.models.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * ProductAdapter - Custom RecyclerView Adapter
 * Displays products in a list with image, title, price, and rating
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> productList;
    private List<Product> productListFull; // For search functionality
    private OnItemClickListener itemClickListener;
    private int contextMenuPosition = -1;

    public interface OnItemClickListener {
        void onItemClick(Product product);

        void onItemLongClick(Product product, int position);
    }

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
        this.productListFull = new ArrayList<>(productList);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        android.util.Log.d("ProductAdapter", "Binding product at position " + position + ": " + product.getTitle());

        holder.tvTitle.setText(product.getTitle());
        holder.tvPrice.setText(String.format(Locale.getDefault(), "$%.2f", product.getPrice()));
        holder.tvBrand.setText(product.getBrand() != null ? product.getBrand() : "Unknown");
        holder.tvRating.setText(String.format(Locale.getDefault(), "⭐ %.1f", product.getRating()));

        // Load image using Glide
        if (product.getThumbnail() != null && !product.getThumbnail().isEmpty()) {
            Glide.with(context)
                    .load(product.getThumbnail())
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_error)
                    .centerCrop()
                    .into(holder.ivThumbnail);
        } else {
            holder.ivThumbnail.setImageResource(R.drawable.ic_placeholder);
        }

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(product);
            }
        });

        // Long click listener for context menu
        holder.itemView.setOnLongClickListener(v -> {
            contextMenuPosition = holder.getAdapterPosition();
            if (itemClickListener != null) {
                itemClickListener.onItemLongClick(product, contextMenuPosition);
            }
            return false; // Return false to show context menu
        });
    }

    @Override
    public int getItemCount() {
        int count = productList.size();
        android.util.Log.d("ProductAdapter", "getItemCount: " + count);
        return count;
    }

    /**
     * Update adapter data
     */
    public void updateData(List<Product> newProducts) {
        this.productList.clear();
        this.productList.addAll(newProducts);
        this.productListFull = new ArrayList<>(newProducts);
        notifyDataSetChanged();
    }

    /**
     * Add single product
     */
    public void addProduct(Product product) {
        productList.add(0, product);
        productListFull.add(0, product);
        notifyItemInserted(0);
    }

    /**
     * Remove product at position
     */
    public void removeProduct(int position) {
        if (position >= 0 && position < productList.size()) {
            productList.remove(position);
            notifyItemRemoved(position);
        }
    }

    /**
     * Get product at position
     */
    public Product getProduct(int position) {
        if (position >= 0 && position < productList.size()) {
            return productList.get(position);
        }
        return null;
    }

    /**
     * Search/Filter products
     */
    public void filter(String searchText) {
        productList.clear();

        if (searchText.isEmpty()) {
            productList.addAll(productListFull);
        } else {
            String searchLower = searchText.toLowerCase();
            for (Product product : productListFull) {
                if (product.getTitle().toLowerCase().contains(searchLower) ||
                        (product.getBrand() != null && product.getBrand().toLowerCase().contains(searchLower)) ||
                        (product.getCategory() != null && product.getCategory().toLowerCase().contains(searchLower))) {
                    productList.add(product);
                }
            }
        }
        notifyDataSetChanged();
    }

    public int getContextMenuPosition() {
        return contextMenuPosition;
    }

    /**
     * ViewHolder class
     */
    public static class ProductViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        ImageView ivThumbnail;
        TextView tvTitle;
        TextView tvPrice;
        TextView tvBrand;
        TextView tvRating;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);

            ivThumbnail = itemView.findViewById(R.id.ivProductThumbnail);
            tvTitle = itemView.findViewById(R.id.tvProductTitle);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            tvBrand = itemView.findViewById(R.id.tvProductBrand);
            tvRating = itemView.findViewById(R.id.tvProductRating);

            // Register for context menu
            itemView.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            menu.setHeaderTitle("Select Action");
            menu.add(Menu.NONE, 1, 1, "View Details");
            menu.add(Menu.NONE, 2, 2, "Edit");
            menu.add(Menu.NONE, 3, 3, "Delete");
        }
    }
}
