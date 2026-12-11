package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.model.User;
import java.awt.Dimension;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.dao.MongoConnection;
import com.runtimedynamic.flowdesk.model.CashMovement;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.NavigationManager;
import com.runtimedynamic.flowdesk.utils.PdfReportGenerator;
import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class FrmPayments extends javax.swing.JFrame {

    private final MovementController controller = new MovementController();
    private final OrderController orderController = new OrderController();
    private boolean rowSelected = false;

    public FrmPayments() {
        initComponents();
        UiHelper.setWindowIcon(this);
        UiHelper.enableEscapeToClose(this);
        UiHelper.maximizeModuleWindow(this);
        TableStyle.apply(tblData);
        UiHelper.bindTableDeleteKey(tblData, btnDelete);
        UiHelper.styleActionButtons(btnCalendarMovementDate, btnSave, btnUpdate, btnDelete, btnClear, btnPayOrder, btnClose, btnSearch, btnShowAll, btnVoucher, btnExportPdf);
        btnVoucher.setToolTipText("Vista previa y PDF individual del movimiento de caja seleccionado");
        btnExportPdf.setToolTipText("Vista previa y PDF del listado actual de movimientos");
        btnClose.setToolTipText("Cerrar ventana (Esc)");
        UiHelper.setPlaceholder(txtSearch, "Escriba para buscar...", "Buscar registros en la tabla");
        User current = AuthController.getCurrentUser();
        if (current != null) {
            lblProfileInfo.setText("Perfil activo: " + AuthController.toRoleLabel(current.getRole()) + " · " + current.getUsername());
        }
        NavigationManager.attachModuleNavigation(this, pnlHeader, lblTitle, lblProfileInfo, btnClose);
        UiHelper.makeReadOnlyId(txtMovementId);
        UiHelper.setPlaceholder(txtAmount, "Ej: 25.50", "Monto positivo en dólares");
        UiHelper.setPlaceholder(txtReason, "Ej: Pago de orden WO-001", "Descripción breve del ingreso o egreso");
        UiHelper.setPlaceholder(txtMovementDate, "AAAA-MM-DD", "Use el botón Calendario o AAAA-MM-DD");
        UiHelper.attachChangeListener(this::updateButtonStates, txtAmount, txtReason, txtMovementDate);
        loadTable();
        txtMovementId.setText(controller.nextId());
        UiHelper.setFieldValue(txtMovementDate, LocalDate.now().toString());
        updateButtonStates();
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
        pnlData = new javax.swing.JPanel();
        lblMovementId = new javax.swing.JLabel();
        txtMovementId = new javax.swing.JTextField();
        lblType = new javax.swing.JLabel();
        cmbType = new javax.swing.JComboBox<>();
        lblAmount = new javax.swing.JLabel();
        txtAmount = new javax.swing.JTextField();
        lblMethod = new javax.swing.JLabel();
        cmbMethod = new javax.swing.JComboBox<>();
        lblReason = new javax.swing.JLabel();
        txtReason = new javax.swing.JTextField();
        lblMovementDate = new javax.swing.JLabel();
        txtMovementDate = new javax.swing.JTextField();
        btnCalendarMovementDate = new javax.swing.JButton();
        pnlButtons = new javax.swing.JPanel();
        btnSave = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnPayOrder = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        pnlSearch = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnShowAll = new javax.swing.JButton();
        btnVoucher = new javax.swing.JButton();
        btnExportPdf = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Caja y Pagos - FlowDesk");

        pnlHeader.setBackground(new java.awt.Color(11, 74, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 19));
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Gestión de Caja y Pagos");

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

        pnlData.setBackground(new java.awt.Color(255, 255, 255));

        lblMovementId.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblMovementId.setText("ID Movimiento:");
        lblType.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblType.setText("Tipo:");
        cmbType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ingreso", "Egreso" }));
        lblAmount.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblAmount.setText("Monto ($):");
        lblMethod.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblMethod.setText("Método de pago:");
        cmbMethod.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Efectivo", "Transferencia", "Tarjeta", "Depósito" }));
        lblReason.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblReason.setText("Concepto:");
        lblMovementDate.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblMovementDate.setText("Fecha:");
        btnCalendarMovementDate.setBackground(new java.awt.Color(27, 163, 220));
        btnCalendarMovementDate.setFont(new java.awt.Font("Segoe UI", 1, 11));
        btnCalendarMovementDate.setForeground(new java.awt.Color(255, 255, 255));
        btnCalendarMovementDate.setText("Calendario");
        btnCalendarMovementDate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCalendarMovementDateActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlDataLayout = new javax.swing.GroupLayout(pnlData);
        pnlData.setLayout(pnlDataLayout);
        pnlDataLayout.setHorizontalGroup(
            pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDataLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblMovementId)
                    .addComponent(lblAmount)
                    .addComponent(lblReason))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtMovementId, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtReason, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblType)
                    .addComponent(lblMethod)
                    .addComponent(lblMovementDate))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbType, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbMethod, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlDataLayout.createSequentialGroup()
                        .addComponent(txtMovementDate, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCalendarMovementDate, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        pnlDataLayout.setVerticalGroup(
            pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDataLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMovementId)
                    .addComponent(txtMovementId, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblType)
                    .addComponent(cmbType, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAmount)
                    .addComponent(txtAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMethod)
                    .addComponent(cmbMethod, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblReason)
                    .addComponent(txtReason, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMovementDate)
                    .addComponent(txtMovementDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCalendarMovementDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlButtons.setBackground(new java.awt.Color(244, 246, 249));

        btnSave.setBackground(new java.awt.Color(11, 74, 111));
        btnSave.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnSave.setForeground(new java.awt.Color(255, 255, 255));
        btnSave.setText("Guardar");
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });

        btnUpdate.setBackground(new java.awt.Color(27, 163, 220));
        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setText("Actualizar");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });

        btnDelete.setBackground(new java.awt.Color(198, 40, 40));
        btnDelete.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnDelete.setForeground(new java.awt.Color(255, 255, 255));
        btnDelete.setText("Eliminar");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        btnClear.setText("Limpiar");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });

        btnPayOrder.setBackground(new java.awt.Color(27, 115, 64));
        btnPayOrder.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnPayOrder.setForeground(new java.awt.Color(255, 255, 255));
        btnPayOrder.setText("Abonar a Orden");
        btnPayOrder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPayOrderActionPerformed(evt);
            }
        });

        btnClose.setText("Cerrar");
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });

        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblStatus.setForeground(new java.awt.Color(11, 74, 111));
        lblStatus.setText(" ");

        javax.swing.GroupLayout pnlButtonsLayout = new javax.swing.GroupLayout(pnlButtons);
        pnlButtons.setLayout(pnlButtonsLayout);
        pnlButtonsLayout.setHorizontalGroup(
            pnlButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlButtonsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlButtonsLayout.createSequentialGroup()
                        .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnPayOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        pnlButtonsLayout.setVerticalGroup(
            pnlButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlButtonsLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlButtonsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPayOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(6, Short.MAX_VALUE))
        );

        pnlSearch.setBackground(new java.awt.Color(255, 255, 255));

        lblSearch.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblSearch.setText("Buscar:");

        btnSearch.setText("Buscar");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });

        btnShowAll.setText("Ver todos");
        btnShowAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnShowAllActionPerformed(evt);
            }
        });

        btnVoucher.setBackground(new java.awt.Color(27, 115, 64));
        btnVoucher.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnVoucher.setForeground(new java.awt.Color(255, 255, 255));
        btnVoucher.setText("Comprobante Mov.");
        btnVoucher.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVoucherActionPerformed(evt);
            }
        });

        btnExportPdf.setBackground(new java.awt.Color(200, 30, 120));
        btnExportPdf.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnExportPdf.setForeground(new java.awt.Color(255, 255, 255));
        btnExportPdf.setText("PDF Listado");
        btnExportPdf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportPdfActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlSearchLayout = new javax.swing.GroupLayout(pnlSearch);
        pnlSearch.setLayout(pnlSearchLayout);
        pnlSearchLayout.setHorizontalGroup(
            pnlSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSearchLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblSearch)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnShowAll, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnVoucher, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnExportPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );
        pnlSearchLayout.setVerticalGroup(
            pnlSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSearchLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(pnlSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSearch)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnShowAll, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVoucher, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExportPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(6, Short.MAX_VALUE))
        );

        tblData.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDataMouseClicked(evt);
            }
        });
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
                    .addComponent(pnlData, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlButtons, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlSearch, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                .addComponent(pnlData, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(pnlButtons, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(pnlSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        try {
            controller.create(
                    txtMovementId.getText(),
                    String.valueOf(cmbType.getSelectedItem()),
                    UiHelper.getFieldValue(txtAmount),
                    String.valueOf(cmbMethod.getSelectedItem()),
                    UiHelper.getFieldValue(txtReason),
                    UiHelper.getFieldValue(txtMovementDate));
            clearForm();
            loadTable();
            String prefix = MongoConnection.getInstance().isConnected()
                    ? "Movimiento insertado en MongoDB correctamente."
                    : "Movimiento guardado correctamente.";
            UiHelper.showSuccess(lblStatus, String.format(Locale.US, "%s Saldo en caja: $%.2f", prefix, controller.getCashBalance()));
        } catch (RuntimeException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        try {
            controller.update(
                    txtMovementId.getText(),
                    String.valueOf(cmbType.getSelectedItem()),
                    UiHelper.getFieldValue(txtAmount),
                    String.valueOf(cmbMethod.getSelectedItem()),
                    UiHelper.getFieldValue(txtReason),
                    UiHelper.getFieldValue(txtMovementDate));
            clearForm();
            loadTable();
            UiHelper.showSuccess(lblStatus, String.format(Locale.US, "Movimiento actualizado correctamente. Saldo en caja: $%.2f", controller.getCashBalance()));
        } catch (RuntimeException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        if (!UiHelper.confirmDelete(this, "el movimiento de caja " + txtMovementId.getText())) {
            return;
        }
        try {
            controller.delete(txtMovementId.getText());
            clearForm();
            loadTable();
            UiHelper.showSuccess(lblStatus, String.format(Locale.US, "Movimiento eliminado correctamente. Saldo en caja: $%.2f", controller.getCashBalance()));
        } catch (RuntimeException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearForm();
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnPayOrderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPayOrderActionPerformed
        List<WorkOrder> pending = orderController.findPendingDebtOrders();
        if (pending.isEmpty()) {
            UiHelper.showInfoStatus(lblStatus, "No existen órdenes con saldo pendiente por cobrar.");
            return;
        }
        String[] options = new String[pending.size()];
        for (int i = 0; i < pending.size(); i++) {
            WorkOrder o = pending.get(i);
            options[i] = String.format(Locale.US, "%s · %s (Saldo: $%.2f)", o.getOrderId(), o.getCustomerName(), o.getBalance());
        }
        Object chosen = JOptionPane.showInputDialog(
                this,
                "Seleccione la orden a la que desea registrar un abono o pago total:",
                "Abonar a Orden de Trabajo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
        if (chosen == null) {
            return;
        }
        int selectedIndex = -1;
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(chosen)) {
                selectedIndex = i;
                break;
            }
        }
        if (selectedIndex < 0) {
            return;
        }
        WorkOrder target = pending.get(selectedIndex);
        String defaultAmount = UiHelper.getFieldValue(txtAmount).isEmpty()
                ? String.format(Locale.US, "%.2f", target.getBalance())
                : UiHelper.getFieldValue(txtAmount);
        String amountInput = JOptionPane.showInputDialog(
                this,
                String.format(Locale.US, "Orden %s (%s)\nTotal: $%.2f · Saldo pendiente: $%.2f\nMétodo seleccionado: %s\n\nIngrese el monto a abonar ($):",
                        target.getOrderId(), target.getCustomerName(), target.getTotal(), target.getBalance(), cmbMethod.getSelectedItem()),
                defaultAmount);
        if (amountInput == null) {
            return;
        }
        try {
            orderController.registerPayment(
                    target.getOrderId(),
                    amountInput,
                    String.valueOf(cmbMethod.getSelectedItem()),
                    UiHelper.getFieldValue(txtMovementDate));
            clearForm();
            loadTable();
            WorkOrder refreshed = orderController.findById(target.getOrderId());
            double remaining = refreshed == null ? 0.0 : refreshed.getBalance();
            UiHelper.showSuccess(lblStatus, String.format(Locale.US, "Abono registrado a %s. Nuevo saldo orden: $%.2f · Caja: $%.2f",
                    target.getOrderId(), remaining, controller.getCashBalance()));
        } catch (IllegalArgumentException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }//GEN-LAST:event_btnPayOrderActionPerformed

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        String q = UiHelper.getFieldValue(txtSearch);
        List<CashMovement> matches = controller.search(q);
        fillTable(matches);
        if (matches.isEmpty()) {
            UiHelper.showInfoStatus(lblStatus, "No se encontraron movimientos para \"" + q + "\".");
        } else {
            UiHelper.showInfoStatus(lblStatus, "Se encontraron " + matches.size() + " movimientos.");
        }
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnShowAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllActionPerformed
        UiHelper.clearField(txtSearch);
        MongoConnection.invalidateAllCaches();
        loadTable();
    }//GEN-LAST:event_btnShowAllActionPerformed

    private void btnVoucherActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVoucherActionPerformed
        CashMovement selectedMovement = rowSelected ? controller.findById(txtMovementId.getText()) : null;
        if (selectedMovement == null) {
            UiHelper.showInfoStatus(lblStatus, "Seleccione un movimiento en la tabla para generar su comprobante individual.");
            return;
        }
        String userDisplay = PdfReportGenerator.currentUserDisplay();
        String html = PdfReportGenerator.buildCashMovementPreviewHtml(selectedMovement, userDisplay);
        FrmReportPreview.showPreview(
                this,
                "Comprobante Individual - Movimiento " + selectedMovement.getMovementId(),
                html,
                previewStatus -> {
                    PdfReportGenerator.promptAndSavePdf(
                            this,
                            previewStatus,
                            "comprobante_movimiento_" + selectedMovement.getMovementId() + ".pdf",
                            path -> PdfReportGenerator.exportCashMovementPdf(selectedMovement, userDisplay, path));
                    UiHelper.showSuccess(lblStatus, previewStatus.getText());
                });
    }//GEN-LAST:event_btnVoucherActionPerformed

    private void btnExportPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportPdfActionPerformed
        String query = UiHelper.getFieldValue(txtSearch);
        List<CashMovement> movements = query.isEmpty() ? controller.findAll() : controller.search(query);
        String label = query.isEmpty() ? "Listado general" : "Búsqueda: " + query;
        String userDisplay = PdfReportGenerator.currentUserDisplay();
        double income = controller.getTotalIncome(movements);
        double expense = controller.getTotalExpense(movements);
        double balance = controller.getBalance(movements);
        String html = PdfReportGenerator.buildJTablePreviewHtml(
                "Listado de Movimientos de Caja",
                label + " · Generado por: " + userDisplay,
                tblData,
                List.of(
                        new String[]{"Total Movimientos", String.valueOf(movements.size())},
                        new String[]{"Total Ingresos", String.format(Locale.US, "$%.2f", income)},
                        new String[]{"Total Egresos", String.format(Locale.US, "$%.2f", expense)},
                        new String[]{"Balance Neto", String.format(Locale.US, "$%.2f", balance)}));
        FrmReportPreview.showPreview(
                this,
                "Vista Previa - Movimientos de Caja",
                html,
                previewStatus -> {
                    PdfReportGenerator.promptAndSavePdf(
                            this,
                            previewStatus,
                            "reporte_caja_flowdesk.pdf",
                            path -> PdfReportGenerator.exportCashMovementsReportPdf(movements, label, null, null, userDisplay, path));
                    UiHelper.showSuccess(lblStatus, previewStatus.getText());
                });
    }//GEN-LAST:event_btnExportPdfActionPerformed

    private void tblDataMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDataMouseClicked
        int row = tblData.getSelectedRow();
        if (row >= 0) {
            rowSelected = true;
            txtMovementId.setText(String.valueOf(tblData.getValueAt(row, 0)));
            cmbType.setSelectedItem(String.valueOf(tblData.getValueAt(row, 1)));
            UiHelper.setFieldValue(txtAmount, String.valueOf(tblData.getValueAt(row, 2)).replace("$", ""));
            cmbMethod.setSelectedItem(String.valueOf(tblData.getValueAt(row, 3)));
            UiHelper.setFieldValue(txtReason, String.valueOf(tblData.getValueAt(row, 4)));
            UiHelper.setFieldValue(txtMovementDate, String.valueOf(tblData.getValueAt(row, 5)));
            UiHelper.showInfoStatus(lblStatus, "Movimiento " + txtMovementId.getText() + " seleccionado.");
            updateButtonStates();
        }
    }//GEN-LAST:event_tblDataMouseClicked

    private void btnCalendarMovementDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalendarMovementDateActionPerformed
        String picked = FrmDatePicker.pickDate(this, UiHelper.getFieldValue(txtMovementDate));
        if (picked != null) {
            UiHelper.setFieldValue(txtMovementDate, picked);
        }
    }//GEN-LAST:event_btnCalendarMovementDateActionPerformed

    private void updateButtonStates() {
        boolean hasRequired = !UiHelper.getFieldValue(txtAmount).isEmpty()
                && !UiHelper.getFieldValue(txtReason).isEmpty();
        btnSave.setEnabled(!rowSelected && hasRequired);
        btnUpdate.setEnabled(rowSelected && hasRequired);
        btnDelete.setEnabled(rowSelected && AuthController.canDeleteRecords());
        btnVoucher.setEnabled(rowSelected);
    }

    private void clearForm() {
        rowSelected = false;
        tblData.clearSelection();
        txtMovementId.setText(controller.nextId());
        UiHelper.clearField(txtAmount);
        UiHelper.clearField(txtReason);
        UiHelper.setFieldValue(txtMovementDate, LocalDate.now().toString());
        cmbType.setSelectedIndex(0);
        cmbMethod.setSelectedIndex(0);
        UiHelper.showInfoStatus(lblStatus, String.format(Locale.US, "Saldo actual en caja: $%.2f", controller.getCashBalance()));
        updateButtonStates();
    }

    private void loadTable() {
        String query = UiHelper.getFieldValue(txtSearch);
        fillTable(query.isEmpty() ? controller.findAll() : controller.search(query));
        UiHelper.showInfoStatus(lblStatus, String.format(Locale.US, "Saldo actual en caja: $%.2f", controller.getCashBalance()));
    }

    private void fillTable(List<CashMovement> list) {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Tipo", "Monto", "Método", "Concepto", "Fecha"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (CashMovement movement : list) {
            model.addRow(new Object[]{
                movement.getMovementId(),
                DisplayLabels.movementTypeToSpanish(movement.getType()),
                String.format(Locale.US, "$%.2f", movement.getAmount()),
                DisplayLabels.paymentMethodToSpanish(movement.getPaymentMethod()),
                movement.getReason(),
                movement.getDate()
            });
        }
        tblData.setModel(model);
        tblData.revalidate();
        tblData.repaint();
    }

    //GEN-BEGIN:variables
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnExportPdf;
    private javax.swing.JButton btnPayOrder;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnShowAll;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnVoucher;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblProfileInfo;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBlack;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlCmyk;
    private javax.swing.JPanel pnlCyan;
    private javax.swing.JPanel pnlData;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMagenta;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlYellow;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JButton btnCalendarMovementDate;
    private javax.swing.JComboBox<String> cmbMethod;
    private javax.swing.JComboBox<String> cmbType;
    private javax.swing.JLabel lblAmount;
    private javax.swing.JLabel lblMethod;
    private javax.swing.JLabel lblMovementDate;
    private javax.swing.JLabel lblMovementId;
    private javax.swing.JLabel lblReason;
    private javax.swing.JLabel lblType;
    private javax.swing.JTextField txtAmount;
    private javax.swing.JTextField txtMovementDate;
    private javax.swing.JTextField txtMovementId;
    private javax.swing.JTextField txtReason;
    //GEN-END:variables
}
