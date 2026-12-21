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
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.prefs.Preferences;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButton;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.text.JTextComponent;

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
    private static final String LIGHT_BORDER_KEY = "flowdesk.theme.lightBorder";
    private static final String STATUS_KIND_KEY = "flowdesk.status.kind";
    private static final String ACTION_ICON_KIND_KEY = "flowdesk.action.iconKind";
    private static final String COMBO_THEME_RENDERER_KEY = "flowdesk.combo.themeRenderer";
    private static final String PASSWORD_TOGGLE_BTN_KEY = "flowdesk.password.toggleBtn";
    private static final String PREF_DARK_MODE = "flowdesk.darkMode";
    private static final String PREF_LAST_SAVE_DIR = "flowdesk.lastSaveDirectory";
    private static final Color DARK_BG = new Color(15, 23, 42);
    private static final Color DARK_SURFACE = new Color(30, 41, 59);
    private static final Color DARK_INPUT = new Color(15, 23, 42);
    private static final Color DARK_READONLY = new Color(51, 65, 85);
    private static final Color DARK_BORDER = new Color(71, 85, 105);
    private static final Color DARK_TEXT = new Color(241, 245, 249);
    private static final Color DARK_MUTED = new Color(182, 194, 210);
    private static final Color DARK_ACCENT = new Color(125, 211, 252);
    private static final Color DARK_SUCCESS = new Color(134, 239, 172);
    private static final Color DARK_SUCCESS_BG = new Color(20, 52, 42);
    private static final Color DARK_DANGER = new Color(252, 165, 165);
    private static final Color DARK_DANGER_BG = new Color(68, 25, 34);
    private static final Color DARK_WARNING = new Color(253, 224, 71);
    private static final Color DARK_WARNING_BG = new Color(66, 47, 16);
    private static final Color DARK_MAGENTA = new Color(244, 114, 182);
    private static final Color DARK_CYAN = new Color(56, 189, 248);
    private static boolean darkMode = readBooleanPref(PREF_DARK_MODE, false);

    private static boolean readBooleanPref(String key, boolean defaultValue) {
        try {
            return Preferences.userNodeForPackage(UiHelper.class).getBoolean(key, defaultValue);
        } catch (RuntimeException | LinkageError ignored) {
            return defaultValue;
        }
    }

    private static String readStringPref(String key, String defaultValue) {
        try {
            return Preferences.userNodeForPackage(UiHelper.class).get(key, defaultValue);
        } catch (RuntimeException | LinkageError ignored) {
            return defaultValue;
        }
    }

    private static void writeStringPref(String key, String value) {
        try {
            Preferences.userNodeForPackage(UiHelper.class).put(key, value);
        } catch (RuntimeException | LinkageError ignored) {
        }
    }

    public static Color themeTextColor() {
        return darkMode ? DARK_TEXT : TEXT;
    }

    public static Color themePlaceholderColor() {
        return darkMode ? DARK_MUTED : PLACEHOLDER;
    }

    public static Color themeReadOnlyBg() {
        return darkMode ? DARK_READONLY : READONLY_BG;
    }

    public static Color themeReadOnlyFg() {
        return darkMode ? DARK_ACCENT : PRIMARY_DARK;
    }

    public static Color themeInputBg() {
        return darkMode ? DARK_INPUT : Color.WHITE;
    }

    public static Color themeAccentColor() {
        return darkMode ? DARK_ACCENT : PRIMARY;
    }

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

    public static Path resolveLastSaveDirectory() {
        String saved = readStringPref(PREF_LAST_SAVE_DIR, "");
        if (!saved.isBlank()) {
            try {
                Path dir = Path.of(saved);
                if (Files.isDirectory(dir)) {
                    return dir;
                }
            } catch (RuntimeException ignored) {
            }
        }
        return resolveDownloadsDirectory();
    }

    /**
     * Muestra un diálogo para que el usuario elija la carpeta y el nombre del archivo.
     * Devuelve la ruta elegida o {@code null} si el usuario cancela.
     */
    public static Path chooseSaveFile(
            Component parent,
            String suggestedFileName,
            String extension,
            String filterDescription) {
        String cleanExt = extension.startsWith(".") ? extension : "." + extension;
        String baseName = (suggestedFileName == null || suggestedFileName.isBlank())
                ? "reporte_flowdesk" + cleanExt
                : suggestedFileName.trim();
        if (!baseName.toLowerCase(Locale.ROOT).endsWith(cleanExt.toLowerCase(Locale.ROOT))) {
            baseName += cleanExt;
        }
        Path initialDir = resolveLastSaveDirectory();
        JFileChooser chooser = new JFileChooser(initialDir.toFile());
        chooser.setDialogTitle("Guardar " + filterDescription);
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        String extNoDot = cleanExt.substring(1);
        chooser.setFileFilter(new FileNameExtensionFilter(filterDescription + " (*" + cleanExt + ")", extNoDot));
        chooser.setSelectedFile(new File(initialDir.toFile(), baseName));
        while (true) {
            int result = chooser.showSaveDialog(parent);
            if (result != JFileChooser.APPROVE_OPTION) {
                return null;
            }
            File selected = chooser.getSelectedFile();
            if (selected == null) {
                return null;
            }
            Path target = selected.toPath();
            String fileName = target.getFileName().toString();
            if (!fileName.toLowerCase(Locale.ROOT).endsWith(cleanExt.toLowerCase(Locale.ROOT))) {
                target = target.resolveSibling(fileName + cleanExt);
            }
            if (Files.exists(target)) {
                boolean overwrite = confirmAction(
                        parent,
                        "Reemplazar archivo existente",
                        "El archivo ya existe:\n" + target.toAbsolutePath() + "\n\n¿Desea reemplazarlo?",
                        "Reemplazar");
                if (!overwrite) {
                    continue;
                }
            }
            Path parentDir = target.toAbsolutePath().getParent();
            if (parentDir != null) {
                writeStringPref(PREF_LAST_SAVE_DIR, parentDir.toString());
            }
            return target;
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
        applyGlobalUiDefaults(enabled);
        for (Window w : Window.getWindows()) {
            if (w != null && w.isDisplayable()) {
                applyTheme(w);
            }
        }
    }

    private static void applyGlobalUiDefaults(boolean dark) {
        UIManager.put("ToolTip.background", dark ? DARK_SURFACE : new Color(255, 255, 235));
        UIManager.put("ToolTip.foreground", dark ? DARK_TEXT : TEXT);
        UIManager.put("ComboBox.background", dark ? DARK_INPUT : Color.WHITE);
        UIManager.put("ComboBox.foreground", dark ? DARK_TEXT : TEXT);
        UIManager.put("ComboBox.selectionBackground", dark ? TableStyle.SELECTED_BLUE_DARK : TableStyle.SELECTED_BLUE);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("List.background", dark ? DARK_INPUT : Color.WHITE);
        UIManager.put("List.foreground", dark ? DARK_TEXT : TEXT);
        UIManager.put("List.selectionBackground", dark ? TableStyle.SELECTED_BLUE_DARK : TableStyle.SELECTED_BLUE);
        UIManager.put("List.selectionForeground", Color.WHITE);
    }

    public static void applyTheme(Window window) {
        if (window == null) {
            return;
        }
        applyGlobalUiDefaults(darkMode);
        applyThemeRecursive(window, darkMode);
        window.repaint();
    }

    public static void applyTheme(Component component) {
        if (component == null) {
            return;
        }
        applyGlobalUiDefaults(darkMode);
        applyThemeRecursive(component, darkMode);
        component.repaint();
    }

    private static void captureLightProperties(JComponent jc) {
        if (jc.getClientProperty(LIGHT_BG_KEY) == null && jc.getBackground() != null) {
            jc.putClientProperty(LIGHT_BG_KEY, jc.getBackground());
        }
        if (jc.getClientProperty(LIGHT_FG_KEY) == null && jc.getForeground() != null) {
            jc.putClientProperty(LIGHT_FG_KEY, jc.getForeground());
        }
        if (jc.getClientProperty(LIGHT_BORDER_KEY) == null && jc.getBorder() != null) {
            jc.putClientProperty(LIGHT_BORDER_KEY, jc.getBorder());
        }
    }

    private static void applyThemeRecursive(Component comp, boolean dark) {
        if (comp instanceof JComponent jc) {
            captureLightProperties(jc);
            Color origBg = (Color) jc.getClientProperty(LIGHT_BG_KEY);
            Color origFg = (Color) jc.getClientProperty(LIGHT_FG_KEY);
            Border origBorder = (Border) jc.getClientProperty(LIGHT_BORDER_KEY);

            if (comp instanceof JEditorPane) {
                // Keep white-paper HTML preview readable regardless of app theme.
                jc.setBackground(Color.WHITE);
                jc.setForeground(TEXT);
            } else if (comp instanceof JPanel) {
                if (origBg != null && !isBrandSurface(origBg)) {
                    if (isWhiteLike(origBg)) {
                        jc.setBackground(dark ? DARK_SURFACE : origBg);
                    } else if (isLightSurface(origBg)) {
                        jc.setBackground(dark ? DARK_BG : origBg);
                    }
                }
                if (origBorder != null && hasAdaptableBorder(origBorder)) {
                    jc.setBorder(dark ? adaptBorder(origBorder, true) : origBorder);
                }
            } else if (comp instanceof JViewport) {
                jc.setBackground(dark ? DARK_SURFACE : Color.WHITE);
            } else if (comp instanceof JScrollPane) {
                jc.setBackground(dark ? DARK_SURFACE : (origBg != null ? origBg : Color.WHITE));
                if (origBorder != null && hasAdaptableBorder(origBorder)) {
                    jc.setBorder(dark ? adaptBorder(origBorder, true) : origBorder);
                }
            } else if (comp instanceof JTextComponent tc) {
                boolean readOnly = !tc.isEditable();
                boolean placeholder = tc instanceof JTextField tf && isShowingPlaceholder(tf);
                if (dark) {
                    tc.setBackground(readOnly ? DARK_READONLY : DARK_INPUT);
                    tc.setForeground(placeholder ? DARK_MUTED : (readOnly ? DARK_ACCENT : DARK_TEXT));
                    tc.setCaretColor(DARK_ACCENT);
                } else {
                    tc.setBackground(readOnly ? READONLY_BG : Color.WHITE);
                    tc.setForeground(placeholder ? PLACEHOLDER : (readOnly ? PRIMARY_DARK : TEXT));
                    tc.setCaretColor(TEXT);
                }
                if (origBorder != null && hasAdaptableBorder(origBorder)) {
                    jc.setBorder(dark ? adaptBorder(origBorder, true) : origBorder);
                }
                if (tc instanceof JPasswordField pf && pf.getClientProperty(PASSWORD_TOGGLE_BTN_KEY) instanceof JButton eyeBtn) {
                    boolean hidden = pf.getEchoChar() != (char) 0;
                    Color eyeColor = hidden ? (dark ? DARK_ACCENT : PRIMARY) : (dark ? DARK_CYAN : CYAN);
                    eyeBtn.setIcon(createActionIcon(hidden ? "preview" : "preview-off", eyeColor));
                }
            } else if (comp instanceof JComboBox<?> combo) {
                combo.setBackground(dark ? DARK_INPUT : Color.WHITE);
                combo.setForeground(dark ? DARK_TEXT : TEXT);
                installThemedComboRenderer(combo);
            } else if (comp instanceof JList<?> list) {
                list.setBackground(dark ? DARK_INPUT : Color.WHITE);
                list.setForeground(dark ? DARK_TEXT : TEXT);
                list.setSelectionBackground(dark ? TableStyle.SELECTED_BLUE_DARK : TableStyle.SELECTED_BLUE);
                list.setSelectionForeground(Color.WHITE);
            } else if (comp instanceof JSpinner spinner) {
                spinner.setBackground(dark ? DARK_INPUT : Color.WHITE);
                spinner.setForeground(dark ? DARK_TEXT : TEXT);
            } else if (comp instanceof JTabbedPane tabs) {
                tabs.setBackground(dark ? DARK_SURFACE : Color.WHITE);
                tabs.setForeground(dark ? DARK_TEXT : TEXT);
            } else if (comp instanceof JTable table) {
                if (dark) {
                    table.setBackground(DARK_BG);
                    table.setForeground(DARK_TEXT);
                    table.setGridColor(DARK_READONLY);
                    table.setSelectionBackground(TableStyle.SELECTED_BLUE_DARK);
                    table.setSelectionForeground(Color.WHITE);
                } else {
                    table.setBackground(new Color(241, 245, 249));
                    table.setForeground(TEXT);
                    table.setGridColor(new Color(224, 232, 240));
                    table.setSelectionBackground(TableStyle.SELECTED_BLUE);
                    table.setSelectionForeground(Color.WHITE);
                }
                if (table.getTableHeader() != null) {
                    table.getTableHeader().repaint();
                }
                table.repaint();
            } else if (comp instanceof JCheckBox || comp instanceof JRadioButton) {
                jc.setOpaque(false);
                if (!isOnDarkBrandSurface(comp)) {
                    Color baseFg = origFg != null ? origFg : TEXT;
                    jc.setForeground(resolveForegroundForSurface(baseFg, dark));
                }
            } else if (comp instanceof JLabel label) {
                Object statusKind = label.getClientProperty(STATUS_KIND_KEY);
                if (statusKind instanceof String kind) {
                    applyStatusLabelTheme(label, kind, dark);
                } else if (origFg != null && !isOnDarkBrandSurface(label)) {
                    label.setForeground(resolveForegroundForSurface(origFg, dark));
                }
            } else if (comp instanceof JButton btn) {
                if (btn.getClientProperty(NAV_SELECTED_KEY) == null) {
                    if (origBg != null && (isLightSurface(origBg) || isWhiteLike(origBg))) {
                        boolean successButton = SUCCESS.equals(origFg);
                        btn.setBackground(dark ? (successButton ? DARK_SUCCESS_BG : DARK_READONLY) : origBg);
                        Color baseFg = origFg != null ? origFg : TEXT;
                        btn.setForeground(resolveForegroundForSurface(baseFg, dark));
                    }
                    if (btn.getClientProperty(ACTION_ICON_KIND_KEY) instanceof String iconKind) {
                        Color iconColor = btn.getForeground() != null ? btn.getForeground() : themeTextColor();
                        btn.setIcon(createActionIcon(iconKind, iconColor));
                    }
                }
            } else if (comp instanceof JMenuBar menuBar) {
                menuBar.setOpaque(true);
                menuBar.setBackground(dark ? DARK_SURFACE : new Color(248, 250, 252));
                menuBar.setBorder(BorderFactory.createMatteBorder(
                        0, 0, 1, 0, dark ? DARK_READONLY : new Color(213, 223, 232)));
            } else if (comp instanceof JMenu menu) {
                menu.setBackground(dark ? DARK_SURFACE : new Color(248, 250, 252));
                menu.setForeground(dark ? DARK_TEXT : TEXT);
                applyThemeRecursive(menu.getPopupMenu(), dark);
            } else if (comp instanceof JPopupMenu popup) {
                popup.setBackground(dark ? DARK_SURFACE : Color.WHITE);
                popup.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(dark ? DARK_READONLY : new Color(213, 223, 232), 1),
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
                sep.setForeground(dark ? DARK_READONLY : new Color(226, 232, 240));
                sep.setBackground(dark ? DARK_SURFACE : Color.WHITE);
            }
        }
        if (comp instanceof Container container) {
            for (Component child : container.getComponents()) {
                applyThemeRecursive(child, dark);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void installThemedComboRenderer(JComboBox<?> combo) {
        if (Boolean.TRUE.equals(combo.getClientProperty(COMBO_THEME_RENDERER_KEY))) {
            return;
        }
        ListCellRenderer<Object> delegate = (ListCellRenderer<Object>) combo.getRenderer();
        ListCellRenderer<Object> themedRenderer = (list, value, index, isSelected, cellHasFocus) -> {
            boolean dark = darkMode;
            Component c = delegate != null
                    ? delegate.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus)
                    : new DefaultListCellRenderer().getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (isSelected) {
                c.setBackground(dark ? TableStyle.SELECTED_BLUE_DARK : TableStyle.SELECTED_BLUE);
                c.setForeground(Color.WHITE);
            } else {
                c.setBackground(dark ? DARK_INPUT : Color.WHITE);
                c.setForeground(dark ? DARK_TEXT : TEXT);
            }
            if (c instanceof JComponent jc) {
                jc.setOpaque(true);
            }
            return c;
        };
        ((JComboBox<Object>) combo).setRenderer(themedRenderer);
        combo.putClientProperty(COMBO_THEME_RENDERER_KEY, Boolean.TRUE);
    }

    private static Color resolveForegroundForSurface(Color origFg, boolean dark) {
        if (origFg == null) {
            return dark ? DARK_TEXT : TEXT;
        }
        if (!dark) {
            return origFg;
        }
        if (origFg.equals(PRIMARY) || origFg.equals(PRIMARY_DARK) || isBrandNavyInk(origFg)) {
            return DARK_ACCENT;
        }
        if (origFg.equals(SUCCESS)) {
            return DARK_SUCCESS;
        }
        if (origFg.equals(DANGER)) {
            return DARK_DANGER;
        }
        if (origFg.equals(WARNING)) {
            return DARK_WARNING;
        }
        if (origFg.equals(MAGENTA)) {
            return DARK_MAGENTA;
        }
        if (origFg.equals(CYAN)) {
            return DARK_CYAN;
        }
        if (isMutedInk(origFg)) {
            return DARK_MUTED;
        }
        if (isDarkInk(origFg) || luminance(origFg) < 120) {
            return DARK_TEXT;
        }
        if (luminance(origFg) < 175) {
            return DARK_MUTED;
        }
        return origFg;
    }

    private static boolean hasAdaptableBorder(Border border) {
        if (border instanceof TitledBorder) {
            return true;
        }
        if (border instanceof LineBorder) {
            return true;
        }
        if (border instanceof CompoundBorder cb) {
            return hasAdaptableBorder(cb.getOutsideBorder()) || hasAdaptableBorder(cb.getInsideBorder());
        }
        return false;
    }

    private static Border adaptBorder(Border border, boolean dark) {
        if (border instanceof CompoundBorder cb) {
            return BorderFactory.createCompoundBorder(
                    adaptBorder(cb.getOutsideBorder(), dark),
                    adaptBorder(cb.getInsideBorder(), dark));
        }
        if (border instanceof TitledBorder tb) {
            Border inner = tb.getBorder() != null ? adaptBorder(tb.getBorder(), dark) : BorderFactory.createLineBorder(dark ? DARK_BORDER : new Color(203, 213, 225), 1);
            Color titleColor = resolveForegroundForSurface(tb.getTitleColor(), dark);
            return BorderFactory.createTitledBorder(
                    inner,
                    tb.getTitle(),
                    tb.getTitleJustification(),
                    tb.getTitlePosition(),
                    tb.getTitleFont(),
                    titleColor);
        }
        if (border instanceof LineBorder lb) {
            if (!dark) {
                return lb;
            }
            Color line = lb.getLineColor();
            Color adapted = DARK_BORDER;
            if (line != null) {
                if (line.equals(SUCCESS)) {
                    adapted = DARK_SUCCESS;
                } else if (line.equals(DANGER)) {
                    adapted = DARK_DANGER;
                } else if (line.equals(WARNING_BORDER) || line.equals(WARNING)) {
                    adapted = DARK_WARNING;
                }
            }
            return BorderFactory.createLineBorder(adapted, lb.getThickness(), lb.getRoundedCorners());
        }
        return border;
    }

    private static int luminance(Color c) {
        return (c.getRed() * 299 + c.getGreen() * 587 + c.getBlue() * 114) / 1000;
    }

    private static boolean isWhiteLike(Color c) {
        return c.getRed() >= 248 && c.getGreen() >= 248 && c.getBlue() >= 248;
    }

    private static boolean isLightSurface(Color c) {
        return !isWhiteLike(c) && luminance(c) >= 205;
    }

    private static boolean isBrandSurface(Color c) {
        return isBrandDark(c)
                || c.equals(CYAN)
                || c.equals(MAGENTA)
                || c.equals(YELLOW)
                || (c.getRed() <= 45 && c.getGreen() <= 45 && c.getBlue() <= 45);
    }

    private static boolean isBrandDark(Color c) {
        return c.getRed() < 40 && c.getGreen() < 95 && c.getBlue() > 80 && c.getBlue() < 150;
    }

    private static boolean isBrandNavyInk(Color c) {
        return c.getBlue() > c.getRed() + 30 && luminance(c) < 105;
    }

    private static boolean isOnDarkBrandSurface(Component comp) {
        Container cur = comp.getParent();
        int depth = 0;
        while (cur != null && depth < 4) {
            if (cur instanceof JComponent jc && jc.isOpaque()) {
                Color lightBg = (Color) jc.getClientProperty(LIGHT_BG_KEY);
                Color bg = lightBg != null ? lightBg : jc.getBackground();
                if (bg != null) {
                    if (isBrandSurface(bg)) {
                        return true;
                    }
                    if (isWhiteLike(bg) || isLightSurface(bg)) {
                        return false;
                    }
                }
            }
            cur = cur.getParent();
            depth++;
        }
        return false;
    }

    private static boolean isDarkInk(Color c) {
        return c.getRed() < 80 && c.getGreen() < 85 && c.getBlue() < 95;
    }

    private static boolean isMutedInk(Color c) {
        return c.getRed() >= 70 && c.getRed() <= 135 && c.getGreen() >= 85 && c.getGreen() <= 145 && c.getBlue() >= 100 && c.getBlue() <= 160;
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
        btnTogglePassword.setIcon(createActionIcon("preview", darkMode ? DARK_ACCENT : PRIMARY));
        btnTogglePassword.setToolTipText("Mostrar contraseña");
        btnTogglePassword.addActionListener(e -> {
            boolean hidden = field.getEchoChar() != (char) 0;
            field.setEchoChar(hidden ? (char) 0 : PASSWORD_DOT);
            Color iconColor = hidden
                    ? (darkMode ? DARK_CYAN : CYAN)
                    : (darkMode ? DARK_ACCENT : PRIMARY);
            btnTogglePassword.setIcon(createActionIcon(hidden ? "preview-off" : "preview", iconColor));
            btnTogglePassword.setToolTipText(hidden ? "Ocultar contraseña" : "Mostrar contraseña");
        });
        field.putClientProperty(PASSWORD_TOGGLE_BTN_KEY, btnTogglePassword);
        field.add(btnTogglePassword, BorderLayout.EAST);
    }

    public static void makeReadOnlyId(JTextField field) {
        field.setEditable(false);
        field.setFocusable(false);
        field.setBackground(themeReadOnlyBg());
        field.setForeground(themeReadOnlyFg());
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
                    field.setForeground(field.isEditable() ? themeTextColor() : themeReadOnlyFg());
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
            field.setForeground(field.isEditable() ? themeTextColor() : themeReadOnlyFg());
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
            field.setForeground(themePlaceholderColor());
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

    private static void applyStatusLabelTheme(JLabel statusLabel, String kind, boolean dark) {
        switch (kind) {
            case "success" -> {
                statusLabel.setOpaque(true);
                statusLabel.setBackground(dark ? DARK_SUCCESS_BG : SUCCESS_BG);
                statusLabel.setForeground(dark ? DARK_SUCCESS : SUCCESS);
                statusLabel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(dark ? DARK_SUCCESS : SUCCESS, 1),
                        BorderFactory.createEmptyBorder(4, 10, 4, 10)));
            }
            case "error" -> {
                statusLabel.setOpaque(true);
                statusLabel.setBackground(dark ? DARK_DANGER_BG : DANGER_BG);
                statusLabel.setForeground(dark ? DARK_DANGER : DANGER);
                statusLabel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(dark ? DARK_DANGER : DANGER, 1),
                        BorderFactory.createEmptyBorder(4, 10, 4, 10)));
            }
            case "warning" -> {
                statusLabel.setOpaque(true);
                statusLabel.setBackground(dark ? DARK_WARNING_BG : WARNING_BG);
                statusLabel.setForeground(dark ? DARK_WARNING : WARNING);
                statusLabel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(dark ? DARK_WARNING : WARNING_BORDER, 1),
                        BorderFactory.createEmptyBorder(4, 10, 4, 10)));
            }
            default -> {
                statusLabel.setOpaque(false);
                statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
                statusLabel.setForeground(dark ? DARK_ACCENT : PRIMARY);
            }
        }
    }

    public static void showSuccess(JLabel statusLabel, String message) {
        statusLabel.putClientProperty(STATUS_KIND_KEY, "success");
        applyStatusLabelTheme(statusLabel, "success", darkMode);
        statusLabel.setText("Listo: " + message);
    }

    public static void showError(Component parent, JLabel statusLabel, String message) {
        statusLabel.putClientProperty(STATUS_KIND_KEY, "error");
        applyStatusLabelTheme(statusLabel, "error", darkMode);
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
        statusLabel.putClientProperty(STATUS_KIND_KEY, "warning");
        applyStatusLabelTheme(statusLabel, "warning", darkMode);
        statusLabel.setText("Advertencia: " + message);
    }

    public static void showInfoStatus(JLabel statusLabel, String message) {
        statusLabel.putClientProperty(STATUS_KIND_KEY, "info");
        applyStatusLabelTheme(statusLabel, "info", darkMode);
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
                    btn.putClientProperty(ACTION_ICON_KIND_KEY, iconKind);
                    Color iconColor = btn.getForeground() != null ? btn.getForeground() : themeTextColor();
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
