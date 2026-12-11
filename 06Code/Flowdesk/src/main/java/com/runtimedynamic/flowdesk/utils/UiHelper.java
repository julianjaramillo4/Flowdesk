package com.runtimedynamic.flowdesk.utils;

import com.runtimedynamic.flowdesk.view.FrmAlertDialog;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.prefs.Preferences;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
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
    public static final Color WARNING = new Color(156, 95, 0);
    public static final Color WARNING_BG = new Color(255, 248, 225);
    public static final Color WARNING_BORDER = new Color(230, 161, 0);
    public static final Color PLACEHOLDER = new Color(145, 158, 171);
    public static final Color TEXT = new Color(26, 37, 48);
    public static final Color READONLY_BG = new Color(238, 242, 246);
    public static final char PASSWORD_DOT = '\u2022';

    private static final String HINT_KEY = "flowdesk.hint";
    private static final String ACTIVE_KEY = "flowdesk.hint.active";
    private static final String NAV_SELECTED_KEY = "flowdesk.nav.selected";
    private static final String NAV_DANGER_KEY = "flowdesk.nav.danger";
    private static final String NAV_DROPDOWN_KEY = "flowdesk.nav.dropdown";
    private static final String LIGHT_BG_KEY = "flowdesk.theme.lightBg";
    private static final String LIGHT_FG_KEY = "flowdesk.theme.lightFg";
    private static final String PREF_DARK_MODE = "flowdesk.darkMode";
    private static final Color DARK_BG = new Color(15, 23, 42);
    private static final Color DARK_SURFACE = new Color(30, 41, 59);
    private static final Color DARK_INPUT = new Color(15, 23, 42);
    private static final Color DARK_READONLY = new Color(51, 65, 85);
    private static final Color DARK_TEXT = new Color(241, 245, 249);
    private static final Color DARK_MUTED = new Color(148, 163, 184);
    private static final Color DARK_ACCENT = new Color(125, 211, 252);
    private static boolean darkMode = Preferences.userNodeForPackage(UiHelper.class).getBoolean(PREF_DARK_MODE, false);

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
        if (window != null) {
            applyTheme(window);
        }
    }

    public static void maximizeModuleWindow(JFrame frame) {
        if (frame == null) {
            return;
        }
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = Math.max(960, (int) (bounds.width * 0.94));
        int height = Math.max(640, (int) (bounds.height * 0.92));
        frame.setMinimumSize(new Dimension(960, 620));
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);
        frame.setExtendedState(frame.getExtendedState() | JFrame.MAXIMIZED_BOTH);
    }

    public static Path resolveDownloadsDirectory() {
        String home = System.getProperty("user.home", ".");
        Path downloads = Path.of(home, "Downloads");
        if (Files.isDirectory(downloads)) {
            return downloads;
        }
        Path descargas = Path.of(home, "Descargas");
        if (Files.isDirectory(descargas)) {
            return descargas;
        }
        try {
            Files.createDirectories(downloads);
            return downloads;
        } catch (Exception ex) {
            return Path.of(home);
        }
    }

    public static Path resolveUniqueFile(Path directory, String fileName) {
        Path candidate = directory.resolve(fileName);
        if (!Files.exists(candidate)) {
            return candidate;
        }
        int dot = fileName.lastIndexOf('.');
        String base = dot > 0 ? fileName.substring(0, dot) : fileName;
        String ext = dot > 0 ? fileName.substring(dot) : "";
        int index = 2;
        while (Files.exists(directory.resolve(base + "_" + index + ext))) {
            index++;
        }
        return directory.resolve(base + "_" + index + ext);
    }

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static boolean toggleTheme() {
        setDarkMode(!darkMode);
        return darkMode;
    }

    public static void setDarkMode(boolean enabled) {
        darkMode = enabled;
        try {
            Preferences.userNodeForPackage(UiHelper.class).putBoolean(PREF_DARK_MODE, enabled);
        } catch (RuntimeException ignored) {
        }
        for (Window w : Window.getWindows()) {
            if (w != null && w.isDisplayable()) {
                applyTheme(w);
            }
        }
    }

    public static void applyTheme(Window window) {
        if (window == null) {
            return;
        }
        applyThemeRecursive(window, darkMode);
        window.repaint();
    }

    public static void applyTheme(Component component) {
        if (component == null) {
            return;
        }
        applyThemeRecursive(component, darkMode);
        component.repaint();
    }

    private static void applyThemeRecursive(Component comp, boolean dark) {
        if (comp instanceof JComponent jc) {
            if (jc.getClientProperty(LIGHT_BG_KEY) == null && jc.getBackground() != null) {
                jc.putClientProperty(LIGHT_BG_KEY, jc.getBackground());
            }
            if (jc.getClientProperty(LIGHT_FG_KEY) == null && jc.getForeground() != null) {
                jc.putClientProperty(LIGHT_FG_KEY, jc.getForeground());
            }
            Color origBg = (Color) jc.getClientProperty(LIGHT_BG_KEY);
            Color origFg = (Color) jc.getClientProperty(LIGHT_FG_KEY);

            if (comp instanceof JPanel) {
                if (origBg != null) {
                    if (isWhiteLike(origBg)) {
                        jc.setBackground(dark ? DARK_SURFACE : origBg);
                    } else if (isSoftLightBg(origBg)) {
                        jc.setBackground(dark ? DARK_BG : origBg);
                    }
                }
            } else if (comp instanceof JViewport) {
                jc.setBackground(dark ? DARK_SURFACE : Color.WHITE);
            } else if (comp instanceof JScrollPane) {
                jc.setBackground(dark ? DARK_SURFACE : (origBg != null ? origBg : Color.WHITE));
            } else if (comp instanceof JTextField tf) {
                boolean readOnly = !tf.isEditable();
                if (dark) {
                    tf.setBackground(readOnly ? DARK_READONLY : DARK_INPUT);
                    tf.setForeground(isShowingPlaceholder(tf) ? DARK_MUTED : (readOnly ? DARK_ACCENT : DARK_TEXT));
                    tf.setCaretColor(DARK_ACCENT);
                } else {
                    tf.setBackground(readOnly ? READONLY_BG : Color.WHITE);
                    tf.setForeground(isShowingPlaceholder(tf) ? PLACEHOLDER : (readOnly ? PRIMARY_DARK : TEXT));
                    tf.setCaretColor(TEXT);
                }
            } else if (comp instanceof JComboBox<?>) {
                jc.setBackground(dark ? DARK_INPUT : Color.WHITE);
                jc.setForeground(dark ? DARK_TEXT : TEXT);
            } else if (comp instanceof JTable table) {
                if (dark) {
                    table.setBackground(DARK_BG);
                    table.setForeground(DARK_TEXT);
                    table.setGridColor(new Color(51, 65, 85));
                    table.setSelectionBackground(TableStyle.SELECTED_BLUE_DARK);
                    table.setSelectionForeground(Color.WHITE);
                } else {
                    table.setBackground(new Color(241, 245, 249));
                    table.setForeground(TEXT);
                    table.setGridColor(new Color(224, 232, 240));
                    table.setSelectionBackground(TableStyle.SELECTED_BLUE);
                    table.setSelectionForeground(Color.WHITE);
                }
            } else if (comp instanceof JLabel && origFg != null) {
                Container parent = comp.getParent();
                boolean onDarkBrandHeader = parent != null && parent.getBackground() != null && isBrandDark(parent.getBackground());
                if (!onDarkBrandHeader) {
                    if (isDarkInk(origFg)) {
                        jc.setForeground(dark ? DARK_TEXT : origFg);
                    } else if (isMutedInk(origFg)) {
                        jc.setForeground(dark ? DARK_MUTED : origFg);
                    } else if (origFg.equals(PRIMARY)) {
                        jc.setForeground(dark ? DARK_ACCENT : origFg);
                    }
                }
            } else if (comp instanceof JButton && origBg != null && (isSoftLightBg(origBg) || isWhiteLike(origBg))) {
                jc.setBackground(dark ? DARK_READONLY : origBg);
                if (origFg != null && (isDarkInk(origFg) || origFg.equals(PRIMARY))) {
                    jc.setForeground(dark ? DARK_TEXT : origFg);
                }
            } else if (comp instanceof JMenuBar menuBar) {
                menuBar.setOpaque(true);
                menuBar.setBackground(dark ? DARK_SURFACE : new Color(248, 250, 252));
                menuBar.setBorder(BorderFactory.createMatteBorder(
                        0, 0, 1, 0, dark ? new Color(51, 65, 85) : new Color(213, 223, 232)));
            } else if (comp instanceof JMenu menu) {
                menu.setBackground(dark ? DARK_SURFACE : new Color(248, 250, 252));
                menu.setForeground(dark ? DARK_TEXT : TEXT);
                applyThemeRecursive(menu.getPopupMenu(), dark);
            } else if (comp instanceof JPopupMenu popup) {
                popup.setBackground(dark ? DARK_SURFACE : Color.WHITE);
                popup.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(dark ? new Color(51, 65, 85) : new Color(213, 223, 232), 1),
                        BorderFactory.createEmptyBorder(4, 0, 4, 0)));
            } else if (comp instanceof JMenuItem item) {
                item.setOpaque(true);
                item.setBackground(dark ? DARK_SURFACE : Color.WHITE);
                if (origFg != null && origFg.equals(DANGER)) {
                    item.setForeground(dark ? new Color(248, 113, 113) : DANGER);
                } else {
                    item.setForeground(dark ? DARK_TEXT : TEXT);
                }
            } else if (comp instanceof JSeparator sep && comp.getParent() instanceof JPopupMenu) {
                sep.setForeground(dark ? new Color(51, 65, 85) : new Color(226, 232, 240));
                sep.setBackground(dark ? DARK_SURFACE : Color.WHITE);
            }
        }
        if (comp instanceof Container container) {
            for (Component child : container.getComponents()) {
                applyThemeRecursive(child, dark);
            }
        }
    }

    private static boolean isWhiteLike(Color c) {
        return c.getRed() >= 248 && c.getGreen() >= 248 && c.getBlue() >= 248;
    }

    private static boolean isSoftLightBg(Color c) {
        return c.getRed() >= 225 && c.getGreen() >= 230 && c.getBlue() >= 235 && !isWhiteLike(c);
    }

    private static boolean isBrandDark(Color c) {
        return c.getRed() < 40 && c.getGreen() < 90 && c.getBlue() > 80 && c.getBlue() < 140;
    }

    private static boolean isDarkInk(Color c) {
        return c.getRed() < 60 && c.getGreen() < 60 && c.getBlue() < 70;
    }

    private static boolean isMutedInk(Color c) {
        return c.getRed() >= 70 && c.getRed() <= 130 && c.getGreen() >= 90 && c.getGreen() <= 140 && c.getBlue() >= 100 && c.getBlue() <= 155;
    }

    public static void configurePasswordDots(JPasswordField... fields) {
        for (JPasswordField field : fields) {
            field.setEchoChar(PASSWORD_DOT);
        }
    }

    public static void installPasswordToggle(JPasswordField field) {
        if (field == null) {
            return;
        }
        field.setEchoChar(PASSWORD_DOT);
        field.setLayout(new BorderLayout());
        Insets currentMargin = field.getMargin();
        int top = currentMargin != null ? currentMargin.top : 2;
        int left = currentMargin != null ? currentMargin.left : 6;
        int bottom = currentMargin != null ? currentMargin.bottom : 2;
        int right = Math.max(currentMargin != null ? currentMargin.right : 0, 34);
        field.setMargin(new Insets(top, left, bottom, right));

        JButton btnTogglePassword = new JButton();
        btnTogglePassword.setPreferredSize(new Dimension(32, 24));
        btnTogglePassword.setOpaque(false);
        btnTogglePassword.setContentAreaFilled(false);
        btnTogglePassword.setBorderPainted(false);
        btnTogglePassword.setFocusPainted(false);
        btnTogglePassword.setFocusable(false);
        btnTogglePassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTogglePassword.setIcon(createActionIcon("preview", PRIMARY));
        btnTogglePassword.setToolTipText("Mostrar contraseña");
        btnTogglePassword.addActionListener(e -> {
            boolean hidden = field.getEchoChar() != (char) 0;
            field.setEchoChar(hidden ? (char) 0 : PASSWORD_DOT);
            btnTogglePassword.setIcon(createActionIcon(hidden ? "preview-off" : "preview", hidden ? CYAN : PRIMARY));
            btnTogglePassword.setToolTipText(hidden ? "Ocultar contraseña" : "Mostrar contraseña");
        });
        field.add(btnTogglePassword, BorderLayout.EAST);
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
        statusLabel.setText("Error: " + message);
        FrmAlertDialog.showAlert(parent, "Revise los datos ingresados", message, FrmAlertDialog.TYPE_ERROR);
    }

    public static void showInfoDialog(Component parent, String title, String message) {
        FrmAlertDialog.showAlert(parent, title, message, FrmAlertDialog.TYPE_INFO);
    }

    public static void openUserManual(Component parent) {
        Thread worker = new Thread(() -> {
            try {
                Path pdfToOpen = resolveUserManualTempFile();
                if (pdfToOpen == null || !Files.isRegularFile(pdfToOpen)) {
                    SwingUtilities.invokeLater(() -> FrmAlertDialog.showAlert(
                            parent,
                            "Manual de Usuario",
                            "No se encontró el archivo User_Manual_FlowDesk.pdf.",
                            FrmAlertDialog.TYPE_ERROR));
                    return;
                }
                if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                    Path fallbackPath = pdfToOpen.toAbsolutePath();
                    SwingUtilities.invokeLater(() -> showWarningDialog(
                            parent,
                            "Manual de Usuario",
                            "El sistema no permite abrir el visor PDF automáticamente.\nUbicación del manual:\n" + fallbackPath));
                    return;
                }
                Desktop.getDesktop().open(pdfToOpen.toFile());
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> FrmAlertDialog.showAlert(
                        parent,
                        "Error al abrir el Manual",
                        "No se pudo abrir el Manual de Usuario en PDF: " + ex.getMessage(),
                        FrmAlertDialog.TYPE_ERROR));
            }
        }, "flowdesk-open-manual");
        worker.setDaemon(true);
        worker.start();
    }

    private static Path resolveUserManualTempFile() throws IOException {
        try (InputStream in = UiHelper.class.getResourceAsStream("/User_manual/User_Manual_FlowDesk.pdf")) {
            if (in != null) {
                Path tempPdf = Files.createTempFile("User_Manual_FlowDesk_", ".pdf");
                tempPdf.toFile().deleteOnExit();
                Files.copy(in, tempPdf, StandardCopyOption.REPLACE_EXISTING);
                return tempPdf;
            }
        }
        Path[] fallbackCandidates = {
            Path.of("src", "main", "resources", "User_manual", "User_Manual_FlowDesk.pdf"),
            Path.of("06Code", "Flowdesk", "src", "main", "resources", "User_manual", "User_Manual_FlowDesk.pdf"),
            Path.of("..", "..", "07Other", "User_Manual_FlowDesk.pdf"),
            Path.of("07Other", "User_Manual_FlowDesk.pdf")
        };
        for (Path candidate : fallbackCandidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    public static void showWarningDialog(Component parent, String title, String message) {
        FrmAlertDialog.showAlert(parent, title, message, FrmAlertDialog.TYPE_WARNING);
    }

    public static boolean confirmAction(Component parent, String title, String message, String confirmLabel) {
        return FrmAlertDialog.showConfirm(parent, title, message, FrmAlertDialog.TYPE_WARNING, confirmLabel);
    }

    public static void showWarning(JLabel statusLabel, String message) {
        statusLabel.setOpaque(true);
        statusLabel.setBackground(WARNING_BG);
        statusLabel.setForeground(WARNING);
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WARNING_BORDER, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        statusLabel.setText("Advertencia: " + message);
    }

    public static void showInfoStatus(JLabel statusLabel, String message) {
        statusLabel.setOpaque(false);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        statusLabel.setForeground(PRIMARY);
        statusLabel.setText("Ayuda: " + message);
    }

    public static void styleActionButtons(JButton... buttons) {
        for (JButton btn : buttons) {
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setFocusPainted(false);
            btn.setOpaque(false);
            btn.setContentAreaFilled(false);
            btn.setBorderPainted(false);
            btn.setRolloverEnabled(true);
            btn.setMargin(new java.awt.Insets(4, 12, 4, 12));
            if (btn.getIcon() == null) {
                String iconKind = inferActionIconKind(btn.getText());
                if (iconKind != null) {
                    Color iconColor = btn.getForeground() != null ? btn.getForeground() : TEXT;
                    btn.setIcon(createActionIcon(iconKind, iconColor));
                    btn.setIconTextGap(7);
                }
            }
            btn.setUI(new BasicButtonUI() {
                @Override
                public void paint(Graphics g, JComponent c) {
                    AbstractButton b = (AbstractButton) c;
                    ButtonModel m = b.getModel();
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Color base = b.getBackground();
                    if (base == null || base instanceof javax.swing.plaf.UIResource) {
                        base = darkMode ? DARK_READONLY : new Color(241, 245, 249);
                    }
                    Color fill;
                    if (!b.isEnabled()) {
                        fill = darkMode ? new Color(51, 65, 85) : new Color(226, 232, 240);
                    } else if (m.isPressed()) {
                        fill = adjustBrightness(base, 0.86f);
                    } else if (m.isRollover()) {
                        fill = adjustBrightness(base, isLightColor(base) ? 0.94f : 1.12f);
                    } else {
                        fill = base;
                    }
                    g2.setColor(fill);
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
                    if (isLightColor(base) || !b.isEnabled()) {
                        g2.setColor(darkMode ? new Color(71, 85, 105) : new Color(203, 213, 225));
                        g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                    }
                    g2.dispose();
                    super.paint(g, c);
                }

                @Override
                protected void paintText(Graphics g, AbstractButton b, Rectangle textRect, String text) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(b.getFont());
                    if (!b.isEnabled()) {
                        g2.setColor(darkMode ? new Color(100, 116, 139) : new Color(148, 163, 184));
                    } else {
                        g2.setColor(b.getForeground());
                    }
                    java.awt.FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(text, textRect.x, textRect.y + fm.getAscent());
                    g2.dispose();
                }
            });
        }
    }

    private static boolean isLightColor(Color c) {
        if (c == null) {
            return true;
        }
        int lum = (c.getRed() * 299 + c.getGreen() * 587 + c.getBlue() * 114) / 1000;
        return lum > 175;
    }

    private static Color adjustBrightness(Color c, float factor) {
        int r = Math.max(0, Math.min(255, Math.round(c.getRed() * factor)));
        int g = Math.max(0, Math.min(255, Math.round(c.getGreen() * factor)));
        int b = Math.max(0, Math.min(255, Math.round(c.getBlue() * factor)));
        return new Color(r, g, b, c.getAlpha());
    }

    private static String inferActionIconKind(String label) {
        if (label == null || label.isBlank()) {
            return null;
        }
        String t = label.toLowerCase(java.util.Locale.ROOT);
        if (t.contains("cotiz") || t.contains("proforma") || t.contains("convertir")) {
            return "quote";
        }
        if (t.contains("vista previa")) {
            return "preview";
        }
        if (t.contains("comprobante") || t.contains("pdf") || t.contains("exportar") || t.contains("descargar")) {
            return "pdf";
        }
        if (t.contains("imprimir")) {
            return "print";
        }
        if (t.contains("calendario")) {
            return "calendar";
        }
        if (t.contains("eliminar") || t.contains("borrar") || t.contains("quitar")) {
            return "delete";
        }
        if (t.contains("buscar")) {
            return "search";
        }
        if (t.contains("limpiar")) {
            return "clear";
        }
        if (t.contains("cerrar") || t.contains("volver") || t.contains("cancelar") || t.contains("salir")) {
            return "close";
        }
        if (t.contains("reporte")) {
            return "reports";
        }
        if (t.contains("abono") || t.contains("pago") || t.contains("cobrar") || t.contains("movimiento")) {
            return "money";
        }
        if (t.contains("actualizar") || t.contains("refrescar") || t.contains("editar")) {
            return "refresh";
        }
        if (t.contains("guardar") || t.contains("confirmar") || t.contains("aceptar")) {
            return "save";
        }
        if (t.contains("ingresar") || t.contains("iniciar")) {
            return "login";
        }
        if (t.contains("nuevo") || t.contains("nueva") || t.contains("crear") || t.contains("registrar") || t.contains("agregar") || t.startsWith("+")) {
            return "add";
        }
        if (t.contains("modo oscuro")) {
            return "moon";
        }
        if (t.contains("modo claro")) {
            return "sun";
        }
        if (t.contains("ver ")) {
            return "preview";
        }
        return null;
    }

    public static Icon createActionIcon(String kind, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color drawColor = c != null && !c.isEnabled() ? new Color(165, 175, 185) : color;
                g2.setColor(drawColor);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (kind) {
                    case "add" -> {
                        g2.drawLine(x + 7, y + 2, x + 7, y + 12);
                        g2.drawLine(x + 2, y + 7, x + 12, y + 7);
                    }
                    case "save" -> {
                        g2.drawRoundRect(x + 2, y + 2, 10, 10, 2, 2);
                        g2.drawRect(x + 4, y + 2, 5, 4);
                        g2.drawLine(x + 4, y + 9, x + 10, y + 9);
                    }
                    case "delete" -> {
                        g2.drawLine(x + 2, y + 4, x + 12, y + 4);
                        g2.drawLine(x + 5, y + 2, x + 9, y + 2);
                        g2.drawRoundRect(x + 3, y + 4, 8, 8, 1, 1);
                        g2.drawLine(x + 6, y + 6, x + 6, y + 10);
                        g2.drawLine(x + 8, y + 6, x + 8, y + 10);
                    }
                    case "search" -> {
                        g2.drawOval(x + 2, y + 2, 7, 7);
                        g2.drawLine(x + 8, y + 8, x + 12, y + 12);
                    }
                    case "clear" -> {
                        g2.drawLine(x + 3, y + 11, x + 11, y + 3);
                        g2.drawLine(x + 2, y + 7, x + 7, y + 12);
                        g2.drawLine(x + 7, y + 12, x + 12, y + 12);
                    }
                    case "preview" -> {
                        g2.drawArc(x + 1, y + 3, 12, 8, 0, 180);
                        g2.drawArc(x + 1, y + 3, 12, 8, 180, 180);
                        g2.drawOval(x + 5, y + 5, 4, 4);
                    }
                    case "preview-off" -> {
                        g2.drawArc(x + 1, y + 3, 12, 8, 0, 180);
                        g2.drawArc(x + 1, y + 3, 12, 8, 180, 180);
                        g2.drawOval(x + 5, y + 5, 4, 4);
                        g2.drawLine(x + 2, y + 12, x + 12, y + 2);
                    }
                    case "pdf" -> {
                        g2.drawRoundRect(x + 2, y + 1, 9, 12, 2, 2);
                        g2.drawLine(x + 4, y + 5, x + 9, y + 5);
                        g2.drawLine(x + 4, y + 8, x + 9, y + 8);
                        g2.drawLine(x + 4, y + 10, x + 7, y + 10);
                    }
                    case "print" -> {
                        g2.drawRect(x + 4, y + 1, 6, 4);
                        g2.drawRoundRect(x + 1, y + 5, 12, 5, 2, 2);
                        g2.drawRect(x + 4, y + 8, 6, 5);
                    }
                    case "calendar" -> {
                        g2.drawRoundRect(x + 2, y + 3, 10, 9, 2, 2);
                        g2.drawLine(x + 2, y + 6, x + 12, y + 6);
                        g2.drawLine(x + 5, y + 1, x + 5, y + 4);
                        g2.drawLine(x + 9, y + 1, x + 9, y + 4);
                    }
                    case "refresh" -> {
                        g2.drawArc(x + 2, y + 2, 10, 10, 35, 290);
                        g2.drawLine(x + 10, y + 2, x + 12, y + 5);
                        g2.drawLine(x + 9, y + 5, x + 12, y + 5);
                    }
                    case "reports" -> {
                        g2.drawLine(x + 1, y + 12, x + 13, y + 12);
                        g2.drawRect(x + 2, y + 8, 2, 4);
                        g2.drawRect(x + 6, y + 5, 2, 7);
                        g2.drawRect(x + 10, y + 2, 2, 10);
                    }
                    case "money" -> {
                        g2.drawOval(x + 2, y + 2, 10, 10);
                        g2.drawLine(x + 7, y + 4, x + 7, y + 10);
                        g2.drawLine(x + 5, y + 5, x + 9, y + 5);
                        g2.drawLine(x + 5, y + 9, x + 9, y + 9);
                    }
                    case "login" -> {
                        g2.drawRoundRect(x + 6, y + 2, 6, 10, 2, 2);
                        g2.drawLine(x + 1, y + 7, x + 9, y + 7);
                        g2.drawLine(x + 7, y + 4, x + 9, y + 7);
                        g2.drawLine(x + 7, y + 10, x + 9, y + 7);
                    }
                    case "close" -> {
                        g2.drawLine(x + 3, y + 3, x + 11, y + 11);
                        g2.drawLine(x + 11, y + 3, x + 3, y + 11);
                    }
                    case "moon" -> {
                        g2.drawArc(x + 2, y + 2, 10, 10, 60, 235);
                        g2.drawArc(x + 5, y + 3, 7, 8, 95, 170);
                    }
                    case "quote" -> {
                        g2.drawRoundRect(x + 2, y + 1, 10, 12, 2, 2);
                        g2.drawRect(x + 4, y + 3, 6, 3);
                        g2.drawLine(x + 4, y + 8, x + 5, y + 8);
                        g2.drawLine(x + 7, y + 8, x + 8, y + 8);
                        g2.drawLine(x + 4, y + 10, x + 5, y + 10);
                        g2.drawLine(x + 7, y + 10, x + 10, y + 10);
                    }
                    case "sun" -> {
                        g2.drawOval(x + 4, y + 4, 6, 6);
                        g2.drawLine(x + 7, y + 1, x + 7, y + 2);
                        g2.drawLine(x + 7, y + 12, x + 7, y + 13);
                        g2.drawLine(x + 1, y + 7, x + 2, y + 7);
                        g2.drawLine(x + 12, y + 7, x + 13, y + 7);
                    }
                    default -> g2.drawOval(x + 4, y + 4, 6, 6);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 14;
            }

            @Override
            public int getIconHeight() {
                return 14;
            }
        };
    }

    public static void enableEscapeToClose(JFrame frame) {
        JRootPane root = frame.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "flowdesk.close");
        root.getActionMap().put("flowdesk.close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
            }
        });
    }

    public static void enableEscapeToClose(JDialog dialog) {
        JRootPane root = dialog.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "flowdesk.close");
        root.getActionMap().put("flowdesk.close", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
    }

    public static boolean confirmAndExit(Component parent) {
        if (confirmAction(
                parent,
                "Salir de FlowDesk",
                "¿Está seguro de que desea salir completamente del sistema?",
                "Salir del sistema")) {
            for (Window window : Window.getWindows()) {
                if (window != null && window.isDisplayable()) {
                    window.dispose();
                }
            }
            System.exit(0);
            return true;
        }
        return false;
    }

    public static void installExitConfirmation(JFrame frame) {
        if (frame == null) {
            return;
        }
        frame.setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                confirmAndExit(frame);
            }
        });
    }

    public static boolean confirmDelete(Component parent, String recordDescription) {
        return FrmAlertDialog.showConfirm(
                parent,
                "Confirmar eliminación",
                "¿Está seguro de eliminar " + recordDescription + "?\nEsta acción no se puede deshacer.",
                FrmAlertDialog.TYPE_WARNING,
                "Sí, eliminar");
    }

    public static void bindTableDeleteKey(JTable table, JButton deleteButton) {
        if (table == null || deleteButton == null) {
            return;
        }
        table.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "flowdesk.table.delete");
        table.getActionMap().put("flowdesk.table.delete", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (deleteButton.isEnabled()) {
                    deleteButton.doClick();
                }
            }
        });
    }

    public static Icon createHamburgerIcon(Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color drawColor = c != null && !c.isEnabled() ? new Color(165, 175, 185) : color;
                g2.setColor(drawColor);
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
                Color drawColor = c != null && !c.isEnabled() ? new Color(165, 175, 185) : color;
                g2.setColor(drawColor);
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

    public static void styleTopNavButton(JButton button, String iconKind, boolean selected, boolean danger) {
        styleTopNavButton(button, iconKind, selected, danger, false);
    }

    public static void styleTopNavButton(JButton button, String iconKind, boolean selected, boolean danger, boolean dropdown) {
        button.putClientProperty(NAV_SELECTED_KEY, selected);
        button.putClientProperty(NAV_DANGER_KEY, danger);
        button.putClientProperty(NAV_DROPDOWN_KEY, dropdown);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(6);
        button.setBorder(BorderFactory.createEmptyBorder(6, 11, 6, dropdown ? 24 : 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        applyTopNavColors(button, iconKind);
        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                ButtonModel m = b.getModel();
                boolean isSel = Boolean.TRUE.equals(b.getClientProperty(NAV_SELECTED_KEY));
                boolean isDanger = Boolean.TRUE.equals(b.getClientProperty(NAV_DANGER_KEY));
                boolean isDrop = Boolean.TRUE.equals(b.getClientProperty(NAV_DROPDOWN_KEY));
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!b.isEnabled()) {
                    super.paint(g, c);
                    return;
                }
                if (isSel) {
                    g2.setColor(new Color(27, 163, 220, 215));
                    g2.fillRoundRect(0, 2, c.getWidth(), c.getHeight() - 4, 12, 12);
                } else if (m.isPressed()) {
                    g2.setColor(isDanger ? new Color(198, 40, 40, 210) : new Color(255, 255, 255, 48));
                    g2.fillRoundRect(0, 2, c.getWidth(), c.getHeight() - 4, 12, 12);
                } else if (m.isRollover()) {
                    g2.setColor(isDanger ? new Color(198, 40, 40, 170) : new Color(255, 255, 255, 30));
                    g2.fillRoundRect(0, 2, c.getWidth(), c.getHeight() - 4, 12, 12);
                }
                g2.dispose();
                super.paint(g, c);
                if (isDrop) {
                    Graphics2D gArrow = (Graphics2D) g.create();
                    gArrow.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    gArrow.setColor(b.getForeground());
                    gArrow.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int ax = c.getWidth() - 14;
                    int ay = c.getHeight() / 2 - 2;
                    gArrow.drawLine(ax, ay, ax + 4, ay + 4);
                    gArrow.drawLine(ax + 4, ay + 4, ax + 8, ay);
                    gArrow.dispose();
                }
            }
        });
    }

    public static void setTopNavSelected(JButton button, String iconKind, boolean selected) {
        button.putClientProperty(NAV_SELECTED_KEY, selected);
        applyTopNavColors(button, iconKind);
        button.repaint();
    }

    private static void applyTopNavColors(JButton button, String iconKind) {
        boolean isSel = Boolean.TRUE.equals(button.getClientProperty(NAV_SELECTED_KEY));
        boolean isDanger = Boolean.TRUE.equals(button.getClientProperty(NAV_DANGER_KEY));
        Color fg = !button.isEnabled()
                ? new Color(148, 175, 198)
                : (isDanger
                        ? new Color(255, 205, 205)
                        : (isSel ? Color.WHITE : new Color(224, 238, 248)));
        button.setForeground(fg);
        button.setFont(new Font("Segoe UI", isSel || isDanger ? Font.BOLD : Font.PLAIN, 12));
        button.setIcon(createNavIcon(iconKind, fg));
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
                if (!b.isEnabled()) {
                    super.paint(g, c);
                    return;
                }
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
                Color drawColor = c != null && !c.isEnabled() ? new Color(165, 175, 185) : color;
                g2.setColor(drawColor);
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
                    case "back" -> {
                        g2.drawLine(x + 15, y + 9, x + 3, y + 9);
                        g2.drawLine(x + 8, y + 4, x + 3, y + 9);
                        g2.drawLine(x + 8, y + 14, x + 3, y + 9);
                    }
                    case "forward" -> {
                        g2.drawLine(x + 3, y + 9, x + 15, y + 9);
                        g2.drawLine(x + 10, y + 4, x + 15, y + 9);
                        g2.drawLine(x + 10, y + 14, x + 15, y + 9);
                    }
                    case "quote" -> {
                        g2.drawRoundRect(x + 3, y + 1, 12, 16, 2, 2);
                        g2.drawRect(x + 5, y + 3, 8, 4);
                        g2.drawLine(x + 5, y + 10, x + 7, y + 10);
                        g2.drawLine(x + 9, y + 10, x + 11, y + 10);
                        g2.drawLine(x + 5, y + 13, x + 7, y + 13);
                        g2.drawLine(x + 9, y + 13, x + 13, y + 13);
                    }
                    case "config" -> {
                        g2.drawOval(x + 6, y + 6, 5, 5);
                        g2.drawOval(x + 3, y + 3, 11, 11);
                        g2.drawLine(x + 8, y + 1, x + 8, y + 3);
                        g2.drawLine(x + 8, y + 14, x + 8, y + 16);
                        g2.drawLine(x + 1, y + 8, x + 3, y + 8);
                        g2.drawLine(x + 14, y + 8, x + 16, y + 8);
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
