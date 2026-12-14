package view;

import config.Database;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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

public class KursusFrame extends javax.swing.JFrame {

    private DefaultTableModel tableModel;
    private int selectedIdKursus = -1;

    public KursusFrame() {
        initComponents();
        setLocationRelativeTo(null);
        initTable();
        resetForm();
        loadDataKursus();
    }

    private void initTable() {
        String[] kolom = {"ID Kursus", "Kode Kursus", "Nama Kursus", "Level", "Biaya"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 4) return BigDecimal.class;
                return String.class;
            }
        };
        tblKursus.setModel(tableModel);
        tblKursus.setAutoCreateRowSorter(true);
    }

    private void loadDataKursus() {
        tableModel.setRowCount(0);
        String sql = "SELECT id_kursus, kode_kursus, nama_kursus, level, biaya FROM kursus ORDER BY id_kursus";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id_kursus"),
                    rs.getString("kode_kursus"),
                    rs.getString("nama_kursus"),
                    rs.getString("level"),
                    rs.getBigDecimal("biaya")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat data kursus: " + ex.getMessage());
        }
    }

    private void simpanKursus() {
        String kode = txtKodeKursus.getText().trim().toUpperCase();
        String nama = txtNamaKursus.getText().trim();
        String biayaStr = txtBiaya.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || biayaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode Kursus, Nama Kursus, dan Biaya wajib diisi!");
            return;
        }

        String sql = "INSERT INTO kursus (kode_kursus, nama_kursus, level, biaya) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setString(3, cbLevel.getSelectedItem().toString());
            ps.setBigDecimal(4, new BigDecimal(biayaStr));

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data kursus berhasil disimpan!");
            resetForm();
            loadDataKursus();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format biaya harus berupa angka (contoh: 500000)!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan kursus: " + ex.getMessage());
        }
    }

    private void ubahKursus() {
        if (selectedIdKursus == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris data kursus pada tabel terlebih dahulu!");
            return;
        }

        String kode = txtKodeKursus.getText().trim().toUpperCase();
        String nama = txtNamaKursus.getText().trim();
        String biayaStr = txtBiaya.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || biayaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode Kursus, Nama Kursus, dan Biaya wajib diisi!");
            return;
        }

        String sql = "UPDATE kursus SET kode_kursus=?, nama_kursus=?, level=?, biaya=? WHERE id_kursus=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setString(3, cbLevel.getSelectedItem().toString());
            ps.setBigDecimal(4, new BigDecimal(biayaStr));
            ps.setInt(5, selectedIdKursus);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data kursus berhasil diubah!");
            resetForm();
            loadDataKursus();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format biaya harus berupa angka (contoh: 500000)!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal mengubah kursus: " + ex.getMessage());
        }
    }

    private void hapusKursus() {
        if (selectedIdKursus == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris data kursus yang akan dihapus!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus kursus ID #" + selectedIdKursus + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM kursus WHERE id_kursus=?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, selectedIdKursus);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data kursus berhasil dihapus!");
                resetForm();
                loadDataKursus();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus kursus (pastikan tidak digunakan pada data kelas): " + ex.getMessage());
            }
        }
    }

    private void resetForm() {
        selectedIdKursus = -1;
        txtKodeKursus.setText("");
        txtNamaKursus.setText("");
        cbLevel.setSelectedIndex(0);
        txtBiaya.setText("");
        tblKursus.clearSelection();
    }

    private void pilihBarisTabel() {
        int row = tblKursus.getSelectedRow();
        if (row == -1) return;

        selectedIdKursus = Integer.parseInt(tblKursus.getValueAt(row, 0).toString());
        txtKodeKursus.setText(tblKursus.getValueAt(row, 1).toString());
        txtNamaKursus.setText(tblKursus.getValueAt(row, 2).toString());
        cbLevel.setSelectedItem(tblKursus.getValueAt(row, 3).toString());
        txtBiaya.setText(tblKursus.getValueAt(row, 4).toString());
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
        lblKode = new JLabel("Kode Kursus");
        lblNama = new JLabel("Nama Kursus");
        lblLevel = new JLabel("Level");
        lblBiaya = new JLabel("Biaya (Rp)");

        txtKodeKursus = new JTextField();
        txtNamaKursus = new JTextField();
        cbLevel = new JComboBox<>(new DefaultComboBoxModel<>(new String[]{"BASIC", "INTERMEDIATE", "ADVANCED"}));
        txtBiaya = new JTextField();

        btnSimpan = createStyledButton("Simpan", new Color(59, 130, 246));
        btnUbah = createStyledButton("Ubah", new Color(13, 110, 253));
        btnHapus = createStyledButton("Hapus", new Color(248, 113, 113));
        btnReset = createStyledButton("Reset", new Color(100, 116, 139));

        lblJudulTabel = new JLabel("DATA MASTER KURSUS");
        jScrollPane1 = new JScrollPane();
        tblKursus = new JTable();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Master Data Kursus - SIKURSUS Desktop");

        pnlForm.setBorder(BorderFactory.createTitledBorder(
                null, "Form Data Kursus",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 12)));

        Font boldLabel = new Font("Segoe UI", Font.BOLD, 12);
        lblKode.setFont(boldLabel);
        lblNama.setFont(boldLabel);
        lblLevel.setFont(boldLabel);
        lblBiaya.setFont(boldLabel);

        btnSimpan.addActionListener(evt -> simpanKursus());
        btnUbah.addActionListener(evt -> ubahKursus());
        btnHapus.addActionListener(evt -> hapusKursus());
        btnReset.addActionListener(evt -> resetForm());

        GroupLayout pnlFormLayout = new GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(lblKode, GroupLayout.PREFERRED_SIZE, 140, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNama, GroupLayout.PREFERRED_SIZE, 140, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblLevel, GroupLayout.PREFERRED_SIZE, 140, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBiaya, GroupLayout.PREFERRED_SIZE, 140, GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(txtKodeKursus)
                    .addComponent(txtNamaKursus)
                    .addComponent(cbLevel, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtBiaya)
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
                    .addComponent(lblKode)
                    .addComponent(txtKodeKursus, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNama)
                    .addComponent(txtNamaKursus, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLevel)
                    .addComponent(cbLevel, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBiaya)
                    .addComponent(txtBiaya, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbah, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReset, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10))
        );

        lblJudulTabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        tblKursus.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                pilihBarisTabel();
            }
        });
        jScrollPane1.setViewportView(tblKursus);

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(pnlForm, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 820, Short.MAX_VALUE)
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
        java.awt.EventQueue.invokeLater(() -> new KursusFrame().setVisible(true));
    }

    private JPanel pnlForm;
    private JLabel lblKode;
    private JLabel lblNama;
    private JLabel lblLevel;
    private JLabel lblBiaya;
    private JTextField txtKodeKursus;
    private JTextField txtNamaKursus;
    private JComboBox<String> cbLevel;
    private JTextField txtBiaya;
    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JLabel lblJudulTabel;
    private JScrollPane jScrollPane1;
    private JTable tblKursus;
}