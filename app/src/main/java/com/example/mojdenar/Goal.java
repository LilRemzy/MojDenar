package com.example.mojdenar;

import java.util.UUID;

public class Goal {
    private String id;
    private String name;
    private double targetAmount;
    private double savedAmount;
    private String deadline;

    public Goal() {
        this.id = UUID.randomUUID().toString();
    }

    public Goal(String id, String name, double targetAmount, double savedAmount, String deadline) {
        this.id = (id != null && !id.isEmpty()) ? id : UUID.randomUUID().toString();
        this.name = name;
        this.targetAmount = targetAmount;
        this.savedAmount = savedAmount;
        this.deadline = deadline;
    }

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