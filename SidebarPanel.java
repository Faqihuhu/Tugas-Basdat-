package apotekk24.ui;

import apotekk24.util.UIConstants;
import apotekk24.util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

public class SidebarPanel extends JPanel {

    private List<SidebarItem> items = new ArrayList<>();
    private int activeIndex = 0;
    private NavigationListener listener;

    public interface NavigationListener {
        void onNavigate(int index);
    }

    private static class SidebarItem {
        String icon, label;
        SidebarItem(String icon, String label) { this.icon = icon; this.label = label; }
    }

    public SidebarPanel(NavigationListener listener) {
        this.listener = listener;
        setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 0));
        setLayout(new BorderLayout());
        setOpaque(false);

        items.add(new SidebarItem("⊞", "Dashboard"));
        items.add(new SidebarItem("🛒", "Tambah Nota"));
        items.add(new SidebarItem("📋", "Riwayat Penjualan"));
        items.add(new SidebarItem("💊", "Stok Obat"));
        items.add(new SidebarItem("✏️", "Edit Obat"));
        items.add(new SidebarItem("📊", "Laporan"));

        JPanel menuPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UIConstants.BG_SIDEBAR, 0, getHeight(), new Color(0x16162A));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        JPanel logoPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // K24 badge
                g2.setColor(UIConstants.PRIMARY);
                g2.fillRoundRect(20, 20, 50, 50, 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(UIConstants.fontTitle(20));
                g2.drawString("K24", 25, 52);

                g2.setFont(UIConstants.fontBold(13));
                g2.setColor(UIConstants.TEXT_WHITE);
                g2.drawString("Apotek K24", 78, 38);
                g2.setFont(UIConstants.fontRegular(11));
                g2.setColor(UIConstants.TEXT_GRAY);
                g2.drawString("Sistem Manajemen", 78, 54);

                g2.setColor(UIConstants.BORDER);
                g2.drawLine(16, 82, getWidth()-16, 82);
                g2.dispose();
            }
        };
        logoPanel.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 92));
        logoPanel.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 92));
        logoPanel.setOpaque(false);

        menuPanel.add(logoPanel);
        menuPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JLabel secLabel = new JLabel("  MENU UTAMA");
        secLabel.setFont(UIConstants.fontBold(10));
        secLabel.setForeground(UIConstants.TEXT_GRAY);
        secLabel.setBorder(BorderFactory.createEmptyBorder(4, 20, 4, 0));
        menuPanel.add(secLabel);

        for (int i = 0; i < items.size(); i++) {
            final int idx = i;
            JPanel item = createMenuItem(items.get(i), idx);
            menuPanel.add(item);
            menuPanel.add(Box.createRigidArea(new Dimension(0, 2)));
        }

        menuPanel.add(Box.createVerticalGlue());
        JPanel userPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.BG_CARD2);
                g2.fillRoundRect(10, 10, getWidth()-20, getHeight()-20, 10, 10);
                g2.setColor(UIConstants.PRIMARY);
                g2.fillOval(20, 20, 36, 36);
                g2.setColor(Color.WHITE);
                g2.setFont(UIConstants.fontBold(16));
                g2.drawString("A", 32, 43);
                g2.setColor(UIConstants.TEXT_WHITE);
                g2.setFont(UIConstants.fontBold(12));
                g2.drawString("Admin", 64, 32);
                g2.setColor(UIConstants.SUCCESS);
                g2.fillOval(16, 48, 8, 8);
                g2.setColor(UIConstants.TEXT_GRAY);
                g2.setFont(UIConstants.fontRegular(11));
                g2.drawString("● Online", 62, 46);
                g2.dispose();
            }
        };
        userPanel.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 68));
        userPanel.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 68));
        userPanel.setOpaque(false);
        menuPanel.add(userPanel);

        add(menuPanel, BorderLayout.CENTER);

        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIConstants.BORDER));
    }

    private JPanel createMenuItem(SidebarItem item, int idx) {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (activeIndex == idx) {
                    g2.setColor(new Color(0xE8380D, false));
                    GradientPaint gp = new GradientPaint(0, 0, UIConstants.PRIMARY.darker().darker(), getWidth(), 0, new Color(0x1A1A2E));
                    g2.setPaint(gp);
                    g2.fillRoundRect(10, 2, getWidth()-12, getHeight()-4, 8, 8);

                    g2.setColor(UIConstants.PRIMARY);
                    g2.fillRoundRect(getWidth()-5, 6, 4, getHeight()-12, 4, 4);
                } else if (getMousePosition() != null) {
                    g2.setColor(UIConstants.BG_CARD2);
                    g2.fillRoundRect(10, 2, getWidth()-12, getHeight()-4, 8, 8);
                }

                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                g2.setColor(activeIndex == idx ? Color.WHITE : UIConstants.TEXT_GRAY);
                g2.drawString(item.icon, 22, 26);

                g2.setFont(UIConstants.fontBold(13));
                g2.setColor(activeIndex == idx ? Color.WHITE : UIConstants.TEXT_GRAY);
                g2.drawString(item.label, 50, 27);
                g2.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 42));
        panel.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 42));
        panel.setOpaque(false);
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                activeIndex = idx;
                repaintAll();
                if (listener != null) listener.onNavigate(idx);
            }
            @Override public void mouseEntered(MouseEvent e) { panel.repaint(); }
            @Override public void mouseExited(MouseEvent e) { panel.repaint(); }
        });
        return panel;
    }

    private void repaintAll() {
        if (getParent() != null) getParent().repaint();
        repaint();
    }

    public void setActive(int index) {
        activeIndex = index;
        repaint();
    }
}
