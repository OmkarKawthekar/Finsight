package com.example.finance.controller;

import com.example.finance.model.User;
import com.example.finance.repository.UserRepository;
import com.example.finance.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/user/{username}")
    public ResponseEntity<DashboardService.DashboardData> getDashboardData(
            @PathVariable String username,
            @RequestParam(defaultValue = "#{T(java.time.YearMonth).now().getYear()}") int year,
            @RequestParam(defaultValue = "#{T(java.time.YearMonth).now().getMonthValue()}") int month) {
        
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        DashboardService.DashboardData dashboardData = dashboardService.getDashboardData(user, year, month);
        return ResponseEntity.ok(dashboardData);
    }

    @GetMapping("/user/{username}/current-month")
    public ResponseEntity<DashboardService.DashboardData> getCurrentMonthDashboard(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        YearMonth currentMonth = YearMonth.now();
        DashboardService.DashboardData dashboardData = dashboardService.getDashboardData(
            user, currentMonth.getYear(), currentMonth.getMonthValue());
        
        return ResponseEntity.ok(dashboardData);
    }

    @GetMapping("/user/{username}/monthly-overview")
    public ResponseEntity<DashboardService.MonthlyOverview> getMonthlyOverview(
            @PathVariable String username,
            @RequestParam int year,
            @RequestParam int month) {
        
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        DashboardService.DashboardData dashboardData = dashboardService.getDashboardData(user, year, month);
        return ResponseEntity.ok(dashboardData.getMonthlyOverview());
    }

    @GetMapping("/user/{username}/category-breakdown")
    public ResponseEntity<java.util.List<DashboardService.CategoryBreakdown>> getCategoryBreakdown(
            @PathVariable String username,
            @RequestParam int year,
            @RequestParam int month) {
        
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        DashboardService.DashboardData dashboardData = dashboardService.getDashboardData(user, year, month);
        return ResponseEntity.ok(dashboardData.getCategoryBreakdown());
    }

    @GetMapping("/user/{username}/budget-status")
    public ResponseEntity<java.util.List<DashboardService.BudgetStatus>> getBudgetStatus(
            @PathVariable String username,
            @RequestParam int year,
            @RequestParam int month) {
        
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        DashboardService.DashboardData dashboardData = dashboardService.getDashboardData(user, year, month);
        return ResponseEntity.ok(dashboardData.getBudgetStatus());
    }

    @GetMapping("/user/{username}/savings-goals")
    public ResponseEntity<java.util.List<DashboardService.SavingsGoalStatus>> getSavingsGoals(
            @PathVariable String username) {
        
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        DashboardService.DashboardData dashboardData = dashboardService.getDashboardData(
            user, YearMonth.now().getYear(), YearMonth.now().getMonthValue());
        return ResponseEntity.ok(dashboardData.getSavingsGoals());
    }

    @GetMapping("/user/{username}/spending-trends")
    public ResponseEntity<java.util.List<DashboardService.SpendingTrend>> getSpendingTrends(
            @PathVariable String username,
            @RequestParam int year) {
        
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        DashboardService.DashboardData dashboardData = dashboardService.getDashboardData(user, year, 1);
        return ResponseEntity.ok(dashboardData.getSpendingTrends());
    }

    @GetMapping("/user/{username}/income-vs-expenses")
    public ResponseEntity<DashboardService.IncomeVsExpenses> getIncomeVsExpenses(
            @PathVariable String username,
            @RequestParam int year,
            @RequestParam int month) {
        
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        DashboardService.DashboardData dashboardData = dashboardService.getDashboardData(user, year, month);
        return ResponseEntity.ok(dashboardData.getIncomeVsExpenses());
    }

    @GetMapping("/user/{username}/recent-transactions")
    public ResponseEntity<java.util.List<com.example.finance.model.Transaction>> getRecentTransactions(
            @PathVariable String username) {
        
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        DashboardService.DashboardData dashboardData = dashboardService.getDashboardData(
            user, YearMonth.now().getYear(), YearMonth.now().getMonthValue());
        return ResponseEntity.ok(dashboardData.getRecentTransactions());
    }
}
