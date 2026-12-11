package com.runtimedynamic.flowdesk.usecases;

import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Valida la visibilidad y contraste del modo oscuro y el retorno limpio al modo claro.
 */
public class ThemeContrastTest {

    private final boolean initialDarkState = UiHelper.isDarkMode();

    @AfterEach
    void restoreThemePreference() {
        UiHelper.setDarkMode(initialDarkState);
    }

    @Test
    @DisplayName("Modo oscuro y modo claro mantienen contraste legible (>= 4.5:1) en todos los componentes")
    void darkAndLightThemesPreserveReadableContrast() {
        UiHelper.setDarkMode(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(244, 246, 249));

        JPanel pnlHeader = new JPanel();
        pnlHeader.setBackground(UiHelper.PRIMARY);
        JLabel lblHeaderTitle = new JLabel("FlowDesk");
        lblHeaderTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblHeaderTitle);

        JPanel pnlCard = new JPanel();
        pnlCard.setBackground(Color.WHITE);
        pnlCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                        "1. Datos de la Orden",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13),
                        UiHelper.PRIMARY),
                BorderFactory.createEmptyBorder(4, 10, 6, 10)));

        JLabel lblPrimary = new JLabel("Título sección");
        lblPrimary.setForeground(UiHelper.PRIMARY);
        JLabel lblSuccess = new JLabel("Ingresos");
        lblSuccess.setForeground(UiHelper.SUCCESS);
        JLabel lblDanger = new JLabel("Egresos");
        lblDanger.setForeground(UiHelper.DANGER);
        JLabel lblMagenta = new JLabel("$1,250.00");
        lblMagenta.setForeground(UiHelper.MAGENTA);
        JLabel lblMuted = new JLabel("Subtítulo descriptivo");
        lblMuted.setForeground(new Color(91, 107, 122));
        JLabel lblStatus = new JLabel();
        UiHelper.showInfoStatus(lblStatus, "Listo para trabajar");

        JTextField txtEditable = new JTextField();
        UiHelper.setPlaceholder(txtEditable, "Buscar cliente...", "Filtro");
        JTextField txtReadOnly = new JTextField("WO-100");
        UiHelper.makeReadOnlyId(txtReadOnly);
        JTextArea txtNotes = new JTextArea("Observación de orden");
        JCheckBox chkIva = new JCheckBox("Incluir IVA 15%");
        JRadioButton radCash = new JRadioButton("Efectivo");
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Pendiente", "En proceso", "Entregado"});
        JList<String> lstSuggest = new JList<>(new String[]{"Cliente Demo"});

        JButton btnSecondaryPay = new JButton("Abonar");
        btnSecondaryPay.setBackground(new Color(230, 245, 232));
        btnSecondaryPay.setForeground(UiHelper.SUCCESS);

        JTable table = new JTable(new DefaultTableModel(new Object[][]{{"WO-1", "Demo"}}, new String[]{"ID", "Cliente"}));
        TableStyle.apply(table);
        JScrollPane scroll = new JScrollPane(table);

        pnlCard.add(lblPrimary);
        pnlCard.add(lblSuccess);
        pnlCard.add(lblDanger);
        pnlCard.add(lblMagenta);
        pnlCard.add(lblMuted);
        pnlCard.add(lblStatus);
        pnlCard.add(txtEditable);
        pnlCard.add(txtReadOnly);
        pnlCard.add(txtNotes);
        pnlCard.add(chkIva);
        pnlCard.add(radCash);
        pnlCard.add(cmbStatus);
        pnlCard.add(lstSuggest);
        pnlCard.add(btnSecondaryPay);
        pnlCard.add(scroll);

        root.add(pnlHeader, BorderLayout.NORTH);
        root.add(pnlCard, BorderLayout.CENTER);

        // 1. Activar modo oscuro
        UiHelper.setDarkMode(true);
        UiHelper.applyTheme(root);

        assertEquals(Color.WHITE, lblHeaderTitle.getForeground(), "El header de marca debe conservar texto blanco");
        assertContrastAtLeast(4.5, lblPrimary.getForeground(), pnlCard.getBackground(), "lblPrimary en oscuro");
        assertContrastAtLeast(4.5, lblSuccess.getForeground(), pnlCard.getBackground(), "lblSuccess en oscuro");
        assertContrastAtLeast(4.5, lblDanger.getForeground(), pnlCard.getBackground(), "lblDanger en oscuro");
        assertContrastAtLeast(4.5, lblMagenta.getForeground(), pnlCard.getBackground(), "lblMagenta en oscuro");
        assertContrastAtLeast(4.5, lblMuted.getForeground(), pnlCard.getBackground(), "lblMuted en oscuro");
        assertContrastAtLeast(4.5, lblStatus.getForeground(), pnlCard.getBackground(), "lblStatus info en oscuro");

        assertContrastAtLeast(4.5, txtEditable.getForeground(), txtEditable.getBackground(), "placeholder input en oscuro");
        UiHelper.setFieldValue(txtEditable, "Cliente Real");
        assertContrastAtLeast(7.0, txtEditable.getForeground(), txtEditable.getBackground(), "texto editable en oscuro");
        assertContrastAtLeast(4.5, txtReadOnly.getForeground(), txtReadOnly.getBackground(), "campo solo lectura en oscuro");
        assertContrastAtLeast(7.0, txtNotes.getForeground(), txtNotes.getBackground(), "JTextArea en oscuro");
        assertContrastAtLeast(7.0, chkIva.getForeground(), pnlCard.getBackground(), "JCheckBox en oscuro");
        assertContrastAtLeast(7.0, radCash.getForeground(), pnlCard.getBackground(), "JRadioButton en oscuro");
        assertContrastAtLeast(7.0, cmbStatus.getForeground(), cmbStatus.getBackground(), "JComboBox en oscuro");
        assertContrastAtLeast(7.0, lstSuggest.getForeground(), lstSuggest.getBackground(), "JList en oscuro");
        assertContrastAtLeast(4.5, btnSecondaryPay.getForeground(), btnSecondaryPay.getBackground(), "botón secundario en oscuro");
        assertContrastAtLeast(7.0, table.getForeground(), table.getBackground(), "JTable en oscuro");

        TitledBorder darkTb = (TitledBorder) ((CompoundBorder) pnlCard.getBorder()).getOutsideBorder();
        assertContrastAtLeast(4.5, darkTb.getTitleColor(), pnlCard.getBackground(), "TitledBorder en oscuro");

        // Cambiar estado visible en modo oscuro y validar barra de éxito/error
        UiHelper.showSuccess(lblStatus, "Guardado correctamente");
        assertContrastAtLeast(4.5, lblStatus.getForeground(), lblStatus.getBackground(), "lblStatus éxito en oscuro");

        // 2. Desactivar modo oscuro y confirmar restauración exacta y legible
        UiHelper.setDarkMode(false);
        UiHelper.applyTheme(root);

        assertEquals(Color.WHITE, pnlCard.getBackground());
        assertEquals(UiHelper.PRIMARY, lblPrimary.getForeground());
        assertEquals(UiHelper.SUCCESS, lblSuccess.getForeground());
        assertEquals(UiHelper.DANGER, lblDanger.getForeground());
        assertContrastAtLeast(7.0, chkIva.getForeground(), pnlCard.getBackground(), "JCheckBox al volver a claro");
        assertContrastAtLeast(7.0, radCash.getForeground(), pnlCard.getBackground(), "JRadioButton al volver a claro");
        assertContrastAtLeast(7.0, cmbStatus.getForeground(), cmbStatus.getBackground(), "JComboBox al volver a claro");
        assertContrastAtLeast(7.0, lstSuggest.getForeground(), lstSuggest.getBackground(), "JList al volver a claro");
        assertContrastAtLeast(7.0, table.getForeground(), table.getBackground(), "JTable al volver a claro");
        assertEquals(UiHelper.TEXT, txtNotes.getForeground());
        assertEquals(Color.WHITE, txtNotes.getBackground());
        assertEquals(UiHelper.TEXT, txtEditable.getForeground());
        assertEquals(Color.WHITE, txtEditable.getBackground());
        assertEquals(UiHelper.SUCCESS, btnSecondaryPay.getForeground());
        assertEquals(new Color(230, 245, 232), btnSecondaryPay.getBackground());
        assertContrastAtLeast(4.5, lblStatus.getForeground(), lblStatus.getBackground(), "lblStatus éxito al volver a claro");
        TitledBorder lightTb = (TitledBorder) ((CompoundBorder) pnlCard.getBorder()).getOutsideBorder();
        assertEquals(UiHelper.PRIMARY, lightTb.getTitleColor());
    }

    private static void assertContrastAtLeast(double minRatio, Color fg, Color bg, String label) {
        double ratio = contrastRatio(fg, bg);
        assertTrue(ratio >= minRatio,
                () -> String.format("%s tiene contraste insuficiente: %.2f (esperado >= %.2f) fg=%s bg=%s",
                        label, ratio, minRatio, fg, bg));
    }

    private static double contrastRatio(Color a, Color b) {
        double l1 = relativeLuminance(a);
        double l2 = relativeLuminance(b);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double relativeLuminance(Color c) {
        double r = linearize(c.getRed() / 255.0);
        double g = linearize(c.getGreen() / 255.0);
        double b = linearize(c.getBlue() / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double channel) {
        return channel <= 0.03928 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }
}
