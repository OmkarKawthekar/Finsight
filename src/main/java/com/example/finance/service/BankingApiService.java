package com.example.finance.service;

import com.example.finance.model.BankAccount;
import com.example.finance.model.Transaction;
import com.example.finance.model.User;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class BankingApiService {

    @Autowired
    private CategorizationService categorizationService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    @Lazy
    private RealTimeBankingService realTimeBankingService;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public BankingApiService() {
        this.webClient = WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(2 * 1024 * 1024))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public List<Transaction> fetchTransactions(BankAccount bankAccount, LocalDate fromDate, LocalDate toDate) {
        try {
            // This is a mock implementation. In production, you would integrate with real banking APIs
            // like Plaid, Yodlee, or direct bank APIs
            
            String bankCode = bankAccount.getBankCode();
            List<Transaction> transactions = new ArrayList<>();
            
            switch (bankCode.toLowerCase()) {
                case "chase":
                    transactions = fetchChaseTransactions(bankAccount, fromDate, toDate);
                    break;
                case "wells_fargo":
                    transactions = fetchWellsFargoTransactions(bankAccount, fromDate, toDate);
                    break;
                case "bank_of_america":
                    transactions = fetchBankOfAmericaTransactions(bankAccount, fromDate, toDate);
                    break;
                default:
                    transactions = fetchGenericTransactions(bankAccount, fromDate, toDate);
            }
            
            // Process and categorize transactions
            for (Transaction transaction : transactions) {
                CategorizationService.CategorizationResult result = 
                    categorizationService.categorize(transaction.getDescription(), transaction.getMerchantName());
                
                transaction.setCategory(result.getCategory());
                transaction.setSubCategory(result.getSubCategory());
                transaction.setConfidence(result.getConfidence());
                
                // Save transaction
                transactionService.saveTransaction(transaction);
            }
            
            // Send real-time notification for new transactions
            if (!transactions.isEmpty()) {
                realTimeBankingService.notifyTransactionSync(bankAccount, transactions);
            }
            
            return transactions;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch transactions from banking API", e);
        }
    }

    private List<Transaction> fetchChaseTransactions(BankAccount bankAccount, LocalDate fromDate, LocalDate toDate) {
        // Mock Chase API integration
        List<Transaction> transactions = new ArrayList<>();
        
        // Simulate API call with authentication
        String accessToken = bankAccount.getAccessToken();
        if (accessToken == null || isTokenExpired(bankAccount)) {
            refreshAccessToken(bankAccount);
        }
        
        // Mock transaction data
        transactions.add(createMockTransaction("Uber Ride", -25.50, "Uber", "DEBIT", bankAccount.getUser()));
        transactions.add(createMockTransaction("Starbucks Coffee", -4.75, "Starbucks", "DEBIT", bankAccount.getUser()));
        transactions.add(createMockTransaction("Amazon Purchase", -89.99, "Amazon", "DEBIT", bankAccount.getUser()));
        transactions.add(createMockTransaction("Salary Deposit", 2500.00, "Employer Corp", "CREDIT", bankAccount.getUser()));
        
        return transactions;
    }

    private List<Transaction> fetchWellsFargoTransactions(BankAccount bankAccount, LocalDate fromDate, LocalDate toDate) {
        // Mock Wells Fargo API integration
        List<Transaction> transactions = new ArrayList<>();
        
        transactions.add(createMockTransaction("Gas Station", -45.00, "Shell", "DEBIT", bankAccount.getUser()));
        transactions.add(createMockTransaction("Grocery Store", -125.30, "Safeway", "DEBIT", bankAccount.getUser()));
        transactions.add(createMockTransaction("Netflix Subscription", -15.99, "Netflix", "DEBIT", bankAccount.getUser()));
        
        return transactions;
    }

    private List<Transaction> fetchBankOfAmericaTransactions(BankAccount bankAccount, LocalDate fromDate, LocalDate toDate) {
        // Mock Bank of America API integration
        List<Transaction> transactions = new ArrayList<>();
        
        transactions.add(createMockTransaction("Restaurant", -65.00, "Olive Garden", "DEBIT", bankAccount.getUser()));
        transactions.add(createMockTransaction("Target Shopping", -89.45, "Target", "DEBIT", bankAccount.getUser()));
        transactions.add(createMockTransaction("Electric Bill", -120.00, "PG&E", "DEBIT", bankAccount.getUser()));
        
        return transactions;
    }

    private List<Transaction> fetchGenericTransactions(BankAccount bankAccount, LocalDate fromDate, LocalDate toDate) {
        // Generic API integration for other banks
        List<Transaction> transactions = new ArrayList<>();
        
        transactions.add(createMockTransaction("Generic Transaction", -50.00, "Generic Merchant", "DEBIT", bankAccount.getUser()));
        
        return transactions;
    }

    private Transaction createMockTransaction(String description, Double amount, String merchant, String type, User user) {
        Transaction transaction = new Transaction();
        transaction.setDescription(description);
        transaction.setAmount(amount);
        transaction.setMerchantName(merchant);
        transaction.setTransactionType(type);
        transaction.setDate(LocalDate.now());
        transaction.setUser(user);
        return transaction;
    }

    private boolean isTokenExpired(BankAccount bankAccount) {
        return bankAccount.getTokenExpiresAt() != null && 
               bankAccount.getTokenExpiresAt().isBefore(java.time.LocalDateTime.now());
    }

    private void refreshAccessToken(BankAccount bankAccount) {
        // Mock token refresh - in production, this would call the bank's OAuth endpoint
        try {
            // Simulate API call to refresh token
            String newToken = "mock_refreshed_token_" + System.currentTimeMillis();
            bankAccount.setAccessToken(newToken);
            bankAccount.setTokenExpiresAt(java.time.LocalDateTime.now().plusHours(1));
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to refresh access token", e);
        }
    }

    public Mono<JsonNode> callBankingApi(String url, String accessToken) {
        return webClient.get()
                .uri(url)
                .header("Authorization", "Bearer " + accessToken)
                .header("Content-Type", "application/json")
                .retrieve()
                .bodyToMono(JsonNode.class)
                .onErrorMap(throwable -> new RuntimeException("Banking API call failed", throwable));
    }

    public void syncAccountBalance(BankAccount bankAccount) {
        try {
            // Mock balance sync
            Double currentBalance = bankAccount.getCurrentBalance();
            // In production, this would fetch the actual balance from the bank
            bankAccount.setCurrentBalance(currentBalance);
            bankAccount.setLastSyncAt(java.time.LocalDateTime.now());
            
            // Send real-time notification for balance update
            realTimeBankingService.notifyAccountUpdate(bankAccount);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to sync account balance", e);
        }
    }

    public boolean validateBankCredentials(BankAccount bankAccount) {
        try {
            // Mock credential validation
            // In production, this would attempt to authenticate with the bank's API
            return bankAccount.getApiKey() != null && bankAccount.getApiSecret() != null;
            
        } catch (Exception e) {
            return false;
        }
    }

    public void syncAccount(BankAccount bankAccount) {
        try {
            // Sync account balance and transactions
            syncAccountBalance(bankAccount);
            
            // Fetch recent transactions
            LocalDate fromDate = LocalDate.now().minusDays(30);
            LocalDate toDate = LocalDate.now();
            fetchTransactions(bankAccount, fromDate, toDate);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to sync account", e);
        }
    }

    public List<Object> getAccountTransactions(BankAccount bankAccount) {
        try {
            // Fetch transactions and convert to generic objects for API response
            LocalDate fromDate = LocalDate.now().minusDays(90);
            LocalDate toDate = LocalDate.now();
            List<Transaction> transactions = fetchTransactions(bankAccount, fromDate, toDate);
            
            // Convert to generic objects
            List<Object> result = new ArrayList<>();
            for (Transaction transaction : transactions) {
                result.add(Map.of(
                    "id", transaction.getId(),
                    "description", transaction.getDescription(),
                    "amount", transaction.getAmount(),
                    "date", transaction.getDate(),
                    "category", transaction.getCategory(),
                    "merchantName", transaction.getMerchantName()
                ));
            }
            
            return result;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to get account transactions", e);
        }
    }
}
