package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.dao.MongoConnection;
import com.runtimedynamic.flowdesk.model.CashMovement;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import com.runtimedynamic.flowdesk.model.Customer;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import com.runtimedynamic.flowdesk.utils.PdfReportGenerator;
import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.print.PrinterException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class FrmReports extends javax.swing.JFrame {

    public static final int REPORT_ORDERS = 0;
    public static final int REPORT_RECEIVABLES = 1;
    public static final int REPORT_CASH = 2;
    public static final int REPORT_CUSTOMERS = 3;
    public static final int REPORT_CATALOG = 4;

    private static final String NAME_ORDERS = "Órdenes de Trabajo";
    private static final String NAME_RECEIVABLES = "Cuentas por Cobrar";
    private static final String NAME_CASH = "Movimientos de Caja";
    private static final String NAME_CUSTOMERS = "Clientes";
    private static final String NAME_CATALOG = "Productos y Servicios";

    private final CustomerController customerController = new CustomerController();
    private final OrderController orderController = new OrderController();
    private final MovementController movementController = new MovementController();
    private final CatalogController catalogController = new CatalogController();
    private boolean initializing = true;

    public FrmReports() {
        this(REPORT_ORDERS);
    }

    public FrmReports(int initialReportIndex) {
        initComponents();
        configureReportTypes(initialReportIndex);
        UiHelper.setWindowIcon(this);
        UiHelper.enableEscapeToClose(this);
        UiHelper.maximizeModuleWindow(this);
        TableStyle.apply(tblData);
        setupTableItemInteractions();
        UiHelper.styleActionButtons(btnRefresh, btnPdf, btnItemPreview, btnItemPdf, btnPrint, btnCsv, btnClose);
        btnRefresh.setToolTipText("Sincronizar nuevamente los datos desde MongoDB");
        btnPdf.setToolTipText("Ver vista previa y descargar en PDF el reporte completo");
        btnItemPreview.setToolTipText("Abrir vista previa individual del registro seleccionado");
        btnItemPdf.setToolTipText("Descargar PDF individual del registro seleccionado en Descargas");
        btnClose.setToolTipText("Cerrar ventana (Esc)");
        User current = AuthController.getCurrentUser();
        if (current != null) {
            lblProfileInfo.setText("Perfil activo: " + AuthController.toRoleLabel(current.getRole()) + " · " + current.getUsername());
        }
        initializing = false;
        loadReport();
        updateItemButtonsState();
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
        pnlSummary = new javax.swing.JPanel();
        lblSummary = new javax.swing.JLabel();
        pnlActions = new javax.swing.JPanel();
        lblType = new javax.swing.JLabel();
        cmbReportType = new javax.swing.JComboBox<>();
        cmbPeriod = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        btnPdf = new javax.swing.JButton();
        btnItemPreview = new javax.swing.JButton();
        btnItemPdf = new javax.swing.JButton();
        btnPrint = new javax.swing.JButton();
        btnCsv = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Reportes y PDF - FlowDesk");

        pnlHeader.setBackground(new java.awt.Color(11, 74, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 19));
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Centro Unificado de Reportes y PDF");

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

        pnlSummary.setBackground(new java.awt.Color(255, 255, 255));

        lblSummary.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblSummary.setForeground(new java.awt.Color(11, 74, 111));
        lblSummary.setText("Resumen");

        javax.swing.GroupLayout pnlSummaryLayout = new javax.swing.GroupLayout(pnlSummary);
        pnlSummary.setLayout(pnlSummaryLayout);
        pnlSummaryLayout.setHorizontalGroup(
            pnlSummaryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSummaryLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 880, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );
        pnlSummaryLayout.setVerticalGroup(
            pnlSummaryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSummaryLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblSummary)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pnlActions.setBackground(new java.awt.Color(244, 246, 249));

        lblType.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblType.setText("Ver reporte:");

        cmbReportType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Órdenes de Trabajo", "Cuentas por Cobrar", "Movimientos de Caja", "Clientes", "Productos y Servicios" }));
        cmbReportType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbReportTypeActionPerformed(evt);
            }
        });

        cmbPeriod.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Diario (Hoy)", "Semanal", "Mensual", "Anual" }));
        cmbPeriod.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbPeriodActionPerformed(evt);
            }
        });

        btnRefresh.setBackground(new java.awt.Color(11, 74, 111));
        btnRefresh.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setText("Actualizar");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        btnPdf.setBackground(new java.awt.Color(200, 30, 120));
        btnPdf.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnPdf.setForeground(new java.awt.Color(255, 255, 255));
        btnPdf.setText("Vista Previa / PDF General");
        btnPdf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPdfActionPerformed(evt);
            }
        });

        btnItemPreview.setBackground(new java.awt.Color(11, 74, 111));
        btnItemPreview.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnItemPreview.setForeground(new java.awt.Color(255, 255, 255));
        btnItemPreview.setText("Vista Previa Ítem");
        btnItemPreview.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnItemPreviewActionPerformed(evt);
            }
        });

        btnItemPdf.setBackground(new java.awt.Color(27, 163, 220));
        btnItemPdf.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnItemPdf.setForeground(new java.awt.Color(255, 255, 255));
        btnItemPdf.setText("PDF Ítem");
        btnItemPdf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnItemPdfActionPerformed(evt);
            }
        });

        btnPrint.setBackground(new java.awt.Color(27, 163, 220));
        btnPrint.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnPrint.setForeground(new java.awt.Color(255, 255, 255));
        btnPrint.setText("Imprimir");
        btnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrintActionPerformed(evt);
            }
        });

        btnCsv.setBackground(new java.awt.Color(27, 115, 64));
        btnCsv.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnCsv.setForeground(new java.awt.Color(255, 255, 255));
        btnCsv.setText("Exportar CSV");
        btnCsv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCsvActionPerformed(evt);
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
                .addGap(16, 16, 16)
                .addGroup(pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlActionsLayout.createSequentialGroup()
                        .addComponent(lblType)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbReportType, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbPeriod, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlActionsLayout.createSequentialGroup()
                        .addComponent(btnPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnItemPreview, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnItemPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCsv, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        pnlActionsLayout.setVerticalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActionsLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblType)
                    .addComponent(cmbReportType, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbPeriod, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnItemPreview, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnItemPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCsv, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                    .addComponent(pnlSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlActions, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 920, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlCmyk, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlSummary, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(pnlActions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void cmbReportTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbReportTypeActionPerformed
        if (!initializing) {
            loadReport();
            updateItemButtonsState();
        }
    }//GEN-LAST:event_cmbReportTypeActionPerformed

    private void cmbPeriodActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPeriodActionPerformed
        if (!initializing) {
            loadReport();
            updateItemButtonsState();
        }
    }//GEN-LAST:event_cmbPeriodActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        MongoConnection.invalidateAllCaches();
        loadReport();
        updateItemButtonsState();
        UiHelper.showSuccess(lblStatus, "Reporte actualizado correctamente.");
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintActionPerformed
        try {
            if (tblData.print()) {
                UiHelper.showSuccess(lblStatus, "Reporte enviado a impresión correctamente.");
            }
        } catch (PrinterException ex) {
            UiHelper.showError(this, lblStatus, "No se pudo imprimir el reporte.");
        }
    }//GEN-LAST:event_btnPrintActionPerformed

    private void btnCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCsvActionPerformed
        exportCsv();
    }//GEN-LAST:event_btnCsvActionPerformed

    private void btnPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPdfActionPerformed
        exportPdf();
    }//GEN-LAST:event_btnPdfActionPerformed

    private void btnItemPreviewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnItemPreviewActionPerformed
        int row = tblData.getSelectedRow();
        if (row < 0) {
            UiHelper.showWarning(lblStatus, "Seleccione una fila de la tabla para abrir su vista previa individual.");
            return;
        }
        openSingleItemPreview(row);
    }//GEN-LAST:event_btnItemPreviewActionPerformed

    private void btnItemPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnItemPdfActionPerformed
        int row = tblData.getSelectedRow();
        if (row < 0) {
            UiHelper.showWarning(lblStatus, "Seleccione una fila de la tabla para descargar su PDF individual.");
            return;
        }
        downloadSingleItemPdf(row);
    }//GEN-LAST:event_btnItemPdfActionPerformed

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    private void configureReportTypes(int initialReportIndex) {
        List<String> allowed = new ArrayList<>();
        allowed.add(NAME_ORDERS);
        allowed.add(NAME_RECEIVABLES);
        if (AuthController.canAccessCash()) {
            allowed.add(NAME_CASH);
        }
        allowed.add(NAME_CUSTOMERS);
        allowed.add(NAME_CATALOG);
        cmbReportType.setModel(new DefaultComboBoxModel<>(allowed.toArray(new String[0])));

        String targetName = switch (initialReportIndex) {
            case REPORT_RECEIVABLES -> NAME_RECEIVABLES;
            case REPORT_CASH -> NAME_CASH;
            case REPORT_CUSTOMERS -> NAME_CUSTOMERS;
            case REPORT_CATALOG -> NAME_CATALOG;
            default -> NAME_ORDERS;
        };
        for (int i = 0; i < allowed.size(); i++) {
            if (allowed.get(i).equals(targetName)) {
                cmbReportType.setSelectedIndex(i);
                break;
            }
        }
    }

    private void setupTableItemInteractions() {
        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateItemButtonsState();
            }
        });
        tblData.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = tblData.rowAtPoint(e.getPoint());
                int col = tblData.columnAtPoint(e.getPoint());
                if (row >= 0 && col >= 0) {
                    String id = String.valueOf(tblData.getValueAt(row, 0));
                    int chip = TableStyle.resolveActionChip(tblData, row, col, e.getPoint());
                    if (chip == 0) {
                        tblData.setToolTipText("Clic para abrir vista previa individual de " + id);
                    } else if (chip == 1) {
                        tblData.setToolTipText("Clic para descargar PDF individual de " + id + " en Descargas");
                    } else {
                        tblData.setToolTipText("Registro " + id + " · Use 'Vista Previa' / 'PDF' al final de la fila o clic derecho");
                    }
                } else {
                    tblData.setToolTipText(null);
                }
            }
        });
        tblData.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblData.rowAtPoint(e.getPoint());
                int col = tblData.columnAtPoint(e.getPoint());
                if (row < 0) {
                    return;
                }
                tblData.setRowSelectionInterval(row, row);
                updateItemButtonsState();
                if (SwingUtilities.isRightMouseButton(e)) {
                    showRowPopup(row, e);
                    return;
                }
                int chip = TableStyle.resolveActionChip(tblData, row, col, e.getPoint());
                if (chip == 0) {
                    openSingleItemPreview(row);
                } else if (chip == 1) {
                    downloadSingleItemPdf(row);
                } else if (e.getClickCount() == 2) {
                    openSingleItemPreview(row);
                }
            }
        });
    }

    private void showRowPopup(int row, MouseEvent e) {
        String id = String.valueOf(tblData.getValueAt(row, 0));
        JPopupMenu popup = new JPopupMenu();
        JMenuItem miPreview = new JMenuItem("Vista previa individual (" + id + ")", UiHelper.createActionIcon("preview", UiHelper.PRIMARY));
        miPreview.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        miPreview.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 14));
        miPreview.addActionListener(ev -> openSingleItemPreview(row));

        JMenuItem miPdf = new JMenuItem("Descargar PDF individual (" + id + ")", UiHelper.createActionIcon("pdf", UiHelper.MAGENTA));
        miPdf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        miPdf.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 14));
        miPdf.addActionListener(ev -> downloadSingleItemPdf(row));

        popup.add(miPreview);
        popup.add(miPdf);
        popup.show(tblData, e.getX(), e.getY());
    }

    private void updateItemButtonsState() {
        boolean hasSelection = tblData.getSelectedRow() >= 0;
        btnItemPreview.setEnabled(hasSelection);
        btnItemPdf.setEnabled(hasSelection);
    }

    private void loadReport() {
        String period = String.valueOf(cmbPeriod.getSelectedItem());
        List<WorkOrder> orders;
        List<CashMovement> movements;
        String rangeLabel;
        if ("Todos".equals(period)) {
            orders = orderController.findAll();
            movements = movementController.findAll();
            rangeLabel = "Período: Histórico";
        } else {
            LocalDate[] range = MoneyUtils.resolvePeriodRange(period, LocalDate.now());
            orders = orderController.findByDateRange(range[0], range[1]);
            movements = movementController.findByDateRange(range[0], range[1]);
            rangeLabel = period + " (" + range[0] + " a " + range[1] + ")";
        }

        lblSummary.setText(String.format(
                Locale.US,
                "%s  |  Facturado: $%.2f  |  Por cobrar: $%.2f  |  Ingresos: $%.2f  |  Egresos: $%.2f  |  Balance: $%.2f",
                rangeLabel,
                orderController.getTotalBilled(orders),
                orderController.getTotalPendingBalance(orders),
                movementController.getTotalIncome(movements),
                movementController.getTotalExpense(movements),
                movementController.getBalance(movements)));

        String selectedType = String.valueOf(cmbReportType.getSelectedItem());
        if (NAME_ORDERS.equals(selectedType)) {
            DefaultTableModel model = readOnlyModel(new Object[]{"ID", "Cliente", "Producto / Servicio", "Cant.", "Total", "Saldo", "Estado", "Fecha", "Acciones"});
            for (WorkOrder order : orders) {
                model.addRow(new Object[]{
                    order.getOrderId(), order.getCustomerName(), order.getItemsSummary(), order.getQuantity(),
                    String.format(Locale.US, "$%.2f", order.getTotal()),
                    String.format(Locale.US, "$%.2f", order.getBalance()),
                    DisplayLabels.orderStatusToSpanish(order.getStatus()), order.getDate(), "Vista Previa · PDF"
                });
            }
            tblData.setModel(model);
        } else if (NAME_RECEIVABLES.equals(selectedType)) {
            DefaultTableModel model = readOnlyModel(new Object[]{"ID Orden", "Cliente", "Estado", "Total", "Pagado", "Saldo Pendiente", "Fecha", "Acciones"});
            for (WorkOrder order : orders) {
                if (order.getBalance() > 0.009) {
                    model.addRow(new Object[]{
                        order.getOrderId(),
                        order.getCustomerName(),
                        DisplayLabels.orderStatusToSpanish(order.getStatus()),
                        String.format(Locale.US, "$%.2f", order.getTotal()),
                        String.format(Locale.US, "$%.2f", order.getPaidAmount()),
                        String.format(Locale.US, "$%.2f", order.getBalance()),
                        order.getDate(),
                        "Vista Previa · PDF"
                    });
                }
            }
            tblData.setModel(model);
        } else if (NAME_CASH.equals(selectedType)) {
            DefaultTableModel model = readOnlyModel(new Object[]{"ID", "Tipo", "Monto", "Método", "Concepto", "Fecha", "Acciones"});
            for (CashMovement movement : movements) {
                model.addRow(new Object[]{
                    movement.getMovementId(),
                    DisplayLabels.movementTypeToSpanish(movement.getType()),
                    String.format(Locale.US, "$%.2f", movement.getAmount()),
                    DisplayLabels.paymentMethodToSpanish(movement.getPaymentMethod()),
                    movement.getReason(), movement.getDate(), "Vista Previa · PDF"
                });
            }
            tblData.setModel(model);
        } else if (NAME_CUSTOMERS.equals(selectedType)) {
            DefaultTableModel model = readOnlyModel(new Object[]{"ID", "Nombre", "Teléfono", "Cédula / RUC", "Dirección", "F. Nacimiento", "Acciones"});
            for (Customer customer : customerController.findAll()) {
                model.addRow(new Object[]{customer.getCustomerId(), customer.getName(), customer.getPhone(), customer.getIdNumber(), customer.getAddress(), customer.getBirthDate(), "Vista Previa · PDF"});
            }
            tblData.setModel(model);
        } else {
            DefaultTableModel model = readOnlyModel(new Object[]{"ID", "Nombre", "Tipo", "Categoría", "Precio", "Acciones"});
            for (CatalogItem item : catalogController.findAll()) {
                model.addRow(new Object[]{
                    item.getId(), item.getName(), DisplayLabels.itemTypeToSpanish(item.getItemType()),
                    item.getCategoryName(), String.format(Locale.US, "$%.2f", item.getPrice()), "Vista Previa · PDF"
                });
            }
            tblData.setModel(model);
        }
        configureActionColumnWidth();
        UiHelper.showInfoStatus(lblStatus, "Pase el cursor sobre cualquier fila y haga clic en 'Vista Previa' o 'PDF' para el registro individual.");
    }

    private void configureActionColumnWidth() {
        int colCount = tblData.getColumnCount();
        if (colCount > 0 && TableStyle.isActionHeader(tblData.getColumnName(colCount - 1))) {
            TableColumn actionCol = tblData.getColumnModel().getColumn(colCount - 1);
            actionCol.setMinWidth(168);
            actionCol.setPreferredWidth(176);
            actionCol.setMaxWidth(210);
        }
    }

    private void openSingleItemPreview(int row) {
        String selectedType = String.valueOf(cmbReportType.getSelectedItem());
        String recordId = String.valueOf(tblData.getValueAt(row, 0));
        String userDisplay = PdfReportGenerator.currentUserDisplay();

        if (NAME_ORDERS.equals(selectedType) || NAME_RECEIVABLES.equals(selectedType)) {
            WorkOrder order = orderController.findById(recordId);
            if (order == null) {
                UiHelper.showError(this, lblStatus, "No se encontró la orden " + recordId + ".");
                return;
            }
            Customer customer = findCustomerByName(order.getCustomerName());
            String html = PdfReportGenerator.buildWorkOrderPreviewHtml(order, customer, userDisplay);
            FrmReportPreview.showPreview(
                    this,
                    "Vista Previa Individual - Orden " + order.getOrderId(),
                    html,
                    previewStatus -> {
                        PdfReportGenerator.promptAndSavePdf(
                                this,
                                previewStatus,
                                "comprobante_orden_" + order.getOrderId() + ".pdf",
                                path -> PdfReportGenerator.exportWorkOrderPdf(order, customer, userDisplay, path));
                        UiHelper.showSuccess(lblStatus, previewStatus.getText());
                    });
            return;
        }

        if (NAME_CASH.equals(selectedType)) {
            CashMovement movement = movementController.findById(recordId);
            if (movement == null) {
                UiHelper.showError(this, lblStatus, "No se encontró el movimiento " + recordId + ".");
                return;
            }
            String html = PdfReportGenerator.buildCashMovementPreviewHtml(movement, userDisplay);
            FrmReportPreview.showPreview(
                    this,
                    "Vista Previa Individual - Movimiento " + movement.getMovementId(),
                    html,
                    previewStatus -> {
                        PdfReportGenerator.promptAndSavePdf(
                                this,
                                previewStatus,
                                "comprobante_caja_" + movement.getMovementId() + ".pdf",
                                path -> PdfReportGenerator.exportCashMovementPdf(movement, userDisplay, path));
                        UiHelper.showSuccess(lblStatus, previewStatus.getText());
                    });
            return;
        }

        List<String> headers = extractHeaders();
        List<String> rowValues = extractRowValues(row);
        String html = PdfReportGenerator.buildSingleRowPreviewHtml(selectedType, headers, rowValues, userDisplay);
        FrmReportPreview.showPreview(
                this,
                "Vista Previa Individual - " + recordId,
                html,
                previewStatus -> {
                    PdfReportGenerator.promptAndSavePdf(
                            this,
                            previewStatus,
                            "ficha_" + sanitizeFilePart(selectedType) + "_" + sanitizeFilePart(recordId) + ".pdf",
                            path -> PdfReportGenerator.exportSingleRowPdf(selectedType, headers, rowValues, userDisplay, path));
                    UiHelper.showSuccess(lblStatus, previewStatus.getText());
                });
    }

    private void downloadSingleItemPdf(int row) {
        String selectedType = String.valueOf(cmbReportType.getSelectedItem());
        String recordId = String.valueOf(tblData.getValueAt(row, 0));
        String userDisplay = PdfReportGenerator.currentUserDisplay();

        if (NAME_ORDERS.equals(selectedType) || NAME_RECEIVABLES.equals(selectedType)) {
            WorkOrder order = orderController.findById(recordId);
            if (order == null) {
                UiHelper.showError(this, lblStatus, "No se encontró la orden " + recordId + ".");
                return;
            }
            Customer customer = findCustomerByName(order.getCustomerName());
            PdfReportGenerator.promptAndSavePdf(
                    this,
                    lblStatus,
                    "comprobante_orden_" + order.getOrderId() + ".pdf",
                    path -> PdfReportGenerator.exportWorkOrderPdf(order, customer, userDisplay, path));
            return;
        }

        if (NAME_CASH.equals(selectedType)) {
            CashMovement movement = movementController.findById(recordId);
            if (movement == null) {
                UiHelper.showError(this, lblStatus, "No se encontró el movimiento " + recordId + ".");
                return;
            }
            PdfReportGenerator.promptAndSavePdf(
                    this,
                    lblStatus,
                    "comprobante_caja_" + movement.getMovementId() + ".pdf",
                    path -> PdfReportGenerator.exportCashMovementPdf(movement, userDisplay, path));
            return;
        }

        List<String> headers = extractHeaders();
        List<String> rowValues = extractRowValues(row);
        PdfReportGenerator.promptAndSavePdf(
                this,
                lblStatus,
                "ficha_" + sanitizeFilePart(selectedType) + "_" + sanitizeFilePart(recordId) + ".pdf",
                path -> PdfReportGenerator.exportSingleRowPdf(selectedType, headers, rowValues, userDisplay, path));
    }

    private Customer findCustomerByName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        for (Customer c : customerController.findAll()) {
            if (name.equalsIgnoreCase(c.getName())) {
                return c;
            }
        }
        return null;
    }

    private List<String> extractHeaders() {
        List<String> headers = new ArrayList<>();
        for (int c = 0; c < tblData.getColumnCount(); c++) {
            headers.add(tblData.getColumnName(c));
        }
        return headers;
    }

    private List<String> extractRowValues(int row) {
        List<String> values = new ArrayList<>();
        for (int c = 0; c < tblData.getColumnCount(); c++) {
            Object v = tblData.getValueAt(row, c);
            values.add(v == null ? "" : v.toString());
        }
        return values;
    }

    private String sanitizeFilePart(String value) {
        if (value == null) {
            return "item";
        }
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
    }

    private DefaultTableModel readOnlyModel(Object[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void exportPdf() {
        String period = String.valueOf(cmbPeriod.getSelectedItem());
        List<WorkOrder> orders;
        List<CashMovement> movements;
        String startStr = null;
        String endStr = null;
        if ("Todos".equals(period)) {
            orders = orderController.findAll();
            movements = movementController.findAll();
        } else {
            LocalDate[] range = MoneyUtils.resolvePeriodRange(period, LocalDate.now());
            orders = orderController.findByDateRange(range[0], range[1]);
            movements = movementController.findByDateRange(range[0], range[1]);
            startStr = range[0].toString();
            endStr = range[1].toString();
        }
        String finalStart = startStr;
        String finalEnd = endStr;
        String userDisplay = PdfReportGenerator.currentUserDisplay();
        String title = String.valueOf(cmbReportType.getSelectedItem());
        String subtitle = "Período: " + period + (finalStart != null ? " (" + finalStart + " a " + finalEnd + ")" : "") + " · Generado por: " + userDisplay;
        String html = PdfReportGenerator.buildJTablePreviewHtml(
                "Reporte de " + title,
                subtitle,
                tblData,
                List.of(
                        new String[]{"Resumen", lblSummary.getText()},
                        new String[]{"Registros", String.valueOf(tblData.getRowCount())}));

        FrmReportPreview.showPreview(
                this,
                "Vista Previa - " + title,
                html,
                previewStatus -> {
                    if (NAME_ORDERS.equals(title)) {
                        PdfReportGenerator.promptAndSavePdf(this, previewStatus, "reporte_ordenes_flowdesk.pdf", path ->
                                PdfReportGenerator.exportWorkOrdersReportPdf(orders, period, finalStart, finalEnd, userDisplay, path));
                    } else if (NAME_CASH.equals(title)) {
                        PdfReportGenerator.promptAndSavePdf(this, previewStatus, "reporte_caja_flowdesk.pdf", path ->
                                PdfReportGenerator.exportCashMovementsReportPdf(movements, period, finalStart, finalEnd, userDisplay, path));
                    } else {
                        List<String[]> summaryRows = new ArrayList<>();
                        if (NAME_RECEIVABLES.equals(title)) {
                            summaryRows.add(new String[]{"CUENTAS PENDIENTES", String.valueOf(tblData.getRowCount())});
                            summaryRows.add(new String[]{"SALDO POR COBRAR", String.format(Locale.US, "$%.2f", orderController.getTotalPendingBalance(orders))});
                        } else {
                            summaryRows.add(new String[]{"TOTAL REGISTROS", String.valueOf(tblData.getRowCount())});
                        }
                        PdfReportGenerator.exportJTablePdf(
                                this,
                                previewStatus,
                                tblData,
                                "Reporte de " + title,
                                period,
                                finalStart,
                                finalEnd,
                                summaryRows,
                                "reporte_" + sanitizeFilePart(title) + ".pdf");
                    }
                    UiHelper.showSuccess(lblStatus, previewStatus.getText());
                });
    }

    private void exportCsv() {
        String title = sanitizeFilePart(String.valueOf(cmbReportType.getSelectedItem()));
        Path downloadsDir = UiHelper.resolveDownloadsDirectory();
        Path file = UiHelper.resolveUniqueFile(downloadsDir, "reporte_" + title + ".csv");
        List<Integer> exportCols = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < tblData.getColumnCount(); c++) {
            if (!TableStyle.isActionHeader(tblData.getColumnName(c))) {
                if (!exportCols.isEmpty()) {
                    sb.append(",");
                }
                sb.append('"').append(tblData.getColumnName(c)).append('"');
                exportCols.add(c);
            }
        }
        sb.append("\n");
        for (int r = 0; r < tblData.getRowCount(); r++) {
            for (int i = 0; i < exportCols.size(); i++) {
                if (i > 0) {
                    sb.append(",");
                }
                Object value = tblData.getValueAt(r, exportCols.get(i));
                sb.append('"').append(value == null ? "" : value.toString().replace('"', ' ')).append('"');
            }
            sb.append("\n");
        }
        try {
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
            UiHelper.showSuccess(lblStatus, "CSV guardado en Descargas: " + file.getFileName());
            UiHelper.showInfoDialog(
                    this,
                    "Archivo CSV guardado en Descargas",
                    "El archivo se guardó automáticamente en su carpeta de Descargas:\n" + file.toAbsolutePath());
        } catch (IOException ex) {
            UiHelper.showError(this, lblStatus, "No se pudo guardar el archivo CSV.");
        }
    }

    //GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnCsv;
    private javax.swing.JButton btnItemPdf;
    private javax.swing.JButton btnItemPreview;
    private javax.swing.JButton btnPdf;
    private javax.swing.JButton btnPrint;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JComboBox<String> cmbPeriod;
    private javax.swing.JComboBox<String> cmbReportType;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblProfileInfo;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSummary;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblType;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlBlack;
    private javax.swing.JPanel pnlCmyk;
    private javax.swing.JPanel pnlCyan;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMagenta;
    private javax.swing.JPanel pnlSummary;
    private javax.swing.JPanel pnlYellow;
    private javax.swing.JTable tblData;
    //GEN-END:variables
}
