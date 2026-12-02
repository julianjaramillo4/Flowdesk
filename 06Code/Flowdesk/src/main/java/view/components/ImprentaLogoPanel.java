package view.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.JPanel;
import view.theme.BrandTheme;

public class ImprentaLogoPanel extends JPanel {

    private final boolean lightOnDark;
    private final boolean compact;

    public ImprentaLogoPanel(boolean lightOnDark, boolean compact) {
        this.lightOnDark = lightOnDark;
        this.compact = compact;
        setOpaque(false);
        setPreferredSize(compact ? new Dimension(210, 56) : new Dimension(360, 118));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double scale = compact ? 0.48 : 0.95;
        int offsetX = compact ? 6 : 16;
        int offsetY = compact ? 4 : 8;

        drawCmykPetals(g2, offsetX, offsetY, scale);

        int textX = offsetX + (int) (108 * scale);
        int mainBaseline = offsetY + (int) (72 * scale);
        int subBaseline = offsetY + (int) (98 * scale);

        g2.setColor(lightOnDark ? BrandTheme.TEXT_ON_DARK : BrandTheme.PRIMARY);
        g2.setFont(new Font("SansSerif", Font.BOLD, compact ? 18 : 32));
        g2.drawString("IMPRENTA", textX, mainBaseline);

        g2.setColor(lightOnDark ? BrandTheme.TEXT_ON_DARK_MUTED : BrandTheme.CHARCOAL);
        g2.setFont(new Font("SansSerif", Font.PLAIN, compact ? 13 : 21));
        g2.drawString("Tumbaco", textX + (compact ? 42 : 96), subBaseline);

        g2.dispose();
    }

    private void drawCmykPetals(Graphics2D g2, int ox, int oy, double s) {
        Path2D yellow = new Path2D.Double();
        yellow.moveTo(ox + 48 * s, oy + 76 * s);
        yellow.curveTo(ox + 52 * s, oy + 42 * s, ox + 70 * s, oy + 18 * s, ox + 102 * s, oy + 10 * s);
        yellow.curveTo(ox + 100 * s, oy + 36 * s, ox + 80 * s, oy + 54 * s, ox + 48 * s, oy + 76 * s);
        yellow.closePath();
        g2.setColor(BrandTheme.ACCENT_YELLOW);
        g2.fill(yellow);

        Path2D cyan = new Path2D.Double();
        cyan.moveTo(ox + 46 * s, oy + 80 * s);
        cyan.curveTo(ox + 34 * s, oy + 44 * s, ox + 42 * s, oy + 20 * s, ox + 64 * s, oy + 8 * s);
        cyan.curveTo(ox + 76 * s, oy + 28 * s, ox + 68 * s, oy + 56 * s, ox + 46 * s, oy + 80 * s);
        cyan.closePath();
        g2.setColor(BrandTheme.ACCENT_CYAN);
        g2.fill(cyan);

        Path2D magenta = new Path2D.Double();
        magenta.moveTo(ox + 44 * s, oy + 82 * s);
        magenta.curveTo(ox + 20 * s, oy + 58 * s, ox + 16 * s, oy + 36 * s, ox + 26 * s, oy + 22 * s);
        magenta.curveTo(ox + 44 * s, oy + 32 * s, ox + 48 * s, oy + 58 * s, ox + 44 * s, oy + 82 * s);
        magenta.closePath();
        g2.setColor(BrandTheme.ACCENT_MAGENTA);
        g2.fill(magenta);

        Path2D charcoal = new Path2D.Double();
        charcoal.moveTo(ox + 6 * s, oy + 54 * s);
        charcoal.curveTo(ox + 26 * s, oy + 56 * s, ox + 48 * s, oy + 84 * s, ox + 86 * s, oy + 96 * s);
        charcoal.curveTo(ox + 48 * s, oy + 102 * s, ox + 18 * s, oy + 86 * s, ox + 6 * s, oy + 54 * s);
        charcoal.closePath();
        g2.setColor(lightOnDark ? new Color(235, 242, 248, 220) : BrandTheme.CHARCOAL);
        g2.fill(charcoal);
    }
}
