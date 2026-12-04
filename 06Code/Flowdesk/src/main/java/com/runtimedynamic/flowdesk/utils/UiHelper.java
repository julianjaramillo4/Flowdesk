package com.runtimedynamic.flowdesk.utils;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.net.URL;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;

public class UiHelper {

    public static final Color PRIMARY = new Color(11, 74, 111);
    public static final Color PRIMARY_DARK = new Color(7, 52, 80);
    public static final Color CYAN = new Color(27, 163, 220);
    public static final Color MAGENTA = new Color(200, 30, 120);
    public static final Color YELLOW = new Color(242, 214, 61);
    public static final Color SUCCESS = new Color(27, 115, 64);
    public static final Color SUCCESS_BG = new Color(232, 245, 233);
    public static final Color DANGER = new Color(198, 40, 40);
    public static final Color DANGER_BG = new Color(255, 235, 238);
    public static final Color PLACEHOLDER = new Color(145, 158, 171);
    public static final Color TEXT = new Color(26, 37, 48);
    public static final Color READONLY_BG = new Color(238, 242, 246);
    public static final char PASSWORD_DOT = '\u2022';

    private static final String HINT_KEY = "flowdesk.hint";
    private static final String ACTIVE_KEY = "flowdesk.hint.active";
    private static final String NAV_SELECTED_KEY = "flowdesk.nav.selected";
    private static final String NAV_DANGER_KEY = "flowdesk.nav.danger";

