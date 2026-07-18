package com.example.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.R;
import com.example.adapter.TransactionAdapter;
import com.example.database.DatabaseHelper;
import com.example.model.Transaction;
import java.util.List;
import java.util.Locale;

public class BalanceDetailsActivity extends AppCompatActivity {

    private TextView textIncome, textExpense, textNet;
    private RecyclerView recyclerView;
    private DatabaseHelper dbHelper;
    private TransactionAdapter adapter;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_balance_details);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);
        if (userId == -1) {
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        // Bind UI
        textIncome = findViewById(R.id.text_details_income);
        textExpense = findViewById(R.id.text_details_expense);
        textNet = findViewById(R.id.text_details_net);
        recyclerView = findViewById(R.id.recycler_details);

        // Configure Back Button
        findViewById(R.id.btn_back_details).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Configure RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter();
        recyclerView.setAdapter(adapter);

        loadBalanceDetails();
    }

    private void loadBalanceDetails() {
        List<Transaction> list = dbHelper.getAllTransactions(userId);

        double totalIncome = 0.0;
        double totalExpense = 0.0;

        for (Transaction trans : list) {
            if ("Income".equalsIgnoreCase(trans.getType())) {
                totalIncome += trans.getAmount();
            } else {
                totalExpense += trans.getAmount();
            }
        }

        double netBalance = totalIncome - totalExpense;

        textIncome.setText(String.format(Locale.US, "+$%.2f", totalIncome));
        textExpense.setText(String.format(Locale.US, "-$%.2f", totalExpense));
        textNet.setText(String.format(Locale.US, "$%.2f", netBalance));

        adapter.setTransactions(list);
    }
}
