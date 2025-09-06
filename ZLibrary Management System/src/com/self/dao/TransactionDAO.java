package com.self.dao;
import com.self.config.DatabaseConfig;
import com.self.model.Transaction;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    
    public boolean issueBook(Transaction transaction) {
        String sql = "INSERT INTO transactions (book_id, student_name, student_id, issue_date, due_date, status, admin_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, transaction.getBookId());
            stmt.setString(2, transaction.getStudentName());
            stmt.setString(3, transaction.getStudentId());
            stmt.setDate(4, Date.valueOf(transaction.getIssueDate()));
            stmt.setDate(5, Date.valueOf(transaction.getDueDate()));
            stmt.setString(6, transaction.getStatus().name());
            stmt.setInt(7, transaction.getAdminId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        transaction.setTransactionId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error issuing book: " + e.getMessage());
        }
        return false;
    }
    
    public boolean returnBook(int transactionId) {
        String sql = "UPDATE transactions SET return_date = ?, status = ? WHERE transaction_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(LocalDate.now()));
            stmt.setString(2, Transaction.TransactionStatus.RETURNED.name());
            stmt.setInt(3, transactionId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error returning book: " + e.getMessage());
        }
        return false;
    }
    
    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title as book_title, b.author as book_author " +
                    "FROM transactions t " +
                    "JOIN books b ON t.book_id = b.book_id " +
                    "ORDER BY t.issue_date DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all transactions: " + e.getMessage());
        }
        return transactions;
    }
    
    public List<Transaction> getActiveTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title as book_title, b.author as book_author " +
                    "FROM transactions t " +
                    "JOIN books b ON t.book_id = b.book_id " +
                    "WHERE t.status = 'ISSUED' " +
                    "ORDER BY t.due_date";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting active transactions: " + e.getMessage());
        }
        return transactions;
    }
    
    public List<Transaction> getOverdueTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title as book_title, b.author as book_author " +
                    "FROM transactions t " +
                    "JOIN books b ON t.book_id = b.book_id " +
                    "WHERE t.status = 'ISSUED' AND t.due_date < ? " +
                    "ORDER BY t.due_date";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(LocalDate.now()));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = mapResultSetToTransaction(rs);
                    transaction.setStatus(Transaction.TransactionStatus.OVERDUE);
                    transactions.add(transaction);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting overdue transactions: " + e.getMessage());
        }
        return transactions;
    }
    
    public Transaction getTransactionById(int transactionId) {
        String sql = "SELECT t.*, b.title as book_title, b.author as book_author " +
                    "FROM transactions t " +
                    "JOIN books b ON t.book_id = b.book_id " +
                    "WHERE t.transaction_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, transactionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTransaction(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting transaction by ID: " + e.getMessage());
        }
        return null;
    }
    
    public List<Transaction> getTransactionsByStudent(String studentId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title as book_title, b.author as book_author " +
                    "FROM transactions t " +
                    "JOIN books b ON t.book_id = b.book_id " +
                    "WHERE t.student_id = ? " +
                    "ORDER BY t.issue_date DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting transactions by student: " + e.getMessage());
        }
        return transactions;
    }
    
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getInt("transaction_id"));
        transaction.setBookId(rs.getInt("book_id"));
        transaction.setStudentName(rs.getString("student_name"));
        transaction.setStudentId(rs.getString("student_id"));
        transaction.setIssueDate(rs.getDate("issue_date").toLocalDate());
        
        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            transaction.setReturnDate(returnDate.toLocalDate());
        }
        
        transaction.setDueDate(rs.getDate("due_date").toLocalDate());
        transaction.setStatus(Transaction.TransactionStatus.valueOf(rs.getString("status")));
        transaction.setAdminId(rs.getInt("admin_id"));
        
        // Set book details
        transaction.setBookTitle(rs.getString("book_title"));
        transaction.setBookAuthor(rs.getString("book_author"));
        
        return transaction;
    }
}