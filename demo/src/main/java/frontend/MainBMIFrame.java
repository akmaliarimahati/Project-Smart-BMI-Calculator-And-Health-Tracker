package frontend;

import backend.BMIAsiaPasifik;
import backend.BMIController;
import backend.BMIUmumWHO;
import backend.KalkulatorBMI;
import backend.RiwayatBMI;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Locale;

/**
 * FRONTEND GUI (Swing JFrame).
 * Terpisah dari logika bisnis backend dan berkomunikasi melalui BMIController.
 */
public class MainBMIFrame extends JFrame {

    // Palet warna sesuai spesifikasi
    private static final Color WARNA_BG = new Color(240, 244, 248);
    private static final Color WARNA_HEADER = new Color(44, 62, 80);
    private static final Color WARNA_HIJAU = new Color(39, 174, 96);
    private static final Color WARNA_MERAH_TOMBOL = new Color(231, 76, 60);
    private static final Color WARNA_KUNING_KURUS = new Color(243, 156, 18);
    private static final Color WARNA_MERAH_TEKS = new Color(192, 57, 43);
    private static final Color WARNA_TEKS_DEFAULT = new Color(44, 62, 80);

    private final BMIController controller;

    // Komponen Input (F-01 & F-02)
    private JTextField txtNama;
    private JTextField txtBerat;
    private JTextField txtTinggi;
    private JComboBox<String> cmbStandar;

    // Komponen Hasil (F-04)
    private JLabel lblSkorBMI;
    private JLabel lblKategori;
    private JLabel lblBatasNormal;
    private JTextArea txtSaranMakanan;
    private JTextArea txtSaranOlahraga;

    // Komponen Riwayat (F-05)
    private DefaultTableModel tableModel;
    private JTable tabelRiwayat;
    private JLabel lblJumlahData;

    public MainBMIFrame() {
        this.controller = new BMIController();
        initUI();
    }

