package com.example.dailyexpensetracker.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class AuthHelper {
    private static final String PREFS_NAME = "ExpenseTrackerPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_IS_ADMIN = "isAdmin";

    // Default admin credentials (for demo purposes)
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private SharedPreferences sharedPreferences;
    private UserCSVHelper userCSVHelper;

    public AuthHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        userCSVHelper = new UserCSVHelper(context);
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public boolean isAdmin() {
        return sharedPreferences.getBoolean(KEY_IS_ADMIN, false);
    }

    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, "");
    }

    public String getUserId() {
        return sharedPreferences.getString(KEY_USER_ID, "");
    }

    public boolean login(String username, String password) {
        if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
            return false;
        }

        if (username.equals(ADMIN_USERNAME) && password.equals(ADMIN_PASSWORD)) {
            saveLoginState(username, true);
            return true;
        }

        if (userCSVHelper.verifyUser(username, password)) {
            saveLoginState(username, false);
            return true;
        }

        return false;
    }

    public String register(String username, String password) {
        if (username == null || username.isEmpty()) {
            return "Username cannot be empty";
        }

        if (username.length() < 3) {
            return "Username must be at least 3 characters";
        }

        if (username.contains(" ")) {
            return "Username cannot contain spaces";
        }

        if (username.equalsIgnoreCase(ADMIN_USERNAME)) {
            return "This username is not allowed";
        }

        if (userCSVHelper.usernameExists(username)) {
            return "Username already exists";
        }

        if (password == null || password.isEmpty()) {
            return "Password cannot be empty";
        }

        if (password.length() < 4) {
            return "Password must be at least 4 characters";
        }

        userCSVHelper.saveUser(username, password);
        saveLoginState(username, false);
        return "SUCCESS";
    }

    private void saveLoginState(String username, boolean isAdmin) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_USER_ID, username); // Using username as userId
        editor.putBoolean(KEY_IS_ADMIN, isAdmin);
        editor.apply();
    }

    public void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.putString(KEY_USERNAME, "");
        editor.putString(KEY_USER_ID, "");
        editor.putBoolean(KEY_IS_ADMIN, false);
        editor.apply();
    }
}
