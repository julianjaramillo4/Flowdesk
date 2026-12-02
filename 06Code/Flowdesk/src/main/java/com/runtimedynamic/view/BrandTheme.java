package com.runtimedynamic.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.Border;

public final class BrandTheme {

    public static final Color PRIMARY = Color.decode("#0B4A6F");
    public static final Color PRIMARY_DARK = Color.decode("#073450");
    public static final Color PRIMARY_LIGHT = Color.decode("#146493");
    public static final Color PRIMARY_SOFT = Color.decode("#E6F2F8");

    public static final Color ACCENT_CYAN = Color.decode("#1BA3DC");
    public static final Color ACCENT_MAGENTA = Color.decode("#C81E78");
    public static final Color ACCENT_YELLOW = Color.decode("#F2D63D");
    public static final Color CHARCOAL = Color.decode("#231F20");

    public static final Color BACKGROUND = Color.decode("#F4F6F9");
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_ALT = Color.decode("#F8FAFC");
    public static final Color BORDER = Color.decode("#D5DFE8");

    public static final Color TEXT_PRIMARY = Color.decode("#1A2530");
    public static final Color TEXT_MUTED = Color.decode("#5B6B7A");
    public static final Color TEXT_ON_DARK = Color.WHITE;
    public static final Color TEXT_ON_DARK_MUTED = Color.decode("#C4DCEB");

    public static final Color SUCCESS = Color.decode("#157F52");
    public static final Color SUCCESS_BG = Color.decode("#E8F6EF");
    public static final Color WARNING = Color.decode("#B87A14");
    public static final Color WARNING_BG = Color.decode("#FEF6E6");
    public static final Color DANGER = Color.decode("#C62828");
    public static final Color DANGER_BG = Color.decode("#FDECEC");
    public static final Color INFO = Color.decode("#0B4A6F");
    public static final Color INFO_BG = Color.decode("#E6F2F8");

