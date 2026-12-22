package com.library;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public void addBook(Book b) throws SQLException {
        String sql = "INSERT INTO books (title, author, quantity, available) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setInt(3, b.getQuantity());
            ps.setInt(4, b.getAvailable());
            ps.executeUpdate();
        }
    }

    public List<Book> getAllBooks() throws SQLException {
        return query("SELECT * FROM books ORDER BY id", null);
    }

    public List<Book> searchBooks(String keyword) throws SQLException {
        return query("SELECT * FROM books WHERE title LIKE ? OR author LIKE ? ORDER BY id", keyword);
    }

    private List<Book> query(String sql, String keyword) throws SQLException {
        List<Book> books = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (keyword != null) {
                ps.setString(1, "%" + keyword + "%");
                ps.setString(2, "%" + keyword + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(new Book(rs.getInt("id"), rs.getString("title"),
                            rs.getString("author"), rs.getInt("quantity"), rs.getInt("available")));
                }
            }
        }
        return books;
    }

    public Book getById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM books WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Book(rs.getInt("id"), rs.getString("title"),
                            rs.getString("author"), rs.getInt("quantity"), rs.getInt("available"));
                }
            }
        }
        return null;
    }

    /**
     * Updates a book's details.
     * Adjusts 'available' by the difference in quantity but never lets it go below 0
     * (i.e. you cannot reduce total quantity below the number of currently-issued copies).
     *
     * @throws LibraryException if the new quantity would make available copies negative
     */
    public boolean updateBook(int id, String title, String author, int quantity)
            throws SQLException, LibraryException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Read current values inside a transaction
                int currentQty, currentAvail;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT quantity, available FROM books WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        currentQty   = rs.getInt("quantity");
                        currentAvail = rs.getInt("available");
                    }
                }

                int issuedCount = currentQty - currentAvail;          // copies currently out
                int newAvailable = quantity - issuedCount;

                if (newAvailable < 0) {
                    con.rollback();
                    throw new LibraryException(
                            "Cannot reduce quantity to " + quantity
                            + ": " + issuedCount + " copy/copies are currently issued.");
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE books SET title = ?, author = ?, quantity = ?, available = ? WHERE id = ?")) {
                    ps.setString(1, title);
                    ps.setString(2, author);
                    ps.setInt(3, quantity);
                    ps.setInt(4, newAvailable);
                    ps.setInt(5, id);
                    int rows = ps.executeUpdate();
                    con.commit();
                    return rows > 0;
                }
            } catch (SQLException | LibraryException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean deleteBook(int id) throws SQLException, LibraryException {
        // Guard: refuse to delete a book that has unreturned issues
        try (Connection con = DBConnection.getConnection();
             PreparedStatement check = con.prepareStatement(
                     "SELECT COUNT(*) FROM issues WHERE book_id = ? AND return_date IS NULL")) {
            check.setInt(1, id);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new LibraryException(
                            "Cannot delete: this book has active (unreturned) issues.");
                }
            }
        }
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM books WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
