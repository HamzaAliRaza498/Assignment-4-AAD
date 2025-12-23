package com.hamzaaliraza.assignment4.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DatabaseHelper - SQLite Database Management
 * Handles database creation and version management
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    // Database Info
    private static final String DATABASE_NAME = "ProductBrowser.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    public static final String TABLE_PRODUCTS = "products";

    // Product Table Columns
    public static final String KEY_ID = "id";
    public static final String KEY_TITLE = "title";
    public static final String KEY_DESCRIPTION = "description";
    public static final String KEY_PRICE = "price";
    public static final String KEY_DISCOUNT = "discount_percentage";
    public static final String KEY_RATING = "rating";
    public static final String KEY_STOCK = "stock";
    public static final String KEY_BRAND = "brand";
    public static final String KEY_CATEGORY = "category";
    public static final String KEY_THUMBNAIL = "thumbnail";

    private static DatabaseHelper instance;

    // Singleton pattern
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_PRODUCTS_TABLE = "CREATE TABLE " + TABLE_PRODUCTS +
                "(" +
                KEY_ID + " INTEGER PRIMARY KEY," +
                KEY_TITLE + " TEXT NOT NULL," +
                KEY_DESCRIPTION + " TEXT," +
                KEY_PRICE + " REAL NOT NULL," +
                KEY_DISCOUNT + " REAL," +
                KEY_RATING + " REAL," +
                KEY_STOCK + " INTEGER," +
                KEY_BRAND + " TEXT," +
                KEY_CATEGORY + " TEXT," +
                KEY_THUMBNAIL + " TEXT" +
                ")";

        db.execSQL(CREATE_PRODUCTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion != newVersion) {
            // Drop older table if existed
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
            // Create tables again
            onCreate(db);
        }
    }

    /**
     * Delete all data from database
     */
    public void clearDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUCTS, null, null);
        db.close();
    }
}
