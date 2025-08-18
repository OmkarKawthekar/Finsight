package com.example.finance.service;

import com.example.finance.model.Transaction;
import com.example.finance.model.User;
import com.example.finance.model.Budget;
import com.example.finance.repository.TransactionRepository;
import com.example.finance.repository.BudgetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private CategorizationService categorizationService;

    @Autowired
    private RealTimeBankingService realTimeBankingService;

    public List<Transaction> getUserTransactions(User user) {
        return transactionRepository.findByUser(user);
    }

    public List<Transaction> getUserTransactionsByDateRange(User user, LocalDate startDate, LocalDate endDate) {
        return transactionRepository.findByUserAndDateBetween(user, startDate, endDate);
    }

    public List<Transaction> getUserTransactionsByCategory(User user, String category) {
        return transactionRepository.findByUserAndCategory(user, category);
    }

    public List<Transaction> getRecentTransactions(User user, int limit) {
        return transactionRepository.findTop10ByUserOrderByDateDesc(user);
    }

    public List<Transaction> getExpenses(User user) {
        return transactionRepository.findExpensesByUser(user);
    }

    public List<Transaction> getIncome(User user) {
        return transactionRepository.findIncomeByUser(user);
    }

    public Transaction saveTransaction(Transaction transaction) {
        // Auto-categorize if not already categorized
        if (transaction.getCategory() == null || transaction.getCategory().isEmpty()) {
            CategorizationService.CategorizationResult result = 
                categorizationService.categorize(transaction.getDescription(), transaction.getMerchantName());
            transaction.setCategory(result.getCategory());
            transaction.setSubCategory(result.getSubCategory());
            transaction.setConfidence(result.getConfidence());
        }

        // Update budget if this is an expense
        if (transaction.isExpense() && !transaction.isExcludedFromBudget()) {
            updateBudgetForTransaction(transaction);
        }

        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Send real-time notification for new transaction
        realTimeBankingService.notifyTransactionAdded(savedTransaction);
        
        return savedTransaction;
    }

    public Transaction updateTransaction(Long transactionId, Transaction updatedTransaction) {
        Optional<Transaction> existingTransaction = transactionRepository.findById(transactionId);
        if (existingTransaction.isPresent()) {
            Transaction transaction = existingTransaction.get();
            
            // Update fields
            transaction.setDescription(updatedTransaction.getDescription());
            transaction.setAmount(updatedTransaction.getAmount());
            transaction.setMerchantName(updatedTransaction.getMerchantName());
            transaction.setCategory(updatedTransaction.getCategory());
            transaction.setSubCategory(updatedTransaction.getSubCategory());
            transaction.setNotes(updatedTransaction.getNotes());
            transaction.setIsExcludedFromBudget(updatedTransaction.isExcludedFromBudget());
            transaction.setUpdatedAt(java.time.LocalDateTime.now());

            Transaction savedTransaction = transactionRepository.save(transaction);
            
            // Send real-time notification for updated transaction
            realTimeBankingService.notifyTransactionUpdated(savedTransaction);
            
            return savedTransaction;
        }
        throw new RuntimeException("Transaction not found with id: " + transactionId);
    }

    public boolean deleteTransaction(Long transactionId) {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);
        if (transaction.isPresent()) {
            Transaction transactionToDelete = transaction.get();
            String username = transactionToDelete.getUser().getUsername();
            
            // Remove from budget if it was included
            if (transactionToDelete.isExpense() && !transactionToDelete.isExcludedFromBudget()) {
                removeTransactionFromBudget(transactionToDelete);
            }
            transactionRepository.deleteById(transactionId);
            
            // Send real-time notification for deleted transaction
            realTimeBankingService.notifyTransactionDeleted(transactionId, username);
            
            return true;
        }
        return false;
    }

    public List<Transaction> searchTransactions(User user, String searchTerm) {
        List<Transaction> byDescription = transactionRepository.findByUserAndDescriptionContaining(user, searchTerm);
        List<Transaction> byMerchant = transactionRepository.findByUserAndMerchantNameContaining(user, searchTerm);
        
        // Combine and remove duplicates
        byDescription.addAll(byMerchant);
        return byDescription.stream().distinct().toList();
    }

    public List<Transaction> getRecurringTransactions(User user) {
        return transactionRepository.findRecurringTransactions(user);
    }

    public List<Transaction> getLowConfidenceTransactions(User user) {
        return transactionRepository.findByUserAndConfidence(user, "LOW");
    }

    public Double getTotalExpenses(User user, LocalDate startDate, LocalDate endDate) {
        Double total = transactionRepository.getTotalExpensesByUserAndDateRange(user, startDate, endDate);
        return total != null ? total : 0.0;
    }

    public Double getTotalIncome(User user, LocalDate startDate, LocalDate endDate) {
        Double total = transactionRepository.getTotalIncomeByUserAndDateRange(user, startDate, endDate);
        return total != null ? total : 0.0;
    }

    public Double getNetSavings(User user, LocalDate startDate, LocalDate endDate) {
        Double income = getTotalIncome(user, startDate, endDate);
        Double expenses = getTotalExpenses(user, startDate, endDate);
        return income - expenses;
    }

    private void updateBudgetForTransaction(Transaction transaction) {
        if (transaction.getCategory() == null) return;

        int year = transaction.getDate().getYear();
        int month = transaction.getDate().getMonthValue();

        Budget budget = budgetRepository.findByUserAndCategoryAndPeriod(
            transaction.getUser(), transaction.getCategory(), year, month);

        if (budget != null) {
            budget.setSpentAmount(budget.getSpentAmount() + transaction.getAbsoluteAmount());
            budgetRepository.save(budget);
        }
    }

    private void removeTransactionFromBudget(Transaction transaction) {
        if (transaction.getCategory() == null) return;

        int year = transaction.getDate().getYear();
        int month = transaction.getDate().getMonthValue();

        Budget budget = budgetRepository.findByUserAndCategoryAndPeriod(
            transaction.getUser(), transaction.getCategory(), year, month);

        if (budget != null) {
            budget.setSpentAmount(budget.getSpentAmount() - transaction.getAbsoluteAmount());
            budgetRepository.save(budget);
        }
    }

    public void recategorizeTransaction(Long transactionId, String newCategory, String newSubCategory) {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);
        if (transaction.isPresent()) {
            Transaction t = transaction.get();
            t.setCategory(newCategory);
            t.setSubCategory(newSubCategory);
            t.setConfidence("MANUAL");
            t.setUpdatedAt(java.time.LocalDateTime.now());
            transactionRepository.save(t);
        }
    }

    public void markAsRecurring(Long transactionId, String pattern) {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);
        if (transaction.isPresent()) {
            Transaction t = transaction.get();
            t.setRecurring(true);
            t.setRecurringPattern(pattern);
            t.setUpdatedAt(java.time.LocalDateTime.now());
            transactionRepository.save(t);
        }
    }

    public void excludeFromBudget(Long transactionId) {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);
        if (transaction.isPresent()) {
            Transaction t = transaction.get();
            if (t.isExpense() && !t.isExcludedFromBudget()) {
                removeTransactionFromBudget(t);
                t.setIsExcludedFromBudget(true);
                t.setUpdatedAt(java.time.LocalDateTime.now());
                transactionRepository.save(t);
            }
        }
    }

    public void includeInBudget(Long transactionId) {
        Optional<Transaction> transaction = transactionRepository.findById(transactionId);
        if (transaction.isPresent()) {
            Transaction t = transaction.get();
            if (t.isExpense() && t.isExcludedFromBudget()) {
                t.setIsExcludedFromBudget(false);
                updateBudgetForTransaction(t);
                t.setUpdatedAt(java.time.LocalDateTime.now());
                transactionRepository.save(t);
            }
        }
    }
}