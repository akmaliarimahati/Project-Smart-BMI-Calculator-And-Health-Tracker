package frontend;

import backend.BMIController;
import backend.KalkulatorBMI;
import backend.RiwayatBMI;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainBMIFrame extends JFrame {
    private static final Color WARNA_BG = new Color(240, 244, 248);
    private static final Color WARNA_HEADER = new Color(44, 62, 80);
    private static final Color WARNA_HIJAU = new Color(39, 174, 96);
    private static final Color WARNA_MERAH_TOMBOL = new Color(231, 76, 60);
    private static final Color WARNA_KUNING_KURUS = new Color(243, 156, 18);
    private static final Color WARNA_MERAH_TEKS = new Color(192, 57, 43);
    private static final Color WARNA_TEKS_DEFAULT = new Color(44, 62, 80);

    private final BMIController controller;
    private JTextField txtNama;
    private JTextField txtBerat;
    private JTextField txtTinggi;

    private JLabel lblSkorWHO;
    private JLabel lblKategoriWHO;
    private JLabel lblBatasWHO;
    private JTextArea txtMakananWHO;
    private JTextArea txtOlahragaWHO;
    private JLabel lblSkorAsia;
    private JLabel lblKategoriAsia;
    private JLabel lblBatasAsia;
    private JTextArea txtMakananAsia;
    private JTextArea txtOlahragaAsia;

    private DefaultTableModel tableModel;
    private JTable tabelRiwayat;
    private JLabel lblJumlahData;
    private final ArrayList<Integer> idRiwayatPerBaris = new ArrayList<>();

    public MainBMIFrame() {
        controller = new BMIController();
        initUI();
        muatUlangTabel();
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
        contentPane.add(buatHeaderPanel(), BorderLayout.NORTH);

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
                        " Input Data Pengguna ", TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 13), WARNA_HEADER),
                new EmptyBorder(10, 14, 12, 14)));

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

        tambahBarisForm(formPanel, gbc, 0, "Nama Lengkap:", txtNama, labelFont);
        tambahBarisForm(formPanel, gbc, 1, "Berat Badan (kg):", txtBerat, labelFont);
        tambahBarisForm(formPanel, gbc, 2, "Tinggi Badan (cm):", txtTinggi, labelFont);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JLabel lblRumus = new JLabel("<html><i>Rumus: BMI = Berat (kg) / [Tinggi (m)]&sup2;</i></html>");
        lblRumus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblRumus.setForeground(new Color(100, 110, 120));
        formPanel.add(lblRumus, gbc);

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
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(206, 214, 224)),
                        " Hasil Perhitungan & Rekomendasi ",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 13), WARNA_HEADER),
                new EmptyBorder(8, 10, 10, 10)));

        JPanel panelWHO = buatKartuHasil("Standar WHO Global");
        lblSkorWHO = (JLabel) panelWHO.getClientProperty("skor");
        lblKategoriWHO = (JLabel) panelWHO.getClientProperty("kategori");
        lblBatasWHO = (JLabel) panelWHO.getClientProperty("batas");
        txtMakananWHO = (JTextArea) panelWHO.getClientProperty("makanan");
        txtOlahragaWHO = (JTextArea) panelWHO.getClientProperty("olahraga");
        panel.add(panelWHO);

        JPanel panelAsia = buatKartuHasil("Standar Asia-Pasifik");
        lblSkorAsia = (JLabel) panelAsia.getClientProperty("skor");
        lblKategoriAsia = (JLabel) panelAsia.getClientProperty("kategori");
        lblBatasAsia = (JLabel) panelAsia.getClientProperty("batas");
        txtMakananAsia = (JTextArea) panelAsia.getClientProperty("makanan");
        txtOlahragaAsia = (JTextArea) panelAsia.getClientProperty("olahraga");
        panel.add(panelAsia);
        return panel;
    }

    private JPanel buatKartuHasil(String judul) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(248, 250, 252));
        card.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(223, 230, 233)),
                judul, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), WARNA_HEADER));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 6, 3, 6);
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        JPanel ringkasan = new JPanel(new GridLayout(1, 2, 8, 0));
        ringkasan.setOpaque(false);
        JLabel skor = new JLabel("-");
        skor.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel kategori = new JLabel("-");
        kategori.setFont(new Font("SansSerif", Font.BOLD, 12));
        JPanel skorBox = new JPanel(new BorderLayout());
        skorBox.setOpaque(false);
        skorBox.add(new JLabel("SKOR BMI"), BorderLayout.NORTH);
        skorBox.add(skor, BorderLayout.CENTER);
        JPanel kategoriBox = new JPanel(new BorderLayout());
        kategoriBox.setOpaque(false);
        kategoriBox.add(new JLabel("KATEGORI"), BorderLayout.NORTH);
        kategoriBox.add(kategori, BorderLayout.CENTER);
        ringkasan.add(skorBox);
        ringkasan.add(kategoriBox);
        card.add(ringkasan, gbc);

        gbc.gridy = 1;
        JLabel batas = new JLabel("-");
        batas.setFont(new Font("SansSerif", Font.BOLD, 12));
        JPanel batasPanel = new JPanel(new BorderLayout());
        batasPanel.setOpaque(false);
        JLabel batasJudul = new JLabel("Batas Normal:");
        batasJudul.setFont(new Font("SansSerif", Font.BOLD, 11));
        batasPanel.add(batasJudul, BorderLayout.WEST);
        batasPanel.add(batas, BorderLayout.EAST);
        card.add(batasPanel, gbc);

        JTextArea makanan = buatTextAreaSaran();
        gbc.gridy = 2;
        JLabel labelMakanan = new JLabel("Saran Makanan:");
        labelMakanan.setFont(new Font("SansSerif", Font.BOLD, 11));
        card.add(labelMakanan, gbc);
        gbc.gridy = 3;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        JScrollPane scrollMakanan = new JScrollPane(makanan);
        scrollMakanan.setPreferredSize(new Dimension(180, 48));
        card.add(scrollMakanan, gbc);

        JTextArea olahraga = buatTextAreaSaran();
        gbc.gridy = 4;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel labelOlahraga = new JLabel("Saran Olahraga:");
        labelOlahraga.setFont(new Font("SansSerif", Font.BOLD, 11));
        card.add(labelOlahraga, gbc);
        gbc.gridy = 5;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        JScrollPane scrollOlahraga = new JScrollPane(olahraga);
        scrollOlahraga.setPreferredSize(new Dimension(180, 48));
        card.add(scrollOlahraga, gbc);

        card.putClientProperty("skor", skor);
        card.putClientProperty("kategori", kategori);
        card.putClientProperty("batas", batas);
        card.putClientProperty("makanan", makanan);
        card.putClientProperty("olahraga", olahraga);
        return card;
    }

    private JTextArea buatTextAreaSaran() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 11));
        area.setBackground(new Color(248, 250, 252));
        area.setForeground(new Color(52, 73, 94));
        area.setBorder(new EmptyBorder(5, 7, 5, 7));
        return area;
    }

    private JPanel buatPanelRiwayat() {
        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(206, 214, 224)),
                        " Riwayat Perhitungan BMI ", TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 13), WARNA_HEADER),
                new EmptyBorder(8, 14, 12, 14)));

        String[] kolom = {"No", "Nama", "Berat", "Tinggi", "Standar", "BMI",
                "Kategori", "Batas Normal", "Waktu"};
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

        int[] lebar = {35, 120, 65, 65, 140, 65, 140, 110, 145};
        for (int i = 0; i < lebar.length; i++) {
            tabelRiwayat.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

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

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i : new int[]{0, 2, 3, 5, 7}) {
            tabelRiwayat.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        panel.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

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

        try {
            controller.validasiInput(nama, beratStr, tinggiStr);
            double berat = Double.parseDouble(beratStr);
            double tinggi = Double.parseDouble(tinggiStr);

            // POLYMORPHISM: List<KalkulatorBMI> berisi BMIUmumWHO dan BMIAsiaPasifik.
            List<KalkulatorBMI> hasil = controller.hitungDuaStandar(nama, berat, tinggi);
            KalkulatorBMI who = hasil.get(0);
            KalkulatorBMI asia = hasil.get(1);

            tampilkanHasil(who, lblSkorWHO, lblKategoriWHO, lblBatasWHO,
                    txtMakananWHO, txtOlahragaWHO);
            tampilkanHasil(asia, lblSkorAsia, lblKategoriAsia, lblBatasAsia,
                    txtMakananAsia, txtOlahragaAsia);

            controller.simpanRiwayat(hasil);
            muatUlangTabel();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Input berat badan dan tinggi badan harus berupa angka yang valid!",
                    "Error Input Numerik", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error Validasi Input", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            tampilkanErrorDatabase(ex);
        }
    }

    private void tampilkanHasil(KalkulatorBMI kalkulator, JLabel lblSkor, JLabel lblKategori,
                                JLabel lblBatas, JTextArea txtMakanan, JTextArea txtOlahraga) {
        lblSkor.setText(String.format(Locale.US, "%.2f", kalkulator.hitungBMI()));
        String kategori = kalkulator.getKategori();
        lblKategori.setText(kategori);
        lblKategori.setForeground(dapatkanWarnaKategori(kategori));
        lblBatas.setText(kalkulator.getBatasNormal());
        txtMakanan.setText(kalkulator.getSaranMakanan());
        txtMakanan.setCaretPosition(0);
        txtOlahraga.setText(kalkulator.getSaranOlahraga());
        txtOlahraga.setCaretPosition(0);
    }

    private void aksiHapusTerpilih() {
        int selectedRow = tabelRiwayat.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih baris riwayat pada tabel terlebih dahulu sebelum menghapus!",
                    "Tidak Ada Baris Dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus baris riwayat yang dipilih?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = idRiwayatPerBaris.get(selectedRow);
            if (controller.hapusRiwayat(id)) {
                muatUlangTabel();
            }
        } catch (SQLException ex) {
            tampilkanErrorDatabase(ex);
        }
    }

    private void muatUlangTabel() {
        tableModel.setRowCount(0);
        idRiwayatPerBaris.clear();
        try {
            List<RiwayatBMI> semuaData = controller.getSemuaRiwayat();
            for (int i = 0; i < semuaData.size(); i++) {
                RiwayatBMI r = semuaData.get(i);
                idRiwayatPerBaris.add(r.getIdRiwayat());
                tableModel.addRow(new Object[]{
                        i + 1,
                        r.getNama(),
                        String.format(Locale.US, "%.1f kg", r.getBeratBadan()),
                        String.format(Locale.US, "%.1f cm", r.getTinggiBadan()),
                        r.getStandar(),
                        String.format(Locale.US, "%.2f", r.getSkorBMI()),
                        r.getKategori(),
                        r.getBatasNormal(),
                        r.getWaktu()
                });
            }
            lblJumlahData.setText("Total data riwayat: " + semuaData.size());
        } catch (SQLException ex) {
            lblJumlahData.setText("Total data riwayat: tidak tersedia");
            tampilkanErrorDatabase(ex);
        }
    }

    private void aksiReset() {
        txtNama.setText("");
        txtBerat.setText("");
        txtTinggi.setText("");

        lblSkorWHO.setText("-");
        lblKategoriWHO.setText("-");
        lblKategoriWHO.setForeground(WARNA_TEKS_DEFAULT);
        lblBatasWHO.setText("-");
        txtMakananWHO.setText("");
        txtOlahragaWHO.setText("");

        lblSkorAsia.setText("-");
        lblKategoriAsia.setText("-");
        lblKategoriAsia.setForeground(WARNA_TEKS_DEFAULT);
        lblBatasAsia.setText("-");
        txtMakananAsia.setText("");
        txtOlahragaAsia.setText("");
        tabelRiwayat.clearSelection();
        txtNama.requestFocus();
    }

    private void tampilkanErrorDatabase(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Tidak dapat terhubung atau menjalankan operasi PostgreSQL.\n"
                        + "Periksa PostgreSQL aktif, database db_smartbmi, "
                        + "serta user/password (postgres/postgres).\n\n"
                        + "Detail: " + ex.getMessage(),
                "Error Database PostgreSQL", JOptionPane.ERROR_MESSAGE);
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
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Gunakan Look and Feel bawaan jika Nimbus tidak tersedia.
        }

        SwingUtilities.invokeLater(() -> {
            MainBMIFrame frame = new MainBMIFrame();
            frame.setVisible(true);
        });
    }
}
