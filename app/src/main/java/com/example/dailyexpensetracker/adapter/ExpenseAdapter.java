package com.example.dailyexpensetracker.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dailyexpensetracker.R;
import com.example.dailyexpensetracker.model.Expense;

import java.util.List;

/**
 * Expense Adapter for RecyclerView
 * This adapter displays the list of expenses in a beautiful card layout
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {
    private List<Expense> expenses;
    private OnExpenseClickListener listener;

    // Interface for handling clicks
    public interface OnExpenseClickListener {
        void onExpenseClick(Expense expense);
        void onExpenseDelete(Expense expense);
    }

    // Constructor
    public ExpenseAdapter(List<Expense> expenses) {
        this.expenses = expenses;
    }

    // Set click listener
    public void setOnExpenseClickListener(OnExpenseClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        holder.bind(expense);
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    // Update the list
    public void updateExpenses(List<Expense> newExpenses) {
        this.expenses = newExpenses;
        notifyDataSetChanged();
    }

    // ViewHolder class
    class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private TextView tvCategoryEmoji;
        private TextView tvExpenseTitle;
        private TextView tvExpenseCategory;
        private TextView tvExpenseAmount;
        private ImageButton btnDeleteExpense;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryEmoji = itemView.findViewById(R.id.tvCategoryEmoji);
            tvExpenseTitle = itemView.findViewById(R.id.tvExpenseTitle);
            tvExpenseCategory = itemView.findViewById(R.id.tvExpenseCategory);
            tvExpenseAmount = itemView.findViewById(R.id.tvExpenseAmount);
            btnDeleteExpense = itemView.findViewById(R.id.btnDeleteExpense);

            // Handle delete button click
            btnDeleteExpense.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onExpenseDelete(expenses.get(position));
                    }
                }
            });

            // Handle item click (optional - for viewing details)
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onExpenseClick(expenses.get(position));
                    }
                }
            });
        }

        public void bind(Expense expense) {
            tvExpenseTitle.setText(expense.getTitle());
            tvExpenseCategory.setText(expense.getCategory());
            tvExpenseAmount.setText("₹" + String.format("%.2f", expense.getAmount()));

            // Set emoji based on category
            String emoji = getEmojiForCategory(expense.getCategory());
            tvCategoryEmoji.setText(emoji);
        }

        private String getEmojiForCategory(String category) {
            switch (category) {
                case "Food":
                    return "🍔";
                case "Transport":
                    return "🚗";
                case "Shopping":
                    return "🛍️";
                case "Bills":
                    return "💡";
                case "Fun":
                    return "🎮";
                default:
                    return "📦";
            }
        }
    }
}

