package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;

public class KehadiranDAO {

    // Mengambil daftar pendaftaran peserta untuk mengisi JComboBox
    public List<Kehadiran> getDaftarPendaftaran() throws SQLException {
        List<Kehadiran> list = new ArrayList<>();
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama AS nama_peserta, "
                   + "kls.nama_kelas, krs.nama_kursus "
                   + "FROM pendaftaran p "
                   + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                   + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                   + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                   + "ORDER BY p.id_pendaftaran ASC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Kehadiran item = new Kehadiran();
                item.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                item.setNim(rs.getString("nim"));
                item.setNamaPeserta(rs.getString("nama_peserta"));
                item.setNamaKelas(rs.getString("nama_kelas"));
                item.setNamaKursus(rs.getString("nama_kursus"));
                list.add(item);
            }
        }
        return list;
    }

    // Mengambil semua data kehadiran lengkap dengan informasi peserta & kelas
    public List<Kehadiran> getAll() throws SQLException {
        List<Kehadiran> list = new ArrayList<>();
        String sql = "SELECT kh.id_kehadiran, kh.id_pendaftaran, kh.pertemuan, "
                   + "kh.tanggal, kh.status, kh.keterangan, "
                   + "ps.nim, ps.nama AS nama_peserta, kls.nama_kelas, krs.nama_kursus "
                   + "FROM kehadiran kh "
                   + "INNER JOIN pendaftaran p ON kh.id_pendaftaran = p.id_pendaftaran "
                   + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                   + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                   + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                   + "ORDER BY kh.id_kehadiran DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Kehadiran kh = new Kehadiran();
                kh.setIdKehadiran(rs.getInt("id_kehadiran"));
                kh.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                kh.setPertemuan(rs.getInt("pertemuan"));
                kh.setTanggal(rs.getDate("tanggal"));
                kh.setStatus(rs.getString("status"));
                kh.setKeterangan(rs.getString("keterangan"));
                kh.setNim(rs.getString("nim"));
                kh.setNamaPeserta(rs.getString("nama_peserta"));
                kh.setNamaKelas(rs.getString("nama_kelas"));
                kh.setNamaKursus(rs.getString("nama_kursus"));
                list.add(kh);
            }
        }
        return list;
    }

    // Simpan data kehadiran baru
    public boolean insert(Kehadiran kh) throws SQLException {
        String sql = "INSERT INTO kehadiran (id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, kh.getIdPendaftaran());
            ps.setInt(2, kh.getPertemuan());
            ps.setDate(3, kh.getTanggal());
            ps.setString(4, kh.getStatus());
            ps.setString(5, kh.getKeterangan());

            return ps.executeUpdate() > 0;
        }
    }

    // Ubah data kehadiran terpilih
    public boolean update(Kehadiran kh) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran = ?, pertemuan = ?, "
                   + "tanggal = ?, status = ?, keterangan = ? "
                   + "WHERE id_kehadiran = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, kh.getIdPendaftaran());
            ps.setInt(2, kh.getPertemuan());
            ps.setDate(3, kh.getTanggal());
            ps.setString(4, kh.getStatus());
            ps.setString(5, kh.getKeterangan());
            ps.setInt(6, kh.getIdKehadiran());

            return ps.executeUpdate() > 0;
        }
    }

    // Hapus data kehadiran berdasarkan ID
    public boolean delete(int idKehadiran) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idKehadiran);
            return ps.executeUpdate() > 0;
        }
    }
}