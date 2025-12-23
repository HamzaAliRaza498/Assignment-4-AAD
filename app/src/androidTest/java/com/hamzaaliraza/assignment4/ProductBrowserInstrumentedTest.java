package com.hamzaaliraza.assignment4;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.hamzaaliraza.assignment4.database.DatabaseHelper;
import com.hamzaaliraza.assignment4.database.ProductDAO;
import com.hamzaaliraza.assignment4.models.Product;
import com.hamzaaliraza.assignment4.utils.PreferenceManager;
import com.hamzaaliraza.assignment4.utils.ThemeManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Instrumented Tests - Run on Android device/emulator
 * Tests Android-specific functionality like SQLite, SharedPreferences, Themes
 */
@RunWith(AndroidJUnit4.class)
public class ProductBrowserInstrumentedTest {

    private Context context;
    private ProductDAO productDAO;
    private PreferenceManager preferenceManager;
    private DatabaseHelper databaseHelper;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        productDAO = new ProductDAO(context);
        preferenceManager = new PreferenceManager(context);
        databaseHelper = DatabaseHelper.getInstance(context);

        // Clear database before each test
        databaseHelper.clearDatabase();

        // Clear preferences before each test
        preferenceManager.clearAll();
    }

    @After
    public void tearDown() {
        // Clean up after tests
        databaseHelper.clearDatabase();
        preferenceManager.clearAll();
    }

    // ==================== Context Tests ====================

    @Test
    public void useAppContext() {
        assertEquals("com.hamzaaliraza.assignment4", context.getPackageName());
    }

    // ==================== Database Tests ====================

    @Test
    public void database_insertProduct_success() {
        Product product = createTestProduct(1, "Test Product", 99.99);

        long result = productDAO.insertProduct(product);

        assertTrue(result > 0 || result == 1); // Insert successful
    }

    @Test
    public void database_insertAndRetrieveProduct_dataMatches() {
        Product product = createTestProduct(1, "Test Product", 99.99);
        productDAO.insertProduct(product);

        Product retrieved = productDAO.getProductById(1);

        assertNotNull(retrieved);
        assertEquals(product.getId(), retrieved.getId());
        assertEquals(product.getTitle(), retrieved.getTitle());
        assertEquals(product.getPrice(), retrieved.getPrice(), 0.01);
    }

    @Test
    public void database_insertMultipleProducts_allRetrieved() {
        List<Product> products = List.of(
                createTestProduct(1, "Product 1", 10.0),
                createTestProduct(2, "Product 2", 20.0),
                createTestProduct(3, "Product 3", 30.0));

        productDAO.insertProducts(products);
        List<Product> retrieved = productDAO.getAllProducts();

        assertEquals(3, retrieved.size());
    }

    @Test
    public void database_updateProduct_changesReflected() {
        Product product = createTestProduct(1, "Original", 50.0);
        productDAO.insertProduct(product);

        product.setTitle("Updated");
        product.setPrice(75.0);
        int updated = productDAO.updateProduct(product);

        assertEquals(1, updated);

        Product retrieved = productDAO.getProductById(1);
        assertEquals("Updated", retrieved.getTitle());
        assertEquals(75.0, retrieved.getPrice(), 0.01);
    }

    @Test
    public void database_deleteProduct_productRemoved() {
        Product product = createTestProduct(1, "Test", 100.0);
        productDAO.insertProduct(product);

        int deleted = productDAO.deleteProduct(1);

        assertEquals(1, deleted);

        Product retrieved = productDAO.getProductById(1);
        assertNull(retrieved);
    }

    @Test
    public void database_searchProducts_findsMatching() {
        productDAO.insertProduct(createTestProduct(1, "iPhone 14", 999.0, "Apple"));
        productDAO.insertProduct(createTestProduct(2, "Samsung Galaxy", 899.0, "Samsung"));
        productDAO.insertProduct(createTestProduct(3, "iPhone 13", 799.0, "Apple"));

        List<Product> results = productDAO.searchProducts("iPhone");

        assertEquals(2, results.size());
    }

    @Test
    public void database_searchProducts_caseInsensitive() {
        productDAO.insertProduct(createTestProduct(1, "iPhone 14", 999.0, "Apple"));

        List<Product> results = productDAO.searchProducts("iphone");

        assertEquals(1, results.size());
    }

    @Test
    public void database_getProductCount_correctCount() {
        productDAO.insertProduct(createTestProduct(1, "Product 1", 10.0));
        productDAO.insertProduct(createTestProduct(2, "Product 2", 20.0));

        int count = productDAO.getProductCount();

        assertEquals(2, count);
    }

    @Test
    public void database_deleteAllProducts_allRemoved() {
        productDAO.insertProduct(createTestProduct(1, "Product 1", 10.0));
        productDAO.insertProduct(createTestProduct(2, "Product 2", 20.0));

        productDAO.deleteAllProducts();

        assertEquals(0, productDAO.getProductCount());
    }

    @Test
    public void database_emptyDatabase_getAllReturnsEmpty() {
        List<Product> products = productDAO.getAllProducts();

        assertNotNull(products);
        assertEquals(0, products.size());
    }

    @Test
    public void database_getNonExistentProduct_returnsNull() {
        Product product = productDAO.getProductById(999);

        assertNull(product);
    }

    // ==================== SharedPreferences Tests ====================

    @Test
    public void preferences_setAndGetLoggedIn_correctValue() {
        preferenceManager.setLoggedIn(true);

        assertTrue(preferenceManager.isLoggedIn());
    }

    @Test
    public void preferences_defaultLoggedIn_isFalse() {
        assertFalse(preferenceManager.isLoggedIn());
    }

    @Test
    public void preferences_setAndGetUserName_correctValue() {
        String userName = "John Doe";
        preferenceManager.setUserName(userName);

        assertEquals(userName, preferenceManager.getUserName());
    }

    @Test
    public void preferences_defaultUserName_isGuest() {
        assertEquals("Guest", preferenceManager.getUserName());
    }

    @Test
    public void preferences_setAndGetTheme_correctValue() {
        preferenceManager.setTheme(ThemeManager.THEME_DARK);

        assertEquals(ThemeManager.THEME_DARK, preferenceManager.getTheme());
    }

    @Test
    public void preferences_defaultTheme_isLight() {
        assertEquals(ThemeManager.THEME_LIGHT, preferenceManager.getTheme());
    }

    @Test
    public void preferences_setFirstLaunch_correctValue() {
        preferenceManager.setFirstLaunch(false);

        assertFalse(preferenceManager.isFirstLaunch());
    }

    @Test
    public void preferences_defaultFirstLaunch_isTrue() {
        assertTrue(preferenceManager.isFirstLaunch());
    }

    @Test
    public void preferences_logout_clearsUserData() {
        preferenceManager.setLoggedIn(true);
        preferenceManager.setUserName("Test User");

        preferenceManager.logout();

        assertFalse(preferenceManager.isLoggedIn());
        assertEquals("", preferenceManager.getUserName());
    }

    @Test
    public void preferences_clearAll_removesAllData() {
        preferenceManager.setLoggedIn(true);
        preferenceManager.setUserName("Test");
        preferenceManager.setTheme(ThemeManager.THEME_DARK);

        preferenceManager.clearAll();

        // Should revert to defaults
        assertFalse(preferenceManager.isLoggedIn());
        assertEquals(ThemeManager.THEME_LIGHT, preferenceManager.getTheme());
    }

    // ==================== Theme Tests ====================

    @Test
    public void theme_applyTheme_doesNotCrash() {
        // This test just ensures the method doesn't crash
        // Cannot fully test UI in unit tests
        assertNotNull(ThemeManager.getThemeName(ThemeManager.THEME_LIGHT));
    }

    @Test
    public void theme_allThemeConstants_areDifferent() {
        assertNotEquals(ThemeManager.THEME_LIGHT, ThemeManager.THEME_DARK);
        assertNotEquals(ThemeManager.THEME_DARK, ThemeManager.THEME_CUSTOM);
        assertNotEquals(ThemeManager.THEME_LIGHT, ThemeManager.THEME_CUSTOM);
    }

    // ==================== Integration Tests ====================

    @Test
    public void integration_completeProductLifecycle_worksCorrectly() {
        // Create
        Product product = createTestProduct(1, "Test Product", 99.99);
        productDAO.insertProduct(product);

        // Read
        Product retrieved = productDAO.getProductById(1);
        assertNotNull(retrieved);
        assertEquals("Test Product", retrieved.getTitle());

        // Update
        retrieved.setPrice(149.99);
        productDAO.updateProduct(retrieved);
        Product updated = productDAO.getProductById(1);
        assertEquals(149.99, updated.getPrice(), 0.01);

        // Delete
        productDAO.deleteProduct(1);
        Product deleted = productDAO.getProductById(1);
        assertNull(deleted);
    }

    @Test
    public void integration_userLoginFlow_persistsCorrectly() {
        // Simulate login
        preferenceManager.setUserName("Alice");
        preferenceManager.setLoggedIn(true);
        preferenceManager.setFirstLaunch(false);

        // Verify state
        assertTrue(preferenceManager.isLoggedIn());
        assertEquals("Alice", preferenceManager.getUserName());
        assertFalse(preferenceManager.isFirstLaunch());

        // Simulate logout
        preferenceManager.logout();

        // Verify logged out
        assertFalse(preferenceManager.isLoggedIn());
    }

    @Test
    public void integration_themeChange_persistsCorrectly() {
        // Set theme
        preferenceManager.setTheme(ThemeManager.THEME_CUSTOM);

        // Create new instance (simulates app restart)
        PreferenceManager newInstance = new PreferenceManager(context);

        // Verify theme persisted
        assertEquals(ThemeManager.THEME_CUSTOM, newInstance.getTheme());
    }

    @Test
    public void database_bulkInsert_performanceTest() {
        long startTime = System.currentTimeMillis();

        List<Product> products = new java.util.ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            products.add(createTestProduct(i, "Product " + i, i * 10.0));
        }

        productDAO.insertProducts(products);

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Bulk insert should complete in reasonable time (< 5 seconds)
        assertTrue("Bulk insert took too long: " + duration + "ms", duration < 5000);

        // Verify all inserted
        assertEquals(100, productDAO.getProductCount());
    }

    // ==================== Helper Methods ====================

    private Product createTestProduct(int id, String title, double price) {
        return new Product(id, title, "Test Description", price,
                "Test Brand", "test-category",
                "https://test.com/image.jpg");
    }

    private Product createTestProduct(int id, String title, double price, String brand) {
        return new Product(id, title, "Test Description", price,
                brand, "test-category",
                "https://test.com/image.jpg");
    }
}
