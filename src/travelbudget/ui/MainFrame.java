package travelbudget.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import travelbudget.model.BiayaMakanan;
import travelbudget.model.BiayaPenginapan;
import travelbudget.model.BiayaPerjalanan;
import travelbudget.model.BiayaTambahan;
import travelbudget.model.BiayaTransportasi;
import travelbudget.model.BiayaWisata;
import travelbudget.model.PengeluaranAktual;
import travelbudget.model.RencanaPerjalanan;

/**
 * Antarmuka utama Java Swing untuk aplikasi TravelBudget.
 */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color COLOR_AMAN = new Color(27, 127, 67);
    private static final Color COLOR_HAMPIR_HABIS = new Color(194, 115, 0);
    private static final Color COLOR_MELEBIHI = new Color(192, 43, 43);

    private transient RencanaPerjalanan rencana;

    // Tab 1: Rencana Perjalanan
    private JTextField txtDestinasi;
    private JTextField txtDurasi;
    private JTextField txtPeserta;
    private JTextField txtAnggaran;
    private JLabel lblRingkasanRencana;

    // Tab 2: Estimasi Biaya
    private JComboBox<String> cmbKategoriEstimasi;
    private JTextField txtNamaEstimasi;
    private JTextField txtHargaSatuan;
    private JLabel lblHargaSatuan;
    private JCheckBox chkPulangPergi;
    private JLabel lblMalam;
    private JTextField txtMalam;
    private JLabel lblRumusHint;
    private DefaultTableModel modelEstimasi;
    private JTable tblEstimasi;
    private JLabel lblTotalEstimasiTab;

    // Tab 3: Pengeluaran Aktual & Evaluasi
    private JComboBox<String> cmbKategoriAktual;
    private JTextField txtKeteranganAktual;
    private JTextField txtNominalAktual;
    private DefaultTableModel modelAktual;
    private JTable tblAktual;
    private DefaultTableModel modelRekap;

    // Ringkasan Evaluasi
    private JLabel lblEvalAnggaran;
    private JLabel lblEvalEstimasi;
    private JLabel lblEvalAktual;
    private JLabel lblEvalSelisih;
    private JLabel lblEvalSisa;
    private JLabel lblEvalStatus;
    private JProgressBar progressAnggaran;

    public MainFrame() {
        this.rencana = new RencanaPerjalanan("Yogyakarta", 4, 2, 2_500_000);
        initComponents();
        syncRencanaToForm();
        updateRingkasan();
    }

    private void initComponents() {
        setTitle("TravelBudget - Smart Travel Expense Planner");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setMinimumSize(new Dimension(880, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(createTopBar(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBorder(new EmptyBorder(0, 12, 12, 12));
        tabbedPane.addTab("1. Rencana Perjalanan", createTabRencana());
        tabbedPane.addTab("2. Estimasi Biaya", createTabEstimasi());
        tabbedPane.addTab("3. Pengeluaran Aktual & Evaluasi", createTabAktual());
        add(tabbedPane, BorderLayout.CENTER);

        updateEstimasiInputControls();
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(10, 10));
        topBar.setBorder(new EmptyBorder(12, 14, 4, 14));

        JLabel lblJudul = new JLabel("TravelBudget - Smart Travel Expense Planner");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));
        topBar.add(lblJudul, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnContoh = new JButton("Muat Contoh Yogyakarta");
        JButton btnSimpanFile = new JButton("Simpan File");
        JButton btnMuatFile = new JButton("Muat File");

        btnContoh.addActionListener(e -> muatContohYogyakarta());
        btnSimpanFile.addActionListener(e -> simpanKeFileAction());
        btnMuatFile.addActionListener(e -> muatDariFileAction());

        actionPanel.add(btnContoh);
        actionPanel.add(btnSimpanFile);
        actionPanel.add(btnMuatFile);
        topBar.add(actionPanel, BorderLayout.EAST);
        return topBar;
    }

    private JPanel createTabRencana() {
        JPanel container = new JPanel(new BorderLayout(12, 12));
        container.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Data Rencana Perjalanan"));
        GridBagConstraints gbc = createGbc();

        txtDestinasi = new JTextField(24);
        txtDurasi = new JTextField(10);
        txtPeserta = new JTextField(10);
        txtAnggaran = new JTextField(16);

        addFormRow(formPanel, gbc, 0, "Destinasi Perjalanan:", txtDestinasi);
        addFormRow(formPanel, gbc, 1, "Durasi (Hari):", txtDurasi);
        addFormRow(formPanel, gbc, 2, "Jumlah Peserta (Orang):", txtPeserta);
        addFormRow(formPanel, gbc, 3, "Total Anggaran (Rp):", txtAnggaran);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnSimpanRencana = new JButton("Simpan Rencana");
        JButton btnReset = new JButton("Buat Rencana Baru (Reset)");
        btnSimpanRencana.addActionListener(e -> simpanRencanaAction());
        btnReset.addActionListener(e -> resetRencanaAction());
        buttonRow.add(btnSimpanRencana);
        buttonRow.add(btnReset);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 6, 6, 6);
        formPanel.add(buttonRow, gbc);

        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("Ringkasan Rencana Aktif"));
        lblRingkasanRencana = new JLabel();
        lblRingkasanRencana.setBorder(new EmptyBorder(10, 12, 10, 12));
        lblRingkasanRencana.setVerticalAlignment(SwingConstants.TOP);
        infoPanel.add(lblRingkasanRencana, BorderLayout.CENTER);

        container.add(formPanel, BorderLayout.NORTH);
        container.add(infoPanel, BorderLayout.CENTER);
        return container;
    }

    private JPanel createTabEstimasi() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Tambah Estimasi Biaya (Sebelum Perjalanan)"));
        GridBagConstraints gbc = createGbc();

        cmbKategoriEstimasi = new JComboBox<>(RencanaPerjalanan.KATEGORI_LIST);
        txtNamaEstimasi = new JTextField(20);
        txtHargaSatuan = new JTextField(14);
        lblHargaSatuan = new JLabel("Harga Satuan (Rp):");
        chkPulangPergi = new JCheckBox("Pulang-Pergi (PP x2)");
        chkPulangPergi.setSelected(true);
        lblMalam = new JLabel("Jumlah Malam:");
        txtMalam = new JTextField("3", 6);
        lblRumusHint = new JLabel();
        lblRumusHint.setForeground(new Color(70, 90, 120));

        cmbKategoriEstimasi.addActionListener(e -> updateEstimasiInputControls());

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Kategori Biaya:"), gbc);
        gbc.gridx = 1;
        formPanel.add(cmbKategoriEstimasi, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Nama Item:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtNamaEstimasi, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(lblHargaSatuan, gbc);
        gbc.gridx = 1;
        formPanel.add(txtHargaSatuan, gbc);

        JPanel opsiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        opsiPanel.add(chkPulangPergi);
        opsiPanel.add(lblMalam);
        opsiPanel.add(txtMalam);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        formPanel.add(opsiPanel, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        formPanel.add(lblRumusHint, gbc);
        gbc.gridwidth = 1;

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnTambah = new JButton("Tambah Estimasi");
        JButton btnHapus = new JButton("Hapus Terpilih");
        btnTambah.addActionListener(e -> tambahEstimasiAction());
        btnHapus.addActionListener(e -> hapusEstimasiAction());
        btnPanel.add(btnTambah);
        btnPanel.add(btnHapus);

        gbc.gridx = 3;
        formPanel.add(btnPanel, gbc);

        String[] cols = {"No", "Kategori", "Nama Item", "Harga Satuan", "Rincian", "Subtotal"};
        modelEstimasi = createReadOnlyTableModel(cols);
        tblEstimasi = new JTable(modelEstimasi);
        configureTable(tblEstimasi, new int[]{0}, new int[]{3, 5});

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotalEstimasiTab = new JLabel("Total Estimasi: Rp0");
        lblTotalEstimasiTab.setFont(new Font("SansSerif", Font.BOLD, 14));
        bottomBar.add(lblTotalEstimasiTab);

        container.add(formPanel, BorderLayout.NORTH);
        container.add(new JScrollPane(tblEstimasi), BorderLayout.CENTER);
        container.add(bottomBar, BorderLayout.SOUTH);
        return container;
    }

    private JPanel createTabAktual() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        formPanel.setBorder(BorderFactory.createTitledBorder("Catat Pengeluaran Aktual (Saat / Setelah Perjalanan)"));

        cmbKategoriAktual = new JComboBox<>(RencanaPerjalanan.KATEGORI_LIST);
        txtKeteranganAktual = new JTextField(18);
        txtNominalAktual = new JTextField(12);
        JButton btnTambahAktual = new JButton("Tambah Pengeluaran");
        JButton btnHapusAktual = new JButton("Hapus Terpilih");

        btnTambahAktual.addActionListener(e -> tambahAktualAction());
        btnHapusAktual.addActionListener(e -> hapusAktualAction());

        formPanel.add(new JLabel("Kategori:"));
        formPanel.add(cmbKategoriAktual);
        formPanel.add(new JLabel("Keterangan:"));
        formPanel.add(txtKeteranganAktual);
        formPanel.add(new JLabel("Nominal (Rp):"));
        formPanel.add(txtNominalAktual);
        formPanel.add(btnTambahAktual);
        formPanel.add(btnHapusAktual);

        modelAktual = createReadOnlyTableModel(new String[]{"No", "Kategori", "Keterangan", "Nominal"});
        tblAktual = new JTable(modelAktual);
        configureTable(tblAktual, new int[]{0}, new int[]{3});

        modelRekap = createReadOnlyTableModel(new String[]{"Kategori", "Estimasi", "Aktual", "Selisih"});
        JTable tblRekap = new JTable(modelRekap);
        configureTable(tblRekap, new int[]{}, new int[]{1, 2, 3});

        JScrollPane spAktual = new JScrollPane(tblAktual);
        spAktual.setBorder(BorderFactory.createTitledBorder("Daftar Pengeluaran Aktual"));
        JScrollPane spRekap = new JScrollPane(tblRekap);
        spRekap.setBorder(BorderFactory.createTitledBorder("Rekap Estimasi vs Aktual per Kategori"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, spAktual, spRekap);
        splitPane.setResizeWeight(0.54);

        JPanel summaryPanel = createSummaryPanel();

        container.add(formPanel, BorderLayout.NORTH);
        container.add(splitPane, BorderLayout.CENTER);
        container.add(summaryPanel, BorderLayout.SOUTH);
        return container;
    }

    private JPanel createSummaryPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(10, 8));
        wrapper.setBorder(BorderFactory.createTitledBorder("Ringkasan & Status Anggaran"));

        JPanel metricsGrid = new JPanel(new GridLayout(2, 3, 12, 8));
        metricsGrid.setBorder(new EmptyBorder(6, 10, 4, 10));

        lblEvalAnggaran = createMetricLabel("Total Anggaran: Rp0", false);
        lblEvalEstimasi = createMetricLabel("Total Estimasi: Rp0", false);
        lblEvalAktual = createMetricLabel("Total Aktual: Rp0", true);
        lblEvalSelisih = createMetricLabel("Selisih dari Estimasi: Rp0", false);
        lblEvalSisa = createMetricLabel("Sisa Anggaran: Rp0", true);
        lblEvalStatus = createMetricLabel("Status: AMAN", true);

        metricsGrid.add(lblEvalAnggaran);
        metricsGrid.add(lblEvalEstimasi);
        metricsGrid.add(lblEvalAktual);
        metricsGrid.add(lblEvalSelisih);
        metricsGrid.add(lblEvalSisa);
        metricsGrid.add(lblEvalStatus);

        progressAnggaran = new JProgressBar(0, 100);
        progressAnggaran.setStringPainted(true);
        progressAnggaran.setPreferredSize(new Dimension(100, 24));

        JPanel progressPanel = new JPanel(new BorderLayout(8, 0));
        progressPanel.setBorder(new EmptyBorder(0, 10, 8, 10));
        progressPanel.add(new JLabel("Pemakaian Anggaran:"), BorderLayout.WEST);
        progressPanel.add(progressAnggaran, BorderLayout.CENTER);

        wrapper.add(metricsGrid, BorderLayout.CENTER);
        wrapper.add(progressPanel, BorderLayout.SOUTH);
        return wrapper;
    }

    private void simpanRencanaAction() {
        try {
            String destinasi = txtDestinasi.getText();
            int durasi = parsePositiveInt(txtDurasi.getText(), "Durasi");
            int peserta = parsePositiveInt(txtPeserta.getText(), "Jumlah peserta");
            double anggaran = parseRupiah(txtAnggaran.getText(), "Total anggaran");

            rencana.updateInfo(destinasi, durasi, peserta, anggaran);
            txtMalam.setText(String.valueOf(Math.max(1, durasi - 1)));
            updateEstimasiInputControls();
            updateRingkasan();
            JOptionPane.showMessageDialog(this, "Rencana perjalanan berhasil diperbarui.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void resetRencanaAction() {
        try {
            String destinasi = txtDestinasi.getText().isBlank() ? "Destinasi Baru" : txtDestinasi.getText().trim();
            int durasi = txtDurasi.getText().isBlank() ? 1 : parsePositiveInt(txtDurasi.getText(), "Durasi");
            int peserta = txtPeserta.getText().isBlank() ? 1 : parsePositiveInt(txtPeserta.getText(), "Jumlah peserta");
            double anggaran = txtAnggaran.getText().isBlank() ? 1_000_000 : parseRupiah(txtAnggaran.getText(), "Total anggaran");

            this.rencana = new RencanaPerjalanan(destinasi, durasi, peserta, anggaran);
            syncRencanaToForm();
            updateRingkasan();
            JOptionPane.showMessageDialog(this,
                    "Rencana baru dibuat. Daftar estimasi dan pengeluaran aktual dikosongkan.",
                    "Rencana Baru", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void tambahEstimasiAction() {
        try {
            String kategori = (String) cmbKategoriEstimasi.getSelectedItem();
            String nama = txtNamaEstimasi.getText();
            double hargaSatuan = parseRupiah(txtHargaSatuan.getText(), "Harga satuan");

            BiayaPerjalanan biaya;
            switch (kategori) {
                case "Transportasi" -> biaya = new BiayaTransportasi(
                        nama, hargaSatuan, rencana.getJumlahPeserta(), chkPulangPergi.isSelected());
                case "Penginapan" -> {
                    int malam = parsePositiveInt(txtMalam.getText(), "Jumlah malam");
                    biaya = new BiayaPenginapan(nama, hargaSatuan, malam);
                }
                case "Makanan" -> biaya = new BiayaMakanan(
                        nama, hargaSatuan, rencana.getDurasiHari(), rencana.getJumlahPeserta());
                case "Wisata" -> biaya = new BiayaWisata(
                        nama, hargaSatuan, rencana.getJumlahPeserta());
                default -> biaya = new BiayaTambahan(nama, hargaSatuan);
            }

            rencana.tambahEstimasi(biaya);
            txtNamaEstimasi.setText("");
            txtHargaSatuan.setText("");
            updateRingkasan();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void hapusEstimasiAction() {
        int selectedRow = tblEstimasi.getSelectedRow();
        if (selectedRow < 0) {
            showError("Pilih baris estimasi yang ingin dihapus terlebih dahulu.");
            return;
        }
        rencana.hapusEstimasi(selectedRow);
        updateRingkasan();
    }

    private void tambahAktualAction() {
        try {
            String kategori = (String) cmbKategoriAktual.getSelectedItem();
            String keterangan = txtKeteranganAktual.getText();
            double nominal = parseRupiah(txtNominalAktual.getText(), "Nominal pengeluaran");

            rencana.tambahAktual(new PengeluaranAktual(keterangan, kategori, nominal));
            txtKeteranganAktual.setText("");
            txtNominalAktual.setText("");
            updateRingkasan();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void hapusAktualAction() {
        int selectedRow = tblAktual.getSelectedRow();
        if (selectedRow < 0) {
            showError("Pilih baris pengeluaran aktual yang ingin dihapus terlebih dahulu.");
            return;
        }
        rencana.hapusAktual(selectedRow);
        updateRingkasan();
    }

    public void muatContohYogyakarta() {
        this.rencana = RencanaPerjalanan.buatContohYogyakarta();
        syncRencanaToForm();
        updateRingkasan();
    }

    private void simpanKeFileAction() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Data TravelBudget");
        chooser.setFileFilter(new FileNameExtensionFilter("File Teks TravelBudget (*.txt)", "txt"));
        chooser.setSelectedFile(new File(rencana.getDestinasi().toLowerCase(Locale.ROOT).replace(" ", "_") + ".txt"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path target = chooser.getSelectedFile().toPath();
            if (!target.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt")) {
                target = target.resolveSibling(target.getFileName() + ".txt");
            }
            try {
                rencana.simpanKeFile(target);
                JOptionPane.showMessageDialog(this, "Data berhasil disimpan ke:\n" + target,
                        "Simpan Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                showError("Gagal menyimpan file: " + ex.getMessage());
            }
        }
    }

    private void muatDariFileAction() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Muat Data TravelBudget");
        chooser.setFileFilter(new FileNameExtensionFilter("File Teks TravelBudget (*.txt)", "txt"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                this.rencana = RencanaPerjalanan.muatDariFile(chooser.getSelectedFile().toPath());
                syncRencanaToForm();
                updateRingkasan();
                JOptionPane.showMessageDialog(this, "Data rencana berhasil dimuat.",
                        "Muat Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException | IllegalArgumentException ex) {
                showError("Gagal memuat file: " + ex.getMessage());
            }
        }
    }

    private void syncRencanaToForm() {
        txtDestinasi.setText(rencana.getDestinasi());
        txtDurasi.setText(String.valueOf(rencana.getDurasiHari()));
        txtPeserta.setText(String.valueOf(rencana.getJumlahPeserta()));
        txtAnggaran.setText(String.valueOf(Math.round(rencana.getTotalAnggaran())));
        txtMalam.setText(String.valueOf(Math.max(1, rencana.getDurasiHari() - 1)));
        updateEstimasiInputControls();
    }

    private void updateEstimasiInputControls() {
        String kategori = (String) cmbKategoriEstimasi.getSelectedItem();
        if (kategori == null) {
            return;
        }
        chkPulangPergi.setVisible("Transportasi".equals(kategori));
        boolean isPenginapan = "Penginapan".equals(kategori);
        lblMalam.setVisible(isPenginapan);
        txtMalam.setVisible(isPenginapan);

        int durasi = rencana.getDurasiHari();
        int peserta = rencana.getJumlahPeserta();

        switch (kategori) {
            case "Transportasi" -> {
                lblHargaSatuan.setText("Tarif per Orang (Rp):");
                lblRumusHint.setText("Rumus: tarif x " + peserta + " peserta x (PP ? 2 : 1)");
            }
            case "Penginapan" -> {
                lblHargaSatuan.setText("Tarif per Malam (Rp):");
                lblRumusHint.setText("Rumus: tarif per malam x jumlah malam (default "
                        + Math.max(1, durasi - 1) + " malam)");
            }
            case "Makanan" -> {
                lblHargaSatuan.setText("Biaya Makan / Orang / Hari (Rp):");
                lblRumusHint.setText("Rumus: biaya per hari x " + durasi + " hari x " + peserta + " peserta");
            }
            case "Wisata" -> {
                lblHargaSatuan.setText("Harga Tiket per Orang (Rp):");
                lblRumusHint.setText("Rumus: harga tiket x " + peserta + " peserta");
            }
            default -> {
                lblHargaSatuan.setText("Nominal Tetap (Rp):");
                lblRumusHint.setText("Rumus: nominal tetap sesuai input");
            }
        }
    }

    public final void updateRingkasan() {
        int malamRekomendasi = Math.max(1, rencana.getDurasiHari() - 1);
        lblRingkasanRencana.setText("<html>"
                + "<b>Destinasi:</b> " + escapeHtml(rencana.getDestinasi()) + "<br>"
                + "<b>Durasi:</b> " + rencana.getDurasiHari() + " hari (" + malamRekomendasi + " malam)<br>"
                + "<b>Jumlah Peserta:</b> " + rencana.getJumlahPeserta() + " orang<br>"
                + "<b>Total Anggaran:</b> " + formatRupiah(rencana.getTotalAnggaran()) + "<br><br>"
                + "<b>Item Estimasi Tercatat:</b> " + rencana.getDaftarEstimasi().size() + " item<br>"
                + "<b>Pengeluaran Aktual Tercatat:</b> " + rencana.getDaftarAktual().size() + " transaksi"
                + "</html>");

        modelEstimasi.setRowCount(0);
        int noEst = 1;
        for (BiayaPerjalanan b : rencana.getDaftarEstimasi()) {
            modelEstimasi.addRow(new Object[]{
                noEst++,
                b.getKategori(),
                b.getNama(),
                formatRupiah(b.getHargaSatuan()),
                b.getRincian(),
                formatRupiah(b.hitungBiaya())
            });
        }

        modelAktual.setRowCount(0);
        int noAct = 1;
        for (PengeluaranAktual a : rencana.getDaftarAktual()) {
            modelAktual.addRow(new Object[]{
                noAct++,
                a.getKategori(),
                a.getKeterangan(),
                formatRupiah(a.getNominal())
            });
        }

        modelRekap.setRowCount(0);
        for (String kat : RencanaPerjalanan.KATEGORI_LIST) {
            double est = rencana.hitungEstimasiKategori(kat);
            double act = rencana.hitungAktualKategori(kat);
            double selisihKat = act - est;
            modelRekap.addRow(new Object[]{
                kat,
                formatRupiah(est),
                formatRupiah(act),
                formatSignedRupiah(selisihKat)
            });
        }

        double totalAnggaran = rencana.getTotalAnggaran();
        double totalEstimasi = rencana.hitungTotalEstimasi();
        double totalAktual = rencana.hitungTotalAktual();
        double selisih = rencana.hitungSelisihEstimasiAktual();
        double sisa = rencana.hitungSisaAnggaran();
        double persen = rencana.hitungPersentaseTerpakai();
        String status = rencana.getStatusAnggaran();

        lblTotalEstimasiTab.setText("Total Estimasi: " + formatRupiah(totalEstimasi));
        lblEvalAnggaran.setText("Total Anggaran: " + formatRupiah(totalAnggaran));
        lblEvalEstimasi.setText("Total Estimasi: " + formatRupiah(totalEstimasi));
        lblEvalAktual.setText("Total Aktual: " + formatRupiah(totalAktual));
        lblEvalSelisih.setText("Selisih dari Estimasi: " + formatSignedRupiah(selisih));
        lblEvalSisa.setText("Sisa Anggaran: " + formatRupiah(sisa));
        lblEvalStatus.setText("Status: " + status);

        Color statusColor = switch (status) {
            case "AMAN" -> COLOR_AMAN;
            case "HAMPIR HABIS" -> COLOR_HAMPIR_HABIS;
            default -> COLOR_MELEBIHI;
        };
        lblEvalStatus.setForeground(statusColor);
        lblEvalSisa.setForeground(sisa < 0 ? COLOR_MELEBIHI : Color.DARK_GRAY);

        int barValue = (int) Math.min(100, Math.max(0, Math.round(persen)));
        progressAnggaran.setValue(barValue);
        progressAnggaran.setForeground(statusColor);
        progressAnggaran.setString(String.format(Locale.of("id", "ID"), "%.1f%% terpakai (%s)", persen, status));
    }

    private static GridBagConstraints createGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private static void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private static DefaultTableModel createReadOnlyTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static void configureTable(JTable table, int[] centerCols, int[] rightCols) {
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int col : centerCols) {
            table.getColumnModel().getColumn(col).setCellRenderer(centerRenderer);
            table.getColumnModel().getColumn(col).setMaxWidth(45);
        }

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int col : rightCols) {
            table.getColumnModel().getColumn(col).setCellRenderer(rightRenderer);
        }
    }

    private static JLabel createMetricLabel(String text, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, 13));
        return label;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
    }

    private static int parsePositiveInt(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong.");
        }
        try {
            int value = Integer.parseInt(text.trim());
            if (value <= 0) {
                throw new IllegalArgumentException(fieldName + " harus lebih besar dari 0.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " harus berupa bilangan bulat yang valid.");
        }
    }

    private static double parseRupiah(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong.");
        }
        String cleaned = text.trim()
                .replace("Rp", "")
                .replace("rp", "")
                .replace(" ", "")
                .replace(".", "")
                .replace(",", ".");
        try {
            double value = Double.parseDouble(cleaned);
            if (value <= 0) {
                throw new IllegalArgumentException(fieldName + " harus lebih besar dari 0.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka yang valid.");
        }
    }

    public static String formatRupiah(double nilai) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.of("id", "ID"));
        nf.setMaximumFractionDigits(0);
        if (nilai < 0) {
            return "-Rp" + nf.format(Math.abs(Math.round(nilai)));
        }
        return "Rp" + nf.format(Math.round(nilai));
    }

    private static String formatSignedRupiah(double nilai) {
        if (nilai > 0) {
            return "+" + formatRupiah(nilai);
        }
        return formatRupiah(nilai);
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
