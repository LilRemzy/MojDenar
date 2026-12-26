package com.example.mojdenar;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ShareCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mojdenar.databinding.ActivityDetailBinding;

import java.util.List;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_EXPENSE_ID = "extra_expense_id";

    private ActivityDetailBinding binding;
    private DataRepository repository;
    private List<Expense> allExpenses;
    private Expense currentExpense;
    private int currentIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        repository = DataRepository.getInstance(this);

        setupToolbar();

        String id = getIntent().getStringExtra(EXTRA_EXPENSE_ID);
        loadExpenseData(id);

        setupSwipeListener();
        registerForContextMenu(binding.scrollViewDetail);

        binding.btnHome.setOnClickListener(v -> goHome());
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadExpenseData(String id) {
        allExpenses = repository.getExpenses();
        currentIndex = -1;

        if (id != null) {
            for (int i = 0; i < allExpenses.size(); i++) {
                if (allExpenses.get(i).getId().equals(id)) {
                    currentExpense = allExpenses.get(i);
                    currentIndex = i;
                    break;
                }
            }
        }

        if (currentExpense == null && !allExpenses.isEmpty()) {
            currentExpense = allExpenses.get(0);
            currentIndex = 0;
        }

        if (currentExpense == null) {
            Toast.makeText(this, R.string.no_expenses, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        displayExpense(currentExpense);
    }

    private void displayExpense(Expense expense) {
        binding.tvDetailAmount.setText(String.format(Locale.getDefault(), "%.2f €", expense.getAmount()));
        binding.tvDetailCategory.setText(expense.getCategory());
        binding.tvDetailDate.setText(expense.getDate() != null ? expense.getDate() : "");
        binding.tvDetailTime.setText(expense.getTime() != null ? expense.getTime() : "");
        binding.tvDetailNote.setText(expense.getNote() != null ? expense.getNote() : "");
        binding.tvDetailPaymentMethod.setText(expense.getPaymentMethod() != null ? expense.getPaymentMethod() : "");

        String place = expense.getPlace();
        if (place != null && !place.trim().isEmpty()) {
            binding.tvDetailPlace.setText(place);
            binding.btnOpenLocation.setVisibility(View.VISIBLE);
            binding.btnOpenLocation.setOnClickListener(v -> openLocation(place));
        } else {
            binding.tvDetailPlace.setText("-");
            binding.btnOpenLocation.setVisibility(View.GONE);
        }
    }

    private void openLocation(String place) {
        Uri geoUri = Uri.parse("geo:0,0?q=" + Uri.encode(place));
        Intent intent = new Intent(Intent.ACTION_VIEW, geoUri);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, R.string.error_no_location_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void goHome() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void setupSwipeListener() {
        OnSwipeTouchListener touchListener = new OnSwipeTouchListener(this) {
            @Override
            public void onSwipeLeft() {
                if (allExpenses != null && currentIndex < allExpenses.size() - 1) {
                    currentIndex++;
                    currentExpense = allExpenses.get(currentIndex);
                    displayExpense(currentExpense);
                } else {
                    Toast.makeText(DetailActivity.this, R.string.toast_last_item, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onSwipeRight() {
                if (allExpenses != null && currentIndex > 0) {
                    currentIndex--;
                    currentExpense = allExpenses.get(currentIndex);
                    displayExpense(currentExpense);
                } else {
                    Toast.makeText(DetailActivity.this, R.string.toast_first_item, Toast.LENGTH_SHORT).show();
                }
            }
        };

        binding.scrollViewDetail.setOnTouchListener(touchListener);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (currentExpense == null) return super.onContextItemSelected(item);

        int itemId = item.getItemId();
        if (itemId == R.id.ctx_edit) {
            Intent intent = new Intent(this, AddEditExpenseActivity.class);
            intent.putExtra(AddEditExpenseActivity.EXTRA_EXPENSE_ID, currentExpense.getId());
            startActivity(intent);
            return true;
        } else if (itemId == R.id.ctx_share) {
            String text = String.format(Locale.getDefault(),
                    "Izdatek: %.2f € (%s)\nDatum: %s\nOpomba: %s",
                    currentExpense.getAmount(), currentExpense.getCategory(), currentExpense.getDate(), currentExpense.getNote());
            ShareCompat.IntentBuilder.from(this)
                    .setType("text/plain")
                    .setText(text)
                    .setChooserTitle(R.string.menu_share)
                    .startChooser();
            return true;
        } else if (itemId == R.id.ctx_delete) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(R.string.dialog_delete_expense_msg)
                    .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                        repository.deleteExpense(currentExpense.getId());
                        Toast.makeText(this, R.string.expense_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton(R.string.btn_cancel, null)
                    .show();
            return true;
        } else if (itemId == R.id.ctx_favorite) {
            currentExpense.setFavorite(!currentExpense.isFavorite());
            repository.updateExpense(currentExpense);
            Toast.makeText(this, currentExpense.isFavorite() ? "Dodano med priljubljene" : "Odstranjeno iz priljubljenih", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.ctx_copy) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Opomba", currentExpense.getNote());
            if (clipboard != null) {
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, R.string.toast_copied, Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        return super.onContextItemSelected(item);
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