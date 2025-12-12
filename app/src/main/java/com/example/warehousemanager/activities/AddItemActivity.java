package com.example.warehousemanager.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.example.warehousemanager.R;
import com.example.warehousemanager.database.DatabaseHandler;
import com.example.warehousemanager.models.Item;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddItemActivity extends AppCompatActivity {

    EditText etName, etRow, etCol;
    Spinner spinnerCategory;
    ImageView imgItemPhoto;
    Button btnSave;
    DatabaseHandler db;
    Uri photoUri = null; // To store the location of the taken photo

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        db = new DatabaseHandler(this);

        etName = findViewById(R.id.et_object_name);
        etRow = findViewById(R.id.et_row);
        etCol = findViewById(R.id.et_col);
        spinnerCategory = findViewById(R.id.spinner_category);
        imgItemPhoto = findViewById(R.id.img_item_photo);
        btnSave = findViewById(R.id.btn_save);

        setupSpinner();

        // 1. Camera Launcher
        ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                isSuccess -> {
                    if (isSuccess && photoUri != null) {
                        // Display the photo
                        imgItemPhoto.setPadding(0, 0, 0, 0);
                        imgItemPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        Glide.with(this).load(photoUri).into(imgItemPhoto);
                    } else {
                        Toast.makeText(this, "Camera cancelled", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // 2. Button Click -> Create File & Open Camera
        imgItemPhoto.setOnClickListener(v -> {
            try {
                File photoFile = createImageFile();
                // Create URI for the file using FileProvider
                photoUri = FileProvider.getUriForFile(this,
                        "com.example.warehousemanager.fileprovider",
                        photoFile);

                // Launch Camera
                takePictureLauncher.launch(photoUri);

            } catch (IOException ex) {
                Toast.makeText(this, "Error creating image file", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. Save Logic
        btnSave.setOnClickListener(v -> saveItem());
    }

    private File createImageFile() throws IOException {
        // Create a unique file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private void setupSpinner() {
        String[] categories = {"General", "Electronics", "Furniture", "Tools", "Documents"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);
    }

    private void saveItem() {
        String name = etName.getText().toString().trim();
        String rowStr = etRow.getText().toString().trim();
        String colStr = etCol.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (name.isEmpty() || rowStr.isEmpty() || colStr.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int row = Integer.parseInt(rowStr);
        int col = Integer.parseInt(colStr);
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Save the URI as a String
        String imagePathString = (photoUri != null) ? photoUri.toString() : "";

        Item newItem = new Item(name, category, row, col, currentDate, imagePathString);
        boolean isSuccess = db.addItem(newItem);

        if (isSuccess) {
            Toast.makeText(this, "Item Saved successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error: Location already Occupied by another item!", Toast.LENGTH_LONG).show();
        }
    }
}