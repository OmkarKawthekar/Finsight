package com.example.finance.service;

import com.example.finance.model.*;
import com.example.finance.repository.TransactionRepository;
import com.example.finance.repository.BudgetRepository;
import com.example.finance.repository.SavingsGoalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private SavingsGoalRepository savingsGoalRepository;

    public DashboardData getDashboardData(User user, int year, int month) {
        LocalDate startDate = YearMonth.of(year, month).atDay(1);
        LocalDate endDate = YearMonth.of(year, month).atEndOfMonth();

        DashboardData dashboardData = new DashboardData();
        dashboardData.setMonthlyOverview(getMonthlyOverview(user, startDate, endDate));
        dashboardData.setCategoryBreakdown(getCategoryBreakdown(user, startDate, endDate));
        dashboardData.setBudgetStatus(getBudgetStatus(user, year, month));
        dashboardData.setSavingsGoals(getSavingsGoalsStatus(user));
        dashboardData.setRecentTransactions(getRecentTransactions(user, 10));
        dashboardData.setSpendingTrends(getSpendingTrends(user, year));
        dashboardData.setIncomeVsExpenses(getIncomeVsExpenses(user, startDate, endDate));

        return dashboardData;
    }

    private MonthlyOverview getMonthlyOverview(User user, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository.findByUserAndDateBetween(user, startDate, endDate);
        
        double totalIncome = transactions.stream()
                .filter(t -> t.isIncome())
                .mapToDouble(t -> t.getAbsoluteAmount())
                .sum();
        
        double totalExpenses = transactions.stream()
                .filter(t -> t.isExpense())
                .mapToDouble(t -> t.getAbsoluteAmount())
                .sum();
        
        double netSavings = totalIncome - totalExpenses;
        double savingsRate = totalIncome > 0 ? (netSavings / totalIncome) * 100 : 0;
        
        MonthlyOverview overview = new MonthlyOverview();
        overview.setTotalIncome(totalIncome);
        overview.setTotalExpenses(totalExpenses);
        overview.setNetSavings(netSavings);
        overview.setSavingsRate(savingsRate);
        overview.setTransactionCount(transactions.size());
        
        return overview;
    }

    private List<CategoryBreakdown> getCategoryBreakdown(User user, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository.findByUserAndDateBetween(user, startDate, endDate);
        
        Map<String, Double> categoryTotals = transactions.stream()
                .filter(t -> t.isExpense())
                .collect(Collectors.groupingBy(
                    t -> t.getCategory() != null ? t.getCategory() : "Uncategorized",
                    Collectors.summingDouble(t -> t.getAbsoluteAmount())
                ));
        
        double totalExpenses = categoryTotals.values().stream().mapToDouble(Double::doubleValue).sum();
        
        return categoryTotals.entrySet().stream()
                .map(entry -> {
                    CategoryBreakdown breakdown = new CategoryBreakdown();
                    breakdown.setCategory(entry.getKey());
                    breakdown.setAmount(entry.getValue());
                    breakdown.setPercentage(totalExpenses > 0 ? (entry.getValue() / totalExpenses) * 100 : 0);
                    return breakdown;
                })
                .sorted((a, b) -> Double.compare(b.getAmount(), a.getAmount()))
                .collect(Collectors.toList());
    }

    private List<BudgetStatus> getBudgetStatus(User user, int year, int month) {
        List<Budget> budgets = budgetRepository.findByUserAndYearAndMonth(user, year, month);
        
        return budgets.stream()
                .map(budget -> {
                    BudgetStatus status = new BudgetStatus();
                    status.setCategory(budget.getCategory());
                    status.setMonthlyLimit(budget.getMonthlyLimit());
                    status.setSpentAmount(budget.getSpentAmount());
                    status.setRemainingAmount(budget.getRemainingAmount());
                    status.setPercentageUsed(budget.getPercentageUsed());
                    status.setIsOverBudget(budget.isOverBudget());
                    return status;
                })
                .collect(Collectors.toList());
    }

    private List<SavingsGoalStatus> getSavingsGoalsStatus(User user) {
        List<SavingsGoal> goals = savingsGoalRepository.findByUser(user);
        
        return goals.stream()
                .map(goal -> {
                    SavingsGoalStatus status = new SavingsGoalStatus();
                    status.setName(goal.getName());
                    status.setTargetAmount(goal.getTargetAmount());
                    status.setCurrentAmount(goal.getCurrentAmount());
                    status.setRemainingAmount(goal.getRemainingAmount());
                    status.setPercentageComplete(goal.getPercentageComplete());
                    status.setTargetDate(goal.getTargetDate());
                    status.setStatus(goal.getStatus());
                    status.setIsOverdue(goal.isOverdue());
                    return status;
                })
                .collect(Collectors.toList());
    }

    private List<Transaction> getRecentTransactions(User user, int limit) {
        return transactionRepository.findTop10ByUserOrderByDateDesc(user);
    }

    private List<SpendingTrend> getSpendingTrends(User user, int year) {
        List<SpendingTrend> trends = new ArrayList<>();
        
        for (int month = 1; month <= 12; month++) {
            LocalDate startDate = YearMonth.of(year, month).atDay(1);
            LocalDate endDate = YearMonth.of(year, month).atEndOfMonth();
            
            List<Transaction> transactions = transactionRepository.findByUserAndDateBetween(user, startDate, endDate);
            
            double totalExpenses = transactions.stream()
                    .filter(t -> t.isExpense())
                    .mapToDouble(t -> t.getAbsoluteAmount())
                    .sum();
            
            SpendingTrend trend = new SpendingTrend();
            trend.setMonth(month);
            trend.setYear(year);
            trend.setTotalSpending(totalExpenses);
            trends.add(trend);
        }
        
        return trends;
    }

    private IncomeVsExpenses getIncomeVsExpenses(User user, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository.findByUserAndDateBetween(user, startDate, endDate);
        
        double totalIncome = transactions.stream()
                .filter(t -> t.isIncome())
                .mapToDouble(t -> t.getAbsoluteAmount())
                .sum();
        
        double totalExpenses = transactions.stream()
                .filter(t -> t.isExpense())
                .mapToDouble(t -> t.getAbsoluteAmount())
                .sum();
        
        IncomeVsExpenses comparison = new IncomeVsExpenses();
        comparison.setTotalIncome(totalIncome);
        comparison.setTotalExpenses(totalExpenses);
        comparison.setNetAmount(totalIncome - totalExpenses);
        
        return comparison;
    }

    // Data classes for dashboard
    public static class DashboardData {
        private MonthlyOverview monthlyOverview;
        private List<CategoryBreakdown> categoryBreakdown;
        private List<BudgetStatus> budgetStatus;
        private List<SavingsGoalStatus> savingsGoals;
        private List<Transaction> recentTransactions;
        private List<SpendingTrend> spendingTrends;
        private IncomeVsExpenses incomeVsExpenses;

        // Getters and setters
        public MonthlyOverview getMonthlyOverview() { return monthlyOverview; }
        public void setMonthlyOverview(MonthlyOverview monthlyOverview) { this.monthlyOverview = monthlyOverview; }
        
        public List<CategoryBreakdown> getCategoryBreakdown() { return categoryBreakdown; }
        public void setCategoryBreakdown(List<CategoryBreakdown> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; }
        
        public List<BudgetStatus> getBudgetStatus() { return budgetStatus; }
        public void setBudgetStatus(List<BudgetStatus> budgetStatus) { this.budgetStatus = budgetStatus; }
        
        public List<SavingsGoalStatus> getSavingsGoals() { return savingsGoals; }
        public void setSavingsGoals(List<SavingsGoalStatus> savingsGoals) { this.savingsGoals = savingsGoals; }
        
        public List<Transaction> getRecentTransactions() { return recentTransactions; }
        public void setRecentTransactions(List<Transaction> recentTransactions) { this.recentTransactions = recentTransactions; }
        
        public List<SpendingTrend> getSpendingTrends() { return spendingTrends; }
        public void setSpendingTrends(List<SpendingTrend> spendingTrends) { this.spendingTrends = spendingTrends; }
        
        public IncomeVsExpenses getIncomeVsExpenses() { return incomeVsExpenses; }
        public void setIncomeVsExpenses(IncomeVsExpenses incomeVsExpenses) { this.incomeVsExpenses = incomeVsExpenses; }
    }

    public static class MonthlyOverview {
        private double totalIncome;
        private double totalExpenses;
        private double netSavings;
        private double savingsRate;
        private int transactionCount;

        // Getters and setters
        public double getTotalIncome() { return totalIncome; }
        public void setTotalIncome(double totalIncome) { this.totalIncome = totalIncome; }
        
        public double getTotalExpenses() { return totalExpenses; }
        public void setTotalExpenses(double totalExpenses) { this.totalExpenses = totalExpenses; }
        
        public double getNetSavings() { return netSavings; }
        public void setNetSavings(double netSavings) { this.netSavings = netSavings; }
        
        public double getSavingsRate() { return savingsRate; }
        public void setSavingsRate(double savingsRate) { this.savingsRate = savingsRate; }
        
        public int getTransactionCount() { return transactionCount; }
        public void setTransactionCount(int transactionCount) { this.transactionCount = transactionCount; }
    }

    public static class CategoryBreakdown {
        private String category;
        private double amount;
        private double percentage;

        // Getters and setters
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        
        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }
        
        public double getPercentage() { return percentage; }
        public void setPercentage(double percentage) { this.percentage = percentage; }
    }

    public static class BudgetStatus {
        private String category;
        private double monthlyLimit;
        private double spentAmount;
        private double remainingAmount;
        private double percentageUsed;
        private boolean isOverBudget;

        // Getters and setters
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        
        public double getMonthlyLimit() { return monthlyLimit; }
        public void setMonthlyLimit(double monthlyLimit) { this.monthlyLimit = monthlyLimit; }
        
        public double getSpentAmount() { return spentAmount; }
        public void setSpentAmount(double spentAmount) { this.spentAmount = spentAmount; }
        
        public double getRemainingAmount() { return remainingAmount; }
        public void setRemainingAmount(double remainingAmount) { this.remainingAmount = remainingAmount; }
        
        public double getPercentageUsed() { return percentageUsed; }
        public void setPercentageUsed(double percentageUsed) { this.percentageUsed = percentageUsed; }
        
        public boolean isOverBudget() { return isOverBudget; }
        public void setIsOverBudget(boolean overBudget) { isOverBudget = overBudget; }
    }

    public static class SavingsGoalStatus {
        private String name;
        private double targetAmount;
        private double currentAmount;
        private double remainingAmount;
        private double percentageComplete;
        private LocalDate targetDate;
        private String status;
        private boolean isOverdue;

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public double getTargetAmount() { return targetAmount; }
        public void setTargetAmount(double targetAmount) { this.targetAmount = targetAmount; }
        
        public double getCurrentAmount() { return currentAmount; }
        public void setCurrentAmount(double currentAmount) { this.currentAmount = currentAmount; }
        
        public double getRemainingAmount() { return remainingAmount; }
        public void setRemainingAmount(double remainingAmount) { this.remainingAmount = remainingAmount; }
        
        public double getPercentageComplete() { return percentageComplete; }
        public void setPercentageComplete(double percentageComplete) { this.percentageComplete = percentageComplete; }
        
        public LocalDate getTargetDate() { return targetDate; }
        public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public boolean isOverdue() { return isOverdue; }
        public void setIsOverdue(boolean overdue) { isOverdue = overdue; }
    }

    public static class SpendingTrend {
        private int month;
        private int year;
        private double totalSpending;

        // Getters and setters
        public int getMonth() { return month; }
        public void setMonth(int month) { this.month = month; }
        
        public int getYear() { return year; }
        public void setYear(int year) { this.year = year; }
        
        public double getTotalSpending() { return totalSpending; }
        public void setTotalSpending(double totalSpending) { this.totalSpending = totalSpending; }
    }

    public static class IncomeVsExpenses {
        private double totalIncome;
        private double totalExpenses;
        private double netAmount;

        // Getters and setters
        public double getTotalIncome() { return totalIncome; }
        public void setTotalIncome(double totalIncome) { this.totalIncome = totalIncome; }
        
        public double getTotalExpenses() { return totalExpenses; }
        public void setTotalExpenses(double totalExpenses) { this.totalExpenses = totalExpenses; }
        
        public double getNetAmount() { return netAmount; }
        public void setNetAmount(double netAmount) { this.netAmount = netAmount; }
    }
}
