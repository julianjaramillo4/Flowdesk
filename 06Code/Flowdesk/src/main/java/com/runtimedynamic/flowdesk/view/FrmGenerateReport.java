package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.controller.ReportController;
import com.runtimedynamic.flowdesk.controller.ReportController.PeriodFinancialSummary;
import com.runtimedynamic.flowdesk.dao.AuditLogDAO;
import com.runtimedynamic.flowdesk.dao.ReportHistoryDAO;
import com.runtimedynamic.flowdesk.model.CashMovement;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import com.runtimedynamic.flowdesk.utils.NavigationManager;
import com.runtimedynamic.flowdesk.utils.PdfReportGenerator;
import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.Dimension;
import java.awt.print.PrinterException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;

public class FrmGenerateReport extends javax.swing.JFrame {

    public static final String TYPE_ORDERS = "Órdenes de Trabajo";
    public static final String TYPE_CASH = "Caja y Pagos";
    public static final String TYPE_COMBINED = "Combinado (Órdenes y Caja)";

    private static final String FREQ_DAILY = "Diario";
    private static final String FREQ_WEEKLY = "Semanal";
    private static final String FREQ_MONTHLY = "Mensual";
    private static final String FREQ_YEARLY = "Anual";
    private static final String FREQ_CUSTOM = "Rango de fechas";

    private final OrderController orderController = new OrderController();
    private final MovementController movementController = new MovementController();
    private final ReportController reportController = new ReportController(orderController, movementController);
    private boolean updatingRange = false;

    public FrmGenerateReport() {
        this(null);
    }

    public FrmGenerateReport(String initialType) {
        initComponents();
        UiHelper.setWindowIcon(this);
        UiHelper.enableEscapeToClose(this);
        UiHelper.maximizeModuleWindow(this);
        TableStyle.apply(tblData);
        UiHelper.styleActionButtons(btnCalendarStart, btnCalendarEnd, btnPreview, btnExportPdf, btnPrint, btnClose);
        UiHelper.setPlaceholder(txtStartDate, "AAAA-MM-DD", "Fecha inicial (AAAA-MM-DD)");
        UiHelper.setPlaceholder(txtEndDate, "AAAA-MM-DD", "Fecha final (AAAA-MM-DD)");
        btnPreview.setToolTipText("Abrir la vista previa del documento antes de descargar o imprimir");
        btnExportPdf.setToolTipText("Revisar vista previa y guardar el reporte en formato PDF");
        btnPrint.setToolTipText("Imprimir directamente la tabla actual");
        btnClose.setToolTipText("Cerrar ventana (Esc)");

        User current = AuthController.getCurrentUser();
        if (current != null) {
            lblProfileInfo.setText("Perfil activo: " + AuthController.toRoleLabel(current.getRole()) + " · " + current.getUsername());
        }
        NavigationManager.attachModuleNavigation(this, pnlHeader, lblTitle, lblProfileInfo, btnClose);

        configureAllowedReportTypes(initialType);
        applyFrequencyDates();
        loadPreview(false);
    }

