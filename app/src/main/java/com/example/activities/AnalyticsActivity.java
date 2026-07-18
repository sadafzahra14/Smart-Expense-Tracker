package com.example.activities;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.R;
import com.example.database.DatabaseHelper;
import com.example.model.Transaction;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    private PieChartView pieChartView;
    private LinearLayout layoutLegend;
    private TextView textEmptyChart;
    private TextView textSavingsRate;
    private TextView textTotalExpense;
    private TextView textTopCategory;

    private DatabaseHelper dbHelper;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);
        if (userId == -1) {
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        // Bind UI
        pieChartView = findViewById(R.id.pie_chart_view);
        layoutLegend = findViewById(R.id.layout_legend);
        textEmptyChart = findViewById(R.id.text_empty_chart);
        textSavingsRate = findViewById(R.id.text_analytics_savings_rate);
        textTotalExpense = findViewById(R.id.text_analytics_total_expense);
        textTopCategory = findViewById(R.id.text_analytics_top_category);

        findViewById(R.id.btn_back_analytics).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        loadAnalyticsData();
    }

    private String getCategoryEmoji(String category) {
        if (category == null) return "📦";
        switch (category.toLowerCase(Locale.ROOT).trim()) {
            case "food": return "🍔";
            case "salary": return "💰";
            case "rent": return "🏠";
            case "entertainment": return "🎬";
            case "transport": return "🚗";
            case "utilities": return "💡";
            default: return "📦";
        }
    }

    private void loadAnalyticsData() {
        List<Transaction> list = dbHelper.getAllTransactions(userId);

        double totalIncome = 0.0;
        double totalExpense = 0.0;
        Map<String, Double> categoryExpenses = new LinkedHashMap<>();

        for (Transaction trans : list) {
            if ("Income".equalsIgnoreCase(trans.getType())) {
                totalIncome += trans.getAmount();
            } else {
                totalExpense += trans.getAmount();
                String cat = trans.getCategory();
                Double existing = categoryExpenses.get(cat);
                if (existing == null) {
                    existing = 0.0;
                }
                categoryExpenses.put(cat, existing + trans.getAmount());
            }
        }

        // Display Savings Rate
        if (totalIncome > 0) {
            double savings = totalIncome - totalExpense;
            double rate = (savings / totalIncome) * 100.0;
            if (rate < 0) {
                rate = 0;
            }
            textSavingsRate.setText(String.format(Locale.US, "%.1f%%", rate));
        } else {
            textSavingsRate.setText("0.0% (No Income)");
        }

        boolean isDemo = false;
        if (totalExpense == 0) {
            isDemo = true;
            pieChartView.setVisibility(View.VISIBLE);
            layoutLegend.setVisibility(View.VISIBLE);
            textEmptyChart.setVisibility(View.VISIBLE);
            textEmptyChart.setText("Sample Preview: Enter transactions to view live analytics charts!");
            textTopCategory.setText("Rent (Sample)");
            textTotalExpense.setText("$0.00");

            categoryExpenses.put("Rent", 450.00);
            categoryExpenses.put("Food", 180.00);
            categoryExpenses.put("Utilities", 110.00);
            categoryExpenses.put("Transport", 60.00);
            totalExpense = 800.00;

            pieChartView.setDemoMode(true);
        } else {
            textEmptyChart.setVisibility(View.GONE);
            pieChartView.setVisibility(View.VISIBLE);
            layoutLegend.setVisibility(View.VISIBLE);
            textTotalExpense.setText(String.format(Locale.US, "$%.2f", totalExpense));
            pieChartView.setDemoMode(false);
        }

        // Sort out category lists for chart input
        List<String> sortedCategories = new ArrayList<>(categoryExpenses.keySet());
        List<Double> values = new ArrayList<>();
        double maxExpense = -1;
        String topCategoryName = "None";

        for (String cat : sortedCategories) {
            double amt = categoryExpenses.get(cat);
            values.add(amt);
            if (amt > maxExpense) {
                maxExpense = amt;
                topCategoryName = cat;
            }
        }

        if (!isDemo) {
            textTopCategory.setText(String.format(Locale.US, "%s ($%.2f)", topCategoryName, maxExpense));
        }
        pieChartView.setData(values);

        // Build Legend with Beautiful Visual Progress Bars Dynamically
        layoutLegend.removeAllViews();
        for (int i = 0; i < sortedCategories.size(); i++) {
            String category = sortedCategories.get(i);
            double amount = categoryExpenses.get(category);
            double percentage = (amount / totalExpense) * 100.0;

            int color = pieChartView.getColorForIndex(i);

            // Item container
            LinearLayout itemContainer = new LinearLayout(this);
            itemContainer.setOrientation(LinearLayout.VERTICAL);
            itemContainer.setPadding(0, 12, 0, 12);

            // Top Row: Emojis + Category Name & Values
            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            // Category Icon Emoji
            TextView iconView = new TextView(this);
            iconView.setText(getCategoryEmoji(category));
            iconView.setTextSize(18f);
            iconView.setPadding(0, 0, 12, 0);

            // Category Name Label
            TextView nameView = new TextView(this);
            nameView.setText(category);
            nameView.setTextColor(Color.parseColor("#212121"));
            nameView.setTextSize(14f);
            nameView.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            nameView.setLayoutParams(nameParams);

            // Amount and Percentage
            TextView amountView = new TextView(this);
            amountView.setText(String.format(Locale.US, "$%.2f (%.1f%%)", amount, percentage));
            amountView.setTextColor(Color.parseColor("#424242"));
            amountView.setTextSize(13f);

            topRow.addView(iconView);
            topRow.addView(nameView);
            topRow.addView(amountView);

            // Progress Bar Track
            FrameLayout track = new FrameLayout(this);
            LinearLayout.LayoutParams trackParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 16); // 16px high (~6dp)
            trackParams.setMargins(0, 8, 0, 0);
            track.setLayoutParams(trackParams);

            // Track Background
            GradientDrawable trackBg = new GradientDrawable();
            trackBg.setCornerRadius(8f);
            trackBg.setColor(Color.parseColor("#F5F5F5"));
            track.setBackground(trackBg);

            // Horizontal Linear layout for filling proportional weight
            LinearLayout fillContainer = new LinearLayout(this);
            fillContainer.setOrientation(LinearLayout.HORIZONTAL);

            View progressFill = new View(this);
            LinearLayout.LayoutParams fillParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, (float) percentage);
            progressFill.setLayoutParams(fillParams);
            GradientDrawable fillDrawable = new GradientDrawable();
            fillDrawable.setCornerRadius(8f);
            fillDrawable.setColor(color);
            progressFill.setBackground(fillDrawable);

            View remainingSpace = new View(this);
            LinearLayout.LayoutParams remainParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, (float) (100.0 - percentage));
            remainingSpace.setLayoutParams(remainParams);

            fillContainer.addView(progressFill);
            fillContainer.addView(remainingSpace);
            track.addView(fillContainer);

            itemContainer.addView(topRow);
            itemContainer.addView(track);

            layoutLegend.addView(itemContainer);
        }
    }
}
