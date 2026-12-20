package com.example.mojdenar;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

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
    private String expenseId;
    private Expense currentExpense;
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd. MM. yyyy", Locale.getDefault());
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditExpenseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = DataRepository.getInstance(this);

        setupToolbar();
        setupCategorySpinner();
        setupDatePicker();

        if (getIntent().hasExtra(EXTRA_EXPENSE_ID)) {
            expenseId = getIntent().getStringExtra(EXTRA_EXPENSE_ID);
            loadExpenseForEdit(expenseId);
        } else {
            setTitle(R.string.title_add_expense);
            if (binding.toolbar != null) {
                binding.toolbar.setTitle(R.string.title_add_expense);
            }
            binding.etDate.setText(dateFormat.format(calendar.getTime()));
        }

        binding.btnSave.setOnClickListener(v -> saveExpense());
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
        try {
            Date date = dateFormat.parse(currentExpense.getDate());
            if (date != null) calendar.setTime(date);
        } catch (ParseException ignored) {}

        binding.etNote.setText(currentExpense.getNote());
        binding.etPlace.setText(currentExpense.getPlace());

        // Select Category in Spinner
        String category = currentExpense.getCategory();
        String[] categories = getResources().getStringArray(R.array.categories);
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equalsIgnoreCase(category)) {
                binding.spinnerCategory.setSelection(i);
                break;
            }
        }

        // Payment method
        if ("Kartica".equalsIgnoreCase(currentExpense.getPaymentMethod())) {
            binding.rbCard.setChecked(true);
        } else {
            binding.rbCash.setChecked(true);
        }

        // Favorite
        binding.cbFavorite.setChecked(currentExpense.isFavorite());
    }

    private void saveExpense() {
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
        }

        if (hasError) return;

        String category = binding.spinnerCategory.getSelectedItem().toString();
        String note = (binding.etNote.getText() != null) ? binding.etNote.getText().toString().trim() : "";
        String place = (binding.etPlace.getText() != null) ? binding.etPlace.getText().toString().trim() : "";
        String paymentMethod = binding.rbCard.isChecked() ? "Kartica" : "Gotovina";
        boolean isFavorite = binding.cbFavorite.isChecked();

        if (currentExpense != null) {
            // Update
            currentExpense.setAmount(amount);
            currentExpense.setCategory(category);
            currentExpense.setDate(dateStr);
            currentExpense.setNote(note);
            currentExpense.setPlace(place);
            currentExpense.setPaymentMethod(paymentMethod);
            currentExpense.setFavorite(isFavorite);

            repository.updateExpense(currentExpense);
            Toast.makeText(this, R.string.expense_updated, Toast.LENGTH_SHORT).show();
        } else {
            // Add
            String timeStr = timeFormat.format(new Date());
            Expense newExpense = new Expense(null, amount, category, dateStr, timeStr, note, place, paymentMethod, isFavorite);
            repository.addExpense(newExpense);
            Toast.makeText(this, R.string.expense_saved, Toast.LENGTH_SHORT).show();
        }

        finish();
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