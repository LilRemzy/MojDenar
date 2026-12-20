package com.example.mojdenar;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Razred za upravljanje z nastavitvami aplikacije prek SharedPreferences.
 * Shranjuje temo, velikost pisave, privzeti prikaz, razvrščanje, valuto in mesečni proračun.
 */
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

    // Zasebni konstruktor za vzorec Singleton
    private SettingsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Vračanje enojne instance razreda (Singleton)
    public static synchronized SettingsManager getInstance(Context context) {
        if (instance == null) {
            instance = new SettingsManager(context);
        }
        return instance;
    }

    // Zastavica za prvi zagon aplikacije
    public boolean isFirstRun() {
        return prefs.getBoolean(KEY_FIRST_RUN, true);
    }

    public void setFirstRun(boolean isFirstRun) {
        prefs.edit().putBoolean(KEY_FIRST_RUN, isFirstRun).apply();
    }

    // Nastavitev teme (system/light/dark)
    public String getTheme() {
        return prefs.getString(KEY_THEME, "system");
    }

    public void setTheme(String theme) {
        prefs.edit().putString(KEY_THEME, theme).apply();
    }

    // Velikost pisave (normal/small/large)
    public String getFontSize() {
        return prefs.getString(KEY_FONT_SIZE, "normal");
    }

    public void setFontSize(String fontSize) {
        prefs.edit().putString(KEY_FONT_SIZE, fontSize).apply();
    }

    // Privzeti prikaz (list/grid)
    public String getDefaultView() {
        return prefs.getString(KEY_DEFAULT_VIEW, "list");
    }

    public void setDefaultView(String view) {
        prefs.edit().putString(KEY_DEFAULT_VIEW, view).apply();
    }

    // Privzeto razvrščanje
    public String getDefaultSort() {
        return prefs.getString(KEY_DEFAULT_SORT, "date_desc");
    }

    public void setDefaultSort(String sort) {
        prefs.edit().putString(KEY_DEFAULT_SORT, sort).apply();
    }

    // Izbrana valuta (€ / $ / £)
    public String getCurrency() {
        return prefs.getString(KEY_CURRENCY, "€");
    }

    public void setCurrency(String currency) {
        prefs.edit().putString(KEY_CURRENCY, currency).apply();
    }

    // Mesečni proračun v evrih (privzeto 500 €)
    public double getMonthlyBudget() {
        return prefs.getFloat(KEY_MONTHLY_BUDGET, 500.0f);
    }

    public void setMonthlyBudget(double budget) {
        prefs.edit().putFloat(KEY_MONTHLY_BUDGET, (float) budget).apply();
    }
}