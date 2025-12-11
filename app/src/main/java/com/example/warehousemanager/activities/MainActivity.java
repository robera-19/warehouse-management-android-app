package com.example.warehousemanager.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.warehousemanager.R;
import com.example.warehousemanager.adapters.InventoryAdapter;
import com.example.warehousemanager.database.DatabaseHandler;
import com.example.warehousemanager.models.Item;
import com.example.warehousemanager.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Helper Classes
    SessionManager session;
    DatabaseHandler db;
    InventoryAdapter adapter;

    // UI Components
    RecyclerView recyclerView;
    TextView tvUserName;
    ImageView imgProfile;
    LinearLayout profileContainer;
    EditText etSearch;
    Button btnAll, btnElec, btnTools;
    FloatingActionButton fabAdd, fabMap;

    // Data List
    List<Item> itemList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Session Check (Must be logged in)
        session = new SessionManager(getApplicationContext());
        if (session.checkLogin()) {
            finish();
            return;
        }

        // 2. Initialize Database
        db = new DatabaseHandler(this);

        // 3. Setup UI Views
        initViews();

        // 4. Setup Profile Header (Top Right)
        setupProfile();

        // 5. Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 6. Setup Buttons
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddItemActivity.class)));

        // Navigation to Visual Map Grid
        fabMap.setOnClickListener(v -> startActivity(new Intent(this, MapActivity.class)));

        // 7. Setup Filter Buttons
        btnAll.setOnClickListener(v -> loadData(null)); // null means show all
        btnElec.setOnClickListener(v -> loadData("Electronics"));
        btnTools.setOnClickListener(v -> loadData("Tools"));

        // 8. Setup Search Bar
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 9. Initial Data Load
        loadData(null);
    }

    // Refresh list when user comes back from Add/Edit screens
    @Override
    protected void onResume() {
        super.onResume();
        loadData(null);
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tv_toolbar_username);
        imgProfile = findViewById(R.id.img_toolbar_profile);
        profileContainer = findViewById(R.id.layout_profile_container);
        recyclerView = findViewById(R.id.recycler_view);
        etSearch = findViewById(R.id.et_search);

        // Filter Buttons
        btnAll = findViewById(R.id.btn_filter_all);
        btnElec = findViewById(R.id.btn_filter_elec);
        btnTools = findViewById(R.id.btn_filter_tools);

        // Floating Action Buttons
        fabAdd = findViewById(R.id.fab_add);
        fabMap = findViewById(R.id.fab_map); // You need to add this button in XML
    }

    private void setupProfile() {
        HashMap<String, String> user = session.getUserDetails();
        tvUserName.setText(user.get(SessionManager.KEY_NAME));

        String imageUri = user.get(SessionManager.KEY_IMAGE);
        if (imageUri != null && !imageUri.isEmpty()) {
            Glide.with(this).load(Uri.parse(imageUri)).circleCrop().into(imgProfile);
        }

        // Click on profile to Logout
        profileContainer.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(MainActivity.this, profileContainer);
            popup.getMenu().add("Logout");
            popup.setOnMenuItemClickListener(item -> {
                session.logoutUser();
                finish();
                return true;
            });
            popup.show();
        });
    }

    // Load data from SQLite and update list
    private void loadData(String category) {
        if (category == null) {
            itemList = db.getAllItems();
        } else {
            itemList = db.getItemsByCategory(category);
        }

        adapter = new InventoryAdapter(this, itemList);
        recyclerView.setAdapter(adapter);
    }

    // Search logic (Filters the current list in memory)
    private void filterList(String text) {
        List<Item> filteredList = new ArrayList<>();
        for (Item item : itemList) {
            if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        // Update adapter with filtered results
        adapter = new InventoryAdapter(this, filteredList);
        recyclerView.setAdapter(adapter);
    }
}