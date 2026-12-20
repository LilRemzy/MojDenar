package com.example.mojdenar;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.mojdenar.databinding.FragmentExpensesBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class ExpensesFragment extends Fragment {

    private FragmentExpensesBinding binding;
    private ExpenseAdapter adapter;
    private CarouselAdapter carouselAdapter;
    private boolean isGridView = false;

    private List<Expense> allExpensesList = new ArrayList<>();
    private String currentSearchQuery = "";
    private boolean filterFavoritesOnly = false;
    private String selectedCategoryFilter = null;
    private int currentSortMode = 0; // 0: date desc, 1: date asc, 2: amount desc, 3: amount asc, 4: category

    public static ExpensesFragment newInstance() {
        return new ExpensesFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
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
            Intent intent = new Intent(requireContext(), DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_EXPENSE_ID, expense.getId());
            startActivity(intent);
        });

        carouselAdapter = new CarouselAdapter();
        carouselAdapter.setOnExpenseClickListener(expense -> {
            Intent intent = new Intent(requireContext(), DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_EXPENSE_ID, expense.getId());
            startActivity(intent);
        });

        binding.recyclerViewCarousel.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.recyclerViewCarousel.setAdapter(carouselAdapter);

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

    public void filterFavorites(boolean favOnly) {
        this.filterFavoritesOnly = favOnly;
        applyFiltersAndSort();
    }

    private void loadData() {
        if (getContext() == null || binding == null) return;

        DataRepository repository = DataRepository.getInstance(requireContext());
        SettingsManager settings = SettingsManager.getInstance(requireContext());

        allExpensesList = repository.getExpenses();

        // Top 5 carousel items sorted by amount descending
        List<Expense> sortedByAmount = new ArrayList<>(allExpensesList);
        Collections.sort(sortedByAmount, (e1, e2) -> Double.compare(e2.getAmount(), e1.getAmount()));
        List<Expense> top5 = sortedByAmount.subList(0, Math.min(5, sortedByAmount.size()));
        carouselAdapter.setExpenses(top5);

        if (binding.tvCarouselHeader != null) {
            binding.tvCarouselHeader.setVisibility(top5.isEmpty() ? View.GONE : View.VISIBLE);
        }

        applyFiltersAndSort();
        updateBudgetCard(repository, settings);
    }

    private void applyFiltersAndSort() {
        List<Expense> filtered = new ArrayList<>();

        for (Expense expense : allExpensesList) {
            boolean matchesQuery = true;
            if (!currentSearchQuery.isEmpty()) {
                String q = currentSearchQuery.toLowerCase(Locale.getDefault());
                String cat = expense.getCategory() != null ? expense.getCategory().toLowerCase(Locale.getDefault()) : "";
                String note = expense.getNote() != null ? expense.getNote().toLowerCase(Locale.getDefault()) : "";
                matchesQuery = cat.contains(q) || note.contains(q);
            }

            boolean matchesFav = !filterFavoritesOnly || expense.isFavorite();
            boolean matchesCat = (selectedCategoryFilter == null) || (expense.getCategory() != null && expense.getCategory().equalsIgnoreCase(selectedCategoryFilter));

            if (matchesQuery && matchesFav && matchesCat) {
                filtered.add(expense);
            }
        }

        // Sort
        switch (currentSortMode) {
            case 0: // date desc
                Collections.sort(filtered, (e1, e2) -> (e2.getDate() != null ? e2.getDate() : "").compareTo(e1.getDate() != null ? e1.getDate() : ""));
                break;
            case 1: // date asc
                Collections.sort(filtered, (e1, e2) -> (e1.getDate() != null ? e1.getDate() : "").compareTo(e2.getDate() != null ? e2.getDate() : ""));
                break;
            case 2: // amount desc
                Collections.sort(filtered, (e1, e2) -> Double.compare(e2.getAmount(), e1.getAmount()));
                break;
            case 3: // amount asc
                Collections.sort(filtered, (e1, e2) -> Double.compare(e1.getAmount(), e2.getAmount()));
                break;
            case 4: // category
                Collections.sort(filtered, (e1, e2) -> (e1.getCategory() != null ? e1.getCategory() : "").compareTo(e2.getCategory() != null ? e2.getCategory() : ""));
                break;
        }

        if (filtered.isEmpty()) {
            binding.tvEmpty.setVisibility(View.VISIBLE);
            binding.recyclerViewExpenses.setVisibility(View.GONE);
        } else {
            binding.tvEmpty.setVisibility(View.GONE);
            binding.recyclerViewExpenses.setVisibility(View.VISIBLE);
            adapter.setExpenses(filtered);
        }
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
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.main_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        currentSearchQuery = (query != null) ? query.trim() : "";
                        applyFiltersAndSort();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        currentSearchQuery = (newText != null) ? newText.trim() : "";
                        applyFiltersAndSort();
                        return true;
                    }
                });
            }
        }
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add) {
            startActivity(new Intent(requireContext(), AddEditExpenseActivity.class));
            return true;
        } else if (id == R.id.sort_date_desc) {
            currentSortMode = 0;
            applyFiltersAndSort();
            return true;
        } else if (id == R.id.sort_date_asc) {
            currentSortMode = 1;
            applyFiltersAndSort();
            return true;
        } else if (id == R.id.sort_amount_desc) {
            currentSortMode = 2;
            applyFiltersAndSort();
            return true;
        } else if (id == R.id.sort_amount_asc) {
            currentSortMode = 3;
            applyFiltersAndSort();
            return true;
        } else if (id == R.id.sort_category) {
            currentSortMode = 4;
            applyFiltersAndSort();
            return true;
        } else if (id == R.id.filter_all) {
            filterFavoritesOnly = false;
            selectedCategoryFilter = null;
            applyFiltersAndSort();
            return true;
        } else if (id == R.id.filter_fav) {
            filterFavoritesOnly = true;
            applyFiltersAndSort();
            return true;
        } else if (id == R.id.action_view_mode) {
            toggleViewMode();
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(requireContext(), SettingsActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(requireContext(), AboutActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}