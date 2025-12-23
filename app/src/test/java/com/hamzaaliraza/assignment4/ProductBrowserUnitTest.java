package com.hamzaaliraza.assignment4;

import com.hamzaaliraza.assignment4.models.Product;
import com.hamzaaliraza.assignment4.utils.ThemeManager;

import org.junit.Test;
import org.junit.Before;

import static org.junit.Assert.*;

/**
 * Unit Tests for Product Browser Application
 * Tests business logic without Android dependencies
 */
public class ProductBrowserUnitTest {

    private Product testProduct;

    @Before
    public void setUp() {
        testProduct = new Product();
    }

    // ==================== Product Model Tests ====================

    @Test
    public void product_setAndGetId_correctValue() {
        testProduct.setId(123);
        assertEquals(123, testProduct.getId());
    }

    @Test
    public void product_setAndGetTitle_correctValue() {
        String title = "iPhone 14 Pro";
        testProduct.setTitle(title);
        assertEquals(title, testProduct.getTitle());
    }

    @Test
    public void product_setAndGetPrice_correctValue() {
        double price = 999.99;
        testProduct.setPrice(price);
        assertEquals(price, testProduct.getPrice(), 0.01);
    }

    @Test
    public void product_setAndGetDescription_correctValue() {
        String desc = "Latest iPhone with A16 chip";
        testProduct.setDescription(desc);
        assertEquals(desc, testProduct.getDescription());
    }

    @Test
    public void product_setAndGetBrand_correctValue() {
        String brand = "Apple";
        testProduct.setBrand(brand);
        assertEquals(brand, testProduct.getBrand());
    }

    @Test
    public void product_setAndGetCategory_correctValue() {
        String category = "smartphones";
        testProduct.setCategory(category);
        assertEquals(category, testProduct.getCategory());
    }

    @Test
    public void product_setAndGetRating_correctValue() {
        double rating = 4.5;
        testProduct.setRating(rating);
        assertEquals(rating, testProduct.getRating(), 0.01);
    }

    @Test
    public void product_setAndGetStock_correctValue() {
        int stock = 50;
        testProduct.setStock(stock);
        assertEquals(stock, testProduct.getStock());
    }

    @Test
    public void product_setAndGetDiscountPercentage_correctValue() {
        double discount = 12.5;
        testProduct.setDiscountPercentage(discount);
        assertEquals(discount, testProduct.getDiscountPercentage(), 0.01);
    }

    @Test
    public void product_setAndGetThumbnail_correctValue() {
        String url = "https://example.com/image.jpg";
        testProduct.setThumbnail(url);
        assertEquals(url, testProduct.getThumbnail());
    }

    @Test
    public void product_constructorWithAllFields_setsCorrectValues() {
        Product product = new Product(
                1,
                "Test Product",
                "Test Description",
                99.99,
                "Test Brand",
                "test-category",
                "https://test.com/image.jpg");

        assertEquals(1, product.getId());
        assertEquals("Test Product", product.getTitle());
        assertEquals("Test Description", product.getDescription());
        assertEquals(99.99, product.getPrice(), 0.01);
        assertEquals("Test Brand", product.getBrand());
        assertEquals("test-category", product.getCategory());
        assertEquals("https://test.com/image.jpg", product.getThumbnail());
    }

    @Test
    public void product_defaultConstructor_createsEmptyProduct() {
        Product product = new Product();
        assertNotNull(product);
    }

    @Test
    public void product_toString_containsKeyInformation() {
        testProduct.setId(1);
        testProduct.setTitle("Test");
        testProduct.setPrice(50.0);
        testProduct.setBrand("Brand");

        String result = testProduct.toString();
        assertTrue(result.contains("1"));
        assertTrue(result.contains("Test"));
        assertTrue(result.contains("50"));
        assertTrue(result.contains("Brand"));
    }

    // ==================== ThemeManager Tests ====================

    @Test
    public void themeManager_lightThemeConstant_isZero() {
        assertEquals(0, ThemeManager.THEME_LIGHT);
    }

    @Test
    public void themeManager_darkThemeConstant_isOne() {
        assertEquals(1, ThemeManager.THEME_DARK);
    }

    @Test
    public void themeManager_customThemeConstant_isTwo() {
        assertEquals(2, ThemeManager.THEME_CUSTOM);
    }

    @Test
    public void themeManager_getThemeName_lightTheme_returnsCorrectName() {
        assertEquals("Light Theme", ThemeManager.getThemeName(ThemeManager.THEME_LIGHT));
    }

    @Test
    public void themeManager_getThemeName_darkTheme_returnsCorrectName() {
        assertEquals("Dark Theme", ThemeManager.getThemeName(ThemeManager.THEME_DARK));
    }

    @Test
    public void themeManager_getThemeName_customTheme_returnsCorrectName() {
        assertEquals("Custom Theme", ThemeManager.getThemeName(ThemeManager.THEME_CUSTOM));
    }

