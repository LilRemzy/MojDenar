package com.example.mojdenar;

import android.content.Context;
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
 * Adapter za RecyclerView prikaz seznama ali mreže izdatkov.
 * Podpira dva načina prikaza: VIEW_TYPE_LIST (seznam) in VIEW_TYPE_GRID (mreža).
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    public static final int VIEW_TYPE_LIST = 0;
    public static final int VIEW_TYPE_GRID = 1;

    // Vmesnik za odziv na klik na posamezen izdatek
    public interface OnExpenseClickListener {
        void onExpenseClick(Expense expense);
    }

    private List<Expense> expenses = new ArrayList<>();
    private int currentViewType = VIEW_TYPE_LIST;
    private OnExpenseClickListener listener;

    // Nastavi listo izdatkov in osveži prikaz
    public void setExpenses(List<Expense> expenses) {
        this.expenses = (expenses != null) ? expenses : new ArrayList<>();
        notifyDataSetChanged();
    }

    // Nastavi poslušalca za klike
    public void setOnExpenseClickListener(OnExpenseClickListener listener) {
        this.listener = listener;
    }

    // Preklop med prikazom v seznamu ali mreži
    public void setViewType(int viewType) {
        if (this.currentViewType != viewType) {
            this.currentViewType = viewType;
            notifyDataSetChanged();
        }
    }

    public int getViewType() {
        return currentViewType;
    }

    @Override
    public int getItemViewType(int position) {
        return currentViewType;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Glede na način prikaza napihne ustrezen XML (item_expense ali item_expense_grid)
        int layoutId = (viewType == VIEW_TYPE_GRID) ? R.layout.item_expense_grid : R.layout.item_expense;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        holder.bind(expense);

        // Nastavi klik na celoten element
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

    // ViewHolder razred za posamezen element izdatka
    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivCategoryIcon;
        private final TextView tvCategoryDate;
        private final TextView tvNote;
        private final TextView tvAmount;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvCategoryDate = itemView.findViewById(R.id.tvCategoryDate);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }

        public void bind(Expense expense) {
            Context context = itemView.getContext();

            // Prikaz kategorije in datuma
            if (tvCategoryDate != null) {
                String catDate = expense.getCategory() + " • " + (expense.getDate() != null ? expense.getDate() : "");
                tvCategoryDate.setText(catDate);
            }

            // Prikaz opombe
            if (tvNote != null) {
                String note = expense.getNote();
                if (note == null || note.isEmpty()) {
                    note = expense.getCategory();
                }
                tvNote.setText(note);
            }

            // Formatiran prikaz zneska
            if (tvAmount != null) {
                tvAmount.setText(String.format(Locale.getDefault(), "%.2f €", expense.getAmount()));
            }

            // Dodelitev prave ikone glede na kategorijo
            if (ivCategoryIcon != null) {
                int iconRes = getCategoryIconRes(expense.getCategory());
                ivCategoryIcon.setImageResource(iconRes);
                ivCategoryIcon.setContentDescription(context.getString(R.string.category_icon_desc) + ": " + expense.getCategory());
            }
        }

        // Pomožna metoda za izbiro ikone kategorije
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