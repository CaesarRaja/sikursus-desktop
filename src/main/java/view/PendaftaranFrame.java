package view;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import report.ReportService;

public class PendaftaranFrame extends javax.swing.JFrame {

    private DefaultTableModel tableModel;

    public PendaftaranFrame() {
        initComponents();
        setLocationRelativeTo(null);
        initTable();
        loadDataPendaftaran();
    }

    // 1. Setup kolom JTable sesuai panduan (Indeks 0 = ID Pendaftaran)
    private void initTable() {
        String[] kolom = {
            "ID Pendaftaran", // indeks 0
            "NIM",            // indeks 1
            "Nama Peserta",   // indeks 2
            "Kelas",          // indeks 3
            "Tanggal Daftar", // indeks 4
            "Status"          // indeks 5
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPendaftaran.setModel(tableModel);
        tblPendaftaran.getColumnModel().getColumn(0).setPreferredWidth(90);
    }

    // 2. Load data relasional pendaftaran dari MySQL ke JTable
    private void loadDataPendaftaran() {
        tableModel.setRowCount(0);
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama AS nama_peserta, "
                   + "kls.nama_kelas, p.tanggal_daftar, p.status "
                   + "FROM pendaftaran p "
                   + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                   + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                   + "ORDER BY p.id_pendaftaran ASC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id_pendaftaran"),
                    rs.getString("nim"),
                    rs.getString("nama_peserta"),
                    rs.getString("nama_kelas"),
                    rs.getDate("tanggal_daftar"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data pendaftaran: " + ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPendaftaran = new javax.swing.JTable();
        btnCetakTerpilih = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Data Pendaftaran Kursus - SIKURSUS Desktop");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel1.setText("DATA PENDAFTARAN KURSUS");

        tblPendaftaran.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID Pendaftaran", "NIM", "Nama Peserta", "Kelas", "Tanggal Daftar", "Status"
            }
        ));
        tblPendaftaran.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblPendaftaran);

        btnCetakTerpilih.setText("Cetak Terpilih");
        btnCetakTerpilih.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakTerpilihActionPerformed(evt);
            }
        });

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnRefresh)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCetakTerpilih))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 660, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(btnCetakTerpilih, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 310, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        pack();
    }// </editor-fold>                        

    // 3. Event Tombol Cetak Terpilih (Mencetak ID ke Output + Membuka JasperViewer)
    private void btnCetakTerpilihActionPerformed(java.awt.event.ActionEvent evt) {                                                 
        int row = tblPendaftaran.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu data pendaftaran terlebih dahulu.");
            return;
        }

        int idPendaftaran = Integer.parseInt(
                tblPendaftaran.getValueAt(row, 0).toString()
        );

        // Untuk Bukti 6 (muncul di panel Output NetBeans)
        System.out.println("ID terpilih: " + idPendaftaran);

        // Untuk Bukti 7 (membuka JasperViewer sesuai ID terpilih)
        ReportService.cetakPendaftaran(idPendaftaran);
    }                                                

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {                                           
        loadDataPendaftaran();
    }                                          

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PendaftaranFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify                     
    private javax.swing.JButton btnCetakTerpilih;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblPendaftaran;
    // End of variables declaration                   
}