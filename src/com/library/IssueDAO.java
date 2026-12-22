package com.library;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Handles issuing / returning books and fine calculation. */
public class IssueDAO {

    public static final int    LOAN_DAYS     = 14;
    public static final double FINE_PER_DAY  = 2.0;

    // -------------------------------------------------------------------------
    // Issue a book
    // -------------------------------------------------------------------------

    public void issueBook(int bookId, int memberId) throws SQLException, LibraryException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Lock the row and read available count
                int available;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT available FROM books WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, bookId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new LibraryException("Book not found.");
                        available = rs.getInt("available");
                    }
                }
                if (available <= 0)
                    throw new LibraryException("No copies of this book are currently available.");

                // Prevent a member from issuing the same book twice without returning it
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT COUNT(*) FROM issues "
                        + "WHERE book_id = ? AND member_id = ? AND return_date IS NULL")) {
                    ps.setInt(1, bookId);
                    ps.setInt(2, memberId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0)
                            throw new LibraryException(
                                    "This member already has an unreturned copy of this book.");
                    }
                }

                LocalDate today = LocalDate.now();
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO issues (book_id, member_id, issue_date, due_date) "
                        + "VALUES (?, ?, ?, ?)")) {
                    ps.setInt(1, bookId);
                    ps.setInt(2, memberId);
                    ps.setDate(3, Date.valueOf(today));
                    ps.setDate(4, Date.valueOf(today.plusDays(LOAN_DAYS)));
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE books SET available = available - 1 WHERE id = ?")) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException | LibraryException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // -------------------------------------------------------------------------
    // Return a book
    // -------------------------------------------------------------------------

    /** Returns the fine charged (0.0 if returned on time). */
    public double returnBook(int issueId) throws SQLException, LibraryException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int bookId;
                LocalDate dueDate;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT book_id, due_date, return_date FROM issues WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, issueId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new LibraryException("Issue record not found.");
                        if (rs.getDate("return_date") != null)
                            throw new LibraryException("This book was already returned.");
                        bookId  = rs.getInt("book_id");
                        dueDate = rs.getDate("due_date").toLocalDate();
                    }
                }

                LocalDate today    = LocalDate.now();
                long      lateDays = Math.max(0, ChronoUnit.DAYS.between(dueDate, today));
                double    fine     = lateDays * FINE_PER_DAY;

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE issues SET return_date = ?, fine = ? WHERE id = ?")) {
                    ps.setDate(1, Date.valueOf(today));
                    ps.setDouble(2, fine);
                    ps.setInt(3, issueId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE books SET available = available + 1 WHERE id = ?")) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }
                con.commit();
                return fine;
            } catch (SQLException | LibraryException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // -------------------------------------------------------------------------
    // Queries
    // -------------------------------------------------------------------------

    /** All currently-active (unreturned) issues. */
    public List<String> getActiveIssues() throws SQLException {
        String sql = "SELECT i.id, b.title, m.name, i.issue_date, i.due_date "
                + "FROM issues i "
                + "JOIN books   b ON i.book_id   = b.id "
                + "JOIN members m ON i.member_id = m.id "
                + "WHERE i.return_date IS NULL "
                + "ORDER BY i.due_date";
        return formatIssueRows(sql, null);
    }

    /** All issues (active and returned) for a specific member. */
    public List<String> getIssuesByMember(int memberId) throws SQLException {
        String sql = "SELECT i.id, b.title, m.name, i.issue_date, i.due_date, "
                + "       i.return_date, i.fine "
                + "FROM issues i "
                + "JOIN books   b ON i.book_id   = b.id "
                + "JOIN members m ON i.member_id = m.id "
                + "WHERE i.member_id = ? "
                + "ORDER BY i.issue_date DESC";
        List<String> rows = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getDate("return_date") == null
                            ? "Active  "
                            : "Returned";
                    String fineStr = rs.getDouble("fine") > 0
                            ? String.format("  Fine: Rs.%.2f", rs.getDouble("fine"))
                            : "";
                    rows.add(String.format(
                            "Issue #%-4d %-30s Issued: %s  Due: %s  [%s]%s",
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getDate("issue_date"),
                            rs.getDate("due_date"),
                            status,
                            fineStr));
                }
            }
        }
        return rows;
    }

    /** All active issues whose due date is in the past (overdue). */
    public List<String> getOverdueIssues() throws SQLException {
        String sql = "SELECT i.id, b.title, m.name, m.phone, i.issue_date, i.due_date, "
                + "       DATEDIFF(CURDATE(), i.due_date) AS days_late "
                + "FROM issues i "
                + "JOIN books   b ON i.book_id   = b.id "
                + "JOIN members m ON i.member_id = m.id "
                + "WHERE i.return_date IS NULL AND i.due_date < CURDATE() "
                + "ORDER BY days_late DESC";
        List<String> rows = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement  st  = con.createStatement();
             ResultSet  rs  = st.executeQuery(sql)) {
            while (rs.next()) {
                int daysLate = rs.getInt("days_late");
                double fine  = daysLate * FINE_PER_DAY;
                rows.add(String.format(
                        "Issue #%-4d %-30s Member: %-20s Ph: %-15s Due: %s  "
                        + "Overdue: %d day(s)  Accrued fine: Rs.%.2f",
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getDate("due_date"),
                        daysLate,
                        fine));
            }
        }
        return rows;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private List<String> formatIssueRows(String sql, Integer param) throws SQLException {
        List<String> rows = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(String.format(
                            "Issue #%-4d %-30s Member: %-20s Issued: %s  Due: %s",
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("name"),
                            rs.getDate("issue_date"),
                            rs.getDate("due_date")));
                }
            }
        }
        return rows;
    }
}
