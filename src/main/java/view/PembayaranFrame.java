package view;

import config.Database;
import dao.PembayaranDAO;
import java.awt.*;
import java.awt.event.*;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;
import report.ReportService;

public class PembayaranFrame extends JFrame {

    // Palet Warna Coklat Estetik
    private final Color DARK_BROWN = new Color(78, 52, 46);      // #4E342E
    private final Color MED_BROWN = new Color(121, 85, 72);      // #795548
    private final Color SOFT_BROWN = new Color(161, 136, 127);   // #A1887F
    private final Color CREAM_BG = new Color(245, 240, 236);     // #F5F0EC
    private final Color CARD_BG = new Color(255, 252, 249);      // #FFFCF9
    private final Color LATTE_BG = new Color(239, 235, 233);     // #EFEBE9
    private final Color GOLD_BTN = new Color(184, 134, 11);      // #B8860B

    private JTextField txtTanggalBayar, txtNominal;
    private JTextField txtTanggalAwal, txtTanggalAkhir;
    private JComboBox<String> cmbPendaftaran, cmbMetode, cmbStatus;
    private JTable tblPembayaran;
    private DefaultTableModel tableModel;
    private int selectedIdPembayaran = -1;

    public PembayaranFrame() {
        setTitle("Transaksi Pembayaran & Laporan Periode - SIKURSUS Desktop");
        setSize(940, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(CREAM_BG);
        setLayout(new BorderLayout(0, 10));

        initHeader();
        initMainContent();
        loadComboPendaftaran();
        loadTableData();
    }

    private void initHeader() {
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(DARK_BROWN);
        pnlHeader.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lblTitle = new JLabel("Transaksi Pembayaran Kursus", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);

        JButton btnKePendaftaran = createStyledButton("<- Menu Pendaftaran", MED_BROWN);
        btnKePendaftaran.addActionListener(e -> {
            new PendaftaranFrame().setVisible(true);
            this.dispose();
        });

        pnlHeader.add(lblTitle, BorderLayout.CENTER);
        pnlHeader.add(btnKePendaftaran, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);
    }

    private void initMainContent() {
        JPanel pnlWrapper = new JPanel();
        pnlWrapper.setLayout(new BoxLayout(pnlWrapper, BoxLayout.Y_AXIS));
        pnlWrapper.setBackground(CREAM_BG);
        pnlWrapper.setBorder(new EmptyBorder(5, 16, 16, 16));

        // ========================================================
        // 1. BAGIAN ATAS: INPUT PEMBAYARAN BARU
        // ========================================================
        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBackground(CARD_BG);
        pnlInput.setBorder(createBrownTitledBorder("Input Pembayaran Baru"));
        pnlInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 245));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbPendaftaran = new JComboBox<>();
        styleComboBox(cmbPendaftaran);

        txtTanggalBayar = createStyledTextField();
        txtTanggalBayar.setText(LocalDate.now().toString());

        txtNominal = createStyledTextField();
        txtNominal.setText("500000");

        cmbMetode = new JComboBox<>(new String[]{"Transfer Bank", "Transfer BNI", "QRIS", "Tunai", "Virtual Account"});
        cmbStatus = new JComboBox<>(new String[]{"LUNAS", "BELUM LUNAS", "DP"});
        styleComboBox(cmbMetode);
        styleComboBox(cmbStatus);

        addHorizontalRow(pnlInput, gbc, 0, "ID Pendaftaran", cmbPendaftaran);
        addHorizontalRow(pnlInput, gbc, 1, "Tanggal Bayar (YYYY-MM-DD)", txtTanggalBayar);
        addHorizontalRow(pnlInput, gbc, 2, "Nominal (Rp)", txtNominal);
        addHorizontalRow(pnlInput, gbc, 3, "Metode Bayar", cmbMetode);
        addHorizontalRow(pnlInput, gbc, 4, "Status", cmbStatus);

        // Baris Tombol Aksi sejajar dengan kolom input (kolom ke-1)
        JPanel pnlBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlBtnRow.setOpaque(false);

