package hospitalms.dao;

import hospitalms.config.DBConnection;
import hospitalms.model.User;
import hospitalms.service.TelegramService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public boolean addUser(User u) {
        String sql = "INSERT INTO tbuser(username,password,fullname,role,email) VALUES(?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getFullname());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getEmail());
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                        "👤 New User Added\n" +
                        "Username: " + u.getUsername() +
                        "\nFull Name: " + u.getFullname() +
                        "\nRole: " + u.getRole() +
                        "\nEmail: " + u.getEmail()
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM tbuser";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("fullname"),
                        rs.getString("role"),
                        rs.getString("email")
                ));
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return list;
    }
    public boolean updateUser(User u) {
        String sql = "UPDATE tbuser SET username=?,password=?,fullname=?,role=?,email=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getFullname());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getEmail());
            ps.setInt(6, u.getId());
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                        "✏️ User Updated\n" +
                        "ID: " + u.getId() +
                        "\nUsername: " + u.getUsername() +
                        "\nFull Name: " + u.getFullname() +
                        "\nRole: " + u.getRole() +
                        "\nEmail: " + u.getEmail()
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    public boolean deleteUser(int id) {
        String sql = "DELETE FROM tbuser WHERE id=?";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            int row = ps.executeUpdate();
            if (row > 0) {
                TelegramService.sendMessageAsync(
                        "🗑 User Deleted\n" +
                        "ID: " + id
                );
                return true;
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    public boolean login(String username, String password) {
        String sql = "SELECT * FROM tbuser WHERE username=? AND password=?";
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}
