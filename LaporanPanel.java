package apotekk24.ui;

import apotekk24.dao.NotaDAO;
import apotekk24.dao.ObatDAO;
import apotekk24.model.NotaPenjualan;
import apotekk24.model.Obat;
import apotekk24.util.UIConstants;
import apotekk24.util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class LaporanPanel extends JPanel {
    private NotaDAO notaDAO = new NotaDAO();
    private ObatDAO obatDAO = new ObatDAO();
    private JTextArea reportArea;

    public LaporanPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        add(createSectionHeader("📊  Laporan Apotek", "Ringkasan dan statistik operasional"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(16, 24, 24, 24));

        JPanel btnCard = UIHelper.createCardPanel();
        btnCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton btnHarian = UIHelper.createPrimaryButton("📅 Laporan Hari Ini");
        JButton btnBulanan = UIHelper.createSecondaryButton("📆 Bulanan");
        JButton btnStok = UIHelper.createSecondaryButton("💊 Stok Kritis");
        btnCard.add(btnHarian);
        btnCard.add(btnBulanan);
        btnCard.add(btnStok);

        JPanel reportCard = UIHelper.createCardPanel();
        reportCard.setLayout(new BorderLayout());
        reportArea = UIHelper.createStyledTextArea(30, 60);
        reportArea.setFont(UIConstants.fontMono(13));
        reportArea.setEditable(false);
        reportArea.setText(getWelcomeText());
        reportCard.add(UIHelper.styledScrollPane(reportArea), BorderLayout.CENTER);

        btnHarian.addActionListener(e -> generateLaporanHarian());
        btnBulanan.addActionListener(e -> generateLaporanBulanan());
        btnStok.addActionListener(e -> generateStokKritis());

        content.add(btnCard, BorderLayout.NORTH);
        content.add(reportCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private String getWelcomeText() {
        return """
            ╔══════════════════════════════════════════════════════╗
            ║          SISTEM LAPORAN APOTEK K24                   ║
            ╚══════════════════════════════════════════════════════╝
            
            Pilih jenis laporan di atas untuk menampilkan data:
            
              📅  Laporan Hari Ini  — Transaksi penjualan hari ini
              📆  Bulanan           — Rekap penjualan bulan ini
              💊  Stok Kritis       — Obat dengan stok menipis/habis
            
            ──────────────────────────────────────────────────────
            Apotek K24 — Sistem Manajemen Apotek
            """;
    }

    private void generateLaporanHarian() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            @Override protected String doInBackground() throws Exception {
                List<NotaPenjualan> all = notaDAO.getAllNota();
                String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
                List<NotaPenjualan> harian = all.stream()
                    .filter(n -> new SimpleDateFormat("yyyy-MM-dd").format(n.getTanggal()).equals(today))
                    .toList();
                double total = harian.stream().mapToDouble(NotaPenjualan::getTotalPembayaran).sum();
                StringBuilder sb = new StringBuilder();
                sb.append("╔══════════════════════════════════════════════════════╗\n");
                sb.append("║         LAPORAN PENJUALAN HARIAN                     ║\n");
                sb.append("║  Tanggal: ").append(new SimpleDateFormat("dd MMMM yyyy").format(new Date())).append("                       ║\n");
                sb.append("╚══════════════════════════════════════════════════════╝\n\n");
                sb.append(String.format("  %-15s %-20s %-15s %s%n", "No Nota", "Pelanggan", "Kasir", "Total"));
                sb.append("  " + "─".repeat(65) + "\n");
                if (harian.isEmpty()) {
                    sb.append("  (Belum ada transaksi hari ini)\n");
                } else {
                    for (NotaPenjualan n : harian) {
                        sb.append(String.format("  %-15s %-20s %-15s %s%n",
                            n.getNoNota(),
                            truncate(n.getNamaPelanggan(), 18),
                            truncate(n.getNamaKasir(), 13),
                            UIHelper.formatRupiah(n.getTotalPembayaran())));
                    }
                }
                sb.append("  " + "─".repeat(65) + "\n");
                sb.append(String.format("  TOTAL %d transaksi: %s%n", harian.size(), UIHelper.formatRupiah(total)));
                return sb.toString();
            }
            @Override protected void done() {
                try { reportArea.setText(get()); reportArea.setCaretPosition(0); }
                catch (Exception e) { reportArea.setText("Gagal memuat laporan: " + e.getMessage()); }
            }
        };
        w.execute();
    }

    private void generateLaporanBulanan() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            @Override protected String doInBackground() throws Exception {
                List<NotaPenjualan> all = notaDAO.getAllNota();
                String month = new SimpleDateFormat("yyyy-MM").format(new Date());
                List<NotaPenjualan> bulanan = all.stream()
                    .filter(n -> new SimpleDateFormat("yyyy-MM").format(n.getTanggal()).equals(month))
                    .toList();
                double total = bulanan.stream().mapToDouble(NotaPenjualan::getTotalPembayaran).sum();
                StringBuilder sb = new StringBuilder();
                sb.append("╔══════════════════════════════════════════════════════╗\n");
                sb.append("║         LAPORAN PENJUALAN BULANAN                    ║\n");
                sb.append("║  Bulan: ").append(new SimpleDateFormat("MMMM yyyy").format(new Date())).append("                          ║\n");
                sb.append("╚══════════════════════════════════════════════════════╝\n\n");
                sb.append(String.format("  Total Transaksi : %d%n", bulanan.size()));
                sb.append(String.format("  Total Pendapatan: %s%n%n", UIHelper.formatRupiah(total)));
                if (bulanan.size() > 0)
                    sb.append(String.format("  Rata-rata/transaksi: %s%n", UIHelper.formatRupiah(total / bulanan.size())));
                sb.append("\n  ").append("─".repeat(50)).append("\n");
                sb.append("  Daftar Transaksi:\n\n");
                for (NotaPenjualan n : bulanan) {
                    sb.append(String.format("  [%s] %s - %s - %s%n",
                        new SimpleDateFormat("dd/MM").format(n.getTanggal()),
                        n.getNoNota(), n.getNamaPelanggan(),
                        UIHelper.formatRupiah(n.getTotalPembayaran())));
                }
                return sb.toString();
            }
            @Override protected void done() {
                try { reportArea.setText(get()); reportArea.setCaretPosition(0); }
                catch (Exception e) { reportArea.setText("Gagal memuat laporan: " + e.getMessage()); }
            }
        };
        w.execute();
    }

    private void generateStokKritis() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            @Override protected String doInBackground() throws Exception {
                List<Obat> semua = obatDAO.getAllObat();
                List<Obat> kritis = semua.stream().filter(o -> o.getStok() <= 10).toList();
                List<Obat> habis = semua.stream().filter(o -> o.getStok() == 0).toList();
                StringBuilder sb = new StringBuilder();
                sb.append("╔══════════════════════════════════════════════════════╗\n");
                sb.append("║         LAPORAN STOK OBAT KRITIS                     ║\n");
                sb.append("╚══════════════════════════════════════════════════════╝\n\n");
                sb.append("  ❌ OBAT HABIS (" + habis.size() + "):\n");
                sb.append("  " + "─".repeat(50) + "\n");
                if (habis.isEmpty()) sb.append("  (Tidak ada obat yang habis)\n");
                else habis.forEach(o -> sb.append(String.format("  %-15s %s%n", o.getKodeObat(), o.getNamaObat())));
                sb.append("\n  ⚠️  STOK MENIPIS (≤ 10 unit, " + (kritis.size()-habis.size()) + " obat):\n");
                sb.append("  " + "─".repeat(50) + "\n");
                List<Obat> menipis = semua.stream().filter(o -> o.getStok() > 0 && o.getStok() <= 10).toList();
                if (menipis.isEmpty()) sb.append("  (Tidak ada obat yang menipis)\n");
                else menipis.forEach(o -> sb.append(String.format("  %-15s %-30s Stok: %d%n", o.getKodeObat(), o.getNamaObat(), o.getStok())));
                sb.append("\n  ✅ Total obat aman: ").append(semua.stream().filter(o -> o.getStok() > 10).count());
                return sb.toString();
            }
            @Override protected void done() {
                try { reportArea.setText(get()); reportArea.setCaretPosition(0); }
                catch (Exception e) { reportArea.setText("Gagal memuat laporan: " + e.getMessage()); }
            }
        };
        w.execute();
    }

    private String truncate(String s, int max) {
        if (s == null) return "-";
        return s.length() > max ? s.substring(0, max-1) + "…" : s;
    }

    private JPanel createSectionHeader(String title, String sub) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UIConstants.SECONDARY);
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(UIConstants.ACCENT);
                g2.fillRect(0,getHeight()-2,getWidth(),2);
                g2.dispose(); super.paintComponent(g);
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
