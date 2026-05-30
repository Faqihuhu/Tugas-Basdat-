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

public class EditObatPanel extends JPanel {

    private ObatDAO obatDAO = new ObatDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Obat> currentData;

    private JTextField txtKode, txtNama, txtHarga, txtStok;
    private JTextArea txtDeskripsi;
    private JButton btnSimpan, btnHapus, btnBaru;
    private JLabel lblFormTitle;
    private boolean isEditMode = false;

    public EditObatPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
        loadData();
    }

    private void buildUI() {
        add(createSectionHeader("✏️  Manajemen Data Obat", "Tambah, ubah, dan hapus data obat"), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(16, 24, 24, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 16);
        gbc.fill = GridBagConstraints.BOTH;


        JPanel formCard = UIHelper.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints fc = new GridBagConstraints();
        fc.insets = new Insets(7, 4, 7, 4);
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.weightx = 1.0;

        lblFormTitle = UIHelper.createLabel("➕  Tambah Obat Baru", 15, UIConstants.TEXT_WHITE);
        lblFormTitle.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0, UIConstants.BORDER),
            BorderFactory.createEmptyBorder(0,0,10,0)
        ));
        fc.gridy = 0; fc.gridx = 0; fc.gridwidth = 2;
        formCard.add(lblFormTitle, fc);
        fc.gridwidth = 1;

        txtKode = UIHelper.createStyledTextField("Contoh: M-01");
        txtNama = UIHelper.createStyledTextField("Nama obat...");
        txtHarga = UIHelper.createStyledTextField("15000");
        txtStok = UIHelper.createStyledTextField("100");
        txtDeskripsi = UIHelper.createStyledTextArea(3, 20);

        addFormRow(formCard, fc, 1, "Kode Obat *", txtKode);
        addFormRow(formCard, fc, 2, "Nama Obat *", txtNama);
        addFormRow(formCard, fc, 3, "Harga (Rp) *", txtHarga);
        addFormRow(formCard, fc, 4, "Stok *", txtStok);

        fc.gridy = 5; fc.gridx = 0; fc.weightx = 0.4;
        formCard.add(UIHelper.createLabel("Deskripsi", 12, UIConstants.TEXT_GRAY), fc);
        fc.gridx = 1; fc.weightx = 0.6;
        JScrollPane descScroll = UIHelper.styledScrollPane(txtDeskripsi);
        descScroll.setPreferredSize(new Dimension(0, 80));
        descScroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        formCard.add(descScroll, fc);


        fc.gridy = 6; fc.gridx = 0; fc.gridwidth = 2; fc.weighty = 0;
        fc.insets = new Insets(14, 4, 4, 4);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnPanel.setOpaque(false);

        btnBaru = UIHelper.createSecondaryButton("🆕 Baru");
        btnHapus = UIHelper.createDangerButton("🗑 Hapus");
        btnSimpan = UIHelper.createPrimaryButton("💾 Simpan");
        btnSimpan.setPreferredSize(new Dimension(130, 38));

        btnHapus.setEnabled(false);
        btnPanel.add(btnBaru);
        btnPanel.add(btnHapus);
        btnPanel.add(btnSimpan);

        formCard.add(btnPanel, fc);

        fc.gridy = 7; fc.weighty = 1.0;
        formCard.add(Box.createVerticalGlue(), fc);


        JPanel tableCard = UIHelper.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        tableHeader.add(UIHelper.createLabel("📋  Daftar Obat", 15, UIConstants.TEXT_WHITE), BorderLayout.WEST);
        JTextField txtSearch = UIHelper.createStyledTextField("Cari obat...");
        txtSearch.setPreferredSize(new Dimension(180, 32));
        JButton btnSearch = UIHelper.createPrimaryButton("Cari");
        btnSearch.setPreferredSize(new Dimension(70, 32));
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        searchRow.setOpaque(false);
        searchRow.add(txtSearch);
        searchRow.add(btnSearch);
        tableHeader.add(searchRow, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] cols = {"Kode", "Nama Obat", "Harga", "Stok"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = buildTable();
        tableCard.add(UIHelper.styledScrollPane(table), BorderLayout.CENTER);

        btnSearch.addActionListener(e -> {
            try {
                currentData = txtSearch.getText().isEmpty() ? obatDAO.getAllObat() : obatDAO.searchObat(txtSearch.getText());
                refreshTable(currentData);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
        });
        txtSearch.addActionListener(e -> btnSearch.doClick());


        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < currentData.size()) fillForm(currentData.get(row));
            }
        });

        btnSimpan.addActionListener(e -> simpanObat());
        btnHapus.addActionListener(e -> hapusObat());
        btnBaru.addActionListener(e -> clearForm());

  
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.38; gbc.weighty = 1;
        content.add(formCard, gbc);
        gbc.gridx = 1; gbc.weightx = 0.62; gbc.insets = new Insets(0,0,0,0);
        content.add(tableCard, gbc);

        add(content, BorderLayout.CENTER);
    }

    private JTable buildTable() {
        JTable t = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(row % 2 == 0 ? UIConstants.TABLE_ROW_EVEN : UIConstants.TABLE_ROW_ODD);
                c.setForeground(UIConstants.TEXT_LIGHT);
                if (isRowSelected(row)) { c.setBackground(UIConstants.TABLE_SELECT); c.setForeground(Color.WHITE); }
                if (c instanceof JLabel) ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return c;
            }
        };
        t.setBackground(UIConstants.BG_CARD);
        t.setForeground(UIConstants.TEXT_LIGHT);
        t.setFont(UIConstants.fontRegular(13));
        t.setRowHeight(38);
        t.setGridColor(UIConstants.BORDER);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(UIConstants.TABLE_SELECT);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JTableHeader header = t.getTableHeader();
        header.setBackground(UIConstants.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(UIConstants.fontBold(13));
        header.setPreferredSize(new Dimension(0, 40));

        t.getColumnModel().getColumn(0).setMaxWidth(90);
        t.getColumnModel().getColumn(2).setMaxWidth(110);
        t.getColumnModel().getColumn(3).setMaxWidth(70);
        return t;
    }

    private void addFormRow(JPanel card, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridy = row; gc.gridx = 0; gc.weightx = 0.4;
        card.add(UIHelper.createLabel(label, 12, UIConstants.TEXT_GRAY), gc);
        gc.gridx = 1; gc.weightx = 0.6;
        field.setPreferredSize(new Dimension(0, 36));
        card.add(field, gc);
    }

    private void fillForm(Obat obat) {
        isEditMode = true;
        lblFormTitle.setText("✏️  Edit Data Obat");
        txtKode.setText(obat.getKodeObat());
        txtKode.setEditable(false);
        txtKode.setForeground(UIConstants.ACCENT);
        txtNama.setText(obat.getNamaObat());
        txtHarga.setText(String.valueOf((long)obat.getHarga()));
        txtStok.setText(String.valueOf(obat.getStok()));
        txtDeskripsi.setText(obat.getDeskripsi() != null ? obat.getDeskripsi() : "");
        btnHapus.setEnabled(true);
        btnSimpan.setText("💾 Perbarui Data");
    }

    private void clearForm() {
        isEditMode = false;
        lblFormTitle.setText("➕  Tambah Obat Baru");
        txtKode.setText(""); txtKode.setEditable(true); txtKode.setForeground(UIConstants.TEXT_WHITE);
        txtNama.setText(""); txtHarga.setText(""); txtStok.setText(""); txtDeskripsi.setText("");
        btnHapus.setEnabled(false);
        btnSimpan.setText("💾 Simpan");
        table.clearSelection();
    }

    private void simpanObat() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String hargaStr = txtHarga.getText().trim();
        String stokStr = txtStok.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field bertanda * wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double harga = Double.parseDouble(hargaStr);
            int stok = Integer.parseInt(stokStr);
            Obat obat = new Obat(kode, nama, harga, stok, txtDeskripsi.getText());
            if (isEditMode) {
                obatDAO.updateObat(obat);
                JOptionPane.showMessageDialog(this, "Data obat berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } else {
                obatDAO.insertObat(obat);
                JOptionPane.showMessageDialog(this, "Obat baru berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            clearForm();
            loadData();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga dan stok harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusObat() {
        String kode = txtKode.getText().trim();
        if (kode.isEmpty()) return;
        int result = JOptionPane.showConfirmDialog(this,
            "Yakin hapus obat: " + txtNama.getText() + "?\nTindakan ini tidak dapat dibatalkan.",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            try {
                obatDAO.deleteObat(kode);
                JOptionPane.showMessageDialog(this, "Obat berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadData();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal hapus: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadData() {
        try {
            currentData = obatDAO.getAllObat();
            refreshTable(currentData);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable(List<Obat> list) {
        tableModel.setRowCount(0);
        for (Obat o : list) {
            tableModel.addRow(new Object[]{o.getKodeObat(), o.getNamaObat(), UIHelper.formatRupiah(o.getHarga()), o.getStok()});
        }
    }

    private JPanel createSectionHeader(String title, String sub) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UIConstants.SECONDARY);
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(UIConstants.ACCENT);
                g2.fillRect(0,getHeight()-2,getWidth(),2);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(16,24,16,24));
        panel.setPreferredSize(new Dimension(0,70));
        JPanel t = new JPanel(new GridLayout(2,1)); t.setOpaque(false);
        t.add(UIHelper.createLabel(title, 20, Color.WHITE));
        t.add(UIHelper.createLabel(sub, 12, UIConstants.TEXT_GRAY));
        panel.add(t, BorderLayout.WEST);
        return panel;
    }
}
