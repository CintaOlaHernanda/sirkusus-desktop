package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;
import model.PendaftaranItem;

/** Seluruh akses database untuk modul Kehadiran. */
public class KehadiranDAO {

    private static final String SELECT_JOIN =
            "SELECT k.id_kehadiran, k.id_pendaftaran, k.pertemuan, k.tanggal, k.status, k.keterangan, "
          + "       ps.nim, ps.nama AS nama_peserta, kls.nama_kelas "
          + "FROM kehadiran k "
          + "INNER JOIN pendaftaran p ON k.id_pendaftaran = p.id_pendaftaran "
          + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
          + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas ";

    private Connection open() throws SQLException {
        Connection conn = Database.getConnection();
        if (conn == null) {
            throw new SQLException("Tidak dapat terhubung ke database.");
        }
        return conn;
    }

    /** Daftar pendaftaran (peserta + kelas) untuk pilihan combo box. */
    public List<PendaftaranItem> getPendaftaranItems() throws SQLException {
        List<PendaftaranItem> list = new ArrayList<>();
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama, kls.nama_kelas "
                   + "FROM pendaftaran p "
                   + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                   + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                   + "ORDER BY ps.nama, kls.nama_kelas";
        try (Connection conn = open();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new PendaftaranItem(
                        rs.getInt("id_pendaftaran"),
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("nama_kelas")));
            }
        }
        return list;
    }

    public List<Kehadiran> getAll() throws SQLException {
        return query(SELECT_JOIN + "ORDER BY k.tanggal DESC, k.id_kehadiran DESC", null);
    }

    /** Cari berdasarkan NIM, nama peserta, kelas, atau status. */
    public List<Kehadiran> search(String keyword) throws SQLException {
        String sql = SELECT_JOIN
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR kls.nama_kelas LIKE ? OR k.status LIKE ? "
                + "ORDER BY k.tanggal DESC, k.id_kehadiran DESC";
        return query(sql, "%" + keyword + "%");
    }

    private List<Kehadiran> query(String sql, String likeParam) throws SQLException {
        List<Kehadiran> list = new ArrayList<>();
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (likeParam != null) {
                for (int i = 1; i <= 4; i++) {
                    ps.setString(i, likeParam);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Kehadiran k = new Kehadiran();
                    k.setIdKehadiran(rs.getInt("id_kehadiran"));
                    k.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                    k.setPertemuan(rs.getInt("pertemuan"));
                    k.setTanggal(rs.getDate("tanggal"));
                    k.setStatus(rs.getString("status"));
                    k.setKeterangan(rs.getString("keterangan"));
                    k.setNim(rs.getString("nim"));
                    k.setNamaPeserta(rs.getString("nama_peserta"));
                    k.setNamaKelas(rs.getString("nama_kelas"));
                    list.add(k);
                }
            }
        }
        return list;
    }

    /**
     * Apakah peserta (pendaftaran) sudah punya catatan di pertemuan ini?
     * @param excludeId id_kehadiran yang diabaikan (untuk proses ubah), 0 jika tidak ada.
     */
    public boolean isDuplicate(int idPendaftaran, int pertemuan, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM kehadiran WHERE id_pendaftaran = ? AND pertemuan = ? AND id_kehadiran <> ? LIMIT 1";
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setInt(2, pertemuan);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Kehadiran k) throws SQLException {
        String sql = "INSERT INTO kehadiran (id_pendaftaran, pertemuan, tanggal, status, keterangan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Kehadiran k) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, tanggal=?, status=?, keterangan=? WHERE id_kehadiran=?";
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            ps.setInt(6, k.getIdKehadiran());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idKehadiran) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran = ?";
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKehadiran);
            return ps.executeUpdate() > 0;
        }
    }
}
