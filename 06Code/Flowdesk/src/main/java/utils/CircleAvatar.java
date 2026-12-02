package utils;

import java.awt.*;
import javax.swing.JPanel;

public class CircleAvatar extends JPanel {
    private final String initials;
    private final Color fillColor;
    private final Color textColor;

    public CircleAvatar(String initials, Color fillColor, Color textColor) {
        this.initials = initials;
        this.fillColor = fillColor;
        this.textColor = textColor;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight());
        g2.setColor(fillColor);
        g2.fillOval(0, 0, size, size);

        g2.setColor(textColor);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        int x = (size - fm.stringWidth(initials)) / 2;
        int y = (size - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(initials, x, y);
        g2.dispose();
    }
}