package com.expensebot;

import com.expensebot.model.Expense;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DataBaseManager {
    private static final String DB_URL = "jdbc:sqlite:expenses.db";

    public DataBaseManager() {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement statement = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXIST expenses (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "category TEXT NOT NULL," +
                    "amount TEXT NOT NULL," +
                    "description TEXT," +
                    "date TEXT NOT NULL";
            statement.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addExpense(Expense expense){
        String sql = "INSERT INTO expenses(user_id, category, amount, description, date) VALUES(?,?,?,?,?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setLong(1, expense.getUserId());
            preparedStatement.setString(2, expense.getCategory());
            preparedStatement.setDouble(3, expense.getAmount());
            preparedStatement.setString(4, expense.getDescription());
            preparedStatement.setString(5, expense.getDate().toString());

            preparedStatement.executeUpdate();
        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    public List<Expense> getExpensesByUser(Long userId, int days){
        List<Expense> expenses = new ArrayList<>();
        LocalDate sinceDate = LocalDate.now().minusDays(days);

        String sql = "SELECT * FROM expenses WHERE user_id = ? AND date >= ? ORDER BY date DESC";

        try(Connection conn = DriverManager.getConnection(DB_URL);
        PreparedStatement preparedStatement = conn.prepareStatement(sql)){
            preparedStatement.setLong(1, userId);
            preparedStatement.setString(2, sinceDate.toString());

            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()){
                Expense expense = new Expense();
                expense.setId(resultSet.getLong("id"));
                expense.setUserId(resultSet.getLong("user_id"));
                expense.setCategory(resultSet.getString("category"));
                expense.setAmount(resultSet.getLong("amount"));
                expense.setDescription(resultSet.getString("description"));
                expense.setDate(LocalDate.parse(resultSet.getString("date")));

                expenses.add(expense);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return expenses;
    }

    public Double getTotalExpensesByUser(Long userId, int days){
        LocalDate sinceDate = LocalDate.now().minusDays(days);

        String sql = "SELECT SUM(amount) as total FROM expenses WHERE user_id = ? AND date >= ?";

        try(Connection conn = DriverManager.getConnection(DB_URL);
        PreparedStatement preparedStatement = conn.prepareStatement(sql)){
            preparedStatement.setLong(1, userId);
            preparedStatement.setString(2, sinceDate.toString());

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getDouble("total");
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return 0.0;
    }

}


