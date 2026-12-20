package com.example.mojdenar;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mojdenar.databinding.ActivityAddEditExpenseBinding;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddEditExpenseActivity extends AppCompatActivity {

    public static final String EXTRA_EXPENSE_ID = "extra_expense_id";

    private ActivityAddEditExpenseBinding binding;
    private DataRepository repository;
    private Expense currentExpense;
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd. MM. yyyy", Locale.getDefault());
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditExpenseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        repository = DataRepository.getInstance(this);

        setupToolbar();
        setupCategorySpinner();
        setupDatePicker();
        setupTimePicker();
        setupRadioGroupListener();
        setupTextWatchers();

        if (getIntent().hasExtra(EXTRA_EXPENSE_ID)) {
            String expenseId = getIntent().getStringExtra(EXTRA_EXPENSE_ID);
            loadExpenseForEdit(expenseId);
        } else {
            setTitle(R.string.title_add_expense);
            if (binding.toolbar != null) {
                binding.toolbar.setTitle(R.string.title_add_expense);
            }
            binding.etDate.setText(dateFormat.format(calendar.getTime()));
            binding.etTime.setText(timeFormat.format(calendar.getTime()));
        }

        binding.btnSave.setOnClickListener(this::onSaveClicked);
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupCategorySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.categories,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCategory.setAdapter(adapter);
    }

    private void setupDatePicker() {
        binding.etDate.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    AddEditExpenseActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        calendar.set(Calendar.YEAR, selectedYear);
                        calendar.set(Calendar.MONTH, selectedMonth);
                        calendar.set(Calendar.DAY_OF_MONTH, selectedDay);
                        binding.etDate.setText(dateFormat.format(calendar.getTime()));
                        binding.etDate.setError(null);
                    },
                    year, month, day
            );
            dialog.show();
        });
    }

    private void setupTimePicker() {
        binding.etTime.setOnClickListener(v -> {
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog dialog = new TimePickerDialog(
                    AddEditExpenseActivity.this,
                    (view, selectedHour, selectedMinute) -> {
                        calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
                        calendar.set(Calendar.MINUTE, selectedMinute);
                        binding.etTime.setText(timeFormat.format(calendar.getTime()));
                    },
                    hour, minute, true
            );
            dialog.show();
        });
    }

    private void setupRadioGroupListener() {
        binding.rgPaymentMethod.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbCard) {
                Toast.makeText(AddEditExpenseActivity.this, R.string.payment_selected_card, Toast.LENGTH_SHORT).show();
            } else if (checkedId == R.id.rbCash) {
                Toast.makeText(AddEditExpenseActivity.this, R.string.payment_selected_cash, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupTextWatchers() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateForm();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        binding.etAmount.addTextChangedListener(watcher);
        binding.etDate.addTextChangedListener(watcher);
    }

    private void validateForm() {
        String amountStr = (binding.etAmount.getText() != null) ? binding.etAmount.getText().toString().trim() : "";
        String dateStr = (binding.etDate.getText() != null) ? binding.etDate.getText().toString().trim() : "";

        boolean isValid = false;
        try {
            double amt = Double.parseDouble(amountStr);
            if (amt > 0 && !dateStr.isEmpty()) {
                isValid = true;
            }
        } catch (NumberFormatException ignored) {}

        binding.btnSave.setEnabled(isValid);
    }

    private void loadExpenseForEdit(String id) {
        List<Expense> expenses = repository.getExpenses();
        for (Expense exp : expenses) {
            if (exp.getId().equals(id)) {
                currentExpense = exp;
                break;
            }
        }

        if (currentExpense == null) {
            Toast.makeText(this, "Izdatek ni bil najden", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (binding.toolbar != null) {
            binding.toolbar.setTitle(R.string.title_edit_expense);
        }

        binding.etAmount.setText(String.valueOf(currentExpense.getAmount()));
        binding.etDate.setText(currentExpense.getDate());
        binding.etTime.setText(currentExpense.getTime() != null ? currentExpense.getTime() : timeFormat.format(new Date()));

        try {
            Date date = dateFormat.parse(currentExpense.getDate());
            if (date != null) calendar.setTime(date);
        } catch (ParseException ignored) {}

        binding.etNote.setText(currentExpense.getNote());
        binding.etPlace.setText(currentExpense.getPlace());

        String category = currentExpense.getCategory();
        String[] categories = getResources().getStringArray(R.array.categories);
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equalsIgnoreCase(category)) {
                binding.spinnerCategory.setSelection(i);
                break;
            }
        }

        if ("Kartica".equalsIgnoreCase(currentExpense.getPaymentMethod())) {
            binding.rbCard.setChecked(true);
        } else {
            binding.rbCash.setChecked(true);
        }

        binding.cbFavorite.setChecked(currentExpense.isFavorite());
        validateForm();
    }

    public void onSaveClicked(View view) {
        binding.etAmount.setError(null);
        binding.etDate.setError(null);

        String amountStr = (binding.etAmount.getText() != null) ? binding.etAmount.getText().toString().trim() : "";
        String dateStr = (binding.etDate.getText() != null) ? binding.etDate.getText().toString().trim() : "";

        double amount = 0.0;
        boolean hasError = false;

        if (amountStr.isEmpty()) {
            binding.etAmount.setError(getString(R.string.error_amount));
            hasError = true;
        } else {
            try {
                amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    binding.etAmount.setError(getString(R.string.error_amount));
                    hasError = true;
                }
            } catch (NumberFormatException e) {
                binding.etAmount.setError(getString(R.string.error_amount));
                hasError = true;
            }
        }

        if (dateStr.isEmpty()) {
            binding.etDate.setError(getString(R.string.error_date));
            hasError = true;
        } else {
            try {
                Date selectedDate = dateFormat.parse(dateStr);
                Calendar today = Calendar.getInstance();
                today.set(Calendar.HOUR_OF_DAY, 23);
                today.set(Calendar.MINUTE, 59);

                if (selectedDate != null && selectedDate.after(today.getTime())) {
                    binding.etDate.setError(getString(R.string.error_future_date));
                    hasError = true;
                }
            } catch (ParseException ignored) {}
        }

        if (hasError) return;

        final double finalAmount = amount;
        final String category = binding.spinnerCategory.getSelectedItem().toString();
        final String note = (binding.etNote.getText() != null) ? binding.etNote.getText().toString().trim() : "";
        final String place = (binding.etPlace.getText() != null) ? binding.etPlace.getText().toString().trim() : "";
        final String timeStr = (binding.etTime.getText() != null && !binding.etTime.getText().toString().isEmpty()) ?
                binding.etTime.getText().toString().trim() : timeFormat.format(new Date());
        final String paymentMethod = binding.rbCard.isChecked() ? "Kartica" : "Gotovina";
        final boolean isFavorite = binding.cbFavorite.isChecked();

        String summary = String.format(Locale.getDefault(),
                "Znesek: %.2f €\nKategorija: %s\nDatum: %s %s\nNačin: %s",
                finalAmount, category, dateStr, timeStr, paymentMethod);

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_confirm_title)
                .setMessage(summary)
                .setPositiveButton(R.string.btn_confirm, (dialog, which) -> {
                    if (currentExpense != null) {
                        currentExpense.setAmount(finalAmount);
                        currentExpense.setCategory(category);
                        currentExpense.setDate(dateStr);
                        currentExpense.setTime(timeStr);
                        currentExpense.setNote(note);
                        currentExpense.setPlace(place);
                        currentExpense.setPaymentMethod(paymentMethod);
                        currentExpense.setFavorite(isFavorite);

                        repository.updateExpense(currentExpense);
                        Toast.makeText(AddEditExpenseActivity.this, R.string.expense_updated, Toast.LENGTH_SHORT).show();
                    } else {
                        Expense newExpense = new Expense(null, finalAmount, category, dateStr, timeStr, note, place, paymentMethod, isFavorite);
                        repository.addExpense(newExpense);
                        Toast.makeText(AddEditExpenseActivity.this, R.string.expense_saved, Toast.LENGTH_SHORT).show();
                    }
                    finish();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}