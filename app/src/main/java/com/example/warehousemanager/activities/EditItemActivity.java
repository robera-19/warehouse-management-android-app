package com.example.warehousemanager.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.warehousemanager.R;
import com.example.warehousemanager.database.DatabaseHandler;
import com.example.warehousemanager.models.Item;

public class EditItemActivity extends AppCompatActivity {

    // UI Components
    EditText etName, etRow, etCol;
    Spinner spinnerCategory;
    Button btnUpdate, btnDelete;

    // Database & Data Variables
    DatabaseHandler db;
    int itemId;
    String originalDate; // We keep the original date added
    String originalImagePath; // We keep the original image path

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_item);

        // 1. Initialize Database
        db = new DatabaseHandler(this);

        // 2. Link UI Views
        etName = findViewById(R.id.et_edit_name);
        etRow = findViewById(R.id.et_edit_row);
        etCol = findViewById(R.id.et_edit_col);
        spinnerCategory = findViewById(R.id.spinner_edit_category);
        btnUpdate = findViewById(R.id.btn_update);
        btnDelete = findViewById(R.id.btn_delete);

        // 3. Setup Category Dropdown
        setupSpinner();

        // 4. Get Data passed from the List Adapter
        loadDataFromIntent();

        // 5. Button Listeners
        btnUpdate.setOnClickListener(v -> updateItem());

        btnDelete.setOnClickListener(v -> deleteItem());
    }

    private void setupSpinner() {
        String[] categories = {"General", "Electronics", "Furniture", "Tools", "Documents"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);
    }

    private void loadDataFromIntent() {
        if (getIntent().hasExtra("id")) {
            // Get data from the Intent
            itemId = getIntent().getIntExtra("id", -1);
            String name = getIntent().getStringExtra("name");
            String category = getIntent().getStringExtra("category");
            int row = getIntent().getIntExtra("row", 0);
            int col = getIntent().getIntExtra("col", 0);
            originalDate = getIntent().getStringExtra("date");

            // Capture image path if passed (to prevent losing it on update)
            if (getIntent().hasExtra("image_path")) {
                originalImagePath = getIntent().getStringExtra("image_path");
            } else {
                originalImagePath = "";
            }

            // Set data to views
            etName.setText(name);
            etRow.setText(String.valueOf(row));
            etCol.setText(String.valueOf(col));

            // Set Spinner Selection
            // FIX: Added <String> to avoid the raw type warning
            @SuppressWarnings("unchecked")
            ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerCategory.getAdapter();

            if (category != null && adapter != null) {
                int position = adapter.getPosition(category);
                spinnerCategory.setSelection(position);
            }
        }
    }

    private void updateItem() {
        // Get Inputs
        String name = etName.getText().toString().trim();
        String rowStr = etRow.getText().toString().trim();
        String colStr = etCol.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (name.isEmpty() || rowStr.isEmpty() || colStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int row = Integer.parseInt(rowStr);
        int col = Integer.parseInt(colStr);

        // Create Item Object with SAME ID
        // Pass the originalImagePath so the picture isn't lost during update
        Item itemToUpdate = new Item(itemId, name, category, row, col, originalDate, originalImagePath);

        // Call Database Update
        boolean success = db.updateItem(itemToUpdate);

        if (success) {
            Toast.makeText(this, "Item Updated successfully!", Toast.LENGTH_SHORT).show();
            finish(); // Go back to Dashboard
        } else {
            // This happens if you move the item to a spot that is already taken
            Toast.makeText(this, "Error: Location [" + row + "," + col + "] is occupied!", Toast.LENGTH_LONG).show();
        }
    }

    private void deleteItem() {
        // Call Database Delete
        db.deleteItem(itemId);

        Toast.makeText(this, "Item Deleted successfully!", Toast.LENGTH_SHORT).show();
        finish(); // Go back to Dashboard
    }
}