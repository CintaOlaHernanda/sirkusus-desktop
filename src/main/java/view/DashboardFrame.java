package view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import util.UserSession;

public class DashboardFrame extends JFrame {

    private static final Color BG_BROWN_SOFT = new Color(239, 231, 222);
    private static final Color CARD_BROWN = new Color(248, 243, 237);
    private static final Color BANNER_BROWN = new Color(111, 78, 55);
    private static final Color TEXT_ESPRESSO = new Color(45, 29, 18);
    private static final Color TEXT_MOCHA = new Color(115, 92, 74);
    private static final Color BORDER_BROWN = new Color(196, 172, 150);

    public DashboardFrame() {
        if (!UserSession.isLoggedIn()) {
            JOptionPane.showMessageDialog(this,
                    "Silakan login terlebih dahulu.",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE);
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            dispose();
            return;
        }

        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Dashboard - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 620);

        setJMenuBar(buildMenuBar());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_BROWN_SOFT);
        setContentPane(root);

        // Banner Cokelat Atas
        JPanel bannerPanel = new JPanel(new BorderLayout());
        bannerPanel.setBackground(BANNER_BROWN);
        bannerPanel.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel lblBrand = new JLabel("SIKURSUS Desktop");
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblBrand.setForeground(Color.WHITE);

        String username = nvl(UserSession.getUsername(), "-");
        String role = nvl(UserSession.getRole(), "-");

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        infoPanel.setOpaque(false);

        JLabel lblUser = new JLabel("User: " + username, SwingConstants.RIGHT);
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblUser.setForeground(new Color(243, 232, 220));

        JLabel lblRole = new JLabel("Role: " + role, SwingConstants.RIGHT);
        lblRole.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblRole.setForeground(new Color(243, 232, 220));

        infoPanel.add(lblUser);
        infoPanel.add(lblRole);

        bannerPanel.add(lblBrand, BorderLayout.WEST);
        bannerPanel.add(infoPanel, BorderLayout.EAST);
        root.add(bannerPanel, BorderLayout.NORTH);

        // Area Konten Tengah
        JPanel outerContent = new JPanel(new BorderLayout());
        outerContent.setBackground(BG_BROWN_SOFT);
        outerContent.setBorder(new EmptyBorder(20, 22, 22, 22));

        JPanel welcomeCard = new JPanel(new GridBagLayout());
        welcomeCard.setBackground(CARD_BROWN);
        welcomeCard.setBorder(BorderFactory.createLineBorder(BORDER_BROWN, 1));

        JPanel textStack = new JPanel();
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.setOpaque(false);

        JLabel lblWelcome = new JLabel("Selamat datang di SIKURSUS");
        lblWelcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblWelcome.setForeground(TEXT_ESPRESSO);

        JLabel lblHint = new JLabel("Pilih menu Master, Transaksi, atau Laporan di bagian atas.");
        lblHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblHint.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblHint.setForeground(TEXT_ESPRESSO);
        lblHint.setBorder(new EmptyBorder(10, 0, 6, 0));

        JLabel lblRightClick = new JLabel("Klik kanan di area ini untuk menu cepat.");
        lblRightClick.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblRightClick.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblRightClick.setForeground(TEXT_MOCHA);

        textStack.add(lblWelcome);
        textStack.add(lblHint);
        textStack.add(lblRightClick);
        welcomeCard.add(textStack);

        JPopupMenu quickMenu = buildQuickMenu();
        welcomeCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                showPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                showPopup(e);
            }

            private void showPopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    quickMenu.show(welcomeCard, e.getX(), e.getY());
                }
            }
        });

        outerContent.add(welcomeCard, BorderLayout.CENTER);
        root.add(outerContent, BorderLayout.CENTER);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(CARD_BROWN);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_BROWN));

        Font menuFont = new Font("SansSerif", Font.PLAIN, 13);

        JMenu menuMaster = new JMenu("Master");
        menuMaster.setFont(menuFont);
        menuMaster.setForeground(TEXT_ESPRESSO);

        JMenu menuTransaksi = new JMenu("Transaksi");
        menuTransaksi.setFont(menuFont);
        menuTransaksi.setForeground(TEXT_ESPRESSO);

        JMenu menuLaporan = new JMenu("Laporan");
        menuLaporan.setFont(menuFont);
        menuLaporan.setForeground(TEXT_ESPRESSO);

        JMenu menuAkun = new JMenu("Akun");
        menuAkun.setFont(menuFont);
        menuAkun.setForeground(TEXT_ESPRESSO);

        JMenuItem itemProfil = new JMenuItem("Profil Saya");
        itemProfil.setFont(menuFont);
        itemProfil.addActionListener(e -> bukaProfilSaya());

        JMenuItem itemLogout = new JMenuItem("Logout");
        itemLogout.setFont(menuFont);
        itemLogout.addActionListener(e -> logout());

        menuAkun.add(itemProfil);
        menuAkun.addSeparator();
        menuAkun.add(itemLogout);

        JMenu menuKeluar = new JMenu("Keluar");
        menuKeluar.setFont(menuFont);
        menuKeluar.setForeground(TEXT_ESPRESSO);
        menuKeluar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.exit(0);
            }
        });

        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        menuBar.add(menuAkun);
        menuBar.add(menuKeluar);

        return menuBar;
    }

    private JPopupMenu buildQuickMenu() {
        JPopupMenu popup = new JPopupMenu();
        JMenuItem itemProfil = new JMenuItem("Profil Saya");
        itemProfil.addActionListener(e -> bukaProfilSaya());
        JMenuItem itemLogout = new JMenuItem("Logout");
        itemLogout.addActionListener(e -> logout());
        popup.add(itemProfil);
        popup.add(itemLogout);
        return popup;
    }

    private void bukaProfilSaya() {
        SwingUtilities.invokeLater(() -> new ProfilSayaFrame().setVisible(true));
    }

    private void logout() {
        UserSession.clear();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    private String nvl(String val, String fallback) {
        return (val == null || val.isBlank()) ? fallback : val;
    }
}