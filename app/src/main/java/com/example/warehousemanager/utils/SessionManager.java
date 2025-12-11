package com.example.warehousemanager.utils;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.example.warehousemanager.activities.LoginActivity;

import java.util.HashMap;

public class SessionManager {

    // Variables for Shared Preferences
    SharedPreferences pref;
    SharedPreferences.Editor editor;
    Context context;

    // Shared pref mode
    int PRIVATE_MODE = 0;

    // File name
    private static final String PREF_NAME = "WarehousePref";

    // Keys (Like a Map/Dictionary)
    private static final String IS_LOGIN = "IsLoggedIn";
    public static final String KEY_NAME = "name";
    public static final String KEY_IMAGE = "image_uri";

    // Constructor
    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, PRIVATE_MODE);
        editor = pref.edit();
    }

    // 1. Create Login Session
    // Saves name and image path when user clicks "Register/Login"
    public void createLoginSession(String name, String imageUri) {
        editor.putBoolean(IS_LOGIN, true);
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_IMAGE, imageUri);
        editor.commit(); // Save changes
    }

    // 2. Check Login State
    // If not logged in, redirect to Login Page
    public boolean checkLogin() {
        if (!this.isLoggedIn()) {
            Intent i = new Intent(context, LoginActivity.class);
            // Close all the activities
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(i);
            return true;
        }
        return false;
    }

    // 3. Get User Details
    // Returns a Map containing Name and Image URI
    public HashMap<String, String> getUserDetails() {
        HashMap<String, String> user = new HashMap<>();
        user.put(KEY_NAME, pref.getString(KEY_NAME, null));
        user.put(KEY_IMAGE, pref.getString(KEY_IMAGE, null));
        return user;
    }

    // 4. Logout User
    // Clears data and redirects to Login Page
    public void logoutUser() {
        // Clearing all data from Shared Preferences
        editor.clear();
        editor.commit();

        // Redirect to Login Activity
        Intent i = new Intent(context, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(i);
    }

    // Helper to check boolean flag
    public boolean isLoggedIn() {
        return pref.getBoolean(IS_LOGIN, false);
    }
}