package view;

import config.Database;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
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

public class KelasFrame extends javax.swing.JFrame {

    private DefaultTableModel tableModel;
    private final Map<String, Integer> kursusMap = new HashMap<>();
    private final Map<String, Integer> instrukturMap = new HashMap<>();
    private int selectedIdKelas = -1;

    public KelasFrame() {
        initComponents();
        setLocationRelativeTo(null);
        initTable();
        loadComboKursus();
        loadComboInstruktur();
        resetForm();
        loadDataKelas();
    }

    private void initTable() {
        String[] kolom = {
            "ID Kelas", "Nama Kelas", "Kursus", "Instruktur", "Tanggal Mulai", "Kapasitas"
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
                    case 5:
                        return Integer.class;
                    case 4:
                        return Date.class;
                    default:
                        return String.class;
                }
            }
        };
        tblKelas.setModel(tableModel);
        tblKelas.setAutoCreateRowSorter(true);
    }

    private void loadComboKursus() {
        cbKursus.removeAllItems();
        kursusMap.clear();
        String sql = "SELECT id_kursus, kode_kursus, nama_kursus FROM kursus ORDER BY id_kursus";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_kursus");
                String label = rs.getString("kode_kursus") + " - " + rs.getString("nama_kursus");
                cbKursus.addItem(label);
                kursusMap.put(label, id);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat data kursus: " + ex.getMessage());
        }
    }

    private void loadComboInstruktur() {
        cbInstruktur.removeAllItems();
        instrukturMap.clear();
        String sql = "SELECT id_instruktur, nama, keahlian FROM instruktur ORDER BY id_instruktur";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_instruktur");
                String label = rs.getString("nama") + " (" + rs.getString("keahlian") + ")";
                cbInstruktur.addItem(label);
                instrukturMap.put(label, id);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat data instruktur: " + ex.getMessage());
        }
    }

    private void loadDataKelas() {
        tableModel.setRowCount(0);
        String sql = "SELECT kls.id_kelas, kls.nama_kelas, krs.kode_kursus, krs.nama_kursus, "
                   + "ins.nama AS nama_instruktur, ins.keahlian, kls.tanggal_mulai, kls.kapasitas "
                   + "FROM kelas kls "
                   + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                   + "INNER JOIN instruktur ins ON kls.id_instruktur = ins.id_instruktur "
                   + "ORDER BY kls.id_kelas";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id_kelas"),
                    rs.getString("nama_kelas"),
                    rs.getString("kode_kursus") + " - " + rs.getString("nama_kursus"),
                    rs.getString("nama_instruktur") + " (" + rs.getString("keahlian") + ")",
                    rs.getDate("tanggal_mulai"),
                    rs.getInt("kapasitas")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat data kelas: " + ex.getMessage());
        }
    }

    private void simpanKelas() {
        if (cbKursus.getSelectedItem() == null || cbInstruktur.getSelectedItem() == null
                || txtNamaKelas.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kursus, Instruktur, dan Nama Kelas wajib diisi!");
            return;
        }

        String sql = "INSERT INTO kelas (id_kursus, id_instruktur, nama_kelas, tanggal_mulai, kapasitas) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int idKursus = kursusMap.get(cbKursus.getSelectedItem().toString());
            int idInstruktur = instrukturMap.get(cbInstruktur.getSelectedItem().toString());

            ps.setInt(1, idKursus);
            ps.setInt(2, idInstruktur);
            ps.setString(3, txtNamaKelas.getText().trim());
            ps.setDate(4, Date.valueOf(txtTanggalMulai.getText().trim()));
            ps.setInt(5, Integer.parseInt(txtKapasitas.getText().trim()));

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data kelas berhasil disimpan!");
            resetForm();
            loadDataKelas();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Periksa format Tanggal Mulai (yyyy-MM-dd) dan Kapasitas (angka)!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan kelas: " + ex.getMessage());
        }
    }

    private void ubahKelas() {
        if (selectedIdKelas == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris data kelas pada tabel terlebih dahulu!");
            return;
        }

        String sql = "UPDATE kelas SET id_kursus=?, id_instruktur=?, nama_kelas=?, tanggal_mulai=?, kapasitas=? "
                   + "WHERE id_kelas=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int idKursus = kursusMap.get(cbKursus.getSelectedItem().toString());
            int idInstruktur = instrukturMap.get(cbInstruktur.getSelectedItem().toString());

            ps.setInt(1, idKursus);
            ps.setInt(2, idInstruktur);
            ps.setString(3, txtNamaKelas.getText().trim());
            ps.setDate(4, Date.valueOf(txtTanggalMulai.getText().trim()));
            ps.setInt(5, Integer.parseInt(txtKapasitas.getText().trim()));
            ps.setInt(6, selectedIdKelas);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data kelas berhasil diubah!");
            resetForm();
            loadDataKelas();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Periksa format Tanggal Mulai (yyyy-MM-dd) dan Kapasitas (angka)!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal mengubah kelas: " + ex.getMessage());
        }
    }

    private void hapusKelas() {
        if (selectedIdKelas == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris data kelas yang akan dihapus!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus kelas ID #" + selectedIdKelas + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM kelas WHERE id_kelas=?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, selectedIdKelas);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data kelas berhasil dihapus!");
                resetForm();
                loadDataKelas();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus kelas (pastikan tidak ada peserta terdaftar di kelas ini): " + ex.getMessage());
            }
        }
    }

    private void resetForm() {
        selectedIdKelas = -1;
        if (cbKursus.getItemCount() > 0) cbKursus.setSelectedIndex(0);
        if (cbInstruktur.getItemCount() > 0) cbInstruktur.setSelectedIndex(0);
        txtNamaKelas.setText("");
        txtTanggalMulai.setText(LocalDate.now().toString());
        txtKapasitas.setText("20");
        tblKelas.clearSelection();
    }

    private void pilihBarisTabel() {
        int row = tblKelas.getSelectedRow();
        if (row == -1) return;

        selectedIdKelas = Integer.parseInt(tblKelas.getValueAt(row, 0).toString());
        txtNamaKelas.setText(tblKelas.getValueAt(row, 1).toString());
        cbKursus.setSelectedItem(tblKelas.getValueAt(row, 2).toString());
        cbInstruktur.setSelectedItem(tblKelas.getValueAt(row, 3).toString());
        txtTanggalMulai.setText(tblKelas.getValueAt(row, 4).toString());
        txtKapasitas.setText(tblKelas.getValueAt(row, 5).toString());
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
        pnlForm = new JPanel();
        lblKursus = new JLabel("Kursus");
        lblInstruktur = new JLabel("Instruktur");
        lblNamaKelas = new JLabel("Nama Kelas");
        lblTanggalMulai = new JLabel("Tanggal Mulai (yyyy-MM-dd)");
        lblKapasitas = new JLabel("Kapasitas");

        cbKursus = new JComboBox<>();
        cbInstruktur = new JComboBox<>();
        txtNamaKelas = new JTextField();
        txtTanggalMulai = new JTextField();
        txtKapasitas = new JTextField();

        btnSimpan = createStyledButton("Simpan", new Color(59, 130, 246));
        btnUbah = createStyledButton("Ubah", new Color(13, 110, 253));
        btnHapus = createStyledButton("Hapus", new Color(248, 113, 113));
        btnReset = createStyledButton("Reset", new Color(100, 116, 139));

        lblJudulTabel = new JLabel("DATA MASTER KELAS");
        jScrollPane1 = new JScrollPane();
        tblKelas = new JTable();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Master Data Kelas - SIKURSUS Desktop");

        pnlForm.setBorder(BorderFactory.createTitledBorder(
                null, "Form Data Kelas",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 12)));

        Font boldLabel = new Font("Segoe UI", Font.BOLD, 12);
        lblKursus.setFont(boldLabel);
        lblInstruktur.setFont(boldLabel);
        lblNamaKelas.setFont(boldLabel);
        lblTanggalMulai.setFont(boldLabel);
        lblKapasitas.setFont(boldLabel);

        btnSimpan.addActionListener(evt -> simpanKelas());
        btnUbah.addActionListener(evt -> ubahKelas());
        btnHapus.addActionListener(evt -> hapusKelas());
        btnReset.addActionListener(evt -> resetForm());

        GroupLayout pnlFormLayout = new GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(lblKursus, GroupLayout.PREFERRED_SIZE, 175, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblInstruktur, GroupLayout.PREFERRED_SIZE, 175, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNamaKelas, GroupLayout.PREFERRED_SIZE, 175, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTanggalMulai, GroupLayout.PREFERRED_SIZE, 175, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKapasitas, GroupLayout.PREFERRED_SIZE, 175, GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(cbKursus, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbInstruktur, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtNamaKelas)
                    .addComponent(txtTanggalMulai)
                    .addComponent(txtKapasitas)
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(btnSimpan, GroupLayout.PREFERRED_SIZE, 95, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUbah, GroupLayout.PREFERRED_SIZE, 85, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnHapus, GroupLayout.PREFERRED_SIZE, 85, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnReset, GroupLayout.PREFERRED_SIZE, 85, GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(15, 15, 15))
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKursus)
                    .addComponent(cbKursus, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblInstruktur)
                    .addComponent(cbInstruktur, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNamaKelas)
                    .addComponent(txtNamaKelas, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTanggalMulai)
                    .addComponent(txtTanggalMulai, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKapasitas)
                    .addComponent(txtKapasitas, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbah, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReset, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10))
        );

        lblJudulTabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        tblKelas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                pilihBarisTabel();
            }
        });
        jScrollPane1.setViewportView(tblKelas);

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(pnlForm, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 860, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblJudulTabel)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(pnlForm, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblJudulTabel)
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        pack();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new KelasFrame().setVisible(true));
    }

    private JPanel pnlForm;
    private JLabel lblKursus;
    private JLabel lblInstruktur;
    private JLabel lblNamaKelas;
    private JLabel lblTanggalMulai;
    private JLabel lblKapasitas;
    private JComboBox<String> cbKursus;
    private JComboBox<String> cbInstruktur;
    private JTextField txtNamaKelas;
    private JTextField txtTanggalMulai;
    private JTextField txtKapasitas;
    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JLabel lblJudulTabel;
    private JScrollPane jScrollPane1;
    private JTable tblKelas;
}