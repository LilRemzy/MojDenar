package com.example.mojdenar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ShareCompat;
import androidx.fragment.app.Fragment;

import com.example.mojdenar.databinding.FragmentStatsBinding;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatsFragment extends Fragment {

    private FragmentStatsBinding binding;
    private DataRepository repository;

    public static StatsFragment newInstance() {
        return new StatsFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = DataRepository.getInstance(requireContext());

        binding.btnShareReport.setOnClickListener(v -> shareReport());

        loadStatistics();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStatistics();
    }

    private void loadStatistics() {
        if (binding == null || getContext() == null) return;

        List<Expense> expenses = repository.getExpenses();

        if (expenses.isEmpty()) {
            binding.tvStatsEmpty.setVisibility(View.VISIBLE);
            binding.scrollViewStats.setVisibility(View.GONE);
            return;
        }

        binding.tvStatsEmpty.setVisibility(View.GONE);
        binding.scrollViewStats.setVisibility(View.VISIBLE);

        double monthTotal = repository.getTotalSpentThisMonth();
        binding.tvStatsTotal.setText(String.format(Locale.getDefault(), "%.2f €", monthTotal));

        // Aggregate by category
        Map<String, Double> categoryTotals = new HashMap<>();
        double grandTotalAll = 0.0;

        for (Expense exp : expenses) {
            String cat = exp.getCategory() != null ? exp.getCategory() : "Drugo";
            double current = categoryTotals.containsKey(cat) ? categoryTotals.get(cat) : 0.0;
            categoryTotals.put(cat, current + exp.getAmount());
            grandTotalAll += exp.getAmount();
        }

        binding.layoutCategoriesContainer.removeAllViews();

        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            String catName = entry.getKey();
            double catAmount = entry.getValue();

            int percentage = (grandTotalAll > 0) ? (int) Math.round((catAmount / grandTotalAll) * 100) : 0;

            View rowView = LayoutInflater.from(requireContext()).inflate(R.layout.item_stat_row, binding.layoutCategoriesContainer, false);
            TextView tvCatName = rowView.findViewById(R.id.tvStatCategoryName);
            TextView tvCatAmount = rowView.findViewById(R.id.tvStatCategoryAmount);
            LinearProgressIndicator progress = rowView.findViewById(R.id.progressStatCategory);

            tvCatName.setText(catName);
            tvCatAmount.setText(String.format(Locale.getDefault(), "%.2f € (%d%%)", catAmount, percentage));
            progress.setProgress(percentage);

            binding.layoutCategoriesContainer.addView(rowView);
        }
    }

    private void shareReport() {
        List<Expense> expenses = repository.getExpenses();
        double monthTotal = repository.getTotalSpentThisMonth();

        Map<String, Double> categoryTotals = new HashMap<>();
        for (Expense exp : expenses) {
            String cat = exp.getCategory() != null ? exp.getCategory() : "Drugo";
            double current = categoryTotals.containsKey(cat) ? categoryTotals.get(cat) : 0.0;
            categoryTotals.put(cat, current + exp.getAmount());
        }

        StringBuilder report = new StringBuilder();
        report.append("MojDenar - Finančno poročilo\n");
        report.append(String.format(Locale.getDefault(), "Skupna poraba tekočega meseca: %.2f €\n\n", monthTotal));
        report.append("Poraba po kategorijah:\n");

        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            report.append(String.format(Locale.getDefault(), "- %s: %.2f €\n", entry.getKey(), entry.getValue()));
        }

        ShareCompat.IntentBuilder.from(requireActivity())
                .setType("text/plain")
                .setText(report.toString())
                .setChooserTitle(R.string.btn_share_report)
                .startChooser();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}