package view;

import Model.User;
import dao.UserDAO;
import java.awt.*;
import java.io.File;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import util.PasswordUtil;
import util.UserSession;

public class ProfilSayaFrame extends JFrame {

    private static final Color BG_BROWN_SOFT = new Color(239, 231, 222);
    private static final Color CARD_BROWN = new Color(248, 243, 237);
    private static final Color BANNER_BROWN = new Color(111, 78, 55);
    private static final Color AVATAR_CARAMEL = new Color(166, 124, 82);
    private static final Color BTN_BROWN_PRIMARY = new Color(92, 61, 40);
    private static final Color BTN_BROWN_SECONDARY = new Color(156, 122, 94);
    private static final Color TEXT_ESPRESSO = new Color(45, 29, 18);
    private static final Color TEXT_STATUS = new Color(58, 122, 68);
    private static final Color BORDER_BROWN = new Color(196, 172, 150);

    private JLabel lblUsername, lblRole, lblStatusAkun;
    private AvatarBadgePanel avatarPanel;
    private JTextField txtNamaLengkap, txtEmail, txtNoHp, txtFotoProfil;
    private JPasswordField txtPasswordLama, txtPasswordBaru, txtKonfirmasiPassword;
    private JButton btnPilihFoto, btnSimpanPerubahan, btnGantiPassword;

    private boolean showLama = false;
    private boolean showBaru = false;
    private boolean showKonfirmasi = false;

    private final UserDAO userDAO = new UserDAO();
    private User userAktif;

    public ProfilSayaFrame() {
        setTitle("Profil Saya - SIKURSUS Desktop");
        setSize(900, 740);
        setMinimumSize(new Dimension(760, 660));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        muatDataDariSession();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_BROWN_SOFT);
        setContentPane(root);

        // Banner Atas
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(BANNER_BROWN);
        banner.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel lblTitle = new JLabel("Profil Saya");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Kelola data akun yang sedang login");
        lblSub.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblSub.setForeground(new Color(243, 232, 220));

        banner.add(lblTitle, BorderLayout.WEST);
        banner.add(lblSub, BorderLayout.EAST);
        root.add(banner, BorderLayout.NORTH);

        // Konten Utama
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setBackground(BG_BROWN_SOFT);
        body.setBorder(new EmptyBorder(18, 18, 18, 18));

        // Kolom Kiri: Avatar & Tombol Pilih Foto
        JPanel leftCard = new JPanel(new GridBagLayout());
        leftCard.setBackground(CARD_BROWN);
        leftCard.setPreferredSize(new Dimension(235, 0));
        leftCard.setBorder(BorderFactory.createLineBorder(BORDER_BROWN, 1));

        GridBagConstraints leftGbc = new GridBagConstraints();
        leftGbc.gridx = 0;
        leftGbc.gridy = 0;
        leftGbc.insets = new Insets(10, 10, 18, 10);

        avatarPanel = new AvatarBadgePanel();
        leftCard.add(avatarPanel, leftGbc);

        txtFotoProfil = new JTextField();
        txtFotoProfil.setVisible(false);

        btnPilihFoto = new JButton("Pilih Foto...");
        btnPilihFoto.setPreferredSize(new Dimension(135, 34));
        btnPilihFoto.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnPilihFoto.setBackground(BTN_BROWN_PRIMARY);
        btnPilihFoto.setForeground(Color.WHITE);
        btnPilihFoto.setFocusPainted(false);
        btnPilihFoto.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPilihFoto.addActionListener(e -> pilihFoto());

        leftGbc.gridy = 1;
        leftGbc.insets = new Insets(4, 10, 10, 10);
        leftCard.add(btnPilihFoto, leftGbc);

        body.add(leftCard, BorderLayout.WEST);

        // Kolom Kanan: 3 Section TitledBorder
        JPanel rightColumn = new JPanel();
        rightColumn.setLayout(new BoxLayout(rightColumn, BoxLayout.Y_AXIS));
        rightColumn.setBackground(BG_BROWN_SOFT);

        rightColumn.add(buildInformasiAkunPanel());
        rightColumn.add(Box.createVerticalStrut(14));
        rightColumn.add(buildEditProfilPanel());
        rightColumn.add(Box.createVerticalStrut(14));
        rightColumn.add(buildGantiPasswordPanel());

        body.add(rightColumn, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
    }

