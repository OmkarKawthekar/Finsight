package com.example.finance.service;

import com.example.finance.model.*;
import com.example.finance.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class DataInitializationService implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private SavingsGoalRepository savingsGoalRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private CategorizationService categorizationService;

    @Override
    public void run(String... args) throws Exception {
        // Only initialize if no users exist
        if (userRepository.count() == 0) {
            initializeSampleData();
        }
    }

    private void initializeSampleData() {
        // Create demo user
        User demoUser = createDemoUser();
        
        // Create sample bank accounts
        List<BankAccount> bankAccounts = createSampleBankAccounts(demoUser);
        
        // Create sample transactions
        List<Transaction> transactions = createSampleTransactions(demoUser, bankAccounts);
        
        // Create sample budgets
        List<Budget> budgets = createSampleBudgets(demoUser);
        
        // Create sample savings goals
        List<SavingsGoal> savingsGoals = createSampleSavingsGoals(demoUser);
        
        System.out.println("Sample data initialized successfully!");
        System.out.println("Demo user: demo / demo123");
        System.out.println("Created " + transactions.size() + " transactions");
        System.out.println("Created " + budgets.size() + " budgets");
        System.out.println("Created " + savingsGoals.size() + " savings goals");
        System.out.println("Created " + bankAccounts.size() + " bank accounts");
    }

    private User createDemoUser() {
        User demoUser = new User("demo", "demo123", "demo@example.com");
        demoUser.setFirstName("Demo");
        demoUser.setLastName("User");
        demoUser.addRole("ADMIN");
        demoUser.setPhoneNumber("555-0123");
        return userRepository.save(demoUser);
    }

    private List<BankAccount> createSampleBankAccounts(User user) {
        BankAccount chaseAccount = new BankAccount();
        chaseAccount.setUser(user);
        chaseAccount.setAccountNumber("1234");
        chaseAccount.setAccountType("CHECKING");
        chaseAccount.setBankName("Chase Bank");
        chaseAccount.setBankCode("chase");
        chaseAccount.setCurrentBalance(2500.00);
        chaseAccount.setCurrency("USD");
        chaseAccount.setActive(true);
        chaseAccount.setCreatedAt(LocalDateTime.now());
        chaseAccount.setLastSyncAt(LocalDateTime.now());

        BankAccount wellsFargoAccount = new BankAccount();
        wellsFargoAccount.setUser(user);
        wellsFargoAccount.setAccountNumber("5678");
        wellsFargoAccount.setAccountType("SAVINGS");
        wellsFargoAccount.setBankName("Wells Fargo");
        wellsFargoAccount.setBankCode("wells_fargo");
        wellsFargoAccount.setCurrentBalance(5000.00);
        wellsFargoAccount.setCurrency("USD");
        wellsFargoAccount.setActive(true);
        wellsFargoAccount.setCreatedAt(LocalDateTime.now());
        wellsFargoAccount.setLastSyncAt(LocalDateTime.now());

        return bankAccountRepository.saveAll(Arrays.asList(chaseAccount, wellsFargoAccount));
    }

    private List<Transaction> createSampleTransactions(User user, List<BankAccount> bankAccounts) {
        List<Transaction> transactions = Arrays.asList(
            // Income transactions
            createTransaction("Salary Deposit", 3500.00, "INCOME", "Company Inc", "CREDIT", user, bankAccounts.get(0), LocalDate.now().minusDays(5)),
            createTransaction("Freelance Work", 800.00, "INCOME", "Client XYZ", "CREDIT", user, bankAccounts.get(0), LocalDate.now().minusDays(10)),
            createTransaction("Investment Dividend", 150.00, "INCOME", "Vanguard", "CREDIT", user, bankAccounts.get(1), LocalDate.now().minusDays(15)),
            
            // Food & Dining
            createTransaction("Grocery Shopping", -125.50, "FOOD_AND_DRINK", "Walmart", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(1)),
            createTransaction("Restaurant Dinner", -65.00, "FOOD_AND_DRINK", "Olive Garden", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(2)),
            createTransaction("Coffee Shop", -4.75, "FOOD_AND_DRINK", "Starbucks", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(3)),
            createTransaction("Lunch", -12.50, "FOOD_AND_DRINK", "Subway", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(4)),
            
            // Transportation
            createTransaction("Gas Station", -45.00, "TRANSPORTATION", "Shell", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(1)),
            createTransaction("Uber Ride", -25.50, "TRANSPORTATION", "Uber", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(2)),
            createTransaction("Parking", -8.00, "TRANSPORTATION", "City Parking", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(3)),
            
            // Shopping
            createTransaction("Amazon Purchase", -89.99, "SHOPPING", "Amazon", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(1)),
            createTransaction("Clothing Store", -120.00, "SHOPPING", "Target", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(2)),
            createTransaction("Electronics", -299.99, "SHOPPING", "Best Buy", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(5)),
            
            // Entertainment
            createTransaction("Netflix Subscription", -15.99, "ENTERTAINMENT", "Netflix", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(1)),
            createTransaction("Movie Tickets", -25.00, "ENTERTAINMENT", "AMC Theaters", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(2)),
            createTransaction("Concert Tickets", -150.00, "ENTERTAINMENT", "Ticketmaster", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(10)),
            
            // Health & Fitness
            createTransaction("Gym Membership", -50.00, "HEALTH_AND_FITNESS", "Planet Fitness", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(1)),
            createTransaction("Doctor Visit", -75.00, "HEALTH_AND_FITNESS", "Medical Center", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(5)),
            createTransaction("Pharmacy", -35.00, "HEALTH_AND_FITNESS", "CVS", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(3)),
            
            // Utilities
            createTransaction("Electric Bill", -95.00, "UTILITIES", "Power Company", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(1)),
            createTransaction("Internet Bill", -65.00, "UTILITIES", "Comcast", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(1)),
            createTransaction("Water Bill", -45.00, "UTILITIES", "Water Company", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(1)),
            
            // Other
            createTransaction("Haircut", -30.00, "OTHER", "Salon", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(2)),
            createTransaction("Home Maintenance", -200.00, "OTHER", "Home Depot", "DEBIT", user, bankAccounts.get(0), LocalDate.now().minusDays(5))
        );

        return transactionRepository.saveAll(transactions);
    }

    private Transaction createTransaction(String description, Double amount, String category, String merchant, String type, User user, BankAccount bankAccount, LocalDate date) {
        Transaction transaction = new Transaction();
        transaction.setDescription(description);
        transaction.setAmount(amount);
        transaction.setCategory(category);
        transaction.setMerchantName(merchant);
        transaction.setTransactionType(type);
        transaction.setDate(date);
        transaction.setUser(user);
        transaction.setBankAccount(bankAccount);
        transaction.setCurrency("USD");
        transaction.setConfidence("HIGH");
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setUpdatedAt(LocalDateTime.now());
        
        // Auto-categorize if not already set
        if (category == null || category.isEmpty()) {
            CategorizationService.CategorizationResult result = categorizationService.categorize(description, merchant);
            transaction.setCategory(result.getCategory());
            transaction.setSubCategory(result.getSubCategory());
            transaction.setConfidence(result.getConfidence());
        }
        
        return transaction;
    }

    private List<Budget> createSampleBudgets(User user) {
        int currentYear = LocalDateTime.now().getYear();
        int currentMonth = LocalDateTime.now().getMonthValue();
        
        List<Budget> budgets = Arrays.asList(
            createBudget("FOOD_AND_DRINK", 600.00, currentYear, currentMonth, user),
            createBudget("TRANSPORTATION", 300.00, currentYear, currentMonth, user),
            createBudget("SHOPPING", 400.00, currentYear, currentMonth, user),
            createBudget("ENTERTAINMENT", 200.00, currentYear, currentMonth, user),
            createBudget("HEALTH_AND_FITNESS", 150.00, currentYear, currentMonth, user),
            createBudget("UTILITIES", 250.00, currentYear, currentMonth, user),
            createBudget("OTHER", 300.00, currentYear, currentMonth, user)
        );

        // Calculate spent amounts based on transactions
        for (Budget budget : budgets) {
            double spentAmount = transactionRepository.findByUserAndDateBetweenAndCategory(
                user, 
                LocalDate.of(currentYear, currentMonth, 1),
                LocalDate.of(currentYear, currentMonth, LocalDate.of(currentYear, currentMonth, 1).lengthOfMonth()),
                budget.getCategory()
            ).stream()
            .filter(t -> t.isExpense())
            .mapToDouble(t -> t.getAbsoluteAmount())
            .sum();
            
            budget.setSpentAmount(spentAmount);
        }

        return budgetRepository.saveAll(budgets);
    }

    private Budget createBudget(String category, Double monthlyLimit, int year, int month, User user) {
        Budget budget = new Budget();
        budget.setCategory(category);
        budget.setMonthlyLimit(monthlyLimit);
        budget.setYear(year);
        budget.setMonth(month);
        budget.setUser(user);
        budget.setCurrency("USD");
        budget.setActive(true);
        budget.setCreatedAt(LocalDateTime.now());
        budget.setUpdatedAt(LocalDateTime.now());
        return budget;
    }

    private List<SavingsGoal> createSampleSavingsGoals(User user) {
        List<SavingsGoal> goals = Arrays.asList(
            createSavingsGoal("Emergency Fund", "Save for unexpected expenses", 10000.00, LocalDate.now().plusMonths(12), user),
            createSavingsGoal("Vacation Fund", "Save for summer vacation", 3000.00, LocalDate.now().plusMonths(6), user),
            createSavingsGoal("New Car", "Save for down payment on new car", 8000.00, LocalDate.now().plusMonths(18), user),
            createSavingsGoal("Home Renovation", "Save for kitchen renovation", 15000.00, LocalDate.now().plusMonths(24), user)
        );

        // Set some progress on goals
        goals.get(0).setCurrentAmount(3500.00); // Emergency Fund - 35% complete
        goals.get(1).setCurrentAmount(1200.00); // Vacation Fund - 40% complete
        goals.get(2).setCurrentAmount(2000.00); // New Car - 25% complete
        goals.get(3).setCurrentAmount(3000.00); // Home Renovation - 20% complete

        return savingsGoalRepository.saveAll(goals);
    }

    private SavingsGoal createSavingsGoal(String name, String description, Double targetAmount, LocalDate targetDate, User user) {
        SavingsGoal goal = new SavingsGoal();
        goal.setName(name);
        goal.setDescription(description);
        goal.setTargetAmount(targetAmount);
        goal.setTargetDate(targetDate);
        goal.setUser(user);
        goal.setCurrency("USD");
        goal.setStatus("ACTIVE");
        goal.setCreatedAt(LocalDateTime.now());
        goal.setUpdatedAt(LocalDateTime.now());
        return goal;
    }
}
