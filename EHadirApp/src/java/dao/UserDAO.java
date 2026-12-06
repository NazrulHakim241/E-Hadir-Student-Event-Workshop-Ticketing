package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.User;
import util.DBConnection;

public class UserDAO {

    // Semak sama ada email sudah wujud dalam jadual USERS
    public boolean isEmailExists(String email) throws SQLException {
        String sql = "SELECT USER_ID FROM USERS WHERE LOWER(EMAIL) = LOWER(?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Daftar pengguna baharu (lalai peranan STUDENT jika tidak dinyatakan)
    public boolean registerUser(User user) throws SQLException {
        String sql = "INSERT INTO USERS (FULL_NAME, STUDENT_ID, EMAIL, PASSWORD_HASH, ROLE) "
                   + "VALUES (?, ?, ?, ?, ?)";

        String role = (user.getRole() == null || user.getRole().trim().isEmpty())
                ? "STUDENT"
                : user.getRole().trim().toUpperCase();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName().trim());
            ps.setString(2, user.getStudentId() == null ? null : user.getStudentId().trim());
            ps.setString(3, user.getEmail().trim());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, role);

            return ps.executeUpdate() > 0;
        }
    }

    // Sahkan log masuk berdasarkan email dan password_hash
    public User authenticate(String email, String passwordHash) throws SQLException {
        String sql = "SELECT USER_ID, FULL_NAME, STUDENT_ID, EMAIL, PASSWORD_HASH, ROLE, CREATED_AT "
                   + "FROM USERS WHERE LOWER(EMAIL) = LOWER(?) AND PASSWORD_HASH = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            ps.setString(2, passwordHash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("USER_ID"));
                    user.setFullName(rs.getString("FULL_NAME"));
                    user.setStudentId(rs.getString("STUDENT_ID"));
                    user.setEmail(rs.getString("EMAIL"));
                    user.setPasswordHash(rs.getString("PASSWORD_HASH"));
                    user.setRole(rs.getString("ROLE"));
                    user.setCreatedAt(rs.getTimestamp("CREATED_AT"));
                    return user;
                }
            }
        }
        return null;
    }
}