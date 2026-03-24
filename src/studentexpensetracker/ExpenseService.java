package studentexpensetracker;

import java.io.IOException;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExpenseService {
    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public List<Expense> getAllExpenses() throws IOException {
        return repository.loadExpenses();
    }

    public void saveExpense(Expense expense) throws IOException {
        repository.addExpense(expense);
    }

    public Map<String, Double> getMonthlyCategoryTotals(YearMonth selectedMonth) throws IOException {
        Map<String, Double> totals = new LinkedHashMap<>();
        for (Expense expense : repository.loadExpenses()) {
            if (YearMonth.from(expense.getDate()).equals(selectedMonth)) {
                totals.merge(expense.getCategory(), expense.getAmount(), Double::sum);
            }
        }
        return totals.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (left, right) -> left,
                        LinkedHashMap::new
                ));
    }

    public double getMonthlyTotal(YearMonth selectedMonth) throws IOException {
        double total = 0;
        for (Expense expense : repository.loadExpenses()) {
            if (YearMonth.from(expense.getDate()).equals(selectedMonth)) {
                total += expense.getAmount();
            }
        }
        return total;
    }

    public List<Expense> getExpensesForMonth(YearMonth selectedMonth) throws IOException {
        return repository.loadExpenses()
                .stream()
                .filter(expense -> YearMonth.from(expense.getDate()).equals(selectedMonth))
                .toList();
    }
}