    public static void setLogo(JLabel label, int width, int height) {
        URL url = UiHelper.class.getResource("/images/logo_imprenta.png");
        if (url != null) {
            ImageIcon raw = new ImageIcon(url);
            Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(scaled));
            label.setText("");
        }
    }

    public static void setWindowIcon(Window window) {
        URL url = UiHelper.class.getResource("/images/logo_imprenta.png");
        if (url != null && window != null) {
            window.setIconImage(new ImageIcon(url).getImage());
        }
    }

    public static void configurePasswordDots(JPasswordField... fields) {
        for (JPasswordField field : fields) {
            field.setEchoChar(PASSWORD_DOT);
        }
    }

    public static void makeReadOnlyId(JTextField field) {
        field.setEditable(false);
        field.setFocusable(false);
        field.setBackground(READONLY_BG);
        field.setForeground(PRIMARY_DARK);
        field.setToolTipText("Código generado automáticamente por el sistema");
    }

    public static void setPlaceholder(JTextField field, String hint, String tooltip) {
        field.putClientProperty(HINT_KEY, hint);
        field.setToolTipText(tooltip != null ? tooltip : hint);
        showPlaceholderIfEmpty(field);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (isShowingPlaceholder(field)) {
                    field.putClientProperty(ACTIVE_KEY, Boolean.FALSE);
                    field.setText("");
                    field.setForeground(TEXT);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                showPlaceholderIfEmpty(field);
            }
        });
    }

    public static void setFieldValue(JTextField field, String value) {
        if (value == null || value.isBlank()) {
            showPlaceholderIfEmpty(field);
        } else {
            field.putClientProperty(ACTIVE_KEY, Boolean.FALSE);
            field.setForeground(TEXT);
            field.setText(value);
        }
    }

    public static void clearField(JTextField field) {
        field.putClientProperty(ACTIVE_KEY, Boolean.FALSE);
        field.setText("");
        showPlaceholderIfEmpty(field);
    }

    public static String getFieldValue(JTextField field) {
        String text = field.getText() == null ? "" : field.getText().trim();
        String hint = (String) field.getClientProperty(HINT_KEY);
        if (hint != null && text.equals(hint) && isShowingPlaceholder(field)) {
            return "";
        }
        return text;
    }

    public static boolean isShowingPlaceholder(JTextField field) {
        return Boolean.TRUE.equals(field.getClientProperty(ACTIVE_KEY));
    }

    private static void showPlaceholderIfEmpty(JTextField field) {
        String hint = (String) field.getClientProperty(HINT_KEY);
        if (hint != null && (field.getText() == null || field.getText().isEmpty())) {
            field.putClientProperty(ACTIVE_KEY, Boolean.TRUE);
            field.setForeground(PLACEHOLDER);
            field.setText(hint);
        }
    }

    public static void attachChangeListener(Runnable callback, JTextField... fields) {
        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                callback.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                callback.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                callback.run();
            }
        };
        for (JTextField field : fields) {
            field.getDocument().addDocumentListener(listener);
        }
    }

    public static void attachPasswordListener(Runnable callback, JPasswordField... fields) {
        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                callback.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                callback.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                callback.run();
            }
        };
        for (JPasswordField field : fields) {
            field.getDocument().addDocumentListener(listener);
        }
    }

    public static void showSuccess(JLabel statusLabel, String message) {
        statusLabel.setOpaque(true);
        statusLabel.setBackground(SUCCESS_BG);
        statusLabel.setForeground(SUCCESS);
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SUCCESS, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        statusLabel.setText("Listo: " + message);
    }

    public static void showError(Component parent, JLabel statusLabel, String message) {
        statusLabel.setOpaque(true);
        statusLabel.setBackground(DANGER_BG);
        statusLabel.setForeground(DANGER);
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DANGER, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        statusLabel.setText(message);
        JOptionPane.showMessageDialog(parent, message, "Revise los datos ingresados", JOptionPane.WARNING_MESSAGE);
    }

    public static void showInfoStatus(JLabel statusLabel, String message) {
        statusLabel.setOpaque(false);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        statusLabel.setForeground(PRIMARY);
        statusLabel.setText(message);
    }

    public static void styleActionButtons(JButton... buttons) {
        for (JButton btn : buttons) {
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setFocusPainted(false);
        }
    }

    public static Icon createHamburgerIcon(Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 2, y + 3, x + 18, y + 3);
                g2.drawLine(x + 2, y + 9, x + 18, y + 9);
                g2.drawLine(x + 2, y + 15, x + 18, y + 15);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 20;
            }

            @Override
            public int getIconHeight() {
                return 18;
            }
        };
    }

    public static Icon createCloseMenuIcon(Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 4, y + 3, x + 16, y + 15);
                g2.drawLine(x + 16, y + 3, x + 4, y + 15);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 20;
            }

            @Override
            public int getIconHeight() {
                return 18;
            }
        };
    }

    public static void styleFlatIconButton(JButton button, Color normalBg, Color hoverBg) {
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                ButtonModel m = b.getModel();
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(m.isRollover() || m.isPressed() ? hoverBg : normalBg);
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
                g2.dispose();
                super.paint(g, c);
            }
        });
    }

    public static void styleSidebarNavItem(JButton button, String iconKind, boolean selected, boolean danger) {
        button.putClientProperty(NAV_SELECTED_KEY, selected);
        button.putClientProperty(NAV_DANGER_KEY, danger);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(12);
        button.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        applySidebarNavColors(button, iconKind);
        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                ButtonModel m = b.getModel();
                boolean isSel = Boolean.TRUE.equals(b.getClientProperty(NAV_SELECTED_KEY));
                boolean isDanger = Boolean.TRUE.equals(b.getClientProperty(NAV_DANGER_KEY));
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int h = c.getHeight();
                if (isSel) {
                    g2.setColor(new Color(27, 163, 220, 195));
                    g2.fillRoundRect(0, 1, c.getWidth(), h - 2, h, h);
                } else if (m.isPressed()) {
                    g2.setColor(isDanger ? new Color(214, 58, 58, 130) : new Color(255, 255, 255, 42));
                    g2.fillRoundRect(0, 1, c.getWidth(), h - 2, h, h);
                } else if (m.isRollover()) {
                    g2.setColor(isDanger ? new Color(214, 58, 58, 95) : new Color(255, 255, 255, 26));
                    g2.fillRoundRect(0, 1, c.getWidth(), h - 2, h, h);
                }
                g2.dispose();
                super.paint(g, c);
            }
        });
    }

    public static void setSidebarNavSelected(JButton button, String iconKind, boolean selected) {
        button.putClientProperty(NAV_SELECTED_KEY, selected);
        applySidebarNavColors(button, iconKind);
        button.repaint();
    }

    private static void applySidebarNavColors(JButton button, String iconKind) {
        boolean isSel = Boolean.TRUE.equals(button.getClientProperty(NAV_SELECTED_KEY));
        boolean isDanger = Boolean.TRUE.equals(button.getClientProperty(NAV_DANGER_KEY));
        Color fg = isDanger
                ? new Color(255, 198, 198)
                : (isSel ? Color.WHITE : new Color(214, 232, 243));
        button.setForeground(fg);
        button.setFont(new Font("Segoe UI", isSel || isDanger ? Font.BOLD : Font.PLAIN, 13));
        button.setIcon(createNavIcon(iconKind, fg));
    }

    public static Icon createNavIcon(String kind, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.65f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (kind) {
                    case "dashboard" -> {
                        g2.drawRoundRect(x + 1, y + 1, 6, 6, 2, 2);
                        g2.drawRoundRect(x + 10, y + 1, 6, 6, 2, 2);
                        g2.drawRoundRect(x + 1, y + 10, 6, 6, 2, 2);
                        g2.drawRoundRect(x + 10, y + 10, 6, 6, 2, 2);
                    }
                    case "customers" -> {
                        g2.drawOval(x + 5, y + 2, 7, 7);
                        g2.drawArc(x + 2, y + 10, 13, 8, 0, 180);
                    }
                    case "orders" -> {
                        g2.drawRoundRect(x + 3, y + 2, 11, 14, 2, 2);
                        g2.drawLine(x + 6, y + 6, x + 11, y + 6);
                        g2.drawLine(x + 6, y + 9, x + 11, y + 9);
                        g2.drawLine(x + 6, y + 12, x + 9, y + 12);
                    }
                    case "payments" -> {
                        g2.drawRoundRect(x + 1, y + 4, 15, 10, 3, 3);
                        g2.drawLine(x + 1, y + 8, x + 16, y + 8);
                        g2.drawOval(x + 11, y + 10, 2, 2);
                    }
                    case "products" -> {
                        g2.drawRoundRect(x + 2, y + 4, 13, 11, 2, 2);
                        g2.drawLine(x + 2, y + 8, x + 15, y + 8);
                        g2.drawLine(x + 8, y + 4, x + 8, y + 15);
                    }
                    case "categories" -> {
                        g2.drawRoundRect(x + 2, y + 2, 6, 6, 2, 2);
                        g2.drawRoundRect(x + 10, y + 2, 6, 6, 2, 2);
                        g2.drawLine(x + 2, y + 12, x + 16, y + 12);
                        g2.drawLine(x + 2, y + 15, x + 11, y + 15);
                    }
                    case "reports" -> {
                        g2.drawLine(x + 2, y + 15, x + 16, y + 15);
                        g2.drawRect(x + 3, y + 10, 3, 5);
                        g2.drawRect(x + 8, y + 6, 3, 9);
                        g2.drawRect(x + 13, y + 3, 3, 12);
                    }
                    case "users" -> {
                        g2.drawOval(x + 6, y + 2, 5, 5);
                        g2.drawArc(x + 3, y + 8, 11, 7, 0, 180);
                        g2.drawLine(x + 14, y + 5, x + 14, y + 9);
                        g2.drawLine(x + 12, y + 7, x + 16, y + 7);
                    }
                    case "logout" -> {
                        g2.drawRoundRect(x + 2, y + 2, 8, 14, 2, 2);
                        g2.drawLine(x + 8, y + 9, x + 16, y + 9);
                        g2.drawLine(x + 13, y + 6, x + 16, y + 9);
                        g2.drawLine(x + 13, y + 12, x + 16, y + 9);
                    }
                    default -> g2.drawOval(x + 4, y + 4, 9, 9);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 18;
            }

            @Override
            public int getIconHeight() {
                return 18;
            }
        };
    }
}
