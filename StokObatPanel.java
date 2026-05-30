package apotekk24.ui;

import apotekk24.dao.ObatDAO;
import apotekk24.model.Obat;
import apotekk24.util.UIConstants;
import apotekk24.util.UIHelper;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class StokObatPanel extends JPanel {

    private ObatDAO obatDAO = new ObatDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;
    private List<Obat> currentData;
    private JLabel lblCount;

    public StokObatPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
        loadData("");
    }

    private void buildUI() {
        add(createSectionHeader("💊  Stok Obat", "Pantau ketersediaan obat di apotek"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(16, 24, 24, 24));

        // Search + Add button
        JPanel searchCard = UIHelper.createCardPanel();
        searchCard.setLayout(new BorderLayout(12, 0));

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);

        txtSearch = UIHelper.createStyledTextField("Cari kode atau nama obat...");
        txtSearch.setPreferredSize(new Dimension(280, 36));
        JButton btnSearch = UIHelper.createPrimaryButton("🔍 Cari");
        btnSearch.setPreferredSize(new Dimension(100, 36));
        JButton btnRefresh = UIHelper.createSecondaryButton("↺ Refresh");
        btnRefresh.setPreferredSize(new Dimension(100, 36));

        filterRow.add(UIHelper.createLabel("Cari:", 13, UIConstants.TEXT_GRAY));
        filterRow.add(txtSearch);
        filterRow.add(btnSearch);
        filterRow.add(btnRefresh);

        lblCount = UIHelper.createLabel("0 obat", 12, UIConstants.TEXT_GRAY);
        searchCard.add(filterRow, BorderLayout.WEST);
        searchCard.add(lblCount, BorderLayout.EAST);

        btnSearch.addActionListener(e -> loadData(txtSearch.getText()));
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadData(""); });
        txtSearch.addActionListener(e -> btnSearch.doClick());

        // Table
        JPanel tableCard = UIHelper.createCardPanel();
        tableCard.setLayout(new BorderLayout());

        String[] cols = {"Kode Obat", "Nama Obat", "Harga", "Stok", "Status", "Deskripsi"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildTable();
        tableCard.add(UIHelper.styledScrollPane(table), BorderLayout.CENTER);

        content.add(searchCard, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JTable buildTable() {
        JTable t = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (col != 4) {
                    c.setBackground(row % 2 == 0 ? UIConstants.TABLE_ROW_EVEN : UIConstants.TABLE_ROW_ODD);
                    c.setForeground(UIConstants.TEXT_LIGHT);
                    if (isRowSelected(row)) { c.setBackground(UIConstants.TABLE_SELECT); c.setForeground(Color.WHITE); }
                    if (c instanceof JLabel) ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
                }
                return c;
            }
        };
        t.setBackground(UIConstants.BG_CARD);
        t.setForeground(UIConstants.TEXT_LIGHT);
        t.setFont(UIConstants.fontRegular(13));
        t.setRowHeight(42);
        t.setGridColor(UIConstants.BORDER);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(UIConstants.TABLE_SELECT);

        JTableHeader header = t.getTableHeader();
        header.setBackground(UIConstants.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(UIConstants.fontBold(13));
        header.setPreferredSize(new Dimension(0, 42));

        // Status column with badge
        t.getColumnModel().getColumn(4).setCellRenderer(new TableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object v, boolean sel, boolean foc, int row, int col) {
                String status = v != null ? v.toString() : "";
                JLabel badge = new JLabel(status, SwingConstants.CENTER) {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        Color bg = status.contains("Aman") ? UIConstants.SUCCESS :
                                   status.contains("Menipis") ? UIConstants.WARNING : UIConstants.DANGER;
                        g2.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 40));
                        g2.fillRoundRect(4, 6, getWidth()-8, getHeight()-12, 8, 8);
                        g2.setColor(bg);
                        g2.drawRoundRect(4, 6, getWidth()-9, getHeight()-13, 8, 8);
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                badge.setFont(UIConstants.fontBold(11));
                badge.setForeground(status.contains("Aman") ? UIConstants.SUCCESS :
                                    status.contains("Menipis") ? UIConstants.WARNING : UIConstants.DANGER);
                badge.setOpaque(false);
                badge.setBackground(new Color(0,0,0,0));
                return badge;
            }
        });
        t.getColumnModel().getColumn(4).setMaxWidth(110);
        t.getColumnModel().getColumn(0).setMaxWidth(120);
        t.getColumnModel().getColumn(3).setMaxWidth(80);
        return t;
    }

    private void loadData(String keyword) {
        SwingWorker<List<Obat>, Void> worker = new SwingWorker<>() {
            @Override protected List<Obat> doInBackground() throws Exception {
                return keyword.isEmpty() ? obatDAO.getAllObat() : obatDAO.searchObat(keyword);
            }
            @Override protected void done() {
                try {
                    currentData = get();
                    tableModel.setRowCount(0);
                    for (Obat o : currentData) {
                        String status = o.getStok() > 20 ? "✅ Aman" : o.getStok() > 5 ? "⚠️ Menipis" : "❌ Habis";
                        tableModel.addRow(new Object[]{
                            o.getKodeObat(), o.getNamaObat(),
                            UIHelper.formatRupiah(o.getHarga()),
                            o.getStok(), status, o.getDeskripsi()
                        });
                    }
                    lblCount.setText(currentData.size() + " jenis obat");
                } catch (Exception e) {
                    lblCount.setText("Gagal memuat");
                }
            }
        };
        worker.execute();
    }

    private JPanel createSectionHeader(String title, String sub) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UIConstants.SECONDARY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UIConstants.SUCCESS);
                g2.fillRect(0, getHeight()-2, getWidth(), 2);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        panel.setPreferredSize(new Dimension(0, 70));
        JPanel t = new JPanel(new GridLayout(2,1)); t.setOpaque(false);
        t.add(UIHelper.createLabel(title, 20, Color.WHITE));
        t.add(UIHelper.createLabel(sub, 12, UIConstants.TEXT_GRAY));
        panel.add(t, BorderLayout.WEST);
        return panel;
    }
}
