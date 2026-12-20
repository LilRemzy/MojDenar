package com.example.mojdenar;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Singleton razred za trajno shranjevanje izdatkov in ciljev v JSON datoteki z knjižnico Gson.
 * Datoteki expenses.json in goals.json se nahajata v notranjem pomnilniku aplikacije (getFilesDir()).
 */
public class DataRepository {
    private static final String TAG = "DataRepository";
    private static final String EXPENSES_FILE = "expenses.json";
    private static final String GOALS_FILE = "goals.json";

    private static DataRepository instance;
    private final Context context;
    private final Gson gson;
    private List<Expense> expenses;
    private List<Goal> goals;

    // Zasebni konstruktor: ob prvem zagonu ustvari začetne podatke, sicer naloži obstoječe iz JSON datotek
    private DataRepository(Context context) {
        this.context = context.getApplicationContext();
        this.gson = new Gson();
        this.expenses = new ArrayList<>();
        this.goals = new ArrayList<>();

        SettingsManager settingsManager = SettingsManager.getInstance(this.context);
        if (settingsManager.isFirstRun()) {
            Log.d(TAG, "Ob prvem zagonu ustvarjam začetne testne podatke...");
            initDefaultData();
            settingsManager.setFirstRun(false);
        } else {
            loadExpenses();
            loadGoals();
        }
    }

    // Enojna instanca (Singleton)
    public static synchronized DataRepository getInstance(Context context) {
        if (instance == null) {
            instance = new DataRepository(context);
        }
        return instance;
    }

    // Začetni vnos 15 izdatkov in 2 ciljev ob prvem zagonu
    private void initDefaultData() {
        expenses = new ArrayList<>();
        goals = new ArrayList<>();

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd. MM. yyyy", Locale.getDefault());
        Calendar cal = Calendar.getInstance();

        // 5x Hrana
        cal.set(Calendar.DAY_OF_MONTH, 2);
        expenses.add(new Expense(null, 15.50, "Hrana", dateFormat.format(cal.getTime()), "12:30", "Kosilo v restavraciji", "Restavracija Grad", "Kartica", false));
        cal.set(Calendar.DAY_OF_MONTH, 5);
        expenses.add(new Expense(null, 42.80, "Hrana", dateFormat.format(cal.getTime()), "16:45", "Nakup živil", "Spar", "Kartica", true));
        cal.set(Calendar.DAY_OF_MONTH, 8);
        expenses.add(new Expense(null, 3.20, "Hrana", dateFormat.format(cal.getTime()), "09:15", "Kava s prijatelji", "Kavarna Central", "Gotovina", false));
        cal.set(Calendar.DAY_OF_MONTH, 11);
        expenses.add(new Expense(null, 8.90, "Hrana", dateFormat.format(cal.getTime()), "11:00", "Sadje in zelenjava", "Tržnica", "Gotovina", false));
        cal.set(Calendar.DAY_OF_MONTH, 14);
        expenses.add(new Expense(null, 24.00, "Hrana", dateFormat.format(cal.getTime()), "19:30", "Večerja", "Picerija", "Kartica", false));

        // 5x Prevoz
        cal.set(Calendar.DAY_OF_MONTH, 3);
        expenses.add(new Expense(null, 60.00, "Prevoz", dateFormat.format(cal.getTime()), "14:10", "Bencin", "Petrol", "Kartica", true));
        cal.set(Calendar.DAY_OF_MONTH, 6);
        expenses.add(new Expense(null, 4.50, "Prevoz", dateFormat.format(cal.getTime()), "07:50", "Avtobusna karta", "LPP", "Gotovina", false));
        cal.set(Calendar.DAY_OF_MONTH, 9);
        expenses.add(new Expense(null, 5.00, "Prevoz", dateFormat.format(cal.getTime()), "18:00", "Parkirnina", "Parkirna hiša", "Gotovina", false));
        cal.set(Calendar.DAY_OF_MONTH, 12);
        expenses.add(new Expense(null, 16.00, "Prevoz", dateFormat.format(cal.getTime()), "10:20", "Tedenska vinjeta", "DARS", "Kartica", false));
        cal.set(Calendar.DAY_OF_MONTH, 15);
        expenses.add(new Expense(null, 25.00, "Prevoz", dateFormat.format(cal.getTime()), "15:40", "Servis kolesa", "Kolesar", "Kartica", false));

        // 5x Zabava
        cal.set(Calendar.DAY_OF_MONTH, 4);
        expenses.add(new Expense(null, 11.00, "Zabava", dateFormat.format(cal.getTime()), "20:00", "Kino vstopnica", "Cineplexx", "Kartica", false));
        cal.set(Calendar.DAY_OF_MONTH, 7);
        expenses.add(new Expense(null, 12.99, "Zabava", dateFormat.format(cal.getTime()), "00:01", "Naročnina Netflix", "Netflix", "Kartica", true));
        cal.set(Calendar.DAY_OF_MONTH, 10);
        expenses.add(new Expense(null, 35.00, "Zabava", dateFormat.format(cal.getTime()), "21:30", "Koncert", "Cvetličarna", "Kartica", false));
        cal.set(Calendar.DAY_OF_MONTH, 13);
        expenses.add(new Expense(null, 9.00, "Zabava", dateFormat.format(cal.getTime()), "17:00", "Kopalna karta", "Bazen", "Gotovina", false));
        cal.set(Calendar.DAY_OF_MONTH, 16);
        expenses.add(new Expense(null, 20.00, "Zabava", dateFormat.format(cal.getTime()), "19:00", "Družabne igre", "Igraonica", "Kartica", false));

        // 2x Goal
        goals.add(new Goal(null, "Počitnice", 1000.0, 350.0, "15. 08. 2025"));
        goals.add(new Goal(null, "Nov telefon", 500.0, 150.0, "01. 12. 2025"));

        saveExpenses();
        saveGoals();
    }

