package com.example.dailyexpensetracker.data;

import android.content.Context;
import com.example.dailyexpensetracker.model.Expense;
import com.example.dailyexpensetracker.utils.CSVHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.stream.Collectors;

public class ExpenseRepository {
    private static ExpenseRepository instance;
    private List<Expense> expenses;
    private CSVHelper csvHelper;
    private String currentUserId;

    private ExpenseRepository() {
        expenses = new ArrayList<>();
    }

    public static synchronized ExpenseRepository getInstance() {
        if (instance == null) {
            instance = new ExpenseRepository();
        }
        return instance;
    }

    public void initialize(Context context, String userId) {
        if (userId.equals(currentUserId)) return; // Already initialized for this user
        this.currentUserId = userId;
        csvHelper = new CSVHelper(context, userId);
        expenses = csvHelper.loadExpenses();
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
        saveExpenses();
    }

    public void removeExpense(String id) {
        expenses.removeIf(expense -> expense.getId().equals(id));
        saveExpenses();
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    public List<Expense> getTodayExpenses() {
        Calendar today = Calendar.getInstance();
        return expenses.stream()
                .filter(expense -> {
                    Calendar expenseDate = Calendar.getInstance();
                    expenseDate.setTime(expense.getDate());
                    return today.get(Calendar.YEAR) == expenseDate.get(Calendar.YEAR) &&
                            today.get(Calendar.DAY_OF_YEAR) == expenseDate.get(Calendar.DAY_OF_YEAR);
                })
                .collect(Collectors.toList());
    }

    public double getTodayTotal() {
        return getTodayExpenses().stream().mapToDouble(Expense::getAmount).sum();
    }

    public List<Expense> getExpensesByCategory(String category) {
        return expenses.stream()
                .filter(expense -> expense.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    private void saveExpenses() {
        if (csvHelper != null) {
            csvHelper.saveExpenses(expenses);
        }
    }
}
