package com.example.warehousemanager.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.warehousemanager.R;
import com.example.warehousemanager.activities.EditItemActivity;
import com.example.warehousemanager.models.Item;

import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

    private Context context;
    private List<Item> itemList;

    // Constructor
    public InventoryAdapter(Context context, List<Item> itemList) {
        this.context = context;
        this.itemList = itemList;
    }

    // This creates the view for a single row (inflates the XML)
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_inventory, parent, false);
        return new ViewHolder(view);
    }

    // This binds the data to the views (Sets the text and image)
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Item item = itemList.get(position);

        // 1. Set Text Data
        holder.tvName.setText(item.getName());
        holder.tvCategory.setText(item.getCategory());
        holder.tvLocation.setText("Row: " + item.getRow() + " | Col: " + item.getCol());
        holder.tvDate.setText(item.getDate());

        // 2. Load Image using Glide
        String imagePath = item.getImagePath();

        if (imagePath != null && !imagePath.isEmpty()) {
            Glide.with(context)
                    .load(Uri.parse(imagePath)) // Convert string path to URI
                    .centerCrop()
                    .placeholder(android.R.drawable.ic_menu_gallery) // Show this while loading
                    .error(android.R.drawable.ic_menu_gallery)       // Show this if error
                    .into(holder.imgThumbnail);
        } else {
            // Default icon if no image was saved
            holder.imgThumbnail.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // 3. Handle Click Event -> Open Edit Screen
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditItemActivity.class);

            // Pass data to the Edit screen
            intent.putExtra("id", item.getId());
            intent.putExtra("name", item.getName());
            intent.putExtra("category", item.getCategory());
            intent.putExtra("row", item.getRow());
            intent.putExtra("col", item.getCol());
            intent.putExtra("date", item.getDate());
            // We don't necessarily update the image in simple edit mode, but passing it just in case
            intent.putExtra("image_path", item.getImagePath());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    // Helper class to hold the UI elements
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCategory, tvLocation, tvDate;
        ImageView imgThumbnail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Match these IDs with your res/layout/item_inventory.xml
            tvName = itemView.findViewById(R.id.tv_item_name);
            tvCategory = itemView.findViewById(R.id.tv_item_category);
            tvLocation = itemView.findViewById(R.id.tv_item_location);
            tvDate = itemView.findViewById(R.id.tv_item_date);
            imgThumbnail = itemView.findViewById(R.id.img_item_thumbnail);
        }
    }
}