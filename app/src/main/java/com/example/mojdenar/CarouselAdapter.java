package com.example.mojdenar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter za vodoravni vrtiljak najvišjih izdatkov na vrhu zaslona z izdatki.
 */
public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.CarouselViewHolder> {

    // Vmesnik za klik na kartico v vrtiljaku
    public interface OnExpenseClickListener {
        void onExpenseClick(Expense expense);
    }

    private List<Expense> expenses = new ArrayList<>();
    private OnExpenseClickListener listener;

    // Posodobi izdatke v vrtiljaku
    public void setExpenses(List<Expense> expenses) {
        this.expenses = (expenses != null) ? expenses : new ArrayList<>();
        notifyDataSetChanged();
    }

    // Nastavi poslušalca klika
    public void setOnExpenseClickListener(OnExpenseClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CarouselViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carousel, parent, false);
        return new CarouselViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarouselViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        holder.bind(expense);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onExpenseClick(expense);
            }
        });
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    // ViewHolder za element vrtiljaka
    static class CarouselViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivCategoryIcon;
        private final TextView tvAmount;
        private final TextView tvNote;

        public CarouselViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvNote = itemView.findViewById(R.id.tvNote);
        }

        public void bind(Expense expense) {
            if (tvAmount != null) {
                tvAmount.setText(String.format(Locale.getDefault(), "%.2f €", expense.getAmount()));
            }

            if (tvNote != null) {
                String note = expense.getNote();
                if (note == null || note.isEmpty()) {
                    note = expense.getCategory();
                }
                tvNote.setText(note);
            }

            if (ivCategoryIcon != null) {
                ivCategoryIcon.setImageResource(getCategoryIconRes(expense.getCategory()));
            }
        }

        private int getCategoryIconRes(String category) {
            if (category == null) return R.drawable.ic_other;
            switch (category) {
                case "Hrana":
                    return R.drawable.ic_food;
                case "Prevoz":
                    return R.drawable.ic_transport;
                case "Zabava":
                    return R.drawable.ic_entertainment;
                case "Računi":
                    return R.drawable.ic_bill;
                default:
                    return R.drawable.ic_other;
            }
        }
    }
}