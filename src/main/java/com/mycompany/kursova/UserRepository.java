package com.mycompany.kursova;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public class UserRepository {
    private final Connection conn;

    public UserRepository(Connect db) {
        conn = db.getConnection();
    }

    public User login(String userName, char[] password) throws SQLException {
        String sql = """
            SELECT UserID, Username, Status
            FROM Users
            WHERE Username = ? AND Password = ?
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userName);
            stmt.setString(2, new String(password));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("UserID"),
                        rs.getString("Username"),
                        rs.getString("Status")
                    );
                }
            }
        } finally {
            Arrays.fill(password, '\0');
        }
        return null;
    }
}
