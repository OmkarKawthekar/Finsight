package com.example.finance.repository;

import com.example.finance.model.Transaction;
import com.example.finance.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUser(User user);
    
    List<Transaction> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);
    
    List<Transaction> findByUserAndCategory(User user, String category);
    
    List<Transaction> findByUserAndTransactionType(User user, String transactionType);
    
    List<Transaction> findByUserAndDateBetweenAndCategory(User user, LocalDate startDate, LocalDate endDate, String category);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user ORDER BY t.date DESC")
    List<Transaction> findTop10ByUserOrderByDateDesc(@Param("user") User user);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user AND t.amount < 0 ORDER BY t.date DESC")
    List<Transaction> findExpensesByUser(@Param("user") User user);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user AND t.amount > 0 ORDER BY t.date DESC")
    List<Transaction> findIncomeByUser(@Param("user") User user);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user AND t.merchantName LIKE %:merchant% ORDER BY t.date DESC")
    List<Transaction> findByUserAndMerchantNameContaining(@Param("user") User user, @Param("merchant") String merchant);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user AND t.description LIKE %:description% ORDER BY t.date DESC")
    List<Transaction> findByUserAndDescriptionContaining(@Param("user") User user, @Param("description") String description);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user AND t.isRecurring = true ORDER BY t.date DESC")
    List<Transaction> findRecurringTransactions(@Param("user") User user);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user AND t.confidence = :confidence ORDER BY t.date DESC")
    List<Transaction> findByUserAndConfidence(@Param("user") User user, @Param("confidence") String confidence);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user ORDER BY t.date DESC")
    Page<Transaction> findByUserOrderByDateDesc(@Param("user") User user, Pageable pageable);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user = :user AND t.date BETWEEN :startDate AND :endDate AND t.amount < 0")
    Double getTotalExpensesByUserAndDateRange(@Param("user") User user, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user = :user AND t.date BETWEEN :startDate AND :endDate AND t.amount > 0")
    Double getTotalIncomeByUserAndDateRange(@Param("user") User user, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT t.category, SUM(ABS(t.amount)) FROM Transaction t WHERE t.user = :user AND t.date BETWEEN :startDate AND :endDate AND t.amount < 0 GROUP BY t.category ORDER BY SUM(ABS(t.amount)) DESC")
    List<Object[]> getCategoryTotalsByUserAndDateRange(@Param("user") User user, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
