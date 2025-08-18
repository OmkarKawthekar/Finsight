package com.example.finance.controller;

import com.example.finance.model.User;
import com.example.finance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MainController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "demo") String username, Model model) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            // Create demo user if not exists
            user = createDemoUser();
        }
        model.addAttribute("user", user);
        return "dashboard";
    }

    @GetMapping("/transactions")
    public String transactions(@RequestParam(defaultValue = "demo") String username, Model model) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = createDemoUser();
        }
        model.addAttribute("user", user);
        return "transactions";
    }



    @GetMapping("/budgets")
    public String budgets(@RequestParam(defaultValue = "demo") String username, Model model) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = createDemoUser();
        }
        model.addAttribute("user", user);
        return "budgets";
    }

    @GetMapping("/savings-goals")
    public String savingsGoals(@RequestParam(defaultValue = "demo") String username, Model model) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = createDemoUser();
        }
        model.addAttribute("user", user);
        return "savings-goals";
    }

    @GetMapping("/bank-accounts")
    public String bankAccounts(@RequestParam(defaultValue = "demo") String username, Model model) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            user = createDemoUser();
        }
        model.addAttribute("user", user);
        return "bank-accounts";
    }

    private User createDemoUser() {
        User demoUser = new User("demo", "demo123", "demo@example.com");
        demoUser.setFirstName("Demo");
        demoUser.setLastName("User");
        demoUser.addRole("ADMIN");
        return userRepository.save(demoUser);
    }
}
