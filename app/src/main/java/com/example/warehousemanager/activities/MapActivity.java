package com.example.warehousemanager.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.warehousemanager.R;
import com.example.warehousemanager.database.DatabaseHandler;

public class MapActivity extends AppCompatActivity {

    // UI Components
    GridLayout gridLayout;

    // Database
    DatabaseHandler db;

    // Warehouse Dimensions (For this demo, we assume a 6x4 grid)
    // You can increase this if you want more squares
    final int TOTAL_ROWS = 20;
    final int TOTAL_COLS = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        db = new DatabaseHandler(this);
        gridLayout = findViewById(R.id.gridLayout);

        // Set the column count for the grid layout
        gridLayout.setColumnCount(TOTAL_COLS);

        // Draw the map
        drawWarehouseMap();
    }

    private void drawWarehouseMap() {
        // Clear previous drawing (if any)
        gridLayout.removeAllViews();

        // Loop through every Row and Column
        for (int row = 1; row <= TOTAL_ROWS; row++) {
            for (int col = 1; col <= TOTAL_COLS; col++) {

                // 1. Create a CardView (The Square)
                CardView card = new CardView(this);

                // Set Layout Parameters (Size and Margins)
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0; // 0 means use weight
                params.height = 200; // Fixed height for square
                params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f); // Weight 1
                params.setMargins(10, 10, 10, 10);
                card.setLayoutParams(params);
                card.setRadius(15);
                card.setElevation(8);

                // 2. Check Database: Is this spot taken?
                boolean isTaken = db.isLocationTaken(row, col);

                // 3. Set Color based on status
                if (isTaken) {
                    card.setCardBackgroundColor(Color.parseColor("#E57373")); // Red (Occupied)
                } else {
                    card.setCardBackgroundColor(Color.parseColor("#81C784")); // Green (Empty)
                }

                // 4. Add Text Label (e.g., "R1-C1")
                TextView textView = new TextView(this);
                textView.setText("R" + row + "\nC" + col);
                textView.setGravity(Gravity.CENTER);
                textView.setTextColor(Color.WHITE);
                textView.setTextSize(14);

                // Add text to card
                card.addView(textView);

                // 5. Handle Clicks
                int finalRow = row;
                int finalCol = col;

                card.setOnClickListener(v -> {
                    if (isTaken) {
                        Toast.makeText(this, "Occupied by an Item", Toast.LENGTH_SHORT).show();
                    } else {
                        // Optional: Open Add Item screen with pre-filled coordinates
                        Toast.makeText(this, "Empty Spot: Row " + finalRow + ", Col " + finalCol, Toast.LENGTH_SHORT).show();
                        // You could start AddItemActivity here and pass the row/col coordinates
                    }
                });

                // 6. Add the Card to the Grid
                gridLayout.addView(card);
            }
        }
    }

    // Refresh map when returning (in case items were added/deleted elsewhere)
    @Override
    protected void onResume() {
        super.onResume();
        drawWarehouseMap();
    }
}