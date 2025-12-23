package com.hamzaaliraza.assignment4.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hamzaaliraza.assignment4.R;
import com.hamzaaliraza.assignment4.database.ProductDAO;
import com.hamzaaliraza.assignment4.models.Product;
import com.hamzaaliraza.assignment4.utils.PreferenceManager;
import com.hamzaaliraza.assignment4.utils.ThemeManager;

/**
 * AddEditProductActivity - Add or Edit products
 * Section 4: CRUD operations
 * Section 8: Input Controls and UI Interaction
 */
public class AddEditProductActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etPrice, etBrand, etThumbnail;
    private Spinner spinnerCategory;
    private Button btnSave;

    private ProductDAO productDAO;
    private PreferenceManager preferenceManager;
    private Product productToEdit;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        preferenceManager = new PreferenceManager(this);
        ThemeManager.applyTheme(this, preferenceManager.getTheme());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setupSpinner();
        setupDatabase();
        checkEditMode();
        setupClickListeners();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etProductTitle);
        etDescription = findViewById(R.id.etProductDescription);
        etPrice = findViewById(R.id.etProductPrice);
        etBrand = findViewById(R.id.etProductBrand);
        etThumbnail = findViewById(R.id.etProductThumbnail);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSaveProduct);
    }

    /**
     * Section 8: Spinner control
     */
    private void setupSpinner() {
        String[] categories = {
                "Select Category",
                "smartphones",
                "laptops",
                "fragrances",
                "skincare",
                "groceries",
                "home-decoration",
                "furniture",
                "tops",
                "womens-dresses",
                "mens-shoes",
                "mens-watches",
                "womens-watches",
                "sunglasses",
                "automotive",
                "motorcycle",
                "lighting"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupDatabase() {
        productDAO = new ProductDAO(this);
    }

    private void checkEditMode() {
        // Check if editing existing product
        isEditMode = getIntent().getBooleanExtra("isEdit", false);
        productToEdit = (Product) getIntent().getSerializableExtra("product");

        if (isEditMode && productToEdit != null) {
            // Edit mode - populate fields
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Edit Product");
            }
            populateFields();
        } else {
            // Add mode
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Add New Product");
            }
        }
    }

    private void populateFields() {
        etTitle.setText(productToEdit.getTitle());
        etDescription.setText(productToEdit.getDescription());
        etPrice.setText(String.valueOf(productToEdit.getPrice()));
        etBrand.setText(productToEdit.getBrand());
        etThumbnail.setText(productToEdit.getThumbnail());

        // Set spinner selection
        if (productToEdit.getCategory() != null) {
            ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerCategory.getAdapter();
            int position = adapter.getPosition(productToEdit.getCategory());
            if (position >= 0) {
                spinnerCategory.setSelection(position);
            }
        }
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveProduct());
    }

    /**
     * Section 8: Input validation and save
     */
    private void saveProduct() {
        // Validate inputs
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String brand = etBrand.getText().toString().trim();
        String thumbnail = etThumbnail.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        // Validation
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Description is required");
            etDescription.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(priceStr)) {
            etPrice.setError("Price is required");
            etPrice.requestFocus();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) {
                etPrice.setError("Price must be greater than 0");
                etPrice.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etPrice.setError("Invalid price format");
            etPrice.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(brand)) {
            etBrand.setError("Brand is required");
            etBrand.requestFocus();
            return;
        }

        if (category.equals("Select Category")) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create or update product
        Product product;
        if (isEditMode && productToEdit != null) {
            product = productToEdit;
            product.setTitle(title);
            product.setDescription(description);
            product.setPrice(price);
            product.setBrand(brand);
            product.setCategory(category);
            product.setThumbnail(thumbnail);
        } else {
            // Generate new ID (use timestamp for uniqueness)
            int newId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
            product = new Product(newId, title, description, price, brand, category, thumbnail);
        }

        // Save to database
        new Thread(() -> {
            long result;
            if (isEditMode) {
                result = productDAO.updateProduct(product);
            } else {
                result = productDAO.insertProduct(product);
            }

            runOnUiThread(() -> {
                if (result > 0 || isEditMode) {
                    Toast.makeText(this,
                            isEditMode ? "Product updated successfully" : "Product added successfully",
                            Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to save product", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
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
     * Section 9: Save state on rotation
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("title", etTitle.getText().toString());
        outState.putString("description", etDescription.getText().toString());
        outState.putString("price", etPrice.getText().toString());
        outState.putString("brand", etBrand.getText().toString());
        outState.putString("thumbnail", etThumbnail.getText().toString());
        outState.putInt("categoryPosition", spinnerCategory.getSelectedItemPosition());
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            etTitle.setText(savedInstanceState.getString("title"));
            etDescription.setText(savedInstanceState.getString("description"));
            etPrice.setText(savedInstanceState.getString("price"));
            etBrand.setText(savedInstanceState.getString("brand"));
            etThumbnail.setText(savedInstanceState.getString("thumbnail"));
            spinnerCategory.setSelection(savedInstanceState.getInt("categoryPosition"));
        }
    }
}
