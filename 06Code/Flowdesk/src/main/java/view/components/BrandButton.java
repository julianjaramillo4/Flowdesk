package view.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import view.theme.BrandTheme;

public class BrandButton extends JButton {

    public enum Variant {
        PRIMARY,
        SECONDARY,
        DANGER,
        SIDEBAR
    }

    private final Variant variant;
    private boolean activeSidebar;

    public BrandButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        setFont(BrandTheme.FONT_BUTTON);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(148, 40));
        updateForeground();
    }

    public void setActiveSidebar(boolean activeSidebar) {
        this.activeSidebar = activeSidebar;
        updateForeground();
        repaint();
    }

    private void updateForeground() {
        switch (variant) {
            case PRIMARY, DANGER -> setForeground(Color.WHITE);
            case SECONDARY -> setForeground(BrandTheme.PRIMARY);
            case SIDEBAR ->
                    setForeground(activeSidebar ? Color.WHITE : BrandTheme.TEXT_ON_DARK_MUTED);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ButtonModel model = getModel();
        Color background = resolveBackground(model);
        Color border = resolveBorder();

        int width = getWidth();
        int height = getHeight();

        g2.setColor(background);
        g2.fillRoundRect(0, 0, width - 1, height - 1, 10, 10);

        if (border != null) {
            g2.setColor(border);
            g2.drawRoundRect(0, 0, width - 1, height - 1, 10, 10);
        }

        if (variant == Variant.SIDEBAR && activeSidebar) {
            g2.setColor(BrandTheme.ACCENT_CYAN);
            g2.fillRoundRect(0, 6, 4, height - 12, 4, 4);
        }

        g2.dispose();
        super.paintComponent(g);
    }

    private Color resolveBackground(ButtonModel model) {
        if (!isEnabled()) {
            return BrandTheme.BORDER;
        }
        return switch (variant) {
            case PRIMARY -> {
                if (model.isPressed()) yield BrandTheme.PRIMARY_DARK;
                if (model.isRollover()) yield BrandTheme.PRIMARY_LIGHT;
                yield BrandTheme.PRIMARY;
            }
            case DANGER -> {
                if (model.isPressed()) yield Color.decode("#8E1C1C");
                if (model.isRollover()) yield Color.decode("#D83B3B");
                yield BrandTheme.DANGER;
            }
            case SECONDARY -> {
                if (model.isPressed()) yield BrandTheme.PRIMARY_SOFT;
                if (model.isRollover()) yield BrandTheme.SURFACE_ALT;
                yield BrandTheme.SURFACE;
            }
            case SIDEBAR -> {
                if (activeSidebar) yield BrandTheme.PRIMARY_LIGHT;
                if (model.isRollover()) yield BrandTheme.PRIMARY_DARK;
                yield new Color(0, 0, 0, 0);
            }
        };
    }

    private Color resolveBorder() {
        return variant == Variant.SECONDARY ? BrandTheme.BORDER : null;
    }
}
