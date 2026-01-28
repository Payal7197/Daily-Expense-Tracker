package com.example.dailyexpensetracker;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dailyexpensetracker.adapter.ExpenseAdapter;
import com.example.dailyexpensetracker.data.ExpenseRepository;
import com.example.dailyexpensetracker.model.Expense;

import java.util.List;

public class UserExpenseActivity extends AppCompatActivity {

    public static final String EXTRA_USER_ID = "extra_user_id";

    private RecyclerView recyclerViewUserExpenses;
    private ExpenseRepository expenseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_expense);

        String userId = getIntent().getStringExtra(EXTRA_USER_ID);

        Toolbar toolbar = findViewById(R.id.toolbarUserExpense);
        toolbar.setTitle(userId + "'s Expenses");
        setSupportActionBar(toolbar);

        recyclerViewUserExpenses = findViewById(R.id.recyclerViewUserExpenses);
        recyclerViewUserExpenses.setLayoutManager(new LinearLayoutManager(this));

        expenseRepository = ExpenseRepository.getInstance();
        expenseRepository.initialize(this, userId);

        List<Expense> userExpenses = expenseRepository.getAllExpenses();
        ExpenseAdapter adapter = new ExpenseAdapter(userExpenses);
        recyclerViewUserExpenses.setAdapter(adapter);
    }
}
