package com.example.warehousemanager.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;

import com.example.warehousemanager.R;
import com.example.warehousemanager.database.DatabaseHandler;
import com.example.warehousemanager.models.Item;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddItemActivity extends AppCompatActivity {

    // UI Components
    EditText etName, etRow, etCol;
    Spinner spinnerCategory;
    ImageButton btnScan;
    Button btnSave;

    // Database Helper
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        // 1. Initialize Database
        db = new DatabaseHandler(this);

        // 2. Link UI Views
        etName = findViewById(R.id.et_object_name);
        etRow = findViewById(R.id.et_row);
        etCol = findViewById(R.id.et_col);
        spinnerCategory = findViewById(R.id.spinner_category);
        btnScan = findViewById(R.id.btn_scan);
        btnSave = findViewById(R.id.btn_save);

        // 3. Setup Category Dropdown (Spinner)
        setupSpinner();

        // 4. Setup Barcode Scanner Logic
        ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(
                new ScanContract(),
                result -> {
                    if (result.getContents() != null) {
                        // If scan is successful, put text in Name field
                        etName.setText(result.getContents());
                        Toast.makeText(this, "Scanned: " + result.getContents(), Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Scan Button Click
        btnScan.setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setPrompt("Point camera at barcode");
            options.setBeepEnabled(true);
            options.setOrientationLocked(true);
            barcodeLauncher.launch(options);
        });

        // 5. Save Button Logic
        btnSave.setOnClickListener(v -> saveItem());
    }

    private void setupSpinner() {
        // Simple list of categories
        String[] categories = {"General", "Electronics", "Furniture", "Tools", "Documents"};

        // Create adapter to display the list
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);

        spinnerCategory.setAdapter(adapter);
    }

    private void saveItem() {
        // Get inputs
        String name = etName.getText().toString().trim();
        String rowStr = etRow.getText().toString().trim();
        String colStr = etCol.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        // Validation: Check for empty fields
        if (name.isEmpty() || rowStr.isEmpty() || colStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse numbers
        int row = Integer.parseInt(rowStr);
        int col = Integer.parseInt(colStr);

        // Get current date
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Create Item Object (ID is 0 because DB auto-generates it)
        Item newItem = new Item(name, category, row, col, currentDate, "");

        // Try to add to Database
        boolean isSuccess = db.addItem(newItem);

        if (isSuccess) {
            Toast.makeText(this, "Item Saved Successfully!", Toast.LENGTH_SHORT).show();
            finish(); // Close activity and return to Dashboard
        } else {
            // This happens if the UNIQUE(row, col) constraint is violated
            Toast.makeText(this, "Error: Location [Row " + row + ", Col " + col + "] is already occupied!", Toast.LENGTH_LONG).show();
        }
    }
}