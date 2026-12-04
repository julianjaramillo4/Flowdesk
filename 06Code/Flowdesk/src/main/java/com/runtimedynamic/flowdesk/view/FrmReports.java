package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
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
import java.awt.Dimension;
import java.awt.print.PrinterException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.table.DefaultTableModel;

public class FrmReports extends javax.swing.JFrame {

    private final CustomerController customerController = new CustomerController();
    private final OrderController orderController = new OrderController();
    private final MovementController movementController = new MovementController();
    private final CatalogController catalogController = new CatalogController();

    public FrmReports() {
        initComponents();
        UiHelper.setWindowIcon(this);
        setMinimumSize(new Dimension(920, 580));
        setSize(980, 640);
        setLocationRelativeTo(null);
        TableStyle.apply(tblData);
        UiHelper.styleActionButtons(btnRefresh, btnPdf, btnGenerateReport, btnPrint, btnCsv, btnClose);
        User current = AuthController.getCurrentUser();
        if (current != null) {
            lblProfileInfo.setText("Perfil activo: " + AuthController.toRoleLabel(current.getRole()) + " · " + current.getUsername());
        }
        loadReport();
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
        btnGenerateReport = new javax.swing.JButton();
        btnPrint = new javax.swing.JButton();
        btnCsv = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Reportes - FlowDesk");

        pnlHeader.setBackground(new java.awt.Color(11, 74, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 19));
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Reportes y Resumen General");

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

        btnPdf.setBackground(new java.awt.Color(200, 30, 120));
        btnPdf.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnPdf.setForeground(new java.awt.Color(255, 255, 255));
        btnPdf.setText("Exportar PDF");
        btnPdf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPdfActionPerformed(evt);
            }
        });

        btnGenerateReport.setBackground(new java.awt.Color(11, 74, 111));
        btnGenerateReport.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnGenerateReport.setForeground(new java.awt.Color(255, 255, 255));
        btnGenerateReport.setText("Generar Reportes");
        btnGenerateReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerateReportActionPerformed(evt);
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
                        .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlActionsLayout.createSequentialGroup()
                        .addComponent(btnPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnGenerateReport, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCsv, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(btnGenerateReport, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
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
        loadReport();
    }//GEN-LAST:event_cmbReportTypeActionPerformed

    private void cmbPeriodActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPeriodActionPerformed
        loadReport();
    }//GEN-LAST:event_cmbPeriodActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        loadReport();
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

    private void btnPdfActionPerformed(java.awt.event.ActionEvent evt) {
        exportPdf();
    }

    private void btnGenerateReportActionPerformed(java.awt.event.ActionEvent evt) {
        new FrmGenerateReport().setVisible(true);
    }

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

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

        int selected = cmbReportType.getSelectedIndex();
        if (selected == 0) {
            DefaultTableModel model = readOnlyModel(new Object[]{"ID", "Cliente", "Producto / Servicio", "Cant.", "Total", "Saldo", "Estado", "Fecha"});
            for (WorkOrder order : orders) {
                model.addRow(new Object[]{
                    order.getOrderId(), order.getCustomerName(), order.getItemsSummary(), order.getQuantity(),
                    String.format(Locale.US, "$%.2f", order.getTotal()),
                    String.format(Locale.US, "$%.2f", order.getBalance()),
                    DisplayLabels.orderStatusToSpanish(order.getStatus()), order.getDate()
                });
            }
            tblData.setModel(model);
        } else if (selected == 1) {
            DefaultTableModel model = readOnlyModel(new Object[]{"ID Orden", "Cliente", "Estado", "Total", "Pagado", "Saldo Pendiente", "Fecha"});
            for (WorkOrder order : orders) {
                if (order.getBalance() > 0.009) {
                    model.addRow(new Object[]{
                        order.getOrderId(),
                        order.getCustomerName(),
                        DisplayLabels.orderStatusToSpanish(order.getStatus()),
                        String.format(Locale.US, "$%.2f", order.getTotal()),
                        String.format(Locale.US, "$%.2f", order.getPaidAmount()),
                        String.format(Locale.US, "$%.2f", order.getBalance()),
                        order.getDate()
                    });
                }
            }
            tblData.setModel(model);
        } else if (selected == 2) {
            DefaultTableModel model = readOnlyModel(new Object[]{"ID", "Tipo", "Monto", "Método", "Concepto", "Fecha"});
            for (CashMovement movement : movements) {
                model.addRow(new Object[]{
                    movement.getMovementId(),
                    DisplayLabels.movementTypeToSpanish(movement.getType()),
                    String.format(Locale.US, "$%.2f", movement.getAmount()),
                    DisplayLabels.paymentMethodToSpanish(movement.getPaymentMethod()),
                    movement.getReason(), movement.getDate()
                });
            }
            tblData.setModel(model);
        } else if (selected == 3) {
            DefaultTableModel model = readOnlyModel(new Object[]{"ID", "Nombre", "Teléfono", "Cédula / RUC", "Dirección", "F. Nacimiento"});
            for (Customer customer : customerController.findAll()) {
                model.addRow(new Object[]{customer.getCustomerId(), customer.getName(), customer.getPhone(), customer.getIdNumber(), customer.getAddress(), customer.getBirthDate()});
            }
            tblData.setModel(model);
        } else {
            DefaultTableModel model = readOnlyModel(new Object[]{"ID", "Nombre", "Tipo", "Categoría", "Precio"});
            for (CatalogItem item : catalogController.findAll()) {
                model.addRow(new Object[]{
                    item.getId(), item.getName(), DisplayLabels.itemTypeToSpanish(item.getItemType()),
                    item.getCategoryName(), String.format(Locale.US, "$%.2f", item.getPrice())
                });
            }
            tblData.setModel(model);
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
        int selected = cmbReportType.getSelectedIndex();

        if (selected == 0) {
            PdfReportGenerator.promptAndSavePdf(this, lblStatus, "reporte_ordenes_flowdesk.pdf", path ->
                    PdfReportGenerator.exportWorkOrdersReportPdf(orders, period, finalStart, finalEnd, userDisplay, path));
        } else if (selected == 2) {
            PdfReportGenerator.promptAndSavePdf(this, lblStatus, "reporte_caja_flowdesk.pdf", path ->
                    PdfReportGenerator.exportCashMovementsReportPdf(movements, period, finalStart, finalEnd, userDisplay, path));
        } else {
            String title = String.valueOf(cmbReportType.getSelectedItem());
            List<String[]> summaryRows = new ArrayList<>();
            if (selected == 1) {
                summaryRows.add(new String[]{"CUENTAS PENDIENTES", String.valueOf(tblData.getRowCount())});
                summaryRows.add(new String[]{"SALDO POR COBRAR", String.format(Locale.US, "$%.2f", orderController.getTotalPendingBalance(orders))});
            } else {
                summaryRows.add(new String[]{"TOTAL REGISTROS", String.valueOf(tblData.getRowCount())});
            }
            PdfReportGenerator.exportJTablePdf(
                    this,
                    lblStatus,
                    tblData,
                    "Reporte de " + title,
                    period,
                    finalStart,
                    finalEnd,
                    summaryRows,
                    "reporte_" + title.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_") + ".pdf");
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("reporte_flowdesk.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path file = chooser.getSelectedFile().toPath();
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < tblData.getColumnCount(); c++) {
            if (c > 0) sb.append(",");
            sb.append('"').append(tblData.getColumnName(c)).append('"');
        }
        sb.append("\n");
        for (int r = 0; r < tblData.getRowCount(); r++) {
            for (int c = 0; c < tblData.getColumnCount(); c++) {
                if (c > 0) sb.append(",");
                Object value = tblData.getValueAt(r, c);
                sb.append('"').append(value == null ? "" : value.toString().replace('"', ' ')).append('"');
            }
            sb.append("\n");
        }
        try {
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
            UiHelper.showSuccess(lblStatus, "Archivo exportado correctamente: " + file.getFileName());
        } catch (IOException ex) {
            UiHelper.showError(this, lblStatus, "No se pudo guardar el archivo CSV.");
        }
    }

    //GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnCsv;
    private javax.swing.JButton btnGenerateReport;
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
