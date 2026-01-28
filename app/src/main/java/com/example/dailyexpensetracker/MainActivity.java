package com.example.dailyexpensetracker;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dailyexpensetracker.adapter.ExpenseAdapter;
import com.example.dailyexpensetracker.data.ExpenseRepository;
import com.example.dailyexpensetracker.model.Expense;
import com.example.dailyexpensetracker.utils.AuthHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private TextView tvTodayTotal;
    private TextView tvDailyCap;
    private TextView tvInsight;
    private TextView tvProgressText;
    private TextView tvEmptyState;
    private SeekBar seekBarDailyCap;
    private View viewProgress;
    private RecyclerView recyclerViewExpenses;

    private ExpenseRepository repository;
    private ExpenseAdapter adapter;
    private AuthHelper authHelper;
    private double dailyCap = 1000.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authHelper = new AuthHelper(this);

        if (!authHelper.isLoggedIn() || authHelper.isAdmin()) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        try {
            repository = ExpenseRepository.getInstance();
            repository.initialize(this, authHelper.getUserId());

            initializeViews();
            setupRecyclerView();
            setupListeners();
            updateUI(); // Added this line back

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading app. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void initializeViews() {
        tvTodayTotal = findViewById(R.id.tvTodayTotal);
        tvDailyCap = findViewById(R.id.tvDailyCap);
        tvInsight = findViewById(R.id.tvInsight);
        tvProgressText = findViewById(R.id.tvProgressText);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        seekBarDailyCap = findViewById(R.id.seekBarDailyCap);
        viewProgress = findViewById(R.id.viewProgress);
        recyclerViewExpenses = findViewById(R.id.recyclerViewExpenses);
        FloatingActionButton fabAddExpense = findViewById(R.id.fabAddExpense);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            authHelper.logout();
            redirectToLogin();
        });

        seekBarDailyCap.setProgress((int) dailyCap);
        tvDailyCap.setText(getString(R.string.daily_cap_format, dailyCap));
    }

    private void setupRecyclerView() {
        adapter = new ExpenseAdapter(repository.getTodayExpenses());
        recyclerViewExpenses.setLayoutManager(new LinearLayoutManager(this));
        adapter.setOnExpenseClickListener(new ExpenseAdapter.OnExpenseClickListener() {
            @Override
            public void onExpenseClick(Expense expense) { // No-op
            }

            @Override
            public void onExpenseDelete(Expense expense) {
                deleteExpense(expense);
            }
        });
        recyclerViewExpenses.setAdapter(adapter);
    }

    private void setupListeners() {
        findViewById(R.id.fabAddExpense).setOnClickListener(v -> showAddExpenseDialog());

        seekBarDailyCap.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                dailyCap = progress;
                tvDailyCap.setText(getString(R.string.daily_cap_format, dailyCap));
                updateUI();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { // No-op
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { // No-op
            }
        });
    }

    private void showAddExpenseDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_expense);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextInputEditText etExpenseTitle = dialog.findViewById(R.id.etExpenseTitle);
        TextInputEditText etExpenseAmount = dialog.findViewById(R.id.etExpenseAmount);
        RadioGroup rgCategory = dialog.findViewById(R.id.rgCategory);

        dialog.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String title = etExpenseTitle.getText().toString().trim();
            String amountStr = etExpenseAmount.getText().toString().trim();

            if (title.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                int checkedId = rgCategory.getCheckedRadioButtonId();
                RadioButton rb = dialog.findViewById(checkedId);
                String category = rb != null ? rb.getText().toString() : "Other";

                repository.addExpense(new Expense(title, amount, category));
                updateUI();
                dialog.dismiss();

            } catch (NumberFormatException e) {
                etExpenseAmount.setError("Invalid number");
            }
        });

        dialog.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void updateUI() {
        List<Expense> todayExpenses = repository.getTodayExpenses();
        double todayTotal = repository.getTodayTotal();

        tvTodayTotal.setText(getString(R.string.currency_format, todayTotal));

        updateProgressMeter(todayTotal);
        updateInsight(todayTotal);

        adapter.updateExpenses(todayExpenses);

        tvEmptyState.setVisibility(todayExpenses.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerViewExpenses.setVisibility(todayExpenses.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void updateProgressMeter(double todayTotal) {
        float percentage = (float) (todayTotal / dailyCap);
        percentage = Math.min(percentage, 1.0f); // Cap at 100%

        ((LinearLayout.LayoutParams) viewProgress.getLayoutParams()).weight = percentage;
        viewProgress.requestLayout();

        tvProgressText.setText(getString(R.string.percentage_format, percentage * 100));

        int progressColor = R.color.teal_dark;
        if (percentage >= 1) {
            progressColor = R.color.accent_red;
        } else if (percentage >= 0.8) {
            progressColor = R.color.accent_orange;
        }
        viewProgress.setBackgroundColor(ContextCompat.getColor(this, progressColor));
        tvProgressText.setTextColor(ContextCompat.getColor(this, progressColor));
    }

    private void updateInsight(double todayTotal) {
        double percentage = todayTotal / dailyCap;
        String insight;
        if (todayTotal == 0) {
            insight = "Start tracking your expenses today!";
        } else if (percentage < 0.5) {
            insight = "Great job! You're well under your daily goal. Keep it up! 💪";
        } else if (percentage < 0.8) {
            insight = "You're doing well! Still have room before you hit your goal. 😊";
        } else if (percentage < 1) {
            insight = "Watch out! You're getting close to your daily goal. ⚠️";
        } else {
            insight = "You've crossed your daily goal. Try to save more tomorrow. 💰";
        }
        tvInsight.setText(insight);
    }

    private void deleteExpense(Expense expense) {
        repository.removeExpense(expense.getId());
        updateUI();
    }

    private void redirectToLogin() {
        startActivity(new Intent(this, LoginActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (authHelper == null) {
            authHelper = new AuthHelper(this);
        }
        if (!authHelper.isLoggedIn()) {
            redirectToLogin();
        } else {
            if (repository != null) {
                updateUI();
            }
        }
    }
}
