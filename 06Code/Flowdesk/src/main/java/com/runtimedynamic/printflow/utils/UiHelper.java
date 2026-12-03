package com.runtimedynamic.printflow.utils;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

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
    public static final Color BG_LIGHT = new Color(244, 246, 249);
    public static final char PASSWORD_DOT = '\u2022';

    private static final String HINT_KEY = "printflow.hint";
    private static final String ACTIVE_KEY = "printflow.hint.active";

    public static void setLogo(JLabel label, int width, int height) {
        URL url = UiHelper.class.getResource("/images/logo_imprenta.png");
        if (url != null) {
            ImageIcon raw = new ImageIcon(url);
            Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(scaled));
            label.setText("");
        }
    }

    public static JPanel createCmykBar() {
        JPanel bar = new JPanel(new GridLayout(1, 4));
        bar.setPreferredSize(new Dimension(0, 6));
        JPanel c = new JPanel();
        c.setBackground(CYAN);
        JPanel m = new JPanel();
        m.setBackground(MAGENTA);
        JPanel y = new JPanel();
        y.setBackground(YELLOW);
        JPanel k = new JPanel();
        k.setBackground(new Color(30, 30, 30));
        bar.add(c);
        bar.add(m);
        bar.add(y);
        bar.add(k);
        return bar;
    }

    public static JPanel createHeaderBanner(String titleText) {
        JPanel wrapper = new JPanel(new java.awt.BorderLayout());
        JPanel top = new JPanel(new java.awt.BorderLayout());
        top.setBackground(PRIMARY);
        top.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        JLabel brand = new JLabel("Imprenta Tumbaco · PrintFlow", SwingConstants.RIGHT);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 13));
        brand.setForeground(YELLOW);
        top.add(title, java.awt.BorderLayout.WEST);
        top.add(brand, java.awt.BorderLayout.EAST);
        wrapper.add(top, java.awt.BorderLayout.CENTER);
        wrapper.add(createCmykBar(), java.awt.BorderLayout.SOUTH);
        return wrapper;
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(115, 34));
        return btn;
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
}
