package view;

import dao.KehadiranDAO;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;

public class KehadiranFrame extends javax.swing.JFrame {

    private final KehadiranDAO kehadiranDAO = new KehadiranDAO();
    private DefaultTableModel tableModel;
    private int selectedIdKehadiran = -1;

    public KehadiranFrame() {
        initComponents();
        setLocationRelativeTo(null);
        initTable();
        loadComboPendaftaran();
        loadDataKehadiran();
        resetForm();
    }

    private void initTable() {
        String[] kolom = {
            "ID Hadir", "ID Daftar", "NIM", "Nama Peserta",
            "Kelas", "Kursus", "Pertemuan", "Tanggal", "Status", "Keterangan"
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
                    case 1:
                    case 6:
                        return Integer.class;
                    case 7:
                        return Date.class;
                    default:
                        return String.class;
                }
            }
        };
        tblKehadiran.setModel(tableModel);
        tblKehadiran.setAutoCreateRowSorter(true);
    }

    private void loadComboPendaftaran() {
        cmbPendaftaran.removeAllItems();
        try {
            List<Kehadiran> list = kehadiranDAO.getDaftarPendaftaran();
            for (Kehadiran item : list) {
                cmbPendaftaran.addItem(item);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat daftar peserta/pendaftaran: " + ex.getMessage());
        }
    }

    private void loadDataKehadiran() {
        tableModel.setRowCount(0);
        try {
            List<Kehadiran> list = kehadiranDAO.getAll();
            for (Kehadiran kh : list) {
                Object[] row = {
                    kh.getIdKehadiran(),
                    kh.getIdPendaftaran(),
                    kh.getNim(),
                    kh.getNamaPeserta(),
                    kh.getNamaKelas(),
                    kh.getNamaKursus(),
                    kh.getPertemuan(),
                    kh.getTanggal(),
                    kh.getStatus(),
                    kh.getKeterangan()
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data kehadiran: " + ex.getMessage());
        }
    }

    private void resetForm() {
        selectedIdKehadiran = -1;
        if (cmbPendaftaran.getItemCount() > 0) {
            cmbPendaftaran.setSelectedIndex(0);
        }
        txtPertemuan.setText("1");
        txtTanggal.setText(LocalDate.now().toString());
        cmbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
        tblKehadiran.clearSelection();

        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private Kehadiran ambilDataDariForm() {
        Kehadiran selectedPendaftaran = (Kehadiran) cmbPendaftaran.getSelectedItem();
        if (selectedPendaftaran == null) {
            JOptionPane.showMessageDialog(this, "Pilih Peserta/Pendaftaran terlebih dahulu!");
            return null;
        }

        String pertemuanStr = txtPertemuan.getText().trim();
        String tanggalStr = txtTanggal.getText().trim();
        String status = cmbStatus.getSelectedItem().toString();
        String keterangan = txtKeterangan.getText().trim();

        if (pertemuanStr.isEmpty() || tanggalStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pertemuan dan Tanggal wajib diisi!");
            return null;
        }

        int pertemuan;
        try {
            pertemuan = Integer.parseInt(pertemuanStr);
            if (pertemuan <= 0) {
                JOptionPane.showMessageDialog(this, "Nomor pertemuan harus lebih dari 0!");
                return null;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pertemuan harus berupa angka (contoh: 1, 2, 3)!");
            return null;
        }

        Date tanggal;
        try {
            tanggal = Date.valueOf(tanggalStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal salah! Gunakan yyyy-MM-dd (contoh: 2026-12-12).");
            return null;
        }

        Kehadiran kh = new Kehadiran();
        kh.setIdKehadiran(selectedIdKehadiran);
        kh.setIdPendaftaran(selectedPendaftaran.getIdPendaftaran());
        kh.setPertemuan(pertemuan);
        kh.setTanggal(tanggal);
        kh.setStatus(status);
        kh.setKeterangan(keterangan);
        return kh;
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        lblJudul = new javax.swing.JLabel();
        lblPendaftaran = new javax.swing.JLabel();
        cmbPendaftaran = new javax.swing.JComboBox<>();
        lblPertemuan = new javax.swing.JLabel();
        txtPertemuan = new javax.swing.JTextField();
        lblTanggal = new javax.swing.JLabel();
        txtTanggal = new javax.swing.JTextField();
        lblStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        lblKeterangan = new javax.swing.JLabel();
        txtKeterangan = new javax.swing.JTextField();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblKehadiran = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Modul Kehadiran Peserta - SIKURSUS Desktop");

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblJudul.setText("MANAJEMEN KEHADIRAN PESERTA KURSUS");

        lblPendaftaran.setText("Peserta / Pendaftaran:");
        lblPertemuan.setText("Pertemuan Ke-:");
        lblTanggal.setText("Tanggal (yyyy-MM-dd):");
        lblStatus.setText("Status Kehadiran:");
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"HADIR", "IZIN", "SAKIT", "ALPA"}));
        lblKeterangan.setText("Keterangan:");

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(evt -> btnSimpanActionPerformed());

        btnUbah.setText("Ubah");
        btnUbah.addActionListener(evt -> btnUbahActionPerformed());

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(evt -> btnHapusActionPerformed());

        btnReset.setText("Reset");
        btnReset.addActionListener(evt -> resetForm());

        tblKehadiran.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblKehadiranMouseClicked();
            }
        });
        jScrollPane1.setViewportView(tblKehadiran);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 860, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblPendaftaran)
                            .addComponent(lblPertemuan)
                            .addComponent(lblTanggal))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbPendaftaran, 0, 320, Short.MAX_VALUE)
                            .addComponent(txtPertemuan)
                            .addComponent(txtTanggal))
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblStatus)
                            .addComponent(lblKeterangan))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtKeterangan)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblJudul)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPendaftaran)
                    .addComponent(cmbPendaftaran, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStatus)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPertemuan)
                    .addComponent(txtPertemuan, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKeterangan)
                    .addComponent(txtKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTanggal)
                    .addComponent(txtTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        pack();
    }

    private void btnSimpanActionPerformed() {
        Kehadiran kh = ambilDataDariForm();
        if (kh == null) {
            return;
        }

        try {
            if (kehadiranDAO.insert(kh)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil disimpan!");
                loadDataKehadiran();
                resetForm();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data: " + ex.getMessage());
        }
    }

    private void btnUbahActionPerformed() {
        if (selectedIdKehadiran == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data kehadiran pada tabel terlebih dahulu!");
            return;
        }

        Kehadiran kh = ambilDataDariForm();
        if (kh == null) {
            return;
        }

        try {
            if (kehadiranDAO.update(kh)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil diubah!");
                loadDataKehadiran();
                resetForm();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal mengubah data: " + ex.getMessage());
        }
    }

    private void btnHapusActionPerformed() {
        if (selectedIdKehadiran == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data kehadiran pada tabel terlebih dahulu!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus data kehadiran ID " + selectedIdKehadiran + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                if (kehadiranDAO.delete(selectedIdKehadiran)) {
                    JOptionPane.showMessageDialog(this, "Data kehadiran berhasil dihapus!");
                    loadDataKehadiran();
                    resetForm();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + ex.getMessage());
            }
        }
    }

    private void tblKehadiranMouseClicked() {
        int row = tblKehadiran.getSelectedRow();
        if (row == -1) {
            return;
        }

        selectedIdKehadiran = Integer.parseInt(tblKehadiran.getValueAt(row, 0).toString());
        int idPendaftaran = Integer.parseInt(tblKehadiran.getValueAt(row, 1).toString());
        String pertemuan = tblKehadiran.getValueAt(row, 6).toString();
        String tanggal = tblKehadiran.getValueAt(row, 7).toString();
        String status = tblKehadiran.getValueAt(row, 8).toString();
        Object ketObj = tblKehadiran.getValueAt(row, 9);

        // Cocokkan item JComboBox dengan id_pendaftaran baris terpilih
        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {
            Kehadiran item = cmbPendaftaran.getItemAt(i);
            if (item.getIdPendaftaran() == idPendaftaran) {
                cmbPendaftaran.setSelectedIndex(i);
                break;
            }
        }

        txtPertemuan.setText(pertemuan);
        txtTanggal.setText(tanggal);
        cmbStatus.setSelectedItem(status);
        txtKeterangan.setText(ketObj != null ? ketObj.toString() : "");

        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new KehadiranFrame().setVisible(true));
    }

    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<Kehadiran> cmbPendaftaran;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKeterangan;
    private javax.swing.JLabel lblPendaftaran;
    private javax.swing.JLabel lblPertemuan;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JTable tblKehadiran;
    private javax.swing.JTextField txtKeterangan;
    private javax.swing.JTextField txtPertemuan;
    private javax.swing.JTextField txtTanggal;
}