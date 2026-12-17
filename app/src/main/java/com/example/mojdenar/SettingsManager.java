package com.example.mojdenar;

import android.content.Context;
import android.content.SharedPreferences;

public class SettingsManager {
    private static final String PREF_NAME = "MojDenarSettings";
    private static final String KEY_FIRST_RUN = "is_first_run";
    private static final String KEY_THEME = "theme";
    private static final String KEY_FONT_SIZE = "font_size";
    private static final String KEY_DEFAULT_VIEW = "default_view";
    private static final String KEY_DEFAULT_SORT = "default_sort";
    private static final String KEY_CURRENCY = "currency";
    private static final String KEY_MONTHLY_BUDGET = "monthly_budget";

    private static SettingsManager instance;
    private final SharedPreferences prefs;

    private SettingsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SettingsManager getInstance(Context context) {
        if (instance == null) {
            instance = new SettingsManager(context);
        }
        return instance;
    }

    public boolean isFirstRun() {
        return prefs.getBoolean(KEY_FIRST_RUN, true);
    }

    public void setFirstRun(boolean isFirstRun) {
        prefs.edit().putBoolean(KEY_FIRST_RUN, isFirstRun).apply();
    }

    public String getTheme() {
        return prefs.getString(KEY_THEME, "system");
    }

    public void setTheme(String theme) {
        prefs.edit().putString(KEY_THEME, theme).apply();
    }

    public String getFontSize() {
        return prefs.getString(KEY_FONT_SIZE, "normal");
    }

    public void setFontSize(String fontSize) {
        prefs.edit().putString(KEY_FONT_SIZE, fontSize).apply();
    }

    public String getDefaultView() {
        return prefs.getString(KEY_DEFAULT_VIEW, "list");
    }

    public void setDefaultView(String view) {
        prefs.edit().putString(KEY_DEFAULT_VIEW, view).apply();
    }

    public String getDefaultSort() {
        return prefs.getString(KEY_DEFAULT_SORT, "date_desc");
    }

    public void setDefaultSort(String sort) {
        prefs.edit().putString(KEY_DEFAULT_SORT, sort).apply();
    }

    public String getCurrency() {
        return prefs.getString(KEY_CURRENCY, "€");
    }

    public void setCurrency(String currency) {
        prefs.edit().putString(KEY_CURRENCY, currency).apply();
    }

    public double getMonthlyBudget() {
        return (double) prefs.getFloat(KEY_MONTHLY_BUDGET, 500.0f);
    }

    public void setMonthlyBudget(double budget) {
        prefs.edit().putFloat(KEY_MONTHLY_BUDGET, (float) budget).apply();
    }
}