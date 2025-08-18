package com.example.finance.repository;

import com.example.finance.model.BankAccount;
import com.example.finance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    List<BankAccount> findByUser(User user);
    
    List<BankAccount> findByUserAndIsActiveTrue(User user);
    
    @Query("SELECT ba FROM BankAccount ba WHERE ba.user = :user AND ba.accountType = :accountType")
    List<BankAccount> findByUserAndAccountType(@Param("user") User user, @Param("accountType") String accountType);
    
    @Query("SELECT ba FROM BankAccount ba WHERE ba.user = :user AND ba.bankName = :bankName")
    List<BankAccount> findByUserAndBankName(@Param("user") User user, @Param("bankName") String bankName);
    
    @Query("SELECT ba FROM BankAccount ba WHERE ba.user = :user AND ba.accountNumber = :accountNumber")
    BankAccount findByUserAndAccountNumber(@Param("user") User user, @Param("accountNumber") String accountNumber);
}