    private void initUI() {
        setTitle("SmartBMI Calculator & Health Tracker");
        setSize(940, 670);
        setMinimumSize(new Dimension(880, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel contentPane = new JPanel(new BorderLayout(0, 12));
        contentPane.setBackground(WARNA_BG);
        setContentPane(contentPane);

        // Header Banner
        contentPane.add(buatHeaderPanel(), BorderLayout.NORTH);

        // Area Konten Utama
        JPanel mainContainer = new JPanel(new BorderLayout(12, 12));
        mainContainer.setOpaque(false);
        mainContainer.setBorder(new EmptyBorder(0, 15, 15, 15));

        JPanel topSplitPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        topSplitPanel.setOpaque(false);
        topSplitPanel.add(buatPanelInput());
        topSplitPanel.add(buatPanelHasil());

        mainContainer.add(topSplitPanel, BorderLayout.NORTH);
        mainContainer.add(buatPanelRiwayat(), BorderLayout.CENTER);

        contentPane.add(mainContainer, BorderLayout.CENTER);
    }

    private JPanel buatHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(WARNA_HEADER);
        headerPanel.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lblJudul = new JLabel("SmartBMI Calculator & Health Tracker");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblSubjudul = new JLabel("Standar WHO Global & Asia-Pasifik");
        lblSubjudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubjudul.setForeground(new Color(200, 214, 229));

        headerPanel.add(lblJudul, BorderLayout.WEST);
        headerPanel.add(lblSubjudul, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel buatPanelInput() {
        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(206, 214, 224)),
                        " Input Data Pengguna ",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 13), WARNA_HEADER
                ),
                new EmptyBorder(10, 14, 12, 14)
        ));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("SansSerif", Font.BOLD, 12);
        Font inputFont = new Font("SansSerif", Font.PLAIN, 13);

        txtNama = new JTextField();
        txtNama.setFont(inputFont);
        txtBerat = new JTextField();
        txtBerat.setFont(inputFont);
        txtTinggi = new JTextField();
        txtTinggi.setFont(inputFont);

        cmbStandar = new JComboBox<>(new String[]{
                "Standar WHO Global",
                "Standar Asia-Pasifik"
        });
        cmbStandar.setFont(inputFont);

        tambahBarisForm(formPanel, gbc, 0, "Nama Lengkap:", txtNama, labelFont);
        tambahBarisForm(formPanel, gbc, 1, "Berat Badan (kg):", txtBerat, labelFont);
        tambahBarisForm(formPanel, gbc, 2, "Tinggi Badan (cm):", txtTinggi, labelFont);
        tambahBarisForm(formPanel, gbc, 3, "Standar Klasifikasi:", cmbStandar, labelFont);

        // Info rumus
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 4, 4, 4);
        JLabel lblRumus = new JLabel("<html><i>Rumus: BMI = Berat (kg) / [Tinggi (m)]&sup2;</i></html>");
        lblRumus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblRumus.setForeground(new Color(100, 110, 120));
        formPanel.add(lblRumus, gbc);

        // Tombol Hitung & Reset
        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombolPanel.setOpaque(false);

        JButton btnReset = buatTombolBerwarna("Reset", WARNA_MERAH_TOMBOL);
        btnReset.addActionListener(e -> aksiReset());

        JButton btnHitung = buatTombolBerwarna("Hitung BMI", WARNA_HIJAU);
        btnHitung.addActionListener(e -> aksiHitungBMI());

        tombolPanel.add(btnReset);
        tombolPanel.add(btnHitung);

        panel.add(formPanel, BorderLayout.CENTER);
        panel.add(tombolPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void tambahBarisForm(JPanel form, GridBagConstraints gbc, int row,
                                 String labelText, Component field, Font labelFont) {
        gbc.gridy = row;
        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.weightx = 0.35;
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        label.setForeground(WARNA_TEKS_DEFAULT);
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        field.setPreferredSize(new Dimension(180, 30));
        form.add(field, gbc);
    }

    private JPanel buatPanelHasil() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(206, 214, 224)),
                        " Hasil Perhitungan & Rekomendasi ",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 13), WARNA_HEADER
                ),
                new EmptyBorder(8, 14, 12, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Baris 0: Skor BMI & Kategori
        JPanel ringkasanPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        ringkasanPanel.setBackground(new Color(248, 250, 252));
        ringkasanPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(223, 230, 233)),
                new EmptyBorder(8, 10, 8, 10)
        ));

        JPanel skorBox = new JPanel(new BorderLayout());
        skorBox.setOpaque(false);
        JLabel lblJudulSkor = new JLabel("SKOR BMI");
        lblJudulSkor.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblJudulSkor.setForeground(new Color(110, 120, 130));
        lblSkorBMI = new JLabel("-");
        lblSkorBMI.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblSkorBMI.setForeground(WARNA_TEKS_DEFAULT);
        skorBox.add(lblJudulSkor, BorderLayout.NORTH);
        skorBox.add(lblSkorBMI, BorderLayout.CENTER);

        JPanel katBox = new JPanel(new BorderLayout());
        katBox.setOpaque(false);
        JLabel lblJudulKat = new JLabel("KATEGORI");
        lblJudulKat.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblJudulKat.setForeground(new Color(110, 120, 130));
        lblKategori = new JLabel("-");
        lblKategori.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblKategori.setForeground(WARNA_TEKS_DEFAULT);
        katBox.add(lblJudulKat, BorderLayout.NORTH);
        katBox.add(lblKategori, BorderLayout.CENTER);

        ringkasanPanel.add(skorBox);
        ringkasanPanel.add(katBox);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        panel.add(ringkasanPanel, gbc);

        // Baris 1: Batas Normal
        gbc.gridy = 1;
        JPanel batasPanel = new JPanel(new BorderLayout());
        batasPanel.setOpaque(false);
        JLabel lblTitleBatas = new JLabel("Batas Normal Standar Terpilih:");
        lblTitleBatas.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTitleBatas.setForeground(WARNA_TEKS_DEFAULT);
        lblBatasNormal = new JLabel("-");
        lblBatasNormal.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblBatasNormal.setForeground(WARNA_HEADER);
        batasPanel.add(lblTitleBatas, BorderLayout.WEST);
        batasPanel.add(lblBatasNormal, BorderLayout.EAST);
        panel.add(batasPanel, gbc);

        // Baris 2 & 3: Saran Makanan
        gbc.gridy = 2;
        JLabel lblMakanan = new JLabel("Saran Makanan:");
        lblMakanan.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblMakanan.setForeground(WARNA_TEKS_DEFAULT);
        panel.add(lblMakanan, gbc);

        gbc.gridy = 3;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        txtSaranMakanan = buatTextAreaSaran();
        JScrollPane scrollMakanan = new JScrollPane(txtSaranMakanan);
        scrollMakanan.setPreferredSize(new Dimension(200, 56));
        panel.add(scrollMakanan, gbc);

        // Baris 4 & 5: Saran Olahraga
        gbc.gridy = 4;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel lblOlahraga = new JLabel("Saran Olahraga:");
        lblOlahraga.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblOlahraga.setForeground(WARNA_TEKS_DEFAULT);
        panel.add(lblOlahraga, gbc);

        gbc.gridy = 5;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        txtSaranOlahraga = buatTextAreaSaran();
        JScrollPane scrollOlahraga = new JScrollPane(txtSaranOlahraga);
        scrollOlahraga.setPreferredSize(new Dimension(200, 56));
        panel.add(scrollOlahraga, gbc);

        return panel;
    }

    private JTextArea buatTextAreaSaran() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 12));
        area.setBackground(new Color(248, 250, 252));
        area.setForeground(new Color(52, 73, 94));
        area.setBorder(new EmptyBorder(6, 8, 6, 8));
        return area;
    }

    private JPanel buatPanelRiwayat() {
        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(206, 214, 224)),
                        " Riwayat Perhitungan BMI ",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 13), WARNA_HEADER
                ),
                new EmptyBorder(8, 14, 12, 14)
        ));

        String[] kolom = {"No", "Nama", "Berat", "Tinggi", "Standar", "BMI", "Kategori", "Waktu"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelRiwayat = new JTable(tableModel);
        tabelRiwayat.setRowHeight(26);
        tabelRiwayat.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabelRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelRiwayat.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabelRiwayat.getTableHeader().setReorderingAllowed(false);

        // Atur lebar kolom agar proporsional
        tabelRiwayat.getColumnModel().getColumn(0).setPreferredWidth(35);
        tabelRiwayat.getColumnModel().getColumn(1).setPreferredWidth(140);
        tabelRiwayat.getColumnModel().getColumn(2).setPreferredWidth(65);
        tabelRiwayat.getColumnModel().getColumn(3).setPreferredWidth(65);
        tabelRiwayat.getColumnModel().getColumn(4).setPreferredWidth(140);
        tabelRiwayat.getColumnModel().getColumn(5).setPreferredWidth(65);
        tabelRiwayat.getColumnModel().getColumn(6).setPreferredWidth(140);
        tabelRiwayat.getColumnModel().getColumn(7).setPreferredWidth(145);

        // Pewarnaan sel kolom Kategori (kolom ke-6) di tabel
        tabelRiwayat.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (!isSelected && value != null) {
                    c.setForeground(dapatkanWarnaKategori(value.toString()));
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
                return c;
            }
        });

        // Rata tengah untuk No, Berat, Tinggi, dan BMI
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tabelRiwayat.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tabelRiwayat.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tabelRiwayat.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tabelRiwayat.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(tabelRiwayat);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panel aksi bawah tabel
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        lblJumlahData = new JLabel("Total data riwayat: 0");
        lblJumlahData.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblJumlahData.setForeground(new Color(100, 110, 120));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);

        JButton btnMuatUlang = buatTombolBerwarna("Muat Ulang", WARNA_HEADER);
        btnMuatUlang.addActionListener(e -> muatUlangTabel());

        JButton btnHapus = buatTombolBerwarna("Hapus Terpilih", WARNA_MERAH_TOMBOL);
        btnHapus.addActionListener(e -> aksiHapusTerpilih());

        btnPanel.add(btnMuatUlang);
        btnPanel.add(btnHapus);

        bottomBar.add(lblJumlahData, BorderLayout.WEST);
        bottomBar.add(btnPanel, BorderLayout.EAST);

        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    private JButton buatTombolBerwarna(String teks, Color warnaLatar) {
        JButton tombol = new JButton(teks);
        tombol.setBackground(warnaLatar);
        tombol.setForeground(Color.WHITE);
        tombol.setFont(new Font("SansSerif", Font.BOLD, 12));
        tombol.setOpaque(true);
        tombol.setBorderPainted(false);
        tombol.setFocusPainted(false);
        tombol.setPreferredSize(new Dimension(130, 34));
        return tombol;
    }

    private void aksiHitungBMI() {
        String nama = txtNama.getText().trim();
        String beratStr = txtBerat.getText().trim();
        String tinggiStr = txtTinggi.getText().trim();
        String standar = (String) cmbStandar.getSelectedItem();

        try {
            // F-03: Validasi melalui controller; tangani NumberFormatException & IllegalArgumentException
            controller.validasiInput(nama, beratStr, tinggiStr);

            double berat = Double.parseDouble(beratStr);
            double tinggi = Double.parseDouble(tinggiStr);

            // POLYMORPHISM: Variabel dideklarasikan bertipe abstract superclass KalkulatorBMI,
            // lalu diinisialisasi secara dinamis menjadi BMIUmumWHO atau BMIAsiaPasifik
            // sesuai standar yang dipilih pada JComboBox.
            KalkulatorBMI kalkulator;
            if ("Standar WHO Global".equals(standar)) {
                kalkulator = new BMIUmumWHO(nama, berat, tinggi);
            } else {
                kalkulator = new BMIAsiaPasifik(nama, berat, tinggi);
            }

            double skorBMI = kalkulator.hitungBMI();
            String kategori = kalkulator.getKategori();

            // F-04: Tampilkan hasil dan rekomendasi kesehatan
            lblSkorBMI.setText(String.format(Locale.US, "%.2f", skorBMI));
            lblKategori.setText(kategori);
            lblKategori.setForeground(dapatkanWarnaKategori(kategori));
            lblBatasNormal.setText(kalkulator.getBatasNormal());
            txtSaranMakanan.setText(kalkulator.getSaranMakanan());
            txtSaranMakanan.setCaretPosition(0);
            txtSaranOlahraga.setText(kalkulator.getSaranOlahraga());
            txtSaranOlahraga.setCaretPosition(0);

            // Simpan ke controller dan perbarui JTable
            controller.tambahRiwayat(kalkulator, standar);
            muatUlangTabel();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Input berat badan dan tinggi badan harus berupa angka yang valid!",
                    "Error Input Numerik",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error Validasi Input",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void aksiHapusTerpilih() {
        int selectedRow = tabelRiwayat.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih baris riwayat pada tabel terlebih dahulu sebelum menghapus!",
                    "Tidak Ada Baris Dipilih",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        boolean berhasil = controller.hapusRiwayat(selectedRow);
        if (berhasil) {
            muatUlangTabel();
        }
    }

    private void muatUlangTabel() {
        tableModel.setRowCount(0);
        ArrayList<RiwayatBMI> semuaData = controller.getSemuaRiwayat();
        for (int i = 0; i < semuaData.size(); i++) {
            RiwayatBMI r = semuaData.get(i);
            Object[] rowData = {
                    i + 1,
                    r.getNama(),
                    String.format(Locale.US, "%.1f kg", r.getBeratBadan()),
                    String.format(Locale.US, "%.1f cm", r.getTinggiBadan()),
                    r.getStandar(),
                    String.format(Locale.US, "%.2f", r.getSkorBMI()),
                    r.getKategori(),
                    r.getWaktu()
            };
            tableModel.addRow(rowData);
        }
        lblJumlahData.setText("Total data riwayat: " + semuaData.size());
    }

    private void aksiReset() {
        txtNama.setText("");
        txtBerat.setText("");
        txtTinggi.setText("");
        cmbStandar.setSelectedIndex(0);

        lblSkorBMI.setText("-");
        lblKategori.setText("-");
        lblKategori.setForeground(WARNA_TEKS_DEFAULT);
        lblBatasNormal.setText("-");
        txtSaranMakanan.setText("");
        txtSaranOlahraga.setText("");

        tabelRiwayat.clearSelection();
        txtNama.requestFocus();
    }

    private Color dapatkanWarnaKategori(String kategori) {
        if (kategori.contains("Kurus")) {
            return WARNA_KUNING_KURUS;
        } else if ("Normal".equals(kategori)) {
            return WARNA_HIJAU;
        } else {
            return WARNA_MERAH_TEKS;
        }
    }

    public static void main(String[] args) {
        // Mengaktifkan Nimbus Look and Feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Gunakan Look and Feel bawaan jika Nimbus tidak tersedia
        }

        SwingUtilities.invokeLater(() -> {
            MainBMIFrame frame = new MainBMIFrame();
            frame.setVisible(true);
        });
    }
}
