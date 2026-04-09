package financedashboard.controller;

import financedashboard.model.*;
import financedashboard.service.FinanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class FinanceController {

    @Autowired private FinanceService financeService;

    private Long getUserId(Authentication auth) {
        return (Long) auth.getCredentials();
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary(Authentication auth) {
        return ResponseEntity.ok(financeService.getDashboardSummary(getUserId(auth)));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(Authentication auth) {
        return ResponseEntity.ok(financeService.getRecentTransactions(getUserId(auth)));
    }

    @GetMapping("/goals")
    public ResponseEntity<List<SavingsGoal>> getGoals(Authentication auth) {
        return ResponseEntity.ok(financeService.getSavingsGoals(getUserId(auth)));
    }

    @GetMapping("/debts")
    public ResponseEntity<List<Debt>> getDebts(Authentication auth) {
        return ResponseEntity.ok(financeService.getDebts(getUserId(auth)));
    }

    @GetMapping("/budget")
    public ResponseEntity<Map<String, Object>> getBudget(Authentication auth) {
        return ResponseEntity.ok(financeService.getBudgetStatus(getUserId(auth)));
    }

    @PostMapping("/transactions")
    public ResponseEntity<Transaction> addTransaction(@RequestBody Transaction t, Authentication auth) {
        return ResponseEntity.ok(financeService.addTransaction(t, getUserId(auth)));
    }

    @PostMapping("/goals")
    public ResponseEntity<SavingsGoal> addGoal(@RequestBody SavingsGoal g, Authentication auth) {
        return ResponseEntity.ok(financeService.addGoal(g, getUserId(auth)));
    }

    @PostMapping("/debts")
    public ResponseEntity<Debt> addDebt(@RequestBody Debt d, Authentication auth) {
        return ResponseEntity.ok(financeService.addDebt(d, getUserId(auth)));
    }
}