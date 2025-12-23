package com.hamzaaliraza.assignment4.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hamzaaliraza.assignment4.models.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * ProductDAO - Data Access Object for Product operations
 * Implements CRUD operations for Product entity
 */
public class ProductDAO {
    private DatabaseHelper databaseHelper;

    public ProductDAO(Context context) {
        databaseHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * Create - Insert a new product
     */
    public long insertProduct(Product product) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_ID, product.getId());
        values.put(DatabaseHelper.KEY_TITLE, product.getTitle());
        values.put(DatabaseHelper.KEY_DESCRIPTION, product.getDescription());
        values.put(DatabaseHelper.KEY_PRICE, product.getPrice());
        values.put(DatabaseHelper.KEY_DISCOUNT, product.getDiscountPercentage());
        values.put(DatabaseHelper.KEY_RATING, product.getRating());
        values.put(DatabaseHelper.KEY_STOCK, product.getStock());
        values.put(DatabaseHelper.KEY_BRAND, product.getBrand());
        values.put(DatabaseHelper.KEY_CATEGORY, product.getCategory());
        values.put(DatabaseHelper.KEY_THUMBNAIL, product.getThumbnail());

        long id = db.insertWithOnConflict(DatabaseHelper.TABLE_PRODUCTS, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
        db.close();

        return id;
    }

    /**
     * Insert multiple products (bulk insert for API data)
     */
    public void insertProducts(List<Product> products) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        db.beginTransaction();

        try {
            for (Product product : products) {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.KEY_ID, product.getId());
                values.put(DatabaseHelper.KEY_TITLE, product.getTitle());
                values.put(DatabaseHelper.KEY_DESCRIPTION, product.getDescription());
                values.put(DatabaseHelper.KEY_PRICE, product.getPrice());
                values.put(DatabaseHelper.KEY_DISCOUNT, product.getDiscountPercentage());
                values.put(DatabaseHelper.KEY_RATING, product.getRating());
                values.put(DatabaseHelper.KEY_STOCK, product.getStock());
                values.put(DatabaseHelper.KEY_BRAND, product.getBrand());
                values.put(DatabaseHelper.KEY_CATEGORY, product.getCategory());
                values.put(DatabaseHelper.KEY_THUMBNAIL, product.getThumbnail());

                db.insertWithOnConflict(DatabaseHelper.TABLE_PRODUCTS, null, values,
                        SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    /**
     * Read - Get all products
     */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();

        String query = "SELECT * FROM " + DatabaseHelper.TABLE_PRODUCTS +
                " ORDER BY " + DatabaseHelper.KEY_ID;

        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Product product = cursorToProduct(cursor);
                products.add(product);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return products;
    }

    /**
     * Read - Get product by ID
     */
    public Product getProductById(int id) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_PRODUCTS,
                null,
                DatabaseHelper.KEY_ID + " = ?",
                new String[] { String.valueOf(id) },
                null, null, null);

        Product product = null;
        if (cursor != null && cursor.moveToFirst()) {
            product = cursorToProduct(cursor);
            cursor.close();
        }

        db.close();
        return product;
    }

    /**
     * Update - Update existing product
     */
    public int updateProduct(Product product) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.KEY_TITLE, product.getTitle());
        values.put(DatabaseHelper.KEY_DESCRIPTION, product.getDescription());
        values.put(DatabaseHelper.KEY_PRICE, product.getPrice());
        values.put(DatabaseHelper.KEY_DISCOUNT, product.getDiscountPercentage());
        values.put(DatabaseHelper.KEY_RATING, product.getRating());
        values.put(DatabaseHelper.KEY_STOCK, product.getStock());
        values.put(DatabaseHelper.KEY_BRAND, product.getBrand());
        values.put(DatabaseHelper.KEY_CATEGORY, product.getCategory());
        values.put(DatabaseHelper.KEY_THUMBNAIL, product.getThumbnail());

        int rowsAffected = db.update(
                DatabaseHelper.TABLE_PRODUCTS,
                values,
                DatabaseHelper.KEY_ID + " = ?",
                new String[] { String.valueOf(product.getId()) });

        db.close();
        return rowsAffected;
    }

    /**
     * Delete - Delete product by ID
     */
    public int deleteProduct(int id) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        int rowsDeleted = db.delete(
                DatabaseHelper.TABLE_PRODUCTS,
                DatabaseHelper.KEY_ID + " = ?",
                new String[] { String.valueOf(id) });

        db.close();
        return rowsDeleted;
    }

    /**
     * Delete all products
     */
    public void deleteAllProducts() {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_PRODUCTS, null, null);
        db.close();
    }

    /**
     * Get product count
     */
    public int getProductCount() {
        String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_PRODUCTS;
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();

        return count;
    }

    /**
     * Search products by title
     */
    public List<Product> searchProducts(String searchQuery) {
        List<Product> products = new ArrayList<>();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        String query = "SELECT * FROM " + DatabaseHelper.TABLE_PRODUCTS +
                " WHERE " + DatabaseHelper.KEY_TITLE + " LIKE ? OR " +
                DatabaseHelper.KEY_BRAND + " LIKE ? OR " +
                DatabaseHelper.KEY_CATEGORY + " LIKE ?";

        String searchPattern = "%" + searchQuery + "%";
        Cursor cursor = db.rawQuery(query, new String[] { searchPattern, searchPattern, searchPattern });

        if (cursor.moveToFirst()) {
            do {
                Product product = cursorToProduct(cursor);
                products.add(product);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return products;
    }

    /**
     * Helper method to convert cursor to Product object
     */
    private Product cursorToProduct(Cursor cursor) {
        Product product = new Product();

        product.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)));
        product.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TITLE)));
        product.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_DESCRIPTION)));
        product.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_PRICE)));
        product.setDiscountPercentage(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_DISCOUNT)));
        product.setRating(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_RATING)));
        product.setStock(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_STOCK)));
        product.setBrand(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_BRAND)));
        product.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_CATEGORY)));
        product.setThumbnail(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_THUMBNAIL)));

        return product;
    }
}
