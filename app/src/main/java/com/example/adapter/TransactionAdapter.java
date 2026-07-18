package com.example.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.R;
import com.example.model.Transaction;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<Transaction> transactionList = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Transaction transaction);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactionList = transactions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);
        holder.bind(transaction, listener);
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final View indicatorType;
        private final TextView textTitle;
        private final TextView textMeta;
        private final TextView textAmount;
        private final TextView textCategoryIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            indicatorType = itemView.findViewById(R.id.indicator_type);
            textTitle = itemView.findViewById(R.id.text_title);
            textMeta = itemView.findViewById(R.id.text_meta);
            textAmount = itemView.findViewById(R.id.text_amount);
            textCategoryIcon = itemView.findViewById(R.id.text_category_icon);
        }

        public void bind(final Transaction transaction, final OnItemClickListener listener) {
            textTitle.setText(transaction.getTitle());
            
            String meta = String.format("%s • %s", transaction.getCategory(), transaction.getDate());
            textMeta.setText(meta);

            // Select modern category emoji icon
            String category = transaction.getCategory();
            String emoji = "📦";
            if (category != null) {
                switch (category.toLowerCase(Locale.ROOT).trim()) {
                    case "food":
                        emoji = "🍔";
                        break;
                    case "salary":
                        emoji = "💰";
                        break;
                    case "rent":
                        emoji = "🏠";
                        break;
                    case "entertainment":
                        emoji = "🎬";
                        break;
                    case "transport":
                        emoji = "🚗";
                        break;
                    case "utilities":
                        emoji = "💡";
                        break;
                    default:
                        emoji = "📦";
                        break;
                }
            }
            if (textCategoryIcon != null) {
                textCategoryIcon.setText(emoji);
            }

            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);

            if ("Income".equalsIgnoreCase(transaction.getType())) {
                textAmount.setText(String.format(Locale.US, "+$%.2f", transaction.getAmount()));
                textAmount.setTextColor(Color.parseColor("#2E7D32")); // green
                drawable.setColor(Color.parseColor("#E8F5E9")); // light pastel green background
            } else {
                textAmount.setText(String.format(Locale.US, "-$%.2f", transaction.getAmount()));
                textAmount.setTextColor(Color.parseColor("#D32F2F")); // red
                drawable.setColor(Color.parseColor("#FFEBEE")); // light pastel red background
            }
            indicatorType.setBackground(drawable);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onItemClick(transaction);
                    }
                }
            });
        }
    }
}
