package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.model.User;
import java.awt.Dimension;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.dao.MongoConnection;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import com.runtimedynamic.flowdesk.model.Customer;
import com.runtimedynamic.flowdesk.model.OrderDetail;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import com.runtimedynamic.flowdesk.utils.NavigationManager;
import com.runtimedynamic.flowdesk.utils.PdfReportGenerator;
import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class FrmOrders extends javax.swing.JFrame {

    private static final String TYPE_PRODUCT_OPTION = "Producto";
    private static final String TYPE_SERVICE_OPTION = "Servicio";
    private static final String CUSTOM_ITEM_OPTION = "Otro (Personalizado)";

    private final OrderController controller = new OrderController();
    private final CustomerController customerController = new CustomerController();
    private final CatalogController catalogController = new CatalogController();
    private final List<OrderDetail> orderDetails = new ArrayList<>();
    private boolean rowSelected = false;
    private boolean customModeActive = false;
    private boolean updatingItemSearch = false;
    private boolean updatingCustomerSearch = false;
    private boolean loadingDetailRow = false;
    private int selectedDetailIndex = -1;
    private String selectedCatalogItemName = null;
    private String selectedCustomerName = null;
    private JTextField txtCustomerSearch;
    private JButton btnBrowseCustomers;
    private JPopupMenu customerSuggestionsPopup;
    private JList<String> lstCustomerSuggestions;
    private DefaultListModel<String> customerSuggestionsModel;
    private List<Customer> currentCustomerSuggestions = new ArrayList<>();
    private JPanel pnlCatalogSelector;
    private JComboBox<String> cmbItemType;
    private JLabel lblItemFilter;
    private JTextField txtItemFilter;
    private JPopupMenu itemSuggestionsPopup;
    private JList<String> lstItemSuggestions;
    private DefaultListModel<String> itemSuggestionsModel;
    private List<CatalogItem> currentSuggestions = new ArrayList<>();
    private JButton btnBrowseCatalog;
    private JTextField txtItemSubtotal;
    private JPanel pnlCustomItem;
    private JTextField txtCustomName;
    private JTextField txtCustomDescription;
    private JPanel pnlOrderDetails;
    private JButton btnAddDetail;
    private JButton btnUpdateDetail;
    private JButton btnRemoveDetail;
    private JLabel lblDetailsSummary;
    private JTable tblDetails;

    public FrmOrders() {
        initComponents();
        initMultiItemSection();
        UiHelper.setWindowIcon(this);
        UiHelper.enableEscapeToClose(this);
        UiHelper.maximizeModuleWindow(this);
        TableStyle.apply(tblData);
        TableStyle.apply(tblDetails);
        UiHelper.bindTableDeleteKey(tblData, btnDelete);
        UiHelper.styleActionButtons(btnCalendarOrderDate, btnBrowseCustomers, btnBrowseCatalog, btnAddDetail, btnUpdateDetail, btnRemoveDetail, btnSave, btnUpdate, btnDelete, btnClear, btnFinalConsumer, btnClose, btnSearch, btnShowAll, btnVoucher, btnExportPdf);
        btnVoucher.setToolTipText("Vista previa y PDF individual de la orden seleccionada");
        btnExportPdf.setToolTipText("Vista previa y PDF del listado actual de órdenes");
        btnClose.setToolTipText("Cerrar ventana (Esc)");
        UiHelper.setPlaceholder(txtSearch, "Escriba para buscar...", "Buscar registros en la tabla");
        User current = AuthController.getCurrentUser();
        if (current != null) {
            lblProfileInfo.setText("Perfil activo: " + AuthController.toRoleLabel(current.getRole()) + " · " + current.getUsername());
        }
        NavigationManager.attachModuleNavigation(this, pnlHeader, lblTitle, lblProfileInfo, btnClose);
        UiHelper.makeReadOnlyId(txtOrderId);
        UiHelper.makeReadOnlyId(txtItemSubtotal);
        txtItemSubtotal.setToolTipText("Total calculado automáticamente (Cantidad × Precio Unitario)");
        UiHelper.setPlaceholder(txtCustomerSearch, "Escriba nombre o cédula...", "Escriba para buscar un cliente o presione Explorar");
        UiHelper.setPlaceholder(txtQuantity, "Ej: 1, 2, 100", "Cantidad entera mayor a 0");
        UiHelper.setPlaceholder(txtUnitPrice, "Ej: 15.00", "Precio unitario en dólares");
        UiHelper.setPlaceholder(txtBalance, "Ej: 15.00 (opcional)", "Saldo pendiente (si se deja vacío toma el total)");
        UiHelper.setPlaceholder(txtOrderDate, "AAAA-MM-DD", "Use el botón Calendario o AAAA-MM-DD");
        UiHelper.setPlaceholder(txtItemFilter, "Escriba para buscar producto...", "Escriba el nombre o categoría y seleccione una opción");
        UiHelper.setPlaceholder(txtCustomName, "Ej: Diseño de logotipo", "Nombre del producto o servicio personalizado");
        UiHelper.setPlaceholder(txtCustomDescription, "Ej: Arte final + 2 cambios", "Descripción o detalle adicional");
        cmbItemType.addActionListener(e -> onItemTypeChanged());
        UiHelper.attachChangeListener(this::onCustomerSearchChanged, txtCustomerSearch);
        UiHelper.attachChangeListener(this::onItemSearchChanged, txtItemFilter);
        UiHelper.attachChangeListener(this::applySelectedItemPrice, txtQuantity);
        UiHelper.attachChangeListener(this::updateItemSubtotalPreview, txtQuantity, txtUnitPrice);
        UiHelper.attachChangeListener(this::updateButtonStates, txtQuantity, txtUnitPrice, txtBalance, txtOrderDate, txtCustomName, txtCustomDescription);
        loadCombos();
        loadTable();
        refreshDetailsTable();
        txtOrderId.setText(controller.nextId());
        UiHelper.setFieldValue(txtOrderDate, LocalDate.now().toString());
        onItemTypeChanged();
        updateItemSubtotalPreview();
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
        lblOrderId = new javax.swing.JLabel();
        txtOrderId = new javax.swing.JTextField();
        lblCustomer = new javax.swing.JLabel();
        cmbCustomer = new javax.swing.JComboBox<>();
        lblItem = new javax.swing.JLabel();
        cmbItem = new javax.swing.JComboBox<>();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        lblUnitPrice = new javax.swing.JLabel();
        txtUnitPrice = new javax.swing.JTextField();
        lblBalance = new javax.swing.JLabel();
        txtBalance = new javax.swing.JTextField();
        lblOrderStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        lblOrderDate = new javax.swing.JLabel();
        txtOrderDate = new javax.swing.JTextField();
        btnCalendarOrderDate = new javax.swing.JButton();
        pnlButtons = new javax.swing.JPanel();
        btnSave = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnFinalConsumer = new javax.swing.JButton();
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
        setTitle("Órdenes de Trabajo - FlowDesk");

        pnlHeader.setBackground(new java.awt.Color(11, 74, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 19));
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Gestión de Órdenes de Trabajo");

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

        lblOrderId.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblOrderId.setText("ID Orden:");
        lblCustomer.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblCustomer.setText("Cliente:");
        cmbCustomer.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Consumidor Final" }));
        lblItem.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblItem.setText("Producto / Servicio:");
        cmbItem.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tarjetas de Presentación (100 u.)" }));
        lblQuantity.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblQuantity.setText("Cantidad:");
        lblUnitPrice.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblUnitPrice.setText("Precio Unit. ($):");
        lblBalance.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblBalance.setText("Saldo ($):");
        lblOrderStatus.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblOrderStatus.setText("Estado:");
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pendiente", "Aprobado", "En proceso", "Finalizado", "Entregado" }));
        lblOrderDate.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblOrderDate.setText("Fecha:");
        btnCalendarOrderDate.setBackground(new java.awt.Color(27, 163, 220));
        btnCalendarOrderDate.setFont(new java.awt.Font("Segoe UI", 1, 11));
        btnCalendarOrderDate.setForeground(new java.awt.Color(255, 255, 255));
        btnCalendarOrderDate.setText("Calendario");
        btnCalendarOrderDate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCalendarOrderDateActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlDataLayout = new javax.swing.GroupLayout(pnlData);
        pnlData.setLayout(pnlDataLayout);
        pnlDataLayout.setHorizontalGroup(
            pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDataLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblOrderId)
                    .addComponent(lblItem)
                    .addComponent(lblUnitPrice)
                    .addComponent(lblOrderStatus))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtOrderId, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbItem, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtUnitPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblCustomer)
                    .addComponent(lblQuantity)
                    .addComponent(lblBalance)
                    .addComponent(lblOrderDate))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBalance, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlDataLayout.createSequentialGroup()
                        .addComponent(txtOrderDate, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCalendarOrderDate, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        pnlDataLayout.setVerticalGroup(
            pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDataLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOrderId)
                    .addComponent(txtOrderId, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCustomer)
                    .addComponent(cmbCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblItem)
                    .addComponent(cmbItem, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblQuantity)
                    .addComponent(txtQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUnitPrice)
                    .addComponent(txtUnitPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBalance)
                    .addComponent(txtBalance, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDataLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOrderStatus)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblOrderDate)
                    .addComponent(txtOrderDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCalendarOrderDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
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
        btnFinalConsumer.setBackground(new java.awt.Color(200, 30, 120));
        btnFinalConsumer.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnFinalConsumer.setForeground(new java.awt.Color(255, 255, 255));
        btnFinalConsumer.setText("Consumidor Final");
        btnFinalConsumer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFinalConsumerActionPerformed(evt);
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
                .addComponent(btnFinalConsumer, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(btnFinalConsumer, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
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
        btnVoucher.setText("Comprobante Orden");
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
            List<OrderDetail> detailsToSave = resolveDetailsForSubmit();
            controller.createWithDetails(
                    txtOrderId.getText(),
                    resolveSelectedCustomerName(),
                    detailsToSave,
                    UiHelper.getFieldValue(txtBalance),
                    String.valueOf(cmbStatus.getSelectedItem()),
                    UiHelper.getFieldValue(txtOrderDate),
                    "Efectivo");
            clearForm();
            loadTable();
            UiHelper.showSuccess(lblStatus, MongoConnection.getInstance().isConnected()
                    ? "Orden de trabajo insertada en MongoDB correctamente."
                    : "Orden de trabajo guardada correctamente.");
        } catch (RuntimeException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        try {
            List<OrderDetail> detailsToSave = resolveDetailsForSubmit();
            controller.updateWithDetails(
                    txtOrderId.getText(),
                    resolveSelectedCustomerName(),
                    detailsToSave,
                    UiHelper.getFieldValue(txtBalance),
                    String.valueOf(cmbStatus.getSelectedItem()),
                    UiHelper.getFieldValue(txtOrderDate),
                    false);
            clearForm();
            loadTable();
            UiHelper.showSuccess(lblStatus, "Orden de trabajo actualizada correctamente.");
        } catch (IllegalArgumentException ex) {
            if (ex.getMessage() != null && ex.getMessage().contains("ENTREGADO una orden con saldo pendiente")) {
                if (UiHelper.confirmAction(
                        this,
                        "Entrega con saldo pendiente",
                        ex.getMessage() + "\n¿Desea autorizar entrega a crédito manteniendo el saldo en Cuentas por Cobrar?",
                        "Autorizar crédito")) {
                    try {
                        List<OrderDetail> detailsToSave = resolveDetailsForSubmit();
                        controller.updateWithDetails(
                                txtOrderId.getText(),
                                resolveSelectedCustomerName(),
                                detailsToSave,
                                UiHelper.getFieldValue(txtBalance),
                                String.valueOf(cmbStatus.getSelectedItem()),
                                UiHelper.getFieldValue(txtOrderDate),
                                true);
                        clearForm();
                        loadTable();
                        UiHelper.showSuccess(lblStatus, "Orden entregada a crédito. El saldo continúa en Cuentas por Cobrar.");
                        return;
                    } catch (RuntimeException retryEx) {
                        UiHelper.showError(this, lblStatus, retryEx.getMessage());
                        return;
                    }
                }
            }
            UiHelper.showError(this, lblStatus, ex.getMessage());
        } catch (RuntimeException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        if (!UiHelper.confirmDelete(this, "la orden de trabajo " + txtOrderId.getText())) {
            return;
        }
        try {
            controller.delete(txtOrderId.getText());
            clearForm();
            loadTable();
            UiHelper.showSuccess(lblStatus, "Orden de trabajo eliminada correctamente.");
        } catch (RuntimeException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearForm();
    }//GEN-LAST:event_btnClearActionPerformed
    private void btnFinalConsumerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalConsumerActionPerformed
        Customer cf = customerController.ensureFinalConsumer();
        selectCustomer(cf.getName());
        UiHelper.showSuccess(lblStatus, "Cliente Consumidor Final seleccionado.");
    }//GEN-LAST:event_btnFinalConsumerActionPerformed

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        String q = UiHelper.getFieldValue(txtSearch);
        List<WorkOrder> matches = controller.search(q);
        fillTable(matches);
        if (matches.isEmpty()) {
            UiHelper.showInfoStatus(lblStatus, "No se encontraron órdenes para \"" + q + "\".");
        } else {
            UiHelper.showInfoStatus(lblStatus, "Se encontraron " + matches.size() + " órdenes.");
        }
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnShowAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllActionPerformed
        UiHelper.clearField(txtSearch);
        MongoConnection.invalidateAllCaches();
        loadTable();
        UiHelper.showInfoStatus(lblStatus, MongoConnection.getInstance().isConnected()
                ? "Mostrando todas las órdenes registradas desde MongoDB."
                : "Mostrando todas las órdenes registradas.");
    }//GEN-LAST:event_btnShowAllActionPerformed

    private void btnVoucherActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVoucherActionPerformed
        WorkOrder selectedOrder = rowSelected ? controller.findById(txtOrderId.getText()) : null;
        if (selectedOrder == null) {
            UiHelper.showInfoStatus(lblStatus, "Seleccione una orden en la tabla para generar su comprobante individual.");
            return;
        }
        String userDisplay = PdfReportGenerator.currentUserDisplay();
        Customer matchedCustomer = findCustomerByName(selectedOrder.getCustomerName());
        String html = PdfReportGenerator.buildWorkOrderPreviewHtml(selectedOrder, matchedCustomer, userDisplay);
        FrmReportPreview.showPreview(
                this,
                "Comprobante Individual - Orden " + selectedOrder.getOrderId(),
                html,
                previewStatus -> {
                    PdfReportGenerator.promptAndSavePdf(
                            this,
                            previewStatus,
                            "comprobante_" + selectedOrder.getOrderId() + ".pdf",
                            path -> PdfReportGenerator.exportWorkOrderPdf(selectedOrder, matchedCustomer, userDisplay, path));
                    UiHelper.showSuccess(lblStatus, previewStatus.getText());
                });
    }//GEN-LAST:event_btnVoucherActionPerformed

    private void btnExportPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportPdfActionPerformed
        String query = UiHelper.getFieldValue(txtSearch);
        List<WorkOrder> orders = query.isEmpty() ? controller.findAll() : controller.search(query);
        String label = query.isEmpty() ? "Listado general" : "Búsqueda: " + query;
        String userDisplay = PdfReportGenerator.currentUserDisplay();
        double billed = controller.getTotalBilled(orders);
        double pending = controller.getTotalPendingBalance(orders);
        String html = PdfReportGenerator.buildJTablePreviewHtml(
                "Listado de Órdenes de Trabajo",
                label + " · Generado por: " + userDisplay,
                tblData,
                List.of(
                        new String[]{"Total Órdenes", String.valueOf(orders.size())},
                        new String[]{"Total Facturado", String.format(Locale.US, "$%.2f", billed)},
                        new String[]{"Saldo por Cobrar", String.format(Locale.US, "$%.2f", pending)}));
        FrmReportPreview.showPreview(
                this,
                "Vista Previa - Listado de Órdenes",
                html,
                previewStatus -> {
                    PdfReportGenerator.promptAndSavePdf(
                            this,
                            previewStatus,
                            "reporte_ordenes_flowdesk.pdf",
                            path -> PdfReportGenerator.exportWorkOrdersReportPdf(orders, label, null, null, userDisplay, path));
                    UiHelper.showSuccess(lblStatus, previewStatus.getText());
                });
    }//GEN-LAST:event_btnExportPdfActionPerformed

    private Customer findCustomerByName(String name) {
        if (name == null) {
            return null;
        }
        for (Customer c : customerController.findAll()) {
            if (name.equalsIgnoreCase(c.getName())) {
                return c;
            }
        }
        return null;
    }

    private void tblDataMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDataMouseClicked
        int row = tblData.getSelectedRow();
        if (row >= 0) {
            rowSelected = true;
            selectedDetailIndex = -1;
            String orderId = String.valueOf(tblData.getValueAt(row, 0));
            txtOrderId.setText(orderId);
            selectCustomer(String.valueOf(tblData.getValueAt(row, 1)));
            WorkOrder selectedOrder = controller.findById(orderId);
            orderDetails.clear();
            if (selectedOrder != null && !selectedOrder.getDetails().isEmpty()) {
                orderDetails.addAll(selectedOrder.getDetails());
            } else {
                String fallbackName = String.valueOf(tblData.getValueAt(row, 2));
                int fallbackQty = Integer.parseInt(String.valueOf(tblData.getValueAt(row, 3)));
                double fallbackPrice = Double.parseDouble(String.valueOf(tblData.getValueAt(row, 4)).replace("$", ""));
                orderDetails.add(new OrderDetail(fallbackName, fallbackQty, fallbackPrice));
            }
            refreshDetailsTable();
            if (orderDetails.size() == 1) {
                loadDetailIntoEditor(orderDetails.get(0));
            } else {
                clearItemEditorFields();
            }
            UiHelper.setFieldValue(txtBalance, String.valueOf(tblData.getValueAt(row, 6)).replace("$", ""));
            cmbStatus.setSelectedItem(String.valueOf(tblData.getValueAt(row, 7)));
            UiHelper.setFieldValue(txtOrderDate, String.valueOf(tblData.getValueAt(row, 8)));
            UiHelper.showInfoStatus(lblStatus, "Orden " + txtOrderId.getText() + " seleccionada (" + orderDetails.size() + " ítem(s)).");
            updateButtonStates();
        }
    }//GEN-LAST:event_tblDataMouseClicked

    private void btnCalendarOrderDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalendarOrderDateActionPerformed
        String picked = FrmDatePicker.pickDate(this, UiHelper.getFieldValue(txtOrderDate));
        if (picked != null) {
            UiHelper.setFieldValue(txtOrderDate, picked);
        }
    }//GEN-LAST:event_btnCalendarOrderDateActionPerformed

    private void initMultiItemSection() {
        Color borderColor = new Color(203, 213, 225);
        Font sectionTitleFont = new Font("Segoe UI", Font.BOLD, 13);

        pnlData.removeAll();
        pnlData.setBackground(Color.WHITE);
        pnlData.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(borderColor, 1),
                        "1. Datos de la Orden",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        sectionTitleFont,
                        UiHelper.PRIMARY),
                BorderFactory.createEmptyBorder(4, 10, 6, 10)));
        pnlData.setLayout(new GridBagLayout());

        GridBagConstraints ogbc = new GridBagConstraints();
        ogbc.insets = new Insets(4, 6, 4, 8);
        ogbc.anchor = GridBagConstraints.WEST;

        txtOrderId.setPreferredSize(new Dimension(130, 28));
        txtCustomerSearch = new JTextField();
        txtCustomerSearch.setPreferredSize(new Dimension(260, 28));
        btnBrowseCustomers = new JButton("Explorar");
        btnBrowseCustomers.setBackground(new Color(230, 242, 248));
        btnBrowseCustomers.setForeground(UiHelper.PRIMARY);
        btnBrowseCustomers.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBrowseCustomers.setPreferredSize(new Dimension(96, 28));
        btnBrowseCustomers.setToolTipText("Abrir buscador completo de clientes");
        btnBrowseCustomers.addActionListener(e -> openCustomerPicker());
        initCustomerSuggestionsPopup();

        JPanel pnlCustomerWrap = new JPanel(new BorderLayout(6, 0));
        pnlCustomerWrap.setOpaque(false);
        pnlCustomerWrap.add(txtCustomerSearch, BorderLayout.CENTER);
        pnlCustomerWrap.add(btnBrowseCustomers, BorderLayout.EAST);

        cmbStatus.setPreferredSize(new Dimension(150, 28));
        txtBalance.setPreferredSize(new Dimension(140, 28));
        txtOrderDate.setPreferredSize(new Dimension(120, 28));
        btnCalendarOrderDate.setPreferredSize(new Dimension(104, 28));

        ogbc.gridy = 0;
        ogbc.gridx = 0;
        pnlData.add(lblOrderId, ogbc);
        ogbc.gridx = 1;
        ogbc.weightx = 0.22;
        ogbc.fill = GridBagConstraints.HORIZONTAL;
        pnlData.add(txtOrderId, ogbc);
        ogbc.gridx = 2;
        ogbc.weightx = 0;
        ogbc.fill = GridBagConstraints.NONE;
        pnlData.add(lblCustomer, ogbc);
        ogbc.gridx = 3;
        ogbc.gridwidth = 3;
        ogbc.weightx = 0.78;
        ogbc.fill = GridBagConstraints.HORIZONTAL;
        ogbc.insets = new Insets(4, 6, 4, 0);
        pnlData.add(pnlCustomerWrap, ogbc);
        ogbc.gridwidth = 1;
        ogbc.insets = new Insets(4, 6, 4, 8);

        JPanel pnlDateWrap = new JPanel(new BorderLayout(6, 0));
        pnlDateWrap.setOpaque(false);
        pnlDateWrap.add(txtOrderDate, BorderLayout.CENTER);
        pnlDateWrap.add(btnCalendarOrderDate, BorderLayout.EAST);

        ogbc.gridy = 1;
        ogbc.gridx = 0;
        ogbc.weightx = 0;
        ogbc.fill = GridBagConstraints.NONE;
        pnlData.add(lblOrderStatus, ogbc);
        ogbc.gridx = 1;
        ogbc.weightx = 0.30;
        ogbc.fill = GridBagConstraints.HORIZONTAL;
        pnlData.add(cmbStatus, ogbc);
        ogbc.gridx = 2;
        ogbc.weightx = 0;
        ogbc.fill = GridBagConstraints.NONE;
        pnlData.add(lblBalance, ogbc);
        ogbc.gridx = 3;
        ogbc.weightx = 0.32;
        ogbc.fill = GridBagConstraints.HORIZONTAL;
        pnlData.add(txtBalance, ogbc);
        ogbc.gridx = 4;
        ogbc.weightx = 0;
        ogbc.fill = GridBagConstraints.NONE;
        pnlData.add(lblOrderDate, ogbc);
        ogbc.gridx = 5;
        ogbc.weightx = 0.38;
        ogbc.fill = GridBagConstraints.HORIZONTAL;
        ogbc.insets = new Insets(4, 6, 4, 0);
        pnlData.add(pnlDateWrap, ogbc);

        cmbItemType = new JComboBox<>(new String[]{TYPE_PRODUCT_OPTION, TYPE_SERVICE_OPTION, CUSTOM_ITEM_OPTION});
        cmbItemType.setPreferredSize(new Dimension(175, 28));
        lblItem.setText("Tipo:");

        pnlCatalogSelector = new JPanel(new GridBagLayout());
        pnlCatalogSelector.setOpaque(false);
        lblItemFilter = new JLabel("Buscar producto:");
        lblItemFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtItemFilter = new JTextField();
        txtItemFilter.setPreferredSize(new Dimension(280, 28));
        btnBrowseCatalog = new JButton("Explorar catálogo");
        btnBrowseCatalog.setBackground(new Color(230, 242, 248));
        btnBrowseCatalog.setForeground(UiHelper.PRIMARY);
        btnBrowseCatalog.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBrowseCatalog.setPreferredSize(new Dimension(156, 28));
        btnBrowseCatalog.setToolTipText("Abrir buscador completo de productos y servicios separados por tipo");
        btnBrowseCatalog.addActionListener(e -> openCatalogPicker());

        initItemSuggestionsPopup();

        GridBagConstraints sgbc = new GridBagConstraints();
        sgbc.insets = new Insets(3, 4, 3, 8);
        sgbc.anchor = GridBagConstraints.WEST;
        sgbc.gridy = 0;
        sgbc.gridx = 0;
        pnlCatalogSelector.add(lblItem, sgbc);
        sgbc.gridx = 1;
        sgbc.weightx = 0.22;
        sgbc.fill = GridBagConstraints.HORIZONTAL;
        pnlCatalogSelector.add(cmbItemType, sgbc);
        sgbc.gridx = 2;
        sgbc.weightx = 0;
        sgbc.fill = GridBagConstraints.NONE;
        pnlCatalogSelector.add(lblItemFilter, sgbc);
        sgbc.gridx = 3;
        sgbc.weightx = 0.78;
        sgbc.fill = GridBagConstraints.HORIZONTAL;
        pnlCatalogSelector.add(txtItemFilter, sgbc);
        sgbc.gridx = 4;
        sgbc.weightx = 0;
        sgbc.fill = GridBagConstraints.NONE;
        sgbc.insets = new Insets(3, 4, 3, 0);
        pnlCatalogSelector.add(btnBrowseCatalog, sgbc);

        pnlCustomItem = new JPanel(new GridBagLayout());
        pnlCustomItem.setOpaque(false);
        pnlCustomItem.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        JLabel lblCustomName = new JLabel("Nombre personalizado:");
        lblCustomName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtCustomName = new JTextField();
        JLabel lblCustomDesc = new JLabel("Descripción:");
        lblCustomDesc.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtCustomDescription = new JTextField();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridy = 0;
        gbc.gridx = 0;
        pnlCustomItem.add(lblCustomName, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        txtCustomName.setPreferredSize(new Dimension(180, 28));
        pnlCustomItem.add(txtCustomName, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        pnlCustomItem.add(lblCustomDesc, gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.58;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 4, 2, 0);
        txtCustomDescription.setPreferredSize(new Dimension(220, 28));
        pnlCustomItem.add(txtCustomDescription, gbc);
        pnlCustomItem.setVisible(false);

        txtQuantity.setPreferredSize(new Dimension(120, 28));
        txtUnitPrice.setPreferredSize(new Dimension(120, 28));
        JLabel lblItemSubtotal = new JLabel("Total ($):");
        lblItemSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtItemSubtotal = new JTextField("0.00");
        txtItemSubtotal.setPreferredSize(new Dimension(120, 28));

        JPanel pnlItemFields = new JPanel(new GridBagLayout());
        pnlItemFields.setOpaque(false);
        GridBagConstraints igbc = new GridBagConstraints();
        igbc.insets = new Insets(3, 4, 3, 8);
        igbc.anchor = GridBagConstraints.WEST;
        igbc.gridy = 0;
        igbc.gridx = 0;
        pnlItemFields.add(lblQuantity, igbc);
        igbc.gridx = 1;
        igbc.weightx = 0.33;
        igbc.fill = GridBagConstraints.HORIZONTAL;
        pnlItemFields.add(txtQuantity, igbc);
        igbc.gridx = 2;
        igbc.weightx = 0;
        igbc.fill = GridBagConstraints.NONE;
        pnlItemFields.add(lblUnitPrice, igbc);
        igbc.gridx = 3;
        igbc.weightx = 0.33;
        igbc.fill = GridBagConstraints.HORIZONTAL;
        pnlItemFields.add(txtUnitPrice, igbc);
        igbc.gridx = 4;
        igbc.weightx = 0;
        igbc.fill = GridBagConstraints.NONE;
        pnlItemFields.add(lblItemSubtotal, igbc);
        igbc.gridx = 5;
        igbc.weightx = 0.34;
        igbc.fill = GridBagConstraints.HORIZONTAL;
        igbc.insets = new Insets(3, 4, 3, 0);
        pnlItemFields.add(txtItemSubtotal, igbc);

        JPanel pnlItemHeader = new JPanel();
        pnlItemHeader.setOpaque(false);
        pnlItemHeader.setLayout(new javax.swing.BoxLayout(pnlItemHeader, javax.swing.BoxLayout.Y_AXIS));
        pnlItemHeader.add(pnlCatalogSelector);
        pnlItemHeader.add(pnlCustomItem);
        pnlItemHeader.add(pnlItemFields);

        pnlOrderDetails = new JPanel(new BorderLayout(0, 6));
        pnlOrderDetails.setBackground(Color.WHITE);
        pnlOrderDetails.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(borderColor, 1),
                        "2. Productos y Servicios de la Orden",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        sectionTitleFont,
                        UiHelper.PRIMARY),
                BorderFactory.createEmptyBorder(4, 10, 8, 10)));

        JPanel pnlDetailsTop = new JPanel(new BorderLayout(0, 6));
        pnlDetailsTop.setOpaque(false);
        pnlDetailsTop.add(pnlItemHeader, BorderLayout.NORTH);

        JPanel pnlDetailsBar = new JPanel(new BorderLayout(8, 0));
        pnlDetailsBar.setOpaque(false);
        JPanel pnlDetailsActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlDetailsActions.setOpaque(false);

        btnAddDetail = new JButton("Agregar a la orden");
        btnAddDetail.setBackground(UiHelper.PRIMARY);
        btnAddDetail.setForeground(Color.WHITE);
        btnAddDetail.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAddDetail.setToolTipText("Agregar el producto, servicio o ítem personalizado actual a esta orden");
        btnAddDetail.addActionListener(e -> addDetailToOrder());

        btnUpdateDetail = new JButton("Actualizar ítem");
        btnUpdateDetail.setBackground(new Color(230, 242, 248));
        btnUpdateDetail.setForeground(UiHelper.PRIMARY);
        btnUpdateDetail.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnUpdateDetail.setToolTipText("Guardar los cambios de producto, cantidad o precio en el ítem seleccionado");
        btnUpdateDetail.addActionListener(e -> updateSelectedDetail());

        btnRemoveDetail = new JButton("Quitar ítem");
        btnRemoveDetail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnRemoveDetail.setToolTipText("Quitar la fila seleccionada del detalle de esta orden");
        btnRemoveDetail.addActionListener(e -> removeSelectedDetail());

        pnlDetailsActions.add(btnAddDetail);
        pnlDetailsActions.add(btnUpdateDetail);
        pnlDetailsActions.add(btnRemoveDetail);

        lblDetailsSummary = new JLabel("Ítems en la orden: 0 · Total: $0.00");
        lblDetailsSummary.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDetailsSummary.setForeground(UiHelper.PRIMARY);

        pnlDetailsBar.add(pnlDetailsActions, BorderLayout.WEST);
        pnlDetailsBar.add(lblDetailsSummary, BorderLayout.EAST);
        pnlDetailsTop.add(pnlDetailsBar, BorderLayout.SOUTH);

        tblDetails = new JTable();
        tblDetails.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onDetailRowSelected();
            }
        });
        JScrollPane detailsScroll = new JScrollPane(tblDetails);
        detailsScroll.setPreferredSize(new Dimension(400, 155));
        detailsScroll.setMinimumSize(new Dimension(400, 140));

        pnlOrderDetails.add(pnlDetailsTop, BorderLayout.NORTH);
        pnlOrderDetails.add(detailsScroll, BorderLayout.CENTER);

        getContentPane().removeAll();
        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(pnlHeader, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(pnlCmyk, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addComponent(pnlData, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(pnlOrderDetails, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(pnlButtons, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(pnlSearch, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 920, Short.MAX_VALUE))
                                .addGap(14, 14, 14)));
        layout.setVerticalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(pnlHeader, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(pnlCmyk, GroupLayout.PREFERRED_SIZE, 6, GroupLayout.PREFERRED_SIZE)
                                .addGap(8, 8, 8)
                                .addComponent(pnlData, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addGap(6, 6, 6)
                                .addComponent(pnlOrderDetails, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addGap(6, 6, 6)
                                .addComponent(pnlButtons, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addGap(6, 6, 6)
                                .addComponent(pnlSearch, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addGap(6, 6, 6)
                                .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 145, Short.MAX_VALUE)
                                .addGap(10, 10, 10)));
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
            updateButtonStates();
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
        updateButtonStates();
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
        updateButtonStates();
    }

    private String resolveSelectedCustomerName() {
        if (selectedCustomerName != null && !selectedCustomerName.isBlank()) {
            return selectedCustomerName;
        }
        String typed = UiHelper.getFieldValue(txtCustomerSearch);
        for (Customer c : customerController.findAll()) {
            if (c.getName().equalsIgnoreCase(typed)) {
                return c.getName();
            }
        }
        return typed;
    }

    private void openCustomerPicker() {
        JDialog picker = new JDialog(this, "Buscador de Clientes", true);
        picker.setSize(740, 420);
        picker.setLocationRelativeTo(this);
        UiHelper.setWindowIcon(picker);
        UiHelper.enableEscapeToClose(picker);

        JPanel pnlRoot = new JPanel(new BorderLayout(0, 8));
        pnlRoot.setBackground(Color.WHITE);
        pnlRoot.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel pnlTop = new JPanel(new BorderLayout(8, 0));
        pnlTop.setOpaque(false);
        JLabel lblFilter = new JLabel("Buscar cliente:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JTextField txtPickerSearch = new JTextField();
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
        btnCancelPicker.setFont(new Font("Segoe UI", Font.PLAIN, 12));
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
        picker.setContentPane(pnlRoot);
        UiHelper.applyTheme(picker);
        picker.setVisible(true);
    }

    private void updateItemSubtotalPreview() {
        double subtotal = controller.calculateItemSubtotal(
                UiHelper.getFieldValue(txtQuantity),
                UiHelper.getFieldValue(txtUnitPrice));
        txtItemSubtotal.setText(String.format(Locale.US, "%.2f", subtotal));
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
                if (index >= 0 && index < currentSuggestions.size()) {
                    selectCatalogItem(currentSuggestions.get(index));
                }
            }
        });

        JScrollPane suggestionsScroll = new JScrollPane(lstItemSuggestions);
        suggestionsScroll.setBorder(null);
        itemSuggestionsPopup.add(suggestionsScroll);

        txtItemFilter.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!itemSuggestionsPopup.isVisible() || currentSuggestions.isEmpty()) {
                    return;
                }
                int idx = lstItemSuggestions.getSelectedIndex();
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    int next = Math.min(currentSuggestions.size() - 1, idx + 1);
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
                    selectCatalogItem(currentSuggestions.get(pick));
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    itemSuggestionsPopup.setVisible(false);
                    e.consume();
                }
            }
        });
    }

    private boolean isCustomItemSelected() {
        return CUSTOM_ITEM_OPTION.equals(cmbItemType.getSelectedItem());
    }

    private void onItemTypeChanged() {
        boolean custom = isCustomItemSelected();
        txtItemFilter.setEnabled(!custom);
        btnBrowseCatalog.setEnabled(!custom);
        lblItemFilter.setEnabled(!custom);
        pnlCustomItem.setVisible(custom);
        if (itemSuggestionsPopup != null) {
            itemSuggestionsPopup.setVisible(false);
        }
        selectedCatalogItemName = null;
        if (!custom) {
            boolean isService = TYPE_SERVICE_OPTION.equals(cmbItemType.getSelectedItem());
            lblItemFilter.setText(isService ? "Buscar servicio:" : "Buscar producto:");
            updatingItemSearch = true;
            UiHelper.clearField(txtItemFilter);
            updatingItemSearch = false;
            UiHelper.clearField(txtUnitPrice);
        }
        applySelectedItemPrice();
        updateButtonStates();
    }

    private void onItemSearchChanged() {
        if (updatingItemSearch || isCustomItemSelected()) {
            return;
        }
        selectedCatalogItemName = null;
        String query = UiHelper.getFieldValue(txtItemFilter);
        if (query.isEmpty()) {
            itemSuggestionsPopup.setVisible(false);
            updateButtonStates();
            return;
        }
        String selectedType = cmbItemType.getSelectedItem() == null
                ? TYPE_PRODUCT_OPTION
                : String.valueOf(cmbItemType.getSelectedItem());
        List<CatalogItem> matches = catalogController.findByTypeAndQuery(selectedType, query);
        currentSuggestions = new ArrayList<>();
        itemSuggestionsModel.clear();
        int limit = Math.min(matches.size(), 10);
        for (int i = 0; i < limit; i++) {
            CatalogItem item = matches.get(i);
            currentSuggestions.add(item);
            itemSuggestionsModel.addElement(String.format(
                    Locale.US,
                    "%s  ·  %s  —  $%.2f",
                    item.getName(),
                    item.getCategoryName(),
                    item.getPrice()));
        }
        if (currentSuggestions.isEmpty() || !txtItemFilter.isShowing()) {
            itemSuggestionsPopup.setVisible(false);
        } else {
            lstItemSuggestions.setSelectedIndex(0);
            int rows = Math.min(currentSuggestions.size(), 6);
            int width = Math.max(txtItemFilter.getWidth(), 380);
            itemSuggestionsPopup.setPopupSize(width, rows * 28 + 6);
            UiHelper.applyTheme(itemSuggestionsPopup);
            itemSuggestionsPopup.show(txtItemFilter, 0, txtItemFilter.getHeight());
            SwingUtilities.invokeLater(txtItemFilter::requestFocusInWindow);
        }
        updateButtonStates();
    }

    private void selectCatalogItem(CatalogItem item) {
        if (item == null) {
            return;
        }
        selectedCatalogItemName = item.getName();
        updatingItemSearch = true;
        UiHelper.setFieldValue(txtItemFilter, item.getName());
        updatingItemSearch = false;
        itemSuggestionsPopup.setVisible(false);
        applySelectedItemPrice();
        updateButtonStates();
    }

    private void openCatalogPicker() {
        JDialog picker = new JDialog(this, "Buscador de Productos y Servicios", true);
        picker.setSize(760, 440);
        picker.setLocationRelativeTo(this);
        UiHelper.setWindowIcon(picker);
        UiHelper.enableEscapeToClose(picker);

        JPanel pnlRoot = new JPanel(new BorderLayout(0, 8));
        pnlRoot.setBackground(Color.WHITE);
        pnlRoot.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel pnlTop = new JPanel(new GridBagLayout());
        pnlTop.setOpaque(false);
        JLabel lblType = new JLabel("Mostrar:");
        lblType.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JComboBox<String> cmbPickerType = new JComboBox<>(new String[]{TYPE_PRODUCT_OPTION, TYPE_SERVICE_OPTION});
        cmbPickerType.setSelectedItem(isCustomItemSelected() ? TYPE_PRODUCT_OPTION : cmbItemType.getSelectedItem());
        JLabel lblFilter = new JLabel("Buscar:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JTextField txtPickerSearch = new JTextField();
        UiHelper.setPlaceholder(txtPickerSearch, "Nombre, categoría o descripción...", "Filtrar resultados");
        UiHelper.setFieldValue(txtPickerSearch, UiHelper.getFieldValue(txtItemFilter));

        GridBagConstraints pgbc = new GridBagConstraints();
        pgbc.insets = new Insets(2, 4, 2, 8);
        pgbc.gridy = 0;
        pgbc.gridx = 0;
        pnlTop.add(lblType, pgbc);
        pgbc.gridx = 1;
        pnlTop.add(cmbPickerType, pgbc);
        pgbc.gridx = 2;
        pnlTop.add(lblFilter, pgbc);
        pgbc.gridx = 3;
        pgbc.weightx = 1.0;
        pgbc.fill = GridBagConstraints.HORIZONTAL;
        pgbc.insets = new Insets(2, 4, 2, 0);
        pnlTop.add(txtPickerSearch, pgbc);

        JTable tblPicker = new JTable();
        TableStyle.apply(tblPicker);
        JScrollPane scroll = new JScrollPane(tblPicker);

        Runnable reloadPicker = () -> {
            String typeLabel = String.valueOf(cmbPickerType.getSelectedItem());
            String query = UiHelper.getFieldValue(txtPickerSearch);
            List<CatalogItem> items = catalogController.findByTypeAndQuery(typeLabel, query);
            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{"Código", "Nombre", "Categoría", "Descripción", "Precio ($)"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            for (CatalogItem item : items) {
                model.addRow(new Object[]{
                    item.getId(),
                    item.getName(),
                    item.getCategoryName(),
                    item.getDescription(),
                    String.format(Locale.US, "$%.2f", item.getPrice())
                });
            }
            tblPicker.setModel(model);
        };

        cmbPickerType.addActionListener(e -> reloadPicker.run());
        UiHelper.attachChangeListener(reloadPicker, txtPickerSearch);
        reloadPicker.run();

        JButton btnSelect = new JButton("Seleccionar");
        btnSelect.setBackground(UiHelper.PRIMARY);
        btnSelect.setForeground(Color.WHITE);
        btnSelect.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JButton btnCancelPicker = new JButton("Cancelar");
        btnCancelPicker.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        UiHelper.styleActionButtons(btnSelect, btnCancelPicker);

        Runnable confirmSelection = () -> {
            int row = tblPicker.getSelectedRow();
            if (row < 0) {
                return;
            }
            String chosenType = String.valueOf(cmbPickerType.getSelectedItem());
            String chosenName = String.valueOf(tblPicker.getValueAt(row, 1));
            cmbItemType.setSelectedItem(chosenType);
            for (CatalogItem item : catalogController.findByTypeAndQuery(chosenType, chosenName)) {
                if (item.getName().equalsIgnoreCase(chosenName)) {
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
        picker.setContentPane(pnlRoot);
        UiHelper.applyTheme(picker);
        picker.setVisible(true);
    }

    private void selectItemInCombo(OrderDetail detail) {
        CatalogItem matched = null;
        for (CatalogItem item : catalogController.findAll()) {
            if (item.getName().equalsIgnoreCase(detail.getItemName())) {
                matched = item;
                break;
            }
        }
        if (matched != null) {
            cmbItemType.setSelectedItem(DisplayLabels.itemTypeToSpanish(matched.getItemType()));
            selectCatalogItem(matched);
            pnlCustomItem.setVisible(false);
            customModeActive = false;
            return;
        }
        cmbItemType.setSelectedItem(CUSTOM_ITEM_OPTION);
        customModeActive = true;
        pnlCustomItem.setVisible(true);
        UiHelper.setFieldValue(txtCustomName, detail.getItemName());
        UiHelper.setFieldValue(txtCustomDescription, detail.getDescription());
    }

    private void onDetailRowSelected() {
        int row = tblDetails.getSelectedRow();
        if (row >= 0) {
            row = tblDetails.convertRowIndexToModel(row);
        }
        if (row < 0 || row >= orderDetails.size()) {
            selectedDetailIndex = -1;
            updateButtonStates();
            return;
        }
        selectedDetailIndex = row;
        loadDetailIntoEditor(orderDetails.get(row));
        UiHelper.showInfoStatus(lblStatus, "Editando ítem #" + (row + 1) + ". Modifique producto, cantidad o precio y presione 'Actualizar ítem'.");
        updateButtonStates();
    }

    private void loadDetailIntoEditor(OrderDetail detail) {
        loadingDetailRow = true;
        try {
            selectItemInCombo(detail);
            UiHelper.setFieldValue(txtQuantity, String.valueOf(detail.getQuantity()));
            UiHelper.setFieldValue(txtUnitPrice, String.format(Locale.US, "%.2f", detail.getUnitPrice()));
        } finally {
            loadingDetailRow = false;
        }
    }

    private void clearItemEditorFields() {
        selectedDetailIndex = -1;
        selectedCatalogItemName = null;
        updatingItemSearch = true;
        UiHelper.clearField(txtItemFilter);
        updatingItemSearch = false;
        UiHelper.clearField(txtQuantity);
        UiHelper.clearField(txtUnitPrice);
        UiHelper.clearField(txtCustomName);
        UiHelper.clearField(txtCustomDescription);
        tblDetails.clearSelection();
    }

    private void addDetailToOrder() {
        try {
            OrderDetail detail = buildCurrentInputDetail();
            double mergedUnitPrice = resolveMergedUnitPrice(detail);
            controller.mergeOrAddDetail(orderDetails, detail, mergedUnitPrice);
            refreshDetailsTable();
            clearItemEditorFields();
            double orderTotal = controller.calculateDetailsTotal(orderDetails);
            UiHelper.showSuccess(lblStatus, String.format(Locale.US, "Ítem agregado (%d en la orden · Total: $%.2f).", orderDetails.size(), orderTotal));
            updateButtonStates();
        } catch (IllegalArgumentException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }

    private double resolveMergedUnitPrice(OrderDetail newDetail) {
        if (isCustomItemSelected()) {
            return newDetail.getUnitPrice();
        }
        String newName = newDetail.getItemName() == null ? "" : newDetail.getItemName().trim();
        String newDesc = newDetail.getDescription() == null ? "" : newDetail.getDescription().trim();
        for (OrderDetail existing : orderDetails) {
            String existingName = existing.getItemName() == null ? "" : existing.getItemName().trim();
            String existingDesc = existing.getDescription() == null ? "" : existing.getDescription().trim();
            if (existingName.equalsIgnoreCase(newName) && existingDesc.equalsIgnoreCase(newDesc)) {
                int combinedQty = existing.getQuantity() + newDetail.getQuantity();
                double catalogPrice = catalogController.calculateVolumeUnitPrice(newName, combinedQty);
                return catalogPrice > 0 ? catalogPrice : newDetail.getUnitPrice();
            }
        }
        return newDetail.getUnitPrice();
    }

    private void updateSelectedDetail() {
        if (selectedDetailIndex < 0 || selectedDetailIndex >= orderDetails.size()) {
            return;
        }
        try {
            OrderDetail updated = buildCurrentInputDetail();
            orderDetails.set(selectedDetailIndex, updated);
            refreshDetailsTable();
            clearItemEditorFields();
            double orderTotal = controller.calculateDetailsTotal(orderDetails);
            UiHelper.showSuccess(lblStatus, String.format(Locale.US, "Ítem actualizado (%d en la orden · Total: $%.2f).", orderDetails.size(), orderTotal));
            updateButtonStates();
        } catch (IllegalArgumentException ex) {
            UiHelper.showError(this, lblStatus, ex.getMessage());
        }
    }

    private void removeSelectedDetail() {
        int selected = tblDetails.getSelectedRow();
        if (selected >= 0) {
            selected = tblDetails.convertRowIndexToModel(selected);
        }
        if (selected >= 0 && selected < orderDetails.size()) {
            orderDetails.remove(selected);
            refreshDetailsTable();
            clearItemEditorFields();
            updateButtonStates();
            double orderTotal = controller.calculateDetailsTotal(orderDetails);
            UiHelper.showInfoStatus(lblStatus, String.format(Locale.US, "Ítem eliminado (%d en la orden · Total: $%.2f).", orderDetails.size(), orderTotal));
        }
    }

    private OrderDetail buildCurrentInputDetail() {
        String itemName = isCustomItemSelected()
                ? UiHelper.getFieldValue(txtCustomName)
                : (selectedCatalogItemName != null ? selectedCatalogItemName : UiHelper.getFieldValue(txtItemFilter));
        String description = isCustomItemSelected()
                ? UiHelper.getFieldValue(txtCustomDescription)
                : "";
        return controller.buildOrderDetail(
                itemName,
                description,
                UiHelper.getFieldValue(txtQuantity),
                UiHelper.getFieldValue(txtUnitPrice));
    }

    private List<OrderDetail> resolveDetailsForSubmit() {
        if (!orderDetails.isEmpty()) {
            return new ArrayList<>(orderDetails);
        }
        return List.of(buildCurrentInputDetail());
    }

    private void refreshDetailsTable() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Producto / Servicio", "Descripción", "Cant.", "P. Unit.", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (OrderDetail detail : orderDetails) {
            model.addRow(new Object[]{
                detail.getItemName(),
                detail.getDescription().isEmpty() ? "-" : detail.getDescription(),
                detail.getQuantity(),
                String.format(Locale.US, "$%.2f", detail.getUnitPrice()),
                String.format(Locale.US, "$%.2f", detail.calculateSubtotal())
            });
        }
        tblDetails.setModel(model);
        double orderTotal = controller.calculateDetailsTotal(orderDetails);
        lblDetailsSummary.setText(String.format(Locale.US, "Ítems en la orden: %d · Total: $%.2f", orderDetails.size(), orderTotal));
    }

    private void applySelectedItemPrice() {
        if (isCustomItemSelected()) {
            boolean wasCustom = customModeActive;
            customModeActive = true;
            pnlCustomItem.setVisible(true);
            if (!wasCustom && !rowSelected) {
                UiHelper.clearField(txtUnitPrice);
                txtCustomName.requestFocus();
            }
            getContentPane().revalidate();
            getContentPane().repaint();
            updateButtonStates();
            return;
        }
        customModeActive = false;
        pnlCustomItem.setVisible(false);
        getContentPane().revalidate();
        getContentPane().repaint();
        if (loadingDetailRow || selectedCatalogItemName == null) {
            return;
        }
        String itemName = selectedCatalogItemName;
        int qty = 1;
        String qtyText = UiHelper.getFieldValue(txtQuantity);
        if (!qtyText.isEmpty()) {
            try {
                qty = Math.max(1, Integer.parseInt(qtyText));
            } catch (NumberFormatException ignored) {
                qty = 1;
            }
        }
        double unitPrice = catalogController.calculateVolumeUnitPrice(itemName, qty);
        if (unitPrice > 0) {
            UiHelper.setFieldValue(txtUnitPrice, String.format(Locale.US, "%.2f", unitPrice));
            int discount = catalogController.getVolumeDiscountPercent(qty);
            double total = MoneyUtils.multiply(qty, unitPrice);
            if (discount > 0) {
                UiHelper.showInfoStatus(lblStatus, String.format(Locale.US, "Descuento por volumen (-%d%%) aplicado · Total estimado: $%.2f", discount, total));
            } else if (!qtyText.isEmpty()) {
                UiHelper.showInfoStatus(lblStatus, String.format(Locale.US, "Total estimado: $%.2f", total));
            }
        }
    }

    private boolean hasValidCurrentItemInput() {
        boolean hasItemName = isCustomItemSelected()
                ? !UiHelper.getFieldValue(txtCustomName).isEmpty()
                : selectedCatalogItemName != null && !selectedCatalogItemName.isBlank();
        return hasItemName
                && !UiHelper.getFieldValue(txtQuantity).isEmpty()
                && !UiHelper.getFieldValue(txtUnitPrice).isEmpty();
    }

    private void updateButtonStates() {
        boolean hasCurrentItem = hasValidCurrentItemInput();
        boolean hasDetailSelected = selectedDetailIndex >= 0 && selectedDetailIndex < orderDetails.size();
        boolean hasCustomer = !resolveSelectedCustomerName().isEmpty();
        boolean canSubmit = hasCustomer && (!orderDetails.isEmpty() || hasCurrentItem);
        btnAddDetail.setEnabled(hasCurrentItem);
        btnUpdateDetail.setEnabled(hasDetailSelected && hasCurrentItem);
        btnRemoveDetail.setEnabled(hasDetailSelected);
        btnSave.setEnabled(!rowSelected && canSubmit);
        btnUpdate.setEnabled(rowSelected && canSubmit);
        btnDelete.setEnabled(rowSelected && AuthController.canDeleteRecords());
        btnVoucher.setEnabled(rowSelected);
    }

    private void loadCombos() {
        Customer cf = customerController.ensureFinalConsumer();
        if (selectedCustomerName == null || selectedCustomerName.isBlank()) {
            selectCustomer(cf.getName());
        }
    }

    private void clearForm() {
        rowSelected = false;
        customModeActive = false;
        selectedCatalogItemName = null;
        orderDetails.clear();
        tblData.clearSelection();
        txtOrderId.setText(controller.nextId());
        Customer cf = customerController.ensureFinalConsumer();
        selectCustomer(cf.getName());
        UiHelper.clearField(txtQuantity);
        UiHelper.clearField(txtUnitPrice);
        UiHelper.clearField(txtBalance);
        updatingItemSearch = true;
        UiHelper.clearField(txtItemFilter);
        updatingItemSearch = false;
        UiHelper.clearField(txtCustomName);
        UiHelper.clearField(txtCustomDescription);
        UiHelper.setFieldValue(txtOrderDate, LocalDate.now().toString());
        cmbItemType.setSelectedItem(TYPE_PRODUCT_OPTION);
        onItemTypeChanged();
        cmbStatus.setSelectedIndex(0);
        pnlCustomItem.setVisible(false);
        refreshDetailsTable();
        updateItemSubtotalPreview();
        UiHelper.showInfoStatus(lblStatus, "Seleccione Producto, Servicio u Otro (Personalizado), busque el ítem y agréguelo a la orden.");
        updateButtonStates();
    }

    private void loadTable() {
        String query = UiHelper.getFieldValue(txtSearch);
        fillTable(query.isEmpty() ? controller.findAll() : controller.search(query));
    }

    private void fillTable(List<WorkOrder> list) {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Cliente", "Producto / Servicio", "Cant.", "P. Unit.", "Total", "Saldo", "Estado", "Fecha"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (WorkOrder order : list) {
            model.addRow(new Object[]{
                order.getOrderId(), order.getCustomerName(), order.getItemName(), order.getQuantity(),
                String.format(Locale.US, "$%.2f", order.getUnitPrice()),
                String.format(Locale.US, "$%.2f", order.getTotal()),
                String.format(Locale.US, "$%.2f", order.getBalance()),
                DisplayLabels.orderStatusToSpanish(order.getStatus()),
                order.getDate()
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
    private javax.swing.JButton btnFinalConsumer;
    private javax.swing.JButton btnCalendarOrderDate;
    private javax.swing.JComboBox<String> cmbCustomer;
    private javax.swing.JComboBox<String> cmbItem;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel lblBalance;
    private javax.swing.JLabel lblCustomer;
    private javax.swing.JLabel lblItem;
    private javax.swing.JLabel lblOrderDate;
    private javax.swing.JLabel lblOrderId;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblOrderStatus;
    private javax.swing.JLabel lblUnitPrice;
    private javax.swing.JTextField txtBalance;
    private javax.swing.JTextField txtOrderDate;
    private javax.swing.JTextField txtOrderId;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JTextField txtUnitPrice;
    //GEN-END:variables
}
