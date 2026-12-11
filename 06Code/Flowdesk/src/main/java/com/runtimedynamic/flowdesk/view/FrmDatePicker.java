package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class FrmDatePicker extends javax.swing.JDialog {

    private String selectedDate;

    public FrmDatePicker(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        configureCalendar(LocalDate.now());
        UiHelper.setWindowIcon(this);
    }

    private FrmDatePicker(Component parent, LocalDate initialDate) {
        super(SwingUtilities.getWindowAncestor(parent), "Seleccionar Fecha - FlowDesk", ModalityType.APPLICATION_MODAL);
        initComponents();
        configureCalendar(initialDate);
        UiHelper.setWindowIcon(this);
        setLocationRelativeTo(parent);
    }

    private void configureCalendar(LocalDate initialDate) {
        spnYear.setModel(new SpinnerNumberModel(initialDate.getYear(), 1920, 2040, 1));
        spnYear.setEditor(new JSpinner.NumberEditor(spnYear, "#"));
        cmbMonth.setSelectedIndex(initialDate.getMonthValue() - 1);
        pnlDays.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        renderCalendar();
    }

    private void renderCalendar() {
        if (spnYear.getValue() == null) {
            return;
        }
        pnlDays.removeAll();
        String[] headers = {"Lu", "Ma", "Mi", "Ju", "Vi", "Sa", "Do"};
        for (String header : headers) {
            JLabel label = new JLabel(header, SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setForeground(UiHelper.PRIMARY);
            pnlDays.add(label);
        }
        int year = (Integer) spnYear.getValue();
        int month = cmbMonth.getSelectedIndex() + 1;
        YearMonth yearMonth = YearMonth.of(year, month);
        int startDay = yearMonth.atDay(1).getDayOfWeek().getValue();
        for (int i = 1; i < startDay; i++) {
            pnlDays.add(new JLabel(""));
        }
        for (int day = 1; day <= yearMonth.lengthOfMonth(); day++) {
            int chosenDay = day;
            JButton btnDay = new JButton(String.valueOf(day));
            btnDay.setBackground(Color.WHITE);
            btnDay.setForeground(UiHelper.TEXT);
            btnDay.setFocusPainted(false);
            UiHelper.styleActionButtons(btnDay);
            btnDay.setMargin(new java.awt.Insets(2, 4, 2, 4));
            btnDay.addActionListener(e -> {
                selectedDate = LocalDate.of(year, month, chosenDay).toString();
                dispose();
            });
            pnlDays.add(btnDay);
        }
        UiHelper.applyTheme(pnlDays);
        pnlDays.revalidate();
        pnlDays.repaint();
    }

    public static String pickDate(Component parent, String currentText) {
        LocalDate initialDate = LocalDate.now();
        if (currentText != null && currentText.matches("\\d{4}-\\d{2}-\\d{2}")) {
            try {
                initialDate = LocalDate.parse(currentText);
            } catch (Exception ignored) {
            }
        }
        FrmDatePicker dialog = new FrmDatePicker(parent, initialDate);
        dialog.setVisible(true);
        return dialog.selectedDate;
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {//GEN-BEGIN:initComponents

        pnlHeader = new javax.swing.JPanel();
        lblMonth = new javax.swing.JLabel();
        cmbMonth = new javax.swing.JComboBox<>();
        lblYear = new javax.swing.JLabel();
        spnYear = new javax.swing.JSpinner();
        pnlDays = new javax.swing.JPanel();
        pnlFooter = new javax.swing.JPanel();
        btnToday = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Seleccionar Fecha - FlowDesk");
        setModal(true);
        setResizable(false);

        pnlHeader.setBackground(new java.awt.Color(11, 74, 111));

        lblMonth.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblMonth.setForeground(new java.awt.Color(255, 255, 255));
        lblMonth.setText("Mes:");

        cmbMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre" }));
        cmbMonth.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbMonthActionPerformed(evt);
            }
        });

        lblYear.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblYear.setForeground(new java.awt.Color(255, 255, 255));
        lblYear.setText("Año:");

        spnYear.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                spnYearStateChanged(evt);
            }
        });

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblMonth)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbMonth, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblYear)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(spnYear, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMonth)
                    .addComponent(cmbMonth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblYear)
                    .addComponent(spnYear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pnlDays.setBackground(new java.awt.Color(255, 255, 255));
        pnlDays.setLayout(new java.awt.GridLayout(0, 7, 4, 4));

        pnlFooter.setBackground(new java.awt.Color(244, 246, 249));

        btnToday.setBackground(new java.awt.Color(27, 163, 220));
        btnToday.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnToday.setForeground(new java.awt.Color(255, 255, 255));
        btnToday.setText("Hoy");
        btnToday.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTodayActionPerformed(evt);
            }
        });

        btnCancel.setText("Cancelar");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFooterLayout = new javax.swing.GroupLayout(pnlFooter);
        pnlFooter.setLayout(pnlFooterLayout);
        pnlFooterLayout.setHorizontalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFooterLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnToday, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );
        pnlFooterLayout.setVerticalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFooterLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnToday, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlDays, javax.swing.GroupLayout.DEFAULT_SIZE, 370, Short.MAX_VALUE)
            .addComponent(pnlFooter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlDays, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(pnlFooter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void cmbMonthActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbMonthActionPerformed
        renderCalendar();
    }//GEN-LAST:event_cmbMonthActionPerformed

    private void spnYearStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_spnYearStateChanged
        renderCalendar();
    }//GEN-LAST:event_spnYearStateChanged

    private void btnTodayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTodayActionPerformed
        selectedDate = LocalDate.now().toString();
        dispose();
    }//GEN-LAST:event_btnTodayActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    //GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnToday;
    private javax.swing.JComboBox<String> cmbMonth;
    private javax.swing.JLabel lblMonth;
    private javax.swing.JLabel lblYear;
    private javax.swing.JPanel pnlDays;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JSpinner spnYear;
    //GEN-END:variables
}
