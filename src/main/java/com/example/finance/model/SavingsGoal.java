package com.example.finance.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "savings_goals")
public class SavingsGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private Double targetAmount;
    private Double currentAmount = 0.0;
    private String currency = "USD";
    private LocalDate targetDate;
    private String status = "ACTIVE"; // ACTIVE, COMPLETED, CANCELLED
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
    private User user;

    public SavingsGoal() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public SavingsGoal(String name, String description, Double targetAmount, LocalDate targetDate, User user) {
        this();
        this.name = name;
        this.description = description;
        this.targetAmount = targetAmount;
        this.targetDate = targetDate;
        this.user = user;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(Double targetAmount) { this.targetAmount = targetAmount; }

    public Double getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(Double currentAmount) { 
        this.currentAmount = currentAmount; 
        this.updatedAt = LocalDateTime.now();
        updateStatus();
    }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    // Helper methods
    public Double getRemainingAmount() {
        return targetAmount - currentAmount;
    }

    public Double getPercentageComplete() {
        if (targetAmount == 0) return 0.0;
        return (currentAmount / targetAmount) * 100;
    }

    public boolean isCompleted() {
        return currentAmount >= targetAmount;
    }

    public boolean isOverdue() {
        return LocalDate.now().isAfter(targetDate) && !isCompleted();
    }

    private void updateStatus() {
        if (isCompleted()) {
            this.status = "COMPLETED";
        } else if (isOverdue()) {
            this.status = "OVERDUE";
        } else {
            this.status = "ACTIVE";
        }
    }

    public void addAmount(Double amount) {
        this.currentAmount += amount;
        this.updatedAt = LocalDateTime.now();
        updateStatus();
    }
}
