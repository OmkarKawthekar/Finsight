package com.example.finance.controller;

import com.example.finance.model.Transaction;
import com.example.finance.model.User;
import com.example.finance.repository.UserRepository;
import com.example.finance.service.CategorizationService;
import com.example.finance.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class CsvUploadController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private CategorizationService categorizationService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/upload-csv")
    public String uploadCsvPage(@RequestParam(defaultValue = "demo") String username, Model model) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = userRepository.findByUsername("demo");
            if (user == null) {
                // Create demo user if not exists
                user = createDemoUser();
            }
        }
        
        model.addAttribute("user", user);
        return "upload-csv";
    }

    @PostMapping("/api/upload-csv")
    @ResponseBody
    public ResponseEntity<?> uploadCsv(@RequestParam("file") MultipartFile file, @RequestParam(defaultValue = "demo") String username) {
        try {
            User user = userRepository.findByUsername(username);
            if (user == null) {
                user = userRepository.findByUsername("demo");
                if (user == null) {
                    // Create demo user if not exists
                    user = createDemoUser();
                }
            }

            List<Transaction> transactions = parseCsvFile(file, user);
            List<String> results = new ArrayList<>();

            for (Transaction transaction : transactions) {
                try {
                    // Use ML categorization service
                    var categorizationResult = categorizationService.categorize(
                        transaction.getDescription(), 
                        transaction.getMerchantName()
                    );
                    
                    transaction.setCategory(categorizationResult.getCategory());
                    transaction.setSubCategory(categorizationResult.getSubCategory());
                    transaction.setConfidence(categorizationResult.getConfidence());
                    
                    transactionService.saveTransaction(transaction);
                    results.add("✓ " + transaction.getDescription() + " - Categorized as " + transaction.getCategory());
                } catch (Exception e) {
                    results.add("✗ " + transaction.getDescription() + " - Error: " + e.getMessage());
                }
            }

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Successfully processed " + transactions.size() + " transactions",
                "results", results
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Error processing CSV: " + e.getMessage()
            ));
        }
    }

    private User createDemoUser() {
        User demoUser = new User("demo", "demo123", "demo@example.com");
        demoUser.setFirstName("Demo");
        demoUser.setLastName("User");
        demoUser.addRole("ADMIN");
        return userRepository.save(demoUser);
    }

    private List<Transaction> parseCsvFile(MultipartFile file, User user) throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;
            
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip header row
                }
                
                String[] values = parseCsvLine(line);
                if (values.length >= 3) {
                    Transaction transaction = new Transaction();
                    transaction.setUser(user);
                    
                    // Parse CSV columns (adjust based on your CSV format)
                    // Expected format: Date,Description,Amount,Merchant (optional)
                    transaction.setDate(parseDate(values[0]));
                    transaction.setDescription(values[1]);
                    transaction.setAmount(parseAmount(values[2]));
                    
                    if (values.length > 3 && !values[3].trim().isEmpty()) {
                        transaction.setMerchantName(values[3]);
                    }
                    
                    transaction.setTransactionType(transaction.getAmount() > 0 ? "CREDIT" : "DEBIT");
                    transaction.setCurrency("USD");
                    
                    transactions.add(transaction);
                }
            }
        }
        
        return transactions;
    }

    private String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString().trim());
        
        return result.toArray(new String[0]);
    }

    private LocalDate parseDate(String dateStr) {
        // Try different date formats
        String[] formats = {"yyyy-MM-dd", "MM/dd/yyyy", "dd/MM/yyyy", "yyyy/MM/dd"};
        
        for (String format : formats) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(format));
            } catch (Exception e) {
                // Continue to next format
            }
        }
        
        // If no format works, return today's date
        return LocalDate.now();
    }

    private Double parseAmount(String amountStr) {
        try {
            // Remove currency symbols and commas
            String cleaned = amountStr.replaceAll("[$,€£¥₹]", "").replaceAll(",", "");
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
