package view;

import Model.User;
import dao.UserDAO;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import util.UserSession;

public class LoginFrame extends JFrame {

    private static final Color BG_CREAM = new Color(252, 249, 234);
    private static final Color CARD_CREAM = new Color(254, 252, 241);
    private static final Color BANNER_GOLD = new Color(243, 198, 56);
    private static final Color BTN_GOLD = new Color(240, 192, 48);
    private static final Color BTN_TAUPE = new Color(142, 126, 114);
    private static final Color TEXT_DARK = new Color(46, 38, 28);
    private static final Color TEXT_MUTED = new Color(120, 108, 92);
    private static final Color BORDER_WARM = new Color(226, 214, 178);

    private final UserDAO userDAO = new UserDAO();

    private JTextField txtUsername;
    private JPasswordField pwdPassword;
    private JButton btnTogglePassword;
    private JButton btnLogin;
    private JButton btnKeluar;
    private boolean passwordVisible = false;
    private char defaultEchoChar;

    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Login - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(680, 440);
        setMinimumSize(new Dimension(560, 400));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_CREAM);
        setContentPane(root);

        // Banner Atas
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BANNER_GOLD);
        headerPanel.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel lblTitle = new JLabel("SIKURSUS Desktop");
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTitle.setForeground(TEXT_DARK);

        JLabel lblSubTitle = new JLabel("Sistem Informasi Manajemen Kursus & Pelatihan");
        lblSubTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSubTitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubTitle.setForeground(TEXT_DARK);
        lblSubTitle.setBorder(new EmptyBorder(4, 0, 0, 0));

        headerPanel.add(lblTitle);
        headerPanel.add(lblSubTitle);
        root.add(headerPanel, BorderLayout.NORTH);

        // Area Tengah & Kartu Form
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(BG_CREAM);
        centerWrapper.setBorder(new EmptyBorder(24, 36, 28, 36));

        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(CARD_CREAM);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_WARM, 1),
                new EmptyBorder(24, 36, 24, 36)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblPrompt = new JLabel("Masukkan akun SIKURSUS", SwingConstants.CENTER);
        lblPrompt.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblPrompt.setForeground(TEXT_MUTED);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 8, 16, 8);
        cardPanel.add(lblPrompt, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 8, 8, 12);

        JLabel lblUsername = new JLabel("Username", SwingConstants.RIGHT);
        lblUsername.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblUsername.setForeground(TEXT_DARK);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        cardPanel.add(lblUsername, gbc);

        txtUsername = new JTextField(22);
        txtUsername.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtUsername.setBackground(Color.WHITE);
        txtUsername.setForeground(TEXT_DARK);
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(175, 168, 152), 1),
                new EmptyBorder(6, 8, 6, 8)
        ));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        cardPanel.add(txtUsername, gbc);

        JLabel lblPassword = new JLabel("Password", SwingConstants.RIGHT);
        lblPassword.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPassword.setForeground(TEXT_DARK);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        cardPanel.add(lblPassword, gbc);

        JPanel passwordBox = new JPanel(new BorderLayout(0, 0));
        passwordBox.setBackground(Color.WHITE);
        passwordBox.setBorder(BorderFactory.createLineBorder(new Color(175, 168, 152), 1));

        pwdPassword = new JPasswordField();
        defaultEchoChar = pwdPassword.getEchoChar();
        pwdPassword.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pwdPassword.setBackground(Color.WHITE);
        pwdPassword.setForeground(TEXT_DARK);
        pwdPassword.setBorder(new EmptyBorder(6, 8, 6, 8));

        btnTogglePassword = createEyeToggleButton(() -> {
            passwordVisible = !passwordVisible;
            pwdPassword.setEchoChar(passwordVisible ? (char) 0 : defaultEchoChar);
            btnTogglePassword.repaint();
        }, () -> passwordVisible);

        passwordBox.add(pwdPassword, BorderLayout.CENTER);
        passwordBox.add(btnTogglePassword, BorderLayout.EAST);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        cardPanel.add(passwordBox, gbc);

        // Tombol Aksi
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        actionPanel.setBackground(CARD_CREAM);

        btnLogin = new JButton("Login");
        btnLogin.setPreferredSize(new Dimension(135, 36));
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnLogin.setBackground(BTN_GOLD);
        btnLogin.setForeground(TEXT_DARK);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(this::btnLoginActionPerformed);

        btnKeluar = new JButton("Keluar");
        btnKeluar.setPreferredSize(new Dimension(135, 36));
        btnKeluar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnKeluar.setBackground(BTN_TAUPE);
        btnKeluar.setForeground(Color.WHITE);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnKeluar.addActionListener(e -> System.exit(0));

        actionPanel.add(btnLogin);
        actionPanel.add(btnKeluar);

        GridBagConstraints btnGbc = new GridBagConstraints();
        btnGbc.gridx = 0;
        btnGbc.gridy = 3;
        btnGbc.gridwidth = 2;
        btnGbc.insets = new Insets(18, 8, 4, 8);
        btnGbc.anchor = GridBagConstraints.CENTER;
        cardPanel.add(actionPanel, btnGbc);

        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.gridx = 0;
        cardGbc.gridy = 0;
        cardGbc.weightx = 1.0;
        cardGbc.weighty = 1.0;
        cardGbc.fill = GridBagConstraints.BOTH;
        centerWrapper.add(cardPanel, cardGbc);

        root.add(centerWrapper, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnLogin);
    }

    static JButton createEyeToggleButton(Runnable onToggle, java.util.function.BooleanSupplier isShown) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int cx = w / 2;
                int cy = h / 2;

                g2.setColor(new Color(88, 74, 56));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawOval(cx - 10, cy - 6, 20, 12);
                g2.fillOval(cx - 3, cy - 3, 6, 6);

                if (isShown.getAsBoolean()) {
                    g2.drawLine(cx - 9, cy + 6, cx + 9, cy - 6);
                }
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(38, 30));
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(210, 202, 184)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> onToggle.run());
        return btn;
    }

    private void btnLoginActionPerformed(ActionEvent evt) {
        String username = txtUsername.getText().trim();
        char[] password = pwdPassword.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Username dan password wajib diisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            Arrays.fill(password, '\0');
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnLogin.setEnabled(false);

        try {
            User user = userDAO.authenticate(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Login gagal. Periksa username, password, atau status user.",
                        "Login Gagal",
                        JOptionPane.WARNING_MESSAGE);
                pwdPassword.setText("");
                pwdPassword.requestFocus();
                return;
            }

            UserSession.setCurrentUser(user);
            dispose();
            SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat mengakses database: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, '\0');
            btnLogin.setEnabled(true);
            setCursor(Cursor.getDefaultCursor());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}