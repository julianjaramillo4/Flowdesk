package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

public class FrmDatePicker extends JDialog {

    private static final String[] MONTHS = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };
    private static final String[] DAYS = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};

    private final JComboBox<String> cmbMonth = new JComboBox<>(MONTHS);
    private final JSpinner spnYear = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 1920, 2100, 1));
    private final JPanel daysPanel = new JPanel(new GridLayout(7, 7, 4, 4));
    private String selectedDate;

    public FrmDatePicker(Frame parent, String initialDate) {
        super(parent, "Seleccionar Fecha - PrintFlow", true);
        setSize(360, 340);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());

        LocalDate base = parseOrToday(initialDate);
        cmbMonth.setSelectedIndex(base.getMonthValue() - 1);
        spnYear.setValue(base.getYear());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        top.setBackground(UiHelper.PRIMARY);
        JLabel lblM = new JLabel("Mes:");
        lblM.setForeground(Color.WHITE);
        lblM.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel lblY = new JLabel("Año:");
        lblY.setForeground(Color.WHITE);
        lblY.setFont(new Font("Segoe UI", Font.BOLD, 12));
        top.add(lblM);
        top.add(cmbMonth);
        top.add(lblY);
        top.add(spnYear);

        daysPanel.setBackground(Color.WHITE);
        daysPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        bottom.setBackground(UiHelper.BG_LIGHT);
        JButton btnToday = UiHelper.createButton("Hoy", UiHelper.CYAN, Color.WHITE);
        JButton btnCancel = UiHelper.createButton("Cancelar", Color.WHITE, UiHelper.TEXT);
        bottom.add(btnToday);
        bottom.add(btnCancel);

        add(top, BorderLayout.NORTH);
        add(daysPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        cmbMonth.addActionListener(e -> rebuildCalendar());
        spnYear.addChangeListener(e -> rebuildCalendar());
        btnToday.addActionListener(e -> {
            selectedDate = LocalDate.now().toString();
            dispose();
        });
        btnCancel.addActionListener(e -> dispose());

        rebuildCalendar();
    }

    private void rebuildCalendar() {
        daysPanel.removeAll();
        for (String day : DAYS) {
            JLabel lbl = new JLabel(day, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(UiHelper.PRIMARY);
            daysPanel.add(lbl);
        }
        int year = (Integer) spnYear.getValue();
        int month = cmbMonth.getSelectedIndex() + 1;
        YearMonth ym = YearMonth.of(year, month);
        int startOffset = ym.atDay(1).getDayOfWeek().getValue() - 1;
        for (int i = 0; i < startOffset; i++) {
            daysPanel.add(new JLabel(""));
        }
        for (int d = 1; d <= ym.lengthOfMonth(); d++) {
            final int day = d;
            JButton btn = new JButton(String.valueOf(d));
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btn.setBackground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.addActionListener(e -> {
                selectedDate = LocalDate.of(year, month, day).toString();
                dispose();
            });
            daysPanel.add(btn);
        }
        while (daysPanel.getComponentCount() < 49) {
            daysPanel.add(new JLabel(""));
        }
        daysPanel.revalidate();
        daysPanel.repaint();
    }

    private LocalDate parseOrToday(String value) {
        try {
            if (value != null && value.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return LocalDate.parse(value);
            }
        } catch (Exception ignored) {
        }
        return LocalDate.now();
    }

    public static String pickDate(Frame parent, String initialDate) {
        FrmDatePicker dialog = new FrmDatePicker(parent, initialDate);
        dialog.setVisible(true);
        return dialog.selectedDate;
    }
}
