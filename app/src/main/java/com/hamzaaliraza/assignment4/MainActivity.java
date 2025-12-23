package com.hamzaaliraza.assignment4;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.hamzaaliraza.assignment4.activities.AddEditProductActivity;
import com.hamzaaliraza.assignment4.activities.LoginActivity;
import com.hamzaaliraza.assignment4.activities.ProductDetailActivity;
import com.hamzaaliraza.assignment4.adapters.ProductAdapter;
import com.hamzaaliraza.assignment4.database.ProductDAO;
import com.hamzaaliraza.assignment4.models.Product;
import com.hamzaaliraza.assignment4.network.ApiClient;
import com.hamzaaliraza.assignment4.network.ApiService;
import com.hamzaaliraza.assignment4.utils.PreferenceManager;
import com.hamzaaliraza.assignment4.utils.ThemeManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * MainActivity - Product List Screen
 * Section 3: Web Services / API Integration
 * Section 4: Local Data Persistence (SQLite)
 * Section 5: Adapter Implementation
 * Section 6: Menu Implementation and Navigation
 * Section 9: Activity Lifecycle and State Management
 */
public class MainActivity extends AppCompatActivity {

    // UI Components
    private RecyclerView recyclerView;
    private ProductAdapter productAdapter;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fabAdd;

    // Data
    private ProductDAO productDAO;
    private PreferenceManager preferenceManager;
    private List<Product> productList;
    private Product selectedProduct;
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        preferenceManager = new PreferenceManager(this);

        // Section 1: Apply saved theme
        ThemeManager.applyTheme(this, preferenceManager.getTheme());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize components
        initViews();
        setupRecyclerView();
        setupDatabase();

