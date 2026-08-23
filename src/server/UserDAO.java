package server;

import shared.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private User createUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setDepartment(rs.getString("department"));
        return user;
    }

    // LOGIN
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return createUser(rs);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // GET ALL USERS
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY user_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(createUser(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }


    // GET DOCTORS
    public List<User> getDoctors() {
        List<User> doctors = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'Doctor' ORDER BY full_name";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                doctors.add(createUser(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return doctors;
    }

    // ADD USER
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (username, password, full_name, role, department) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole());

            if (user.getDepartment() == null || user.getDepartment().trim().isEmpty()) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, user.getDepartment());
            }

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE USER
    public boolean updateUser(User user) {
        boolean updatePassword = user.getPassword() != null && !user.getPassword().trim().isEmpty();

        String sql = updatePassword
                ? "UPDATE users SET username = ?, password = ?, full_name = ?, role = ?, department = ? WHERE user_id = ?"
                : "UPDATE users SET username = ?, full_name = ?, role = ?, department = ? WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int paramIndex = 1;
            ps.setString(paramIndex++, user.getUsername());

            if (updatePassword) {
                ps.setString(paramIndex++, user.getPassword());
            }

            ps.setString(paramIndex++, user.getFullName());
            ps.setString(paramIndex++, user.getRole());

            if (user.getDepartment() == null || user.getDepartment().trim().isEmpty()) {
                ps.setNull(paramIndex++, Types.VARCHAR);
            } else {
                ps.setString(paramIndex++, user.getDepartment());
            }

            ps.setInt(paramIndex, user.getUserId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE USER
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}