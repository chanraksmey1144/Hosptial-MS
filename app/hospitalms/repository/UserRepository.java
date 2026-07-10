package hospitalms.repository;

import hospitalms.config.DBConnection;
import hospitalms.model.User;
import hospitalms.security.PasswordEncoder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    public boolean save(User user) {
        String sql = "INSERT INTO tbuser(username, password, fullname, role, email) VALUES(?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullname());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getEmail());
            return RepositoryUtil.executeInsert(ps, user::setId);
        } catch (Exception e) {
            System.out.println("UserRepository.save error: " + e.getMessage());
            return false;
        }
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM tbuser WHERE username=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            System.out.println("UserRepository.existsByUsername error: " + e.getMessage());
            return false;
        }
    }

    public User findByCredentials(String username, String password) {
        User user = findByUsername(username);
        if (user != null && PasswordEncoder.matches(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    public User findByUsername(String username) {
        String sql = "SELECT * FROM tbuser WHERE username=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("fullname"),
                            rs.getString("role"),
                            rs.getString("email")
                    );
                }
            }
        } catch (Exception e) {
            System.out.println("UserRepository.findByUsername error: " + e.getMessage());
        }
        return null;
    }

    public List<User> findAll() {
        List<User> result = new ArrayList<>();
        String sql = "SELECT * FROM tbuser";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("fullname"),
                        rs.getString("role"),
                        rs.getString("email")
                ));
            }
        } catch (Exception e) {
            System.out.println("UserRepository.findAll error: " + e.getMessage());
        }
        return result;
    }

    public boolean update(User user) {
        String sql = "UPDATE tbuser SET username=?, password=?, fullname=?, role=?, email=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullname());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getEmail());
            ps.setInt(6, user.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("UserRepository.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tbuser WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("UserRepository.delete error: " + e.getMessage());
            return false;
        }
    }
}
