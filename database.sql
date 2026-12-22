-- =============================================================================
-- Library Management System — Database Schema
-- MySQL 5.7+ / 8.x
-- Run: mysql -u root -p < database.sql
-- =============================================================================

CREATE DATABASE IF NOT EXISTS library_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_db;

-- -----------------------------------------------------------------------------
-- Books
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS books (
    id        INT          AUTO_INCREMENT PRIMARY KEY,
    title     VARCHAR(150) NOT NULL,
    author    VARCHAR(100) NOT NULL,
    quantity  INT          NOT NULL DEFAULT 1 CHECK (quantity  >= 0),
    available INT          NOT NULL DEFAULT 1 CHECK (available >= 0),

    -- available must never exceed total quantity
    CONSTRAINT chk_available CHECK (available <= quantity),

    -- fast look-up for title/author searches
    INDEX idx_books_title  (title),
    INDEX idx_books_author (author)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Members
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS members (
    id    INT          AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(15)  NOT NULL,

    UNIQUE KEY uq_members_email (email),
    INDEX  idx_members_name    (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Issues
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS issues (
    id          INT           AUTO_INCREMENT PRIMARY KEY,
    book_id     INT           NOT NULL,
    member_id   INT           NOT NULL,
    issue_date  DATE          NOT NULL,
    due_date    DATE          NOT NULL,
    return_date DATE          NULL DEFAULT NULL,
    fine        DECIMAL(8,2)  NOT NULL DEFAULT 0.00,

    CONSTRAINT fk_issues_book   FOREIGN KEY (book_id)   REFERENCES books(id)   ON DELETE CASCADE,
    CONSTRAINT fk_issues_member FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE,

    -- speed up active-issues and overdue queries
    INDEX idx_issues_book_id    (book_id),
    INDEX idx_issues_member_id  (member_id),
    INDEX idx_issues_return_date (return_date),
    INDEX idx_issues_due_date    (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
