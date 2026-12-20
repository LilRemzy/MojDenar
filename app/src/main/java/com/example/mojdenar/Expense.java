package com.example.mojdenar;

import java.util.UUID;

/**
 * Podatkovni model za posamezen izdatek.
 * Vsebuje identifikator (UUID), znesek, kategorijo, datum, uro, opombo, kraj, način plačila in priljubljenost.
 */
public class Expense {
    private String id;              // Unikaten identifikator izdatka
    private double amount;          // Znesek v evrih ali izbrani valuti
    private String category;        // Kategorija izdatka (npr. Hrana, Prevoz, Zabava)
    private String date;            // Datum izdatka v obliki "dd. MM. yyyy"
    private String time;            // Ura izdatka v obliki "HH:mm"
    private String note;            // Kratka opomba ali opis
    private String place;           // Lokacija ali trgovina (neobvezno)
    private String paymentMethod;   // Način plačila ("Gotovina" ali "Kartica")
    private boolean favorite;       // Zastavica za priljubljen izdatek

    // Prazen konstruktor ustvari unikaten UUID za nov izdatek
    public Expense() {
        this.id = UUID.randomUUID().toString();
    }

    // Konstruktor s polnimi podatki
    public Expense(String id, double amount, String category, String date, String time, String note, String place, String paymentMethod, boolean favorite) {
        this.id = (id != null && !id.isEmpty()) ? id : UUID.randomUUID().toString();
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.time = time;
        this.note = note;
        this.place = place;
        this.paymentMethod = paymentMethod;
        this.favorite = favorite;
    }

    // Getter in Setter metode za dostop do zasebnih polj
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getPlace() { return place; }
    public void setPlace(String place) { this.place = place; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
}