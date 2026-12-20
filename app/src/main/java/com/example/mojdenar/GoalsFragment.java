package com.example.mojdenar;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.mojdenar.databinding.FragmentGoalsBinding;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GoalsFragment extends Fragment {

    private FragmentGoalsBinding binding;
    private GoalAdapter adapter;
    private DataRepository repository;
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd. MM. yyyy", Locale.getDefault());

    public static GoalsFragment newInstance() {
        return new GoalsFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGoalsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = DataRepository.getInstance(requireContext());

        adapter = new GoalAdapter();
        adapter.setOnGoalActionListener(new GoalAdapter.OnGoalActionListener() {
            @Override
            public void onAddDepositClick(Goal goal) {
                showAddDepositDialog(goal);
            }

            @Override
            public void onGoalLongClick(Goal goal) {
                showDeleteGoalDialog(goal);
            }
        });

        binding.recyclerViewGoals.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewGoals.setAdapter(adapter);

        binding.btnAddGoal.setOnClickListener(v -> showAddGoalDialog());

        loadGoals();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadGoals();
    }

    private void loadGoals() {
        if (binding == null || getContext() == null) return;
        List<Goal> goals = repository.getGoals();
        if (goals.isEmpty()) {
            binding.tvGoalsEmpty.setVisibility(View.VISIBLE);
            binding.recyclerViewGoals.setVisibility(View.GONE);
        } else {
            binding.tvGoalsEmpty.setVisibility(View.GONE);
            binding.recyclerViewGoals.setVisibility(View.VISIBLE);
            adapter.setGoals(goals);
        }
    }

    private void showAddGoalDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        final EditText etName = new EditText(requireContext());
        etName.setHint(R.string.label_goal_name);

        final EditText etAmount = new EditText(requireContext());
        etAmount.setHint(R.string.label_target_amount);
        etAmount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        final EditText etDeadline = new EditText(requireContext());
        etDeadline.setHint(R.string.label_deadline);
        etDeadline.setFocusable(false);
        etDeadline.setClickable(true);
        etDeadline.setText(dateFormat.format(new Date()));

        etDeadline.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(requireContext(), (dpView, selectedYear, selectedMonth, selectedDay) -> {
                calendar.set(Calendar.YEAR, selectedYear);
                calendar.set(Calendar.MONTH, selectedMonth);
                calendar.set(Calendar.DAY_OF_MONTH, selectedDay);
                etDeadline.setText(dateFormat.format(calendar.getTime()));
            }, year, month, day).show();
        });

        layout.addView(etName);
        layout.addView(etAmount);
        layout.addView(etDeadline);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.btn_add_goal)
                .setView(layout)
                .setPositiveButton(R.string.btn_confirm, (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String amountStr = etAmount.getText().toString().trim();
                    String deadlineStr = etDeadline.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.error_goal_name, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double targetAmount = 0.0;
                    try {
                        targetAmount = Double.parseDouble(amountStr);
                        if (targetAmount <= 0) {
                            Toast.makeText(requireContext(), R.string.error_amount, Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), R.string.error_amount, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Check deadline not in past
                    try {
                        Date d = dateFormat.parse(deadlineStr);
                        Calendar yesterday = Calendar.getInstance();
                        yesterday.add(Calendar.DAY_OF_YEAR, -1);
                        if (d != null && d.before(yesterday.getTime())) {
                            Toast.makeText(requireContext(), "Rok ne sme biti v preteklosti!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } catch (ParseException ignored) {}

                    Goal newGoal = new Goal(null, name, targetAmount, 0.0, deadlineStr);
                    repository.addGoal(newGoal);
                    Toast.makeText(requireContext(), R.string.goal_saved, Toast.LENGTH_SHORT).show();
                    loadGoals();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void showAddDepositDialog(Goal goal) {
        final EditText etDeposit = new EditText(requireContext());
        etDeposit.setHint("Znesek vplačila (€)");
        etDeposit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.btn_add_deposit)
                .setMessage("Vnesite znesek, ki ga želite vplačati za cilj: " + goal.getName())
                .setView(etDeposit)
                .setPositiveButton(R.string.btn_confirm, (dialog, which) -> {
                    String depStr = etDeposit.getText().toString().trim();
                    try {
                        double deposit = Double.parseDouble(depStr);
                        if (deposit > 0) {
                            goal.setSavedAmount(goal.getSavedAmount() + deposit);
                            repository.updateGoal(goal);
                            Toast.makeText(requireContext(), R.string.deposit_added, Toast.LENGTH_SHORT).show();
                            loadGoals();
                        } else {
                            Toast.makeText(requireContext(), R.string.error_deposit_amount, Toast.LENGTH_SHORT).show();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), R.string.error_deposit_amount, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void showDeleteGoalDialog(Goal goal) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_goal_msg)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    repository.deleteGoal(goal.getId());
                    Toast.makeText(requireContext(), R.string.goal_deleted, Toast.LENGTH_SHORT).show();
                    loadGoals();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}