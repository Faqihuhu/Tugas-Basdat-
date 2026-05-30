package apotekk24.ui;

import apotekk24.dao.NotaDAO;
import apotekk24.model.NotaPenjualan;
import apotekk24.util.UIConstants;
import apotekk24.util.UIHelper;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class RiwayatPenjualanPanel extends JPanel {

    private NotaDAO notaDAO = new NotaDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch, txtStartDate, txtEndDate;
    private List<NotaPenjualan> currentData;
    private JLabel lblCount;

    public RiwayatPenjualanPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
        loadData("", "", "");
    }

    private void buildUI() {
        add(createSectionHeader("📋  Riwayat Nota Penjualan", "Kelola semua transaksi penjualan"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(16, 24, 24, 24));

        // Search bar card
        JPanel searchCard = UIHelper.createCardPanel();
        searchCard.setLayout(new BorderLayout(12, 0));

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);

        JLabel lblSearch = UIHelper.createLabel("Cari:", 13, UIConstants.TEXT_GRAY);
        txtSearch = UIHelper.createStyledTextField("No nota / nama pelanggan...");
        txtSearch.setPreferredSize(new Dimension(240, 36));

        JLabel lblStart = UIHelper.createLabel("Dari:", 13, UIConstants.TEXT_GRAY);
        txtStartDate = UIHelper.createStyledTextField("yyyy-MM-dd");
        txtStartDate.setPreferredSize(new Dimension(130, 36));

        JLabel lblEnd = UIHelper.createLabel("s/d:", 13, UIConstants.TEXT_GRAY);
        txtEndDate = UIHelper.createStyledTextField("yyyy-MM-dd");
        txtEndDate.setPreferredSize(new Dimension(130, 36));

        JButton btnFilter = UIHelper.createPrimaryButton("🔍 Filter");
        btnFilter.setPreferredSize(new Dimension(110, 36));
        JButton btnReset = UIHelper.createSecondaryButton("↺ Reset");
        btnReset.setPreferredSize(new Dimension(90, 36));

        filterRow.add(lblSearch);
        filterRow.add(txtSearch);
        filterRow.add(Box.createHorizontalStrut(8));
        filterRow.add(lblStart);
        filterRow.add(txtStartDate);
        filterRow.add(lblEnd);
        filterRow.add(txtEndDate);
        filterRow.add(btnFilter);
        filterRow.add(btnReset);

        lblCount = UIHelper.createLabel("0 data ditemukan", 12, UIConstants.TEXT_GRAY);

        searchCard.add(filterRow, BorderLayout.WEST);
        searchCard.add(lblCount, BorderLayout.EAST);

        btnFilter.addActionListener(e -> loadData(txtSearch.getText(), txtStartDate.getText(), txtEndDate.getText()));
        btnReset.addActionListener(e -> { txtSearch.setText(""); txtStartDate.setText(""); txtEndDate.setText(""); loadData("","",""); });
        txtSearch.addActionListener(e -> btnFilter.doClick());

        JPanel tableCard = UIHelper.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        String[] cols = {"No Nota", "Tanggal", "Nama Pelanggan", "Kasir", "Total Pembayaran", "Aksi"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 5; }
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
                if (col != 5) {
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

        t.getColumnModel().getColumn(5).setCellRenderer(new TableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object v, boolean sel, boolean foc, int row, int col) {
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
                panel.setBackground(row % 2 == 0 ? UIConstants.TABLE_ROW_EVEN : UIConstants.TABLE_ROW_ODD);
                JButton btnView = createIconButton("👁", UIConstants.PRIMARY);
                JButton btnDel = createIconButton("🗑", UIConstants.DANGER);
                panel.add(btnView);
                panel.add(btnDel);
                return panel;
            }
        });
        t.getColumnModel().getColumn(5).setMaxWidth(110);
        t.getColumnModel().getColumn(5).setMinWidth(100);

        t.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = t.rowAtPoint(e.getPoint());
                int col = t.columnAtPoint(e.getPoint());
                if (col == 5 && row >= 0) {
                    Rectangle cellRect = t.getCellRect(row, col, false);
                    int relX = e.getX() - cellRect.x;
                    if (relX < 50) showDetail(row);
                    else hapusNota(row);
                }
            }
        });
        return t;
    }

    private JButton createIconButton(String icon, Color color) {
        JButton btn = new JButton(icon) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? color.brighter() : new Color(color.getRed(), color.getGreen(), color.getBlue(), 180));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(34, 28));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showDetail(int row) {
        if (currentData == null || row >= currentData.size()) return;
        NotaPenjualan nota = currentData.get(row);
        String msg = String.format("""
            📋  Detail Nota Penjualan
            ─────────────────────────────
            No Nota      : %s
            Tanggal      : %s
            Pelanggan    : %s
            Kasir        : %s
            Total        : %s
            """,
            nota.getNoNota(),
            new SimpleDateFormat("dd MMMM yyyy").format(nota.getTanggal()),
            nota.getNamaPelanggan(),
            nota.getNamaKasir(),
            UIHelper.formatRupiah(nota.getTotalPembayaran())
        );
        JTextArea area = new JTextArea(msg);
        area.setFont(UIConstants.fontMono(13));
        area.setEditable(false);
        area.setBackground(UIConstants.BG_CARD2);
        area.setForeground(UIConstants.TEXT_WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JOptionPane.showMessageDialog(this, area, "Detail Nota", JOptionPane.INFORMATION_MESSAGE);
    }

    private void hapusNota(int row) {
        if (currentData == null || row >= currentData.size()) return;
        NotaPenjualan nota = currentData.get(row);


        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UIConstants.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel icon = new JLabel("⚠️  KONFIRMASI HAPUS DATA!");
        icon.setFont(UIConstants.fontBold(16));
        icon.setForeground(UIConstants.WARNING);

        JLabel msg = new JLabel("<html>Apakah Anda yakin ingin menghapus<br>Nota <b>" + nota.getNoNota() + "</b> beserta detailnya?<br><i>Tindakan ini tidak dapat dibatalkan.</i></html>");
        msg.setFont(UIConstants.fontRegular(13));
        msg.setForeground(UIConstants.TEXT_LIGHT);

        panel.add(icon, BorderLayout.NORTH);
        panel.add(msg, BorderLayout.CENTER);

        int result = JOptionPane.showOptionDialog(
            this, panel, "Hapus Data",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null,
            new Object[]{"YA, HAPUS", "BATAL"}, "BATAL"
        );

        if (result == 0) {
            try {
                notaDAO.deleteNota(nota.getNoNota());
                loadData(txtSearch.getText(), txtStartDate.getText(), txtEndDate.getText());
                JOptionPane.showMessageDialog(this, "Nota berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadData(String keyword, String start, String end) {
        SwingWorker<List<NotaPenjualan>, Void> worker = new SwingWorker<>() {
            @Override protected List<NotaPenjualan> doInBackground() throws Exception {
                return notaDAO.searchNota(keyword, start, end);
            }
            @Override protected void done() {
                try {
                    currentData = get();
                    tableModel.setRowCount(0);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
                    for (NotaPenjualan n : currentData) {
                        tableModel.addRow(new Object[]{
                            n.getNoNota(), sdf.format(n.getTanggal()),
                            n.getNamaPelanggan(), n.getNamaKasir(),
                            UIHelper.formatRupiah(n.getTotalPembayaran()), "Aksi"
                        });
                    }
                    lblCount.setText(currentData.size() + " data ditemukan");
                } catch (Exception e) {
                    lblCount.setText("Gagal memuat data");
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
                g2.setColor(UIConstants.PRIMARY);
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
