package frontend;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Komponen visual range bar berwarna dengan penanda posisi skor BMI
 * dan label segmen dinamis sesuai standar WHO Global atau Asia-Pasifik.
 */
public class RangeBarPanel extends JPanel {
    private static final Color WARNA_KURUS = new Color(243, 156, 18);
    private static final Color WARNA_NORMAL = new Color(39, 174, 96);
    private static final Color WARNA_OVERWEIGHT = new Color(230, 126, 34);
    private static final Color WARNA_OBESITAS = new Color(192, 57, 43);
    private static final Color WARNA_TEKS_MUTED = new Color(100, 116, 139);

    private boolean asiaPasifik = false;
    private Double bmiValue = null;
    private final String fontFamily;

    public RangeBarPanel(String fontFamily) {
        this.fontFamily = fontFamily;
        setOpaque(false);
        setPreferredSize(new Dimension(400, 44));
        setMinimumSize(new Dimension(250, 44));
    }

    public void setStandar(boolean asiaPasifik) {
        this.asiaPasifik = asiaPasifik;
        repaint();
    }

    public void setBmiValue(Double bmiValue) {
        this.bmiValue = bmiValue;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int padX = 4;
        int usableW = Math.max(100, w - (padX * 2));
        int segW = usableW / 4;
        int barY = 23;
        int barH = 8;

        String[] labels = asiaPasifik
                ? new String[]{"Kurus (<18.5)", "Ideal (18.5-22.9)", "Overweight (23-24.9)", "Obesitas (\u226525)"}
                : new String[]{"Kurus (<18.5)", "Ideal (18.5-24.9)", "Overweight (25-29.9)", "Obesitas (\u226530)"};

        Color[] colors = {WARNA_KURUS, WARNA_NORMAL, WARNA_OVERWEIGHT, WARNA_OBESITAS};

        for (int i = 0; i < 4; i++) {
            int sx = padX + (i * segW);
            int sw = (i == 3) ? (usableW - segW * 3) : segW;

            boolean active = (i == 1);
            g2.setFont(new Font(fontFamily, active ? Font.BOLD : Font.PLAIN, 11));
            g2.setColor(active ? WARNA_NORMAL : WARNA_TEKS_MUTED);

            FontMetrics fm = g2.getFontMetrics();
            int textW = fm.stringWidth(labels[i]);
            int tx;
            if (i == 0) {
                tx = sx;
            } else if (i == 3) {
                tx = sx + sw - textW;
            } else {
                tx = sx + (sw - textW) / 2;
            }
            g2.drawString(labels[i], tx, 14);
        }

        for (int i = 0; i < 4; i++) {
            int sx = padX + (i * segW);
            int sw = (i == 3) ? (usableW - segW * 3) : segW;
            g2.setColor(colors[i]);
            if (i == 0) {
                g2.fill(new RoundRectangle2D.Double(sx, barY, sw + 4, barH, 8, 8));
                g2.fillRect(sx + sw - 4, barY, 4, barH);
            } else if (i == 3) {
                g2.fill(new RoundRectangle2D.Double(sx - 4, barY, sw + 4, barH, 8, 8));
                g2.fillRect(sx, barY, 4, barH);
            } else {
                g2.fillRect(sx, barY, sw, barH);
            }
        }

        if (bmiValue != null) {
            double ratio = hitungRasioPosisi(bmiValue);
            double markerX = padX + (ratio * usableW);
            double markerY = barY + (barH / 2.0);
            double r = 6.5;

            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(markerX - r, markerY - r, r * 2, r * 2));
            g2.setStroke(new BasicStroke(2.0f));
            g2.setColor(new Color(30, 41, 59));
            g2.draw(new Ellipse2D.Double(markerX - r, markerY - r, r * 2, r * 2));

            g2.setColor(new Color(30, 41, 59));
            g2.fill(new Ellipse2D.Double(markerX - 2.2, markerY - 2.2, 4.4, 4.4));
        }

        g2.dispose();
    }

    private double hitungRasioPosisi(double bmi) {
        double batasOverweight = asiaPasifik ? 23.0 : 25.0;
        double batasObesitas = asiaPasifik ? 25.0 : 30.0;

        double ratio;
        if (bmi < 18.5) {
            ratio = ((bmi - 12.0) / (18.5 - 12.0)) * 0.25;
        } else if (bmi < batasOverweight) {
            ratio = 0.25 + ((bmi - 18.5) / (batasOverweight - 18.5)) * 0.25;
        } else if (bmi < batasObesitas) {
            ratio = 0.50 + ((bmi - batasOverweight) / (batasObesitas - batasOverweight)) * 0.25;
        } else {
            ratio = 0.75 + ((bmi - batasObesitas) / (40.0 - batasObesitas)) * 0.25;
        }
        return Math.max(0.02, Math.min(0.98, ratio));
    }
}
