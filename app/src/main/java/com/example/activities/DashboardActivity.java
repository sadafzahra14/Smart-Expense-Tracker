package com.example.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.R;
import com.example.adapter.TransactionAdapter;
import com.example.database.DatabaseHelper;
import com.example.model.Transaction;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    private TextView textWelcomeUser;
    private TextView textDashboardBalance;
    private TextView textDashboardIncome;
    private TextView textDashboardExpense;
    private EditText editSearch;
    private Spinner spinnerFilter;
    private TextView textResetFilter;
    private RecyclerView recyclerTransactions;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAdd;
    private MaterialCardView cardBalance;

    private DatabaseHelper dbHelper;
    private TransactionAdapter adapter;
    private int userId;
    private List<Transaction> fullList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Fetch User Session
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);
        if (userId == -1) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        // Bind UI Elements
        textWelcomeUser = findViewById(R.id.text_welcome_user);
        textDashboardBalance = findViewById(R.id.text_dashboard_balance);
        textDashboardIncome = findViewById(R.id.text_dashboard_income);
        textDashboardExpense = findViewById(R.id.text_dashboard_expense);
        editSearch = findViewById(R.id.edit_search_transactions);
        spinnerFilter = findViewById(R.id.spinner_type_filter);
        textResetFilter = findViewById(R.id.text_view_all_filter);
        recyclerTransactions = findViewById(R.id.recycler_dashboard_transactions);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        fabAdd = findViewById(R.id.fab_add_transaction);
        cardBalance = findViewById(R.id.card_total_balance);

        // Configure RecyclerView
        recyclerTransactions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter();
        recyclerTransactions.setAdapter(adapter);

        // Configure Filters Spinner
        String[] filters = {"All Types", "Income", "Expense"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filters);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(spinnerAdapter);

        // Actions & Listeners
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, AddTransactionActivity.class);
                startActivity(intent);
            }
        });

        cardBalance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, BalanceDetailsActivity.class);
                startActivity(intent);
            }
        });

        // Set up list item click listener
        adapter.setOnItemClickListener(new TransactionAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Transaction transaction) {
                Intent intent = new Intent(DashboardActivity.this, EditTransactionActivity.class);
                intent.putExtra("transaction_id", transaction.getId());
                startActivity(intent);
            }
        });

        // Live Search implementation
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearchAndFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Live Spinner filter implementation
        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                performSearchAndFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        textResetFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editSearch.setText("");
                spinnerFilter.setSelection(0);
                loadDashboardData();
            }
        });

        // Setup Bottom Navigation Clicks
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void loadDashboardData() {
        // Set Greeting
        String name = dbHelper.getUserName(userId);
        textWelcomeUser.setText("Hello, " + name + "!");

        // Fetch Complete List
        fullList = dbHelper.getAllTransactions(userId);

        // Update Balance, Income, Expense Cards
        double totalIncome = 0.0;
        double totalExpense = 0.0;

        for (Transaction trans : fullList) {
            if ("Income".equalsIgnoreCase(trans.getType())) {
                totalIncome += trans.getAmount();
            } else {
                totalExpense += trans.getAmount();
            }
        }

        double netBalance = totalIncome - totalExpense;

        textDashboardBalance.setText(String.format(Locale.US, "$%.2f", netBalance));
        textDashboardIncome.setText(String.format(Locale.US, "+$%.2f", totalIncome));
        textDashboardExpense.setText(String.format(Locale.US, "-$%.2f", totalExpense));

        // Display current list
        updateTransactionsList(fullList);
    }

    private void performSearchAndFilter() {
        String searchQuery = editSearch.getText().toString().trim();
        String selectedType = spinnerFilter.getSelectedItem().toString();

        List<Transaction> filtered = new ArrayList<>();

        for (Transaction t : fullList) {
            boolean matchesSearch = searchQuery.isEmpty() ||
                    t.getTitle().toLowerCase().contains(searchQuery.toLowerCase()) ||
                    t.getCategory().toLowerCase().contains(searchQuery.toLowerCase()) ||
                    (t.getNotes() != null && t.getNotes().toLowerCase().contains(searchQuery.toLowerCase()));

            boolean matchesType = selectedType.equals("All Types") ||
                    (selectedType.equalsIgnoreCase("Income") && "Income".equalsIgnoreCase(t.getType())) ||
                    (selectedType.equalsIgnoreCase("Expense") && "Expense".equalsIgnoreCase(t.getType()));

            if (matchesSearch && matchesType) {
                filtered.add(t);
            }
        }

        updateTransactionsList(filtered);
    }

    private void updateTransactionsList(List<Transaction> list) {
        if (list.isEmpty()) {
            recyclerTransactions.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerTransactions.setVisibility(View.VISIBLE);
            adapter.setTransactions(list);
        }
    }

    private void setupBottomNavigation() {
        findViewById(R.id.nav_home).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // We are already on Home
            }
        });

        findViewById(R.id.nav_analytics).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, AnalyticsActivity.class);
                startActivity(intent);
            }
        });

        findViewById(R.id.nav_budget).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, BudgetActivity.class);
                startActivity(intent);
            }
        });

        findViewById(R.id.nav_profile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
                startActivity(intent);
            }
        });

        findViewById(R.id.nav_settings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
                startActivity(intent);
            }
        });
    }
}
