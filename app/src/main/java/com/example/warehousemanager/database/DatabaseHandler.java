package com.example.warehousemanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.warehousemanager.models.Item;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler extends SQLiteOpenHelper {

    // Database Version and Name
    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "warehouseManager";

    // Table Name
    private static final String TABLE_ITEMS = "items";

    // Column Names
    private static final String KEY_ID = "id";
    private static final String KEY_NAME = "name";
    private static final String KEY_CATEGORY = "category";
    private static final String KEY_ROW = "row_loc";
    private static final String KEY_COL = "col_loc";
    private static final String KEY_DATE = "date_added";
    private static final String KEY_IMAGE = "image_path";

    public DatabaseHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Creating Tables
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Note: UNIQUE(row_loc, col_loc) ensures no two items share the same spot
        String CREATE_ITEMS_TABLE = "CREATE TABLE " + TABLE_ITEMS + "("
                + KEY_ID + " INTEGER PRIMARY KEY,"
                + KEY_NAME + " TEXT,"
                + KEY_CATEGORY + " TEXT,"
                + KEY_ROW + " INTEGER,"
                + KEY_COL + " INTEGER,"
                + KEY_DATE + " TEXT,"
                + KEY_IMAGE + " TEXT,"
                + "UNIQUE(" + KEY_ROW + ", " + KEY_COL + "))";
        db.execSQL(CREATE_ITEMS_TABLE);
    }

    // Upgrading Database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        // Create tables again
        onCreate(db);
    }

    // --- CRUD OPERATIONS ---

    // 1. Add new Item
    // Returns true if successful, false if location is occupied
    public boolean addItem(Item item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(KEY_NAME, item.getName());
        values.put(KEY_CATEGORY, item.getCategory());
        values.put(KEY_ROW, item.getRow());
        values.put(KEY_COL, item.getCol());
        values.put(KEY_DATE, item.getDate());
        values.put(KEY_IMAGE, item.getImagePath());

        try {
            // insertOrThrow allows us to catch the error if location is taken
            db.insertOrThrow(TABLE_ITEMS, null, values);
            db.close();
            return true;
        } catch (SQLiteConstraintException e) {
            db.close();
            return false; // Return false so UI knows to show an error
        }
    }

    // 2. Get All Items
    public List<Item> getAllItems() {
        List<Item> itemList = new ArrayList<>();
        // Order by Row then Column for a clean list
        String selectQuery = "SELECT * FROM " + TABLE_ITEMS + " ORDER BY " + KEY_ROW + " ASC, " + KEY_COL + " ASC";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // Loop through all rows and add to list
        if (cursor.moveToFirst()) {
            do {
                Item item = new Item();
                item.setId(Integer.parseInt(cursor.getString(0)));
                item.setName(cursor.getString(1));
                item.setCategory(cursor.getString(2));
                item.setRow(Integer.parseInt(cursor.getString(3)));
                item.setCol(Integer.parseInt(cursor.getString(4)));
                item.setDate(cursor.getString(5));
                item.setImagePath(cursor.getString(6));

                itemList.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return itemList;
    }

    // 3. Update Item
    public boolean updateItem(Item item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(KEY_NAME, item.getName());
        values.put(KEY_CATEGORY, item.getCategory());
        values.put(KEY_ROW, item.getRow());
        values.put(KEY_COL, item.getCol());
        // Date and Image usually don't change in simple updates, but can be added here if needed

        try {
            int rows = db.update(TABLE_ITEMS, values, KEY_ID + " = ?",
                    new String[]{String.valueOf(item.getId())});
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false; // Location occupied
        }
    }

    // 4. Delete Item
    public void deleteItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ITEMS, KEY_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
    }

    // 5. Get Items by Category (Filter)
    public List<Item> getItemsByCategory(String category) {
        List<Item> itemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_ITEMS, null, KEY_CATEGORY + "=?",
                new String[]{category}, null, null, KEY_ROW + " ASC");

        if (cursor.moveToFirst()) {
            do {
                Item item = new Item();
                item.setId(Integer.parseInt(cursor.getString(0)));
                item.setName(cursor.getString(1));
                item.setCategory(cursor.getString(2));
                item.setRow(Integer.parseInt(cursor.getString(3)));
                item.setCol(Integer.parseInt(cursor.getString(4)));
                item.setDate(cursor.getString(5));
                item.setImagePath(cursor.getString(6));
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return itemList;
    }

    // 6. Check if a location is empty (For Map View)
    public boolean isLocationTaken(int row, int col) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ITEMS + " WHERE "
                        + KEY_ROW + " = ? AND " + KEY_COL + " = ?",
                new String[]{String.valueOf(row), String.valueOf(col)});

        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }
}