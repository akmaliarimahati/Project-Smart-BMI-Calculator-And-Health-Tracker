package frontend;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel kustom bergaya modern flat dengan sudut membulat,
 * border tipis 1px, dan garis aksen opsional di bagian atas.
 */
public class RoundedPanel extends JPanel {
    private final int arc;
    private Color bgColor;
    private Color borderColor;
    private Color topAccentColor;

    public RoundedPanel(int arc, Color bgColor, Color borderColor) {
        this(arc, bgColor, borderColor, null, null);
    }

    public RoundedPanel(int arc, Color bgColor, Color borderColor, LayoutManager layout) {
        this(arc, bgColor, borderColor, null, layout);
    }

    public RoundedPanel(int arc, Color bgColor, Color borderColor, Color topAccentColor, LayoutManager layout) {
        if (layout != null) {
            setLayout(layout);
        }
        this.arc = arc;
        this.bgColor = bgColor;
        this.borderColor = borderColor;
        this.topAccentColor = topAccentColor;
        setOpaque(false);
    }

    public void setBgColor(Color bgColor) {
        this.bgColor = bgColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D.Double shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1.0, h - 1.0, arc, arc);

        if (bgColor != null) {
            g2.setColor(bgColor);
            g2.fill(shape);
        }

        if (topAccentColor != null) {
            Area accentArea = new Area(shape);
            accentArea.intersect(new Area(new Rectangle2D.Double(0, 0, w, 4.5)));
            g2.setColor(topAccentColor);
            g2.fill(accentArea);
        }

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.draw(shape);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
