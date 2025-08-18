package com.example.finance.controller;

import com.example.finance.model.SavingsGoal;
import com.example.finance.model.User;
import com.example.finance.repository.SavingsGoalRepository;
import com.example.finance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/savings-goals")
@CrossOrigin(origins = "*")
public class SavingsGoalController {

    @Autowired
    private SavingsGoalRepository savingsGoalRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/user/{username}")
    public ResponseEntity<List<SavingsGoal>> getUserSavingsGoals(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(savingsGoalRepository.findByUser(user));
    }

    @GetMapping("/user/{username}/active")
    public ResponseEntity<List<SavingsGoal>> getActiveSavingsGoals(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(savingsGoalRepository.findByUserAndStatus(user, "ACTIVE"));
    }

    @GetMapping("/user/{username}/completed")
    public ResponseEntity<List<SavingsGoal>> getCompletedSavingsGoals(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(savingsGoalRepository.findByUserAndStatus(user, "COMPLETED"));
    }

    @GetMapping("/user/{username}/overdue")
    public ResponseEntity<List<SavingsGoal>> getOverdueSavingsGoals(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(savingsGoalRepository.findByUserAndStatus(user, "OVERDUE"));
    }

    @PostMapping("/user/{username}")
    public ResponseEntity<SavingsGoal> createSavingsGoal(
            @PathVariable String username,
            @RequestBody SavingsGoal savingsGoal) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        savingsGoal.setUser(user);
        savingsGoal.setCreatedAt(LocalDateTime.now());
        savingsGoal.setUpdatedAt(LocalDateTime.now());
        
        SavingsGoal savedGoal = savingsGoalRepository.save(savingsGoal);
        return ResponseEntity.ok(savedGoal);
    }

    @PutMapping("/{goalId}")
    public ResponseEntity<SavingsGoal> updateSavingsGoal(
            @PathVariable Long goalId,
            @RequestBody SavingsGoal goalDetails) {
        Optional<SavingsGoal> goalOpt = savingsGoalRepository.findById(goalId);
        if (goalOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        SavingsGoal goal = goalOpt.get();
        goal.setName(goalDetails.getName());
        goal.setDescription(goalDetails.getDescription());
        goal.setTargetAmount(goalDetails.getTargetAmount());
        goal.setTargetDate(goalDetails.getTargetDate());
        goal.setUpdatedAt(LocalDateTime.now());
        
        SavingsGoal updatedGoal = savingsGoalRepository.save(goal);
        return ResponseEntity.ok(updatedGoal);
    }

    @DeleteMapping("/{goalId}")
    public ResponseEntity<Void> deleteSavingsGoal(@PathVariable Long goalId) {
        if (!savingsGoalRepository.existsById(goalId)) {
            return ResponseEntity.notFound().build();
        }
        savingsGoalRepository.deleteById(goalId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{goalId}/add-amount")
    public ResponseEntity<SavingsGoal> addAmountToGoal(
            @PathVariable Long goalId,
            @RequestBody AddAmountRequest request) {
        Optional<SavingsGoal> goalOpt = savingsGoalRepository.findById(goalId);
        if (goalOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        SavingsGoal goal = goalOpt.get();
        goal.addAmount(request.getAmount());
        
        SavingsGoal updatedGoal = savingsGoalRepository.save(goal);
        return ResponseEntity.ok(updatedGoal);
    }

    @PostMapping("/{goalId}/mark-completed")
    public ResponseEntity<SavingsGoal> markGoalAsCompleted(@PathVariable Long goalId) {
        Optional<SavingsGoal> goalOpt = savingsGoalRepository.findById(goalId);
        if (goalOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        SavingsGoal goal = goalOpt.get();
        goal.setStatus("COMPLETED");
        goal.setUpdatedAt(LocalDateTime.now());
        
        SavingsGoal updatedGoal = savingsGoalRepository.save(goal);
        return ResponseEntity.ok(updatedGoal);
    }

    @PostMapping("/{goalId}/mark-cancelled")
    public ResponseEntity<SavingsGoal> markGoalAsCancelled(@PathVariable Long goalId) {
        Optional<SavingsGoal> goalOpt = savingsGoalRepository.findById(goalId);
        if (goalOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        SavingsGoal goal = goalOpt.get();
        goal.setStatus("CANCELLED");
        goal.setUpdatedAt(LocalDateTime.now());
        
        SavingsGoal updatedGoal = savingsGoalRepository.save(goal);
        return ResponseEntity.ok(updatedGoal);
    }

    public static class AddAmountRequest {
        private Double amount;

        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
    }
}
