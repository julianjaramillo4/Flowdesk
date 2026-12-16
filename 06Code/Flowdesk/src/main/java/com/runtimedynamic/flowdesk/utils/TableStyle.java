package com.runtimedynamic.flowdesk.utils;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.beans.PropertyChangeListener;
import java.math.BigDecimal;
import java.text.Collator;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.event.RowSorterEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public class TableStyle {

    public static final Color PRIMARY = new Color(11, 74, 111);
    public static final Color PRIMARY_DARK = new Color(7, 52, 80);
    public static final Color SELECTED_BLUE = new Color(15, 98, 186);
    public static final Color SELECTED_BLUE_DARK = new Color(20, 118, 198);
    public static final Color CYAN_ACCENT = new Color(27, 163, 220);
    public static final Color MAGENTA_ACCENT = new Color(200, 30, 120);

    private static final String HOVER_ROW_KEY = "flowdesk.table.hoverRow";
    private static final String SORT_LISTENER_KEY = "flowdesk.table.sortListener";

    private static final String[] DATE_PATTERNS = {
        "dd/MM/yyyy HH:mm:ss", "dd/MM/yyyy HH:mm", "dd/MM/yyyy",
        "d/M/yyyy HH:mm:ss", "d/M/yyyy HH:mm", "d/M/yyyy",
        "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd",
        "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm", "yyyy/MM/dd"
    };

    public static void apply(JTable table) {
        table.setRowHeight(44);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        table.putClientProperty(HOVER_ROW_KEY, -1);
        installSorting(table);

        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                Object prevRow = table.getClientProperty(HOVER_ROW_KEY);
                if (prevRow == null || ((Integer) prevRow) != row) {
                    table.putClientProperty(HOVER_ROW_KEY, row);
                    table.repaint();
                }
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                table.putClientProperty(HOVER_ROW_KEY, -1);
                table.repaint();
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setToolTipText("Haga clic en un título de columna para ordenar");
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                boolean dark = UiHelper.isDarkMode();
                label.setBackground(dark ? new Color(22, 33, 52) : new Color(241, 245, 249));
                label.setForeground(dark ? new Color(186, 204, 224) : new Color(71, 85, 105));
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
                label.setOpaque(true);
                String colTitle = value == null ? "" : value.toString();
                StringBuilder headerText = new StringBuilder(colTitle.toUpperCase(Locale.ROOT));
                RowSorter<?> sorter = tbl.getRowSorter();
                if (sorter != null && tbl.getColumnModel() != null) {
                    int modelColumn = tbl.convertColumnIndexToModel(column);
                    List<? extends RowSorter.SortKey> sortKeys = sorter.getSortKeys();
                    for (RowSorter.SortKey key : sortKeys) {
                        if (key.getColumn() == modelColumn && key.getSortOrder() != SortOrder.UNSORTED) {
                            headerText.append(key.getSortOrder() == SortOrder.ASCENDING ? "  ▲" : "  ▼");
                            break;
                        }
                    }
                }
                label.setText(headerText.toString());
                if (isMoneyHeader(colTitle) || "Cant.".equalsIgnoreCase(colTitle)) {
                    label.setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (isBadgeHeader(colTitle)) {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                }
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, dark ? new Color(39, 56, 82) : new Color(203, 213, 225)),
                        BorderFactory.createEmptyBorder(0, 14, 0, 14)));
                return label;
            }
        });

        table.setDefaultRenderer(Object.class, new ModernCellRenderer());
    }

    /**
     * Activa el ordenamiento por clic en los encabezados de columna y lo vuelve
     * a instalar cada vez que la tabla cambia de modelo de datos.
     */
    private static void installSorting(JTable table) {
        if (table == null) {
            return;
        }
        configureRowSorter(table);
        if (table.getClientProperty(SORT_LISTENER_KEY) == null) {
            PropertyChangeListener listener = evt -> {
                if ("model".equals(evt.getPropertyName())) {
                    configureRowSorter(table);
                }
            };
            table.putClientProperty(SORT_LISTENER_KEY, listener);
            table.addPropertyChangeListener("model", listener);
        }
    }

    private static void configureRowSorter(JTable table) {
        TableModel model = table.getModel();
        if (model == null) {
            table.setRowSorter(null);
            return;
        }
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(model) {
            @Override
            public void toggleSortOrder(int column) {
                List<SortKey> keys = new ArrayList<>(getSortKeys());
                SortOrder nextOrder = SortOrder.ASCENDING;
                if (keys.size() == 1
                        && keys.get(0).getColumn() == column
                        && keys.get(0).getSortOrder() == SortOrder.ASCENDING) {
                    nextOrder = SortOrder.DESCENDING;
                }
                setSortKeys(Collections.singletonList(new SortKey(column, nextOrder)));
            }
        };
        Comparator<Object> valueComparator = TableStyle::compareCellValues;
        for (int col = 0; col < model.getColumnCount(); col++) {
            sorter.setComparator(col, valueComparator);
        }
        sorter.addRowSorterListener((RowSorterEvent evt) -> {
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                header.repaint();
            }
        });
        table.setRowSorter(sorter);
    }

    public static int compareCellValues(Object a, Object b) {
        String sa = a == null ? "" : a.toString().trim();
        String sb = b == null ? "" : b.toString().trim();
        boolean emptyA = sa.isEmpty();
        boolean emptyB = sb.isEmpty();
        if (emptyA && emptyB) {
            return 0;
        }
        if (emptyA) {
            return 1;
        }
        if (emptyB) {
            return -1;
        }

        BigDecimal na = parseNumber(sa);
        BigDecimal nb = parseNumber(sb);
        if (na != null && nb != null) {
            return na.compareTo(nb);
        }

        Long da = parseDate(sa);
        Long db = parseDate(sb);
        if (da != null && db != null) {
            return da.compareTo(db);
        }

        Collator collator = Collator.getInstance(new Locale("es", "EC"));
        collator.setStrength(Collator.PRIMARY);
        int result = collator.compare(sa, sb);
        if (result != 0) {
            return result;
        }
        return sa.compareToIgnoreCase(sb);
    }

    private static BigDecimal parseNumber(String text) {
        String cleaned = text.replace("$", "")
                .replace(" ", "")
                .replace("\u00A0", "")
                .replace(",", "")
                .replace("+", "")
                .replace("−", "-");
        if (cleaned.isEmpty() || "-".equals(cleaned)) {
            return null;
        }
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static Long parseDate(String text) {
        for (String pattern : DATE_PATTERNS) {
            SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.ROOT);
            format.setLenient(false);
            ParsePosition pos = new ParsePosition(0);
            Date date = format.parse(text, pos);
            if (date != null && pos.getIndex() == text.length()) {
                return date.getTime();
            }
        }
        return null;
    }

    public static boolean isActionHeader(String title) {
        if (title == null) {
            return false;
        }
        String t = title.toLowerCase(Locale.ROOT);
        return t.contains("acci");
    }

    private static boolean isBadgeHeader(String title) {
        if (title == null) {
            return false;
        }
        String t = title.toLowerCase(Locale.ROOT);
        return t.contains("estado") || t.equals("tipo") || t.equals("rol");
    }

    private static boolean isMoneyHeader(String title) {
        if (title == null) {
            return false;
        }
        String t = title.toLowerCase(Locale.ROOT);
        return t.contains("total") || t.contains("saldo") || t.contains("monto")
                || t.contains("precio") || t.contains("p. unit") || t.contains("pagado")
                || t.contains("subtotal");
    }

    private static class ModernCellRenderer extends DefaultTableCellRenderer {

        private Color canvasBg;
        private Color cardBg;
        private Color cardBorder;
        private Color pillBg;
        private Color pillFg;
        private Color dotColor;
        private boolean idChip;
        private boolean selectedState;
        private boolean hoveredRowState;
        private boolean firstCol;
        private boolean lastCol;
        private boolean darkState;

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            darkState = UiHelper.isDarkMode();
            selectedState = isSelected;
            firstCol = (column == 0);
            lastCol = (column == table.getColumnCount() - 1);
            pillBg = null;
            pillFg = null;
            dotColor = null;
            idChip = false;

            int hoveredRow = table.getClientProperty(HOVER_ROW_KEY) instanceof Integer idx ? idx : -1;
            hoveredRowState = !isSelected && hoveredRow == row;

            canvasBg = darkState ? new Color(15, 23, 42) : new Color(241, 245, 249);
            if (isSelected) {
                cardBg = darkState ? SELECTED_BLUE_DARK : SELECTED_BLUE;
                cardBorder = darkState ? new Color(56, 189, 248) : new Color(11, 74, 150);
            } else if (hoveredRowState) {
                cardBg = darkState ? new Color(36, 52, 77) : new Color(239, 246, 255);
                cardBorder = darkState ? new Color(56, 189, 248) : new Color(147, 197, 253);
            } else {
                cardBg = darkState ? new Color(30, 41, 59) : Color.WHITE;
                cardBorder = darkState ? new Color(46, 62, 86) : new Color(226, 232, 240);
            }

            setOpaque(false);
            setForeground(isSelected ? Color.WHITE : (darkState ? new Color(241, 245, 249) : new Color(30, 41, 59)));
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setBorder(BorderFactory.createEmptyBorder(0, firstCol ? 18 : 12, 0, lastCol ? 18 : 12));

            String text = value == null ? "" : value.toString().trim();
            String colName = table.getColumnName(column);
            setHorizontalAlignment(SwingConstants.LEFT);

            if (firstCol && !text.isEmpty()) {
                idChip = true;
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setForeground(isSelected ? Color.WHITE : (darkState ? new Color(125, 211, 252) : PRIMARY));
            } else if (applyBadgeStyle(text, darkState, isSelected)) {
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("Segoe UI", Font.BOLD, 11));
                setForeground(pillFg);
                setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 12));
            } else if (text.startsWith("$") || text.startsWith("+$") || text.startsWith("-$") || isMoneyHeader(colName)) {
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                if (!isSelected) {
                    if (colName != null && colName.toLowerCase(Locale.ROOT).contains("saldo")) {
                        boolean zero = "$0.00".equals(text);
                        setForeground(zero
                                ? (darkState ? new Color(134, 239, 172) : new Color(22, 128, 61))
                                : (darkState ? new Color(252, 165, 165) : new Color(200, 38, 38)));
                    } else if (text.startsWith("-$")) {
                        setForeground(darkState ? new Color(252, 165, 165) : new Color(200, 38, 38));
                    } else if (text.startsWith("+$")) {
                        setForeground(darkState ? new Color(134, 239, 172) : new Color(22, 128, 61));
                    } else {
                        setForeground(darkState ? new Color(248, 250, 252) : new Color(15, 23, 42));
                    }
                }
            } else if ("Cant.".equalsIgnoreCase(colName)) {
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
            }
            return this;
        }

        private boolean applyBadgeStyle(String text, boolean dark, boolean selected) {
            return switch (text) {
                case "Pendiente" -> {
                    dotColor = selected ? new Color(253, 224, 71) : new Color(217, 119, 6);
                    pillBg = selected ? new Color(255, 255, 255, 42) : (dark ? new Color(120, 53, 15, 170) : new Color(254, 243, 199));
                    pillFg = selected ? Color.WHITE : (dark ? new Color(253, 230, 138) : new Color(146, 64, 14));
                    yield true;
                }
                case "Aprobado" -> {
                    dotColor = selected ? new Color(125, 211, 252) : new Color(2, 132, 199);
                    pillBg = selected ? new Color(255, 255, 255, 42) : (dark ? new Color(12, 74, 110, 180) : new Color(224, 242, 254));
                    pillFg = selected ? Color.WHITE : (dark ? new Color(125, 211, 252) : new Color(7, 89, 133));
                    yield true;
                }
                case "En proceso" -> {
                    dotColor = selected ? new Color(147, 197, 253) : new Color(37, 99, 235);
                    pillBg = selected ? new Color(255, 255, 255, 42) : (dark ? new Color(30, 58, 138, 180) : new Color(219, 234, 254));
                    pillFg = selected ? Color.WHITE : (dark ? new Color(147, 197, 253) : new Color(30, 64, 175));
                    yield true;
                }
                case "Finalizado" -> {
                    dotColor = selected ? new Color(216, 180, 254) : new Color(124, 58, 237);
                    pillBg = selected ? new Color(255, 255, 255, 42) : (dark ? new Color(76, 29, 149, 180) : new Color(237, 233, 254));
                    pillFg = selected ? Color.WHITE : (dark ? new Color(196, 181, 253) : new Color(91, 33, 182));
                    yield true;
                }
                case "Entregado", "Ingreso", "Encriptada", "Activo" -> {
                    dotColor = selected ? new Color(134, 239, 172) : new Color(22, 163, 74);
                    pillBg = selected ? new Color(255, 255, 255, 42) : (dark ? new Color(20, 83, 45, 180) : new Color(220, 252, 231));
                    pillFg = selected ? Color.WHITE : (dark ? new Color(134, 239, 172) : new Color(22, 101, 52));
                    yield true;
                }
                case "Egreso", "Inactivo" -> {
                    dotColor = selected ? new Color(252, 165, 165) : new Color(220, 38, 38);
                    pillBg = selected ? new Color(255, 255, 255, 42) : (dark ? new Color(127, 29, 29, 180) : new Color(254, 226, 226));
                    pillFg = selected ? Color.WHITE : (dark ? new Color(252, 165, 165) : new Color(153, 27, 27));
                    yield true;
                }
                case "Producto", "Servicio", "Administrador", "Supervisor", "Cajero", "Empleado" -> {
                    dotColor = selected ? Color.WHITE : CYAN_ACCENT;
                    pillBg = selected ? new Color(255, 255, 255, 42) : (dark ? new Color(30, 58, 86) : new Color(232, 244, 252));
                    pillFg = selected ? Color.WHITE : (dark ? new Color(186, 230, 253) : PRIMARY);
                    yield true;
                }
                default -> false;
            };
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int gapY = 3;
            int cardH = h - (gapY * 2);
            int marginX = 6;
            int arc = 12;

            g2.setColor(canvasBg);
            g2.fillRect(0, 0, w, h);

            int xStart = firstCol ? marginX : 0;
            int xEnd = lastCol ? (w - marginX) : w;
            int drawW = Math.max(1, xEnd - xStart);

            g2.setColor(cardBg);
            if (firstCol && lastCol) {
                g2.fillRoundRect(xStart, gapY, drawW, cardH, arc, arc);
            } else if (firstCol) {
                g2.fillRoundRect(xStart, gapY, drawW + arc, cardH, arc, arc);
            } else if (lastCol) {
                g2.fillRoundRect(-arc, gapY, xEnd + arc, cardH, arc, arc);
            } else {
                g2.fillRect(0, gapY, w, cardH);
            }

            g2.setColor(cardBorder);
            g2.setStroke(new BasicStroke(selectedState || hoveredRowState ? 1.25f : 1.0f));
            g2.drawLine(firstCol ? xStart + arc / 2 : 0, gapY, lastCol ? xEnd - arc / 2 : w, gapY);
            g2.drawLine(firstCol ? xStart + arc / 2 : 0, gapY + cardH - 1, lastCol ? xEnd - arc / 2 : w, gapY + cardH - 1);
            if (firstCol) {
                g2.drawArc(xStart, gapY, arc, arc, 90, 90);
                g2.drawArc(xStart, gapY + cardH - arc - 1, arc, arc, 180, 90);
                g2.drawLine(xStart, gapY + arc / 2, xStart, gapY + cardH - arc / 2);
            }
            if (lastCol) {
                g2.drawArc(xEnd - arc - 1, gapY, arc, arc, 0, 90);
                g2.drawArc(xEnd - arc - 1, gapY + cardH - arc - 1, arc, arc, 270, 90);
                g2.drawLine(xEnd - 1, gapY + arc / 2, xEnd - 1, gapY + cardH - arc / 2);
            }

            if (idChip && !selectedState) {
                FontMetrics fm = g2.getFontMetrics(getFont());
                int textW = fm.stringWidth(getText());
                int chipW = Math.min(drawW - 14, textW + 16);
                int chipH = 24;
                int chipX = xStart + 7;
                int chipY = (h - chipH) / 2;
                g2.setColor(darkState ? new Color(18, 43, 68) : new Color(235, 244, 251));
                g2.fillRoundRect(chipX, chipY, Math.max(36, chipW), chipH, 10, 10);
            }

            if (pillBg != null) {
                FontMetrics fm = g2.getFontMetrics(getFont());
                int textW = fm.stringWidth(getText());
                int pillW = Math.min(w - 14, Math.max(76, textW + 30));
                int pillH = 24;
                int pillX = (w - pillW) / 2;
                int pillY = (h - pillH) / 2;
                g2.setColor(pillBg);
                g2.fillRoundRect(pillX, pillY, pillW, pillH, 12, 12);
                if (dotColor != null) {
                    g2.setColor(dotColor);
                    g2.fillOval(pillX + 9, pillY + (pillH - 7) / 2, 7, 7);
                }
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
