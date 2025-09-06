package com.self.service;

import com.self.dao.BookDAO;
import com.self.dao.AdminDAO;
import com.self.dao.TransactionDAO;
import com.self.model.Book;
import com.self.model.Admin;
import com.self.model.Transaction;
import java.time.LocalDate;
import java.util.List;

public class LibraryService {
    private BookDAO bookDAO;
    private AdminDAO adminDAO;
    private TransactionDAO transactionDAO;
    
    public LibraryService() {
        this.bookDAO = new BookDAO();
        this.adminDAO = new AdminDAO();
        this.transactionDAO = new TransactionDAO();
    }
    
    // Admin operations
    public Admin authenticateAdmin(String username, String password) {
        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Username and password cannot be empty");
        }
        return adminDAO.authenticate(username.trim(), password);
    }
    
    // Book operations
    public boolean addBook(Book book) {
        validateBook(book);
        return bookDAO.addBook(book);
    }
    
    public boolean updateBook(Book book) {
        validateBook(book);
        return bookDAO.updateBook(book);
    }
    
    public boolean deleteBook(int bookId) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("Invalid book ID");
        }
        
        // Check if book has active transactions
        List<Transaction> activeTransactions = transactionDAO.getActiveTransactions();
        for (Transaction transaction : activeTransactions) {
            if (transaction.getBookId() == bookId) {
                throw new IllegalStateException("Cannot delete book with active transactions");
            }
        }
        
        return bookDAO.deleteBook(bookId);
    }
    
    public List<Book> getAllBooks() {
        return bookDAO.getAllBooks();
    }
    
    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBooks();
        }
        return bookDAO.searchBooks(keyword.trim());
    }
    
    public Book getBookById(int bookId) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("Invalid book ID");
        }
        return bookDAO.getBookById(bookId);
    }
    
    // Transaction operations
    public boolean issueBook(int bookId, String studentName, String studentId, int adminId) {
        // Validate inputs
        if (bookId <= 0) {
            throw new IllegalArgumentException("Invalid book ID");
        }
        if (studentName == null || studentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty");
        }
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        if (adminId <= 0) {
            throw new IllegalArgumentException("Invalid admin ID");
        }
        
        // Check if book exists and is available
        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }
        if (!book.isAvailable()) {
            throw new IllegalStateException("Book is not available for issue");
        }
        
        // Check if student already has the same book issued
        List<Transaction> studentTransactions = transactionDAO.getTransactionsByStudent(studentId.trim());
        for (Transaction transaction : studentTransactions) {
            if (transaction.getBookId() == bookId && transaction.getStatus() == Transaction.TransactionStatus.ISSUED) {
                throw new IllegalStateException("Student already has this book issued");
            }
        }
        
        // Create transaction
        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusDays(14); // 14 days loan period
        
        Transaction transaction = new Transaction(bookId, studentName.trim(), studentId.trim(), 
                                                issueDate, dueDate, adminId);
        
        // Issue book and update stock
        if (transactionDAO.issueBook(transaction)) {
            return bookDAO.updateBookStock(bookId, -1);
        }
        return false;
    }
    
    public boolean returnBook(int transactionId) {
        if (transactionId <= 0) {
            throw new IllegalArgumentException("Invalid transaction ID");
        }
        
        Transaction transaction = transactionDAO.getTransactionById(transactionId);
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction not found");
        }
        
        if (transaction.getStatus() != Transaction.TransactionStatus.ISSUED) {
            throw new IllegalStateException("Book is not currently issued");
        }
        
        // Return book and update stock
        if (transactionDAO.returnBook(transactionId)) {
            return bookDAO.updateBookStock(transaction.getBookId(), 1);
        }
        return false;
    }
    
    public List<Transaction> getAllTransactions() {
        return transactionDAO.getAllTransactions();
    }
    
    public List<Transaction> getActiveTransactions() {
        return transactionDAO.getActiveTransactions();
    }
    
    public List<Transaction> getOverdueTransactions() {
        return transactionDAO.getOverdueTransactions();
    }
    
    public List<Transaction> getTransactionsByStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        return transactionDAO.getTransactionsByStudent(studentId.trim());
    }
    
    // Helper methods
    private void validateBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Book title cannot be empty");
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            throw new IllegalArgumentException("Book author cannot be empty");
        }
        if (book.getTotalCopies() < 1) {
            throw new IllegalArgumentException("Total copies must be at least 1");
        }
        if (book.getAvailableCopies() < 0) {
            throw new IllegalArgumentException("Available copies cannot be negative");
        }
        if (book.getAvailableCopies() > book.getTotalCopies()) {
            throw new IllegalArgumentException("Available copies cannot exceed total copies");
        }
    }
    
    // Statistics methods
    public int getTotalBooks() {
        return getAllBooks().size();
    }
    
    public int getTotalBooksIssued() {
        return getActiveTransactions().size();
    }
    
    public int getTotalOverdueBooks() {
        return getOverdueTransactions().size();
    }
    
    public int getTotalAvailableBooks() {
        return getAllBooks().stream().mapToInt(Book::getAvailableCopies).sum();
    }
}
