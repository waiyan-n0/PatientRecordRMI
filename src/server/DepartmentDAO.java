package server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {

    public List<String> getAllDepartments() {
        List<String> departments = new ArrayList<>();
        String sql = "SELECT name FROM departments ORDER BY name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                departments.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            System.err.println("SQL Error in getAllDepartments: " + e.getMessage());
            e.printStackTrace();
        }
        return departments;
    }

    public boolean addDepartment(String departmentName) {
        String sql = "INSERT INTO departments (name) VALUES (?) ON DUPLICATE KEY UPDATE name = name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, departmentName.trim());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error in addDepartment: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}