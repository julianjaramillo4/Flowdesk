package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.controller.UserController;
import com.runtimedynamic.flowdesk.dao.MongoConnection;
import com.runtimedynamic.flowdesk.model.Customer;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.PdfReportGenerator;
import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class FrmFlowdesk extends javax.swing.JFrame {

    private final CustomerController customerController = new CustomerController();
    private final OrderController orderController = new OrderController();
    private final MovementController movementController = new MovementController();
    private final CatalogController catalogController = new CatalogController();
    private final UserController userController = new UserController();
    private volatile boolean refreshing = false;
    private JButton btnMenuLogout;
    private double widgetBilled = 0.0;
    private double widgetCollected = 0.0;
    private double widgetIncome = 0.0;
    private double widgetExpense = 0.0;

    public FrmFlowdesk() {
        initComponents();
        applyDashboardStyle();
        loadSession();
        UiHelper.setWindowIcon(this);
        UiHelper.maximizeModuleWindow(this);
        refreshDashboardAsync();
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                setActiveNav(btnMenuHome);
                refreshDashboardAsync();
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {//GEN-BEGIN:initComponents

        pnlHeader = new javax.swing.JPanel();
        lblBrandLogo = new javax.swing.JLabel();
        lblBrand = new javax.swing.JLabel();
        lblBrandSub = new javax.swing.JLabel();
        pnlNavBar = new javax.swing.JPanel();
        btnMenuHome = new javax.swing.JButton();
        btnMenuOperations = new javax.swing.JButton();
        btnMenuCatalog = new javax.swing.JButton();
        btnMenuReports = new javax.swing.JButton();
        btnMenuConfig = new javax.swing.JButton();
        pnlCmyk = new javax.swing.JPanel();
        pnlCyan = new javax.swing.JPanel();
        pnlMagenta = new javax.swing.JPanel();
        pnlYellow = new javax.swing.JPanel();
        pnlBlack = new javax.swing.JPanel();
        pnlMainArea = new javax.swing.JPanel();
        pnlTopBar = new javax.swing.JPanel();
        lblDashTitle = new javax.swing.JLabel();
        lblDashSubtitle = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        btnQuickQuoter = new javax.swing.JButton();
        btnQuickOrder = new javax.swing.JButton();
        pnlKpiCustomers = new javax.swing.JPanel();
        lblKpiCustomersTitle = new javax.swing.JLabel();
        lblKpiCustomersValue = new javax.swing.JLabel();
        lblKpiCustomersHint = new javax.swing.JLabel();
        pnlKpiOrders = new javax.swing.JPanel();
        lblKpiOrdersTitle = new javax.swing.JLabel();
        lblKpiOrdersValue = new javax.swing.JLabel();
        lblKpiOrdersHint = new javax.swing.JLabel();
        pnlKpiBilled = new javax.swing.JPanel();
        lblKpiBilledTitle = new javax.swing.JLabel();
        lblKpiBilledValue = new javax.swing.JLabel();
        lblKpiBilledHint = new javax.swing.JLabel();
        pnlKpiCash = new javax.swing.JPanel();
        lblKpiCashTitle = new javax.swing.JLabel();
        lblKpiCashValue = new javax.swing.JLabel();
        lblKpiCashHint = new javax.swing.JLabel();
        pnlRecentOrders = new javax.swing.JPanel();
        lblRecentTitle = new javax.swing.JLabel();
        cmbStatusFilter = new javax.swing.JComboBox<>();
        btnOpenOrders = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRecentOrders = new javax.swing.JTable();
        pnlQuickSummary = new javax.swing.JPanel();
        lblQuickTitle = new javax.swing.JLabel();
        lblIncomeLine = new javax.swing.JLabel();
        lblExpenseLine = new javax.swing.JLabel();
        lblCatalogLine = new javax.swing.JLabel();
        lblUsersLine = new javax.swing.JLabel();
        pnlWidgetBars = new javax.swing.JPanel();
        lblActionsTitle = new javax.swing.JLabel();
        btnQuickCustomer = new javax.swing.JButton();
        btnQuickPayment = new javax.swing.JButton();
        btnQuickReport = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FlowDesk · Panel de Control - Imprenta Tumbaco");

        pnlHeader.setBackground(new java.awt.Color(15, 74, 108));

        lblBrandLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrandLogo.setText("IT");

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 18));
        lblBrand.setForeground(new java.awt.Color(255, 255, 255));
        lblBrand.setText("FlowDesk");

        lblBrandSub.setFont(new java.awt.Font("Segoe UI", 1, 10));
        lblBrandSub.setForeground(new java.awt.Color(242, 214, 61));
        lblBrandSub.setText("IMPRENTA TUMBACO");

        pnlNavBar.setBackground(new java.awt.Color(15, 74, 108));
        pnlNavBar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 2));

        btnMenuHome.setText("Inicio");
        btnMenuHome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenuHomeActionPerformed(evt);
            }
        });
        pnlNavBar.add(btnMenuHome);

        btnMenuOperations.setText("Operaciones");
        btnMenuOperations.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenuOperationsActionPerformed(evt);
            }
        });
        pnlNavBar.add(btnMenuOperations);

        btnMenuCatalog.setText("Catálogo");
        btnMenuCatalog.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenuCatalogActionPerformed(evt);
            }
        });
        pnlNavBar.add(btnMenuCatalog);

        btnMenuReports.setText("Reportes");
        btnMenuReports.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenuReportsActionPerformed(evt);
            }
        });
        pnlNavBar.add(btnMenuReports);

        btnMenuConfig.setText("Configuración");
        btnMenuConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenuConfigActionPerformed(evt);
            }
        });
        pnlNavBar.add(btnMenuConfig);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblBrandLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBrand)
                    .addComponent(lblBrandSub))
                .addGap(24, 24, 24)
                .addComponent(pnlNavBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblBrandLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblBrand)
                        .addGap(0, 0, 0)
                        .addComponent(lblBrandSub))
                    .addComponent(pnlNavBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(8, Short.MAX_VALUE))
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

        pnlMainArea.setBackground(new java.awt.Color(244, 246, 249));

        pnlTopBar.setBackground(new java.awt.Color(255, 255, 255));

        lblDashTitle.setFont(new java.awt.Font("Segoe UI", 1, 21));
        lblDashTitle.setForeground(new java.awt.Color(26, 37, 48));
        lblDashTitle.setText("¡Hola! Bienvenido a FlowDesk");

        lblDashSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblDashSubtitle.setForeground(new java.awt.Color(91, 107, 122));
        lblDashSubtitle.setText("Imprenta Tumbaco · Resumen operativo");

        btnRefresh.setBackground(new java.awt.Color(230, 242, 248));
        btnRefresh.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnRefresh.setForeground(new java.awt.Color(11, 74, 111));
        btnRefresh.setText("Actualizar");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        btnQuickQuoter.setBackground(new java.awt.Color(27, 163, 220));
        btnQuickQuoter.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnQuickQuoter.setForeground(new java.awt.Color(255, 255, 255));
        btnQuickQuoter.setText("Cotizador Rápido");
        btnQuickQuoter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuickQuoterActionPerformed(evt);
            }
        });

        btnQuickOrder.setBackground(new java.awt.Color(11, 74, 111));
        btnQuickOrder.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnQuickOrder.setForeground(new java.awt.Color(255, 255, 255));
        btnQuickOrder.setText("Nueva Orden");
        btnQuickOrder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuickOrderActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlTopBarLayout = new javax.swing.GroupLayout(pnlTopBar);
        pnlTopBar.setLayout(pnlTopBarLayout);
        pnlTopBarLayout.setHorizontalGroup(
            pnlTopBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopBarLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlTopBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDashTitle)
                    .addComponent(lblDashSubtitle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnQuickQuoter, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnQuickOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );
        pnlTopBarLayout.setVerticalGroup(
            pnlTopBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopBarLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlTopBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addGroup(pnlTopBarLayout.createSequentialGroup()
                        .addComponent(lblDashTitle)
                        .addGap(2, 2, 2)
                        .addComponent(lblDashSubtitle))
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnQuickQuoter, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnQuickOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pnlKpiCustomers.setBackground(new java.awt.Color(255, 255, 255));

        lblKpiCustomersTitle.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblKpiCustomersTitle.setForeground(new java.awt.Color(91, 107, 122));
        lblKpiCustomersTitle.setText("CLIENTES");

        lblKpiCustomersValue.setFont(new java.awt.Font("Segoe UI", 1, 26));
        lblKpiCustomersValue.setForeground(new java.awt.Color(11, 74, 111));
        lblKpiCustomersValue.setText("0");

        lblKpiCustomersHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblKpiCustomersHint.setForeground(new java.awt.Color(91, 107, 122));
        lblKpiCustomersHint.setText("Registrados activos");

        javax.swing.GroupLayout pnlKpiCustomersLayout = new javax.swing.GroupLayout(pnlKpiCustomers);
        pnlKpiCustomers.setLayout(pnlKpiCustomersLayout);
        pnlKpiCustomersLayout.setHorizontalGroup(
            pnlKpiCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKpiCustomersLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlKpiCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiCustomersTitle)
                    .addComponent(lblKpiCustomersValue)
                    .addComponent(lblKpiCustomersHint))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlKpiCustomersLayout.setVerticalGroup(
            pnlKpiCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKpiCustomersLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblKpiCustomersTitle)
                .addGap(6, 6, 6)
                .addComponent(lblKpiCustomersValue)
                .addGap(4, 4, 4)
                .addComponent(lblKpiCustomersHint)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlKpiOrders.setBackground(new java.awt.Color(255, 255, 255));

        lblKpiOrdersTitle.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblKpiOrdersTitle.setForeground(new java.awt.Color(91, 107, 122));
        lblKpiOrdersTitle.setText("ÓRDENES");

        lblKpiOrdersValue.setFont(new java.awt.Font("Segoe UI", 1, 26));
        lblKpiOrdersValue.setForeground(new java.awt.Color(27, 163, 220));
        lblKpiOrdersValue.setText("0");

        lblKpiOrdersHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblKpiOrdersHint.setForeground(new java.awt.Color(91, 107, 122));
        lblKpiOrdersHint.setText("Trabajos registrados");

        javax.swing.GroupLayout pnlKpiOrdersLayout = new javax.swing.GroupLayout(pnlKpiOrders);
        pnlKpiOrders.setLayout(pnlKpiOrdersLayout);
        pnlKpiOrdersLayout.setHorizontalGroup(
            pnlKpiOrdersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKpiOrdersLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlKpiOrdersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiOrdersTitle)
                    .addComponent(lblKpiOrdersValue)
                    .addComponent(lblKpiOrdersHint))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlKpiOrdersLayout.setVerticalGroup(
            pnlKpiOrdersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKpiOrdersLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblKpiOrdersTitle)
                .addGap(6, 6, 6)
                .addComponent(lblKpiOrdersValue)
                .addGap(4, 4, 4)
                .addComponent(lblKpiOrdersHint)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlKpiBilled.setBackground(new java.awt.Color(255, 255, 255));

        lblKpiBilledTitle.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblKpiBilledTitle.setForeground(new java.awt.Color(91, 107, 122));
        lblKpiBilledTitle.setText("FACTURADO");

        lblKpiBilledValue.setFont(new java.awt.Font("Segoe UI", 1, 26));
        lblKpiBilledValue.setForeground(new java.awt.Color(200, 30, 120));
        lblKpiBilledValue.setText("$0.00");

        lblKpiBilledHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblKpiBilledHint.setForeground(new java.awt.Color(91, 107, 122));
        lblKpiBilledHint.setText("Total en órdenes");

        javax.swing.GroupLayout pnlKpiBilledLayout = new javax.swing.GroupLayout(pnlKpiBilled);
        pnlKpiBilled.setLayout(pnlKpiBilledLayout);
        pnlKpiBilledLayout.setHorizontalGroup(
            pnlKpiBilledLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKpiBilledLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlKpiBilledLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiBilledTitle)
                    .addComponent(lblKpiBilledValue)
                    .addComponent(lblKpiBilledHint))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlKpiBilledLayout.setVerticalGroup(
            pnlKpiBilledLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKpiBilledLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblKpiBilledTitle)
                .addGap(6, 6, 6)
                .addComponent(lblKpiBilledValue)
                .addGap(4, 4, 4)
                .addComponent(lblKpiBilledHint)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlKpiCash.setBackground(new java.awt.Color(255, 255, 255));

        lblKpiCashTitle.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblKpiCashTitle.setForeground(new java.awt.Color(91, 107, 122));
        lblKpiCashTitle.setText("SALDO EN CAJA");

        lblKpiCashValue.setFont(new java.awt.Font("Segoe UI", 1, 26));
        lblKpiCashValue.setForeground(new java.awt.Color(27, 115, 64));
        lblKpiCashValue.setText("$0.00");

        lblKpiCashHint.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblKpiCashHint.setForeground(new java.awt.Color(91, 107, 122));
        lblKpiCashHint.setText("Ingresos menos egresos");

        javax.swing.GroupLayout pnlKpiCashLayout = new javax.swing.GroupLayout(pnlKpiCash);
        pnlKpiCash.setLayout(pnlKpiCashLayout);
        pnlKpiCashLayout.setHorizontalGroup(
            pnlKpiCashLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKpiCashLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlKpiCashLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiCashTitle)
                    .addComponent(lblKpiCashValue)
                    .addComponent(lblKpiCashHint))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlKpiCashLayout.setVerticalGroup(
            pnlKpiCashLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKpiCashLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblKpiCashTitle)
                .addGap(6, 6, 6)
                .addComponent(lblKpiCashValue)
                .addGap(4, 4, 4)
                .addComponent(lblKpiCashHint)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlRecentOrders.setBackground(new java.awt.Color(255, 255, 255));

        lblRecentTitle.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblRecentTitle.setForeground(new java.awt.Color(26, 37, 48));
        lblRecentTitle.setText("Órdenes de Trabajo Recientes (clic para ver comprobante)");

        cmbStatusFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Pendiente", "Aprobado", "En proceso", "Finalizado", "Entregado" }));
        cmbStatusFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStatusFilterActionPerformed(evt);
            }
        });

        btnOpenOrders.setText("Ver todas");
        btnOpenOrders.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenOrdersActionPerformed(evt);
            }
        });

        jScrollPane1.setViewportView(tblRecentOrders);

        javax.swing.GroupLayout pnlRecentOrdersLayout = new javax.swing.GroupLayout(pnlRecentOrders);
        pnlRecentOrders.setLayout(pnlRecentOrdersLayout);
        pnlRecentOrdersLayout.setHorizontalGroup(
            pnlRecentOrdersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRecentOrdersLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlRecentOrdersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
                    .addGroup(pnlRecentOrdersLayout.createSequentialGroup()
                        .addComponent(lblRecentTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cmbStatusFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnOpenOrders)))
                .addGap(16, 16, 16))
        );
        pnlRecentOrdersLayout.setVerticalGroup(
            pnlRecentOrdersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRecentOrdersLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlRecentOrdersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRecentTitle)
                    .addComponent(cmbStatusFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnOpenOrders))
                .addGap(10, 10, 10)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                .addGap(14, 14, 14))
        );

        pnlQuickSummary.setBackground(new java.awt.Color(255, 255, 255));

        lblQuickTitle.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblQuickTitle.setForeground(new java.awt.Color(26, 37, 48));
        lblQuickTitle.setText("Resumen de Caja");

        lblIncomeLine.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblIncomeLine.setForeground(new java.awt.Color(27, 115, 64));
        lblIncomeLine.setText("Ingresos: $0.00");

        lblExpenseLine.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblExpenseLine.setForeground(new java.awt.Color(198, 40, 40));
        lblExpenseLine.setText("Egresos: $0.00");

        lblCatalogLine.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblCatalogLine.setForeground(new java.awt.Color(91, 107, 122));
        lblCatalogLine.setText("Catálogo: 0 ítems");

        lblUsersLine.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblUsersLine.setForeground(new java.awt.Color(91, 107, 122));
        lblUsersLine.setText("Usuarios: 0 activos");

        pnlWidgetBars.setBackground(new java.awt.Color(244, 247, 250));
        pnlWidgetBars.setLayout(new java.awt.BorderLayout());

        lblActionsTitle.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblActionsTitle.setForeground(new java.awt.Color(26, 37, 48));
        lblActionsTitle.setText("Accesos Rápidos");

        btnQuickCustomer.setBackground(new java.awt.Color(230, 242, 248));
        btnQuickCustomer.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnQuickCustomer.setForeground(new java.awt.Color(11, 74, 111));
        btnQuickCustomer.setText("Registrar Cliente");
        btnQuickCustomer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuickCustomerActionPerformed(evt);
            }
        });

        btnQuickPayment.setBackground(new java.awt.Color(230, 245, 232));
        btnQuickPayment.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnQuickPayment.setForeground(new java.awt.Color(27, 115, 64));
        btnQuickPayment.setText("Registrar Movimiento");
        btnQuickPayment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuickPaymentActionPerformed(evt);
            }
        });

        btnQuickReport.setBackground(new java.awt.Color(200, 30, 120));
        btnQuickReport.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnQuickReport.setForeground(new java.awt.Color(255, 255, 255));
        btnQuickReport.setText("Reportes y PDF");
        btnQuickReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuickReportActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlQuickSummaryLayout = new javax.swing.GroupLayout(pnlQuickSummary);
        pnlQuickSummary.setLayout(pnlQuickSummaryLayout);
        pnlQuickSummaryLayout.setHorizontalGroup(
            pnlQuickSummaryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlQuickSummaryLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlQuickSummaryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblQuickTitle)
                    .addComponent(lblIncomeLine, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                    .addComponent(lblExpenseLine, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                    .addComponent(lblCatalogLine, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                    .addComponent(lblUsersLine, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                    .addComponent(pnlWidgetBars, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                    .addComponent(lblActionsTitle)
                    .addComponent(btnQuickCustomer, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                    .addComponent(btnQuickPayment, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                    .addComponent(btnQuickReport, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        pnlQuickSummaryLayout.setVerticalGroup(
            pnlQuickSummaryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlQuickSummaryLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblQuickTitle)
                .addGap(12, 12, 12)
                .addComponent(lblIncomeLine)
                .addGap(8, 8, 8)
                .addComponent(lblExpenseLine)
                .addGap(8, 8, 8)
                .addComponent(lblCatalogLine)
                .addGap(8, 8, 8)
                .addComponent(lblUsersLine)
                .addGap(12, 12, 12)
                .addComponent(pnlWidgetBars, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblActionsTitle)
                .addGap(10, 10, 10)
                .addComponent(btnQuickCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnQuickPayment, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnQuickReport, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlMainAreaLayout = new javax.swing.GroupLayout(pnlMainArea);
        pnlMainArea.setLayout(pnlMainAreaLayout);
        pnlMainAreaLayout.setHorizontalGroup(
            pnlMainAreaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlTopBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlMainAreaLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlMainAreaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlMainAreaLayout.createSequentialGroup()
                        .addComponent(pnlKpiCustomers, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlKpiOrders, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlKpiBilled, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlKpiCash, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE))
                    .addGroup(pnlMainAreaLayout.createSequentialGroup()
                        .addComponent(pnlRecentOrders, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlQuickSummary, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        pnlMainAreaLayout.setVerticalGroup(
            pnlMainAreaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainAreaLayout.createSequentialGroup()
                .addComponent(pnlTopBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(pnlMainAreaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlKpiCustomers, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlKpiOrders, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlKpiBilled, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlKpiCash, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16)
                .addGroup(pnlMainAreaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlRecentOrders, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlQuickSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlCmyk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlMainArea, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlCmyk, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlMainArea, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void btnMenuHomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenuHomeActionPerformed
        setActiveNav(btnMenuHome);
        refreshDashboardAsync();
    }//GEN-LAST:event_btnMenuHomeActionPerformed

    private void btnMenuOperationsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenuOperationsActionPerformed
        openOperationsMenu();
    }//GEN-LAST:event_btnMenuOperationsActionPerformed

    private void btnMenuCatalogActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenuCatalogActionPerformed
        openCatalogMenu();
    }//GEN-LAST:event_btnMenuCatalogActionPerformed

    private void btnMenuReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenuReportsActionPerformed
        openReportsMenu();
    }//GEN-LAST:event_btnMenuReportsActionPerformed

    private void btnMenuConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenuConfigActionPerformed
        openConfigMenu();
    }//GEN-LAST:event_btnMenuConfigActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        MongoConnection.invalidateAllCaches();
        refreshDashboardAsync();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnQuickQuoterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuickQuoterActionPerformed
        new FrmQuoter().setVisible(true);
    }//GEN-LAST:event_btnQuickQuoterActionPerformed

    private void btnQuickOrderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuickOrderActionPerformed
        new FrmOrders().setVisible(true);
    }//GEN-LAST:event_btnQuickOrderActionPerformed

    private void btnOpenOrdersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenOrdersActionPerformed
        new FrmOrders().setVisible(true);
    }//GEN-LAST:event_btnOpenOrdersActionPerformed

    private void btnQuickCustomerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuickCustomerActionPerformed
        new FrmCustomers().setVisible(true);
    }//GEN-LAST:event_btnQuickCustomerActionPerformed

    private void btnQuickPaymentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuickPaymentActionPerformed
        new FrmPayments().setVisible(true);
    }//GEN-LAST:event_btnQuickPaymentActionPerformed

    private void btnQuickReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuickReportActionPerformed
        new FrmReports().setVisible(true);
    }//GEN-LAST:event_btnQuickReportActionPerformed

    private void cmbStatusFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusFilterActionPerformed
        refreshDashboardAsync();
    }//GEN-LAST:event_cmbStatusFilterActionPerformed

    private JMenuItem createStyledMenuItem(String label, String iconKind, Runnable action) {
        JMenuItem item = new JMenuItem(label, UiHelper.createNavIcon(iconKind, UiHelper.PRIMARY));
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 16));
        item.addActionListener(e -> action.run());
        return item;
    }

    private JMenuItem createConfigMenuItem(String label, String iconKind, Runnable action) {
        JMenuItem item = new JMenuItem(label, UiHelper.createActionIcon(iconKind, UiHelper.PRIMARY));
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 16));
        item.addActionListener(e -> action.run());
        return item;
    }

    private void openOperationsMenu() {
        JPopupMenu menu = new JPopupMenu();
        if (AuthController.canAccessCustomers()) {
            menu.add(createStyledMenuItem("Clientes", "customers", () -> {
                setActiveNav(btnMenuOperations);
                new FrmCustomers().setVisible(true);
            }));
        }
        if (AuthController.canAccessOrders()) {
            menu.add(createStyledMenuItem("Órdenes de Trabajo", "orders", () -> {
                setActiveNav(btnMenuOperations);
                new FrmOrders().setVisible(true);
            }));
        }
        menu.add(createStyledMenuItem("Cotizador Rápido / Proformas", "quote", () -> {
            setActiveNav(btnMenuOperations);
            new FrmQuoter().setVisible(true);
        }));
        if (AuthController.canAccessCash()) {
            menu.add(createStyledMenuItem("Caja y Pagos", "payments", () -> {
                setActiveNav(btnMenuOperations);
                new FrmPayments().setVisible(true);
            }));
        }
        if (menu.getComponentCount() > 0) {
            menu.show(btnMenuOperations, 0, btnMenuOperations.getHeight() + 4);
        }
    }

    private void openCatalogMenu() {
        JPopupMenu menu = new JPopupMenu();
        if (AuthController.canAccessProducts()) {
            menu.add(createStyledMenuItem("Productos y Servicios", "products", () -> {
                setActiveNav(btnMenuCatalog);
                new FrmProducts().setVisible(true);
            }));
        }
        if (AuthController.canAccessCategories()) {
            menu.add(createStyledMenuItem("Categorías", "categories", () -> {
                setActiveNav(btnMenuCatalog);
                new FrmCategories().setVisible(true);
            }));
        }
        if (menu.getComponentCount() > 0) {
            menu.show(btnMenuCatalog, 0, btnMenuCatalog.getHeight() + 4);
        }
    }

    private void openReportsMenu() {
        JPopupMenu menu = new JPopupMenu();
        menu.add(createStyledMenuItem("Órdenes de Trabajo (PDF / Vista Previa)", "orders", () -> {
            setActiveNav(btnMenuReports);
            new FrmReports(FrmReports.REPORT_ORDERS).setVisible(true);
        }));
        menu.add(createStyledMenuItem("Cuentas por Cobrar", "reports", () -> {
            setActiveNav(btnMenuReports);
            new FrmReports(FrmReports.REPORT_RECEIVABLES).setVisible(true);
        }));
        if (AuthController.canAccessCash()) {
            menu.add(createStyledMenuItem("Movimientos de Caja (PDF / Vista Previa)", "payments", () -> {
                setActiveNav(btnMenuReports);
                new FrmReports(FrmReports.REPORT_CASH).setVisible(true);
            }));
        }
        menu.addSeparator();
        menu.add(createStyledMenuItem("Directorio de Clientes", "customers", () -> {
            setActiveNav(btnMenuReports);
            new FrmReports(FrmReports.REPORT_CUSTOMERS).setVisible(true);
        }));
        menu.add(createStyledMenuItem("Catálogo de Productos y Servicios", "products", () -> {
            setActiveNav(btnMenuReports);
            new FrmReports(FrmReports.REPORT_CATALOG).setVisible(true);
        }));
        menu.show(btnMenuReports, 0, btnMenuReports.getHeight() + 4);
    }

    private void openConfigMenu() {
        JPopupMenu menu = new JPopupMenu();
        if (AuthController.canManageUsers()) {
            menu.add(createStyledMenuItem("Gestión de Usuarios", "users", () -> {
                setActiveNav(btnMenuConfig);
                new FrmUsers().setVisible(true);
            }));
            menu.addSeparator();
        }
        boolean dark = UiHelper.isDarkMode();
        menu.add(createConfigMenuItem(
                dark ? "Cambiar a Modo Claro" : "Cambiar a Modo Oscuro",
                dark ? "sun" : "moon",
                UiHelper::toggleTheme));

        menu.add(createConfigMenuItem(
                "Sincronizar base de datos",
                "refresh",
                () -> {
                    MongoConnection.invalidateAllCaches();
                    refreshDashboardAsync();
                }));

        menu.add(createConfigMenuItem(
                "Manual de Usuario (PDF)",
                "pdf",
                () -> UiHelper.openUserManual(this)));

        menu.add(createConfigMenuItem(
                "Acerca de FlowDesk",
                "preview",
                () -> UiHelper.showInfoDialog(
                        this,
                        "Configuración y Estado del Sistema",
                        "FlowDesk · Imprenta Tumbaco\n"
                                + "Tema activo: " + (UiHelper.isDarkMode() ? "Modo Oscuro" : "Modo Claro") + "\n"
                                + "Carpeta de descargas: " + UiHelper.resolveDownloadsDirectory().toAbsolutePath())));

        menu.addSeparator();
        JMenuItem logoutItem = new JMenuItem(
                "Cerrar sesión",
                UiHelper.createNavIcon("logout", UiHelper.DANGER));
        logoutItem.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutItem.setForeground(UiHelper.DANGER);
        logoutItem.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 16));
        logoutItem.addActionListener(e -> doLogout());
        menu.add(logoutItem);

        menu.show(btnMenuConfig, 0, btnMenuConfig.getHeight() + 4);
    }

    private void doLogout() {
        AuthController.logout();
        new FrmLogin().setVisible(true);
        dispose();
    }

    private void loadSession() {
        User current = AuthController.getCurrentUser();
        if (current != null) {
            String roleLabel = AuthController.toRoleLabel(current.getRole());
            String summary = AuthController.getPermissionsSummary(current.getRole());
            setTitle("FlowDesk · Imprenta Tumbaco [" + roleLabel + ": " + current.getUsername() + "]");
            lblDashTitle.setText("¡Hola, " + current.getUsername() + "!");
            lblDashSubtitle.setText("Perfil " + roleLabel + " · " + summary);
            lblDashSubtitle.setToolTipText("Sesión activa: " + current.getUsername() + " (" + roleLabel + ") — " + summary);
            applyRolePermissions();
        }
    }

    private void applyRolePermissions() {
        boolean canCustomers = AuthController.canAccessCustomers();
        boolean canCategories = AuthController.canAccessCategories();
        boolean canProducts = AuthController.canAccessProducts();
        boolean canOrders = AuthController.canAccessOrders();
        boolean canPayments = AuthController.canAccessCash();
        boolean canReports = AuthController.canAccessReports() || AuthController.canAccessGenerateReports();

        btnMenuOperations.setVisible(canCustomers || canOrders || canPayments);
        btnMenuCatalog.setVisible(canProducts || canCategories);
        btnMenuReports.setVisible(canReports);

        btnQuickCustomer.setVisible(canCustomers);
        btnQuickOrder.setVisible(canOrders);
        btnOpenOrders.setVisible(canOrders);
        btnQuickPayment.setVisible(canPayments);
        btnQuickReport.setVisible(canReports);
    }

    private void applyDashboardStyle() {
        TableStyle.apply(tblRecentOrders);
        tblRecentOrders.setToolTipText("Haga clic en una orden para abrir su comprobante individual en vista previa");
        tblRecentOrders.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (tblRecentOrders.getSelectedRow() >= 0) {
                    previewSelectedOrder();
                }
            }
        });

        UiHelper.setLogo(lblBrandLogo, 48, 42);

        UiHelper.styleTopNavButton(btnMenuHome, "dashboard", true, false, false);
        UiHelper.styleTopNavButton(btnMenuOperations, "orders", false, false, true);
        UiHelper.styleTopNavButton(btnMenuCatalog, "products", false, false, true);
        UiHelper.styleTopNavButton(btnMenuReports, "reports", false, false, true);
        UiHelper.styleTopNavButton(btnMenuConfig, "config", false, false, true);

        btnMenuLogout = new JButton("Cerrar sesión");
        UiHelper.styleTopNavButton(btnMenuLogout, "logout", false, true);
        btnMenuLogout.setToolTipText("Cerrar la sesión actual y volver al inicio de sesión");
        btnMenuLogout.addActionListener(e -> doLogout());
        pnlNavBar.add(btnMenuLogout);
        pnlNavBar.revalidate();

        btnMenuHome.setToolTipText("Volver y actualizar el resumen general");
        btnMenuOperations.setToolTipText("Desplegar Clientes, Órdenes de Trabajo y Caja");
        btnMenuCatalog.setToolTipText("Desplegar Productos, Servicios y Categorías");
        btnMenuReports.setToolTipText("Desplegar reportes y exportación PDF");
        btnMenuConfig.setToolTipText("Usuarios, Modo Oscuro/Claro, Sincronización, Manual de Usuario y Salir");

        Color border = new Color(213, 223, 232);
        pnlTopBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, border));
        styleKpiCard(pnlKpiCustomers, new Color(11, 74, 111), border);
        styleKpiCard(pnlKpiOrders, new Color(27, 163, 220), border);
        styleKpiCard(pnlKpiBilled, new Color(200, 30, 120), border);
        styleKpiCard(pnlKpiCash, new Color(27, 115, 64), border);
        makeInteractiveWidget(pnlKpiCustomers, "Clic para abrir módulo de Clientes", () -> {
            if (AuthController.canAccessCustomers()) {
                new FrmCustomers().setVisible(true);
            }
        });
        makeInteractiveWidget(pnlKpiOrders, "Clic para abrir Órdenes de Trabajo", () -> {
            if (AuthController.canAccessOrders()) {
                new FrmOrders().setVisible(true);
            }
        });
        makeInteractiveWidget(pnlKpiBilled, "Clic para ver Cuentas por Cobrar y Facturación", () -> new FrmReports(FrmReports.REPORT_RECEIVABLES).setVisible(true));
        makeInteractiveWidget(pnlKpiCash, "Clic para abrir Caja y Pagos", () -> {
            if (AuthController.canAccessCash()) {
                new FrmPayments().setVisible(true);
            }
        });
        installSummaryChartWidget();
        pnlRecentOrders.setBorder(BorderFactory.createLineBorder(border, 1));
        pnlQuickSummary.setBorder(BorderFactory.createLineBorder(border, 1));

        btnRefresh.setToolTipText("Sincronizar nuevamente los datos desde la base de datos");
        btnQuickQuoter.setToolTipText("Abrir Cotizador Rápido para calcular presupuestos y proformas PDF al instante");
        btnQuickOrder.setToolTipText("Abrir módulo para crear una nueva orden de trabajo");
        btnOpenOrders.setToolTipText("Ir al listado completo de órdenes de trabajo");
        cmbStatusFilter.setToolTipText("Filtrar las órdenes mostradas por estado");
        btnQuickCustomer.setToolTipText("Ir al registro de clientes");
        btnQuickPayment.setToolTipText("Ir a Caja y Pagos para registrar ingresos o egresos");
        btnQuickReport.setToolTipText("Abrir centro de reportes con vista previa y exportación PDF");

        JButton[] flatButtons = {
            btnRefresh, btnQuickQuoter, btnQuickOrder, btnQuickCustomer,
            btnQuickPayment, btnQuickReport
        };
        for (JButton button : flatButtons) {
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        UiHelper.styleActionButtons(
                btnRefresh, btnQuickQuoter, btnQuickOrder, btnOpenOrders, btnQuickCustomer,
                btnQuickPayment, btnQuickReport);
    }

    private void previewSelectedOrder() {
        int row = tblRecentOrders.getSelectedRow();
        if (row < 0) {
            return;
        }
        String orderId = String.valueOf(tblRecentOrders.getValueAt(row, 0));
        WorkOrder order = orderController.findById(orderId);
        if (order == null) {
            return;
        }
        Customer customer = null;
        for (Customer c : customerController.findAll()) {
            if (order.getCustomerName() != null && order.getCustomerName().equalsIgnoreCase(c.getName())) {
                customer = c;
                break;
            }
        }
        Customer matchedCustomer = customer;
        String userDisplay = PdfReportGenerator.currentUserDisplay();
        String html = PdfReportGenerator.buildWorkOrderPreviewHtml(order, matchedCustomer, userDisplay);
        FrmReportPreview.showPreview(
                this,
                "Comprobante Individual - Orden " + order.getOrderId(),
                html,
                statusTarget -> PdfReportGenerator.promptAndSavePdf(
                        this,
                        statusTarget,
                        "comprobante_orden_" + order.getOrderId() + ".pdf",
                        path -> PdfReportGenerator.exportWorkOrderPdf(order, matchedCustomer, userDisplay, path)));
    }

    private void setActiveNav(JButton active) {
        UiHelper.setTopNavSelected(btnMenuHome, "dashboard", active == btnMenuHome);
        UiHelper.setTopNavSelected(btnMenuOperations, "orders", active == btnMenuOperations);
        UiHelper.setTopNavSelected(btnMenuCatalog, "products", active == btnMenuCatalog);
        UiHelper.setTopNavSelected(btnMenuReports, "reports", active == btnMenuReports);
        UiHelper.setTopNavSelected(btnMenuConfig, "config", active == btnMenuConfig);
    }

    private void styleKpiCard(JPanel panel, Color accent, Color border) {
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, accent),
                BorderFactory.createMatteBorder(0, 1, 1, 1, border)));
    }

    private void makeInteractiveWidget(JPanel card, String tooltip, Runnable onClick) {
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setToolTipText(tooltip);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }
        });
    }

    private void installSummaryChartWidget() {
        JPanel chartCanvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean dark = UiHelper.isDarkMode();
                Color bg = dark ? new Color(22, 33, 52) : new Color(244, 247, 250);
                Color track = dark ? new Color(51, 65, 85) : new Color(226, 232, 240);
                Color labelFg = dark ? new Color(203, 213, 225) : new Color(51, 65, 85);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                int pad = 10;
                int barW = Math.max(40, getWidth() - pad * 2);
                double collectRatio = widgetBilled > 0.009 ? Math.max(0.0, Math.min(1.0, widgetCollected / widgetBilled)) : 0.0;
                double cashTotal = widgetIncome + widgetExpense;
                double incomeRatio = cashTotal > 0.009 ? Math.max(0.0, Math.min(1.0, widgetIncome / cashTotal)) : 0.0;

                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.setColor(labelFg);
                g2.drawString(String.format(Locale.US, "Cobranza: %.0f%%", collectRatio * 100.0), pad, 20);
                g2.setColor(track);
                g2.fillRoundRect(pad, 26, barW, 12, 8, 8);
                g2.setColor(new Color(27, 163, 220));
                g2.fillRoundRect(pad, 26, Math.max(6, (int) (barW * collectRatio)), 12, 8, 8);

                g2.setColor(labelFg);
                g2.drawString(String.format(Locale.US, "Salud de Caja: %.0f%% ingresos", incomeRatio * 100.0), pad, 60);
                g2.setColor(track);
                g2.fillRoundRect(pad, 66, barW, 12, 8, 8);
                g2.setColor(new Color(27, 115, 64));
                g2.fillRoundRect(pad, 66, Math.max(6, (int) (barW * incomeRatio)), 12, 8, 8);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.setColor(dark ? new Color(148, 163, 184) : new Color(100, 116, 139));
                g2.drawString("Indicadores en vivo desde MongoDB", pad, 94);
                g2.dispose();
            }
        };
        chartCanvas.setOpaque(false);
        pnlWidgetBars.removeAll();
        pnlWidgetBars.add(chartCanvas, BorderLayout.CENTER);
        pnlWidgetBars.setToolTipText("Resumen visual de porcentaje de cobranza y proporción de ingresos en caja");
    }

    private record DashboardSnapshot(
            int customersCount,
            List<WorkOrder> orders,
            List<WorkOrder> visibleOrders,
            Map<String, Integer> statusCounts,
            double billed,
            double pendingDebt,
            double income,
            double expense,
            double balance,
            int catalogCount,
            int usersCount) {
    }

    private void refreshDashboardAsync() {
        if (refreshing) {
            return;
        }
        refreshing = true;
        String selectedFilter = cmbStatusFilter.getSelectedItem() == null ? "Todos" : String.valueOf(cmbStatusFilter.getSelectedItem());
        btnRefresh.setEnabled(false);

        new SwingWorker<DashboardSnapshot, Void>() {
            @Override
            protected DashboardSnapshot doInBackground() {
                int customersCount = customerController.findAll().size();
                List<WorkOrder> orders = orderController.findAll();
                Map<String, Integer> statusCounts = orderController.countByStatus(orders);
                double billed = orderController.getTotalBilled(orders);
                double pendingDebt = orderController.getTotalPendingBalance(orders);
                double income = movementController.getTotalIncome();
                double expense = movementController.getTotalExpense();
                double balance = movementController.getCashBalance();
                int catalogCount = catalogController.findAll().size();
                int usersCount = userController.findAll().size();
                List<WorkOrder> visibleOrders = "Todos".equals(selectedFilter)
                        ? orders
                        : orderController.findByStatus(selectedFilter);
                return new DashboardSnapshot(
                        customersCount, orders, visibleOrders, statusCounts,
                        billed, pendingDebt, income, expense, balance,
                        catalogCount, usersCount);
            }

            @Override
            protected void done() {
                refreshing = false;
                btnRefresh.setEnabled(true);
                try {
                    applySnapshot(get());
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }

    private void applySnapshot(DashboardSnapshot snap) {
        lblKpiCustomersValue.setText(String.valueOf(snap.customersCount()));
        lblKpiOrdersValue.setText(String.valueOf(snap.orders().size()));
        lblKpiOrdersHint.setText(String.format(
                "Pend: %d · Proc: %d · Ent: %d",
                snap.statusCounts().getOrDefault("WAITING", 0),
                snap.statusCounts().getOrDefault("IN_PROGRESS", 0),
                snap.statusCounts().getOrDefault("DELIVERED", 0)));
        lblKpiOrdersHint.setToolTipText(String.format(
                "Pendiente: %d | Aprobado: %d | En proceso: %d | Finalizado: %d | Entregado: %d",
                snap.statusCounts().getOrDefault("WAITING", 0),
                snap.statusCounts().getOrDefault("APPROVED", 0),
                snap.statusCounts().getOrDefault("IN_PROGRESS", 0),
                snap.statusCounts().getOrDefault("COMPLETED", 0),
                snap.statusCounts().getOrDefault("DELIVERED", 0)));
        lblKpiBilledValue.setText(String.format(Locale.US, "$%.2f", snap.billed()));
        lblKpiBilledHint.setText(String.format(Locale.US, "Por cobrar: $%.2f", snap.pendingDebt()));
        lblKpiCashValue.setText(String.format(Locale.US, "$%.2f", snap.balance()));

        lblIncomeLine.setText(String.format(Locale.US, "Ingresos: $%.2f", snap.income()));
        lblExpenseLine.setText(String.format(Locale.US, "Egresos: $%.2f", snap.expense()));
        lblCatalogLine.setText("Catálogo: " + snap.catalogCount() + " ítems");
        lblUsersLine.setText("Usuarios: " + snap.usersCount() + " activos");

        widgetBilled = snap.billed();
        widgetCollected = Math.max(0.0, snap.billed() - snap.pendingDebt());
        widgetIncome = snap.income();
        widgetExpense = snap.expense();
        pnlWidgetBars.repaint();

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"N.° Orden", "Cliente", "Producto / Servicio", "Total", "Saldo", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (WorkOrder order : snap.visibleOrders()) {
            model.addRow(new Object[]{
                order.getOrderId(),
                order.getCustomerName(),
                order.getItemsSummary(),
                String.format(Locale.US, "$%.2f", order.getTotal()),
                String.format(Locale.US, "$%.2f", order.getBalance()),
                DisplayLabels.orderStatusToSpanish(order.getStatus())
            });
        }
        tblRecentOrders.setModel(model);
    }

    //GEN-BEGIN:variables
    private javax.swing.JButton btnMenuCatalog;
    private javax.swing.JButton btnMenuConfig;
    private javax.swing.JButton btnMenuHome;
    private javax.swing.JButton btnMenuOperations;
    private javax.swing.JButton btnMenuReports;
    private javax.swing.JButton btnOpenOrders;
    private javax.swing.JButton btnQuickCustomer;
    private javax.swing.JButton btnQuickOrder;
    private javax.swing.JButton btnQuickPayment;
    private javax.swing.JButton btnQuickQuoter;
    private javax.swing.JButton btnQuickReport;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JComboBox<String> cmbStatusFilter;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblActionsTitle;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblBrandLogo;
    private javax.swing.JLabel lblBrandSub;
    private javax.swing.JLabel lblCatalogLine;
    private javax.swing.JLabel lblDashSubtitle;
    private javax.swing.JLabel lblDashTitle;
    private javax.swing.JLabel lblExpenseLine;
    private javax.swing.JLabel lblIncomeLine;
    private javax.swing.JLabel lblKpiBilledHint;
    private javax.swing.JLabel lblKpiBilledTitle;
    private javax.swing.JLabel lblKpiBilledValue;
    private javax.swing.JLabel lblKpiCashHint;
    private javax.swing.JLabel lblKpiCashTitle;
    private javax.swing.JLabel lblKpiCashValue;
    private javax.swing.JLabel lblKpiCustomersHint;
    private javax.swing.JLabel lblKpiCustomersTitle;
    private javax.swing.JLabel lblKpiCustomersValue;
    private javax.swing.JLabel lblKpiOrdersHint;
    private javax.swing.JLabel lblKpiOrdersTitle;
    private javax.swing.JLabel lblKpiOrdersValue;
    private javax.swing.JLabel lblQuickTitle;
    private javax.swing.JLabel lblRecentTitle;
    private javax.swing.JLabel lblUsersLine;
    private javax.swing.JPanel pnlBlack;
    private javax.swing.JPanel pnlCmyk;
    private javax.swing.JPanel pnlCyan;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlKpiBilled;
    private javax.swing.JPanel pnlKpiCash;
    private javax.swing.JPanel pnlKpiCustomers;
    private javax.swing.JPanel pnlKpiOrders;
    private javax.swing.JPanel pnlMagenta;
    private javax.swing.JPanel pnlMainArea;
    private javax.swing.JPanel pnlNavBar;
    private javax.swing.JPanel pnlQuickSummary;
    private javax.swing.JPanel pnlRecentOrders;
    private javax.swing.JPanel pnlTopBar;
    private javax.swing.JPanel pnlWidgetBars;
    private javax.swing.JPanel pnlYellow;
    private javax.swing.JTable tblRecentOrders;
    //GEN-END:variables
}
