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
    private static final int DATABASE_VERSION = 2; // INCREMENTED TO FORCE RESET
    private static final String DATABASE_NAME = "warehouseManager";
    private static final String TABLE_ITEMS = "items";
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

    @Override
    public void onCreate(SQLiteDatabase db) {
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

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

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
            db.insertOrThrow(TABLE_ITEMS, null, values);
            db.close();
            return true;
        } catch (SQLiteConstraintException e) {
            db.close();
            return false;
        }
    }

    public List<Item> getAllItems() {
        List<Item> itemList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ITEMS + " ORDER BY " + KEY_ROW + " ASC, " + KEY_COL + " ASC";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Item item = new Item(
                        Integer.parseInt(cursor.getString(0)),
                        cursor.getString(1),
                        cursor.getString(2),
                        Integer.parseInt(cursor.getString(3)),
                        Integer.parseInt(cursor.getString(4)),
                        cursor.getString(5),
                        cursor.getString(6)
                );
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return itemList;
    }

    public List<Item> getItemsByCategory(String category) {
        List<Item> itemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ITEMS, null, KEY_CATEGORY + "=?", new String[]{category}, null, null, KEY_ROW + " ASC");
        if (cursor.moveToFirst()) {
            do {
                Item item = new Item(
                        Integer.parseInt(cursor.getString(0)),
                        cursor.getString(1),
                        cursor.getString(2),
                        Integer.parseInt(cursor.getString(3)),
                        Integer.parseInt(cursor.getString(4)),
                        cursor.getString(5),
                        cursor.getString(6)
                );
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return itemList;
    }

    public boolean updateItem(Item item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_NAME, item.getName());
        values.put(KEY_CATEGORY, item.getCategory());
        values.put(KEY_ROW, item.getRow());
        values.put(KEY_COL, item.getCol());
        values.put(KEY_IMAGE, item.getImagePath());
        try {
            int rows = db.update(TABLE_ITEMS, values, KEY_ID + " = ?", new String[]{String.valueOf(item.getId())});
            return rows > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    public void deleteItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ITEMS, KEY_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public boolean isLocationTaken(int row, int col) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ITEMS + " WHERE " + KEY_ROW + " = ? AND " + KEY_COL + " = ?", new String[]{String.valueOf(row), String.valueOf(col)});
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }
}