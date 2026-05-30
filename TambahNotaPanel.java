package apotekk24.ui;

import apotekk24.dao.NotaDAO;
import apotekk24.dao.ObatDAO;
import apotekk24.model.*;
import apotekk24.util.UIConstants;
import apotekk24.util.UIHelper;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class TambahNotaPanel extends JPanel {

    private NotaDAO notaDAO = new NotaDAO();
    private ObatDAO obatDAO = new ObatDAO();

    private JTextField txtNoNota, txtTanggal, txtNamaKasir, txtNamaPelanggan;
    private JComboBox<String> cmbNamaObat;
    private JTextField txtHarga, txtQty;
    private DefaultTableModel itemModel;
    private JTable itemTable;
    private JLabel lblTotal;
    private List<DetailPenjualan> itemList = new ArrayList<>();
    private List<Obat> allObat = new ArrayList<>();

    public TambahNotaPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
        loadObat();
        generateNoNota();
    }

    private void buildUI() {
        // Header
        JPanel header = createSectionHeader("🛒  Tambah Nota Penjualan", "Input transaksi baru");
        add(header, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(16, 24, 24, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.BOTH;

        // Left card: Informasi Nota
        JPanel leftCard = UIHelper.createCardPanel();
        leftCard.setLayout(new GridBagLayout());
        GridBagConstraints lc = new GridBagConstraints();
        lc.insets = new Insets(6, 4, 6, 4);
        lc.fill = GridBagConstraints.HORIZONTAL;
        lc.weightx = 1.0;

        addCardTitle(leftCard, lc, 0, "📝  Informasi Nota");

        txtNoNota = UIHelper.createStyledTextField("No Nota");
        txtNoNota.setEditable(false);
        txtNoNota.setForeground(UIConstants.ACCENT);
        txtNoNota.setFont(UIConstants.fontBold(14));
        addFieldRow(leftCard, lc, 1, "No Nota", txtNoNota);

        txtTanggal = UIHelper.createStyledTextField("dd/MM/yyyy");
        txtTanggal.setText(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        addFieldRow(leftCard, lc, 2, "Tanggal Transaksi", txtTanggal);

        txtNamaKasir = UIHelper.createStyledTextField("Nama kasir...");
        addFieldRow(leftCard, lc, 3, "Nama Kasir", txtNamaKasir);

        txtNamaPelanggan = UIHelper.createStyledTextField("Nama pelanggan...");
        addFieldRow(leftCard, lc, 4, "Nama Pelanggan", txtNamaPelanggan);

        lc.gridy = 5; lc.weighty = 1.0;
        leftCard.add(Box.createVerticalGlue(), lc);

        // Right card: Detail Obat
        JPanel rightCard = UIHelper.createCardPanel();
        rightCard.setLayout(new GridBagLayout());
        GridBagConstraints rc = new GridBagConstraints();
        rc.insets = new Insets(6, 4, 6, 4);
        rc.fill = GridBagConstraints.HORIZONTAL;
        rc.weightx = 1.0;

        addCardTitle(rightCard, rc, 0, "💊  Detail Obat");

        cmbNamaObat = UIHelper.createStyledCombo(new String[]{"-- Pilih Obat --"});
        cmbNamaObat.setFont(UIConstants.fontRegular(13));
        addFieldRow(rightCard, rc, 1, "Nama Obat", cmbNamaObat);

        txtHarga = UIHelper.createStyledTextField("0");
        txtHarga.setEditable(false);
        txtHarga.setForeground(UIConstants.SUCCESS);
        addFieldRow(rightCard, rc, 2, "Harga/Unit", txtHarga);

        txtQty = UIHelper.createStyledTextField("1");
        addFieldRow(rightCard, rc, 3, "Quantity (Qty)", txtQty);

        JButton btnAdd = UIHelper.createPrimaryButton("+ Tambah ke List");
        btnAdd.setPreferredSize(new Dimension(0, 40));
        rc.gridy = 4; rc.gridx = 0; rc.gridwidth = 2;
        rightCard.add(btnAdd, rc);

        cmbNamaObat.addActionListener(e -> onObatSelected());
        btnAdd.addActionListener(e -> tambahItem());

        // Item table
        JPanel tableCard = UIHelper.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        JLabel tableTitle = UIHelper.createLabel("📦  Item List", 15, UIConstants.TEXT_WHITE);
        tableCard.add(tableTitle, BorderLayout.NORTH);

        String[] cols = {"#", "Kode Obat", "Nama Obat", "Harga/Unit", "Qty", "Subtotal", ""};
        itemModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        itemTable = createItemTable();
        tableCard.add(UIHelper.styledScrollPane(itemTable), BorderLayout.CENTER);

        // Total & button row
        JPanel bottomRow = new JPanel(new BorderLayout(12, 0));
        bottomRow.setOpaque(false);

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        totalPanel.setOpaque(false);
        JLabel lblTotalTitle = UIHelper.createLabel("TOTAL PEMBAYARAN: ", 14, UIConstants.TEXT_GRAY);
        lblTotal = UIHelper.createLabel("Rp 0", 22, UIConstants.ACCENT);
        totalPanel.add(lblTotalTitle);
        totalPanel.add(lblTotal);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        JButton btnReset = UIHelper.createSecondaryButton("🔄 Reset");
        JButton btnSimpan = UIHelper.createPrimaryButton("💾 Simpan Nota");
        btnSimpan.setPreferredSize(new Dimension(160, 42));
        btnRow.add(btnReset);
        btnRow.add(btnSimpan);

        bottomRow.add(totalPanel, BorderLayout.WEST);
        bottomRow.add(btnRow, BorderLayout.EAST);

        btnReset.addActionListener(e -> resetForm());
        btnSimpan.addActionListener(e -> simpanNota());

        // Layout assembly
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1; gbc.weighty = 0;
        content.add(leftCard, gbc);
        gbc.gridx = 1;
        content.add(rightCard, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weighty = 1;
        content.add(tableCard, gbc);
        gbc.gridy = 2; gbc.weighty = 0;
        gbc.insets = new Insets(8, 6, 0, 6);
        content.add(bottomRow, gbc);

        add(content, BorderLayout.CENTER);
    }

    private JTable createItemTable() {
        JTable table = new JTable(itemModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(row % 2 == 0 ? UIConstants.TABLE_ROW_EVEN : UIConstants.TABLE_ROW_ODD);
                c.setForeground(UIConstants.TEXT_LIGHT);
                if (isRowSelected(row)) { c.setBackground(UIConstants.TABLE_SELECT); c.setForeground(Color.WHITE); }
                if (c instanceof JLabel) ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return c;
            }
        };
        table.setBackground(UIConstants.BG_CARD);
        table.setForeground(UIConstants.TEXT_LIGHT);
        table.setFont(UIConstants.fontRegular(13));
        table.setRowHeight(36);
        table.setGridColor(UIConstants.BORDER);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(UIConstants.TABLE_SELECT);

        JTableHeader header = table.getTableHeader();
        header.setBackground(UIConstants.SECONDARY);
        header.setForeground(UIConstants.TEXT_WHITE);
        header.setFont(UIConstants.fontBold(13));
        header.setPreferredSize(new Dimension(0, 38));

        // Delete button column
        table.getColumnModel().getColumn(6).setCellRenderer(new TableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JButton btn = UIHelper.createDangerButton("🗑");
                btn.setPreferredSize(new Dimension(40, 28));
                return btn;
            }
        });
        table.getColumnModel().getColumn(6).setMaxWidth(50);
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (col == 6 && row >= 0) hapusItem(row);
            }
        });
        return table;
    }

    private void addCardTitle(JPanel card, GridBagConstraints gc, int row, String title) {
        gc.gridy = row; gc.gridx = 0; gc.gridwidth = 2;
        JLabel lbl = UIHelper.createLabel(title, 15, UIConstants.TEXT_WHITE);
        lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER));
        lbl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER),
            BorderFactory.createEmptyBorder(0, 0, 10, 0)
        ));
        card.add(lbl, gc);
        gc.gridwidth = 1;
    }

    private void addFieldRow(JPanel card, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridy = row; gc.gridx = 0; gc.weightx = 0.35;
        JLabel lbl = UIHelper.createLabel(label, 12, UIConstants.TEXT_GRAY);
        card.add(lbl, gc);
        gc.gridx = 1; gc.weightx = 0.65;
        field.setPreferredSize(new Dimension(0, 36));
        card.add(field, gc);
    }

    private void onObatSelected() {
        int idx = cmbNamaObat.getSelectedIndex();
        if (idx > 0 && idx <= allObat.size()) {
            Obat obat = allObat.get(idx - 1);
            txtHarga.setText(String.valueOf((long)obat.getHarga()));
        } else {
            txtHarga.setText("0");
        }
    }

    private void tambahItem() {
        int obatIdx = cmbNamaObat.getSelectedIndex();
        if (obatIdx <= 0) { showError("Pilih obat terlebih dahulu!"); return; }
        Obat obat = allObat.get(obatIdx - 1);
        int qty;
        try { qty = Integer.parseInt(txtQty.getText().trim()); if (qty <= 0) throw new NumberFormatException(); }
        catch (NumberFormatException e) { showError("Quantity harus berupa angka positif!"); return; }
        if (qty > obat.getStok()) { showError("Stok tidak mencukupi! Stok tersedia: " + obat.getStok()); return; }

        DetailPenjualan detail = new DetailPenjualan(obat.getKodeObat(), obat.getNamaObat(), obat.getHarga(), qty);
        itemList.add(detail);
        itemModel.addRow(new Object[]{
            itemModel.getRowCount() + 1,
            obat.getKodeObat(), obat.getNamaObat(),
            UIHelper.formatRupiah(obat.getHarga()), qty,
            UIHelper.formatRupiah(detail.getSubtotal()), "🗑"
        });
        updateTotal();
        txtQty.setText("1");
        cmbNamaObat.setSelectedIndex(0);
        txtHarga.setText("0");
    }

    private void hapusItem(int row) {
        itemList.remove(row);
        itemModel.removeRow(row);
        for (int i = 0; i < itemModel.getRowCount(); i++) itemModel.setValueAt(i + 1, i, 0);
        updateTotal();
    }

    private void updateTotal() {
        double total = itemList.stream().mapToDouble(DetailPenjualan::getSubtotal).sum();
        lblTotal.setText(UIHelper.formatRupiah(total));
    }

    private void simpanNota() {
        if (txtNamaKasir.getText().trim().isEmpty()) { showError("Nama kasir tidak boleh kosong!"); return; }
        if (txtNamaPelanggan.getText().trim().isEmpty()) { showError("Nama pelanggan tidak boleh kosong!"); return; }
        if (itemList.isEmpty()) { showError("Tambahkan minimal satu obat!"); return; }

        try {
            double total = itemList.stream().mapToDouble(DetailPenjualan::getSubtotal).sum();
            NotaPenjualan nota = new NotaPenjualan();
            nota.setNoNota(txtNoNota.getText());
            nota.setTanggal(new SimpleDateFormat("dd/MM/yyyy").parse(txtTanggal.getText()));
            nota.setNamaKasir(txtNamaKasir.getText().trim());
            nota.setNamaPelanggan(txtNamaPelanggan.getText().trim());
            nota.setTotalPembayaran(total);
            nota.setDetails(new ArrayList<>(itemList));

            int idKasir = notaDAO.getOrCreateKasir(txtNamaKasir.getText().trim());
            int idPelanggan = notaDAO.getOrCreatePelanggan(txtNamaPelanggan.getText().trim());
            notaDAO.simpanNota(nota, idKasir, idPelanggan);

            showSuccess("Nota " + nota.getNoNota() + " berhasil disimpan!");
            resetForm();
            generateNoNota();
            loadObat();
        } catch (Exception e) {
            showError("Gagal menyimpan nota: " + e.getMessage());
        }
    }

    private void resetForm() {
        txtNamaKasir.setText("");
        txtNamaPelanggan.setText("");
        cmbNamaObat.setSelectedIndex(0);
        txtHarga.setText("0");
        txtQty.setText("1");
        itemList.clear();
        itemModel.setRowCount(0);
        lblTotal.setText("Rp 0");
    }

    private void loadObat() {
        try {
            allObat = obatDAO.getAllObat();
            cmbNamaObat.removeAllItems();
            cmbNamaObat.addItem("-- Pilih Obat --");
            for (Obat o : allObat) cmbNamaObat.addItem(o.getNamaObat() + " (Stok: " + o.getStok() + ")");
        } catch (Exception e) {
            cmbNamaObat.addItem("(Tidak dapat memuat)");
        }
    }

    private void generateNoNota() {
        try { txtNoNota.setText(notaDAO.generateNoNota()); }
        catch (Exception e) { txtNoNota.setText("INV-001"); }
    }

    private JPanel createSectionHeader(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UIConstants.SECONDARY, getWidth(), 0, UIConstants.BG_DARK);
                g2.setPaint(gp);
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
        JLabel lbl = UIHelper.createLabel(title, 20, Color.WHITE);
        JLabel sub = UIHelper.createLabel(subtitle, 12, UIConstants.TEXT_GRAY);
        JPanel txtPanel = new JPanel(new GridLayout(2, 1));
        txtPanel.setOpaque(false);
        txtPanel.add(lbl);
        txtPanel.add(sub);
        panel.add(txtPanel, BorderLayout.WEST);
        return panel;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }
}
