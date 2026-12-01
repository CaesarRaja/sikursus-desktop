package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.User;
import util.PasswordUtil;

public class UserDAO {

    public User authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT id_user, username, password_hash, role, aktif, "
                + "nama_lengkap, email, no_hp, foto_profil "
                + "FROM users WHERE username=? AND aktif=1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public User findById(int idUser) throws SQLException {
        String sql = "SELECT id_user, username, role, aktif, "
                + "nama_lengkap, email, no_hp, foto_profil "
                + "FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    public boolean isUsernameTaken(String username, int excludeIdUser) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username=? AND id_user<>?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, excludeIdUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean updateProfile(User user) throws SQLException {
        String sql = "UPDATE users SET username=?, role=?, nama_lengkap=?, email=?, no_hp=?, foto_profil=? "
                + "WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getRole());
            ps.setString(3, user.getNamaLengkap());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getNoHp());
            ps.setString(6, user.getFotoProfil());
            ps.setInt(7, user.getIdUser());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean changePassword(int idUser, char[] oldPassword, char[] newPassword) throws SQLException {
        String selectSql = "SELECT password_hash FROM users WHERE id_user=?";
        String updateSql = "UPDATE users SET password_hash=? WHERE id_user=?";

        try (Connection conn = Database.getConnection()) {
            String storedHash;
            try (PreparedStatement psSelect = conn.prepareStatement(selectSql)) {
                psSelect.setInt(1, idUser);
                try (ResultSet rs = psSelect.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                    storedHash = rs.getString("password_hash");
                }
            }

            if (!PasswordUtil.verify(oldPassword, storedHash)) {
                return false;
            }

            String newHash = PasswordUtil.hash(newPassword);
            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                psUpdate.setString(1, newHash);
                psUpdate.setInt(2, idUser);
                return psUpdate.executeUpdate() > 0;
            }
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id_user"),
                rs.getString("username"),
                rs.getString("role"),
                rs.getBoolean("aktif"),
                rs.getString("nama_lengkap"),
                rs.getString("email"),
                rs.getString("no_hp"),
                rs.getString("foto_profil")
        );
    }
}