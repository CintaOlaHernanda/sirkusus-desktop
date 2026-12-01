package dao;

import Model.User;
import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import util.PasswordUtil;

public class UserDAO {

    public User authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT id_user, username, password_hash, role, aktif, nama_lengkap, email, no_hp, foto_profil " +
                     "FROM users WHERE username = ? LIMIT 1";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    boolean aktif = rs.getInt("aktif") == 1;
                    if (!aktif) {
                        return null;
                    }

                    String storedHash = rs.getString("password_hash");
                    String inputPassword = (password != null) ? new String(password) : "";

                    if (PasswordUtil.verifyPassword(inputPassword, storedHash)) {
                        User u = new User();
                        u.setId(rs.getInt("id_user"));
                        u.setUsername(rs.getString("username"));
                        u.setPassword(storedHash);
                        u.setRole(rs.getString("role"));
                        u.setStatusAkun(aktif ? "AKTIF" : "NONAKTIF");
                        u.setNamaLengkap(rs.getString("nama_lengkap"));
                        u.setEmail(rs.getString("email"));
                        u.setNoHp(rs.getString("no_hp"));
                        u.setFotoProfil(rs.getString("foto_profil"));
                        return u;
                    }
                }
            }
        }
        return null;
    }

    public User getProfilByUsername(String username) throws SQLException {
        String sql = "SELECT id_user, username, password_hash, role, aktif, nama_lengkap, email, no_hp, foto_profil " +
                     "FROM users WHERE username = ? LIMIT 1";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    boolean aktif = rs.getInt("aktif") == 1;
                    User u = new User();
                    u.setId(rs.getInt("id_user"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password_hash"));
                    u.setRole(rs.getString("role"));
                    u.setStatusAkun(aktif ? "AKTIF" : "NONAKTIF");
                    u.setNamaLengkap(rs.getString("nama_lengkap"));
                    u.setEmail(rs.getString("email"));
                    u.setNoHp(rs.getString("no_hp"));
                    u.setFotoProfil(rs.getString("foto_profil"));
                    return u;
                }
            }
        }
        return null;
    }

    public boolean updateProfil(User user) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap = ?, email = ?, no_hp = ?, foto_profil = ? " +
                     "WHERE username = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getNamaLengkap());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getNoHp());
            ps.setString(4, user.getFotoProfil());
            ps.setString(5, user.getUsername());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(String username, String passwordHashBaru) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE username = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHashBaru);
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        }
    }
}