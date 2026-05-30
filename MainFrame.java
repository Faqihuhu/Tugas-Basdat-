package apotekk24.ui;

import apotekk24.util.UIConstants;
import apotekk24.util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {

    private JPanel contentArea;
    private SidebarPanel sidebar;
    private JLabel lblClock;
    private JPanel[] panels;
    private CardLayout cardLayout;

    public MainFrame() {
        setTitle("Apotek K24 — Sistem Manajemen");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);
        setUndecorated(false);

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        buildUI();
        startClock();
        setVisible(true);
    }

    private void buildUI() {

        JPanel mainBg = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UIConstants.BG_DARK, getWidth(), getHeight(), UIConstants.SECONDARY);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        mainBg.setOpaque(false);

        sidebar = new SidebarPanel(this::navigateTo);

        JPanel topBar = buildTopBar();

        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setOpaque(false);

        panels = new JPanel[]{
            new DashboardPanel(),
            new TambahNotaPanel(),
            new RiwayatPenjualanPanel(),
            new StokObatPanel(),
            new EditObatPanel(),
            new LaporanPanel()
        };

        String[] names = {"dashboard", "tambah", "riwayat", "stok", "edit", "laporan"};
        for (int i = 0; i < panels.length; i++) {
            contentArea.add(panels[i], names[i]);
        }
        cardLayout.show(contentArea, "dashboard");

        JPanel rightSide = new JPanel(new BorderLayout(0, 0));
        rightSide.setOpaque(false);
        rightSide.add(topBar, BorderLayout.NORTH);
        rightSide.add(contentArea, BorderLayout.CENTER);

        mainBg.add(sidebar, BorderLayout.WEST);
        mainBg.add(rightSide, BorderLayout.CENTER);

        setContentPane(mainBg);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0x0F0F1E));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UIConstants.BORDER);
                g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, UIConstants.HEADER_HEIGHT));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel breadcrumb = UIHelper.createLabel("Apotek K24  ›  Dashboard", 13, UIConstants.TEXT_GRAY);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        lblClock = UIHelper.createLabel("00:00:00", 13, UIConstants.TEXT_GRAY);
        lblClock.setFont(UIConstants.fontMono(13));
        JLabel bell = new JLabel("🔔");
        bell.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        bell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel divider = new JLabel("|");
        divider.setForeground(UIConstants.BORDER);

        JPanel dbStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.BG_CARD2);
                g2.fillRoundRect(0, 8, getWidth(), getHeight()-16, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        dbStatus.setOpaque(false);
        JLabel dot = new JLabel("●");
        dot.setForeground(UIConstants.SUCCESS);
        dot.setFont(UIConstants.fontBold(10));
        JLabel dbLabel = UIHelper.createLabel("MySQL", 11, UIConstants.TEXT_GRAY);
        dbStatus.add(dot);
        dbStatus.add(dbLabel);

        rightPanel.add(lblClock);
        rightPanel.add(divider);
        rightPanel.add(dbStatus);
        rightPanel.add(bell);

        bar.add(breadcrumb, BorderLayout.WEST);
        bar.add(rightPanel, BorderLayout.EAST);
        return bar;
    }

    private void navigateTo(int index) {
        String[] names = {"dashboard", "tambah", "riwayat", "stok", "edit", "laporan"};
        if (index < names.length) {
            cardLayout.show(contentArea, names[index]);
            if (panels[index] instanceof RiwayatPenjualanPanel || panels[index] instanceof StokObatPanel) {
            }
        }
    }

    private void startClock() {
        Timer t = new Timer(1000, e -> {
            lblClock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        });
        t.start();
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            showSplash();
        });
    }

    private static void showSplash() {
        JWindow splash = new JWindow();
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UIConstants.BG_DARK, getWidth(), getHeight(), UIConstants.SECONDARY);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(UIConstants.BG_CARD);
                g2.fillRoundRect(60, 60, getWidth()-120, getHeight()-120, 20, 20);
                g2.setColor(UIConstants.PRIMARY);
                g2.fillRoundRect(60, 60, getWidth()-120, 6, 4, 4);

                g2.setColor(UIConstants.PRIMARY);
                g2.fillRoundRect(getWidth()/2-45, 120, 90, 90, 20, 20);
                g2.setColor(Color.WHITE);
                g2.setFont(UIConstants.fontTitle(38));
                g2.drawString("K24", getWidth()/2-38, 182);

                g2.setColor(UIConstants.TEXT_WHITE);
                g2.setFont(UIConstants.fontTitle(22));
                String t1 = "Apotek K24";
                g2.drawString(t1, getWidth()/2 - g2.getFontMetrics().stringWidth(t1)/2, 250);
                g2.setColor(UIConstants.TEXT_GRAY);
                g2.setFont(UIConstants.fontRegular(14));
                String t2 = "Sistem Manajemen Apotek";
                g2.drawString(t2, getWidth()/2 - g2.getFontMetrics().stringWidth(t2)/2, 278);

                g2.setColor(UIConstants.BORDER);
                g2.fillRoundRect(getWidth()/2-120, 320, 240, 6, 6, 6);
                g2.setColor(UIConstants.PRIMARY);
                g2.fillRoundRect(getWidth()/2-120, 320, 120, 6, 6, 6);
                g2.setColor(UIConstants.TEXT_GRAY);
                g2.setFont(UIConstants.fontRegular(12));
                String t3 = "Memuat aplikasi...";
                g2.drawString(t3, getWidth()/2 - g2.getFontMetrics().stringWidth(t3)/2, 350);
                g2.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(480, 380));
        splash.add(panel);
        splash.pack();
        splash.setLocationRelativeTo(null);
        splash.setVisible(true);

        Timer t = new Timer(2500, e -> {
            splash.dispose();
            new MainFrame();
        });
        t.setRepeats(false);
        t.start();
    }
}
