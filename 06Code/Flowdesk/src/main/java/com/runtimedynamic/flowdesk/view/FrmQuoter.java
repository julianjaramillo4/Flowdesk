package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.dao.AuditLogDAO;
import com.runtimedynamic.flowdesk.dao.MongoConnection;
import com.runtimedynamic.flowdesk.dao.QuoteDAO;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import com.runtimedynamic.flowdesk.model.Customer;
import com.runtimedynamic.flowdesk.model.OrderDetail;
import com.runtimedynamic.flowdesk.model.Quote;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import com.runtimedynamic.flowdesk.utils.NavigationManager;
import com.runtimedynamic.flowdesk.utils.PdfReportGenerator;
import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class FrmQuoter extends javax.swing.JFrame {

    private final CustomerController customerController = new CustomerController();
    private final CatalogController catalogController = new CatalogController();
    private final OrderController orderController = new OrderController();
    private final QuoteDAO quoteDAO = new QuoteDAO();
    private final List<CatalogItem> catalogItems = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<OrderDetail> quoteDetails = new ArrayList<>();
    private JTextField txtCustomerSearch;
    private JButton btnBrowseCustomers;
    private JPopupMenu customerSuggestionsPopup;
    private DefaultListModel<String> customerSuggestionsModel;
    private JList<String> lstCustomerSuggestions;
    private List<Customer> currentCustomerSuggestions = new ArrayList<>();
    private boolean updatingCustomerSearch = false;
    private String selectedCustomerName;
    private JTextField txtItemSearch;
    private JButton btnBrowseCatalog;
    private JPopupMenu itemSuggestionsPopup;
    private DefaultListModel<String> itemSuggestionsModel;
    private JList<String> lstItemSuggestions;
    private List<CatalogItem> currentItemSuggestions = new ArrayList<>();
    private boolean updatingItemSearch = false;
    private CatalogItem selectedCatalogItem;

    public FrmQuoter() {
        initComponents();
        initCustomerSearch();
        initCatalogSearch();
        UiHelper.setWindowIcon(this);
        UiHelper.enableEscapeToClose(this);
        UiHelper.maximizeModuleWindow(this);
        TableStyle.apply(tblQuoteItems);
        UiHelper.makeReadOnlyId(txtQuoteCode);
        UiHelper.setPlaceholder(txtNotes, "Ej: Papel couché 300g, tiro y retiro, entrega en 48h", "Especificaciones técnicas para la proforma");
        UiHelper.styleActionButtons(btnAddItem, btnRemoveItem, btnPreviewProforma, btnExportPdf, btnConvertOrder, btnClearQuote, btnClose);
        btnPreviewProforma.setToolTipText("Ver proforma completa antes de imprimir o descargar");
        btnExportPdf.setToolTipText("Generar y guardar proforma PDF en la ubicación que elija");
        btnConvertOrder.setToolTipText("Crear una Orden de Trabajo real en MongoDB con estos mismos ítems");
        btnClose.setToolTipText("Cerrar ventana (Esc)");

        User current = AuthController.getCurrentUser();
        if (current != null) {
            lblProfileInfo.setText("Perfil activo: " + AuthController.toRoleLabel(current.getRole()) + " · " + current.getUsername());
        }
        NavigationManager.attachModuleNavigation(this, pnlHeader, lblTitle, lblProfileInfo, btnClose);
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
        pnlCustomerWrap = new javax.swing.JPanel();
        lblValidity = new javax.swing.JLabel();
        txtValidityDays = new javax.swing.JTextField();
        lblItem = new javax.swing.JLabel();
        pnlItemWrap = new javax.swing.JPanel();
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

        pnlCustomerWrap.setOpaque(false);

        lblValidity.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblValidity.setText("Validez (días):");

        txtValidityDays.setText("15");

        lblItem.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblItem.setText("Catálogo:");

        pnlItemWrap.setOpaque(false);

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
                        .addComponent(pnlCustomerWrap, 0, 280, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(lblValidity)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtValidityDays, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlConfigLayout.createSequentialGroup()
                        .addComponent(lblItem)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(pnlItemWrap, 0, 290, Short.MAX_VALUE)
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
                    .addComponent(pnlCustomerWrap, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblValidity)
                    .addComponent(txtValidityDays, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlConfigLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblItem)
                    .addComponent(pnlItemWrap, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    private void btnAddItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddItemActionPerformed
        addCurrentItem();
    }//GEN-LAST:event_btnAddItemActionPerformed

    private void btnRemoveItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveItemActionPerformed
        int row = tblQuoteItems.getSelectedRow();
        if (row >= 0) {
            row = tblQuoteItems.convertRowIndexToModel(row);
        }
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
        selectedCustomerName = null;
        updatingCustomerSearch = true;
        UiHelper.clearField(txtCustomerSearch);
        updatingCustomerSearch = false;
        selectedCatalogItem = null;
        updatingItemSearch = true;
        UiHelper.clearField(txtItemSearch);
        updatingItemSearch = false;
        UiHelper.clearField(txtUnitPrice);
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

        catalogItems.clear();
        catalogItems.addAll(catalogController.findAll());
        txtDiscountPercent.setEditable(!chkAutoDiscount.isSelected());
    }

    private void addCurrentItem() {
        CatalogItem item = resolveSelectedCatalogItem();
        if (item == null) {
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

        quoteDetails.add(new OrderDetail(item.getName(), qty, price));
        txtQuantity.setText("1");
        selectedCatalogItem = null;
        updatingItemSearch = true;
        UiHelper.clearField(txtItemSearch);
        updatingItemSearch = false;
        UiHelper.clearField(txtUnitPrice);
        refreshQuoteTable();
        recalculateTotals();
        UiHelper.showSuccess(lblStatus, "Agregado: " + item.getName() + " (x" + qty + ").");
        txtItemSearch.requestFocusInWindow();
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

    private void initCustomerSearch() {
        pnlCustomerWrap.setLayout(new BorderLayout(6, 0));
        txtCustomerSearch = new JTextField();
        txtCustomerSearch.setPreferredSize(new Dimension(220, 30));
        UiHelper.setPlaceholder(txtCustomerSearch, "Escriba nombre, cédula/RUC o teléfono...", "Busque por nombre, cédula/RUC o teléfono");

        btnBrowseCustomers = new JButton("Explorar");
        btnBrowseCustomers.setBackground(new Color(230, 242, 248));
        btnBrowseCustomers.setForeground(UiHelper.PRIMARY);
        btnBrowseCustomers.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBrowseCustomers.setPreferredSize(new Dimension(96, 30));
        btnBrowseCustomers.setToolTipText("Abrir buscador completo de clientes");
        btnBrowseCustomers.addActionListener(e -> openCustomerPicker());
        UiHelper.styleActionButtons(btnBrowseCustomers);

        pnlCustomerWrap.add(txtCustomerSearch, BorderLayout.CENTER);
        pnlCustomerWrap.add(btnBrowseCustomers, BorderLayout.EAST);

        initCustomerSuggestionsPopup();
        UiHelper.attachChangeListener(this::onCustomerSearchChanged, txtCustomerSearch);
    }

    private void initCustomerSuggestionsPopup() {
        customerSuggestionsPopup = new JPopupMenu();
        customerSuggestionsPopup.setFocusable(false);
        customerSuggestionsPopup.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));

        customerSuggestionsModel = new DefaultListModel<>();
        lstCustomerSuggestions = new JList<>(customerSuggestionsModel);
        lstCustomerSuggestions.setFocusable(false);
        lstCustomerSuggestions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstCustomerSuggestions.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lstCustomerSuggestions.setFixedCellHeight(28);
        lstCustomerSuggestions.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int index = lstCustomerSuggestions.locationToIndex(e.getPoint());
                if (index >= 0 && index < currentCustomerSuggestions.size()) {
                    selectCustomer(currentCustomerSuggestions.get(index).getName());
                }
            }
        });

        JScrollPane scroll = new JScrollPane(lstCustomerSuggestions);
        scroll.setBorder(null);
        customerSuggestionsPopup.add(scroll);

        txtCustomerSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!customerSuggestionsPopup.isVisible() || currentCustomerSuggestions.isEmpty()) {
                    return;
                }
                int idx = lstCustomerSuggestions.getSelectedIndex();
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    int next = Math.min(currentCustomerSuggestions.size() - 1, idx + 1);
                    lstCustomerSuggestions.setSelectedIndex(next);
                    lstCustomerSuggestions.ensureIndexIsVisible(next);
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    int prev = Math.max(0, idx - 1);
                    lstCustomerSuggestions.setSelectedIndex(prev);
                    lstCustomerSuggestions.ensureIndexIsVisible(prev);
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    int pick = idx >= 0 ? idx : 0;
                    selectCustomer(currentCustomerSuggestions.get(pick).getName());
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    customerSuggestionsPopup.setVisible(false);
                    e.consume();
                }
            }
        });
    }

    private void onCustomerSearchChanged() {
        if (updatingCustomerSearch) {
            return;
        }
        selectedCustomerName = null;
        String query = UiHelper.getFieldValue(txtCustomerSearch);
        if (query.isEmpty()) {
            customerSuggestionsPopup.setVisible(false);
            return;
        }
        List<Customer> matches = customerController.search(query);
        currentCustomerSuggestions = new ArrayList<>();
        customerSuggestionsModel.clear();
        int limit = Math.min(matches.size(), 10);
        for (int i = 0; i < limit; i++) {
            Customer c = matches.get(i);
            currentCustomerSuggestions.add(c);
            customerSuggestionsModel.addElement(c.getName() + "  ·  " + c.getIdNumber() + "  —  " + c.getPhone());
        }
        if (currentCustomerSuggestions.isEmpty() || !txtCustomerSearch.isShowing()) {
            customerSuggestionsPopup.setVisible(false);
        } else {
            lstCustomerSuggestions.setSelectedIndex(0);
            int rows = Math.min(currentCustomerSuggestions.size(), 6);
            int width = Math.max(txtCustomerSearch.getWidth(), 340);
            customerSuggestionsPopup.setPopupSize(width, rows * 28 + 6);
            UiHelper.applyTheme(customerSuggestionsPopup);
            customerSuggestionsPopup.show(txtCustomerSearch, 0, txtCustomerSearch.getHeight());
            SwingUtilities.invokeLater(txtCustomerSearch::requestFocusInWindow);
        }
    }

    private void selectCustomer(String customerName) {
        if (customerName == null || customerName.isBlank()) {
            return;
        }
        selectedCustomerName = customerName.trim();
        updatingCustomerSearch = true;
        UiHelper.setFieldValue(txtCustomerSearch, selectedCustomerName);
        updatingCustomerSearch = false;
        if (customerSuggestionsPopup != null) {
            customerSuggestionsPopup.setVisible(false);
        }
    }

    private void openCustomerPicker() {
        JDialog picker = new JDialog(this, "Buscador de Clientes - FlowDesk", true);
        picker.setSize(740, 440);
        picker.setLocationRelativeTo(this);
        UiHelper.enableEscapeToClose(picker);

        JPanel pnlPickerHeader = new JPanel(new BorderLayout());
        pnlPickerHeader.setBackground(UiHelper.PRIMARY);
        pnlPickerHeader.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel lblPickerTitle = new JLabel("Buscador de Clientes");
        lblPickerTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblPickerTitle.setForeground(Color.WHITE);
        JLabel lblPickerBrand = new JLabel("FlowDesk");
        lblPickerBrand.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblPickerBrand.setForeground(UiHelper.YELLOW);
        pnlPickerHeader.add(lblPickerTitle, BorderLayout.WEST);
        pnlPickerHeader.add(lblPickerBrand, BorderLayout.EAST);

        JPanel pnlPickerCmyk = new JPanel(new GridLayout(1, 4));
        pnlPickerCmyk.setPreferredSize(new Dimension(100, 5));
        Color[] cmykColors = {UiHelper.CYAN, UiHelper.MAGENTA, UiHelper.YELLOW, new Color(35, 31, 32)};
        for (Color c : cmykColors) {
            JPanel strip = new JPanel();
            strip.setBackground(c);
            pnlPickerCmyk.add(strip);
        }

        JPanel pnlPickerTopBanner = new JPanel(new BorderLayout());
        pnlPickerTopBanner.add(pnlPickerHeader, BorderLayout.CENTER);
        pnlPickerTopBanner.add(pnlPickerCmyk, BorderLayout.SOUTH);

        JPanel pnlRoot = new JPanel(new BorderLayout(0, 8));
        pnlRoot.setBackground(Color.WHITE);
        pnlRoot.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel pnlTop = new JPanel(new BorderLayout(8, 0));
        pnlTop.setOpaque(false);
        JLabel lblFilter = new JLabel("Buscar cliente:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JTextField txtPickerSearch = new JTextField();
        txtPickerSearch.setPreferredSize(new Dimension(240, 28));
        UiHelper.setPlaceholder(txtPickerSearch, "Nombre, cédula/RUC o teléfono...", "Filtrar clientes");
        UiHelper.setFieldValue(txtPickerSearch, UiHelper.getFieldValue(txtCustomerSearch));
        pnlTop.add(lblFilter, BorderLayout.WEST);
        pnlTop.add(txtPickerSearch, BorderLayout.CENTER);

        JTable tblPicker = new JTable();
        TableStyle.apply(tblPicker);
        JScrollPane scroll = new JScrollPane(tblPicker);

        Runnable reloadPicker = () -> {
            List<Customer> items = customerController.search(UiHelper.getFieldValue(txtPickerSearch));
            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{"ID", "Nombre", "Cédula / RUC", "Teléfono", "Dirección"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            for (Customer c : items) {
                model.addRow(new Object[]{
                    c.getCustomerId(),
                    c.getName(),
                    c.getIdNumber(),
                    c.getPhone(),
                    c.getAddress()
                });
            }
            tblPicker.setModel(model);
        };

        UiHelper.attachChangeListener(reloadPicker, txtPickerSearch);
        reloadPicker.run();

        JButton btnSelect = new JButton("Seleccionar");
        btnSelect.setBackground(UiHelper.PRIMARY);
        btnSelect.setForeground(Color.WHITE);
        btnSelect.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JButton btnCancelPicker = new JButton("Cancelar");
        btnCancelPicker.setBackground(new Color(230, 236, 242));
        btnCancelPicker.setForeground(UiHelper.TEXT);
        btnCancelPicker.setFont(new Font("Segoe UI", Font.BOLD, 12));
        UiHelper.styleActionButtons(btnSelect, btnCancelPicker);

        Runnable confirmSelection = () -> {
            int row = tblPicker.getSelectedRow();
            if (row < 0) {
                return;
            }
            selectCustomer(String.valueOf(tblPicker.getValueAt(row, 1)));
            picker.dispose();
        };

        btnSelect.addActionListener(e -> confirmSelection.run());
        btnCancelPicker.addActionListener(e -> picker.dispose());
        tblPicker.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblPicker.getSelectedRow() >= 0) {
                    confirmSelection.run();
                }
            }
        });

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlBottom.setOpaque(false);
        pnlBottom.add(btnSelect);
        pnlBottom.add(btnCancelPicker);

        pnlRoot.add(pnlTop, BorderLayout.NORTH);
        pnlRoot.add(scroll, BorderLayout.CENTER);
        pnlRoot.add(pnlBottom, BorderLayout.SOUTH);

        JPanel pnlOuter = new JPanel(new BorderLayout());
        pnlOuter.add(pnlPickerTopBanner, BorderLayout.NORTH);
        pnlOuter.add(pnlRoot, BorderLayout.CENTER);
        picker.setContentPane(pnlOuter);
        UiHelper.setWindowIcon(picker);
        picker.setVisible(true);
    }

    private void initCatalogSearch() {
        pnlItemWrap.setLayout(new BorderLayout(6, 0));
        txtItemSearch = new JTextField();
        txtItemSearch.setPreferredSize(new Dimension(220, 30));
        UiHelper.setPlaceholder(txtItemSearch, "Escriba nombre, código o categoría...", "Busque por nombre, código, categoría o tipo");

        btnBrowseCatalog = new JButton("Explorar");
        btnBrowseCatalog.setBackground(new Color(230, 242, 248));
        btnBrowseCatalog.setForeground(UiHelper.PRIMARY);
        btnBrowseCatalog.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBrowseCatalog.setPreferredSize(new Dimension(96, 30));
        btnBrowseCatalog.setToolTipText("Abrir buscador completo de productos y servicios");
        btnBrowseCatalog.addActionListener(e -> openCatalogPicker());
        UiHelper.styleActionButtons(btnBrowseCatalog);

        pnlItemWrap.add(txtItemSearch, BorderLayout.CENTER);
        pnlItemWrap.add(btnBrowseCatalog, BorderLayout.EAST);

        initItemSuggestionsPopup();
        UiHelper.attachChangeListener(this::onItemSearchChanged, txtItemSearch);
    }

    private void initItemSuggestionsPopup() {
        itemSuggestionsPopup = new JPopupMenu();
        itemSuggestionsPopup.setFocusable(false);
        itemSuggestionsPopup.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));

        itemSuggestionsModel = new DefaultListModel<>();
        lstItemSuggestions = new JList<>(itemSuggestionsModel);
        lstItemSuggestions.setFocusable(false);
        lstItemSuggestions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstItemSuggestions.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lstItemSuggestions.setFixedCellHeight(28);
        lstItemSuggestions.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int index = lstItemSuggestions.locationToIndex(e.getPoint());
                if (index >= 0 && index < currentItemSuggestions.size()) {
                    selectCatalogItem(currentItemSuggestions.get(index));
                }
            }
        });

        JScrollPane scroll = new JScrollPane(lstItemSuggestions);
        scroll.setBorder(null);
        itemSuggestionsPopup.add(scroll);

        txtItemSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!itemSuggestionsPopup.isVisible() || currentItemSuggestions.isEmpty()) {
                    return;
                }
                int idx = lstItemSuggestions.getSelectedIndex();
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    int next = Math.min(currentItemSuggestions.size() - 1, idx + 1);
                    lstItemSuggestions.setSelectedIndex(next);
                    lstItemSuggestions.ensureIndexIsVisible(next);
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    int prev = Math.max(0, idx - 1);
                    lstItemSuggestions.setSelectedIndex(prev);
                    lstItemSuggestions.ensureIndexIsVisible(prev);
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    int pick = idx >= 0 ? idx : 0;
                    selectCatalogItem(currentItemSuggestions.get(pick));
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    itemSuggestionsPopup.setVisible(false);
                    e.consume();
                }
            }
        });
    }

    private void onItemSearchChanged() {
        if (updatingItemSearch) {
            return;
        }
        selectedCatalogItem = null;
        String query = UiHelper.getFieldValue(txtItemSearch);
        if (query.isEmpty()) {
            itemSuggestionsPopup.setVisible(false);
            return;
        }
        List<CatalogItem> matches = catalogController.search(query);
        currentItemSuggestions = new ArrayList<>();
        itemSuggestionsModel.clear();
        int limit = Math.min(matches.size(), 10);
        for (int i = 0; i < limit; i++) {
            CatalogItem item = matches.get(i);
            currentItemSuggestions.add(item);
            itemSuggestionsModel.addElement(String.format(
                    Locale.US,
                    "%s  ·  %s  —  $%.2f",
                    item.getName(),
                    item.getCategoryName(),
                    item.getPrice()));
        }
        if (currentItemSuggestions.isEmpty() || !txtItemSearch.isShowing()) {
            itemSuggestionsPopup.setVisible(false);
        } else {
            lstItemSuggestions.setSelectedIndex(0);
            int rows = Math.min(currentItemSuggestions.size(), 6);
            int width = Math.max(txtItemSearch.getWidth(), 380);
            itemSuggestionsPopup.setPopupSize(width, rows * 28 + 6);
            UiHelper.applyTheme(itemSuggestionsPopup);
            itemSuggestionsPopup.show(txtItemSearch, 0, txtItemSearch.getHeight());
            SwingUtilities.invokeLater(txtItemSearch::requestFocusInWindow);
        }
    }

    private void selectCatalogItem(CatalogItem item) {
        if (item == null) {
            return;
        }
        selectedCatalogItem = item;
        updatingItemSearch = true;
        UiHelper.setFieldValue(txtItemSearch, item.getName());
        updatingItemSearch = false;
        txtUnitPrice.setText(String.format(Locale.US, "%.2f", item.getPrice()));
        if (itemSuggestionsPopup != null) {
            itemSuggestionsPopup.setVisible(false);
        }
    }

    private CatalogItem resolveSelectedCatalogItem() {
        if (selectedCatalogItem != null) {
            return selectedCatalogItem;
        }
        String typed = UiHelper.getFieldValue(txtItemSearch);
        if (typed.isEmpty()) {
            return null;
        }
        for (CatalogItem item : catalogItems) {
            if (item.getName().equalsIgnoreCase(typed) || item.getId().equalsIgnoreCase(typed)) {
                return item;
            }
        }
        return null;
    }

    private void openCatalogPicker() {
        JDialog picker = new JDialog(this, "Buscador de Productos y Servicios - FlowDesk", true);
        picker.setSize(760, 440);
        picker.setLocationRelativeTo(this);
        UiHelper.enableEscapeToClose(picker);

        JPanel pnlPickerHeader = new JPanel(new BorderLayout());
        pnlPickerHeader.setBackground(UiHelper.PRIMARY);
        pnlPickerHeader.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel lblPickerTitle = new JLabel("Buscador de Productos y Servicios");
        lblPickerTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblPickerTitle.setForeground(Color.WHITE);
        JLabel lblPickerBrand = new JLabel("FlowDesk");
        lblPickerBrand.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblPickerBrand.setForeground(UiHelper.YELLOW);
        pnlPickerHeader.add(lblPickerTitle, BorderLayout.WEST);
        pnlPickerHeader.add(lblPickerBrand, BorderLayout.EAST);

        JPanel pnlPickerCmyk = new JPanel(new GridLayout(1, 4));
        pnlPickerCmyk.setPreferredSize(new Dimension(100, 5));
        Color[] cmykColors = {UiHelper.CYAN, UiHelper.MAGENTA, UiHelper.YELLOW, new Color(35, 31, 32)};
        for (Color c : cmykColors) {
            JPanel strip = new JPanel();
            strip.setBackground(c);
            pnlPickerCmyk.add(strip);
        }

        JPanel pnlPickerTopBanner = new JPanel(new BorderLayout());
        pnlPickerTopBanner.add(pnlPickerHeader, BorderLayout.CENTER);
        pnlPickerTopBanner.add(pnlPickerCmyk, BorderLayout.SOUTH);

        JPanel pnlRoot = new JPanel(new BorderLayout(0, 8));
        pnlRoot.setBackground(Color.WHITE);
        pnlRoot.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel pnlTop = new JPanel(new BorderLayout(8, 0));
        pnlTop.setOpaque(false);
        JComboBox<String> cmbTypeFilter = new JComboBox<>(new String[]{"Todos", "Producto", "Servicio"});
        cmbTypeFilter.setPreferredSize(new Dimension(120, 28));
        JLabel lblFilter = new JLabel("Buscar:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JTextField txtPickerSearch = new JTextField();
        txtPickerSearch.setPreferredSize(new Dimension(240, 28));
        UiHelper.setPlaceholder(txtPickerSearch, "Nombre, código o categoría...", "Filtrar catálogo");
        UiHelper.setFieldValue(txtPickerSearch, UiHelper.getFieldValue(txtItemSearch));

        JPanel pnlLeftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlLeftFilter.setOpaque(false);
        pnlLeftFilter.add(cmbTypeFilter);
        pnlLeftFilter.add(lblFilter);
        pnlTop.add(pnlLeftFilter, BorderLayout.WEST);
        pnlTop.add(txtPickerSearch, BorderLayout.CENTER);

        JTable tblPicker = new JTable();
        TableStyle.apply(tblPicker);
        JScrollPane scroll = new JScrollPane(tblPicker);

        Runnable reloadPicker = () -> {
            String typeSel = String.valueOf(cmbTypeFilter.getSelectedItem());
            String query = UiHelper.getFieldValue(txtPickerSearch);
            List<CatalogItem> items = "Todos".equals(typeSel)
                    ? catalogController.search(query)
                    : catalogController.findByTypeAndQuery(typeSel, query);
            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{"Código", "Nombre", "Tipo", "Categoría", "Precio ($)"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            for (CatalogItem item : items) {
                model.addRow(new Object[]{
                    item.getId(),
                    item.getName(),
                    DisplayLabels.itemTypeToSpanish(item.getItemType()),
                    item.getCategoryName(),
                    String.format(Locale.US, "$%.2f", item.getPrice())
                });
            }
            tblPicker.setModel(model);
        };

        cmbTypeFilter.addActionListener(e -> reloadPicker.run());
        UiHelper.attachChangeListener(reloadPicker, txtPickerSearch);
        reloadPicker.run();

        JButton btnSelect = new JButton("Seleccionar");
        btnSelect.setBackground(UiHelper.PRIMARY);
        btnSelect.setForeground(Color.WHITE);
        btnSelect.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JButton btnCancelPicker = new JButton("Cancelar");
        btnCancelPicker.setBackground(new Color(230, 236, 242));
        btnCancelPicker.setForeground(UiHelper.TEXT);
        btnCancelPicker.setFont(new Font("Segoe UI", Font.BOLD, 12));
        UiHelper.styleActionButtons(btnSelect, btnCancelPicker);

        Runnable confirmSelection = () -> {
            int row = tblPicker.getSelectedRow();
            if (row < 0) {
                return;
            }
            String chosenId = String.valueOf(tblPicker.getValueAt(row, 0));
            for (CatalogItem item : catalogItems) {
                if (item.getId().equalsIgnoreCase(chosenId)) {
                    selectCatalogItem(item);
                    break;
                }
            }
            picker.dispose();
        };

        btnSelect.addActionListener(e -> confirmSelection.run());
        btnCancelPicker.addActionListener(e -> picker.dispose());
        tblPicker.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblPicker.getSelectedRow() >= 0) {
                    confirmSelection.run();
                }
            }
        });

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlBottom.setOpaque(false);
        pnlBottom.add(btnSelect);
        pnlBottom.add(btnCancelPicker);

        pnlRoot.add(pnlTop, BorderLayout.NORTH);
        pnlRoot.add(scroll, BorderLayout.CENTER);
        pnlRoot.add(pnlBottom, BorderLayout.SOUTH);

        JPanel pnlOuter = new JPanel(new BorderLayout());
        pnlOuter.add(pnlPickerTopBanner, BorderLayout.NORTH);
        pnlOuter.add(pnlRoot, BorderLayout.CENTER);
        picker.setContentPane(pnlOuter);
        UiHelper.setWindowIcon(picker);
        picker.setVisible(true);
    }

    private String resolveCustomerName() {
        if (selectedCustomerName != null && !selectedCustomerName.isBlank()) {
            return selectedCustomerName;
        }
        String typed = UiHelper.getFieldValue(txtCustomerSearch);
        if (typed.isEmpty()) {
            return "Consumidor Final";
        }
        for (Customer c : customers) {
            if (c.getName().equalsIgnoreCase(typed)) {
                return c.getName();
            }
        }
        return typed;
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
                            path -> {
                                PdfReportGenerator.exportQuoteProformaPdf(
                                        quoteCode, customerName, idNum, phone, quoteDetails,
                                        calc.subtotal(), calc.discountPercent(), calc.discountAmount(),
                                        calc.includeIva(), calc.ivaAmount(), calc.grandTotal(),
                                        validity, notes, userDisplay, path);
                                persistQuote(quoteCode, customerName, calc, validity, notes, path.getFileName().toString());
                            });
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
                path -> {
                    PdfReportGenerator.exportQuoteProformaPdf(
                            quoteCode, customerName, idNum, phone, quoteDetails,
                            calc.subtotal(), calc.discountPercent(), calc.discountAmount(),
                            calc.includeIva(), calc.ivaAmount(), calc.grandTotal(),
                            validity, notes, userDisplay, path);
                    persistQuote(quoteCode, customerName, calc, validity, notes, path.getFileName().toString());
                });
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
            persistQuote(txtQuoteCode.getText().trim(), customerName, calc, parseValidityDays(), UiHelper.getFieldValue(txtNotes), null);
            AuditLogDAO.recordSafe("CONVERT", "QUOTES", "Proforma " + txtQuoteCode.getText().trim() + " convertida en orden " + newOrderId);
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

    private void persistQuote(
            String quoteCode,
            String customerName,
            QuoteCalculation calc,
            int validityDays,
            String notes,
            String exportedFileName) {
        if (!MongoConnection.isCurrentlyConnected()) {
            return;
        }
        try {
            Quote quote = new Quote(
                    quoteCode,
                    customerName,
                    validityDays,
                    calc.discountPercent(),
                    calc.includeIva(),
                    calc.subtotal(),
                    calc.discountAmount(),
                    calc.ivaAmount(),
                    calc.grandTotal(),
                    notes,
                    LocalDate.now().toString(),
                    new ArrayList<>(quoteDetails));
            quoteDAO.create(quote);
            String action = exportedFileName != null ? "EXPORT" : "CREATE";
            String detail = exportedFileName != null
                    ? "Proforma " + quoteCode + " para " + customerName + " exportada a " + exportedFileName
                    : "Proforma " + quoteCode + " guardada para " + customerName;
            AuditLogDAO.recordSafe(action, "QUOTES", detail);
        } catch (RuntimeException ex) {
            System.err.println("[FrmQuoter] No se pudo guardar la proforma en MongoDB: " + ex.getMessage());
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
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel pnlCustomerWrap;
    private javax.swing.JPanel pnlItemWrap;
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
