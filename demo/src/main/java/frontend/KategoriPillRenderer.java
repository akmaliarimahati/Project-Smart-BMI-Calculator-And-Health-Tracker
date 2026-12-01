package frontend;

import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom TableCellRenderer untuk menampilkan kolom Kategori sebagai pill/badge berwarna.
 */
public class KategoriPillRenderer extends DefaultTableCellRenderer {
    private static final Color WARNA_KURUS_TEKS = new Color(243, 156, 18);
    private static final Color WARNA_KURUS_BG = new Color(254, 243, 199);
    private static final Color WARNA_NORMAL_TEKS = new Color(39, 174, 96);
    private static final Color WARNA_NORMAL_BG = new Color(220, 252, 231);
    private static final Color WARNA_TINGGI_TEKS = new Color(192, 57, 43);
    private static final Color WARNA_TINGGI_BG = new Color(254, 226, 226);
    private static final Color WARNA_TERPILIH_BG = new Color(219, 234, 254);
    private static final Color WARNA_ZEBRA = new Color(248, 250, 252);

    private String teksKategori = "";
    private Color pillTextColor = WARNA_NORMAL_TEKS;
    private Color pillBgColor = WARNA_NORMAL_BG;
    private final String fontFamily;

    public KategoriPillRenderer(String fontFamily) {
        this.fontFamily = fontFamily;
        setHorizontalAlignment(SwingConstants.CENTER);
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        teksKategori = (value != null) ? value.toString() : "-";
        setText("");

        if (teksKategori.contains("Kurus")) {
            pillTextColor = WARNA_KURUS_TEKS;
            pillBgColor = WARNA_KURUS_BG;
        } else if ("Normal".equals(teksKategori)) {
            pillTextColor = WARNA_NORMAL_TEKS;
            pillBgColor = WARNA_NORMAL_BG;
        } else {
            pillTextColor = WARNA_TINGGI_TEKS;
            pillBgColor = WARNA_TINGGI_BG;
        }

        if (isSelected) {
            setBackground(WARNA_TERPILIH_BG);
        } else {
            setBackground((row % 2 == 1) ? WARNA_ZEBRA : Color.WHITE);
        }
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setFont(new Font(fontFamily, Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();

        int textW = fm.stringWidth(teksKategori);
        int pillW = Math.min(getWidth() - 10, textW + 20);
        int pillH = 22;
        int x = (getWidth() - pillW) / 2;
        int y = (getHeight() - pillH) / 2;

        g2.setColor(pillBgColor);
        g2.fill(new RoundRectangle2D.Double(x, y, pillW, pillH, 14, 14));

        g2.setColor(pillTextColor);
        int tx = (getWidth() - textW) / 2;
        int ty = y + ((pillH - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(teksKategori, tx, ty);

        g2.dispose();
    }
}
