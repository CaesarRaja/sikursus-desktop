package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class ReportService {

    // 1. Method untuk PesertaFrame & DashboardFrame: Cetak Semua Laporan Peserta
    public static void tampilkanLaporanPeserta() {
        try (Connection conn = Database.getConnection();
             InputStream jrxmlStream = ReportService.class
                     .getResourceAsStream("/report/laporan_peserta.jrxml")) {

            if (jrxmlStream == null) {
                throw new IllegalStateException(
                        "File laporan_peserta.jrxml tidak ditemukan di /report/");
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

            JasperPrint print = JasperFillManager.fillReport(
                    jasperReport,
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

    // 2A. Method untuk PendaftaranFrame: Cetak Laporan Pendaftaran berdasarkan ID terpilih
    public static void cetakPendaftaran(int idPendaftaran) {
        try (Connection conn = Database.getConnection();
             InputStream jrxmlStream = ReportService.class
                     .getResourceAsStream("/report/laporan_pendaftaran.jrxml")) {

            if (jrxmlStream == null) {
                throw new IllegalStateException(
                        "File laporan_pendaftaran.jrxml tidak ditemukan di /report/");
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PENDAFTARAN", idPendaftaran);

            JasperPrint print = JasperFillManager.fillReport(
                    jasperReport,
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

    // 2B. Method tambahan untuk DashboardFrame: Cetak Semua Laporan Pendaftaran
    public static void tampilkanSemuaLaporanPendaftaran() {
        try (Connection conn = Database.getConnection();
             InputStream jrxmlStream = ReportService.class
                     .getResourceAsStream("/report/laporan_pendaftaran.jrxml")) {

            if (jrxmlStream == null) {
                throw new IllegalStateException(
                        "File laporan_pendaftaran.jrxml tidak ditemukan di /report/");
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PENDAFTARAN", null);

            JasperPrint print = JasperFillManager.fillReport(
                    jasperReport,
                    params,
                    conn
            );

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Data laporan pendaftaran kosong.");
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Gagal mencetak laporan pendaftaran: " + ex.getMessage());
        }
    }

    // 3. Method untuk PembayaranFrame: Cetak Laporan Pembayaran berdasarkan rentang tanggal
    public static void cetakPembayaran(Date tanggalAwal, Date tanggalAkhir) {
        try (Connection conn = Database.getConnection();
             InputStream jrxmlStream = ReportService.class
                     .getResourceAsStream("/report/laporan_pembayaran.jrxml")) {

            if (jrxmlStream == null) {
                throw new IllegalStateException(
                        "File laporan_pembayaran.jrxml tidak ditemukan di /report/");
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

            Map<String, Object> params = new HashMap<>();
            params.put("P_TANGGAL_AWAL", tanggalAwal);
            params.put("P_TANGGAL_AKHIR", tanggalAkhir);

            JasperPrint print = JasperFillManager.fillReport(
                    jasperReport,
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

    // 4. Method untuk PembayaranFrame: Cetak Kuitansi Per Pembayaran berdasarkan ID terpilih
    public static void cetakKuitansiPembayaran(int idPembayaran) {
        try (Connection conn = Database.getConnection();
             InputStream jrxmlStream = ReportService.class
                     .getResourceAsStream("/report/kuitansi_pembayaran.jrxml")) {

            if (jrxmlStream == null) {
                throw new IllegalStateException(
                        "File kuitansi_pembayaran.jrxml tidak ditemukan di /report/");
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PEMBAYARAN", idPembayaran);

            JasperPrint print = JasperFillManager.fillReport(
                    jasperReport,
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