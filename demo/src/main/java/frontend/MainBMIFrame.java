package frontend;

import backend.BMIAsiaPasifik;
import backend.BMIController;
import backend.BMIUmumWHO;
import backend.KalkulatorBMI;
import backend.RiwayatBMI;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * FRONTEND GUI (Swing JFrame).
 * Tampilan modern flat tanpa sidebar, terhubung ke PostgreSQL melalui BMIController.
 */
public class MainBMIFrame extends JFrame {

    private static final Color WARNA_HEADER = new Color(44, 62, 80);          // #2C3E50
    private static final Color WARNA_BG = new Color(240, 244, 248);           // #F0F4F8
    private static final Color WARNA_BORDER = new Color(220, 227, 236);
    private static final Color WARNA_HIJAU = new Color(39, 174, 96);          // #27AE60
    private static final Color WARNA_MERAH_TOMBOL = new Color(231, 76, 60);   // #E74C3C
    private static final Color WARNA_KURUS = new Color(243, 156, 18);         // #F39C12
    private static final Color WARNA_MERAH_TEKS = new Color(192, 57, 43);     // #C0392B
    private static final Color WARNA_TEKS_UTAMA = new Color(30, 41, 59);
    private static final Color WARNA_TEKS_SEKUNDER = new Color(100, 116, 139);
    private static final Color WARNA_ZEBRA = new Color(248, 250, 252);
    private static final Color WARNA_BARIS_TERPILIH = new Color(219, 234, 254);

    private static final int DEFAULT_BARIS_PER_HALAMAN = 4;

    private final String fontFamily;
    private final BMIController controller;

    private JLabel lblStandarReferensi;

    private PlaceholderTextField txtNama;
    private JTextField txtBerat;
    private JTextField txtTinggi;
    private JComboBox<String> cmbStandar;

    private JLabel lblSkorBMI;
    private JLabel lblSatuanSkor;
    private BadgeLabel badgeKategori;
    private RoundedPanel badgeBatasNormal;
    private JLabel lblBatasNormal;
    private RangeBarPanel rangeBarPanel;
    private JTextArea txtSaranMakanan;
    private JTextArea txtSaranOlahraga;
    private JLabel lblCatatanHasil;
    private JLabel lblCetakRekomendasi;
    private RiwayatBMI hasilTerakhir;

    private JLabel lblSubjudulRiwayat;
    private DefaultTableModel tableModel;
    private JTable tabelRiwayat;
    private JScrollPane scrollPaneTabel;
    private Timer resizeDebounceTimer;
    private JLabel lblInfoFooter;
    private JLabel lblHalaman;
    private JButton btnSebelumnya;
    private JButton btnSelanjutnya;

    private List<RiwayatBMI> semuaRiwayat = new ArrayList<>();
    private final List<Integer> daftarIdHalaman = new ArrayList<>();
    private final List<RiwayatBMI> daftarRiwayatHalaman = new ArrayList<>();
    private int barisPerHalaman = DEFAULT_BARIS_PER_HALAMAN;
    private int currentPage = 1;
    private int latestIdRiwayat = -1;
    private boolean sedangMemuatTabel = false;
    private boolean sedangMemuatForm = false;

    public MainBMIFrame() {
        this.fontFamily = pilihFontTersedia();
        this.controller = new BMIController();
        initUI();
        muatUlangTabel();
    }

