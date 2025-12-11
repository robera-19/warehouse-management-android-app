package com.example.warehousemanager.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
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
    CardView profileContainer;
    EditText etSearch;
    Button btnAll, btnElec, btnTools;
    FloatingActionButton fabAdd, fabMap;

    List<Item> itemList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Session Check
        session = new SessionManager(getApplicationContext());
        if (session.checkLogin()) {
            finish();
            return;
        }

        db = new DatabaseHandler(this);

        // 2. Initialize Views
        try {
            initViews();
            setupProfile();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading UI: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        // 3. Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 4. Setup Buttons
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddItemActivity.class)));
        fabMap.setOnClickListener(v -> startActivity(new Intent(this, MapActivity.class)));

        btnAll.setOnClickListener(v -> loadData(null));
        btnElec.setOnClickListener(v -> loadData("Electronics"));
        btnTools.setOnClickListener(v -> loadData("Tools"));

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

        loadData(null);
    }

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
        btnAll = findViewById(R.id.btn_filter_all);
        btnElec = findViewById(R.id.btn_filter_elec);
        btnTools = findViewById(R.id.btn_filter_tools);
        fabAdd = findViewById(R.id.fab_add);
        fabMap = findViewById(R.id.fab_map);
    }

    private void setupProfile() {
        HashMap<String, String> user = session.getUserDetails();
        String name = user.get(SessionManager.KEY_NAME);
        String imageUri = user.get(SessionManager.KEY_IMAGE);

        if (name != null) tvUserName.setText("Hello, " + name);

        // SAFE IMAGE LOADING
        if (imageUri != null && !imageUri.isEmpty()) {
            try {
                Glide.with(this)
                        .load(Uri.parse(imageUri))
                        .centerCrop()
                        .placeholder(android.R.drawable.sym_def_app_icon)
                        .into(imgProfile);
            } catch (Exception e) {
                imgProfile.setImageResource(android.R.drawable.sym_def_app_icon);
            }
        }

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

    private void loadData(String category) {
        if (category == null) itemList = db.getAllItems();
        else itemList = db.getItemsByCategory(category);

        adapter = new InventoryAdapter(this, itemList);
        recyclerView.setAdapter(adapter);
    }

    private void filterList(String text) {
        List<Item> filteredList = new ArrayList<>();
        if (itemList != null) {
            for (Item item : itemList) {
                if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                    filteredList.add(item);
                }
            }
        }
        adapter = new InventoryAdapter(this, filteredList);
        recyclerView.setAdapter(adapter);
    }
}