    private JPanel buildInformasiAkunPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BROWN);
        panel.setBorder(createSectionBorder("Informasi Akun"));

        lblUsername = new JLabel("-");
        lblUsername.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblUsername.setForeground(TEXT_ESPRESSO);

        lblRole = new JLabel("-");
        lblRole.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblRole.setForeground(TEXT_ESPRESSO);

        lblStatusAkun = new JLabel("-");
        lblStatusAkun.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblStatusAkun.setForeground(TEXT_STATUS);

        addRow(panel, 0, "Username", lblUsername);
        addRow(panel, 1, "Role", lblRole);
        addRow(panel, 2, "Status Akun", lblStatusAkun);

        return panel;
    }

    private JPanel buildEditProfilPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BROWN);
        panel.setBorder(createSectionBorder("Edit Profil"));

        txtNamaLengkap = createStyledTextField();
        txtEmail = createStyledTextField();
        txtNoHp = createStyledTextField();

        addRow(panel, 0, "Nama Lengkap", txtNamaLengkap);
        addRow(panel, 1, "Email", txtEmail);
        addRow(panel, 2, "No. HP", txtNoHp);

        btnSimpanPerubahan = new JButton("Simpan Perubahan");
        btnSimpanPerubahan.setPreferredSize(new Dimension(175, 36));
        btnSimpanPerubahan.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSimpanPerubahan.setBackground(BTN_BROWN_PRIMARY);
        btnSimpanPerubahan.setForeground(Color.WHITE);
        btnSimpanPerubahan.setFocusPainted(false);
        btnSimpanPerubahan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSimpanPerubahan.addActionListener(e -> simpanPerubahanProfil());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(12, 6, 4, 6);
        panel.add(btnSimpanPerubahan, gbc);

        return panel;
    }

    private JPanel buildGantiPasswordPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BROWN);
        panel.setBorder(createSectionBorder("Ganti Password"));

        txtPasswordLama = new JPasswordField();
        txtPasswordBaru = new JPasswordField();
        txtKonfirmasiPassword = new JPasswordField();

        char defaultEcho = txtPasswordLama.getEchoChar();

        JButton btnEyeLama = LoginFrame.createEyeToggleButton(() -> {
            showLama = !showLama;
            txtPasswordLama.setEchoChar(showLama ? (char) 0 : defaultEcho);
        }, () -> showLama);

        JButton btnEyeBaru = LoginFrame.createEyeToggleButton(() -> {
            showBaru = !showBaru;
            txtPasswordBaru.setEchoChar(showBaru ? (char) 0 : defaultEcho);
        }, () -> showBaru);

        JButton btnEyeKonf = LoginFrame.createEyeToggleButton(() -> {
            showKonfirmasi = !showKonfirmasi;
            txtKonfirmasiPassword.setEchoChar(showKonfirmasi ? (char) 0 : defaultEcho);
        }, () -> showKonfirmasi);

        addRow(panel, 0, "Password Lama", wrapPasswordField(txtPasswordLama, btnEyeLama));
        addRow(panel, 1, "Password Baru", wrapPasswordField(txtPasswordBaru, btnEyeBaru));
        addRow(panel, 2, "Konfirmasi Password Baru", wrapPasswordField(txtKonfirmasiPassword, btnEyeKonf));

        btnGantiPassword = new JButton("Ganti Password");
        btnGantiPassword.setPreferredSize(new Dimension(175, 36));
        btnGantiPassword.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnGantiPassword.setBackground(BTN_BROWN_SECONDARY);
        btnGantiPassword.setForeground(Color.WHITE);
        btnGantiPassword.setFocusPainted(false);
        btnGantiPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGantiPassword.addActionListener(e -> gantiPassword());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(12, 6, 4, 6);
        panel.add(btnGantiPassword, gbc);

        return panel;
    }

    private TitledBorder createSectionBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_BROWN, 1),
                title
        );
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
        border.setTitleColor(TEXT_ESPRESSO);
        return border;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setBackground(Color.WHITE);
        tf.setForeground(TEXT_ESPRESSO);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BROWN, 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }

    private JPanel wrapPasswordField(JPasswordField pf, JButton toggleBtn) {
        pf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pf.setBackground(Color.WHITE);
        pf.setForeground(TEXT_ESPRESSO);
        pf.setBorder(new EmptyBorder(5, 8, 5, 8));

        JPanel box = new JPanel(new BorderLayout(0, 0));
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createLineBorder(BORDER_BROWN, 1));
        box.add(pf, BorderLayout.CENTER);
        box.add(toggleBtn, BorderLayout.EAST);
        return box;
    }

    private void addRow(JPanel panel, int row, String labelText, Component field) {
        GridBagConstraints labelGbc = new GridBagConstraints();
        labelGbc.gridx = 0;
        labelGbc.gridy = row;
        labelGbc.anchor = GridBagConstraints.WEST;
        labelGbc.insets = new Insets(6, 12, 6, 18);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(TEXT_ESPRESSO);
        panel.add(lbl, labelGbc);

        GridBagConstraints fieldGbc = new GridBagConstraints();
        fieldGbc.gridx = 1;
        fieldGbc.gridy = row;
        fieldGbc.weightx = 1.0;
        fieldGbc.fill = GridBagConstraints.HORIZONTAL;
        fieldGbc.insets = new Insets(6, 6, 6, 12);
        panel.add(field, fieldGbc);
    }

    private void muatDataDariSession() {
        String usernameLogin = UserSession.getUsername();
        if (usernameLogin == null || usernameLogin.isBlank()) {
            JOptionPane.showMessageDialog(this, "Session user tidak aktif. Silakan login terlebih dahulu.");
            dispose();
            return;
        }

        try {
            userAktif = userDAO.getProfilByUsername(usernameLogin);
            if (userAktif != null) {
                lblUsername.setText(nvl(userAktif.getUsername()));
                lblRole.setText(nvl(userAktif.getRole()));
                lblStatusAkun.setText(userAktif.getStatusAkunText());
                txtNamaLengkap.setText(nvl(userAktif.getNamaLengkap()));
                txtEmail.setText(nvl(userAktif.getEmail()));
                txtNoHp.setText(nvl(userAktif.getNoHp()));
                txtFotoProfil.setText(nvl(userAktif.getFotoProfil()));
                tampilkanFoto(userAktif.getFotoProfil(), userAktif.getUsername());
            } else {
                JOptionPane.showMessageDialog(this, "Data profil user tidak ditemukan di database.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat profil: " + ex.getMessage());
        }
    }

    private void pilihFoto() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            txtFotoProfil.setText(file.getAbsolutePath());
            String nama = (userAktif != null) ? userAktif.getUsername() : lblUsername.getText();
            tampilkanFoto(file.getAbsolutePath(), nama);
        }
    }

    private void tampilkanFoto(String path, String username) {
        String initial = (username != null && !username.isBlank())
                ? username.substring(0, 1).toUpperCase()
                : "U";
        avatarPanel.setInitial(initial);

        if (path != null && !path.isBlank() && new File(path).exists()) {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            avatarPanel.setPhoto(img);
        } else {
            avatarPanel.setPhoto(null);
        }
    }

    private void simpanPerubahanProfil() {
        if (userAktif == null) return;

        userAktif.setNamaLengkap(txtNamaLengkap.getText().trim());
        userAktif.setEmail(txtEmail.getText().trim());
        userAktif.setNoHp(txtNoHp.getText().trim());
        userAktif.setFotoProfil(txtFotoProfil.getText().trim());

        try {
            if (userDAO.updateProfil(userAktif)) {
                UserSession.setCurrentUser(userAktif);
                JOptionPane.showMessageDialog(this, "Profil berhasil disimpan ke database.");
                muatDataDariSession();
            } else {
                JOptionPane.showMessageDialog(this, "Perubahan profil tidak tersimpan.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan profil: " + ex.getMessage());
        }
    }

    private void gantiPassword() {
        if (userAktif == null) return;

        char[] rawLama = txtPasswordLama.getPassword();
        char[] rawBaru = txtPasswordBaru.getPassword();
        char[] rawKonfirmasi = txtKonfirmasiPassword.getPassword();

        String passLama = new String(rawLama);
        String passBaru = new String(rawBaru);
        String konfirmasi = new String(rawKonfirmasi);

        try {
            User dataTerbaru = userDAO.getProfilByUsername(userAktif.getUsername());
            String hashLamaDiDb = (dataTerbaru != null) ? dataTerbaru.getPassword() : userAktif.getPassword();

            if (!PasswordUtil.verifyPassword(passLama, hashLamaDiDb)) {
                JOptionPane.showMessageDialog(this, "Password lama salah.");
                return;
            }

            if (passBaru.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password baru tidak boleh kosong.");
                return;
            }
            if (!passBaru.equals(konfirmasi)) {
                JOptionPane.showMessageDialog(this, "Konfirmasi password baru tidak sama.");
                return;
            }
            if (passBaru.equals(passLama)) {
                JOptionPane.showMessageDialog(this, "Password baru tidak boleh sama dengan password lama.");
                return;
            }

            String hashBaru = PasswordUtil.hashPassword(passBaru);
            if (userDAO.updatePassword(userAktif.getUsername(), hashBaru)) {
                userAktif.setPassword(hashBaru);
                UserSession.setCurrentUser(userAktif);
                txtPasswordLama.setText("");
                txtPasswordBaru.setText("");
                txtKonfirmasiPassword.setText("");
                JOptionPane.showMessageDialog(this, "Password berhasil diperbarui.");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui password.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Terjadi kesalahan saat ganti password: " + ex.getMessage());
        } finally {
            Arrays.fill(rawLama, '\0');
            Arrays.fill(rawBaru, '\0');
            Arrays.fill(rawKonfirmasi, '\0');
        }
    }

    private String nvl(String val) {
        return val == null ? "" : val;
    }

    private static class AvatarBadgePanel extends JPanel {
        private String initial = "U";
        private Image photo;

        AvatarBadgePanel() {
            setPreferredSize(new Dimension(156, 156));
            setOpaque(false);
        }

        void setInitial(String initial) {
            this.initial = initial;
            repaint();
        }

        void setPhoto(Image photo) {
            this.photo = photo;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 6;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            Shape clip = new java.awt.geom.Ellipse2D.Float(x, y, size, size);
            g2.setColor(AVATAR_CARAMEL);
            g2.fill(clip);

            if (photo != null) {
                g2.setClip(clip);
                g2.drawImage(photo, x, y, size, size, this);
                g2.setClip(null);
            } else {
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 58));
                FontMetrics fm = g2.getFontMetrics();
                int tx = x + (size - fm.stringWidth(initial)) / 2;
                int ty = y + ((size - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(initial, tx, ty);
            }

            g2.dispose();
        }
    }
}