    private String pilihFontTersedia() {
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
        );
        if (installed.contains("Segoe UI")) {
            return "Segoe UI";
        }
        if (installed.contains("Inter")) {
            return "Inter";
        }
        return Font.SANS_SERIF;
    }

    private void initUI() {
        setTitle("SmartBMI Calculator & Health Tracker");
        setMinimumSize(new Dimension(1100, 720));
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel rootPane = new JPanel(new BorderLayout());
        rootPane.setBackground(WARNA_BG);
        setContentPane(rootPane);

        rootPane.add(buatHeaderPanel(), BorderLayout.NORTH);

        ScrollableBodyPanel bodyPanel = new ScrollableBodyPanel(new GridBagLayout());
        bodyPanel.setBackground(WARNA_BG);
        bodyPanel.setBorder(new EmptyBorder(8, 18, 10, 18));

        GridBagConstraints bodyGbc = new GridBagConstraints();
        bodyGbc.gridx = 0;
        bodyGbc.weightx = 1.0;

        bodyGbc.gridy = 0;
        bodyGbc.weighty = 0.0;
        bodyGbc.fill = GridBagConstraints.HORIZONTAL;
        bodyGbc.insets = new Insets(0, 0, 6, 0);
        bodyPanel.add(buatBarisInfo(), bodyGbc);

        JPanel middlePanel = new JPanel(new GridBagLayout());
        middlePanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 12);
        middlePanel.add(buatPanelInput(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.62;
        gbc.insets = new Insets(0, 0, 0, 0);
        middlePanel.add(buatPanelHasil(), gbc);

        bodyGbc.gridy = 1;
        bodyGbc.weighty = 0.0;
        bodyGbc.fill = GridBagConstraints.HORIZONTAL;
        bodyGbc.insets = new Insets(0, 0, 10, 0);
        bodyPanel.add(middlePanel, bodyGbc);

        bodyGbc.gridy = 2;
        bodyGbc.weighty = 1.0;
        bodyGbc.fill = GridBagConstraints.BOTH;
        bodyGbc.insets = new Insets(0, 0, 0, 0);
        bodyPanel.add(buatPanelRiwayat(), bodyGbc);

        JScrollPane outerScroll = new JScrollPane(
                bodyPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        outerScroll.setBorder(BorderFactory.createEmptyBorder());
        outerScroll.getViewport().setBackground(WARNA_BG);
        outerScroll.getVerticalScrollBar().setUnitIncrement(16);

        rootPane.add(outerScroll, BorderLayout.CENTER);

        pasangListenerKapasitasTabel();
    }

    private void pasangListenerKapasitasTabel() {
        resizeDebounceTimer = new Timer(100, e -> perbaruiKapasitasTabel());
        resizeDebounceTimer.setRepeats(false);

        scrollPaneTabel.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                resizeDebounceTimer.restart();
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                SwingUtilities.invokeLater(MainBMIFrame.this::perbaruiKapasitasTabel);
                resizeDebounceTimer.restart();
            }

            @Override
            public void componentResized(ComponentEvent e) {
                resizeDebounceTimer.restart();
            }
        });

        addWindowStateListener(e -> resizeDebounceTimer.restart());

        scrollPaneTabel.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && scrollPaneTabel.isShowing()) {
                SwingUtilities.invokeLater(this::perbaruiKapasitasTabel);
            }
        });
    }

    private JPanel buatHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WARNA_HEADER);
        header.setBorder(new EmptyBorder(8, 20, 8, 20));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftPanel.setOpaque(false);

        JPanel logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WARNA_HIJAU);
                g2.fill(new RoundRectangle2D.Double(0, 0, 36, 36, 10, 10));

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.0f));
                g2.draw(new RoundRectangle2D.Double(9, 9, 18, 18, 4, 4));
                g2.drawLine(14, 15, 22, 15);
                g2.drawLine(18, 15, 18, 22);
                g2.dispose();
            }
        };
        logoPanel.setOpaque(false);
        logoPanel.setPreferredSize(new Dimension(36, 36));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 1));
        titleBox.setOpaque(false);
        JLabel lblJudul = new JLabel("SmartBMI Calculator & Health Tracker");
        lblJudul.setFont(new Font(fontFamily, Font.BOLD, 16));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Hitung BMI & pantau riwayat kesehatan Anda");
        lblSub.setFont(new Font(fontFamily, Font.PLAIN, 12));
        lblSub.setForeground(new Color(203, 213, 225));

        titleBox.add(lblJudul);
        titleBox.add(lblSub);

        leftPanel.add(logoPanel);
        leftPanel.add(titleBox);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 2));
        rightPanel.setOpaque(false);

        RoundedPanel statusBadge = new RoundedPanel(
                18, new Color(30, 41, 59), new Color(71, 85, 105), new FlowLayout(FlowLayout.CENTER, 8, 5)
        );
        JPanel greenDot = buatDotPanel(WARNA_HIJAU, 8);
        JLabel lblStatus = new JLabel("System Active");
        lblStatus.setFont(new Font(fontFamily, Font.BOLD, 11));
        lblStatus.setForeground(Color.WHITE);
        statusBadge.add(greenDot);
        statusBadge.add(lblStatus);

        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(22, 163, 74));
                g2.fill(new Ellipse2D.Double(0, 0, 32, 32));

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(new Ellipse2D.Double(11.5, 7, 9, 9));
                g2.drawArc(7, 18, 18, 12, 0, 180);
                g2.dispose();
            }
        };
        avatarPanel.setOpaque(false);
        avatarPanel.setPreferredSize(new Dimension(32, 32));

        rightPanel.add(statusBadge);
        rightPanel.add(avatarPanel);

        header.add(leftPanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel buatBarisInfo() {
        JPanel infoBar = new JPanel(new BorderLayout());
        infoBar.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        JLabel lblBread1 = new JLabel("DASHBOARD");
        lblBread1.setFont(new Font(fontFamily, Font.BOLD, 11));
        lblBread1.setForeground(WARNA_TEKS_SEKUNDER);

        JLabel lblSlash = new JLabel("/");
        lblSlash.setFont(new Font(fontFamily, Font.PLAIN, 11));
        lblSlash.setForeground(WARNA_TEKS_SEKUNDER);

        JLabel lblBread2 = new JLabel("KALKULATOR & EVALUASI BMI");
        lblBread2.setFont(new Font(fontFamily, Font.BOLD, 11));
        lblBread2.setForeground(WARNA_HIJAU);

        RoundedPanel badgeVersi = new RoundedPanel(
                14, new Color(219, 234, 254), null, new FlowLayout(FlowLayout.CENTER, 10, 3)
        );
        JLabel lblVersi = new JLabel("Versi Klinis 2.4.1");
        lblVersi.setFont(new Font(fontFamily, Font.BOLD, 11));
        lblVersi.setForeground(new Color(30, 64, 175));
        badgeVersi.add(lblVersi);

        left.add(lblBread1);
        left.add(lblSlash);
        left.add(lblBread2);
        left.add(badgeVersi);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);

        JPanel checkIcon = buatCheckIcon(WARNA_HIJAU);
        JLabel lblPrefix = new JLabel("Standar Referensi:");
        lblPrefix.setFont(new Font(fontFamily, Font.PLAIN, 12));
        lblPrefix.setForeground(WARNA_TEKS_SEKUNDER);

        lblStandarReferensi = new JLabel("WHO Technical Report Series 854");
        lblStandarReferensi.setFont(new Font(fontFamily, Font.BOLD, 12));
        lblStandarReferensi.setForeground(WARNA_TEKS_UTAMA);

        right.add(checkIcon);
        right.add(lblPrefix);
        right.add(lblStandarReferensi);

        infoBar.add(left, BorderLayout.WEST);
        infoBar.add(right, BorderLayout.EAST);
        return infoBar;
    }

    private JPanel buatPanelInput() {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, WARNA_BORDER, WARNA_HIJAU, new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(10, 16, 10, 16));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);

        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleLeft.setOpaque(false);
        titleLeft.add(buatIkonJudul(true));
        JLabel lblTitle = new JLabel("Input Data Pengguna");
        lblTitle.setFont(new Font(fontFamily, Font.BOLD, 15));
        lblTitle.setForeground(WARNA_TEKS_UTAMA);
        titleLeft.add(lblTitle);

        RoundedPanel pillMetrik = new RoundedPanel(
                12, new Color(241, 245, 249), WARNA_BORDER, new FlowLayout(FlowLayout.CENTER, 10, 3)
        );
        JLabel lblMetrik = new JLabel("Metrik Standar");
        lblMetrik.setFont(new Font(fontFamily, Font.BOLD, 11));
        lblMetrik.setForeground(WARNA_TEKS_SEKUNDER);
        pillMetrik.add(lblMetrik);

        cardHeader.add(titleLeft, BorderLayout.WEST);
        cardHeader.add(pillMetrik, BorderLayout.EAST);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNama = new PlaceholderTextField("Masukkan nama lengkap...", fontFamily);
        txtBerat = new JTextField();
        txtTinggi = new JTextField();

        cmbStandar = new JComboBox<>(new String[]{
                "Standar WHO Global",
                "Standar Asia-Pasifik"
        });
        cmbStandar.setFont(new Font(fontFamily, Font.PLAIN, 13));
        cmbStandar.setPreferredSize(new Dimension(200, 30));
        cmbStandar.addActionListener(e -> {
            if (!sedangMemuatForm) {
                perbaruiInfoStandar();
            }
        });

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        formPanel.add(buatFieldInput("Nama Lengkap", "Wajib", txtNama, null, "user"), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 5, 0);
        formPanel.add(buatFieldInput("Berat Badan", "Satuan Kilogram", txtBerat, "kg", "weight"), gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        formPanel.add(buatFieldInput("Tinggi Badan", "Satuan Sentimeter", txtTinggi, "cm", "height"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 2, 0);
        formPanel.add(buatComboStandar(), gbc);

        JPanel buttonRow = new JPanel(new GridBagLayout());
        buttonRow.setOpaque(false);
        GridBagConstraints bgbc = new GridBagConstraints();
        bgbc.gridy = 0;
        bgbc.fill = GridBagConstraints.HORIZONTAL;

        JButton btnHitung = buatTombolFlat("Hitung BMI", WARNA_HIJAU, Color.WHITE);
        btnHitung.addActionListener(e -> aksiHitungBMI());

        JButton btnReset = buatTombolFlat("Reset", WARNA_MERAH_TOMBOL, Color.WHITE);
        btnReset.addActionListener(e -> aksiReset());

        bgbc.gridx = 0;
        bgbc.weightx = 0.68;
        bgbc.insets = new Insets(2, 0, 0, 8);
        buttonRow.add(btnHitung, bgbc);

        bgbc.gridx = 1;
        bgbc.weightx = 0.32;
        bgbc.insets = new Insets(2, 0, 0, 0);
        buttonRow.add(btnReset, bgbc);

        card.add(cardHeader, BorderLayout.NORTH);
        card.add(formPanel, BorderLayout.CENTER);
        card.add(buttonRow, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buatFieldInput(String labelKiri, String labelKanan, JTextField field,
                                  String suffix, String iconType) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 2));
        wrapper.setOpaque(false);

        JPanel labelRow = new JPanel(new BorderLayout());
        labelRow.setOpaque(false);
        JLabel lblLeft = new JLabel(labelKiri);
        lblLeft.setFont(new Font(fontFamily, Font.BOLD, 12));
        lblLeft.setForeground(WARNA_TEKS_UTAMA);

        JLabel lblRight = new JLabel(labelKanan);
        lblRight.setFont(new Font(fontFamily, Font.PLAIN, 11));
        lblRight.setForeground(WARNA_TEKS_SEKUNDER);

        labelRow.add(lblLeft, BorderLayout.WEST);
        labelRow.add(lblRight, BorderLayout.EAST);

        RoundedPanel inputBox = new RoundedPanel(10, new Color(248, 250, 252), WARNA_BORDER, new BorderLayout());
        inputBox.setPreferredSize(new Dimension(200, 30));

        JPanel iconPanel = buatIkonField(iconType);
        field.setBorder(new EmptyBorder(2, 4, 2, 8));
        field.setOpaque(false);
        field.setFont(new Font(fontFamily, Font.BOLD, 13));
        field.setForeground(WARNA_TEKS_UTAMA);

        inputBox.add(iconPanel, BorderLayout.WEST);
        inputBox.add(field, BorderLayout.CENTER);

        if (suffix != null) {
            JPanel suffixPanel = new JPanel(new BorderLayout());
            suffixPanel.setBackground(new Color(226, 232, 240));
            suffixPanel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, WARNA_BORDER));
            suffixPanel.setPreferredSize(new Dimension(44, 30));
            JLabel lblSuffix = new JLabel(suffix, SwingConstants.CENTER);
            lblSuffix.setFont(new Font(fontFamily, Font.BOLD, 12));
            lblSuffix.setForeground(WARNA_TEKS_UTAMA);
            suffixPanel.add(lblSuffix, BorderLayout.CENTER);
            inputBox.add(suffixPanel, BorderLayout.EAST);
        }

        wrapper.add(labelRow, BorderLayout.NORTH);
        wrapper.add(inputBox, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buatComboStandar() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 2));
        wrapper.setOpaque(false);

        JPanel labelRow = new JPanel(new BorderLayout());
        labelRow.setOpaque(false);
        JLabel lblLeft = new JLabel("Kategori & Standar Evaluasi");
        lblLeft.setFont(new Font(fontFamily, Font.BOLD, 12));
        lblLeft.setForeground(WARNA_TEKS_UTAMA);

        JLabel lblHint = new JLabel("?");
        lblHint.setFont(new Font(fontFamily, Font.BOLD, 11));
        lblHint.setForeground(WARNA_TEKS_SEKUNDER);
        lblHint.setToolTipText("WHO Global: Normal 18.5-24.9 | Asia-Pasifik: Normal 18.5-22.9");

        labelRow.add(lblLeft, BorderLayout.WEST);
        labelRow.add(lblHint, BorderLayout.EAST);

        wrapper.add(labelRow, BorderLayout.NORTH);
        wrapper.add(cmbStandar, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buatPanelHasil() {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, WARNA_BORDER, new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(10, 16, 10, 16));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);

        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleLeft.setOpaque(false);
        titleLeft.add(buatIkonJudul(false));
        JLabel lblTitle = new JLabel("Hasil Perhitungan");
        lblTitle.setFont(new Font(fontFamily, Font.BOLD, 15));
        lblTitle.setForeground(WARNA_TEKS_UTAMA);
        titleLeft.add(lblTitle);

        JPanel statusRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        statusRight.setOpaque(false);
        statusRight.add(buatDotPanel(WARNA_HIJAU, 8));
        JLabel lblEval = new JLabel("Evaluasi Terkini");
        lblEval.setFont(new Font(fontFamily, Font.BOLD, 11));
        lblEval.setForeground(WARNA_TEKS_UTAMA);
        statusRight.add(lblEval);

        cardHeader.add(titleLeft, BorderLayout.WEST);
        cardHeader.add(statusRight, BorderLayout.EAST);

        JPanel centerContent = new JPanel(new GridBagLayout());
        centerContent.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        RoundedPanel summaryBox = new RoundedPanel(14, new Color(241, 246, 250), null, new BorderLayout(12, 0));
        summaryBox.setBorder(new EmptyBorder(6, 14, 6, 14));

        JPanel skorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        skorPanel.setOpaque(false);
        lblSkorBMI = new JLabel("-");
        lblSkorBMI.setFont(new Font(fontFamily, Font.BOLD, 28));
        lblSkorBMI.setForeground(WARNA_TEKS_UTAMA);
        lblSatuanSkor = new JLabel("kg/m\u00B2");
        lblSatuanSkor.setFont(new Font(fontFamily, Font.PLAIN, 13));
        lblSatuanSkor.setForeground(WARNA_TEKS_SEKUNDER);
        lblSatuanSkor.setVisible(false);
        skorPanel.add(lblSkorBMI);
        skorPanel.add(lblSatuanSkor);

        JPanel rightSummary = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        rightSummary.setOpaque(false);
        badgeKategori = new BadgeLabel(fontFamily);
        badgeBatasNormal = new RoundedPanel(16, Color.WHITE, WARNA_BORDER, new FlowLayout(FlowLayout.CENTER, 12, 5));
        lblBatasNormal = new JLabel("Batas Normal: -");
        lblBatasNormal.setFont(new Font(fontFamily, Font.BOLD, 12));
        lblBatasNormal.setForeground(WARNA_TEKS_UTAMA);
        badgeBatasNormal.add(lblBatasNormal);

        rightSummary.add(badgeKategori);
        rightSummary.add(badgeBatasNormal);

        summaryBox.add(skorPanel, BorderLayout.WEST);
        summaryBox.add(rightSummary, BorderLayout.EAST);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        centerContent.add(summaryBox, gbc);

        rangeBarPanel = new RangeBarPanel(fontFamily);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 6, 0);
        centerContent.add(rangeBarPanel, gbc);

        JPanel saranGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        saranGrid.setOpaque(false);

        txtSaranMakanan = buatTextAreaSaran();
        txtSaranOlahraga = buatTextAreaSaran();

        saranGrid.add(buatKartuSaran("Saran Makanan", txtSaranMakanan, true));
        saranGrid.add(buatKartuSaran("Saran Olahraga", txtSaranOlahraga, false));

        gbc.gridy = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 2, 0);
        centerContent.add(saranGrid, gbc);

        JPanel cardFooter = new JPanel(new BorderLayout(12, 0));
        cardFooter.setOpaque(false);
        cardFooter.setBorder(new EmptyBorder(2, 2, 0, 2));

        JPanel noteLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        noteLeft.setOpaque(false);
        noteLeft.add(buatIkonMedis());
        lblCatatanHasil = new JLabel("Isi data lalu klik Hitung BMI untuk melihat analisis kesehatan.");
        lblCatatanHasil.setFont(new Font(fontFamily, Font.PLAIN, 12));
        lblCatatanHasil.setForeground(WARNA_TEKS_SEKUNDER);
        noteLeft.add(lblCatatanHasil);

        lblCetakRekomendasi = new JLabel("<html><u>Cetak Lembar Rekomendasi</u></html>");
        lblCetakRekomendasi.setFont(new Font(fontFamily, Font.BOLD, 12));
        lblCetakRekomendasi.setForeground(new Color(148, 163, 184));
        lblCetakRekomendasi.setEnabled(false);
        lblCetakRekomendasi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (lblCetakRekomendasi.isEnabled() && hasilTerakhir != null) {
                    aksiCetakRekomendasi();
                }
            }
        });

        cardFooter.add(noteLeft, BorderLayout.WEST);
        cardFooter.add(lblCetakRekomendasi, BorderLayout.EAST);

        card.add(cardHeader, BorderLayout.NORTH);
        card.add(centerContent, BorderLayout.CENTER);
        card.add(cardFooter, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buatKartuSaran(String judul, JTextArea textArea, boolean makanan) {
        RoundedPanel kartu = new RoundedPanel(14, new Color(248, 250, 252), WARNA_BORDER, new BorderLayout(0, 4));
        kartu.setBorder(new EmptyBorder(8, 12, 8, 12));
        kartu.setPreferredSize(new Dimension(220, 102));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        header.setOpaque(false);
        header.add(buatIkonSaran(makanan));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font(fontFamily, Font.BOLD, 13));
        lblJudul.setForeground(WARNA_TEKS_UTAMA);
        header.add(lblJudul);

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setPreferredSize(new Dimension(200, 64));

        kartu.add(header, BorderLayout.NORTH);
        kartu.add(scroll, BorderLayout.CENTER);
        return kartu;
    }

    private JTextArea buatTextAreaSaran() {
        JTextArea area = new JTextArea("Isi data lalu klik Hitung BMI");
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(new Font(fontFamily, Font.PLAIN, 12));
        area.setForeground(new Color(71, 85, 105));
        return area;
    }

    private JPanel buatPanelRiwayat() {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, WARNA_BORDER, new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(10, 18, 8, 18));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleLeft.setOpaque(false);
        titleLeft.add(buatIkonRiwayat());

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 1));
        titleStack.setOpaque(false);
        JLabel lblJudul = new JLabel("Riwayat Perhitungan");
        lblJudul.setFont(new Font(fontFamily, Font.BOLD, 15));
        lblJudul.setForeground(WARNA_TEKS_UTAMA);

        lblSubjudulRiwayat = new JLabel("Data tersimpan di database PostgreSQL \u2022 Menampilkan 0 evaluasi terkini");
        lblSubjudulRiwayat.setFont(new Font(fontFamily, Font.PLAIN, 12));
        lblSubjudulRiwayat.setForeground(WARNA_TEKS_SEKUNDER);

        titleStack.add(lblJudul);
        titleStack.add(lblSubjudulRiwayat);
        titleLeft.add(titleStack);

        JPanel actionRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionRight.setOpaque(false);

        JButton btnMuatUlang = buatTombolFlat("Muat Ulang", WARNA_HEADER, Color.WHITE);
        btnMuatUlang.setPreferredSize(new Dimension(122, 32));
        btnMuatUlang.addActionListener(e -> muatUlangTabel());

        JButton btnHapus = buatTombolFlat("Hapus Terpilih", WARNA_MERAH_TOMBOL, Color.WHITE);
        btnHapus.setPreferredSize(new Dimension(136, 32));
        btnHapus.addActionListener(e -> aksiHapusTerpilih());

        actionRight.add(btnMuatUlang);
        actionRight.add(btnHapus);

        topBar.add(titleLeft, BorderLayout.WEST);
        topBar.add(actionRight, BorderLayout.EAST);

        String[] kolom = {
                "NO", "NAMA PASIEN / PENGGUNA", "BERAT", "TINGGI",
                "STANDAR", "BMI", "KATEGORI", "BATAS NORMAL", "WAKTU CATAT"
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelRiwayat = new JTable(tableModel);
        tabelRiwayat.setRowHeight(30);
        tabelRiwayat.setFont(new Font(fontFamily, Font.PLAIN, 12));
        tabelRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelRiwayat.setShowVerticalLines(false);
        tabelRiwayat.setShowHorizontalLines(true);
        tabelRiwayat.setGridColor(new Color(235, 240, 245));
        tabelRiwayat.setIntercellSpacing(new Dimension(0, 1));
        tabelRiwayat.setSelectionBackground(WARNA_BARIS_TERPILIH);
        tabelRiwayat.setSelectionForeground(WARNA_TEKS_UTAMA);
        tabelRiwayat.setPreferredScrollableViewportSize(new Dimension(900, barisPerHalaman * 30));
        tabelRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (sedangMemuatTabel || e.getValueIsAdjusting()) {
                return;
            }
            int selectedRow = tabelRiwayat.getSelectedRow();
            if (selectedRow < 0 || selectedRow >= daftarRiwayatHalaman.size()) {
                return;
            }
            tampilkanRiwayatKeForm(daftarRiwayatHalaman.get(selectedRow));
        });

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(WARNA_HEADER);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(new Font(fontFamily, Font.BOLD, 11));
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        headerRenderer.setBorder(new EmptyBorder(6, 8, 6, 8));
        tabelRiwayat.getTableHeader().setDefaultRenderer(headerRenderer);
        tabelRiwayat.getTableHeader().setPreferredSize(new Dimension(100, 32));
        tabelRiwayat.getTableHeader().setReorderingAllowed(false);

        tabelRiwayat.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabelRiwayat.getColumnModel().getColumn(1).setPreferredWidth(210);
        tabelRiwayat.getColumnModel().getColumn(2).setPreferredWidth(85);
        tabelRiwayat.getColumnModel().getColumn(3).setPreferredWidth(85);
        tabelRiwayat.getColumnModel().getColumn(4).setPreferredWidth(145);
        tabelRiwayat.getColumnModel().getColumn(5).setPreferredWidth(70);
        tabelRiwayat.getColumnModel().getColumn(6).setPreferredWidth(155);
        tabelRiwayat.getColumnModel().getColumn(7).setPreferredWidth(115);
        tabelRiwayat.getColumnModel().getColumn(8).setPreferredWidth(150);

        DefaultTableCellRenderer zebraCenter = buatZebraRenderer(SwingConstants.CENTER, false);
        DefaultTableCellRenderer zebraLeft = buatZebraRenderer(SwingConstants.LEFT, false);
        DefaultTableCellRenderer zebraBoldCenter = buatZebraRenderer(SwingConstants.CENTER, true);

        tabelRiwayat.getColumnModel().getColumn(0).setCellRenderer(zebraCenter);
        tabelRiwayat.getColumnModel().getColumn(1).setCellRenderer(new NamaAktifRenderer());
        tabelRiwayat.getColumnModel().getColumn(2).setCellRenderer(zebraCenter);
        tabelRiwayat.getColumnModel().getColumn(3).setCellRenderer(zebraCenter);
        tabelRiwayat.getColumnModel().getColumn(4).setCellRenderer(zebraLeft);
        tabelRiwayat.getColumnModel().getColumn(5).setCellRenderer(zebraBoldCenter);
        tabelRiwayat.getColumnModel().getColumn(6).setCellRenderer(new KategoriPillRenderer(fontFamily));
        tabelRiwayat.getColumnModel().getColumn(7).setCellRenderer(zebraCenter);
        tabelRiwayat.getColumnModel().getColumn(8).setCellRenderer(zebraCenter);

        scrollPaneTabel = new JScrollPane(tabelRiwayat);
        scrollPaneTabel.setBorder(BorderFactory.createLineBorder(WARNA_BORDER));
        scrollPaneTabel.getViewport().setBackground(Color.WHITE);
        scrollPaneTabel.setMinimumSize(new Dimension(600, 120));
        scrollPaneTabel.setPreferredSize(new Dimension(900, 158));

        JPanel footerBar = new JPanel(new BorderLayout());
        footerBar.setOpaque(false);

        JPanel footerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        footerLeft.setOpaque(false);

        lblInfoFooter = new JLabel("Menampilkan 0 dari 0 data tercatat");
        lblInfoFooter.setFont(new Font(fontFamily, Font.PLAIN, 12));
        lblInfoFooter.setForeground(WARNA_TEKS_SEKUNDER);

        JLabel lblBullet = new JLabel("\u2022");
        lblBullet.setForeground(WARNA_TEKS_SEKUNDER);

        JLabel lblEkspor = new JLabel("Ekspor Riwayat (.CSV)");
        lblEkspor.setFont(new Font(fontFamily, Font.BOLD, 12));
        lblEkspor.setForeground(WARNA_HIJAU);
        lblEkspor.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblEkspor.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                aksiEksporCSV();
            }
        });

        footerLeft.add(lblInfoFooter);
        footerLeft.add(lblBullet);
        footerLeft.add(lblEkspor);

        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        paginationPanel.setOpaque(false);

        btnSebelumnya = buatTombolPagination("Sebelumnya");
        btnSebelumnya.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                renderHalamanTabel();
            }
        });

        lblHalaman = new JLabel("1 / 1", SwingConstants.CENTER);
        lblHalaman.setFont(new Font(fontFamily, Font.BOLD, 12));
        lblHalaman.setForeground(WARNA_TEKS_UTAMA);
        lblHalaman.setPreferredSize(new Dimension(48, 28));

        btnSelanjutnya = buatTombolPagination("Selanjutnya");
        btnSelanjutnya.addActionListener(e -> {
            int totalPages = hitungTotalHalaman();
            if (currentPage < totalPages) {
                currentPage++;
                renderHalamanTabel();
            }
        });

        paginationPanel.add(btnSebelumnya);
        paginationPanel.add(lblHalaman);
        paginationPanel.add(btnSelanjutnya);

        footerBar.add(footerLeft, BorderLayout.WEST);
        footerBar.add(paginationPanel, BorderLayout.EAST);

        card.add(topBar, BorderLayout.NORTH);
        card.add(scrollPaneTabel, BorderLayout.CENTER);
        card.add(footerBar, BorderLayout.SOUTH);
        return card;
    }

    private DefaultTableCellRenderer buatZebraRenderer(int alignment, boolean bold) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(alignment);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                c.setFont(new Font(fontFamily, bold ? Font.BOLD : Font.PLAIN, 12));
                if (isSelected) {
                    c.setBackground(WARNA_BARIS_TERPILIH);
                    c.setForeground(WARNA_TEKS_UTAMA);
                } else {
                    c.setBackground((row % 2 == 1) ? WARNA_ZEBRA : Color.WHITE);
                    c.setForeground((column == 0 && row == 0 && currentPage == 1)
                            ? WARNA_HIJAU : WARNA_TEKS_UTAMA);
                }
                return c;
            }
        };
    }

    private JButton buatTombolFlat(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font(fontFamily, Font.BOLD, 12));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 32));
        return btn;
    }

    private JButton buatTombolPagination(String teks) {
        JButton btn = new JButton(teks);
        btn.setBackground(new Color(241, 245, 249));
        btn.setForeground(WARNA_TEKS_UTAMA);
        btn.setFont(new Font(fontFamily, Font.BOLD, 11));
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createLineBorder(WARNA_BORDER));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(92, 30));
        return btn;
    }

    private void perbaruiInfoStandar() {
        String standar = (String) cmbStandar.getSelectedItem();
        boolean asiaPasifik = "Standar Asia-Pasifik".equals(standar);
        lblStandarReferensi.setText(
                asiaPasifik
                        ? "Asia-Pacific Perspective (WHO WPRO 2000)"
                        : "WHO Technical Report Series 854"
        );
        rangeBarPanel.setStandar(asiaPasifik);
    }

    private void aksiHitungBMI() {
        String nama = txtNama.getText().trim();
        String beratStr = txtBerat.getText().trim();
        String tinggiStr = txtTinggi.getText().trim();
        String standar = (String) cmbStandar.getSelectedItem();

        try {
            controller.validasiInput(nama, beratStr, tinggiStr);

            double berat = Double.parseDouble(beratStr);
            double tinggi = Double.parseDouble(tinggiStr);

            // POLYMORPHISM: Variabel bertipe abstract superclass KalkulatorBMI,
            // diinisialisasi dinamis menjadi BMIUmumWHO atau BMIAsiaPasifik sesuai pilihan JComboBox.
            KalkulatorBMI kalkulator;
            if ("Standar WHO Global".equals(standar)) {
                kalkulator = new BMIUmumWHO(nama, berat, tinggi);
            } else {
                kalkulator = new BMIAsiaPasifik(nama, berat, tinggi);
            }

            RiwayatBMI hasil = controller.simpanHasil(kalkulator, standar);
            this.hasilTerakhir = hasil;

            lblSkorBMI.setText(String.format(Locale.US, "%.2f", hasil.getSkorBMI()));
            lblSatuanSkor.setVisible(true);
            badgeKategori.setKategori(hasil.getKategori());
            lblBatasNormal.setText("Batas Normal: " + hasil.getBatasNormal());

            rangeBarPanel.setStandar("Standar Asia-Pasifik".equals(standar));
            rangeBarPanel.setBmiValue(hasil.getSkorBMI());

            txtSaranMakanan.setText(hasil.getSaranMakanan());
            txtSaranMakanan.setCaretPosition(0);
            txtSaranOlahraga.setText(hasil.getSaranOlahraga());
            txtSaranOlahraga.setCaretPosition(0);

            lblCatatanHasil.setText(buatCatatanSingkat(hasil.getKategori()));
            lblCetakRekomendasi.setEnabled(true);
            lblCetakRekomendasi.setForeground(WARNA_TEKS_UTAMA);
            lblCetakRekomendasi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            currentPage = 1;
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
        } catch (SQLException ex) {
            tampilkanErrorDatabase("Gagal menyimpan hasil perhitungan ke database PostgreSQL.", ex);
        }
    }

    private String buatCatatanSingkat(String kategori) {
        if (kategori.contains("Kurus")) {
            return "Indeks massa tubuh berada di bawah batas normal; perhatikan kecukupan nutrisi harian.";
        } else if ("Normal".equals(kategori)) {
            return "Kondisi metabolik berada di rentang optimal untuk risiko penyakit kardiovaskular rendah.";
        } else {
            return "Skor BMI melebihi ambang batas normal; disarankan penyesuaian pola makan dan aktivitas fisik.";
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

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus data riwayat terpilih dari database?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int idRiwayat = daftarIdHalaman.get(selectedRow);
            if (controller.hapusRiwayat(idRiwayat)) {
                muatUlangTabel();
            }
        } catch (SQLException ex) {
            tampilkanErrorDatabase("Gagal menghapus data dari database PostgreSQL.", ex);
        }
    }

    private int hitungBarisPerHalaman() {
        if (scrollPaneTabel == null || tabelRiwayat == null) {
            return barisPerHalaman;
        }
        int viewportHeight = scrollPaneTabel.getViewport().getHeight();
        int rowHeight = Math.max(1, tabelRiwayat.getRowHeight());
        if (viewportHeight <= 0) {
            return barisPerHalaman;
        }
        return Math.max(1, viewportHeight / rowHeight);
    }

    private void perbaruiKapasitasTabel() {
        perbaruiKapasitasTabel(false);
    }

    private void perbaruiKapasitasTabel(boolean paksaRender) {
        int kapasitasBaru = hitungBarisPerHalaman();
        boolean berubah = (kapasitasBaru != barisPerHalaman);
        barisPerHalaman = kapasitasBaru;
        if (berubah || paksaRender) {
            int totalPages = hitungTotalHalaman();
            currentPage = Math.max(1, Math.min(currentPage, totalPages));
            renderHalamanTabel();
        }
    }

    private void muatUlangTabel() {
        try {
            semuaRiwayat = controller.getSemuaRiwayat();
            latestIdRiwayat = semuaRiwayat.isEmpty() ? -1 : semuaRiwayat.get(0).getIdRiwayat();
            perbaruiKapasitasTabel(true);
        } catch (SQLException ex) {
            semuaRiwayat = new ArrayList<>();
            latestIdRiwayat = -1;
            sedangMemuatTabel = true;
            try {
                tableModel.setRowCount(0);
                daftarIdHalaman.clear();
                daftarRiwayatHalaman.clear();
                tabelRiwayat.clearSelection();
            } finally {
                sedangMemuatTabel = false;
            }
            currentPage = 1;
            lblSubjudulRiwayat.setText("Data tersimpan di database PostgreSQL \u2022 Koneksi gagal");
            lblInfoFooter.setText("Menampilkan 0 dari 0 data tercatat");
            lblHalaman.setText("1 / 1");
            btnSebelumnya.setEnabled(false);
            btnSelanjutnya.setEnabled(false);
            tampilkanErrorDatabase("Gagal memuat data riwayat dari database PostgreSQL.", ex);
        }
    }

    private int hitungTotalHalaman() {
        int kapasitas = Math.max(1, barisPerHalaman);
        return Math.max(1, (int) Math.ceil((double) semuaRiwayat.size() / kapasitas));
    }

    private void renderHalamanTabel() {
        int kapasitas = Math.max(1, barisPerHalaman);
        int totalData = semuaRiwayat.size();
        int totalPages = hitungTotalHalaman();
        currentPage = Math.max(1, Math.min(currentPage, totalPages));
        int startIndex = (currentPage - 1) * kapasitas;
        int endIndex = Math.min(startIndex + kapasitas, totalData);

        sedangMemuatTabel = true;
        try {
            tableModel.setRowCount(0);
            daftarIdHalaman.clear();
            daftarRiwayatHalaman.clear();

            for (int i = startIndex; i < endIndex; i++) {
                RiwayatBMI r = semuaRiwayat.get(i);
                daftarIdHalaman.add(r.getIdRiwayat());
                daftarRiwayatHalaman.add(r);
                Object[] row = {
                        i + 1,
                        r.getNama(),
                        String.format(Locale.US, "%.1f kg", r.getBeratBadan()),
                        String.format(Locale.US, "%.1f cm", r.getTinggiBadan()),
                        r.getStandar(),
                        String.format(Locale.US, "%.2f", r.getSkorBMI()),
                        r.getKategori(),
                        r.getBatasNormal(),
                        r.getWaktu()
                };
                tableModel.addRow(row);
            }
            tabelRiwayat.clearSelection();
        } finally {
            sedangMemuatTabel = false;
        }

        int jumlahDitampilkan = endIndex - startIndex;
        lblSubjudulRiwayat.setText(
                "Data tersimpan di database PostgreSQL \u2022 Menampilkan "
                        + jumlahDitampilkan + " evaluasi terkini"
        );
        lblInfoFooter.setText(
                "Menampilkan " + jumlahDitampilkan + " dari " + totalData + " data tercatat"
        );
        lblHalaman.setText(currentPage + " / " + totalPages);
        btnSebelumnya.setEnabled(currentPage > 1);
        btnSelanjutnya.setEnabled(currentPage < totalPages);
    }

    private void aksiEksporCSV() {
        try {
            List<RiwayatBMI> dataEkspor = controller.getSemuaRiwayat();
            if (dataEkspor.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Tidak ada data riwayat untuk diekspor.",
                        "Ekspor CSV",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Simpan Riwayat BMI sebagai CSV");
            fileChooser.setFileFilter(new FileNameExtensionFilter("File CSV (*.csv)", "csv"));
            fileChooser.setSelectedFile(new File("riwayat_bmi.csv"));

            if (fileChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File target = fileChooser.getSelectedFile();
            if (!target.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
                target = new File(target.getAbsolutePath() + ".csv");
            }

            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(target), StandardCharsets.UTF_8))) {
                writer.write("ID,Nama,Berat (kg),Tinggi (cm),Standar,BMI,Kategori,Batas Normal,Saran Makanan,Saran Olahraga,Waktu Catat");
                writer.newLine();
                for (RiwayatBMI r : dataEkspor) {
                    writer.write(String.join(",",
                            String.valueOf(r.getIdRiwayat()),
                            escapeCsv(r.getNama()),
                            String.format(Locale.US, "%.1f", r.getBeratBadan()),
                            String.format(Locale.US, "%.1f", r.getTinggiBadan()),
                            escapeCsv(r.getStandar()),
                            String.format(Locale.US, "%.2f", r.getSkorBMI()),
                            escapeCsv(r.getKategori()),
                            escapeCsv(r.getBatasNormal()),
                            escapeCsv(r.getSaranMakanan()),
                            escapeCsv(r.getSaranOlahraga()),
                            escapeCsv(r.getWaktu())
                    ));
                    writer.newLine();
                }
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Riwayat berhasil diekspor ke:\n" + target.getAbsolutePath(),
                    "Ekspor CSV Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (SQLException ex) {
            tampilkanErrorDatabase("Gagal mengambil data untuk ekspor CSV dari PostgreSQL.", ex);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menulis file CSV: " + ex.getMessage(),
                    "Error Ekspor CSV",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String escapeCsv(String nilai) {
        if (nilai == null) {
            return "\"\"";
        }
        return "\"" + nilai.replace("\"", "\"\"") + "\"";
    }

    private void aksiCetakRekomendasi() {
        StringBuilder ringkasan = new StringBuilder();
        ringkasan.append("LEMBAR REKOMENDASI KESEHATAN SMARTBMI\n");
        ringkasan.append("========================================\n");
        ringkasan.append("Nama          : ").append(hasilTerakhir.getNama()).append("\n");
        ringkasan.append("Berat / Tinggi: ")
                .append(String.format(Locale.US, "%.1f kg / %.1f cm",
                        hasilTerakhir.getBeratBadan(), hasilTerakhir.getTinggiBadan()))
                .append("\n");
        ringkasan.append("Standar       : ").append(hasilTerakhir.getStandar()).append("\n");
        ringkasan.append("Skor BMI      : ")
                .append(String.format(Locale.US, "%.2f kg/m\u00B2", hasilTerakhir.getSkorBMI()))
                .append("\n");
        ringkasan.append("Kategori      : ").append(hasilTerakhir.getKategori()).append("\n");
        ringkasan.append("Batas Normal  : ").append(hasilTerakhir.getBatasNormal()).append("\n\n");
        ringkasan.append("Saran Makanan:\n").append(hasilTerakhir.getSaranMakanan()).append("\n\n");
        ringkasan.append("Saran Olahraga:\n").append(hasilTerakhir.getSaranOlahraga());

        JTextArea area = new JTextArea(ringkasan.toString());
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(fontFamily, Font.PLAIN, 12));
        area.setBackground(Color.WHITE);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(480, 320));

        JOptionPane.showMessageDialog(
                this,
                scroll,
                "Lembar Rekomendasi Kesehatan",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void tampilkanRiwayatKeForm(RiwayatBMI r) {
        if (r == null) {
            return;
        }
        sedangMemuatForm = true;
        try {
            txtNama.setText(r.getNama() != null ? r.getNama() : "");
            txtBerat.setText(formatAngkaInput(r.getBeratBadan()));
            txtTinggi.setText(formatAngkaInput(r.getTinggiBadan()));

            String standar = r.getStandar() != null ? r.getStandar() : "Standar WHO Global";
            boolean asiaPasifik = standar.toLowerCase(Locale.ROOT).contains("asia");
            cmbStandar.setSelectedItem(asiaPasifik ? "Standar Asia-Pasifik" : "Standar WHO Global");

            this.hasilTerakhir = r;
            lblSkorBMI.setText(String.format(Locale.US, "%.2f", r.getSkorBMI()));
            lblSatuanSkor.setVisible(true);

            String kategori = (r.getKategori() != null && !r.getKategori().isEmpty())
                    ? r.getKategori() : "-";
            badgeKategori.setKategori(kategori);

            String batasNormal = (r.getBatasNormal() != null && !r.getBatasNormal().isEmpty())
                    ? r.getBatasNormal() : "-";
            lblBatasNormal.setText("Batas Normal: " + batasNormal);

            lblStandarReferensi.setText(
                    asiaPasifik
                            ? "Asia-Pacific Perspective (WHO WPRO 2000)"
                            : "WHO Technical Report Series 854"
            );
            rangeBarPanel.setStandar(asiaPasifik);
            rangeBarPanel.setBmiValue(r.getSkorBMI());

            txtSaranMakanan.setText(r.getSaranMakanan() != null ? r.getSaranMakanan() : "");
            txtSaranMakanan.setCaretPosition(0);
            txtSaranOlahraga.setText(r.getSaranOlahraga() != null ? r.getSaranOlahraga() : "");
            txtSaranOlahraga.setCaretPosition(0);

            lblCatatanHasil.setText(buatCatatanSingkat(kategori));
            lblCetakRekomendasi.setEnabled(true);
            lblCetakRekomendasi.setForeground(WARNA_TEKS_UTAMA);
            lblCetakRekomendasi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } finally {
            sedangMemuatForm = false;
        }
    }

    private String formatAngkaInput(double nilai) {
        if (Double.isNaN(nilai) || Double.isInfinite(nilai)) {
            return "";
        }
        if (nilai == Math.rint(nilai) && Math.abs(nilai) <= Long.MAX_VALUE) {
            return String.valueOf((long) nilai);
        }
        return BigDecimal.valueOf(nilai).stripTrailingZeros().toPlainString();
    }

    private void aksiReset() {
        sedangMemuatForm = true;
        sedangMemuatTabel = true;
        try {
            txtNama.setText("");
            txtBerat.setText("");
            txtTinggi.setText("");
            cmbStandar.setSelectedIndex(0);
            perbaruiInfoStandar();

            hasilTerakhir = null;
            lblSkorBMI.setText("-");
            lblSatuanSkor.setVisible(false);
            badgeKategori.reset();
            lblBatasNormal.setText("Batas Normal: -");
            rangeBarPanel.setBmiValue(null);

            txtSaranMakanan.setText("Isi data lalu klik Hitung BMI");
            txtSaranOlahraga.setText("Isi data lalu klik Hitung BMI");
            lblCatatanHasil.setText("Isi data lalu klik Hitung BMI untuk melihat analisis kesehatan.");

            lblCetakRekomendasi.setEnabled(false);
            lblCetakRekomendasi.setForeground(new Color(148, 163, 184));
            lblCetakRekomendasi.setCursor(Cursor.getDefaultCursor());

            tabelRiwayat.clearSelection();
            txtNama.requestFocus();
        } finally {
            sedangMemuatTabel = false;
            sedangMemuatForm = false;
        }
    }

    private void tampilkanErrorDatabase(String pesanUtama, SQLException ex) {
        JOptionPane.showMessageDialog(
                this,
                pesanUtama
                        + "\nPeriksa apakah layanan PostgreSQL sudah berjalan, nama database (db_smartbmi),"
                        + "\nserta username/password (postgres/postgres) di KoneksiDB.java sudah sesuai."
                        + "\nDetail: " + ex.getMessage(),
                "Kesalahan Database PostgreSQL",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private JPanel buatDotPanel(Color color, int size) {
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fill(new Ellipse2D.Double(0, 0, size, size));
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(size, size));
        return dot;
    }

    private JPanel buatCheckIcon(Color color) {
        JPanel icon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(new Ellipse2D.Double(1, 1, 12, 12));
                g2.drawLine(4, 7, 6, 9);
                g2.drawLine(6, 9, 10, 5);
                g2.dispose();
            }
        };
        icon.setOpaque(false);
        icon.setPreferredSize(new Dimension(15, 15));
        return icon;
    }

    private JPanel buatIkonJudul(boolean formIcon) {
        JPanel icon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WARNA_HIJAU);
                g2.setStroke(new BasicStroke(1.6f));
                if (formIcon) {
                    g2.draw(new RoundRectangle2D.Double(2, 1, 13, 15, 3, 3));
                    g2.drawLine(5, 6, 12, 6);
                    g2.drawLine(5, 9, 12, 9);
                    g2.drawLine(5, 12, 9, 12);
                } else {
                    g2.draw(new RoundRectangle2D.Double(1, 1, 15, 15, 3, 3));
                    g2.drawLine(5, 12, 5, 8);
                    g2.drawLine(9, 12, 9, 5);
                    g2.drawLine(13, 12, 13, 9);
                }
                g2.dispose();
            }
        };
        icon.setOpaque(false);
        icon.setPreferredSize(new Dimension(18, 18));
        return icon;
    }

    private JPanel buatIkonField(String type) {
        JPanel icon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WARNA_TEKS_SEKUNDER);
                g2.setStroke(new BasicStroke(1.5f));
                if ("user".equals(type)) {
                    g2.draw(new Ellipse2D.Double(12, 7, 7, 7));
                    g2.drawArc(9, 16, 13, 9, 0, 180);
                } else if ("weight".equals(type)) {
                    g2.draw(new RoundRectangle2D.Double(10, 10, 12, 11, 3, 3));
                    g2.drawArc(12, 6, 8, 7, 0, 180);
                } else {
                    g2.drawLine(16, 7, 16, 23);
                    g2.drawLine(13, 10, 16, 7);
                    g2.drawLine(19, 10, 16, 7);
                    g2.drawLine(13, 20, 16, 23);
                    g2.drawLine(19, 20, 16, 23);
                }
                g2.dispose();
            }
        };
        icon.setOpaque(false);
        icon.setPreferredSize(new Dimension(30, 30));
        return icon;
    }

    private JPanel buatIkonSaran(boolean makanan) {
        JPanel icon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WARNA_HIJAU);
                g2.setStroke(new BasicStroke(1.5f));
                if (makanan) {
                    g2.draw(new Ellipse2D.Double(2, 2, 12, 12));
                    g2.drawLine(8, 5, 8, 11);
                } else {
                    g2.drawLine(3, 11, 13, 5);
                    g2.draw(new Ellipse2D.Double(2, 9, 4, 4));
                    g2.draw(new Ellipse2D.Double(10, 3, 4, 4));
                }
                g2.dispose();
            }
        };
        icon.setOpaque(false);
        icon.setPreferredSize(new Dimension(16, 16));
        return icon;
    }

    private JPanel buatIkonMedis() {
        JPanel icon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WARNA_HIJAU);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawLine(8, 2, 8, 14);
                g2.drawLine(2, 8, 14, 8);
                g2.dispose();
            }
        };
        icon.setOpaque(false);
        icon.setPreferredSize(new Dimension(16, 16));
        return icon;
    }

    private JPanel buatIkonRiwayat() {
        JPanel icon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WARNA_HIJAU);
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawArc(3, 3, 18, 18, 45, 290);
                g2.drawLine(12, 7, 12, 12);
                g2.drawLine(12, 12, 16, 14);
                g2.dispose();
            }
        };
        icon.setOpaque(false);
        icon.setPreferredSize(new Dimension(24, 24));
        return icon;
    }

    private static class PlaceholderTextField extends JTextField {
        private final String placeholder;
        private final String fontFamily;

        PlaceholderTextField(String placeholder, String fontFamily) {
            this.placeholder = placeholder;
            this.fontFamily = fontFamily;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(148, 163, 184));
                g2.setFont(new Font(fontFamily, Font.PLAIN, 13));
                FontMetrics fm = g2.getFontMetrics();
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(placeholder, getInsets().left, y);
                g2.dispose();
            }
        }
    }

    private static class BadgeLabel extends JPanel {
        private final String fontFamily;
        private String teks = "-";
        private Color textColor = WARNA_TEKS_SEKUNDER;
        private Color bgColor = new Color(226, 232, 240);

        BadgeLabel(String fontFamily) {
            this.fontFamily = fontFamily;
            setOpaque(false);
            setPreferredSize(new Dimension(70, 28));
        }

        void setKategori(String kategori) {
            this.teks = kategori;
            if (kategori.contains("Kurus")) {
                textColor = WARNA_KURUS;
                bgColor = new Color(254, 243, 199);
            } else if ("Normal".equals(kategori)) {
                textColor = WARNA_HIJAU;
                bgColor = new Color(220, 252, 231);
            } else {
                textColor = WARNA_MERAH_TEKS;
                bgColor = new Color(254, 226, 226);
            }
            FontMetrics fm = getFontMetrics(new Font(fontFamily, Font.BOLD, 12));
            setPreferredSize(new Dimension(Math.max(96, fm.stringWidth(teks) + 28), 28));
            revalidate();
            repaint();
        }

        void reset() {
            this.teks = "-";
            this.textColor = WARNA_TEKS_SEKUNDER;
            this.bgColor = new Color(226, 232, 240);
            setPreferredSize(new Dimension(70, 28));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 18, 18));

            g2.setFont(new Font(fontFamily, Font.BOLD, 12));
            g2.setColor(textColor);
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(teks)) / 2;
            int ty = ((h - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(teks, tx, ty);
            g2.dispose();
        }
    }

    private class NamaAktifRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            setBorder(new EmptyBorder(0, 12, 0, 10));
            c.setFont(new Font(fontFamily, Font.PLAIN, 12));
            if (isSelected) {
                c.setBackground(WARNA_BARIS_TERPILIH);
            } else {
                c.setBackground((row % 2 == 1) ? WARNA_ZEBRA : Color.WHITE);
            }
            c.setForeground(WARNA_TEKS_UTAMA);

            String nama = (value != null) ? value.toString() : "";
            boolean isLatest = row < daftarIdHalaman.size()
                    && daftarIdHalaman.get(row) == latestIdRiwayat;
            if (isLatest) {
                setText("<html><font color='#27AE60'>&#9679;</font> <b>"
                        + escapeHtml(nama)
                        + "</b> &nbsp;<span style='background-color:#E2E8F0;color:#475569;'>&nbsp;Aktif&nbsp;</span></html>");
            } else {
                setText(nama);
            }
            return c;
        }

        private String escapeHtml(String s) {
            return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }

    private static class ScrollableBodyPanel extends JPanel implements Scrollable {
        ScrollableBodyPanel(GridBagLayout layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            Component parent = getParent();
            return parent != null && parent.getHeight() >= getPreferredSize().height;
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
        } catch (Exception e) {
            // Fallback ke Look and Feel default sistem
        }

        SwingUtilities.invokeLater(() -> {
            MainBMIFrame frame = new MainBMIFrame();
            frame.setVisible(true);
            SwingUtilities.invokeLater(frame::perbaruiKapasitasTabel);
        });
    }
}
