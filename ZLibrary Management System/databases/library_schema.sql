-- Create database
CREATE DATABASE library_management;
USE library_management;

-- Admin table
CREATE TABLE admin (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Books table
CREATE TABLE books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(20) UNIQUE,
    category VARCHAR(50),
    total_copies INT DEFAULT 1,
    available_copies INT DEFAULT 1,
    publication_year INT,
    added_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Transactions table
CREATE TABLE transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT,
    student_name VARCHAR(100) NOT NULL,
    student_id VARCHAR(20) NOT NULL,
    issue_date DATE NOT NULL,
    return_date DATE,
    due_date DATE NOT NULL,
    status ENUM('ISSUED', 'RETURNED', 'OVERDUE') DEFAULT 'ISSUED',
    admin_id INT,
    FOREIGN KEY (book_id) REFERENCES books(book_id),
    FOREIGN KEY (admin_id) REFERENCES admin(admin_id)
);

-- Insert default admin
INSERT INTO admin (username, password, full_name, email) 
VALUES ('admin', 'admin123', 'System Administrator', 'admin@library.com');

-- Insert sample books
INSERT INTO books (title, author, isbn, category, total_copies, available_copies, publication_year) VALUES
('Java: The Complete Reference', 'Herbert Schildt', '978-1259589331', 'Programming', 5, 5, 2020),
('Clean Code', 'Robert C. Martin', '978-0132350884', 'Programming', 3, 3, 2008),
('Database System Concepts', 'Abraham Silberschatz', '978-0078022159', 'Database', 4, 4, 2019),
('Data Structures and Algorithms', 'Michael T. Goodrich', '978-1118771334', 'Computer Science', 6, 6, 2014);