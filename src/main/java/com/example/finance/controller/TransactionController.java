package com.example.finance.controller;

import com.example.finance.model.Transaction;
import com.example.finance.model.User;
import com.example.finance.repository.UserRepository;
import com.example.finance.service.CategorizationService;
import com.example.finance.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategorizationService categorizationService;

    @GetMapping("/user/{username}")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transactionService.getUserTransactions(user));
    }

    @GetMapping("/user/{username}/recent")
    public ResponseEntity<List<Transaction>> getRecentTransactions(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transactionService.getRecentTransactions(user, 10));
    }

    @GetMapping("/user/{username}/date-range")
    public ResponseEntity<List<Transaction>> getTransactionsByDateRange(
            @PathVariable String username,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transactionService.getUserTransactionsByDateRange(user, startDate, endDate));
    }

    @GetMapping("/user/{username}/category/{category}")
    public ResponseEntity<List<Transaction>> getTransactionsByCategory(
            @PathVariable String username,
            @PathVariable String category) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transactionService.getUserTransactionsByCategory(user, category));
    }

    @GetMapping("/user/{username}/expenses")
    public ResponseEntity<List<Transaction>> getExpenses(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transactionService.getExpenses(user));
    }

    @GetMapping("/user/{username}/income")
    public ResponseEntity<List<Transaction>> getIncome(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transactionService.getIncome(user));
    }

    @GetMapping("/user/{username}/search")
    public ResponseEntity<List<Transaction>> searchTransactions(
            @PathVariable String username,
            @RequestParam String searchTerm) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transactionService.searchTransactions(user, searchTerm));
    }

    @GetMapping("/user/{username}/recurring")
    public ResponseEntity<List<Transaction>> getRecurringTransactions(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transactionService.getRecurringTransactions(user));
    }

    @GetMapping("/user/{username}/low-confidence")
    public ResponseEntity<List<Transaction>> getLowConfidenceTransactions(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(transactionService.getLowConfidenceTransactions(user));
    }

    @PostMapping("/user/{username}")
    public ResponseEntity<Transaction> addTransaction(
            @PathVariable String username,
            @RequestBody Transaction transaction) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        transaction.setUser(user);
        if (transaction.getDate() == null) {
            transaction.setDate(LocalDate.now());
        }
        
        Transaction savedTransaction = transactionService.saveTransaction(transaction);
        return ResponseEntity.ok(savedTransaction);
    }

    @PutMapping("/{transactionId}")
    public ResponseEntity<Transaction> updateTransaction(
            @PathVariable Long transactionId,
            @RequestBody Transaction transaction) {
        try {
            Transaction updatedTransaction = transactionService.updateTransaction(transactionId, transaction);
            return ResponseEntity.ok(updatedTransaction);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{transactionId}")
    public ResponseEntity<Map<String, String>> deleteTransaction(@PathVariable Long transactionId) {
        try {
            boolean deleted = transactionService.deleteTransaction(transactionId);
            if (deleted) {
                return ResponseEntity.ok(Map.of("message", "Transaction deleted successfully"));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to delete transaction: " + e.getMessage()));
        }
    }

    @PostMapping("/{transactionId}/recategorize")
    public ResponseEntity<Void> recategorizeTransaction(
            @PathVariable Long transactionId,
            @RequestBody Map<String, String> request) {
        String newCategory = request.get("category");
        String newSubCategory = request.get("subCategory");
        
        transactionService.recategorizeTransaction(transactionId, newCategory, newSubCategory);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{transactionId}/mark-recurring")
    public ResponseEntity<Void> markAsRecurring(
            @PathVariable Long transactionId,
            @RequestBody Map<String, String> request) {
        String pattern = request.get("pattern");
        transactionService.markAsRecurring(transactionId, pattern);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{transactionId}/exclude-from-budget")
    public ResponseEntity<Void> excludeFromBudget(@PathVariable Long transactionId) {
        transactionService.excludeFromBudget(transactionId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{transactionId}/include-in-budget")
    public ResponseEntity<Void> includeInBudget(@PathVariable Long transactionId) {
        transactionService.includeInBudget(transactionId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{username}/summary")
    public ResponseEntity<Map<String, Object>> getTransactionSummary(
            @PathVariable String username,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        Double totalExpenses = transactionService.getTotalExpenses(user, startDate, endDate);
        Double totalIncome = transactionService.getTotalIncome(user, startDate, endDate);
        Double netSavings = transactionService.getNetSavings(user, startDate, endDate);
        
        Map<String, Object> summary = Map.of(
            "totalExpenses", totalExpenses,
            "totalIncome", totalIncome,
            "netSavings", netSavings,
            "savingsRate", totalIncome > 0 ? (netSavings / totalIncome) * 100 : 0
        );
        
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/categorize")
    public ResponseEntity<CategorizationService.CategorizationResult> categorizeTransaction(
            @RequestBody Map<String, String> request) {
        String description = request.get("description");
        String merchantName = request.get("merchantName");
        
        CategorizationService.CategorizationResult result = 
            categorizationService.categorize(description, merchantName);
        
        return ResponseEntity.ok(result);
    }
}