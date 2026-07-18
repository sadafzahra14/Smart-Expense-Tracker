package com.example.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.R;
import com.example.database.DatabaseHelper;
import com.example.model.Transaction;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {

    private TextInputEditText editTitle, editAmount, editDate, editNotes;
    private RadioGroup radioGroupType;
    private RadioButton radioIncome, radioExpense;
    private AutoCompleteTextView spinnerCategory;
    private MaterialButton btnSave, btnCancel;

    private DatabaseHelper dbHelper;
    private int userId;
    private final String[] categories = {"Food", "Salary", "Rent", "Entertainment", "Transport", "Utilities", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        // Fetch User Session
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);
        if (userId == -1) {
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        // Bind UI
        editTitle = findViewById(R.id.edit_trans_title);
        editAmount = findViewById(R.id.edit_trans_amount);
        editDate = findViewById(R.id.edit_trans_date);
        editNotes = findViewById(R.id.edit_trans_notes);
        radioGroupType = findViewById(R.id.radio_group_type);
        radioIncome = findViewById(R.id.radio_income);
        radioExpense = findViewById(R.id.radio_expense);
        spinnerCategory = findViewById(R.id.spinner_category);
        btnSave = findViewById(R.id.btn_save_transaction);
        btnCancel = findViewById(R.id.btn_cancel_transaction);

        // Populate Category AutoCompleteTextView
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        spinnerCategory.setAdapter(categoryAdapter);

        // Pre-fill Date with Current Date in YYYY-MM-DD
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        editDate.setText(dateFormat.format(new Date()));

        // Back action
        findViewById(R.id.btn_back_add).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Save action
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTransaction();
            }
        });
    }

    private void saveTransaction() {
        String title = editTitle.getText().toString().trim();
        String amountStr = editAmount.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String notes = editNotes.getText().toString().trim();

        if (title.isEmpty() || amountStr.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill in all mandatory fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        // Selected Type
        String type = "Income";
        if (radioGroupType.getCheckedRadioButtonId() == R.id.radio_expense) {
            type = "Expense";
        }

        // Selected Category
        String category = spinnerCategory.getText().toString();

        Transaction trans = new Transaction(title, amount, type, category, date, notes);
        boolean success = dbHelper.addTransaction(trans, userId);

        if (success) {
            Toast.makeText(this, "Transaction saved successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error saving transaction", Toast.LENGTH_SHORT).show();
        }
    }
}
