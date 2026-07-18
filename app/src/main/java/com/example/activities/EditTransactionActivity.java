package com.example.activities;

import android.content.Intent;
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

public class EditTransactionActivity extends AppCompatActivity {

    private TextInputEditText editTitle, editAmount, editDate, editNotes;
    private RadioGroup radioGroupType;
    private RadioButton radioIncome, radioExpense;
    private AutoCompleteTextView spinnerCategory;
    private MaterialButton btnUpdate, btnDelete, btnCancel;

    private DatabaseHelper dbHelper;
    private int transactionId = -1;
    private Transaction currentTransaction;
    private final String[] categories = {"Food", "Salary", "Rent", "Entertainment", "Transport", "Utilities", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_transaction);

        dbHelper = new DatabaseHelper(this);

        // Fetch Extra ID
        Intent intent = getIntent();
        if (intent != null) {
            transactionId = intent.getIntExtra("transaction_id", -1);
        }

        if (transactionId == -1) {
            Toast.makeText(this, "Invalid transaction request", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Bind Views
        editTitle = findViewById(R.id.edit_trans_title_edit);
        editAmount = findViewById(R.id.edit_trans_amount_edit);
        editDate = findViewById(R.id.edit_trans_date_edit);
        editNotes = findViewById(R.id.edit_trans_notes_edit);
        radioGroupType = findViewById(R.id.radio_group_type_edit);
        radioIncome = findViewById(R.id.radio_income_edit);
        radioExpense = findViewById(R.id.radio_expense_edit);
        spinnerCategory = findViewById(R.id.spinner_category_edit);
        btnUpdate = findViewById(R.id.btn_save_transaction_edit);
        btnDelete = findViewById(R.id.btn_delete_transaction_edit);
        btnCancel = findViewById(R.id.btn_cancel_transaction_edit);

        // Populate Category AutoCompleteTextView
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        spinnerCategory.setAdapter(categoryAdapter);

        // Load Transaction Details from DB
        loadTransactionDetails();

        // Back
        findViewById(R.id.btn_back_edit).setOnClickListener(new View.OnClickListener() {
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

        // Update logic
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateTransaction();
            }
        });

        // Delete logic
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteTransaction();
            }
        });
    }

    private void loadTransactionDetails() {
        currentTransaction = dbHelper.getTransactionById(transactionId);
        if (currentTransaction == null) {
            Toast.makeText(this, "Transaction not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        editTitle.setText(currentTransaction.getTitle());
        editAmount.setText(String.valueOf(currentTransaction.getAmount()));
        editDate.setText(currentTransaction.getDate());
        editNotes.setText(currentTransaction.getNotes());

        if ("Income".equalsIgnoreCase(currentTransaction.getType())) {
            radioIncome.setChecked(true);
        } else {
            radioExpense.setChecked(true);
        }

        // Set initial category value
        spinnerCategory.setText(currentTransaction.getCategory(), false);
    }

    private void updateTransaction() {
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

        String type = "Income";
        if (radioGroupType.getCheckedRadioButtonId() == R.id.radio_expense_edit) {
            type = "Expense";
        }

        String category = spinnerCategory.getText().toString();

        currentTransaction.setTitle(title);
        currentTransaction.setAmount(amount);
        currentTransaction.setType(type);
        currentTransaction.setCategory(category);
        currentTransaction.setDate(date);
        currentTransaction.setNotes(notes);

        boolean success = dbHelper.updateTransaction(currentTransaction);
        if (success) {
            Toast.makeText(this, "Transaction updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error updating transaction", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteTransaction() {
        boolean success = dbHelper.deleteTransaction(transactionId);
        if (success) {
            Toast.makeText(this, "Transaction deleted successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error deleting transaction", Toast.LENGTH_SHORT).show();
        }
    }
}
