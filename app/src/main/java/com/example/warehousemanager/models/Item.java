package com.example.warehousemanager.models;

public class Item {

    // Variables matching database columns
    int id;
    String name;
    String category;
    int row;
    int col;
    String date;
    String imagePath;

    // Empty Constructor
    public Item() {
    }

    // Constructor for creating a new item
    public Item(int id, String name, String category, int row, int col, String date, String imagePath) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.row = row;
        this.col = col;
        this.date = date;
        this.imagePath = imagePath;
    }

    // Constructor without ID (for inserting new records)
    public Item(String name, String category, int row, int col, String date, String imagePath) {
        this.name = name;
        this.category = category;
        this.row = row;
        this.col = col;
        this.date = date;
        this.imagePath = imagePath;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }

    public int getCol() { return col; }
    public void setCol(int col) { this.col = col; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}