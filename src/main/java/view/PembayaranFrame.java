package view;

import config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import report.ReportService;

public class PembayaranFrame extends javax.swing.JFrame {

    private DefaultTableModel tableModel;

    public PembayaranFrame() {
        initComponents();
        setLocationRelativeTo(null);
        initTable();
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

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtTanggalAwal = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtTanggalAkhir = new javax.swing.JTextField();
        btnCetakPembayaran = new javax.swing.JButton();
        btnCetakKuitansi = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPembayaran = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Laporan Pembayaran Kursus - SIKURSUS Desktop");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 16));
        jLabel1.setText("DATA & LAPORAN PEMBAYARAN KURSUS");

        jLabel2.setText("Dari Tanggal (yyyy-MM-dd):");
        txtTanggalAwal.setText("2026-11-01");

        jLabel3.setText("Sampai Tanggal:");
        txtTanggalAkhir.setText("2026-11-30");

        btnCetakPembayaran.setText("Cetak Laporan");
        btnCetakPembayaran.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakPembayaranActionPerformed(evt);
            }
        });

        btnCetakKuitansi.setText("Cetak Kuitansi");
        btnCetakKuitansi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakKuitansiActionPerformed(evt);
            }
        });

        tblPembayaran.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID Bayar", "Tanggal Bayar", "NIM", "Nama Peserta", "Kelas", "Kursus", "Nominal", "Metode", "Status"
            }
        ));
        jScrollPane1.setViewportView(tblPembayaran);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 820, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTanggalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTanggalAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCetakKuitansi, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCetakPembayaran, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtTanggalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(txtTanggalAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakKuitansi, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakPembayaran, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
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

        // Mengambil ID dari view index yang sedang tampil (aman meski tabel sedang di-sort)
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