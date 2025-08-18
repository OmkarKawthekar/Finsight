package com.example.finance.service;

import com.example.finance.model.BankAccount;
import com.example.finance.model.Transaction;
import com.example.finance.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RealTimeBankingService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    @Lazy
    private BankingApiService bankingApiService;

    @Autowired
    @Lazy
    private TransactionService transactionService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void notifyAccountUpdate(BankAccount bankAccount) {
        try {
            Map<String, Object> update = new HashMap<>();
            update.put("type", "ACCOUNT_UPDATE");
            update.put("accountId", bankAccount.getId());
            update.put("balance", bankAccount.getCurrentBalance());
            update.put("lastSyncAt", bankAccount.getLastSyncAt());
            update.put("timestamp", LocalDateTime.now());

            String username = bankAccount.getUser().getUsername();
            messagingTemplate.convertAndSend("/topic/user/" + username + "/accounts", update);
        } catch (Exception e) {
            // Log error but don't throw to avoid breaking the main flow
            System.err.println("Failed to send account update notification: " + e.getMessage());
        }
    }

    public void notifyTransactionSync(BankAccount bankAccount, List<Transaction> newTransactions) {
        try {
            Map<String, Object> sync = new HashMap<>();
            sync.put("type", "TRANSACTION_SYNC");
            sync.put("accountId", bankAccount.getId());
            sync.put("newTransactionsCount", newTransactions.size());
            sync.put("timestamp", LocalDateTime.now());

            String username = bankAccount.getUser().getUsername();
            messagingTemplate.convertAndSend("/topic/user/" + username + "/transactions", sync);
        } catch (Exception e) {
            System.err.println("Failed to send transaction sync notification: " + e.getMessage());
        }
    }

    public void notifyTransactionDeleted(Long transactionId, String username) {
        try {
            Map<String, Object> delete = new HashMap<>();
            delete.put("type", "TRANSACTION_DELETED");
            delete.put("transactionId", transactionId);
            delete.put("timestamp", LocalDateTime.now());

            messagingTemplate.convertAndSend("/topic/user/" + username + "/transactions", delete);
        } catch (Exception e) {
            System.err.println("Failed to send transaction delete notification: " + e.getMessage());
        }
    }

    public void notifyTransactionAdded(Transaction transaction) {
        try {
            Map<String, Object> add = new HashMap<>();
            add.put("type", "TRANSACTION_ADDED");
            add.put("transaction", transaction);
            add.put("timestamp", LocalDateTime.now());

            String username = transaction.getUser().getUsername();
            messagingTemplate.convertAndSend("/topic/user/" + username + "/transactions", add);
        } catch (Exception e) {
            System.err.println("Failed to send transaction add notification: " + e.getMessage());
        }
    }

    public void notifyTransactionUpdated(Transaction transaction) {
        try {
            Map<String, Object> update = new HashMap<>();
            update.put("type", "TRANSACTION_UPDATED");
            update.put("transaction", transaction);
            update.put("timestamp", LocalDateTime.now());

            String username = transaction.getUser().getUsername();
            messagingTemplate.convertAndSend("/topic/user/" + username + "/transactions", update);
        } catch (Exception e) {
            System.err.println("Failed to send transaction update notification: " + e.getMessage());
        }
    }

    public void notifyBalanceAlert(BankAccount bankAccount, String alertType, String message) {
        try {
            Map<String, Object> alert = new HashMap<>();
            alert.put("type", "BALANCE_ALERT");
            alert.put("alertType", alertType);
            alert.put("message", message);
            alert.put("accountId", bankAccount.getId());
            alert.put("balance", bankAccount.getCurrentBalance());
            alert.put("timestamp", LocalDateTime.now());

            String username = bankAccount.getUser().getUsername();
            messagingTemplate.convertAndSend("/topic/user/" + username + "/alerts", alert);
        } catch (Exception e) {
            System.err.println("Failed to send balance alert notification: " + e.getMessage());
        }
    }

    // Scheduled task to check for low balance alerts
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void checkBalanceAlerts() {
        // This would typically query all active bank accounts and check for low balances
        // For now, it's a placeholder for the scheduled task
    }

    // Scheduled task to sync accounts periodically
    @Scheduled(fixedRate = 900000) // Every 15 minutes
    public void periodicAccountSync() {
        // This would typically sync all active bank accounts
        // For now, it's a placeholder for the scheduled task
    }
}
