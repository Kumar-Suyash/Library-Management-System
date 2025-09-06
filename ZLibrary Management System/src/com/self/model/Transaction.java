package com.self.model;

import java.time.LocalDate;

public class Transaction {
    private int transactionId;
    private int bookId;
    private String studentName;
    private String studentId;
    private LocalDate issueDate;
    private LocalDate returnDate;
    private LocalDate dueDate;
    private TransactionStatus status;
    private int adminId;
    
    // Book details for display
    private String bookTitle;
    private String bookAuthor;
    
    public enum TransactionStatus {
        ISSUED, RETURNED, OVERDUE
    }
    
    // Constructors
    public Transaction() {}
    
    public Transaction(int bookId, String studentName, String studentId, 
                      LocalDate issueDate, LocalDate dueDate, int adminId) {
        this.bookId = bookId;
        this.studentName = studentName;
        this.studentId = studentId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.adminId = adminId;
        this.status = TransactionStatus.ISSUED;
    }
    
    // Getters and Setters
    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }
    
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    
    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }
    
    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }
    
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    
    public String getBookAuthor() { return bookAuthor; }
    public void setBookAuthor(String bookAuthor) { this.bookAuthor = bookAuthor; }
    
    public boolean isOverdue() {
        return status == TransactionStatus.ISSUED && LocalDate.now().isAfter(dueDate);
    }
    
    @Override
    public String toString() {
        return String.format("Transaction{id=%d, student='%s', book='%s', status=%s}", 
                           transactionId, studentName, bookTitle, status);
    }
}
