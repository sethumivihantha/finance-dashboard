package financedashboard.service;

import financedashboard.model.*;
import financedashboard.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class FinanceService {

    @Autowired private TransactionRepository transactionRepo;
    @Autowired private SavingsGoalRepository savingsGoalRepo;
    @Autowired private DebtRepository debtRepo;
    @Autowired private BudgetRepository budgetRepo;

    public Map<String, Object> getDashboardSummary(Long userId) {
        int month = LocalDate.now().getMonthValue();
        int year  = LocalDate.now().getYear();
        List<Transaction> monthly = transactionRepo.findByUserIdAndMonthAndYear(userId, month, year);

        BigDecimal income  = monthly.stream().filter(t -> t.getType() == Transaction.TransactionType.INCOME)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expense = monthly.stream().filter(t -> t.getType() == Transaction.TransactionType.EXPENSE)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal rate = income.compareTo(BigDecimal.ZERO) > 0
                ? income.subtract(expense).divide(income, 4, java.math.RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        BigDecimal totalDebt = debtRepo.findByUserId(userId).stream()
                .map(Debt::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalIncome", income);
        summary.put("totalExpense", expense);
        summary.put("savingsRate", rate);
        summary.put("totalDebt", totalDebt);
        return summary;
    }

    public List<Transaction> getRecentTransactions(Long userId) {
        return transactionRepo.findTop10ByUserIdOrderByTxDateDesc(userId);
    }

    public List<SavingsGoal> getSavingsGoals(Long userId) {
        return savingsGoalRepo.findByUserId(userId);
    }

    public List<Debt> getDebts(Long userId) {
        return debtRepo.findByUserId(userId);
    }

    public Map<String, Object> getBudgetStatus(Long userId) {
        int month = LocalDate.now().getMonthValue();
        int year  = LocalDate.now().getYear();
        String monthYear = year + "-" + String.format("%02d", month);
        List<Budget> budgets = budgetRepo.findByUserIdAndMonthYear(userId, monthYear);
        List<Transaction> expenses = transactionRepo.findByUserIdAndMonthAndYear(userId, month, year)
                .stream().filter(t -> t.getType() == Transaction.TransactionType.EXPENSE).toList();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Budget b : budgets) {
            BigDecimal spent = expenses.stream()
                    .filter(t -> t.getCategory().equalsIgnoreCase(b.getCategory()))
                    .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("category", b.getCategory());
            entry.put("limit", b.getBudgetLimit());
            entry.put("spent", spent);
            entry.put("percent", b.getBudgetLimit().compareTo(BigDecimal.ZERO) > 0
                    ? spent.divide(b.getBudgetLimit(), 4, java.math.RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO);
            result.add(entry);
        }
        return Map.of("budgets", result);
    }

    public Transaction addTransaction(Transaction t, Long userId) {
        t.setUserId(userId); return transactionRepo.save(t);
    }
    public SavingsGoal addGoal(SavingsGoal g, Long userId) {
        g.setUserId(userId); return savingsGoalRepo.save(g);
    }
    public Debt addDebt(Debt d, Long userId) {
        d.setUserId(userId); return debtRepo.save(d);
    }
}