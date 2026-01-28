package com.example.dailyexpensetracker.utils;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserCSVHelper {
    private static final String FILENAME = "users.csv";
    private File file;

    public UserCSVHelper(Context context) {
        File directory = context.getFilesDir();
        file = new File(directory, FILENAME);
    }

    public void saveUser(String username, String password) {
        try {
            Map<String, String> users = loadUsers();
            users.put(username, password);
            FileWriter writer = new FileWriter(file);
            writer.append("username,password\n");
            for (Map.Entry<String, String> entry : users.entrySet()) {
                writer.append(entry.getKey()).append(",");
                writer.append(entry.getValue()).append("\n");
            }
            writer.flush();
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Map<String, String> loadUsers() {
        Map<String, String> users = new HashMap<>();
        if (!file.exists()) {
            return users;
        }
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    users.put(parts[0], parts[1]);
                }
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }

    public List<String> getAllUsers() {
        return new ArrayList<>(loadUsers().keySet());
    }

    public boolean usernameExists(String username) {
        return loadUsers().containsKey(username);
    }

    public boolean verifyUser(String username, String password) {
        Map<String, String> users = loadUsers();
        String storedPassword = users.get(username);
        return storedPassword != null && storedPassword.equals(password);
    }
}
