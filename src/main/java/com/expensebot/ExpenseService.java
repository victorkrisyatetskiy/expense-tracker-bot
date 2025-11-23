package com.expensebot;

import com.expensebot.model.Expense;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExpenseService {
    private DataBaseManager dbManager;
    private final List<String> categories = List.of("\uD83D\uDED2 Groceries",
            "\uD83C\uDF55 Eating out",
            "\uD83D\uDE97 Auto",
            "\uD83E\uDDD2 Kids",
            "☎\uFE0F Bills",
            "\uD83C\uDF93 Education",
            "\uD83C\uDF81 Gifts",
            "\uD83C\uDFAE Entertainment",
            "\uD83E\uDDD1\u200D⚕\uFE0F Health",
            "\uD83E\uDDD1\u200D⚕\uFE0F Rent",
            "\uD83D\uDC55 Shopping",
            "\uD83D\uDE8C Transport",
            "✈\uFE0F Vacation",
            "\uD83D\uDCBC Other");

    public ExpenseService() {
        this.dbManager = new DataBaseManager();
    }

    public List<String> getCategories() {
        return categories;
    }

    public void addExpense(Long userId, String category, Double amount, String description) {
        Expense expense = new Expense(userId, category, amount, description, LocalDate.now());
        dbManager.addExpense(expense);
    }

    public String getExpensesSummary(Long userId, int days) {
        List<Expense> expenses = dbManager.getExpensesByUser(userId, days);
        Double total = dbManager.getTotalExpensesByUser(userId, days);

        if (expenses.isEmpty()) {
            return "For the last " + days + " there is not expenses.";
        }
        StringBuilder summary = new StringBuilder();
        summary.append("Your expenses for the last ").append(days).append(" days:\n\n");

        //Grouping by categories
        Map<String, Double> byCategory = expenses.stream().collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));

        for (Map.Entry<String, Double> entry : byCategory.entrySet()) {
            summary.append(entry.getKey()).append(": ").append(String.format("%.2f", entry.getValue()));

            //Last expense
            summary.append("\n\n Last records:\n");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

            for (int i = 0; i < Math.min(expenses.size(), 5); i++) {
                Expense expense = expenses.get(i);
                summary.append("* ").append(expense.getCategory()).append(" - ").append(String.format("%.2f", expense.getAmount())).append(expense.getDate().format(formatter));
                if (expense.getDescription() != null && !expense.getDescription().isEmpty()) {
                    summary.append(" - ").append(expense.getDescription());
                }
                summary.append("\n");
            }
        }
        return summary.toString();
    }

    public String getStatistics(Long userId){
        Double today = dbManager.getTotalExpensesByUser(userId, 1);
        Double week = dbManager.getTotalExpensesByUser(userId, 7);
        Double month = dbManager.getTotalExpensesByUser(userId, 30);

        return "For last " + "day " + String.format("%.2f", today) +"\n" +
                "week" + String.format("%.2f", week) +"\n" +
                "month" + String.format("%.2f", month);
    }
}


