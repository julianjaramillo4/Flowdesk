package com.runtimedynamic.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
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
    public static final Color BORDER_FOCUS = Color.decode("#1BA3DC");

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

    public static final int SPACE_XS = 8;
    public static final int SPACE_SM = 16;
    public static final int SPACE_MD = 24;
    public static final int SPACE_LG = 32;

    private BrandTheme() {}

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(SPACE_MD, SPACE_MD, SPACE_MD, SPACE_MD));
    }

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
        String display = required ? text + " *" : text;
        JLabel label = new JLabel(display);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static JPanel createCmykRibbon(int height) {
        JPanel ribbon = new JPanel(new java.awt.GridLayout(1, 4, 0, 0));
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
}
