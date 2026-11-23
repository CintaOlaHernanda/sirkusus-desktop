package report;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class ReportService {

    public void cetakLaporanPeserta() {
        String url = "jdbc:mysql://localhost:3306/db_sikursus";
        String user = "root";
        String password = "";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             InputStream reportStream = getClass().getResourceAsStream("/report/laporan_peserta.jasper")) {

            if (reportStream == null) {
                JOptionPane.showMessageDialog(null, "File /report/laporan_peserta.jasper tidak ditemukan!");
                return;
            }

            JasperPrint jasperPrint = JasperFillManager.fillReport(reportStream, null, conn);
            JasperViewer.viewReport(jasperPrint, false);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal mencetak laporan: " + e.getMessage());
            e.printStackTrace();
        }
    }
}