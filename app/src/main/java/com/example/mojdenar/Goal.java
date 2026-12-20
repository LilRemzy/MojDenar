package com.example.mojdenar;

import java.util.UUID;

/**
 * Podatkovni model za cilj varčevanja.
 * Vsebuje identifikator, ime cilja, ciljni znesek, že privarčevani znesek in rok varčevanja.
 */
public class Goal {
    private String id;           // Unikaten identifikator cilja
    private String name;         // Ime varčevalnega cilja (npr. "Počitnice")
    private double targetAmount; // Ciljni znesek v evrih (npr. 1000 €)
    private double savedAmount;  // Že privarčevani znesek (npr. 350 €)
    private String deadline;     // Rok za dosego cilja v obliki "dd. MM. yyyy"

    // Prazen konstruktor generira nov UUID
    public Goal() {
        this.id = UUID.randomUUID().toString();
    }

    // Konstruktor s polnimi podatki
    public Goal(String id, String name, double targetAmount, double savedAmount, String deadline) {
        this.id = (id != null && !id.isEmpty()) ? id : UUID.randomUUID().toString();
        this.name = name;
        this.targetAmount = targetAmount;
        this.savedAmount = savedAmount;
        this.deadline = deadline;
    }

    // Getter in Setter metode
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(double targetAmount) { this.targetAmount = targetAmount; }

    public double getSavedAmount() { return savedAmount; }
    public void setSavedAmount(double savedAmount) { this.savedAmount = savedAmount; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
}