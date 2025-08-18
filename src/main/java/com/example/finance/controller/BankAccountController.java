package com.example.finance.controller;

import com.example.finance.model.BankAccount;
import com.example.finance.model.User;
import com.example.finance.repository.BankAccountRepository;
import com.example.finance.repository.UserRepository;
import com.example.finance.service.BankingApiService;
import com.example.finance.service.RealTimeBankingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/bank-accounts")
@CrossOrigin(origins = "*")
public class BankAccountController {

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BankingApiService bankingApiService;

    @Autowired
    private RealTimeBankingService realTimeBankingService;

    @GetMapping("/user/{username}")
    public ResponseEntity<List<BankAccount>> getUserBankAccounts(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(bankAccountRepository.findByUser(user));
    }

    @GetMapping("/user/{username}/active")
    public ResponseEntity<List<BankAccount>> getActiveBankAccounts(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(bankAccountRepository.findByUserAndIsActiveTrue(user));
    }

    @PostMapping("/user/{username}")
    public ResponseEntity<BankAccount> createBankAccount(
            @PathVariable String username,
            @RequestBody BankAccount bankAccount) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        bankAccount.setUser(user);
        bankAccount.setCreatedAt(LocalDateTime.now());
        bankAccount.setActive(true);
        
        BankAccount savedAccount = bankAccountRepository.save(bankAccount);
        return ResponseEntity.ok(savedAccount);
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<BankAccount> updateBankAccount(
            @PathVariable Long accountId,
            @RequestBody BankAccount accountDetails) {
        Optional<BankAccount> accountOpt = bankAccountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        BankAccount account = accountOpt.get();
        account.setAccountNumber(accountDetails.getAccountNumber());
        account.setAccountType(accountDetails.getAccountType());
        account.setBankName(accountDetails.getBankName());
        account.setBankCode(accountDetails.getBankCode());
        account.setCurrentBalance(accountDetails.getCurrentBalance());
        account.setCurrency(accountDetails.getCurrency());
        
        BankAccount updatedAccount = bankAccountRepository.save(account);
        return ResponseEntity.ok(updatedAccount);
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<Void> deleteBankAccount(@PathVariable Long accountId) {
        if (!bankAccountRepository.existsById(accountId)) {
            return ResponseEntity.notFound().build();
        }
        bankAccountRepository.deleteById(accountId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{accountId}/deactivate")
    public ResponseEntity<BankAccount> deactivateBankAccount(@PathVariable Long accountId) {
        Optional<BankAccount> accountOpt = bankAccountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        BankAccount account = accountOpt.get();
        account.setActive(false);
        
        BankAccount updatedAccount = bankAccountRepository.save(account);
        return ResponseEntity.ok(updatedAccount);
    }

    @PostMapping("/{accountId}/activate")
    public ResponseEntity<BankAccount> activateBankAccount(@PathVariable Long accountId) {
        Optional<BankAccount> accountOpt = bankAccountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        BankAccount account = accountOpt.get();
        account.setActive(true);
        
        BankAccount updatedAccount = bankAccountRepository.save(account);
        return ResponseEntity.ok(updatedAccount);
    }

    @PostMapping("/{accountId}/sync")
    public ResponseEntity<BankAccount> syncBankAccount(@PathVariable Long accountId) {
        Optional<BankAccount> accountOpt = bankAccountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        BankAccount account = accountOpt.get();
        
        try {
            // Sync with banking API
            bankingApiService.syncAccount(account);
            account.setLastSyncAt(LocalDateTime.now());
            
            BankAccount updatedAccount = bankAccountRepository.save(account);
            
            // Send real-time notification
            realTimeBankingService.notifyAccountUpdate(updatedAccount);
            
            return ResponseEntity.ok(updatedAccount);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/{accountId}/sync-transactions")
    public ResponseEntity<Map<String, Object>> syncTransactions(@PathVariable Long accountId) {
        Optional<BankAccount> accountOpt = bankAccountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        BankAccount account = accountOpt.get();
        
        try {
            // Fetch transactions from banking API
            List<Object> transactions = bankingApiService.getAccountTransactions(account);
            
            Map<String, Object> response = new HashMap<>();
            response.put("accountId", accountId);
            response.put("transactionsCount", transactions.size());
            response.put("lastSyncAt", LocalDateTime.now());
            response.put("status", "success");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/{accountId}/real-time-status")
    public ResponseEntity<Map<String, Object>> getRealTimeStatus(@PathVariable Long accountId) {
        Optional<BankAccount> accountOpt = bankAccountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        BankAccount account = accountOpt.get();
        
        Map<String, Object> status = new HashMap<>();
        status.put("accountId", account.getId());
        status.put("balance", account.getCurrentBalance());
        status.put("lastSyncAt", account.getLastSyncAt());
        status.put("isActive", account.isActive());
        status.put("bankName", account.getBankName());
        status.put("accountType", account.getAccountType());
        status.put("currency", account.getCurrency());
        status.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(status);
    }

    @PostMapping("/{accountId}/update-balance")
    public ResponseEntity<BankAccount> updateBalance(
            @PathVariable Long accountId,
            @RequestBody UpdateBalanceRequest request) {
        Optional<BankAccount> accountOpt = bankAccountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        BankAccount account = accountOpt.get();
        account.setCurrentBalance(request.getNewBalance());
        
        BankAccount updatedAccount = bankAccountRepository.save(account);
        return ResponseEntity.ok(updatedAccount);
    }

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<List<Object>> getAccountTransactions(@PathVariable Long accountId) {
        Optional<BankAccount> accountOpt = bankAccountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        BankAccount account = accountOpt.get();
        
        try {
            List<Object> transactions = bankingApiService.getAccountTransactions(account);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    public static class UpdateBalanceRequest {
        private Double newBalance;

        public Double getNewBalance() { return newBalance; }
        public void setNewBalance(Double newBalance) { this.newBalance = newBalance; }
    }
}
