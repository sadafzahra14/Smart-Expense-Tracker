package com.example.activities;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.R;
import com.example.database.DatabaseHelper;
import com.example.model.Transaction;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {

    private SwitchMaterial switchDarkMode;
    private MaterialButton btnExport;
    private DatabaseHelper dbHelper;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        SharedPreferences sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = sessionPrefs.getInt("logged_user_id", -1);
        if (userId == -1) {
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        switchDarkMode = findViewById(R.id.switch_dark_mode);
        btnExport = findViewById(R.id.btn_settings_export);

        // Configure Back Button
        findViewById(R.id.btn_back_settings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Load current dark mode preference
        SharedPreferences appPrefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        boolean isDarkMode = appPrefs.getBoolean("dark_mode_enabled", false);
        switchDarkMode.setChecked(isDarkMode);

        switchDarkMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                SharedPreferences.Editor editor = appPrefs.edit();
                editor.putBoolean("dark_mode_enabled", isChecked);
                editor.apply();

                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }
            }
        });

        btnExport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportStatementToPDF();
            }
        });
    }

    private void exportStatementToPDF() {
        List<Transaction> list = dbHelper.getAllTransactions(userId);
        if (list.isEmpty()) {
            Toast.makeText(this, "No transactions to export", Toast.LENGTH_SHORT).show();
            return;
        }

        String username = dbHelper.getUserName(userId);
        String email = dbHelper.getUserEmail(userId);

        // Native PDF document generation
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        // Title styling
        paint.setColor(Color.parseColor("#1B5E20")); // dark green
        paint.setTextSize(20f);
        paint.setFakeBoldText(true);
        canvas.drawText("Smart Expense Tracker - Statement Report", 30, 50, paint);

        // User info metadata
        paint.setColor(Color.BLACK);
        paint.setTextSize(12f);
        paint.setFakeBoldText(false);
        canvas.drawText("User Name: " + username, 30, 80, paint);
        canvas.drawText("User Email: " + email, 30, 100, paint);
        canvas.drawText("Statement Date: 2026-07-06", 30, 120, paint);

        // Table Header
        paint.setColor(Color.parseColor("#E8F5E9")); // light green banner
        canvas.drawRect(30, 150, 565, 175, paint);

        paint.setColor(Color.BLACK);
        paint.setFakeBoldText(true);
        canvas.drawText("Date", 40, 167, paint);
        canvas.drawText("Title", 130, 167, paint);
        canvas.drawText("Category", 300, 167, paint);
        canvas.drawText("Type", 420, 167, paint);
        canvas.drawText("Amount", 500, 167, paint);

        paint.setFakeBoldText(false);
        int currentY = 200;
        int rowCount = 0;

        for (Transaction trans : list) {
            if (currentY > 800) {
                // If it exceeds the page height, draw next pages or cap for simplicity
                break;
            }

            canvas.drawText(trans.getDate(), 40, currentY, paint);
            
            // Handle long titles cleanly
            String title = trans.getTitle();
            if (title.length() > 20) {
                title = title.substring(0, 18) + "..";
            }
            canvas.drawText(title, 130, currentY, paint);
            canvas.drawText(trans.getCategory(), 300, currentY, paint);
            canvas.drawText(trans.getType(), 420, currentY, paint);

            String amountText = String.format(Locale.US, "$%.2f", trans.getAmount());
            if ("Income".equalsIgnoreCase(trans.getType())) {
                paint.setColor(Color.parseColor("#2E7D32"));
            } else {
                paint.setColor(Color.parseColor("#D32F2F"));
            }
            canvas.drawText(amountText, 500, currentY, paint);

            paint.setColor(Color.BLACK); // Reset paint color
            currentY += 25;
            rowCount++;
        }

        document.finishPage(page);

        // Store PDF inside getExternalFilesDir(null)
        File pdfDir = getExternalFilesDir(null);
        if (pdfDir == null) {
            pdfDir = getFilesDir();
        }
        File pdfFile = new File(pdfDir, "SmartExpense_Statement.pdf");

        try {
            document.writeTo(new FileOutputStream(pdfFile));
            Toast.makeText(this, "Exported: " + pdfFile.getName() + " inside documents directory!", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Export Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            document.close();
        }
    }
}
