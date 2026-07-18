package com.example.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.R;
import com.example.database.DatabaseHelper;
import com.example.model.Transaction;
import com.google.android.material.button.MaterialButton;
import java.util.List;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private TextView textAvatarLetter;
    private TextView textProfileName;
    private TextView textProfileEmail;
    private TextView textTotalCount;
    private TextView textTotalIncome;
    private TextView textTotalExpense;
    private MaterialButton btnLogout;

    private DatabaseHelper dbHelper;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);
        if (userId == -1) {
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        // Bind UI Views
        textAvatarLetter = findViewById(R.id.text_avatar_letter);
        textProfileName = findViewById(R.id.text_profile_name);
        textProfileEmail = findViewById(R.id.text_profile_email);
        textTotalCount = findViewById(R.id.text_stats_total_count);
        textTotalIncome = findViewById(R.id.text_stats_total_income);
        textTotalExpense = findViewById(R.id.text_stats_total_expense);
        btnLogout = findViewById(R.id.btn_logout);

        findViewById(R.id.btn_back_profile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutUser();
            }
        });

        loadProfileData();
    }

    private void loadProfileData() {
        String name = dbHelper.getUserName(userId);
        String email = dbHelper.getUserEmail(userId);

        textProfileName.setText(name);
        textProfileEmail.setText(email);

        if (name != null && !name.isEmpty()) {
            textAvatarLetter.setText(name.substring(0, 1).toUpperCase());
        } else {
            textAvatarLetter.setText("U");
        }

        // Fetch Stats
        List<Transaction> list = dbHelper.getAllTransactions(userId);
        int totalCount = list.size();
        double totalIncome = 0.0;
        double totalExpense = 0.0;

        for (Transaction trans : list) {
            if ("Income".equalsIgnoreCase(trans.getType())) {
                totalIncome += trans.getAmount();
            } else {
                totalExpense += trans.getAmount();
            }
        }

        textTotalCount.setText(String.valueOf(totalCount));
        textTotalIncome.setText(String.format(Locale.US, "+$%.2f", totalIncome));
        textTotalExpense.setText(String.format(Locale.US, "-$%.2f", totalExpense));
    }

    private void logoutUser() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("logged_user_id");
        editor.apply();

        Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
