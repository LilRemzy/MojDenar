package com.example.mojdenar;

import java.util.UUID;

public class Expense {
    private String id;
    private double amount;
    private String category;
    private String date;
    private String time;
    private String note;
    private String place;
    private String paymentMethod;
    private boolean favorite;

    public Expense() {
        this.id = UUID.randomUUID().toString();
    }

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