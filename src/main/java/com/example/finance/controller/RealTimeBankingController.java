package com.example.finance.controller;

import com.example.finance.model.BankAccount;
import com.example.finance.model.User;
import com.example.finance.repository.BankAccountRepository;
import com.example.finance.repository.UserRepository;
import com.example.finance.service.BankingApiService;
import com.example.finance.service.RealTimeBankingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
public class RealTimeBankingController {

    @Autowired
    private BankingApiService bankingApiService;

    @Autowired
    private RealTimeBankingService realTimeBankingService;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private UserRepository userRepository;

    @MessageMapping("/sync-account")
    @SendTo("/topic/sync-status")
    public Map<String, Object> syncAccount(Map<String, Object> request, SimpMessageHeaderAccessor headerAccessor) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long accountId = Long.valueOf(request.get("accountId").toString());
            Optional<BankAccount> accountOpt = bankAccountRepository.findById(accountId);
            
            if (accountOpt.isPresent()) {
                BankAccount account = accountOpt.get();
                
                // Perform sync
                bankingApiService.syncAccount(account);
                
                response.put("status", "success");
                response.put("message", "Account synced successfully");
                response.put("accountId", accountId);
                response.put("lastSyncAt", LocalDateTime.now());
                
            } else {
                response.put("status", "error");
                response.put("message", "Account not found");
            }
            
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to sync account: " + e.getMessage());
        }
        
        return response;
    }

    @MessageMapping("/get-account-status")
    @SendTo("/topic/account-status")
    public Map<String, Object> getAccountStatus(Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long accountId = Long.valueOf(request.get("accountId").toString());
            Optional<BankAccount> accountOpt = bankAccountRepository.findById(accountId);
            
            if (accountOpt.isPresent()) {
                BankAccount account = accountOpt.get();
                
                response.put("accountId", account.getId());
                response.put("balance", account.getCurrentBalance());
                response.put("lastSyncAt", account.getLastSyncAt());
                response.put("isActive", account.isActive());
                response.put("bankName", account.getBankName());
                response.put("accountType", account.getAccountType());
                
            } else {
                response.put("error", "Account not found");
            }
            
        } catch (Exception e) {
            response.put("error", "Failed to get account status: " + e.getMessage());
        }
        
        return response;
    }

    @MessageMapping("/subscribe-to-account")
    public void subscribeToAccount(Map<String, Object> request, SimpMessageHeaderAccessor headerAccessor) {
        // This method handles subscription to account updates
        // The actual subscription is handled by the WebSocket configuration
        String username = request.get("username").toString();
        Long accountId = Long.valueOf(request.get("accountId").toString());
        
        // You can add additional logic here for subscription management
        System.out.println("User " + username + " subscribed to account " + accountId);
    }

    @MessageMapping("/unsubscribe-from-account")
    public void unsubscribeFromAccount(Map<String, Object> request, SimpMessageHeaderAccessor headerAccessor) {
        // This method handles unsubscription from account updates
        String username = request.get("username").toString();
        Long accountId = Long.valueOf(request.get("accountId").toString());
        
        // You can add additional logic here for subscription management
        System.out.println("User " + username + " unsubscribed from account " + accountId);
    }
}
