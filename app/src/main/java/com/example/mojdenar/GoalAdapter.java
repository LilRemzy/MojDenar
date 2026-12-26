package com.example.mojdenar;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mojdenar.databinding.ItemGoalBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter za RecyclerView prikaz ciljev varčevanja.
 * Prikazuje ime, napredek na ProgressBar-u, trenutni znesek in rok.
 */
public class GoalAdapter extends RecyclerView.Adapter<GoalAdapter.GoalViewHolder> {

    // Vmesnik za dejanja na cilju (dodajanje vplačila ali izbris z dolgim klikom)
    public interface OnGoalActionListener {
        void onAddDepositClick(Goal goal);
        void onGoalLongClick(Goal goal);
    }

    private List<Goal> goals = new ArrayList<>();
    private OnGoalActionListener listener;

    public void setGoals(List<Goal> goals) {
        this.goals = (goals != null) ? goals : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnGoalActionListener(OnGoalActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public GoalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGoalBinding binding = ItemGoalBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new GoalViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GoalViewHolder holder, int position) {
        Goal goal = goals.get(position);
        holder.bind(goal, listener);
    }

    @Override
    public int getItemCount() {
        return goals.size();
    }

    static class GoalViewHolder extends RecyclerView.ViewHolder {
        private final ItemGoalBinding binding;

        public GoalViewHolder(@NonNull ItemGoalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Goal goal, OnGoalActionListener listener) {
            binding.tvGoalName.setText(goal.getName());

            // Prikaz zneska: npr. "350.00 / 1000.00 €"
            String progressText = String.format(Locale.getDefault(), "%.2f / %.2f €", goal.getSavedAmount(), goal.getTargetAmount());
            binding.tvSavedProgress.setText(progressText);

            String deadlineText = "Rok: " + (goal.getDeadline() != null ? goal.getDeadline() : "");
            binding.tvDeadline.setText(deadlineText);

            // Izračun odstotka napredka za ProgressBar
            int progressPercent = 0;
            if (goal.getTargetAmount() > 0) {
                progressPercent = (int) Math.min(100, (goal.getSavedAmount() / goal.getTargetAmount()) * 100);
            }
            binding.progressBarGoal.setProgress(progressPercent);

            // Gumb za dodajanje vplačila
            binding.btnAddDeposit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddDepositClick(goal);
                }
            });

            // Dolg klik za brisanje
            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onGoalLongClick(goal);
                    return true;
                }
                return false;
            });
        }
    }
}