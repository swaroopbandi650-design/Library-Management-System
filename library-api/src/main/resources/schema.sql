-- =============================================================================
-- Library Management System — Migration Script
-- Run against existing library_db
-- mysql -u root -p library_db < schema.sql
-- =============================================================================

USE library_db;

-- -----------------------------------------------------------------------------
-- 1. books — add constraints (ignore if already exist)
-- -----------------------------------------------------------------------------
ALTER TABLE books
    MODIFY COLUMN quantity  INT NOT NULL DEFAULT 1,
    MODIFY COLUMN available INT NOT NULL DEFAULT 1;

-- Add indexes (drop first to avoid duplicate errors)
DROP INDEX IF EXISTS idx_books_title  ON books;
DROP INDEX IF EXISTS idx_books_author ON books;
CREATE INDEX idx_books_title  ON books (title);
CREATE INDEX idx_books_author ON books (author);

-- -----------------------------------------------------------------------------
-- 2. members — add index
-- -----------------------------------------------------------------------------
DROP INDEX IF EXISTS idx_members_name ON members;
CREATE INDEX idx_members_name ON members (name);

-- -----------------------------------------------------------------------------
-- 3. issues — fix FK on book_id to ON DELETE RESTRICT, add indexes
-- -----------------------------------------------------------------------------

-- Drop old FK if exists (ignore error if it doesn't)
ALTER TABLE issues DROP FOREIGN KEY IF EXISTS fk_issues_book;

ALTER TABLE issues
    ADD CONSTRAINT fk_issues_book
        FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE RESTRICT;

DROP INDEX IF EXISTS idx_issues_return_date ON issues;
DROP INDEX IF EXISTS idx_issues_member_id   ON issues;
DROP INDEX IF EXISTS idx_issues_due_date    ON issues;

CREATE INDEX idx_issues_return_date ON issues (return_date);
CREATE INDEX idx_issues_member_id   ON issues (member_id);
CREATE INDEX idx_issues_due_date    ON issues (due_date);

-- -----------------------------------------------------------------------------
-- 4. users — new table for JWT authentication
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id            INT          AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(60)  NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'LIBRARIAN',
    UNIQUE KEY uq_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
