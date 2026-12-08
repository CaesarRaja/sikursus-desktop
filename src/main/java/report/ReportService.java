package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class ReportService {

    // 1. Method untuk PesertaFrame (Pertemuan sebelumnya)
    public static void tampilkanLaporanPeserta() {
        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/laporan_peserta.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException(
                        "File laporan_peserta.jasper tidak ditemukan di /report/");
            }

            JasperPrint print = JasperFillManager.fillReport(
                    reportStream,
                    new HashMap<>(),
                    conn
            );

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Data laporan peserta kosong.");
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Gagal mencetak laporan peserta: " + ex.getMessage());
        }
    }

    // 2. Method untuk Tahap 7: Cetak Laporan Pendaftaran berdasarkan ID terpilih
    public static void cetakPendaftaran(int idPendaftaran) {
        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/laporan_pendaftaran.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException(
                        "File laporan_pendaftaran.jasper tidak ditemukan di /report/");
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PENDAFTARAN", idPendaftaran);

            JasperPrint print = JasperFillManager.fillReport(
                    reportStream,
                    params,
                    conn
            );

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Data laporan pendaftaran tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Gagal mencetak laporan pendaftaran: " + ex.getMessage());
        }
    }

    // 3. Method untuk Tahap 8: Cetak Laporan Pembayaran berdasarkan rentang tanggal
    public static void cetakPembayaran(Date tanggalAwal, Date tanggalAkhir) {
        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/laporan_pembayaran.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException(
                        "File laporan_pembayaran.jasper tidak ditemukan di /report/");
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_TANGGAL_AWAL", tanggalAwal);
            params.put("P_TANGGAL_AKHIR", tanggalAkhir);

            JasperPrint print = JasperFillManager.fillReport(
                    reportStream,
                    params,
                    conn
            );

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Tidak ada transaksi pembayaran pada rentang tanggal tersebut.");
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Gagal mencetak laporan pembayaran: " + ex.getMessage());
        }
    }

    // 4. Method untuk UAS II: Cetak Kuitansi Per Pembayaran berdasarkan ID terpilih
    public static void cetakKuitansiPembayaran(int idPembayaran) {
        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/kuitansi_pembayaran.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException(
                        "File kuitansi_pembayaran.jasper tidak ditemukan di /report/");
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PEMBAYARAN", idPembayaran);

            JasperPrint print = JasperFillManager.fillReport(
                    reportStream,
                    params,
                    conn
            );

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Data kuitansi pembayaran tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Gagal mencetak kuitansi pembayaran: " + ex.getMessage());
        }
    }
}