package view;

import config.Database;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;

public class InstrukturFrame extends javax.swing.JFrame {

    private DefaultTableModel tableModel;
    private int selectedIdInstruktur = -1;

    public InstrukturFrame() {
        initComponents();
        setLocationRelativeTo(null);
        initTable();
        resetForm();
        loadDataInstruktur();
    }

    private void initTable() {
        String[] kolom = {"ID Instruktur", "Nama Instruktur", "Keahlian", "No HP", "Email"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };
        tblInstruktur.setModel(tableModel);
        tblInstruktur.setAutoCreateRowSorter(true);
    }

    private void loadDataInstruktur() {
        tableModel.setRowCount(0);
        String sql = "SELECT id_instruktur, nama, keahlian, no_hp, email FROM instruktur ORDER BY id_instruktur";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id_instruktur"),
                    rs.getString("nama"),
                    rs.getString("keahlian"),
                    rs.getString("no_hp"),
                    rs.getString("email")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat data instruktur: " + ex.getMessage());
        }
    }

    private void simpanInstruktur() {
        String nama = txtNama.getText().trim();
        String keahlian = txtKeahlian.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String email = txtEmail.getText().trim();

        if (nama.isEmpty() || keahlian.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama Instruktur dan Keahlian wajib diisi!");
            return;
        }

        String sql = "INSERT INTO instruktur (nama, keahlian, no_hp, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama);
            ps.setString(2, keahlian);
            ps.setString(3, noHp.isEmpty() ? null : noHp);
            ps.setString(4, email.isEmpty() ? null : email);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data instruktur berhasil disimpan!");
            resetForm();
            loadDataInstruktur();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan instruktur: " + ex.getMessage());
        }
    }

    private void ubahInstruktur() {
        if (selectedIdInstruktur == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris data instruktur pada tabel terlebih dahulu!");
            return;
        }

        String nama = txtNama.getText().trim();
        String keahlian = txtKeahlian.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String email = txtEmail.getText().trim();

        if (nama.isEmpty() || keahlian.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama Instruktur dan Keahlian wajib diisi!");
            return;
        }

        String sql = "UPDATE instruktur SET nama=?, keahlian=?, no_hp=?, email=? WHERE id_instruktur=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama);
            ps.setString(2, keahlian);
            ps.setString(3, noHp.isEmpty() ? null : noHp);
            ps.setString(4, email.isEmpty() ? null : email);
            ps.setInt(5, selectedIdInstruktur);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data instruktur berhasil diubah!");
            resetForm();
            loadDataInstruktur();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal mengubah instruktur: " + ex.getMessage());
        }
    }

    private void hapusInstruktur() {
        if (selectedIdInstruktur == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris data instruktur yang akan dihapus!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus instruktur ID #" + selectedIdInstruktur + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM instruktur WHERE id_instruktur=?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, selectedIdInstruktur);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data instruktur berhasil dihapus!");
                resetForm();
                loadDataInstruktur();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus instruktur (pastikan tidak sedang mengampu kelas aktif): " + ex.getMessage());
            }
        }
    }

    private void resetForm() {
        selectedIdInstruktur = -1;
        txtNama.setText("");
        txtKeahlian.setText("");
        txtNoHp.setText("");
        txtEmail.setText("");
        tblInstruktur.clearSelection();
    }

    private void pilihBarisTabel() {
        int row = tblInstruktur.getSelectedRow();
        if (row == -1) return;

        selectedIdInstruktur = Integer.parseInt(tblInstruktur.getValueAt(row, 0).toString());
        txtNama.setText(tblInstruktur.getValueAt(row, 1).toString());
        txtKeahlian.setText(tblInstruktur.getValueAt(row, 2).toString());
        Object noHp = tblInstruktur.getValueAt(row, 3);
        Object email = tblInstruktur.getValueAt(row, 4);
        txtNoHp.setText(noHp == null ? "" : noHp.toString());
        txtEmail.setText(email == null ? "" : email.toString());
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
        lblNama = new JLabel("Nama Instruktur");
        lblKeahlian = new JLabel("Keahlian");
        lblNoHp = new JLabel("No. HP");
        lblEmail = new JLabel("Email");

        txtNama = new JTextField();
        txtKeahlian = new JTextField();
        txtNoHp = new JTextField();
        txtEmail = new JTextField();

        btnSimpan = createStyledButton("Simpan", new Color(59, 130, 246));
        btnUbah = createStyledButton("Ubah", new Color(13, 110, 253));
        btnHapus = createStyledButton("Hapus", new Color(248, 113, 113));
        btnReset = createStyledButton("Reset", new Color(100, 116, 139));

        lblJudulTabel = new JLabel("DATA MASTER INSTRUKTUR");
        jScrollPane1 = new JScrollPane();
        tblInstruktur = new JTable();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Master Data Instruktur - SIKURSUS Desktop");

        pnlForm.setBorder(BorderFactory.createTitledBorder(
                null, "Form Data Instruktur",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 12)));

        Font boldLabel = new Font("Segoe UI", Font.BOLD, 12);
        lblNama.setFont(boldLabel);
        lblKeahlian.setFont(boldLabel);
        lblNoHp.setFont(boldLabel);
        lblEmail.setFont(boldLabel);

        btnSimpan.addActionListener(evt -> simpanInstruktur());
        btnUbah.addActionListener(evt -> ubahInstruktur());
        btnHapus.addActionListener(evt -> hapusInstruktur());
        btnReset.addActionListener(evt -> resetForm());

        GroupLayout pnlFormLayout = new GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(lblNama, GroupLayout.PREFERRED_SIZE, 140, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKeahlian, GroupLayout.PREFERRED_SIZE, 140, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNoHp, GroupLayout.PREFERRED_SIZE, 140, GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblEmail, GroupLayout.PREFERRED_SIZE, 140, GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                    .addComponent(txtNama)
                    .addComponent(txtKeahlian)
                    .addComponent(txtNoHp)
                    .addComponent(txtEmail)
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
                    .addComponent(lblNama)
                    .addComponent(txtNama, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKeahlian)
                    .addComponent(txtKeahlian, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNoHp)
                    .addComponent(txtNoHp, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEmail)
                    .addComponent(txtEmail, GroupLayout.PREFERRED_SIZE, 28, GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnlFormLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbah, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReset, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10))
        );

        lblJudulTabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        tblInstruktur.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                pilihBarisTabel();
            }
        });
        jScrollPane1.setViewportView(tblInstruktur);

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
        java.awt.EventQueue.invokeLater(() -> new InstrukturFrame().setVisible(true));
    }

    private JPanel pnlForm;
    private JLabel lblNama;
    private JLabel lblKeahlian;
    private JLabel lblNoHp;
    private JLabel lblEmail;
    private JTextField txtNama;
    private JTextField txtKeahlian;
    private JTextField txtNoHp;
    private JTextField txtEmail;
    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JLabel lblJudulTabel;
    private JScrollPane jScrollPane1;
    private JTable tblInstruktur;
}