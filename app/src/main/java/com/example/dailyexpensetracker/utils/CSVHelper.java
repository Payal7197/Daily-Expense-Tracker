package com.example.dailyexpensetracker.utils;

import android.content.Context;
import com.example.dailyexpensetracker.model.Expense;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CSVHelper {
    private File file;
    private SimpleDateFormat dateFormat;

    public CSVHelper(Context context, String userId) {
        File directory = context.getFilesDir();
        String filename = "user_" + userId + "_expenses.csv";
        file = new File(directory, filename);
        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    }

    public void saveExpenses(List<Expense> expenses) {
        try {
            FileWriter writer = new FileWriter(file);
            writer.append("id,title,amount,category,date\n");
            for (Expense expense : expenses) {
                writer.append(expense.getId()).append(",");
                writer.append(escapeCSV(expense.getTitle())).append(",");
                writer.append(String.valueOf(expense.getAmount())).append(",");
                writer.append(expense.getCategory()).append(",");
                writer.append(dateFormat.format(expense.getDate())).append("\n");
            }
            writer.flush();
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Expense> loadExpenses() {
        List<Expense> expenses = new ArrayList<>();
        if (!file.exists()) {
            return expenses;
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
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    try {
                        String id = parts[0];
                        String title = unescapeCSV(parts[1]);
                        double amount = Double.parseDouble(parts[2]);
                        String category = parts[3];
                        Date date = dateFormat.parse(parts[4]);
                        if (date == null) date = new Date();
                        expenses.add(new Expense(id, title, amount, category, date));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return expenses;
    }

    private String escapeCSV(String text) {
        if (text.contains(",")) {
            return "\"" + text + "\"";
        }
        return text;
    }

    private String unescapeCSV(String text) {
        if (text.startsWith("\"") && text.endsWith("\"")) {
            return text.substring(1, text.length() - 1);
        }
        return text;
    }
}
