package com.example.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.R;
import com.example.database.DatabaseHelper;
import com.example.model.Transaction;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;
import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {

    private TextInputEditText editBudgetAmount;
    private MaterialButton btnSaveBudget;
    private TextView textLimitSummary;
    private TextView textSpendSummary;
    private ProgressBar progressBudget;
    private TextView textBudgetPercent;
    private LinearLayout layoutWarning;

    private DatabaseHelper dbHelper;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);
        if (userId == -1) {
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        // Bind Views
        editBudgetAmount = findViewById(R.id.edit_budget_amount);
        btnSaveBudget = findViewById(R.id.btn_save_budget);
        textLimitSummary = findViewById(R.id.text_budget_limit_summary);
        textSpendSummary = findViewById(R.id.text_budget_spend_summary);
        progressBudget = findViewById(R.id.progress_budget);
        textBudgetPercent = findViewById(R.id.text_budget_percent);
        layoutWarning = findViewById(R.id.layout_budget_warning);

        findViewById(R.id.btn_back_budget).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSaveBudget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateBudgetLimit();
            }
        });

        loadBudgetData();
    }

    private void loadBudgetData() {
        double budgetLimit = dbHelper.getMonthlyBudget(userId);
        
        // Sum total expenses
        List<Transaction> list = dbHelper.getAllTransactions(userId);
        double totalExpense = 0.0;
        for (Transaction trans : list) {
            if ("Expense".equalsIgnoreCase(trans.getType())) {
                totalExpense += trans.getAmount();
            }
        }

        textLimitSummary.setText(String.format(Locale.US, "Limit: $%.2f", budgetLimit));
        textSpendSummary.setText(String.format(Locale.US, "Spent: $%.2f", totalExpense));

        if (budgetLimit > 0) {
            double percent = (totalExpense / budgetLimit) * 100.0;
            if (percent > 100) {
                progressBudget.setProgress(100);
            } else {
                progressBudget.setProgress((int) percent);
            }
            textBudgetPercent.setText(String.format(Locale.US, "%.1f%% used", percent));

            // Show Warning if exceeded
            if (totalExpense > budgetLimit) {
                layoutWarning.setVisibility(View.VISIBLE);
            } else {
                layoutWarning.setVisibility(View.GONE);
            }
        } else {
            progressBudget.setProgress(0);
            textBudgetPercent.setText("No budget limit set");
            layoutWarning.setVisibility(View.GONE);
        }

        editBudgetAmount.setText(String.format(Locale.US, "%.2f", budgetLimit));
    }

    private void updateBudgetLimit() {
        String amtStr = editBudgetAmount.getText().toString().trim();
        if (amtStr.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amtStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount < 0) {
            Toast.makeText(this, "Budget limit cannot be negative", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.setMonthlyBudget(userId, amount);
        if (success) {
            Toast.makeText(this, "Budget limit updated!", Toast.LENGTH_SHORT).show();
            loadBudgetData();
        } else {
            Toast.makeText(this, "Error saving budget", Toast.LENGTH_SHORT).show();
        }
    }
}
