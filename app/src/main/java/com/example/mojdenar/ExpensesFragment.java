package com.example.mojdenar;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.mojdenar.databinding.FragmentExpensesBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Locale;

public class ExpensesFragment extends Fragment {

    private FragmentExpensesBinding binding;
    private ExpenseAdapter adapter;
    private boolean isGridView = false;

    public static ExpensesFragment newInstance() {
        return new ExpensesFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentExpensesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new ExpenseAdapter();
        adapter.setOnExpenseClickListener(expense -> {
            Intent intent = new Intent(requireContext(), AddEditExpenseActivity.class);
            intent.putExtra(AddEditExpenseActivity.EXTRA_EXPENSE_ID, expense.getId());
            startActivity(intent);
        });
        setupRecyclerView();

        binding.btnToggleView.setOnClickListener(v -> toggleViewMode());

        loadData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void setupRecyclerView() {
        if (isGridView) {
            binding.recyclerViewExpenses.setLayoutManager(new GridLayoutManager(requireContext(), 2));
            adapter.setViewType(ExpenseAdapter.VIEW_TYPE_GRID);
            binding.btnToggleView.setImageResource(R.drawable.ic_list);
        } else {
            binding.recyclerViewExpenses.setLayoutManager(new LinearLayoutManager(requireContext()));
            adapter.setViewType(ExpenseAdapter.VIEW_TYPE_LIST);
            binding.btnToggleView.setImageResource(R.drawable.ic_grid);
        }
        binding.recyclerViewExpenses.setAdapter(adapter);
    }

    public void toggleViewMode() {
        isGridView = !isGridView;
        setupRecyclerView();
    }

    private void loadData() {
        if (getContext() == null || binding == null) return;

        DataRepository repository = DataRepository.getInstance(requireContext());
        SettingsManager settings = SettingsManager.getInstance(requireContext());

        List<Expense> expenses = repository.getExpenses();

        if (expenses.isEmpty()) {
            binding.tvEmpty.setVisibility(View.VISIBLE);
            binding.recyclerViewExpenses.setVisibility(View.GONE);
        } else {
            binding.tvEmpty.setVisibility(View.GONE);
            binding.recyclerViewExpenses.setVisibility(View.VISIBLE);
            adapter.setExpenses(expenses);
        }

        updateBudgetCard(repository, settings);
    }

    private void updateBudgetCard(DataRepository repository, SettingsManager settings) {
        double spent = repository.getTotalSpentThisMonth();
        double budget = settings.getMonthlyBudget();
        double remaining = budget - spent;

        binding.tvSpent.setText(String.format(Locale.getDefault(), "%.2f €", spent));
        binding.tvBudget.setText(String.format(Locale.getDefault(), "%.2f €", budget));
        binding.tvRemaining.setText(String.format(Locale.getDefault(), "%.2f €", Math.max(0, remaining)));

        int progress = (int) Math.min(100, (spent / (budget > 0 ? budget : 1.0)) * 100);
        binding.progressBarBudget.setProgress(progress);

        if (spent > budget) {
            int redColor = ContextCompat.getColor(requireContext(), R.color.color_error);
            binding.progressBarBudget.setIndicatorColor(redColor);
            binding.tvRemaining.setTextColor(redColor);
            Snackbar.make(binding.getRoot(), R.string.budget_exceeded, Snackbar.LENGTH_LONG).show();
        } else {
            int primaryColor = ContextCompat.getColor(requireContext(), R.color.primary);
            binding.progressBarBudget.setIndicatorColor(primaryColor);
            binding.tvRemaining.setTextColor(primaryColor);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}