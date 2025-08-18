package com.example.finance.controller;

import com.example.finance.model.Budget;
import com.example.finance.model.User;
import com.example.finance.repository.BudgetRepository;
import com.example.finance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/budgets")
@CrossOrigin(origins = "*")
public class BudgetController {

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/user/{username}")
    public ResponseEntity<List<Budget>> getUserBudgets(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(budgetRepository.findByUser(user));
    }

    @GetMapping("/user/{username}/current-month")
    public ResponseEntity<List<Budget>> getCurrentMonthBudgets(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        int currentYear = LocalDateTime.now().getYear();
        int currentMonth = LocalDateTime.now().getMonthValue();
        
        return ResponseEntity.ok(budgetRepository.findByUserAndYearAndMonth(user, currentYear, currentMonth));
    }

    @GetMapping("/user/{username}/month/{year}/{month}")
    public ResponseEntity<List<Budget>> getBudgetsByMonth(
            @PathVariable String username,
            @PathVariable int year,
            @PathVariable int month) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(budgetRepository.findByUserAndYearAndMonth(user, year, month));
    }

    @PostMapping("/user/{username}")
    public ResponseEntity<Budget> createBudget(
            @PathVariable String username,
            @RequestBody Budget budget) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        budget.setUser(user);
        budget.setCreatedAt(LocalDateTime.now());
        budget.setUpdatedAt(LocalDateTime.now());
        
        Budget savedBudget = budgetRepository.save(budget);
        return ResponseEntity.ok(savedBudget);
    }

    @PutMapping("/{budgetId}")
    public ResponseEntity<Budget> updateBudget(
            @PathVariable Long budgetId,
            @RequestBody Budget budgetDetails) {
        Optional<Budget> budgetOpt = budgetRepository.findById(budgetId);
        if (budgetOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Budget budget = budgetOpt.get();
        budget.setMonthlyLimit(budgetDetails.getMonthlyLimit());
        budget.setSpentAmount(budgetDetails.getSpentAmount());
        budget.setUpdatedAt(LocalDateTime.now());
        
        Budget updatedBudget = budgetRepository.save(budget);
        return ResponseEntity.ok(updatedBudget);
    }

    @DeleteMapping("/{budgetId}")
    public ResponseEntity<Void> deleteBudget(@PathVariable Long budgetId) {
        if (!budgetRepository.existsById(budgetId)) {
            return ResponseEntity.notFound().build();
        }
        budgetRepository.deleteById(budgetId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{username}/category/{category}")
    public ResponseEntity<Budget> getBudgetByCategory(
            @PathVariable String username,
            @PathVariable String category,
            @RequestParam(defaultValue = "#{T(java.time.LocalDateTime).now().getYear()}") int year,
            @RequestParam(defaultValue = "#{T(java.time.LocalDateTime).now().getMonthValue()}") int month) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        Budget budget = budgetRepository.findByUserAndCategoryAndPeriod(user, category, year, month);
        if (budget == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(budget);
    }

    @PostMapping("/user/{username}/bulk")
    public ResponseEntity<List<Budget>> createBulkBudgets(
            @PathVariable String username,
            @RequestBody List<Budget> budgets) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        budgets.forEach(budget -> {
            budget.setUser(user);
            budget.setCreatedAt(LocalDateTime.now());
            budget.setUpdatedAt(LocalDateTime.now());
        });
        
        List<Budget> savedBudgets = budgetRepository.saveAll(budgets);
        return ResponseEntity.ok(savedBudgets);
    }
}
