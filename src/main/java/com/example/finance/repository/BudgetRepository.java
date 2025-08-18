package com.example.finance.repository;

import com.example.finance.model.Budget;
import com.example.finance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUser(User user);
    
    List<Budget> findByUserAndYearAndMonth(User user, int year, int month);
    
    List<Budget> findByUserAndIsActiveTrue(User user);
    
    @Query("SELECT b FROM Budget b WHERE b.user = :user AND b.year = :year AND b.month = :month AND b.isActive = true")
    List<Budget> findActiveBudgetsByUserAndPeriod(@Param("user") User user, @Param("year") int year, @Param("month") int month);
    
    @Query("SELECT b FROM Budget b WHERE b.user = :user AND b.category = :category AND b.year = :year AND b.month = :month")
    Budget findByUserAndCategoryAndPeriod(@Param("user") User user, @Param("category") String category, 
                                         @Param("year") int year, @Param("month") int month);
}
