package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import com.runtimedynamic.flowdesk.model.Customer;
import com.runtimedynamic.flowdesk.model.OrderDetail;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import com.runtimedynamic.flowdesk.utils.PdfReportGenerator;
import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;

public class FrmQuoter extends javax.swing.JFrame {

    private final CustomerController customerController = new CustomerController();
    private final CatalogController catalogController = new CatalogController();
    private final OrderController orderController = new OrderController();
    private final List<CatalogItem> catalogItems = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<OrderDetail> quoteDetails = new ArrayList<>();

    public FrmQuoter() {
        initComponents();
        UiHelper.setWindowIcon(this);
        UiHelper.enableEscapeToClose(this);
        UiHelper.maximizeModuleWindow(this);
        TableStyle.apply(tblQuoteItems);
        UiHelper.makeReadOnlyId(txtQuoteCode);
        UiHelper.setPlaceholder(txtNotes, "Ej: Papel couché 300g, tiro y retiro, entrega en 48h", "Especificaciones técnicas para la proforma");
        UiHelper.styleActionButtons(btnAddItem, btnRemoveItem, btnPreviewProforma, btnExportPdf, btnConvertOrder, btnClearQuote, btnClose);
        btnPreviewProforma.setToolTipText("Ver proforma completa antes de imprimir o descargar");
        btnExportPdf.setToolTipText("Generar y guardar proforma PDF automáticamente en Descargas");
        btnConvertOrder.setToolTipText("Crear una Orden de Trabajo real en MongoDB con estos mismos ítems");
        btnClose.setToolTipText("Cerrar ventana (Esc)");

        User current = AuthController.getCurrentUser();
        if (current != null) {
            lblProfileInfo.setText("Perfil activo: " + AuthController.toRoleLabel(current.getRole()) + " · " + current.getUsername());
        }
        btnConvertOrder.setVisible(AuthController.canAccessOrders());
        txtQuoteCode.setText("PRO-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmm")));
        UiHelper.attachChangeListener(this::recalculateTotals, txtDiscountPercent);
        loadCatalogAndCustomers();
        refreshQuoteTable();
        recalculateTotals();
        UiHelper.showInfoStatus(lblStatus, "Agregue productos del catálogo para calcular automáticamente descuentos por volumen, IVA 15% y generar proforma PDF.");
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
        pnlConfig = new javax.swing.JPanel();
        lblQuoteCode = new javax.swing.JLabel();
        txtQuoteCode = new javax.swing.JTextField();
        lblCustomer = new javax.swing.JLabel();
        cmbCustomer = new javax.swing.JComboBox<>();
        lblValidity = new javax.swing.JLabel();
        txtValidityDays = new javax.swing.JTextField();
        lblItem = new javax.swing.JLabel();
        cmbItem = new javax.swing.JComboBox<>();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        lblUnitPrice = new javax.swing.JLabel();
        txtUnitPrice = new javax.swing.JTextField();
        btnAddItem = new javax.swing.JButton();
        btnRemoveItem = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblQuoteItems = new javax.swing.JTable();
        pnlTotals = new javax.swing.JPanel();
        chkAutoDiscount = new javax.swing.JCheckBox();
        lblDiscount = new javax.swing.JLabel();
        txtDiscountPercent = new javax.swing.JTextField();
        chkIncludeIva = new javax.swing.JCheckBox();
        lblNotes = new javax.swing.JLabel();
        txtNotes = new javax.swing.JTextField();
        lblBreakdown = new javax.swing.JLabel();
        lblGrandTotal = new javax.swing.JLabel();
        btnPreviewProforma = new javax.swing.JButton();
        btnExportPdf = new javax.swing.JButton();
        btnConvertOrder = new javax.swing.JButton();
        btnClearQuote = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Cotizador Rápido y Proformas - FlowDesk");

        pnlHeader.setBackground(new java.awt.Color(11, 74, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 19));
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Cotizador Rápido · Proforma Inteligente");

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

        pnlConfig.setBackground(new java.awt.Color(255, 255, 255));

        lblQuoteCode.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblQuoteCode.setText("N.° Proforma:");

        lblCustomer.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblCustomer.setText("Cliente:");

        cmbCustomer.setEditable(true);

        lblValidity.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblValidity.setText("Validez (días):");

        txtValidityDays.setText("15");

        lblItem.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblItem.setText("Catálogo:");

        cmbItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbItemActionPerformed(evt);
            }
        });

        lblQuantity.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblQuantity.setText("Cant.:");

        txtQuantity.setText("1");

        lblUnitPrice.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblUnitPrice.setText("P. Unit ($):");

        btnAddItem.setBackground(new java.awt.Color(11, 74, 111));
        btnAddItem.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnAddItem.setForeground(new java.awt.Color(255, 255, 255));
        btnAddItem.setText("Agregar Ítem");
        btnAddItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddItemActionPerformed(evt);
            }
        });

        btnRemoveItem.setBackground(new java.awt.Color(198, 40, 40));
        btnRemoveItem.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnRemoveItem.setForeground(new java.awt.Color(255, 255, 255));
        btnRemoveItem.setText("Quitar Ítem");
        btnRemoveItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveItemActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlConfigLayout = new javax.swing.GroupLayout(pnlConfig);
        pnlConfig.setLayout(pnlConfigLayout);
        pnlConfigLayout.setHorizontalGroup(
            pnlConfigLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlConfigLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlConfigLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlConfigLayout.createSequentialGroup()
                        .addComponent(lblQuoteCode)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtQuoteCode, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblCustomer)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbCustomer, 0, 280, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(lblValidity)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtValidityDays, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlConfigLayout.createSequentialGroup()
                        .addComponent(lblItem)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbItem, 0, 290, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(lblQuantity)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(lblUnitPrice)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtUnitPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(btnAddItem, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnRemoveItem, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(16, 16, 16))
        );
        pnlConfigLayout.setVerticalGroup(
            pnlConfigLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlConfigLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlConfigLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblQuoteCode)
                    .addComponent(txtQuoteCode, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCustomer)
                    .addComponent(cmbCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblValidity)
                    .addComponent(txtValidityDays, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlConfigLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblItem)
                    .addComponent(cmbItem, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblQuantity)
                    .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblUnitPrice)
                    .addComponent(txtUnitPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddItem, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRemoveItem, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(tblQuoteItems);

        pnlTotals.setBackground(new java.awt.Color(244, 246, 249));

        chkAutoDiscount.setFont(new java.awt.Font("Segoe UI", 1, 12));
        chkAutoDiscount.setSelected(true);
        chkAutoDiscount.setText("Descuento automático por volumen");
        chkAutoDiscount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkAutoDiscountActionPerformed(evt);
            }
        });

        lblDiscount.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblDiscount.setText("Desc. (%):");

        txtDiscountPercent.setText("0");

        chkIncludeIva.setFont(new java.awt.Font("Segoe UI", 1, 12));
        chkIncludeIva.setSelected(true);
        chkIncludeIva.setText("Incluir IVA 15%");
        chkIncludeIva.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkIncludeIvaActionPerformed(evt);
            }
        });

        lblNotes.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblNotes.setText("Notas:");

        lblBreakdown.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblBreakdown.setForeground(new java.awt.Color(11, 74, 111));
        lblBreakdown.setText("Subtotal: $0.00  |  Descuento: $0.00  |  IVA (15%): $0.00");

        lblGrandTotal.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblGrandTotal.setForeground(new java.awt.Color(200, 30, 120));
        lblGrandTotal.setText("TOTAL PROFORMA: $0.00");

        btnPreviewProforma.setBackground(new java.awt.Color(11, 74, 111));
        btnPreviewProforma.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnPreviewProforma.setForeground(new java.awt.Color(255, 255, 255));
        btnPreviewProforma.setText("Vista Previa Proforma");
        btnPreviewProforma.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPreviewProformaActionPerformed(evt);
            }
        });

        btnExportPdf.setBackground(new java.awt.Color(200, 30, 120));
        btnExportPdf.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnExportPdf.setForeground(new java.awt.Color(255, 255, 255));
        btnExportPdf.setText("Descargar Proforma PDF");
        btnExportPdf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportPdfActionPerformed(evt);
            }
        });

        btnConvertOrder.setBackground(new java.awt.Color(27, 115, 64));
        btnConvertOrder.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnConvertOrder.setForeground(new java.awt.Color(255, 255, 255));
        btnConvertOrder.setText("Convertir a Orden");
        btnConvertOrder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConvertOrderActionPerformed(evt);
            }
        });

        btnClearQuote.setText("Limpiar");
        btnClearQuote.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearQuoteActionPerformed(evt);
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

        javax.swing.GroupLayout pnlTotalsLayout = new javax.swing.GroupLayout(pnlTotals);
        pnlTotals.setLayout(pnlTotalsLayout);
        pnlTotalsLayout.setHorizontalGroup(
            pnlTotalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalsLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlTotalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTotalsLayout.createSequentialGroup()
                        .addComponent(chkAutoDiscount)
                        .addGap(16, 16, 16)
                        .addComponent(lblDiscount)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtDiscountPercent, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16)
                        .addComponent(chkIncludeIva)
                        .addGap(18, 18, 18)
                        .addComponent(lblNotes)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtNotes))
                    .addGroup(pnlTotalsLayout.createSequentialGroup()
                        .addComponent(lblBreakdown, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(lblGrandTotal))
                    .addGroup(pnlTotalsLayout.createSequentialGroup()
                        .addComponent(btnPreviewProforma, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnExportPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnConvertOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnClearQuote, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        pnlTotalsLayout.setVerticalGroup(
            pnlTotalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalsLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlTotalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chkAutoDiscount)
                    .addComponent(lblDiscount)
                    .addComponent(txtDiscountPercent, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkIncludeIva)
                    .addComponent(lblNotes)
                    .addComponent(txtNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlTotalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBreakdown)
                    .addComponent(lblGrandTotal))
                .addGap(10, 10, 10)
                .addGroup(pnlTotalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPreviewProforma, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExportPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnConvertOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClearQuote, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlCmyk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlConfig, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 920, Short.MAX_VALUE)
                    .addComponent(pnlTotals, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlCmyk, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlConfig, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(pnlTotals, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void cmbItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbItemActionPerformed
        syncSelectedCatalogPrice();
    }//GEN-LAST:event_cmbItemActionPerformed

    private void btnAddItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddItemActionPerformed
        addCurrentItem();
    }//GEN-LAST:event_btnAddItemActionPerformed

    private void btnRemoveItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveItemActionPerformed
        int row = tblQuoteItems.getSelectedRow();
        if (row < 0 || row >= quoteDetails.size()) {
            UiHelper.showWarning(lblStatus, "Seleccione un ítem en la tabla para quitarlo de la cotización.");
            return;
        }
        quoteDetails.remove(row);
        refreshQuoteTable();
        recalculateTotals();
        UiHelper.showSuccess(lblStatus, "Ítem retirado de la cotización.");
    }//GEN-LAST:event_btnRemoveItemActionPerformed

    private void chkAutoDiscountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkAutoDiscountActionPerformed
        txtDiscountPercent.setEditable(!chkAutoDiscount.isSelected());
        recalculateTotals();
    }//GEN-LAST:event_chkAutoDiscountActionPerformed

    private void chkIncludeIvaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkIncludeIvaActionPerformed
        recalculateTotals();
    }//GEN-LAST:event_chkIncludeIvaActionPerformed

    private void btnPreviewProformaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPreviewProformaActionPerformed
        openProformaPreview();
    }//GEN-LAST:event_btnPreviewProformaActionPerformed

    private void btnExportPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportPdfActionPerformed
        exportProformaPdf();
    }//GEN-LAST:event_btnExportPdfActionPerformed

    private void btnConvertOrderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConvertOrderActionPerformed
        convertQuoteToWorkOrder();
    }//GEN-LAST:event_btnConvertOrderActionPerformed

    private void btnClearQuoteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearQuoteActionPerformed
        quoteDetails.clear();
        txtQuantity.setText("1");
        UiHelper.clearField(txtNotes);
        txtQuoteCode.setText("PRO-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmm")));
        refreshQuoteTable();
        recalculateTotals();
        UiHelper.showInfoStatus(lblStatus, "Cotización reiniciada.");
    }//GEN-LAST:event_btnClearQuoteActionPerformed

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    private void loadCatalogAndCustomers() {
        customers.clear();
        customers.addAll(customerController.findAll());
        DefaultComboBoxModel<String> custModel = new DefaultComboBoxModel<>();
        for (Customer c : customers) {
            custModel.addElement(c.getName());
        }
        cmbCustomer.setModel(custModel);

        catalogItems.clear();
        catalogItems.addAll(catalogController.findAll());
        DefaultComboBoxModel<String> itemModel = new DefaultComboBoxModel<>();
        for (CatalogItem item : catalogItems) {
            itemModel.addElement(item.getId() + " - " + item.getName() + " ($" + String.format(Locale.US, "%.2f", item.getPrice()) + ")");
        }
        cmbItem.setModel(itemModel);
        syncSelectedCatalogPrice();
        txtDiscountPercent.setEditable(!chkAutoDiscount.isSelected());
    }

    private void syncSelectedCatalogPrice() {
        int idx = cmbItem.getSelectedIndex();
        if (idx >= 0 && idx < catalogItems.size()) {
            txtUnitPrice.setText(String.format(Locale.US, "%.2f", catalogItems.get(idx).getPrice()));
        }
    }

    private void addCurrentItem() {
        int idx = cmbItem.getSelectedIndex();
        if (idx < 0 || idx >= catalogItems.size()) {
            UiHelper.showError(this, lblStatus, "Seleccione un producto o servicio del catálogo.");
            return;
        }
        int qty;
        double price;
        try {
            qty = Integer.parseInt(txtQuantity.getText().trim());
            if (qty <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            UiHelper.showError(this, lblStatus, "Ingrese una cantidad entera mayor a 0.");
            return;
        }
        try {
            price = MoneyUtils.round(Double.parseDouble(txtUnitPrice.getText().trim().replace(",", ".")));
            if (price <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            UiHelper.showError(this, lblStatus, "Ingrese un precio unitario válido mayor a 0.");
            return;
        }

        CatalogItem item = catalogItems.get(idx);
        quoteDetails.add(new OrderDetail(item.getName(), qty, price));
        txtQuantity.setText("1");
        refreshQuoteTable();
        recalculateTotals();
        UiHelper.showSuccess(lblStatus, "Agregado: " + item.getName() + " (x" + qty + ").");
    }

    private void refreshQuoteTable() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Ítem", "Producto / Servicio", "Cant.", "P. Unit.", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (int i = 0; i < quoteDetails.size(); i++) {
            OrderDetail d = quoteDetails.get(i);
            model.addRow(new Object[]{
                String.format("IT-%02d", i + 1),
                d.getItemName(),
                d.getQuantity(),
                String.format(Locale.US, "$%.2f", d.getUnitPrice()),
                String.format(Locale.US, "$%.2f", d.calculateSubtotal())
            });
        }
        tblQuoteItems.setModel(model);
    }

    private QuoteCalculation calculateQuote() {
        double subtotal = 0.0;
        int totalUnits = 0;
        for (OrderDetail d : quoteDetails) {
            subtotal = MoneyUtils.add(subtotal, d.calculateSubtotal());
            totalUnits += d.getQuantity();
        }
        double discountPercent;
        if (chkAutoDiscount.isSelected()) {
            if (totalUnits >= 250) {
                discountPercent = 15.0;
            } else if (totalUnits >= 100) {
                discountPercent = 10.0;
            } else if (totalUnits >= 50) {
                discountPercent = 5.0;
            } else {
                discountPercent = 0.0;
            }
        } else {
            try {
                discountPercent = Double.parseDouble(txtDiscountPercent.getText().trim().replace(",", "."));
                discountPercent = Math.max(0.0, Math.min(50.0, discountPercent));
            } catch (NumberFormatException ex) {
                discountPercent = 0.0;
            }
        }
        double discountAmount = MoneyUtils.round(subtotal * (discountPercent / 100.0));
        double taxable = MoneyUtils.subtract(subtotal, discountAmount);
        boolean includeIva = chkIncludeIva.isSelected();
        double ivaAmount = includeIva ? MoneyUtils.round(taxable * 0.15) : 0.0;
        double grandTotal = MoneyUtils.add(taxable, ivaAmount);
        return new QuoteCalculation(subtotal, discountPercent, discountAmount, includeIva, ivaAmount, grandTotal, totalUnits);
    }

    private void recalculateTotals() {
        QuoteCalculation calc = calculateQuote();
        if (chkAutoDiscount.isSelected()) {
            String autoText = String.format(Locale.US, "%.0f", calc.discountPercent());
            if (!autoText.equals(txtDiscountPercent.getText())) {
                txtDiscountPercent.setText(autoText);
            }
        }
        String tierHint = chkAutoDiscount.isSelected()
                ? " (" + calc.totalUnits() + " uds · " + String.format(Locale.US, "%.0f%%", calc.discountPercent()) + ")"
                : "";
        lblBreakdown.setText(String.format(
                Locale.US,
                "Subtotal: $%.2f  |  Descuento%s: -$%.2f  |  %s: $%.2f",
                calc.subtotal(),
                tierHint,
                calc.discountAmount(),
                calc.includeIva() ? "IVA (15%)" : "IVA (0%)",
                calc.ivaAmount()));
        lblGrandTotal.setText(String.format(Locale.US, "TOTAL PROFORMA: $%.2f", calc.grandTotal()));
    }

    private int parseValidityDays() {
        try {
            int d = Integer.parseInt(txtValidityDays.getText().trim());
            return d > 0 ? d : 15;
        } catch (NumberFormatException ex) {
            return 15;
        }
    }

    private String resolveCustomerName() {
        Object val = cmbCustomer.getEditor() != null ? cmbCustomer.getEditor().getItem() : cmbCustomer.getSelectedItem();
        String name = val == null ? "" : val.toString().trim();
        return name.isEmpty() ? "Consumidor Final" : name;
    }

    private Customer findSelectedCustomer(String customerName) {
        for (Customer c : customers) {
            if (customerName.equalsIgnoreCase(c.getName())) {
                return c;
            }
        }
        return null;
    }

    private void openProformaPreview() {
        if (quoteDetails.isEmpty()) {
            UiHelper.showError(this, lblStatus, "Agregue al menos un ítem para generar la vista previa de la proforma.");
            return;
        }
        QuoteCalculation calc = calculateQuote();
        String customerName = resolveCustomerName();
        Customer cust = findSelectedCustomer(customerName);
        String idNum = cust != null ? cust.getIdNumber() : "";
        String phone = cust != null ? cust.getPhone() : "";
        int validity = parseValidityDays();
        String notes = UiHelper.getFieldValue(txtNotes);
        String userDisplay = PdfReportGenerator.currentUserDisplay();
        String quoteCode = txtQuoteCode.getText().trim();

        String html = PdfReportGenerator.buildQuoteProformaPreviewHtml(
                quoteCode, customerName, idNum, phone, quoteDetails,
                calc.subtotal(), calc.discountPercent(), calc.discountAmount(),
                calc.includeIva(), calc.ivaAmount(), calc.grandTotal(),
                validity, notes, userDisplay);

        FrmReportPreview.showPreview(
                this,
                "Vista Previa Proforma - " + quoteCode,
                html,
                previewStatus -> {
                    PdfReportGenerator.promptAndSavePdf(
                            this,
                            previewStatus,
                            "proforma_" + quoteCode.toLowerCase(Locale.ROOT) + ".pdf",
                            path -> PdfReportGenerator.exportQuoteProformaPdf(
                                    quoteCode, customerName, idNum, phone, quoteDetails,
                                    calc.subtotal(), calc.discountPercent(), calc.discountAmount(),
                                    calc.includeIva(), calc.ivaAmount(), calc.grandTotal(),
                                    validity, notes, userDisplay, path));
                    UiHelper.showSuccess(lblStatus, previewStatus.getText());
                });
    }

    private void exportProformaPdf() {
        if (quoteDetails.isEmpty()) {
            UiHelper.showError(this, lblStatus, "Agregue al menos un ítem antes de descargar la proforma PDF.");
            return;
        }
        QuoteCalculation calc = calculateQuote();
        String customerName = resolveCustomerName();
        Customer cust = findSelectedCustomer(customerName);
        String idNum = cust != null ? cust.getIdNumber() : "";
        String phone = cust != null ? cust.getPhone() : "";
        int validity = parseValidityDays();
        String notes = UiHelper.getFieldValue(txtNotes);
        String userDisplay = PdfReportGenerator.currentUserDisplay();
        String quoteCode = txtQuoteCode.getText().trim();

        PdfReportGenerator.promptAndSavePdf(
                this,
                lblStatus,
                "proforma_" + quoteCode.toLowerCase(Locale.ROOT) + ".pdf",
                path -> PdfReportGenerator.exportQuoteProformaPdf(
                        quoteCode, customerName, idNum, phone, quoteDetails,
                        calc.subtotal(), calc.discountPercent(), calc.discountAmount(),
                        calc.includeIva(), calc.ivaAmount(), calc.grandTotal(),
                        validity, notes, userDisplay, path));
    }

    private void convertQuoteToWorkOrder() {
        if (quoteDetails.isEmpty()) {
            UiHelper.showError(this, lblStatus, "Agregue al menos un ítem para convertir la cotización en orden de trabajo.");
            return;
        }
        QuoteCalculation calc = calculateQuote();
        String customerName = resolveCustomerName();
        boolean confirmed = UiHelper.confirmAction(
                this,
                "Convertir Proforma en Orden de Trabajo",
                "Se creará una orden real en MongoDB para " + customerName
                        + " por un total estimado de $" + String.format(Locale.US, "%.2f", calc.grandTotal())
                        + ".\n¿Desea confirmar y registrar esta orden ahora?",
                "Crear Orden");
        if (!confirmed) {
            return;
        }
        try {
            double factor = calc.subtotal() > 0.009 ? (calc.grandTotal() / calc.subtotal()) : 1.0;
            List<OrderDetail> orderLines = new ArrayList<>();
            for (OrderDetail d : quoteDetails) {
                double adjustedUnit = MoneyUtils.round(d.getUnitPrice() * factor);
                if (adjustedUnit <= 0.0) {
                    adjustedUnit = 0.01;
                }
                orderLines.add(new OrderDetail(d.getItemName(), d.getQuantity(), adjustedUnit));
            }
            String newOrderId = orderController.nextId();
            orderController.createWithDetails(
                    newOrderId,
                    customerName,
                    orderLines,
                    "",
                    "Pendiente",
                    LocalDate.now().toString(),
                    "Efectivo");
            UiHelper.showSuccess(lblStatus, "Proforma convertida en Orden de Trabajo " + newOrderId + " exitosamente.");
            UiHelper.showInfoDialog(
                    this,
                    "Orden de Trabajo Creada",
                    "La proforma " + txtQuoteCode.getText() + " fue convertida en la Orden de Trabajo "
                            + newOrderId + " para " + customerName + " y guardada en MongoDB.");
        } catch (Exception ex) {
            UiHelper.showError(this, lblStatus, "No se pudo convertir en orden: " + ex.getMessage());
        }
    }

    private record QuoteCalculation(
            double subtotal,
            double discountPercent,
            double discountAmount,
            boolean includeIva,
            double ivaAmount,
            double grandTotal,
            int totalUnits) {
    }

    //GEN-BEGIN:variables
    private javax.swing.JButton btnAddItem;
    private javax.swing.JButton btnClearQuote;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnConvertOrder;
    private javax.swing.JButton btnExportPdf;
    private javax.swing.JButton btnPreviewProforma;
    private javax.swing.JButton btnRemoveItem;
    private javax.swing.JCheckBox chkAutoDiscount;
    private javax.swing.JCheckBox chkIncludeIva;
    private javax.swing.JComboBox<String> cmbCustomer;
    private javax.swing.JComboBox<String> cmbItem;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBreakdown;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JLabel lblDiscount;
    private javax.swing.JLabel lblGrandTotal;
    private javax.swing.JLabel lblItem;
    private javax.swing.JLabel lblNotes;
    private javax.swing.JLabel lblProfileInfo;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblQuoteCode;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUnitPrice;
    private javax.swing.JLabel lblValidity;
    private javax.swing.JPanel pnlBlack;
    private javax.swing.JPanel pnlCmyk;
    private javax.swing.JPanel pnlConfig;
    private javax.swing.JPanel pnlCyan;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMagenta;
    private javax.swing.JPanel pnlTotals;
    private javax.swing.JPanel pnlYellow;
    private javax.swing.JTable tblQuoteItems;
    private javax.swing.JTextField txtDiscountPercent;
    private javax.swing.JTextField txtNotes;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JTextField txtQuoteCode;
    private javax.swing.JTextField txtUnitPrice;
    private javax.swing.JTextField txtValidityDays;
    //GEN-END:variables
}