    public List<Expense> getExpenses() {
        return new ArrayList<>(expenses);
    }

    public List<Goal> getGoals() {
        return new ArrayList<>(goals);
    }

    // Nalaganje izdatkov iz expenses.json
    public void loadExpenses() {
        File file = new File(context.getFilesDir(), EXPENSES_FILE);
        if (!file.exists()) {
            Log.d(TAG, "Datoteka expenses.json ne obstaja.");
            expenses = new ArrayList<>();
            return;
        }

        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Expense>>() {}.getType();
            List<Expense> loaded = gson.fromJson(reader, listType);
            if (loaded != null) {
                expenses = loaded;
                Log.d(TAG, "Uspešno naloženih " + expenses.size() + " izdatkov iz expenses.json.");
            } else {
                expenses = new ArrayList<>();
                Log.d(TAG, "Naložena prazna lista izdatkov.");
            }
        } catch (IOException e) {
            Log.e(TAG, "Napaka pri nalaganju izdatkov iz expenses.json", e);
            expenses = new ArrayList<>();
        }
    }

    // Shranjevanje izdatkov v expenses.json
    public void saveExpenses() {
        File file = new File(context.getFilesDir(), EXPENSES_FILE);
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(expenses, writer);
            Log.d(TAG, "Uspešno shranjenih " + expenses.size() + " izdatkov v expenses.json.");
        } catch (IOException e) {
            Log.e(TAG, "Napaka pri shranjevanju izdatkov v expenses.json", e);
        }
    }

    // Dodajanje novega izdatka
    public void addExpense(Expense expense) {
        expenses.add(expense);
        Log.d(TAG, "Dodan nov izdatek ID: " + expense.getId());
        saveExpenses();
    }

    // Posodobitev obstoječega izdatka
    public void updateExpense(Expense expense) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId().equals(expense.getId())) {
                expenses.set(i, expense);
                Log.d(TAG, "Posodobljen izdatek ID: " + expense.getId());
                saveExpenses();
                return;
            }
        }
        Log.e(TAG, "Izdatek z ID " + expense.getId() + " ni bil najden za posodobitev.");
    }

    // Izbris izdatka po ID-ju
    public void deleteExpense(String id) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId().equals(id)) {
                expenses.remove(i);
                Log.d(TAG, "Izbrisan izdatek ID: " + id);
                saveExpenses();
                return;
            }
        }
        Log.e(TAG, "Izdatek z ID " + id + " ni bil najden za izbris.");
    }

    // Nalaganje ciljev iz goals.json
    public void loadGoals() {
        File file = new File(context.getFilesDir(), GOALS_FILE);
        if (!file.exists()) {
            Log.d(TAG, "Datoteka goals.json ne obstaja.");
            goals = new ArrayList<>();
            return;
        }

        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Goal>>() {}.getType();
            List<Goal> loaded = gson.fromJson(reader, listType);
            if (loaded != null) {
                goals = loaded;
                Log.d(TAG, "Uspešno naloženih " + goals.size() + " ciljev iz goals.json.");
            } else {
                goals = new ArrayList<>();
                Log.d(TAG, "Naložena prazna lista ciljev.");
            }
        } catch (IOException e) {
            Log.e(TAG, "Napaka pri nalaganju ciljev iz goals.json", e);
            goals = new ArrayList<>();
        }
    }

    // Shranjevanje ciljev v goals.json
    public void saveGoals() {
        File file = new File(context.getFilesDir(), GOALS_FILE);
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(goals, writer);
            Log.d(TAG, "Uspešno shranjenih " + goals.size() + " ciljev v goals.json.");
        } catch (IOException e) {
            Log.e(TAG, "Napaka pri shranjevanju ciljev v goals.json", e);
        }
    }

    // Dodajanje cilja
    public void addGoal(Goal goal) {
        goals.add(goal);
        Log.d(TAG, "Dodan nov cilj ID: " + goal.getId());
        saveGoals();
    }

    // Posodobitev cilja
    public void updateGoal(Goal goal) {
        for (int i = 0; i < goals.size(); i++) {
            if (goals.get(i).getId().equals(goal.getId())) {
                goals.set(i, goal);
                Log.d(TAG, "Posodobljen cilj ID: " + goal.getId());
                saveGoals();
                return;
            }
        }
        Log.e(TAG, "Cilj z ID " + goal.getId() + " ni bil najden za posodobitev.");
    }

    // Izbris cilja
    public void deleteGoal(String id) {
        for (int i = 0; i < goals.size(); i++) {
            if (goals.get(i).getId().equals(id)) {
                goals.remove(i);
                Log.d(TAG, "Izbrisan cilj ID: " + id);
                saveGoals();
                return;
            }
        }
        Log.e(TAG, "Cilj z ID " + id + " ni bil najden za izbris.");
    }

    // Izračun skupne porabe za tekoči mesec
    public double getTotalSpentThisMonth() {
        double total = 0.0;
        SimpleDateFormat monthYearFormat = new SimpleDateFormat("MM. yyyy", Locale.getDefault());
        String currentMonthYear = monthYearFormat.format(new Date());

        for (Expense expense : expenses) {
            if (expense.getDate() != null && expense.getDate().length() >= 7) {
                String expMonthYear = expense.getDate().substring(4);
                if (expMonthYear.trim().equals(currentMonthYear.trim())) {
                    total += expense.getAmount();
                }
            } else {
                total += expense.getAmount();
            }
        }
        return total;
    }
}