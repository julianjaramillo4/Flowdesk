package utils;

import java.awt.*;
import javax.swing.JPanel;

public class IconBlock extends JPanel {
    public static final int USER = 0;
    public static final int LOCK = 1;

    private final int iconType;

    public IconBlock(int iconType, Color background) {
        this.iconType = iconType;
        setBackground(background);
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);

        int size = Math.min(getWidth(), getHeight());
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;

        if (iconType == USER) {
            drawUserIcon(g2, centerX, centerY, size);
        } else {
            drawLockIcon(g2, centerX, centerY, size);
        }
        g2.dispose();
    }

    private void drawUserIcon(Graphics2D g2, int centerX, int centerY, int size) {
        int headDiameter = size * 22 / 100;
        int headY = centerY - size * 26 / 100;
        g2.fillOval(centerX - headDiameter / 2, headY, headDiameter, headDiameter);

        int bodyWidth = size * 46 / 100;
        int bodyTop = centerY + size * 2 / 100;
        g2.fillArc(centerX - bodyWidth / 2, bodyTop, bodyWidth, bodyWidth, 0, 180);
    }

    private void drawLockIcon(Graphics2D g2, int centerX, int centerY, int size) {
        int lockWidth = size * 40 / 100;
        int lockHeight = size * 30 / 100;
        int bodyTop = centerY - size * 3 / 100;

        g2.fillRoundRect(centerX - lockWidth / 2, bodyTop, lockWidth, lockHeight, 4, 4);

        int shackleWidth = lockWidth * 60 / 100;
        int shackleHeight = size * 24 / 100;
        g2.setStroke(new BasicStroke(size * 6f / 100f));
        g2.drawArc(centerX - shackleWidth / 2, bodyTop - shackleHeight,
                shackleWidth, shackleHeight * 2, 0, 180);

        int holeDiameter = Math.max(3, size * 7 / 100);
        g2.setColor(getBackground());
        g2.fillOval(centerX - holeDiameter / 2, bodyTop + lockHeight / 3, holeDiameter, holeDiameter);
    }
}