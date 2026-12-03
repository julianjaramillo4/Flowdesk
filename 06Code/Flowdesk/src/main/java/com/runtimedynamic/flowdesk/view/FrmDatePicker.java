package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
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

    private final JComboBox<String> cmbMonth = new JComboBox<>(MONTHS);
    private final JSpinner spnYear = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 1920, 2100, 1));
    private final JPanel daysPanel = new JPanel(new GridLayout(0, 7, 4, 4));
    private String selectedDate;

    public FrmDatePicker(Dialog owner, String initialDate) {
        super(owner, "Seleccionar Fecha - FlowDesk", true);
        setSize(370, 320);
        setLocationRelativeTo(owner);
        setResizable(false);

        LocalDate base = LocalDate.now();
        if (initialDate != null && initialDate.matches("\d{4}-\d{2}-\d{2}")) {
            try {
                base = LocalDate.parse(initialDate);
            } catch (Exception ignored) {
            }
        }

        cmbMonth.setSelectedIndex(base.getMonthValue() - 1);
        spnYear.setValue(base.getYear());
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spnYear, "#");
        spnYear.setEditor(editor);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        top.setBackground(UiHelper.PRIMARY);
        JLabel lblMonth = new JLabel("Mes:");
        lblMonth.setForeground(Color.WHITE);
        lblMonth.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel lblYear = new JLabel("Año:");
        lblYear.setForeground(Color.WHITE);
        lblYear.setFont(new Font("Segoe UI", Font.BOLD, 12));
        top.add(lblMonth);
        top.add(cmbMonth);
        top.add(lblYear);
        top.add(spnYear);

        daysPanel.setBackground(Color.WHITE);
        daysPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        bottom.setBackground(new Color(246, 248, 250));
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 226, 232)));

        JButton btnToday = new JButton("Hoy");
        btnToday.setBackground(UiHelper.CYAN);
        btnToday.setForeground(Color.WHITE);
        btnToday.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnToday.setPreferredSize(new Dimension(90, 30));

        JButton btnCancel = new JButton("Cancelar");
        btnCancel.setBackground(Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(90, 30));

        UiHelper.styleActionButtons(btnToday, btnCancel);
        bottom.add(btnToday);
        bottom.add(btnCancel);

        root.add(top, BorderLayout.NORTH);
        root.add(daysPanel, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        cmbMonth.addActionListener(e -> buildCalendar());
        spnYear.addChangeListener(e -> buildCalendar());
        btnToday.addActionListener(e -> {
            selectedDate = LocalDate.now().toString();
            dispose();
        });
        btnCancel.addActionListener(e -> dispose());

        buildCalendar();
    }

    private void buildCalendar() {
        daysPanel.removeAll();
        String[] headers = {"Lu", "Ma", "Mi", "Ju", "Vi", "Sá", "Do"};
        for (String h : headers) {
            JLabel lbl = new JLabel(h, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(UiHelper.PRIMARY);
            daysPanel.add(lbl);
        }

        int year = (Integer) spnYear.getValue();
        int month = cmbMonth.getSelectedIndex() + 1;
        YearMonth ym = YearMonth.of(year, month);
        int firstDayOfWeek = ym.atDay(1).getDayOfWeek().getValue();
        for (int i = 1; i < firstDayOfWeek; i++) {
            daysPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= ym.lengthOfMonth(); day++) {
            final LocalDate date = LocalDate.of(year, month, day);
            JButton btnDay = new JButton(String.valueOf(day));
            btnDay.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            btnDay.setBackground(date.equals(LocalDate.now()) ? new Color(225, 245, 254) : Color.WHITE);
            btnDay.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 235)));
            btnDay.addActionListener(e -> {
                selectedDate = date.toString();
                dispose();
            });
            daysPanel.add(btnDay);
        }

        daysPanel.revalidate();
        daysPanel.repaint();
    }

    public static String pickDate(Dialog owner, String initialDate) {
        FrmDatePicker picker = new FrmDatePicker(owner, initialDate);
        picker.setVisible(true);
        return picker.selectedDate;
    }
}
