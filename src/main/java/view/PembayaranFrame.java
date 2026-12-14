package view;

import config.Database;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import report.ReportService;

public class PembayaranFrame extends javax.swing.JFrame {

    private DefaultTableModel tableModel;
    private final Map<String, Integer> pendaftarMap = new HashMap<>();
    private final Map<Integer, String> idToLabelMap = new HashMap<>();
    private int selectedIdPembayaran = -1;

    public PembayaranFrame() {
        initComponents();
        setLocationRelativeTo(null);
        initTable();
        loadComboPendaftar();
        resetForm();
        loadDataPembayaran();
    }

    private void initTable() {
        String[] kolom = {
            "ID Bayar", "Tanggal Bayar", "NIM", "Nama Peserta",
            "Kelas", "Kursus", "Nominal", "Metode", "Status"
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0:
                        return Integer.class;
                    case 1:
                        return Date.class;
                    case 6:
                        return BigDecimal.class;
                    default:
                        return String.class;
                }
            }
        };
        tblPembayaran.setModel(tableModel);
        tblPembayaran.setAutoCreateRowSorter(true);
    }

    private void loadComboPendaftar() {
        cbPendaftar.removeAllItems();
        pendaftarMap.clear();
        idToLabelMap.clear();

        String sql = "SELECT p.id_pendaftaran, ps.nama AS nama_peserta, kls.nama_kelas "
                   + "FROM pendaftaran p "
                   + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                   + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                   + "ORDER BY p.id_pendaftaran";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idPendaftaran = rs.getInt("id_pendaftaran");
                String label = "#" + idPendaftaran + " - " + rs.getString("nama_peserta") + " / " + rs.getString("nama_kelas");
                cbPendaftar.addItem(label);
                pendaftarMap.put(label, idPendaftaran);
                idToLabelMap.put(idPendaftaran, label);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data pendaftar: " + ex.getMessage());
        }
    }

    private void loadDataPembayaran() {
        tableModel.setRowCount(0);
        String sql = "SELECT pb.id_pembayaran, pb.tanggal_bayar, ps.nim, ps.nama AS nama_peserta, "
                   + "kls.nama_kelas, krs.nama_kursus, pb.nominal, pb.metode, pb.status "
                   + "FROM pembayaran pb "
                   + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
                   + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                   + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                   + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                   + "ORDER BY pb.tanggal_bayar, pb.id_pembayaran";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id_pembayaran"),
                    rs.getDate("tanggal_bayar"),
                    rs.getString("nim"),
                    rs.getString("nama_peserta"),
                    rs.getString("nama_kelas"),
                    rs.getString("nama_kursus"),
                    rs.getBigDecimal("nominal"),
                    rs.getString("metode"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data pembayaran: " + ex.getMessage());
        }
    }

    private void simpanPembayaran() {
        if (cbPendaftar.getSelectedItem() == null || txtNominal.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pendaftar dan Nominal wajib diisi!");
            return;
        }

        String sql = "INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int idPendaftaran = pendaftarMap.get(cbPendaftar.getSelectedItem().toString());
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, Date.valueOf(txtTanggalBayar.getText().trim()));
            ps.setBigDecimal(3, new BigDecimal(txtNominal.getText().trim()));
            ps.setString(4, cbMetode.getSelectedItem().toString());
            ps.setString(5, cbStatus.getSelectedItem().toString());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data pembayaran berhasil disimpan!");
            resetForm();
            loadDataPembayaran();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pembayaran: " + ex.getMessage());
        }
    }

    private void ubahPembayaran() {
        if (selectedIdPembayaran == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris pembayaran pada tabel terlebih dahulu!");
            return;
        }

        String sql = "UPDATE pembayaran SET id_pendaftaran=?, tanggal_bayar=?, nominal=?, metode=?, status=? WHERE id_pembayaran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int idPendaftaran = pendaftarMap.get(cbPendaftar.getSelectedItem().toString());
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, Date.valueOf(txtTanggalBayar.getText().trim()));
            ps.setBigDecimal(3, new BigDecimal(txtNominal.getText().trim()));
            ps.setString(4, cbMetode.getSelectedItem().toString());
            ps.setString(5, cbStatus.getSelectedItem().toString());
            ps.setInt(6, selectedIdPembayaran);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data pembayaran berhasil diubah!");
            resetForm();
            loadDataPembayaran();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal mengubah pembayaran: " + ex.getMessage());
        }
    }

    private void hapusPembayaran() {
        if (selectedIdPembayaran == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris pembayaran yang akan dihapus!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data pembayaran ID #" + selectedIdPembayaran + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM pembayaran WHERE id_pembayaran=?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, selectedIdPembayaran);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data pembayaran berhasil dihapus!");
                resetForm();
                loadDataPembayaran();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Gagal menghapus pembayaran: " + ex.getMessage());
            }
        }
    }

    private void resetForm() {
        selectedIdPembayaran = -1;
        if (cbPendaftar.getItemCount() > 0) {
            cbPendaftar.setSelectedIndex(0);
        }
        txtTanggalBayar.setText(LocalDate.now().toString());
        txtNominal.setText("");
        cbMetode.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        tblPembayaran.clearSelection();
    }

    private void pilihBarisTabel() {
        int selectedRow = tblPembayaran.getSelectedRow();
        if (selectedRow == -1) return;

        selectedIdPembayaran = Integer.parseInt(tblPembayaran.getValueAt(selectedRow, 0).toString());
        txtTanggalBayar.setText(tblPembayaran.getValueAt(selectedRow, 1).toString());
        String namaPeserta = tblPembayaran.getValueAt(selectedRow, 3).toString();
        String namaKelas = tblPembayaran.getValueAt(selectedRow, 4).toString();
        txtNominal.setText(tblPembayaran.getValueAt(selectedRow, 6).toString());
        cbMetode.setSelectedItem(tblPembayaran.getValueAt(selectedRow, 7).toString());
        cbStatus.setSelectedItem(tblPembayaran.getValueAt(selectedRow, 8).toString());

        // Cocokkan item di ComboBox Pendaftar berdasarkan nama peserta & kelas
        for (int i = 0; i < cbPendaftar.getItemCount(); i++) {
            String item = cbPendaftar.getItemAt(i);
            if (item.endsWith(" - " + namaPeserta + " / " + namaKelas)) {
                cbPendaftar.setSelectedIndex(i);
                break;
            }
        }
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        return btn;
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        // Komponen Panel Form Pembayaran (Bagian Atas)
        pnlForm = new JPanel();
        lblPendaftar = new JLabel("Pendaftar");
        lblTanggalBayar = new JLabel("Tanggal Bayar (yyyy-MM-dd)");
        lblNominal = new JLabel("Nominal");
        lblMetode = new JLabel("Metode");
        lblStatus = new JLabel("Status");

        cbPendaftar = new JComboBox<>();
        txtTanggalBayar = new JTextField();
        txtNominal = new JTextField();
        cbMetode = new JComboBox<>(new DefaultComboBoxModel<>(new String[]{"TUNAI", "TRANSFER", "QRIS"}));
        cbStatus = new JComboBox<>(new DefaultComboBoxModel<>(new String[]{"LUNAS", "MENUNGGU", "BATAL"}));

        btnSimpan = createStyledButton("Simpan", new Color(59, 130, 246));
        btnUbah = createStyledButton("Ubah", new Color(13, 110, 253));
        btnHapus = createStyledButton("Hapus", new Color(248, 113, 113));
        btnReset = createStyledButton("Reset", new Color(100, 116, 139));
        btnCetakSemua = createStyledButton("Cetak Semua", new Color(16, 185, 129));
        btnCetakKuitansiForm = createStyledButton("Cetak Kuitansi", new Color(16, 185, 129));

        // Komponen Asli Punyamu (Bagian Bawah)
        jLabel1 = new JLabel();
        jLabel2 = new JLabel();
        txtTanggalAwal = new JTextField();
        jLabel3 = new JLabel();
        txtTanggalAkhir = new JTextField();
        btnCetakPembayaran = new JButton();
        btnCetakKuitansi = new JButton();
        jScrollPane1 = new JScrollPane();
        tblPembayaran = new JTable();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Laporan Pembayaran Kursus - SIKURSUS Desktop");

        // Styling Panel Form Pembayaran
        pnlForm.setBorder(BorderFactory.createTitledBorder(
                null, "Form Pembayaran",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 12)));

        Font boldLabel = new Font("Segoe UI", Font.BOLD, 12);
        lblPendaftar.setFont(boldLabel);
        lblTanggalBayar.setFont(boldLabel);
        lblNominal.setFont(boldLabel);
        lblMetode.setFont(boldLabel);
        lblStatus.setFont(boldLabel);

        // Action Listeners Form
        btnSimpan.addActionListener(evt -> simpanPembayaran());
        btnUbah.addActionListener(evt -> ubahPembayaran());
        btnHapus.addActionListener(evt -> hapusPembayaran());
        btnReset.addActionListener(evt -> resetForm());
        btnCetakSemua.addActionListener(evt -> {
            ReportService.cetakPembayaran(Date.valueOf("2000-01-01"), Date.valueOf("2099-12-31"));
        });
        btnCetakKuitansiForm.addActionListener(this::btnCetakKuitansiActionPerformed);

        // Layout di dalam Panel Form Pembayaran
        GroupLayout pnlFormLayout = new GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(lblPendaftar, GroupLayout.PREFERRED_SIZE, 175, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTanggalBayar, GroupLayout.PREFERRED_SIZE, 175, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNominal, GroupLayout.PREFERRED_SIZE, 175, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMetode, GroupLayout.PREFERRED_SIZE, 175, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStatus, GroupLayout.PREFERRED_SIZE, 175, GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(cbPendaftar, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTanggalBayar)
                    .addComponent(txtNominal)
                    .addComponent(cbMetode, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbStatus, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(btnSimpan, GroupLayout.PREFERRED_SIZE, 95, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUbah, GroupLayout.PREFERRED_SIZE, 85, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnHapus, GroupLayout.PREFERRED_SIZE, 85, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnReset, GroupLayout.PREFERRED_SIZE, 85, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCetakSemua, GroupLayout.PREFERRED_SIZE, 115, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCetakKuitansiForm, GroupLayout.PREFERRED_SIZE, 125, GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(15, 15, 15))
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPendaftar)
                    .addComponent(cbPendaftar, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTanggalBayar)
                    .addComponent(txtTanggalBayar, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNominal)
                    .addComponent(txtNominal, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMetode)
                    .addComponent(cbMetode, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStatus)
                    .addComponent(cbStatus, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbah, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReset, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakSemua, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakKuitansiForm, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10))
        );

        // Pengaturan Komponen Asli Punyamu
        jLabel1.setFont(new Font("Segoe UI", 1, 16));
        jLabel1.setText("DATA & LAPORAN PEMBAYARAN KURSUS");

        jLabel2.setText("Dari Tanggal (yyyy-MM-dd):");
        txtTanggalAwal.setText("2026-11-01");

        jLabel3.setText("Sampai Tanggal:");
        txtTanggalAkhir.setText("2026-11-30");

        btnCetakPembayaran.setText("Cetak Laporan");
        btnCetakPembayaran.addActionListener(this::btnCetakPembayaranActionPerformed);

        btnCetakKuitansi.setText("Cetak Kuitansi");
        btnCetakKuitansi.addActionListener(this::btnCetakKuitansiActionPerformed);

        tblPembayaran.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{
                "ID Bayar", "Tanggal Bayar", "NIM", "Nama Peserta", "Kelas", "Kursus", "Nominal", "Metode", "Status"
            }
        ));
        tblPembayaran.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                pilihBarisTabel();
            }
        });
        jScrollPane1.setViewportView(tblPembayaran);

        // Layout Utama Frame (Form di Atas + Data & Laporan Aslimu di Bawah)
        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(pnlForm, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 920, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTanggalAwal, GroupLayout.PREFERRED_SIZE, 105, GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(jLabel3)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTanggalAkhir, GroupLayout.PREFERRED_SIZE, 105, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCetakKuitansi, GroupLayout.PREFERRED_SIZE, 130, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCetakPembayaran, GroupLayout.PREFERRED_SIZE, 130, GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(pnlForm, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtTanggalAwal, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(txtTanggalAkhir, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakKuitansi, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakPembayaran, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        pack();
    }

    private void btnCetakPembayaranActionPerformed(java.awt.event.ActionEvent evt) {
        String awalStr = txtTanggalAwal.getText().trim();
        String akhirStr = txtTanggalAkhir.getText().trim();

        if (awalStr.isEmpty() || akhirStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Tanggal awal dan tanggal akhir tidak boleh kosong.");
            return;
        }

        try {
            Date tanggalAwal = Date.valueOf(awalStr);
            Date tanggalAkhir = Date.valueOf(akhirStr);

            if (tanggalAwal.after(tanggalAkhir)) {
                JOptionPane.showMessageDialog(this,
                        "Tanggal awal tidak boleh setelah tanggal akhir.");
                return;
            }

            ReportService.cetakPembayaran(tanggalAwal, tanggalAkhir);

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal salah! Gunakan yyyy-MM-dd (contoh: 2026-11-01).");
        }
    }

    private void btnCetakKuitansiActionPerformed(java.awt.event.ActionEvent evt) {
        int selectedRow = tblPembayaran.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Silakan pilih satu baris data pembayaran pada tabel terlebih dahulu!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idPembayaran = Integer.parseInt(tblPembayaran.getValueAt(selectedRow, 0).toString());
        ReportService.cetakKuitansiPembayaran(idPembayaran);
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PembayaranFrame().setVisible(true);
            }
        });
    }

    // Deklarasi Variabel Form Pembayaran
    private JPanel pnlForm;
    private JLabel lblPendaftar;
    private JLabel lblTanggalBayar;
    private JLabel lblNominal;
    private JLabel lblMetode;
    private JLabel lblStatus;
    private JComboBox<String> cbPendaftar;
    private JTextField txtTanggalBayar;
    private JTextField txtNominal;
    private JComboBox<String> cbMetode;
    private JComboBox<String> cbStatus;
    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnCetakSemua;
    private JButton btnCetakKuitansiForm;

    // Deklarasi Variabel Asli Punyamu
    private javax.swing.JButton btnCetakKuitansi;
    private javax.swing.JButton btnCetakPembayaran;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblPembayaran;
    private javax.swing.JTextField txtTanggalAkhir;
    private javax.swing.JTextField txtTanggalAwal;
}