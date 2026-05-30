package apotekk24.ui;

import apotekk24.dao.NotaDAO;
import apotekk24.dao.ObatDAO;
import apotekk24.model.NotaPenjualan;
import apotekk24.model.Obat;
import apotekk24.util.UIConstants;
import apotekk24.util.UIHelper;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private NotaDAO notaDAO = new NotaDAO();
    private ObatDAO obatDAO = new ObatDAO();
    private JLabel lblTotalNota, lblTotalObat, lblTotalPendapatan, lblStatusDB;

    public DashboardPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UIConstants.PRIMARY, getWidth(), 0, new Color(0x9B1A00));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight()+20, 16, 16);
                // Pattern overlay
                g2.setColor(new Color(255,255,255,10));
                for (int i = 0; i < getWidth(); i += 30)
                    g2.drawLine(i, 0, i + 100, getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        header.setPreferredSize(new Dimension(0, 90));

        JPanel titleArea = new JPanel(new GridLayout(2, 1));
        titleArea.setOpaque(false);
        JLabel title = UIHelper.createLabel("Dashboard Apotek K24", 22, Color.WHITE);
        JLabel subtitle = UIHelper.createLabel("Selamat datang! Pantau operasional apotek Anda.", 13, new Color(255,200,180));
        titleArea.add(title);
        titleArea.add(subtitle);

        lblStatusDB = new JLabel("● Terhubung ke Database");
        lblStatusDB.setFont(UIConstants.fontBold(12));
        lblStatusDB.setForeground(UIConstants.SUCCESS);

        header.add(titleArea, BorderLayout.WEST);
        header.add(lblStatusDB, BorderLayout.EAST);

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setBorder(BorderFactory.createEmptyBorder(20, 24, 0, 24));

        lblTotalNota = new JLabel("0");
        lblTotalObat = new JLabel("0");
        lblTotalPendapatan = new JLabel("Rp 0");

        statsRow.add(createStatCard("📋", "Total Nota", lblTotalNota, UIConstants.PRIMARY, "#1E1E30"));
        statsRow.add(createStatCard("💊", "Jenis Obat", lblTotalObat, UIConstants.SUCCESS, "#0E2020"));
        statsRow.add(createStatCard("💰", "Total Pendapatan", lblTotalPendapatan, UIConstants.WARNING, "#1E1A00"));

        JPanel tableSection = new JPanel(new BorderLayout(0, 10));
        tableSection.setOpaque(false);
        tableSection.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        JLabel tableTitle = UIHelper.createLabel("Transaksi Terbaru", 16, UIConstants.TEXT_WHITE);
        tableSection.add(tableTitle, BorderLayout.NORTH);

        String[] cols = {"No Nota", "Tanggal", "Pelanggan", "Kasir", "Total"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createStyledTable(model);
        tableSection.add(UIHelper.styledScrollPane(table), BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> {
            try {
                List<NotaPenjualan> recent = notaDAO.getRecentStats();
                for (NotaPenjualan n : recent) {
                    model.addRow(new Object[]{
                        n.getNoNota(), n.getTanggal(), n.getNamaPelanggan(),
                        n.getNamaKasir(), UIHelper.formatRupiah(n.getTotalPembayaran())
                    });
                }
            } catch (Exception e) {
                model.addRow(new Object[]{"—", "—", "Tidak ada data", "—", "—"});
            }
        });

        JPanel centerContent = new JPanel(new BorderLayout());
        centerContent.setOpaque(false);
        centerContent.add(statsRow, BorderLayout.NORTH);
        centerContent.add(tableSection, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(centerContent, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String icon, String label, JLabel valueLabel, Color accent, String bgHex) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(UIConstants.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                // Accent top bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
                // Glow circle
                RadialGradientPaint rg = new RadialGradientPaint(
                    new Point(getWidth()-30, getHeight()/2),
                    60, new float[]{0f,1f},
                    new Color[]{new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),40), new Color(0,0,0,0)}
                );
                g2.setPaint(rg);
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        JLabel lbl = UIHelper.createLabel(label, 12, UIConstants.TEXT_GRAY);
        top.add(iconLabel, BorderLayout.WEST);
        top.add(lbl, BorderLayout.EAST);

        valueLabel.setFont(UIConstants.fontTitle(26));
        valueLabel.setForeground(accent);

        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 110));
        return card;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(row % 2 == 0 ? UIConstants.TABLE_ROW_EVEN : UIConstants.TABLE_ROW_ODD);
                c.setForeground(UIConstants.TEXT_LIGHT);
                if (isRowSelected(row)) {
                    c.setBackground(UIConstants.TABLE_SELECT);
                    c.setForeground(Color.WHITE);
                }
                if (c instanceof JLabel) ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return c;
            }
        };
        table.setOpaque(false);
        table.setBackground(UIConstants.BG_CARD);
        table.setForeground(UIConstants.TEXT_LIGHT);
        table.setFont(UIConstants.fontRegular(13));
        table.setRowHeight(38);
        table.setGridColor(UIConstants.BORDER);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(UIConstants.TABLE_SELECT);
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setBackground(UIConstants.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(UIConstants.fontBold(13));
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createEmptyBorder());

        return table;
    }

    private void loadData() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int totalNota = 0, totalObat = 0;
            double totalPendapatan = 0;

            @Override protected Void doInBackground() {
                try {
                    List<NotaPenjualan> notas = notaDAO.getAllNota();
                    totalNota = notas.size();
                    totalPendapatan = notas.stream().mapToDouble(NotaPenjualan::getTotalPembayaran).sum();
                    totalObat = obatDAO.getAllObat().size();
                    lblStatusDB.setText("● Terhubung ke Database");
                    lblStatusDB.setForeground(UIConstants.SUCCESS);
                } catch (Exception e) {
                    lblStatusDB.setText("✕ Tidak terhubung — " + e.getMessage().substring(0, Math.min(40, e.getMessage().length())));
                    lblStatusDB.setForeground(UIConstants.DANGER);
                }
                return null;
            }

            @Override protected void done() {
                lblTotalNota.setText(String.valueOf(totalNota));
                lblTotalObat.setText(String.valueOf(totalObat));
                lblTotalPendapatan.setText(UIHelper.formatRupiah(totalPendapatan));
            }
        };
        worker.execute();
    }
}