        JButton btnSimpan = createStyledButton("Simpan Pembayaran", DARK_BROWN);
        JButton btnUbah = createStyledButton("Ubah", MED_BROWN);
        JButton btnHapus = createStyledButton("Hapus", new Color(153, 51, 51));
        JButton btnReset = createStyledButton("Reset", SOFT_BROWN);
        JButton btnCetakKuitansi = createStyledButton("Cetak Kuitansi", GOLD_BTN);

        btnSimpan.addActionListener(e -> simpanData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());
        btnCetakKuitansi.addActionListener(this::btnCetakKuitansiActionPerformed);

        pnlBtnRow.add(btnSimpan);
        pnlBtnRow.add(btnUbah);
        pnlBtnRow.add(btnHapus);
        pnlBtnRow.add(btnReset);
        pnlBtnRow.add(btnCetakKuitansi);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 10, 6, 10);
        pnlInput.add(pnlBtnRow, gbc);

        // ========================================================
        // 2. BAGIAN TENGAH: CETAK LAPORAN PEMBAYARAN PER PERIODE
        // ========================================================
        JPanel pnlPeriode = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        pnlPeriode.setBackground(LATTE_BG);
        pnlPeriode.setBorder(createBrownTitledBorder("Cetak Laporan Pembayaran Per Periode (YYYY-MM-DD)"));
        pnlPeriode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));

        JLabel lblDari = new JLabel("Dari Tanggal:");
        lblDari.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblDari.setForeground(DARK_BROWN);

        txtTanggalAwal = createStyledTextField();
        txtTanggalAwal.setPreferredSize(new Dimension(130, 29));
        txtTanggalAwal.setText("2026-11-01");

        JLabel lblSampai = new JLabel("Sampai Tanggal:");
        lblSampai.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblSampai.setForeground(DARK_BROWN);

        txtTanggalAkhir = createStyledTextField();
        txtTanggalAkhir.setPreferredSize(new Dimension(130, 29));
        txtTanggalAkhir.setText("2026-11-30");

        JButton btnCetakPeriode = createStyledButton("Cetak Periode", GOLD_BTN);
        btnCetakPeriode.setPreferredSize(new Dimension(150, 30));
        btnCetakPeriode.addActionListener(e -> cetakPeriodeAction());

        pnlPeriode.add(lblDari);
        pnlPeriode.add(txtTanggalAwal);
        pnlPeriode.add(lblSampai);
        pnlPeriode.add(txtTanggalAkhir);
        pnlPeriode.add(btnCetakPeriode);

        // ========================================================
        // 3. BAGIAN BAWAH: RIWAYAT PEMBAYARAN (TABEL)
        // ========================================================
        JPanel pnlRiwayat = new JPanel(new BorderLayout());
        pnlRiwayat.setBackground(CARD_BG);
        pnlRiwayat.setBorder(createBrownTitledBorder("Riwayat Pembayaran"));

        String[] columns = {"ID", "Tanggal Bayar", "NIM", "Peserta", "Kursus", "Nominal", "Metode", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPembayaran = new JTable(tableModel);
        styleTable(tblPembayaran);

        tblPembayaran.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = tblPembayaran.getSelectedRow();
                if (selectedRow != -1) {
                    int modelRow = tblPembayaran.convertRowIndexToModel(selectedRow);
                    selectedIdPembayaran = Integer.parseInt(tableModel.getValueAt(modelRow, 0).toString());
                    txtTanggalBayar.setText(tableModel.getValueAt(modelRow, 1).toString());
                    String nimPeserta = tableModel.getValueAt(modelRow, 2).toString();
                    pilihItemComboByNim(cmbPendaftaran, nimPeserta);
                    txtNominal.setText(tableModel.getValueAt(modelRow, 5).toString());
                    cmbMetode.setSelectedItem(tableModel.getValueAt(modelRow, 6).toString());
                    cmbStatus.setSelectedItem(tableModel.getValueAt(modelRow, 7).toString());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblPembayaran);
        scrollPane.setBorder(new LineBorder(SOFT_BROWN, 1));
        pnlRiwayat.add(scrollPane, BorderLayout.CENTER);

        pnlWrapper.add(pnlInput);
        pnlWrapper.add(Box.createVerticalStrut(10));
        pnlWrapper.add(pnlPeriode);
        pnlWrapper.add(Box.createVerticalStrut(10));
        pnlWrapper.add(pnlRiwayat);

        add(pnlWrapper, BorderLayout.CENTER);
    }

    private void loadComboPendaftaran() {
        cmbPendaftaran.removeAllItems();
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama, krs.nama_kursus " +
                     "FROM pendaftaran p " +
                     "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta " +
                     "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas " +
                     "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus " +
                     "ORDER BY p.id_pendaftaran";
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                cmbPendaftaran.addItem(
                    rs.getInt("id_pendaftaran") + " - " +
                    rs.getString("nama") + " (" + rs.getString("nama_kursus") + ") [" + rs.getString("nim") + "]"
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pendaftaran: " + e.getMessage());
        }
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        String sql = "SELECT pb.id_pembayaran, pb.tanggal_bayar, ps.nim, ps.nama AS nama_peserta, " +
                     "krs.nama_kursus, pb.nominal, pb.metode, pb.status AS status_pembayaran " +
                     "FROM pembayaran pb " +
                     "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran " +
                     "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta " +
                     "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas " +
                     "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus " +
                     "ORDER BY pb.id_pembayaran ASC";

        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_pembayaran"),
                    rs.getDate("tanggal_bayar"),
                    rs.getString("nim"),
                    rs.getString("nama_peserta"),
                    rs.getString("nama_kursus"),
                    rs.getBigDecimal("nominal"),
                    rs.getString("metode"),
                    rs.getString("status_pembayaran")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat tabel pembayaran: " + e.getMessage());
        }
    }

    private void simpanData() {
        if (cmbPendaftaran.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih data pendaftaran terlebih dahulu!");
            return;
        }
        int idPendaftaran = Integer.parseInt(cmbPendaftaran.getSelectedItem().toString().split(" - ")[0]);
        String sql = "INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, java.sql.Date.valueOf(txtTanggalBayar.getText().trim()));
            ps.setBigDecimal(3, new BigDecimal(txtNominal.getText().trim()));
            ps.setString(4, cmbMetode.getSelectedItem().toString());
            ps.setString(5, cmbStatus.getSelectedItem().toString());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Pembayaran berhasil disimpan!");
            loadTableData();
            resetForm();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage());
        }
    }

    private void ubahData() {
        if (selectedIdPembayaran == -1) {
            JOptionPane.showMessageDialog(this, "Klik baris pada tabel Riwayat Pembayaran yang ingin diubah!");
            return;
        }
        int idPendaftaran = Integer.parseInt(cmbPendaftaran.getSelectedItem().toString().split(" - ")[0]);
        String sql = "UPDATE pembayaran SET id_pendaftaran=?, tanggal_bayar=?, nominal=?, metode=?, status=? WHERE id_pembayaran=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, java.sql.Date.valueOf(txtTanggalBayar.getText().trim()));
            ps.setBigDecimal(3, new BigDecimal(txtNominal.getText().trim()));
            ps.setString(4, cmbMetode.getSelectedItem().toString());
            ps.setString(5, cmbStatus.getSelectedItem().toString());
            ps.setInt(6, selectedIdPembayaran);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Pembayaran berhasil diubah!");
            loadTableData();
            resetForm();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah: " + e.getMessage());
        }
    }

    private void hapusData() {
        if (selectedIdPembayaran == -1) {
            JOptionPane.showMessageDialog(this, "Klik baris pada tabel Riwayat Pembayaran yang ingin dihapus!");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin hapus pembayaran ID #" + selectedIdPembayaran + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM pembayaran WHERE id_pembayaran=?")) {
            ps.setInt(1, selectedIdPembayaran);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Pembayaran berhasil dihapus!");
            loadTableData();
            resetForm();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus: " + e.getMessage());
        }
    }

    private void cetakPeriodeAction() {
        String strAwal = txtTanggalAwal.getText().trim();
        String strAkhir = txtTanggalAkhir.getText().trim();

        if (strAwal.isEmpty() || strAkhir.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal awal dan tanggal akhir tidak boleh kosong!");
            return;
        }

        try {
            java.sql.Date tanggalAwal = java.sql.Date.valueOf(strAwal);
            java.sql.Date tanggalAkhir = java.sql.Date.valueOf(strAkhir);

            if (tanggalAwal.after(tanggalAkhir)) {
                JOptionPane.showMessageDialog(this, "Tanggal awal tidak boleh setelah tanggal akhir!");
                return;
            }

            ReportService.cetakPembayaran(tanggalAwal, tanggalAkhir);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-MM-dd (contoh: 2026-11-01).");
        }
    }

    private void btnCetakKuitansiActionPerformed(ActionEvent evt) {
        cetakKuitansi();
    }

    private void cetakKuitansi() {
        int selectedRow = tblPembayaran.getSelectedRow();
        int idPembayaran = -1;

        if (selectedRow != -1) {
            int modelRow = tblPembayaran.convertRowIndexToModel(selectedRow);
            Object nilaiId = tableModel.getValueAt(modelRow, 0);
            if (nilaiId != null) {
                try {
                    idPembayaran = Integer.parseInt(nilaiId.toString().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Format ID pembayaran tidak sesuai: " + nilaiId,
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }
            }
        } else if (selectedIdPembayaran != -1) {
            idPembayaran = selectedIdPembayaran;
        }

        if (idPembayaran == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih satu data pembayaran pada tabel terlebih dahulu.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        PembayaranDAO pembayaranDAO = new PembayaranDAO();
        if (!pembayaranDAO.isPembayaranExists(idPembayaran)) {
            JOptionPane.showMessageDialog(
                this,
                "Data pembayaran dengan ID " + idPembayaran + " tidak ditemukan.",
                "Info",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        try (Connection conn = Database.getConnection();
             InputStream reportStream = getClass().getResourceAsStream("/report/kuitansi_pembayaran.jasper")) {

            if (reportStream == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "File /report/kuitansi_pembayaran.jasper tidak ditemukan.",
                    "Error Report",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PEMBAYARAN", idPembayaran);

            JasperPrint jasperPrint = JasperFillManager.fillReport(reportStream, params, conn);

            if (jasperPrint.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Kuitansi kosong untuk ID pembayaran " + idPembayaran + ".",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            JasperViewer.viewReport(jasperPrint, false);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this,
                "Gagal mencetak kuitansi: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void resetForm() {
        selectedIdPembayaran = -1;
        txtTanggalBayar.setText(LocalDate.now().toString());
        txtNominal.setText("500000");
        if (cmbPendaftaran.getItemCount() > 0) cmbPendaftaran.setSelectedIndex(0);
        cmbMetode.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        tblPembayaran.clearSelection();
    }

    private void addHorizontalRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(DARK_BROWN);
        lbl.setPreferredSize(new Dimension(210, 26));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private TitledBorder createBrownTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                new LineBorder(SOFT_BROWN, 1, true),
                " " + title + " ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12),
                DARK_BROWN
        );
        return border;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tf.setPreferredSize(new Dimension(0, 28));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(SOFT_BROWN, 1, true),
                new EmptyBorder(3, 8, 3, 8)
        ));
        return tf;
    }

    private void styleComboBox(JComboBox<String> cmb) {
        cmb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cmb.setPreferredSize(new Dimension(0, 28));
        cmb.setBackground(Color.WHITE);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 16, 7, 16));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setSelectionBackground(new Color(215, 204, 200));
        table.setSelectionForeground(DARK_BROWN);
        table.setGridColor(new Color(220, 210, 205));
        table.setShowGrid(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(DARK_BROWN);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 30));
        table.getColumnModel().getColumn(0).setMaxWidth(45);
    }

    private void pilihItemComboByNim(JComboBox<String> cmb, String nim) {
        for (int i = 0; i < cmb.getItemCount(); i++) {
            if (cmb.getItemAt(i).contains("[" + nim + "]")) {
                cmb.setSelectedIndex(i);
                break;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PembayaranFrame().setVisible(true));
    }
}
