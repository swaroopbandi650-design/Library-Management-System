package com.library;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    public void addMember(Member m) throws SQLException, LibraryException {
        validateMember(m.getName(), m.getEmail(), m.getPhone());
        String sql = "INSERT INTO members (name, email, phone) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getName().trim());
            ps.setString(2, m.getEmail().trim().toLowerCase());
            ps.setString(3, m.getPhone().trim());
            try {
                ps.executeUpdate();
            } catch (SQLIntegrityConstraintViolationException e) {
                throw new LibraryException("A member with this email already exists.");
            }
        }
    }

    public List<Member> getAllMembers() throws SQLException {
        List<Member> members = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM members ORDER BY id")) {
            while (rs.next()) {
                members.add(mapRow(rs));
            }
        }
        return members;
    }

    public List<Member> searchMembers(String keyword) throws SQLException {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members WHERE name LIKE ? OR email LIKE ? OR phone LIKE ? ORDER BY id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String like = "%" + keyword.trim() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(mapRow(rs));
                }
            }
        }
        return members;
    }

    public Member getById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public boolean exists(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Deletes a member only if they have no active (unreturned) issues.
     *
     * @throws LibraryException if the member has unreturned books
     */
    public boolean deleteMember(int id) throws SQLException, LibraryException {
        try (Connection con = DBConnection.getConnection()) {
            // Check for active issues first
            try (PreparedStatement check = con.prepareStatement(
                    "SELECT COUNT(*) FROM issues WHERE member_id = ? AND return_date IS NULL")) {
                check.setInt(1, id);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new LibraryException(
                                "Cannot delete: this member has unreturned books.");
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM members WHERE id = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private Member mapRow(ResultSet rs) throws SQLException {
        return new Member(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"));
    }

    /** Basic input validation before hitting the database. */
    private void validateMember(String name, String email, String phone) throws LibraryException {
        if (name == null || name.trim().isEmpty())
            throw new LibraryException("Member name cannot be empty.");
        if (email == null || !email.trim().matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$"))
            throw new LibraryException("Invalid email address: " + email);
        if (phone == null || phone.trim().isEmpty())
            throw new LibraryException("Phone number cannot be empty.");
        if (!phone.trim().matches("^[+\\d][\\d\\s\\-]{6,14}$"))
            throw new LibraryException("Invalid phone number (6-15 digits): " + phone);
    }
}
