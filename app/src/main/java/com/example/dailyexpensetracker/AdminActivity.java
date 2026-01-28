package com.example.dailyexpensetracker;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dailyexpensetracker.adapter.UserAdapter;
import com.example.dailyexpensetracker.utils.AuthHelper;
import com.example.dailyexpensetracker.utils.UserCSVHelper;

import java.util.List;

public class AdminActivity extends AppCompatActivity {
    private TextView tvWelcome;
    private Button btnLogout;
    private RecyclerView recyclerViewUsers;

    private AuthHelper authHelper;
    private UserCSVHelper userCSVHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        try {
            authHelper = new AuthHelper(this);
            if (!authHelper.isLoggedIn() || !authHelper.isAdmin()) {
                redirectToLogin();
                return;
            }

            userCSVHelper = new UserCSVHelper(this);

            initializeViews();
            setupListeners();
            setupRecyclerView();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading admin panel.", Toast.LENGTH_SHORT).show();
        }
    }

    private void initializeViews() {
        Toolbar toolbar = findViewById(R.id.toolbarAdmin);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }

        tvWelcome = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);

        tvWelcome.setText("Welcome, " + authHelper.getUsername() + "!");
    }

    private void setupListeners() {
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void setupRecyclerView() {
        List<String> userList = userCSVHelper.getAllUsers();
        UserAdapter adapter = new UserAdapter(userList, userId -> {
            Intent intent = new Intent(AdminActivity.this, UserExpenseActivity.class);
            intent.putExtra(UserExpenseActivity.EXTRA_USER_ID, userId);
            startActivity(intent);
        });
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewUsers.setAdapter(adapter);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    authHelper.logout();
                    redirectToLogin();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