    private void configureAllowedReportTypes(String initialType) {
        boolean allowCash = !AuthController.hasActiveSession() || AuthController.canAccessCash();
        if (allowCash) {
            cmbReportType.setModel(new DefaultComboBoxModel<>(new String[]{TYPE_ORDERS, TYPE_CASH, TYPE_COMBINED}));
            if ("CASH".equalsIgnoreCase(initialType) || TYPE_CASH.equalsIgnoreCase(initialType)) {
                cmbReportType.setSelectedItem(TYPE_CASH);
            } else if ("COMBINED".equalsIgnoreCase(initialType) || TYPE_COMBINED.equalsIgnoreCase(initialType)) {
                cmbReportType.setSelectedItem(TYPE_COMBINED);
            } else {
                cmbReportType.setSelectedItem(TYPE_ORDERS);
            }
        } else {
            cmbReportType.setModel(new DefaultComboBoxModel<>(new String[]{TYPE_ORDERS}));
            cmbReportType.setSelectedItem(TYPE_ORDERS);
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {//GEN-BEGIN:initComponents

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblProfileInfo = new javax.swing.JLabel();
        pnlCmyk = new javax.swing.JPanel();
        pnlCyan = new javax.swing.JPanel();
        pnlMagenta = new javax.swing.JPanel();
        pnlYellow = new javax.swing.JPanel();
        pnlBlack = new javax.swing.JPanel();
        pnlFilters = new javax.swing.JPanel();
        lblReportType = new javax.swing.JLabel();
        cmbReportType = new javax.swing.JComboBox<>();
        lblFrequency = new javax.swing.JLabel();
        cmbFrequency = new javax.swing.JComboBox<>();
        lblStartDate = new javax.swing.JLabel();
        txtStartDate = new javax.swing.JTextField();
        btnCalendarStart = new javax.swing.JButton();
        lblEndDate = new javax.swing.JLabel();
        txtEndDate = new javax.swing.JTextField();
        btnCalendarEnd = new javax.swing.JButton();
        pnlSummary = new javax.swing.JPanel();
        lblSummary = new javax.swing.JLabel();
        pnlActions = new javax.swing.JPanel();
        btnPreview = new javax.swing.JButton();
        btnExportPdf = new javax.swing.JButton();
        btnPrint = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Generar Reportes PDF - FlowDesk");

        pnlHeader.setBackground(new java.awt.Color(11, 74, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 19));
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Generador de Reportes (Caja y Órdenes de Trabajo)");

        lblProfileInfo.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblProfileInfo.setForeground(new java.awt.Color(242, 214, 61));
        lblProfileInfo.setText("Imprenta Tumbaco · FlowDesk");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblProfileInfo)
                .addGap(20, 20, 20))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitle)
                    .addComponent(lblProfileInfo))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlCmyk.setLayout(new java.awt.GridLayout(1, 4));

        pnlCyan.setBackground(new java.awt.Color(27, 163, 220));
        javax.swing.GroupLayout pnlCyanLayout = new javax.swing.GroupLayout(pnlCyan);
        pnlCyan.setLayout(pnlCyanLayout);
        pnlCyanLayout.setHorizontalGroup(
            pnlCyanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlCyanLayout.setVerticalGroup(
            pnlCyanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 6, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlCyan);

        pnlMagenta.setBackground(new java.awt.Color(200, 30, 120));
        javax.swing.GroupLayout pnlMagentaLayout = new javax.swing.GroupLayout(pnlMagenta);
        pnlMagenta.setLayout(pnlMagentaLayout);
        pnlMagentaLayout.setHorizontalGroup(
            pnlMagentaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlMagentaLayout.setVerticalGroup(
            pnlMagentaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 6, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlMagenta);

        pnlYellow.setBackground(new java.awt.Color(242, 214, 61));
        javax.swing.GroupLayout pnlYellowLayout = new javax.swing.GroupLayout(pnlYellow);
        pnlYellow.setLayout(pnlYellowLayout);
        pnlYellowLayout.setHorizontalGroup(
            pnlYellowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlYellowLayout.setVerticalGroup(
            pnlYellowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 6, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlYellow);

        pnlBlack.setBackground(new java.awt.Color(35, 31, 32));
        javax.swing.GroupLayout pnlBlackLayout = new javax.swing.GroupLayout(pnlBlack);
        pnlBlack.setLayout(pnlBlackLayout);
        pnlBlackLayout.setHorizontalGroup(
            pnlBlackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlBlackLayout.setVerticalGroup(
            pnlBlackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 6, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlBlack);

        pnlFilters.setBackground(new java.awt.Color(255, 255, 255));

        lblReportType.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblReportType.setText("Tipo de reporte:");

        cmbReportType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Órdenes de Trabajo", "Caja y Pagos", "Combinado (Órdenes y Caja)"}));
        cmbReportType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbReportTypeActionPerformed(evt);
            }
        });

        lblFrequency.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblFrequency.setText("Frecuencia / Período:");

        cmbFrequency.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Diario", "Semanal", "Mensual", "Anual", "Rango de fechas"}));
        cmbFrequency.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFrequencyActionPerformed(evt);
            }
        });

        lblStartDate.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblStartDate.setText("Fecha desde:");

        btnCalendarStart.setBackground(new java.awt.Color(27, 163, 220));
        btnCalendarStart.setFont(new java.awt.Font("Segoe UI", 1, 11));
        btnCalendarStart.setForeground(new java.awt.Color(255, 255, 255));
        btnCalendarStart.setText("Calendario");
        btnCalendarStart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCalendarStartActionPerformed(evt);
            }
        });

        lblEndDate.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblEndDate.setText("Fecha hasta:");

        btnCalendarEnd.setBackground(new java.awt.Color(27, 163, 220));
        btnCalendarEnd.setFont(new java.awt.Font("Segoe UI", 1, 11));
        btnCalendarEnd.setForeground(new java.awt.Color(255, 255, 255));
        btnCalendarEnd.setText("Calendario");
        btnCalendarEnd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCalendarEndActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFiltersLayout = new javax.swing.GroupLayout(pnlFilters);
        pnlFilters.setLayout(pnlFiltersLayout);
        pnlFiltersLayout.setHorizontalGroup(
            pnlFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltersLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblReportType)
                    .addComponent(lblStartDate))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbReportType, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlFiltersLayout.createSequentialGroup()
                        .addComponent(txtStartDate, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCalendarStart, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(32, 32, 32)
                .addGroup(pnlFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblFrequency)
                    .addComponent(lblEndDate))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbFrequency, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlFiltersLayout.createSequentialGroup()
                        .addComponent(txtEndDate, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCalendarEnd, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFiltersLayout.setVerticalGroup(
            pnlFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltersLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblReportType)
                    .addComponent(cmbReportType, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFrequency)
                    .addComponent(cmbFrequency, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStartDate)
                    .addComponent(txtStartDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCalendarStart, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblEndDate)
                    .addComponent(txtEndDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCalendarEnd, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlSummary.setBackground(new java.awt.Color(255, 255, 255));

        lblSummary.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblSummary.setForeground(new java.awt.Color(11, 74, 111));
        lblSummary.setText("Resumen del reporte");

        javax.swing.GroupLayout pnlSummaryLayout = new javax.swing.GroupLayout(pnlSummary);
        pnlSummary.setLayout(pnlSummaryLayout);
        pnlSummaryLayout.setHorizontalGroup(
            pnlSummaryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSummaryLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
        pnlSummaryLayout.setVerticalGroup(
            pnlSummaryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSummaryLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblSummary)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        pnlActions.setBackground(new java.awt.Color(244, 246, 249));

        btnPreview.setBackground(new java.awt.Color(11, 74, 111));
        btnPreview.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnPreview.setForeground(new java.awt.Color(255, 255, 255));
        btnPreview.setText("Vista Previa PDF");
        btnPreview.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPreviewActionPerformed(evt);
            }
        });

        btnExportPdf.setBackground(new java.awt.Color(27, 115, 64));
        btnExportPdf.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnExportPdf.setForeground(new java.awt.Color(255, 255, 255));
        btnExportPdf.setText("Exportar Reporte PDF");
        btnExportPdf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportPdfActionPerformed(evt);
            }
        });

        btnPrint.setBackground(new java.awt.Color(27, 163, 220));
        btnPrint.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnPrint.setForeground(new java.awt.Color(255, 255, 255));
        btnPrint.setText("Imprimir Tabla");
        btnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrintActionPerformed(evt);
            }
        });

        btnClose.setText("Cerrar");
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });

        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblStatus.setText(" ");

        javax.swing.GroupLayout pnlActionsLayout = new javax.swing.GroupLayout(pnlActions);
        pnlActions.setLayout(pnlActionsLayout);
        pnlActionsLayout.setHorizontalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActionsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlActionsLayout.createSequentialGroup()
                        .addComponent(btnPreview, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnExportPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        pnlActionsLayout.setVerticalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActionsLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPreview, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExportPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(6, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(tblData);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlCmyk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlFilters, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlActions, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 940, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlCmyk, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlFilters, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(pnlSummary, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(pnlActions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void cmbReportTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbReportTypeActionPerformed
        loadPreview(false);
    }//GEN-LAST:event_cmbReportTypeActionPerformed

    private void cmbFrequencyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFrequencyActionPerformed
        onFrequencyChanged();
    }//GEN-LAST:event_cmbFrequencyActionPerformed

    private void btnCalendarStartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalendarStartActionPerformed
        pickDateInto(txtStartDate);
    }//GEN-LAST:event_btnCalendarStartActionPerformed

    private void btnCalendarEndActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalendarEndActionPerformed
        pickDateInto(txtEndDate);
    }//GEN-LAST:event_btnCalendarEndActionPerformed

    private void btnPreviewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPreviewActionPerformed
        openDocumentPreview();
    }//GEN-LAST:event_btnPreviewActionPerformed

    private void btnExportPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportPdfActionPerformed
        openDocumentPreview();
    }//GEN-LAST:event_btnExportPdfActionPerformed

    private void btnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintActionPerformed
        printTable();
    }//GEN-LAST:event_btnPrintActionPerformed

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    private void onFrequencyChanged() {
        if (updatingRange) {
            return;
        }
        applyFrequencyDates();
        loadPreview(false);
    }

    private void applyFrequencyDates() {
        String frequency = String.valueOf(cmbFrequency.getSelectedItem());
        boolean isCustom = FREQ_CUSTOM.equals(frequency);
        txtStartDate.setEditable(isCustom);
        txtEndDate.setEditable(isCustom);
        if (!isCustom) {
            updatingRange = true;
            try {
                LocalDate[] range = MoneyUtils.resolvePeriodRange(frequency, LocalDate.now());
                UiHelper.setFieldValue(txtStartDate, range[0].toString());
                UiHelper.setFieldValue(txtEndDate, range[1].toString());
            } finally {
                updatingRange = false;
            }
        }
    }

    private void pickDateInto(javax.swing.JTextField targetField) {
        String picked = FrmDatePicker.pickDate(this, UiHelper.getFieldValue(targetField));
        if (picked != null) {
            updatingRange = true;
            try {
                cmbFrequency.setSelectedItem(FREQ_CUSTOM);
                txtStartDate.setEditable(true);
                txtEndDate.setEditable(true);
                UiHelper.setFieldValue(targetField, picked);
            } finally {
                updatingRange = false;
            }
            loadPreview(false);
        }
    }

    private LocalDate[] resolveActiveRange() {
        String frequency = String.valueOf(cmbFrequency.getSelectedItem());
        return MoneyUtils.resolveReportDateRange(
                frequency,
                UiHelper.getFieldValue(txtStartDate),
                UiHelper.getFieldValue(txtEndDate),
                LocalDate.now());
    }

    private void loadPreview(boolean showFeedback) {
        try {
            LocalDate[] range = resolveActiveRange();
            LocalDate start = range[0];
            LocalDate end = range[1];
            String reportType = String.valueOf(cmbReportType.getSelectedItem());
            String freqLabel = String.valueOf(cmbFrequency.getSelectedItem());
            PeriodFinancialSummary summary = reportController.calculateForDateRange(freqLabel, start, end);
            String rangeText = summary.formatRangeLabel();
            lblSummary.setToolTipText(summary.formatSummaryLine());

            if (TYPE_ORDERS.equals(reportType)) {
                List<WorkOrder> orders = summary.orders();
                lblSummary.setText(String.format(
                        Locale.US,
                        "%s  |  Órdenes: %d  |  Facturado: $%.2f  |  Cobrado: $%.2f  |  Por cobrar: $%.2f",
                        rangeText, orders.size(), summary.billed(), summary.collected(), summary.pendingBalance()));
                DefaultTableModel model = readOnlyModel(new Object[]{"ID Orden", "Cliente", "Producto / Servicio", "Cant.", "Total", "Pagado", "Saldo", "Estado", "Fecha"});
                for (WorkOrder o : orders) {
                    model.addRow(new Object[]{
                        o.getOrderId(),
                        o.getCustomerName(),
                        o.getItemsSummary(),
                        o.getQuantity(),
                        String.format(Locale.US, "$%.2f", o.getTotal()),
                        String.format(Locale.US, "$%.2f", o.getPaidAmount()),
                        String.format(Locale.US, "$%.2f", o.getBalance()),
                        DisplayLabels.orderStatusToSpanish(o.getStatus()),
                        o.getDate()
                    });
                }
                tblData.setModel(model);
            } else if (TYPE_CASH.equals(reportType)) {
                List<CashMovement> movements = summary.movements();
                lblSummary.setText(String.format(
                        Locale.US,
                        "%s  |  Movimientos: %d  |  Ingresos: $%.2f  |  Egresos: $%.2f  |  Balance Neto: $%.2f",
                        rangeText, movements.size(), summary.income(), summary.expense(), summary.balance()));
                DefaultTableModel model = readOnlyModel(new Object[]{"ID Mov.", "Tipo", "Monto", "Método de Pago", "Concepto", "Ref. Orden", "Fecha"});
                for (CashMovement m : movements) {
                    model.addRow(new Object[]{
                        m.getMovementId(),
                        DisplayLabels.movementTypeToSpanish(m.getType()),
                        String.format(Locale.US, "$%.2f", m.getAmount()),
                        DisplayLabels.paymentMethodToSpanish(m.getPaymentMethod()),
                        m.getReason(),
                        m.getReferenceOrderId() == null || m.getReferenceOrderId().isBlank() ? "-" : m.getReferenceOrderId(),
                        m.getDate()
                    });
                }
                tblData.setModel(model);
            } else {
                List<WorkOrder> orders = summary.orders();
                List<CashMovement> movements = summary.movements();
                lblSummary.setText(summary.formatSummaryLine());
                DefaultTableModel model = readOnlyModel(new Object[]{"Módulo", "ID", "Fecha", "Cliente / Concepto", "Detalle / Método", "Estado / Tipo", "Monto / Saldo"});
                for (WorkOrder o : orders) {
                    model.addRow(new Object[]{
                        "Orden",
                        o.getOrderId(),
                        o.getDate(),
                        o.getCustomerName(),
                        o.getItemsSummary(),
                        DisplayLabels.orderStatusToSpanish(o.getStatus()),
                        String.format(Locale.US, "$%.2f (Saldo: $%.2f)", o.getTotal(), o.getBalance())
                    });
                }
                for (CashMovement m : movements) {
                    boolean isExpense = "EXPENSE".equalsIgnoreCase(m.getType());
                    model.addRow(new Object[]{
                        "Caja",
                        m.getMovementId(),
                        m.getDate(),
                        m.getReason(),
                        DisplayLabels.paymentMethodToSpanish(m.getPaymentMethod()),
                        DisplayLabels.movementTypeToSpanish(m.getType()),
                        String.format(Locale.US, "%s$%.2f", isExpense ? "-" : "+", m.getAmount())
                    });
                }
                tblData.setModel(model);
            }

            if (showFeedback) {
                UiHelper.showSuccess(lblStatus, "Vista previa actualizada (" + tblData.getRowCount() + " registros).");
            }
        } catch (IllegalArgumentException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }

    private void openDocumentPreview() {
        try {
            loadPreview(false);
            LocalDate[] range = resolveActiveRange();
            String startStr = range[0].toString();
            String endStr = range[1].toString();
            String reportType = String.valueOf(cmbReportType.getSelectedItem());
            String frequency = String.valueOf(cmbFrequency.getSelectedItem());
            String userDisplay = PdfReportGenerator.currentUserDisplay();
            String subtitle = "Tipo: " + reportType + " · Período: " + frequency + " (" + startStr + " a " + endStr + ") · Generado por: " + userDisplay;
            String html = PdfReportGenerator.buildJTablePreviewHtml(
                    "Reporte de " + reportType,
                    subtitle,
                    tblData,
                    List.of(
                            new String[]{"Resumen", lblSummary.getText()},
                            new String[]{"Registros incluidos", String.valueOf(tblData.getRowCount())}));

            FrmReportPreview.showPreview(
                    this,
                    "Vista Previa - " + reportType,
                    html,
                    previewStatus -> exportPdfToFile(range, reportType, frequency, userDisplay, previewStatus));
        } catch (IllegalArgumentException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }

    private void exportPdfToFile(LocalDate[] range, String reportType, String frequency, String userDisplay, javax.swing.JLabel statusTarget) {
        String startStr = range[0].toString();
        String endStr = range[1].toString();
        if (TYPE_ORDERS.equals(reportType)) {
            List<WorkOrder> orders = orderController.findByDateRange(range[0], range[1]);
            String fileName = "reporte_ordenes_" + startStr + "_a_" + endStr + ".pdf";
            PdfReportGenerator.promptAndSavePdf(this, statusTarget, fileName, path -> {
                PdfReportGenerator.exportWorkOrdersReportPdf(orders, frequency, startStr, endStr, userDisplay, path);
                ReportHistoryDAO.recordSafe(reportType, frequency, startStr, endStr, userDisplay, path.getFileName().toString(), orders.size());
                AuditLogDAO.recordSafe("EXPORT", "REPORTS", "Reporte PDF de " + reportType + " exportado (" + orders.size() + " registros)");
            });
        } else if (TYPE_CASH.equals(reportType)) {
            List<CashMovement> movements = movementController.findByDateRange(range[0], range[1]);
            String fileName = "reporte_caja_" + startStr + "_a_" + endStr + ".pdf";
            PdfReportGenerator.promptAndSavePdf(this, statusTarget, fileName, path -> {
                PdfReportGenerator.exportCashMovementsReportPdf(movements, frequency, startStr, endStr, userDisplay, path);
                ReportHistoryDAO.recordSafe(reportType, frequency, startStr, endStr, userDisplay, path.getFileName().toString(), movements.size());
                AuditLogDAO.recordSafe("EXPORT", "REPORTS", "Reporte PDF de " + reportType + " exportado (" + movements.size() + " registros)");
            });
        } else {
            List<WorkOrder> orders = orderController.findByDateRange(range[0], range[1]);
            List<CashMovement> movements = movementController.findByDateRange(range[0], range[1]);
            String fileName = "reporte_general_" + startStr + "_a_" + endStr + ".pdf";
            int totalCount = orders.size() + movements.size();
            PdfReportGenerator.promptAndSavePdf(this, statusTarget, fileName, path -> {
                PdfReportGenerator.exportCombinedReportPdf(orders, movements, frequency, startStr, endStr, userDisplay, path);
                ReportHistoryDAO.recordSafe(reportType, frequency, startStr, endStr, userDisplay, path.getFileName().toString(), totalCount);
                AuditLogDAO.recordSafe("EXPORT", "REPORTS", "Reporte PDF de " + reportType + " exportado (" + totalCount + " registros)");
            });
        }
        UiHelper.showSuccess(lblStatus, statusTarget.getText());
    }

    private void printTable() {
        try {
            if (tblData.print()) {
                UiHelper.showSuccess(lblStatus, "Tabla enviada a impresión correctamente.");
            }
        } catch (PrinterException ex) {
            UiHelper.showError(this, lblStatus, "No se pudo imprimir el reporte.");
        }
    }

    private DefaultTableModel readOnlyModel(Object[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCalendarEnd;
    private javax.swing.JButton btnCalendarStart;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnExportPdf;
    private javax.swing.JButton btnPreview;
    private javax.swing.JButton btnPrint;
    private javax.swing.JComboBox<String> cmbFrequency;
    private javax.swing.JComboBox<String> cmbReportType;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblEndDate;
    private javax.swing.JLabel lblFrequency;
    private javax.swing.JLabel lblProfileInfo;
    private javax.swing.JLabel lblReportType;
    private javax.swing.JLabel lblStartDate;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSummary;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlBlack;
    private javax.swing.JPanel pnlCmyk;
    private javax.swing.JPanel pnlCyan;
    private javax.swing.JPanel pnlFilters;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMagenta;
    private javax.swing.JPanel pnlSummary;
    private javax.swing.JPanel pnlYellow;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtEndDate;
    private javax.swing.JTextField txtStartDate;
    // End of variables declaration//GEN-END:variables
}