    public static final Font FONT_DISPLAY = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 26);

    public static final int SPACE_SM = 16;

    public enum ButtonVariant {
        PRIMARY,
        SECONDARY,
        DANGER,
        SIDEBAR
    }

    private BrandTheme() {}

    public static Border createCompactCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(SPACE_SM, SPACE_SM, SPACE_SM, SPACE_SM));
    }

    public static Border createInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(SURFACE);
        field.setCaretColor(PRIMARY);
        field.setBorder(createInputBorder());
        field.setPreferredSize(new Dimension(260, 40));
    }

    public static void stylePasswordField(JPasswordField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(SURFACE);
        field.setCaretColor(PRIMARY);
        field.setBorder(createInputBorder());
        field.setPreferredSize(new Dimension(260, 40));
    }

    public static <T> void styleComboBox(JComboBox<T> comboBox) {
        comboBox.setFont(FONT_BODY);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBackground(SURFACE);
        comboBox.setPreferredSize(new Dimension(260, 40));
    }

    public static JLabel createFieldLabel(String text, boolean required) {
        JLabel label = new JLabel(required ? text + " *" : text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static JPanel createCmykRibbon(int height) {
        JPanel ribbon = new JPanel(new GridLayout(1, 4, 0, 0));
        ribbon.setPreferredSize(new Dimension(10, height));
        ribbon.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        ribbon.add(colorBlock(PRIMARY));
        ribbon.add(colorBlock(ACCENT_CYAN));
        ribbon.add(colorBlock(ACCENT_MAGENTA));
        ribbon.add(colorBlock(ACCENT_YELLOW));
        return ribbon;
    }

    private static JPanel colorBlock(Color color) {
        JPanel block = new JPanel();
        block.setBackground(color);
        return block;
    }

    public static StyledButton createButton(String text, ButtonVariant variant) {
        return new StyledButton(text, variant);
    }

    public static JPanel createLogoPanel(boolean lightOnDark, boolean compact) {
        return new LogoCanvas(lightOnDark, compact);
    }

    public static final class StyledButton extends JButton {
        private final ButtonVariant variant;
        private boolean activeSidebar;

        public StyledButton(String text, ButtonVariant variant) {
            super(text);
            this.variant = variant;
            setFont(FONT_BUTTON);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(140, 40));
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
                case SECONDARY -> setForeground(PRIMARY);
                case SIDEBAR -> setForeground(activeSidebar ? Color.WHITE : TEXT_ON_DARK_MUTED);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            ButtonModel model = getModel();
            Color background = resolveBackground(model);
            int width = getWidth();
            int height = getHeight();

            g2.setColor(background);
            g2.fillRoundRect(0, 0, width - 1, height - 1, 10, 10);

            if (variant == ButtonVariant.SECONDARY) {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, width - 1, height - 1, 10, 10);
            }

            if (variant == ButtonVariant.SIDEBAR && activeSidebar) {
                g2.setColor(ACCENT_CYAN);
                g2.fillRoundRect(0, 6, 4, height - 12, 4, 4);
            }

            g2.dispose();
            super.paintComponent(g);
        }

        private Color resolveBackground(ButtonModel model) {
            if (!isEnabled()) {
                return BORDER;
            }
            return switch (variant) {
                case PRIMARY -> {
                    if (model.isPressed()) yield PRIMARY_DARK;
                    if (model.isRollover()) yield PRIMARY_LIGHT;
                    yield PRIMARY;
                }
                case DANGER -> {
                    if (model.isPressed()) yield Color.decode("#8E1C1C");
                    if (model.isRollover()) yield Color.decode("#D83B3B");
                    yield DANGER;
                }
                case SECONDARY -> {
                    if (model.isPressed()) yield PRIMARY_SOFT;
                    if (model.isRollover()) yield SURFACE_ALT;
                    yield SURFACE;
                }
                case SIDEBAR -> {
                    if (activeSidebar) yield PRIMARY_LIGHT;
                    if (model.isRollover()) yield PRIMARY_DARK;
                    yield new Color(0, 0, 0, 0);
                }
            };
        }
    }

    private static final class LogoCanvas extends JPanel {
        private final boolean lightOnDark;
        private final boolean compact;

        private LogoCanvas(boolean lightOnDark, boolean compact) {
            this.lightOnDark = lightOnDark;
            this.compact = compact;
            setOpaque(false);
            setPreferredSize(compact ? new Dimension(210, 56) : new Dimension(370, 118));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            double scale = compact ? 0.48 : 0.96;
            int ox = compact ? 6 : 16;
            int oy = compact ? 4 : 8;

            Path2D yellow = new Path2D.Double();
            yellow.moveTo(ox + 48 * scale, oy + 76 * scale);
            yellow.curveTo(
                    ox + 52 * scale,
                    oy + 42 * scale,
                    ox + 70 * scale,
                    oy + 18 * scale,
                    ox + 102 * scale,
                    oy + 10 * scale);
            yellow.curveTo(
                    ox + 100 * scale,
                    oy + 36 * scale,
                    ox + 80 * scale,
                    oy + 54 * scale,
                    ox + 48 * scale,
                    oy + 76 * scale);
            yellow.closePath();
            g2.setColor(ACCENT_YELLOW);
            g2.fill(yellow);

            Path2D cyan = new Path2D.Double();
            cyan.moveTo(ox + 46 * scale, oy + 80 * scale);
            cyan.curveTo(
                    ox + 34 * scale,
                    oy + 44 * scale,
                    ox + 42 * scale,
                    oy + 20 * scale,
                    ox + 64 * scale,
                    oy + 8 * scale);
            cyan.curveTo(
                    ox + 76 * scale,
                    oy + 28 * scale,
                    ox + 68 * scale,
                    oy + 56 * scale,
                    ox + 46 * scale,
                    oy + 80 * scale);
            cyan.closePath();
            g2.setColor(ACCENT_CYAN);
            g2.fill(cyan);

            Path2D magenta = new Path2D.Double();
            magenta.moveTo(ox + 44 * scale, oy + 82 * scale);
            magenta.curveTo(
                    ox + 20 * scale,
                    oy + 58 * scale,
                    ox + 16 * scale,
                    oy + 36 * scale,
                    ox + 26 * scale,
                    oy + 22 * scale);
            magenta.curveTo(
                    ox + 44 * scale,
                    oy + 32 * scale,
                    ox + 48 * scale,
                    oy + 58 * scale,
                    ox + 44 * scale,
                    oy + 82 * scale);
            magenta.closePath();
            g2.setColor(ACCENT_MAGENTA);
            g2.fill(magenta);

            Path2D charcoal = new Path2D.Double();
            charcoal.moveTo(ox + 6 * scale, oy + 54 * scale);
            charcoal.curveTo(
                    ox + 26 * scale,
                    oy + 56 * scale,
                    ox + 48 * scale,
                    oy + 84 * scale,
                    ox + 86 * scale,
                    oy + 96 * scale);
            charcoal.curveTo(
                    ox + 48 * scale,
                    oy + 102 * scale,
                    ox + 18 * scale,
                    oy + 86 * scale,
                    ox + 6 * scale,
                    oy + 54 * scale);
            charcoal.closePath();
            g2.setColor(lightOnDark ? new Color(235, 242, 248, 225) : CHARCOAL);
            g2.fill(charcoal);

            int textX = ox + (int) (108 * scale);
            int mainBaseline = oy + (int) (72 * scale);
            int subBaseline = oy + (int) (98 * scale);

            g2.setColor(lightOnDark ? TEXT_ON_DARK : PRIMARY);
            g2.setFont(new Font("SansSerif", Font.BOLD, compact ? 18 : 33));
            g2.drawString("IMPRENTA", textX, mainBaseline);

            g2.setColor(lightOnDark ? TEXT_ON_DARK_MUTED : CHARCOAL);
            g2.setFont(new Font("SansSerif", Font.PLAIN, compact ? 13 : 21));
            g2.drawString("Tumbaco", textX + (compact ? 42 : 98), subBaseline);

            g2.dispose();
        }
    }
}
