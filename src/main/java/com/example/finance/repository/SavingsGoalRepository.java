package com.example.finance.repository;

import com.example.finance.model.SavingsGoal;
import com.example.finance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {

    List<SavingsGoal> findByUser(User user);
    
    List<SavingsGoal> findByUserAndStatus(User user, String status);
    
    List<SavingsGoal> findByUserAndStatusIn(User user, List<String> statuses);
    
    @Query("SELECT sg FROM SavingsGoal sg WHERE sg.user = :user AND sg.status = 'ACTIVE' ORDER BY sg.targetDate ASC")
    List<SavingsGoal> findActiveGoalsByUser(@Param("user") User user);
    
    @Query("SELECT sg FROM SavingsGoal sg WHERE sg.user = :user AND sg.targetDate <= :date AND sg.status = 'ACTIVE'")
    List<SavingsGoal> findOverdueGoals(@Param("user") User user, @Param("date") LocalDate date);
    
    @Query("SELECT sg FROM SavingsGoal sg WHERE sg.user = :user AND sg.status = 'COMPLETED' ORDER BY sg.updatedAt DESC")
    List<SavingsGoal> findCompletedGoals(@Param("user") User user);
}
