package view;

import dao.KehadiranDAO;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Kehadiran;
import model.PendaftaranItem;

/** Modul Kehadiran: mencatat kehadiran peserta pada setiap pertemuan kelas. */
public class KehadiranFrame extends JFrame {

    private final Color DARK_BROWN = new Color(78, 52, 46);
    private final Color MED_BROWN = new Color(121, 85, 72);
    private final Color SOFT_BROWN = new Color(161, 136, 127);
    private final Color CREAM_BG = new Color(245, 240, 236);
    private final Color CARD_BG = new Color(255, 252, 249);
    private final Color DANGER = new Color(153, 51, 51);

    private final KehadiranDAO dao = new KehadiranDAO();
    private final List<Kehadiran> dataTabel = new ArrayList<>();

    private JComboBox<PendaftaranItem> cmbPendaftaran;
    private JSpinner spnPertemuan;
    private JTextField txtTanggal, txtKeterangan, txtCari;
    private JComboBox<String> cmbStatus;
    private JTable tblKehadiran;
    private DefaultTableModel tableModel;
    private int selectedId = -1;
    private boolean sedangIsiForm = false;

    public KehadiranFrame() {
        setTitle("Kehadiran Peserta - SIKURSUS Desktop");
        setSize(960, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(CREAM_BG);
        setLayout(new BorderLayout(0, 10));

        initHeader();
        initContent();
        muatPendaftaran();
        muatTabel(null);
    }

    // ------------------------------------------------------------------ UI

    private void initHeader() {
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(DARK_BROWN);
        pnlHeader.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lblTitle = new JLabel("Kehadiran Peserta per Pertemuan", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle, BorderLayout.CENTER);
        add(pnlHeader, BorderLayout.NORTH);
    }

    private void initContent() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setBackground(CREAM_BG);
        wrapper.setBorder(new EmptyBorder(5, 16, 16, 16));

        // ---- Form input
        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBackground(CARD_BG);
        pnlInput.setBorder(brownBorder("Form Kehadiran"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbPendaftaran = new JComboBox<>();
        cmbPendaftaran.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cmbPendaftaran.setPreferredSize(new Dimension(0, 28));
        cmbPendaftaran.setBackground(Color.WHITE);

        spnPertemuan = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        spnPertemuan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        spnPertemuan.setPreferredSize(new Dimension(0, 28));

        txtTanggal = styledField();
        txtTanggal.setText(LocalDate.now().toString());

        cmbStatus = new JComboBox<>(Kehadiran.STATUS);
        cmbStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cmbStatus.setPreferredSize(new Dimension(0, 28));
        cmbStatus.setBackground(Color.WHITE);

        txtKeterangan = styledField();

        addRow(pnlInput, gbc, 0, "Peserta / Pendaftaran", cmbPendaftaran);
        addRow(pnlInput, gbc, 1, "Pertemuan ke-", spnPertemuan);
        addRow(pnlInput, gbc, 2, "Tanggal (YYYY-MM-DD)", txtTanggal);
        addRow(pnlInput, gbc, 3, "Status", cmbStatus);
        addRow(pnlInput, gbc, 4, "Keterangan", txtKeterangan);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlBtn.setOpaque(false);
        JButton btnSimpan = styledButton("Simpan", DARK_BROWN);
        JButton btnUbah = styledButton("Ubah", MED_BROWN);
        JButton btnHapus = styledButton("Hapus", DANGER);
        JButton btnReset = styledButton("Reset", SOFT_BROWN);
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());
        pnlBtn.add(btnSimpan);
        pnlBtn.add(btnUbah);
        pnlBtn.add(btnHapus);
        pnlBtn.add(btnReset);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 10, 6, 10);
        pnlInput.add(pnlBtn, gbc);

        // ---- Tabel + pencarian
        JPanel pnlTabel = new JPanel(new BorderLayout(0, 6));
        pnlTabel.setBackground(CARD_BG);
        pnlTabel.setBorder(brownBorder("Riwayat Kehadiran"));

        JPanel pnlCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnlCari.setOpaque(false);
        JLabel lblCari = new JLabel("Cari (NIM / nama / kelas / status):");
        lblCari.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblCari.setForeground(DARK_BROWN);
        txtCari = styledField();
        txtCari.setPreferredSize(new Dimension(220, 28));
        JButton btnCari = styledButton("Cari", MED_BROWN);
        JButton btnSemua = styledButton("Tampilkan Semua", SOFT_BROWN);
        btnCari.addActionListener(e -> muatTabel(txtCari.getText().trim()));
        txtCari.addActionListener(e -> muatTabel(txtCari.getText().trim()));
        btnSemua.addActionListener(e -> { txtCari.setText(""); muatTabel(null); });
        pnlCari.add(lblCari);
        pnlCari.add(txtCari);
        pnlCari.add(btnCari);
        pnlCari.add(btnSemua);

        String[] kolom = {"ID", "NIM", "Peserta", "Kelas", "Pertemuan", "Tanggal", "Status", "Keterangan"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKehadiran = new JTable(tableModel);
        styleTable(tblKehadiran);
        tblKehadiran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKehadiran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangIsiForm) isiFormDariTabel();
        });

        JScrollPane scroll = new JScrollPane(tblKehadiran);
        scroll.setBorder(new LineBorder(SOFT_BROWN, 1));
        pnlTabel.add(pnlCari, BorderLayout.NORTH);
        pnlTabel.add(scroll, BorderLayout.CENTER);

        wrapper.add(pnlInput, BorderLayout.NORTH);
        wrapper.add(pnlTabel, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------ Data

    private void muatPendaftaran() {
        cmbPendaftaran.removeAllItems();
        try {
            for (PendaftaranItem item : dao.getPendaftaranItems()) {
                cmbPendaftaran.addItem(item);
            }
        } catch (SQLException e) {
            error("Gagal memuat data pendaftaran: " + e.getMessage());
        }
    }

    private void muatTabel(String keyword) {
        tableModel.setRowCount(0);
        dataTabel.clear();
        try {
            List<Kehadiran> list = (keyword == null || keyword.isEmpty()) ? dao.getAll() : dao.search(keyword);
            for (Kehadiran k : list) {
                dataTabel.add(k);
                tableModel.addRow(new Object[]{
                    k.getIdKehadiran(), k.getNim(), k.getNamaPeserta(), k.getNamaKelas(),
                    k.getPertemuan(), k.getTanggal(), k.getStatus(),
                    k.getKeterangan() == null ? "" : k.getKeterangan()
                });
            }
        } catch (SQLException e) {
            error("Gagal memuat data kehadiran: " + e.getMessage());
        }
    }

    private void isiFormDariTabel() {
        int row = tblKehadiran.getSelectedRow();
        if (row == -1) return;
        Kehadiran k = dataTabel.get(tblKehadiran.convertRowIndexToModel(row));
        selectedId = k.getIdKehadiran();
        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {
            if (cmbPendaftaran.getItemAt(i).getIdPendaftaran() == k.getIdPendaftaran()) {
                cmbPendaftaran.setSelectedIndex(i);
                break;
            }
        }
        spnPertemuan.setValue(k.getPertemuan());
        txtTanggal.setText(k.getTanggal().toString());
        cmbStatus.setSelectedItem(k.getStatus());
        txtKeterangan.setText(k.getKeterangan() == null ? "" : k.getKeterangan());
    }

    // ---------------------------------------------------------- Aksi

    /** Validasi form, kembalikan objek Kehadiran atau null bila tidak valid. */
    private Kehadiran bacaForm() {
        PendaftaranItem item = (PendaftaranItem) cmbPendaftaran.getSelectedItem();
        if (item == null) {
            peringatan("Pilih peserta/pendaftaran terlebih dahulu!");
            return null;
        }
        int pertemuan = (Integer) spnPertemuan.getValue();
        if (pertemuan < 1) {
            peringatan("Pertemuan harus lebih dari 0!");
            return null;
        }
        String strTanggal = txtTanggal.getText().trim();
        if (strTanggal.isEmpty()) {
            peringatan("Tanggal tidak boleh kosong!");
            return null;
        }
        Date tanggal;
        try {
            tanggal = Date.valueOf(strTanggal);
        } catch (IllegalArgumentException ex) {
            peringatan("Format tanggal harus yyyy-MM-dd (contoh: 2026-11-10).");
            return null;
        }
        String ket = txtKeterangan.getText().trim();
        return new Kehadiran(item.getIdPendaftaran(), pertemuan, tanggal,
                cmbStatus.getSelectedItem().toString(), ket.isEmpty() ? null : ket);
    }

    private void simpan() {
        Kehadiran k = bacaForm();
        if (k == null) return;
        try {
            if (dao.isDuplicate(k.getIdPendaftaran(), k.getPertemuan(), 0)) {
                peringatan("Kehadiran peserta ini pada pertemuan " + k.getPertemuan() + " sudah tercatat.\n"
                        + "Pilih barisnya di tabel lalu klik Ubah jika ingin mengoreksi.");
                return;
            }
            dao.insert(k);
            info("Data kehadiran berhasil disimpan!");
            muatTabel(txtCari.getText().trim());
            reset();
        } catch (SQLException e) {
            error("Gagal menyimpan: " + e.getMessage());
        }
    }

    private void ubah() {
        if (selectedId == -1) {
            peringatan("Klik baris pada tabel yang ingin diubah!");
            return;
        }
        Kehadiran k = bacaForm();
        if (k == null) return;
        k.setIdKehadiran(selectedId);
        try {
            if (dao.isDuplicate(k.getIdPendaftaran(), k.getPertemuan(), selectedId)) {
                peringatan("Peserta ini sudah punya catatan kehadiran pada pertemuan " + k.getPertemuan() + ".");
                return;
            }
            dao.update(k);
            info("Data kehadiran berhasil diubah!");
            muatTabel(txtCari.getText().trim());
            reset();
        } catch (SQLException e) {
            error("Gagal mengubah: " + e.getMessage());
        }
    }

    private void hapus() {
        if (selectedId == -1) {
            peringatan("Klik baris pada tabel yang ingin dihapus!");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Yakin hapus data kehadiran ID #" + selectedId + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(selectedId);
            info("Data kehadiran berhasil dihapus!");
            muatTabel(txtCari.getText().trim());
            reset();
        } catch (SQLException e) {
            error("Gagal menghapus: " + e.getMessage());
        }
    }

    private void reset() {
        sedangIsiForm = true;
        try {
            selectedId = -1;
            if (cmbPendaftaran.getItemCount() > 0) cmbPendaftaran.setSelectedIndex(0);
            spnPertemuan.setValue(1);
            txtTanggal.setText(LocalDate.now().toString());
            cmbStatus.setSelectedIndex(0);
            txtKeterangan.setText("");
            tblKehadiran.clearSelection();
        } finally {
            sedangIsiForm = false;
        }
    }

    // ------------------------------------------------------ Util tampilan

    private void info(String msg) { JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE); }
    private void peringatan(String msg) { JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE); }
    private void error(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(DARK_BROWN);
        lbl.setPreferredSize(new Dimension(190, 26));
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private TitledBorder brownBorder(String title) {
        return BorderFactory.createTitledBorder(new LineBorder(SOFT_BROWN, 1, true), " " + title + " ",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12), DARK_BROWN);
    }

    private JTextField styledField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tf.setPreferredSize(new Dimension(0, 28));
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(SOFT_BROWN, 1, true), new EmptyBorder(3, 8, 3, 8)));
        return tf;
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bg);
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
        JTableHeader header = table.getTableHeader();
        header.setBackground(DARK_BROWN);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 30));
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getColumnModel().getColumn(4).setMaxWidth(80);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KehadiranFrame().setVisible(true));
    }
}