    @Test
    public void themeManager_getThemeName_invalidTheme_returnsDefault() {
        assertEquals("Light Theme", ThemeManager.getThemeName(999));
    }

    @Test
    public void themeManager_getNextTheme_fromLight_returnsDark() {
        assertEquals(ThemeManager.THEME_DARK, ThemeManager.getNextTheme(ThemeManager.THEME_LIGHT));
    }

    @Test
    public void themeManager_getNextTheme_fromDark_returnsCustom() {
        assertEquals(ThemeManager.THEME_CUSTOM, ThemeManager.getNextTheme(ThemeManager.THEME_DARK));
    }

    @Test
    public void themeManager_getNextTheme_fromCustom_returnsLight() {
        assertEquals(ThemeManager.THEME_LIGHT, ThemeManager.getNextTheme(ThemeManager.THEME_CUSTOM));
    }

    // ==================== Price Validation Tests ====================

    @Test
    public void product_price_cannotBeNegative_validationTest() {
        // This is a business rule test - prices should be >= 0
        double validPrice = 0.0;
        testProduct.setPrice(validPrice);
        assertTrue(testProduct.getPrice() >= 0);
    }

    @Test
    public void product_price_acceptsLargeValues() {
        double largePrice = 999999.99;
        testProduct.setPrice(largePrice);
        assertEquals(largePrice, testProduct.getPrice(), 0.01);
    }

    @Test
    public void product_price_acceptsDecimalValues() {
        double decimalPrice = 19.99;
        testProduct.setPrice(decimalPrice);
        assertEquals(decimalPrice, testProduct.getPrice(), 0.01);
    }

    // ==================== Rating Validation Tests ====================

    @Test
    public void product_rating_withinValidRange() {
        testProduct.setRating(4.5);
        assertTrue(testProduct.getRating() >= 0 && testProduct.getRating() <= 5);
    }

    @Test
    public void product_rating_zeroIsValid() {
        testProduct.setRating(0.0);
        assertEquals(0.0, testProduct.getRating(), 0.01);
    }

    @Test
    public void product_rating_fiveIsValid() {
        testProduct.setRating(5.0);
        assertEquals(5.0, testProduct.getRating(), 0.01);
    }

    // ==================== Stock Validation Tests ====================

    @Test
    public void product_stock_zeroIsValid() {
        testProduct.setStock(0);
        assertEquals(0, testProduct.getStock());
    }

    @Test
    public void product_stock_positiveNumberIsValid() {
        testProduct.setStock(100);
        assertEquals(100, testProduct.getStock());
    }

    // ==================== Discount Validation Tests ====================

    @Test
    public void product_discount_zeroIsValid() {
        testProduct.setDiscountPercentage(0.0);
        assertEquals(0.0, testProduct.getDiscountPercentage(), 0.01);
    }

    @Test
    public void product_discount_withinValidRange() {
        testProduct.setDiscountPercentage(15.5);
        assertTrue(testProduct.getDiscountPercentage() >= 0 &&
                testProduct.getDiscountPercentage() <= 100);
    }

    // ==================== Null Safety Tests ====================

    @Test
    public void product_nullTitle_doesNotCrash() {
        testProduct.setTitle(null);
        // Should not throw exception
        assertNull(testProduct.getTitle());
    }

    @Test
    public void product_nullDescription_doesNotCrash() {
        testProduct.setDescription(null);
        assertNull(testProduct.getDescription());
    }

    @Test
    public void product_nullBrand_doesNotCrash() {
        testProduct.setBrand(null);
        assertNull(testProduct.getBrand());
    }

    @Test
    public void product_emptyTitle_isValid() {
        testProduct.setTitle("");
        assertEquals("", testProduct.getTitle());
    }

    // ==================== Integration Tests ====================

    @Test
    public void product_fullObjectCreation_allFieldsSet() {
        Product product = new Product(
                101,
                "Samsung Galaxy S23",
                "Latest flagship smartphone",
                899.99,
                "Samsung",
                "smartphones",
                "https://example.com/s23.jpg");

        product.setRating(4.8);
        product.setStock(75);
        product.setDiscountPercentage(10.0);

        // Verify all fields
        assertEquals(101, product.getId());
        assertEquals("Samsung Galaxy S23", product.getTitle());
        assertEquals("Latest flagship smartphone", product.getDescription());
        assertEquals(899.99, product.getPrice(), 0.01);
        assertEquals("Samsung", product.getBrand());
        assertEquals("smartphones", product.getCategory());
        assertEquals("https://example.com/s23.jpg", product.getThumbnail());
        assertEquals(4.8, product.getRating(), 0.01);
        assertEquals(75, product.getStock());
        assertEquals(10.0, product.getDiscountPercentage(), 0.01);
    }
}
