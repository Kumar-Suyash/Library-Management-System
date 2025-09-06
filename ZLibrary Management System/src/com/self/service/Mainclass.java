package com.self.service;



import com.self.model.Admin;
import com.self.model.Book;
import com.self.model.Transaction;
import com.self.service.LibraryService;
import com.self.config.DatabaseConfig;

import java.util.List;
import java.util.Scanner;

public class Mainclass {
    public static void main(String[] args) {
        // 1) Verify DB connection
        System.out.println("Checking database connection...");
        if (!DatabaseConfig.testConnection()) {
            System.err.println("Failed to connect to database. Exiting.");
            return;
        }

        LibraryService service = new LibraryService();
        Scanner sc = new Scanner(System.in);

        // 2) Admin login
        System.out.println("=== ZLibrary Management System ===");
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();

        Admin admin;
        try {
            admin = service.authenticateAdmin(username, password);
        } catch (IllegalArgumentException e) {
            System.err.println("Input error: " + e.getMessage());
            sc.close();
            return;
        }
        if (admin == null) {
            System.err.println("Invalid credentials. Exiting.");
            sc.close();
            return;
        }
        System.out.println("Welcome, " + admin.getFullName() + "!\n");

        boolean running = true;
        while (running) {
            System.out.println("---- Main Menu ----");
            System.out.println("1. Add Book");
            System.out.println("2. List All Books");
            System.out.println("3. Search Books");
            System.out.println("4. Update Book");
            System.out.println("5. Delete Book");
            System.out.println("6. Issue Book");
            System.out.println("7. Return Book");
            System.out.println("8. View All Transactions");
            System.out.println("9. View Active Transactions");
            System.out.println("10. View Overdue Transactions");
            System.out.println("11. Statistics");
            System.out.println("12. Exit");
            System.out.print("Select option: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }
            System.out.println();

            try {
                switch (choice) {
                    case 1:
                        System.out.print("Title: ");
                        String title = sc.nextLine().trim();
                        System.out.print("Author: ");
                        String author = sc.nextLine().trim();
                        System.out.print("ISBN: ");
                        String isbn = sc.nextLine().trim();
                        System.out.print("Category: ");
                        String category = sc.nextLine().trim();
                        System.out.print("Total copies: ");
                        int total = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Publication year: ");
                        int year = Integer.parseInt(sc.nextLine().trim());

                        Book b = new Book(title, author, isbn, category, total, year);
                        if (service.addBook(b)) {
                            System.out.println("Book added (ID: " + b.getBookId() + ")");
                        } else {
                            System.out.println("Failed to add book.");
                        }
                        break;

                    case 2:
                        List<Book> all = service.getAllBooks();
                        all.forEach(System.out::println);
                        break;

                    case 3:
                        System.out.print("Search keyword: ");
                        String kw = sc.nextLine().trim();
                        List<Book> found = service.searchBooks(kw);
                        found.forEach(System.out::println);
                        break;

                    case 4:
                        System.out.print("Book ID to update: ");
                        int uid = Integer.parseInt(sc.nextLine().trim());
                        Book toUpdate = service.getBookById(uid);
                        if (toUpdate == null) {
                            System.out.println("No such book.");
                            break;
                        }
                        System.out.print("New title [" + toUpdate.getTitle() + "]: ");
                        String nt = sc.nextLine().trim();
                        if (!nt.isEmpty()) toUpdate.setTitle(nt);
                        System.out.print("New author [" + toUpdate.getAuthor() + "]: ");
                        String na = sc.nextLine().trim();
                        if (!na.isEmpty()) toUpdate.setAuthor(na);
                        // … you can prompt for other fields similarly …
                        if (service.updateBook(toUpdate)) {
                            System.out.println("Book updated.");
                        } else {
                            System.out.println("Update failed.");
                        }
                        break;

                    case 5:
                        System.out.print("Book ID to delete: ");
                        int did = Integer.parseInt(sc.nextLine().trim());
                        if (service.deleteBook(did)) {
                            System.out.println("Book deleted.");
                        } else {
                            System.out.println("Delete failed.");
                        }
                        break;

                    case 6:
                        System.out.print("Book ID to issue: ");
                        int ib = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Student Name: ");
                        String sname = sc.nextLine().trim();
                        System.out.print("Student ID: ");
                        String sid = sc.nextLine().trim();

                        if (service.issueBook(ib, sname, sid, admin.getAdminId())) {
                            System.out.println("Book issued successfully.");
                        } else {
                            System.out.println("Issue failed.");
                        }
                        break;

                    case 7:
                        System.out.print("Transaction ID to return: ");
                        int rt = Integer.parseInt(sc.nextLine().trim());
                        if (service.returnBook(rt)) {
                            System.out.println("Book returned successfully.");
                        } else {
                            System.out.println("Return failed.");
                        }
                        break;

                    case 8:
                        List<Transaction> allTx = service.getAllTransactions();
                        allTx.forEach(System.out::println);
                        break;

                    case 9:
                        List<Transaction> active = service.getActiveTransactions();
                        active.forEach(System.out::println);
                        break;

                    case 10:
                        List<Transaction> overdue = service.getOverdueTransactions();
                        overdue.forEach(t -> System.out.println(t + " (Due: " + t.getDueDate() + ")"));
                        break;

                    case 11:
                        System.out.println("Total Books: " + service.getTotalBooks());
                        System.out.println("Books Issued: " + service.getTotalBooksIssued());
                        System.out.println("Books Overdue: " + service.getTotalOverdueBooks());
                        System.out.println("Books Available: " + service.getTotalAvailableBooks());
                        break;

                    case 12:
                        running = false;
                        System.out.println("Goodbye!");
                        break;

                    default:
                        System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.err.println("Error: " + e.getMessage());
            }

            System.out.println();
        }

        sc.close();
        DatabaseConfig.closeConnection();
    }
}
