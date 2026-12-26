package com.example.mojdenar;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private Spinner spinnerTheme;
    private Spinner spinnerDefaultView;
    private Spinner spinnerCurrency;
    private EditText etMonthlyBudget;
    private Button btnSaveSettings;
    private SettingsManager settingsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        toolbar = findViewById(R.id.toolbar);
        spinnerTheme = findViewById(R.id.spinnerTheme);
        spinnerDefaultView = findViewById(R.id.spinnerDefaultView);
        spinnerCurrency = findViewById(R.id.spinnerCurrency);
        etMonthlyBudget = findViewById(R.id.etMonthlyBudget);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        settingsManager = SettingsManager.getInstance(this);

        setupToolbar();
        setupSpinners();
        loadCurrentSettings();

        if (btnSaveSettings != null) {
            btnSaveSettings.setOnClickListener(v -> saveSettings());
        }
    }

    private void setupToolbar() {
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setDisplayShowHomeEnabled(true);
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    private void setupSpinners() {
        // Theme spinner
        String[] themes = new String[]{"Sistem", "Svetla", "Temna"};
        ArrayAdapter<String> themeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, themes);
        themeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerTheme != null) spinnerTheme.setAdapter(themeAdapter);

        // View spinner
        String[] views = new String[]{"Seznam", "Mreža"};
        ArrayAdapter<String> viewAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, views);
        viewAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerDefaultView != null) spinnerDefaultView.setAdapter(viewAdapter);

        // Currency spinner
        String[] currencies = new String[]{"€ (EUR)", "$ (USD)", "£ (GBP)"};
        ArrayAdapter<String> currencyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, currencies);
        currencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerCurrency != null) spinnerCurrency.setAdapter(currencyAdapter);
    }

    private void loadCurrentSettings() {
        // Theme
        String theme = settingsManager.getTheme();
        if (spinnerTheme != null) {
            if ("light".equals(theme)) {
                spinnerTheme.setSelection(1);
            } else if ("dark".equals(theme)) {
                spinnerTheme.setSelection(2);
            } else {
                spinnerTheme.setSelection(0);
            }
        }

        // View
        String view = settingsManager.getDefaultView();
        if (spinnerDefaultView != null) {
            if ("grid".equals(view)) {
                spinnerDefaultView.setSelection(1);
            } else {
                spinnerDefaultView.setSelection(0);
            }
        }

        // Currency
        String curr = settingsManager.getCurrency();
        if (spinnerCurrency != null) {
            if ("$".equals(curr)) {
                spinnerCurrency.setSelection(1);
            } else if ("£".equals(curr)) {
                spinnerCurrency.setSelection(2);
            } else {
                spinnerCurrency.setSelection(0);
            }
        }

        // Budget
        if (etMonthlyBudget != null) {
            etMonthlyBudget.setText(String.format(Locale.getDefault(), "%.2f", settingsManager.getMonthlyBudget()));
        }
    }

    private void saveSettings() {
        if (spinnerTheme != null) {
            int themePos = spinnerTheme.getSelectedItemPosition();
            if (themePos == 1) {
                settingsManager.setTheme("light");
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else if (themePos == 2) {
                settingsManager.setTheme("dark");
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                settingsManager.setTheme("system");
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            }
        }

        if (spinnerDefaultView != null) {
            int viewPos = spinnerDefaultView.getSelectedItemPosition();
            settingsManager.setDefaultView(viewPos == 1 ? "grid" : "list");
        }

        if (spinnerCurrency != null) {
            int currPos = spinnerCurrency.getSelectedItemPosition();
            if (currPos == 1) settingsManager.setCurrency("$");
            else if (currPos == 2) settingsManager.setCurrency("£");
            else settingsManager.setCurrency("€");
        }

        if (etMonthlyBudget != null) {
            String budgetStr = etMonthlyBudget.getText().toString().trim();
            try {
                double budget = Double.parseDouble(budgetStr);
                if (budget > 0) {
                    settingsManager.setMonthlyBudget(budget);
                }
            } catch (NumberFormatException ignored) {}
        }

        Toast.makeText(this, "Nastavitve shranjene", Toast.LENGTH_SHORT).show();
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