        // Load data
        if (savedInstanceState != null) {
            // Restore state after rotation
            restoreState(savedInstanceState);
        } else {
            loadProducts();
        }
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewProducts);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        fabAdd = findViewById(R.id.fabAddProduct);

        // Set title with username
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Welcome, " + preferenceManager.getUserName());
        }

        // Swipe to refresh
        swipeRefreshLayout.setOnRefreshListener(() -> {
            fetchProductsFromAPI();
        });

        // FAB click to add product
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditProductActivity.class);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        productList = new ArrayList<>();
        productAdapter = new ProductAdapter(this, productList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(productAdapter);
        recyclerView.setHasFixedSize(true);

        // Item click listeners
        productAdapter.setOnItemClickListener(new ProductAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Product product) {
                openProductDetail(product);
            }

            @Override
            public void onItemLongClick(Product product, int position) {
                selectedProduct = product;
                selectedPosition = position;
            }
        });
    }

    private void setupDatabase() {
        productDAO = new ProductDAO(this);
    }

    /**
     * Load products - Try from DB first, then API if empty
     * Section 4: Offline mode support
     */
    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);

        android.util.Log.d("MainActivity", "Loading products...");

        // Load from database first
        new Thread(() -> {
            List<Product> productsFromDB = productDAO.getAllProducts();

            android.util.Log.d("MainActivity",
                    "Products from DB: " + (productsFromDB != null ? productsFromDB.size() : "null"));

            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);

                android.util.Log.d("MainActivity", "ProgressBar visibility set to GONE");
                android.util.Log.d("MainActivity", "RecyclerView visibility: " + recyclerView.getVisibility());

                if (productsFromDB != null && !productsFromDB.isEmpty()) {
                    // Data available offline
                    productList.clear();
                    productList.addAll(productsFromDB);

                    android.util.Log.d("MainActivity", "ProductList size after adding: " + productList.size());
                    android.util.Log.d("MainActivity",
                            "Adapter item count before notify: " + productAdapter.getItemCount());

                    productAdapter.notifyDataSetChanged();

                    android.util.Log.d("MainActivity",
                            "Adapter item count after notify: " + productAdapter.getItemCount());

                    recyclerView.setVisibility(View.VISIBLE);
                    tvEmpty.setVisibility(View.GONE);

                    Toast.makeText(this, "Loaded " + productsFromDB.size() + " products from local storage",
                            Toast.LENGTH_SHORT).show();
                } else {
                    // No offline data, fetch from API
                    android.util.Log.d("MainActivity", "No products in DB, fetching from API");
                    fetchProductsFromAPI();
                }
            });
        }).start();
    }

    /**
     * Fetch products from API
     * Section 3: API Integration
     */
    private void fetchProductsFromAPI() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
        swipeRefreshLayout.setRefreshing(true);

        ApiService apiService = ApiClient.getApiService();
        Call<ApiService.ProductResponse> call = apiService.getProductsLimited();

        call.enqueue(new Callback<ApiService.ProductResponse>() {
            @Override
            public void onResponse(Call<ApiService.ProductResponse> call,
                    Response<ApiService.ProductResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    List<Product> products = response.body().getProducts();

                    if (products != null && !products.isEmpty()) {
                        // Save to database
                        saveProductsToDatabase(products);

                        // Update UI
                        productList.clear();
                        productList.addAll(products);
                        productAdapter.notifyDataSetChanged();

                        recyclerView.setVisibility(View.VISIBLE);
                        tvEmpty.setVisibility(View.GONE);

                        Toast.makeText(MainActivity.this,
                                "Fetched " + products.size() + " products from API",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this,
                                "API returned empty product list",
                                Toast.LENGTH_LONG).show();
                        showEmpty();
                    }
                } else {
                    Toast.makeText(MainActivity.this,
                            "API Error: " + response.code() + " - " + response.message(),
                            Toast.LENGTH_LONG).show();
                    handleAPIError();
                }
            }

            @Override
            public void onFailure(Call<ApiService.ProductResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                progressBar.setVisibility(View.GONE);

                Toast.makeText(MainActivity.this,
                        "Network Error: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
                handleAPIError();
            }
        });
    }

    /**
     * Save products to SQLite database
     * Section 4: Local Data Persistence
     */
    private void saveProductsToDatabase(List<Product> products) {
        new Thread(() -> {
            productDAO.insertProducts(products);
            runOnUiThread(() -> {
                // Data saved
            });
        }).start();
    }

    private void handleAPIError() {
        Toast.makeText(this, "Failed to fetch from API. Showing offline data.",
                Toast.LENGTH_LONG).show();

        // Try loading from database as fallback
        new Thread(() -> {
            List<Product> productsFromDB = productDAO.getAllProducts();
            runOnUiThread(() -> {
                if (productsFromDB != null && !productsFromDB.isEmpty()) {
                    productList.clear();
                    productList.addAll(productsFromDB);
                    productAdapter.notifyDataSetChanged();

                    recyclerView.setVisibility(View.VISIBLE);
                    tvEmpty.setVisibility(View.GONE);
                } else {
                    showEmpty();
                }
            });
        }).start();
    }

    private void showEmpty() {
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.VISIBLE);
        tvEmpty.setText("No products available.\nPull to refresh or add manually.");
    }

    /**
     * Section 6.1: Options Menu - Global actions
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        // Setup search
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint("Search products...");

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

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_refresh) {
            fetchProductsFromAPI();
            return true;
        } else if (id == R.id.action_theme) {
            showThemeDialog();
            return true;
        } else if (id == R.id.action_logout) {
            handleLogout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Section 6.2: Context Menu - Item-specific actions
     */
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu_product, menu);
        menu.setHeaderTitle("Product Actions");
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (selectedProduct != null) {
            if (id == R.id.context_view) {
                openProductDetail(selectedProduct);
                return true;
            } else if (id == R.id.context_edit) {
                editProduct(selectedProduct);
                return true;
            } else if (id == R.id.context_delete) {
                confirmDelete(selectedProduct, selectedPosition);
                return true;
            }
        }

        return super.onContextItemSelected(item);
    }

    /**
     * Section 1: Theme switching dialog
     */
    private void showThemeDialog() {
        String[] themes = { "Light Theme", "Dark Theme", "Custom Theme" };
        int currentTheme = preferenceManager.getTheme();

        new AlertDialog.Builder(this)
                .setTitle("Choose Theme")
                .setSingleChoiceItems(themes, currentTheme, (dialog, which) -> {
                    preferenceManager.setTheme(which);
                    dialog.dismiss();
                    recreate(); // Recreate activity to apply theme
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void handleLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    preferenceManager.logout();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void openProductDetail(Product product) {
        Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
        intent.putExtra("product", product);
        startActivity(intent);
    }

    private void editProduct(Product product) {
        Intent intent = new Intent(MainActivity.this, AddEditProductActivity.class);
        intent.putExtra("product", product);
        intent.putExtra("isEdit", true);
        startActivity(intent);
    }

    private void confirmDelete(Product product, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete " + product.getTitle() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteProduct(product, position);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteProduct(Product product, int position) {
        new Thread(() -> {
            int deleted = productDAO.deleteProduct(product.getId());
            runOnUiThread(() -> {
                if (deleted > 0) {
                    productAdapter.removeProduct(position);
                    Toast.makeText(this, "Product deleted", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to delete product", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    /**
     * Section 9: Activity Lifecycle - Save state
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("productCount", productList.size());
    }

    private void restoreState(Bundle savedInstanceState) {
        // State restored, reload from database
        loadProducts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning from other activities
        new Thread(() -> {
            List<Product> productsFromDB = productDAO.getAllProducts();
            runOnUiThread(() -> {
                if (productsFromDB != null && !productsFromDB.isEmpty()) {
                    productList.clear();
                    productList.addAll(productsFromDB);
                    productAdapter.notifyDataSetChanged();

                    recyclerView.setVisibility(View.VISIBLE);
                    tvEmpty.setVisibility(View.GONE);
                }
            });
        }).start();
    }
}
