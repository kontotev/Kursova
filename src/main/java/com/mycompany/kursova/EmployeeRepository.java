package com.mycompany.kursova;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeRepository {
    private final Connection conn;

    public EmployeeRepository(Connect db) {
        conn = db.getConnection();
    }

    public List<Employee> loadAll() throws SQLException {
        String sql = """
            SELECT e.EmployeeID, e.FirstName, e.LastName, e.Email,
                   e.HireDate, e.EmployeeRoles_RoleID, r.RoleName
            FROM Employees e
            LEFT JOIN EmployeeRoles r ON e.EmployeeRoles_RoleID = r.RoleID
            ORDER BY e.LastName ASC, e.FirstName ASC
        """;
        List<Employee> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(readEmployee(rs));
            }
        }
        return result;
    }

    private Employee readEmployee(ResultSet rs) throws SQLException {
        return new Employee(
            rs.getInt("EmployeeID"),
            rs.getString("FirstName"),
            rs.getString("LastName"),
            rs.getString("Email"),
            rs.getString("HireDate"),
            rs.getInt("EmployeeRoles_RoleID"),
            rs.getString("RoleName")
        );
    }

    public int update(Employee e) throws SQLException {
        String sql = """
            UPDATE Employees
            SET FirstName = ?, LastName = ?, Email = ?, HireDate = ?
            WHERE EmployeeID = ?
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, e.getFirstName());
            stmt.setString(2, e.getLastName());
            stmt.setString(3, e.getEmail());
            stmt.setString(4, e.getHireDate());
            stmt.setInt(5, e.getEmployeeID());
            return stmt.executeUpdate();
        }
    }

    public int countOrders(int employeeID) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Orders WHERE Employees_EmployeeID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, employeeID);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
