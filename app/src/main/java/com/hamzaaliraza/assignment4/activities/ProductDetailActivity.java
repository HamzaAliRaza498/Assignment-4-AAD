package com.hamzaaliraza.assignment4.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.hamzaaliraza.assignment4.R;
import com.hamzaaliraza.assignment4.models.Product;
import com.hamzaaliraza.assignment4.utils.PreferenceManager;
import com.hamzaaliraza.assignment4.utils.ThemeManager;

import java.util.Locale;

/**
 * ProductDetailActivity - Display product details
 * Section 6.3: Popup Menu implementation
 * Section 7: WebView Integration (launches WebView)
 */
public class ProductDetailActivity extends AppCompatActivity {

    private ImageView ivProduct;
    private TextView tvTitle, tvDescription, tvPrice, tvBrand, tvCategory, tvRating, tvStock;
    private Button btnOpenWeb, btnMore;

    private Product product;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        preferenceManager = new PreferenceManager(this);
        ThemeManager.applyTheme(this, preferenceManager.getTheme());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Product Details");
        }

        initViews();
        loadProductData();
        setupClickListeners();
    }

    private void initViews() {
        ivProduct = findViewById(R.id.ivProductDetail);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvPrice = findViewById(R.id.tvDetailPrice);
        tvBrand = findViewById(R.id.tvDetailBrand);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvRating = findViewById(R.id.tvDetailRating);
        tvStock = findViewById(R.id.tvDetailStock);
        btnOpenWeb = findViewById(R.id.btnOpenWeb);
        btnMore = findViewById(R.id.btnMoreActions);
    }

    private void loadProductData() {
        // Get product from intent
        product = (Product) getIntent().getSerializableExtra("product");

        if (product != null) {
            tvTitle.setText(product.getTitle());
            tvDescription.setText(product.getDescription());
            tvPrice.setText(String.format(Locale.getDefault(), "$%.2f", product.getPrice()));
            tvBrand.setText("Brand: " + (product.getBrand() != null ? product.getBrand() : "Unknown"));
            tvCategory.setText("Category: " + (product.getCategory() != null ? product.getCategory() : "Unknown"));
            tvRating.setText(String.format(Locale.getDefault(), "Rating: ⭐ %.1f", product.getRating()));
            tvStock.setText("Stock: " + product.getStock() + " units");

            // Load image
            if (product.getThumbnail() != null && !product.getThumbnail().isEmpty()) {
                Glide.with(this)
                        .load(product.getThumbnail())
                        .placeholder(R.drawable.ic_placeholder)
                        .error(R.drawable.ic_error)
                        .into(ivProduct);
            }
        }
    }

    private void setupClickListeners() {
        // Section 7: Open WebView
        btnOpenWeb.setOnClickListener(v -> {
            if (product != null && product.getThumbnail() != null) {
                Intent intent = new Intent(ProductDetailActivity.this, WebViewActivity.class);
                intent.putExtra("url", "https://dummyjson.com/products/" + product.getId());
                intent.putExtra("title", product.getTitle());
                startActivity(intent);
            } else {
                Toast.makeText(this, "No web URL available", Toast.LENGTH_SHORT).show();
            }
        });

        // Section 6.3: Popup Menu
        btnMore.setOnClickListener(v -> {
            showPopupMenu(v);
        });
    }

    /**
     * Section 6.3: Popup Menu for quick actions
     */
    private void showPopupMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenuInflater().inflate(R.menu.popup_menu_detail, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.popup_share) {
                shareProduct();
                return true;
            } else if (id == R.id.popup_edit) {
                editProduct();
                return true;
            } else if (id == R.id.popup_view_web) {
                btnOpenWeb.performClick();
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    private void shareProduct() {
        if (product != null) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, product.getTitle());
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    product.getTitle() + "\n" +
                            "Price: $" + product.getPrice() + "\n" +
                            product.getDescription());
            startActivity(Intent.createChooser(shareIntent, "Share Product"));
        }
    }

    private void editProduct() {
        Intent intent = new Intent(ProductDetailActivity.this, AddEditProductActivity.class);
        intent.putExtra("product", product);
        intent.putExtra("isEdit", true);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Section 9: Handle configuration changes
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (product != null) {
            outState.putSerializable("product", product);
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null && product == null) {
            product = (Product) savedInstanceState.getSerializable("product");
            loadProductData();
        }
    }
}
