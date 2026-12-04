package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.controller.UserController;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

public class FrmFlowdesk extends javax.swing.JFrame {

    private static final int SIDEBAR_EXPANDED_WIDTH = 232;
    private final CustomerController customerController = new CustomerController();
    private final OrderController orderController = new OrderController();
    private final MovementController movementController = new MovementController();
    private final CatalogController catalogController = new CatalogController();
    private final UserController userController = new UserController();
    private int currentSidebarWidth = 0;
    private boolean menuExpanded = false;
    private Timer menuTimer;

    public FrmFlowdesk() {
        initComponents();
        setMinimumSize(new Dimension(1040, 620));
        setSize(1140, 680);
        setLocationRelativeTo(null);
        applyDashboardStyle();
        applySidebarWidth(0);
        loadSession();
        refreshDashboard();
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                setActiveNav(btnNavDashboard);
                refreshDashboard();
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {//GEN-BEGIN:initComponents

        pnlSidebar = new javax.swing.JPanel();
        lblBrandSub = new javax.swing.JLabel();
        lblBrand = new javax.swing.JLabel();
        lblNavTitle = new javax.swing.JLabel();
        btnNavDashboard = new javax.swing.JButton();
        btnNavCustomers = new javax.swing.JButton();
        btnNavOrders = new javax.swing.JButton();
        btnNavPayments = new javax.swing.JButton();
        btnNavProducts = new javax.swing.JButton();
        btnNavCategories = new javax.swing.JButton();
        btnNavReports = new javax.swing.JButton();
        btnNavGenerateReports = new javax.swing.JButton();
        btnNavUsers = new javax.swing.JButton();
        lblUserSession = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        pnlMainArea = new javax.swing.JPanel();
        pnlTopBar = new javax.swing.JPanel();
        btnToggleMenu = new javax.swing.JButton();
        lblDashTitle = new javax.swing.JLabel();
        lblDashSubtitle = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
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
        lblActionsTitle = new javax.swing.JLabel();
        btnQuickCustomer = new javax.swing.JButton();
        btnQuickPayment = new javax.swing.JButton();
        btnQuickReport = new javax.swing.JButton();
        btnQuickGenerateReport = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FlowDesk · Panel de Control - Imprenta Tumbaco");

        pnlSidebar.setBackground(new java.awt.Color(15, 74, 108));

        lblBrandSub.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrandSub.setText("IMPRENTA TUMBACO");

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 22));
        lblBrand.setForeground(new java.awt.Color(255, 255, 255));
        lblBrand.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrand.setText("FlowDesk");

        lblNavTitle.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblNavTitle.setForeground(new java.awt.Color(140, 170, 200));
        lblNavTitle.setText("NAVEGACIÓN");

        btnNavDashboard.setBackground(new java.awt.Color(11, 74, 111));
        btnNavDashboard.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnNavDashboard.setForeground(new java.awt.Color(255, 255, 255));
        btnNavDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavDashboard.setText("Resumen General");
        btnNavDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavDashboardActionPerformed(evt);
            }
        });

        btnNavCustomers.setBackground(new java.awt.Color(7, 52, 80));
        btnNavCustomers.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnNavCustomers.setForeground(new java.awt.Color(214, 232, 243));
        btnNavCustomers.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavCustomers.setText("Clientes");
        btnNavCustomers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavCustomersActionPerformed(evt);
            }
        });

        btnNavOrders.setBackground(new java.awt.Color(7, 52, 80));
        btnNavOrders.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnNavOrders.setForeground(new java.awt.Color(214, 232, 243));
        btnNavOrders.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavOrders.setText("Órdenes de Trabajo");
        btnNavOrders.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavOrdersActionPerformed(evt);
            }
        });

        btnNavPayments.setBackground(new java.awt.Color(7, 52, 80));
        btnNavPayments.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnNavPayments.setForeground(new java.awt.Color(214, 232, 243));
        btnNavPayments.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavPayments.setText("Caja y Pagos");
        btnNavPayments.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavPaymentsActionPerformed(evt);
            }
        });

        btnNavProducts.setBackground(new java.awt.Color(7, 52, 80));
        btnNavProducts.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnNavProducts.setForeground(new java.awt.Color(214, 232, 243));
        btnNavProducts.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavProducts.setText("Productos y Servicios");
        btnNavProducts.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavProductsActionPerformed(evt);
            }
        });

        btnNavCategories.setBackground(new java.awt.Color(7, 52, 80));
        btnNavCategories.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnNavCategories.setForeground(new java.awt.Color(214, 232, 243));
        btnNavCategories.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavCategories.setText("Categorías");
        btnNavCategories.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavCategoriesActionPerformed(evt);
            }
        });

        btnNavReports.setBackground(new java.awt.Color(7, 52, 80));
        btnNavReports.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnNavReports.setForeground(new java.awt.Color(214, 232, 243));
        btnNavReports.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavReports.setText("Reportes");
        btnNavReports.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavReportsActionPerformed(evt);
            }
        });

        btnNavGenerateReports.setBackground(new java.awt.Color(7, 52, 80));
        btnNavGenerateReports.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnNavGenerateReports.setForeground(new java.awt.Color(214, 232, 243));
        btnNavGenerateReports.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavGenerateReports.setText("Generar Reportes");
        btnNavGenerateReports.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavGenerateReportsActionPerformed(evt);
            }
        });

        btnNavUsers.setBackground(new java.awt.Color(7, 52, 80));
        btnNavUsers.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnNavUsers.setForeground(new java.awt.Color(214, 232, 243));
        btnNavUsers.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavUsers.setText("Usuarios");
        btnNavUsers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavUsersActionPerformed(evt);
            }
        });

        lblUserSession.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblUserSession.setForeground(new java.awt.Color(214, 232, 243));
        lblUserSession.setText("Sesión activa");

        btnLogout.setBackground(new java.awt.Color(198, 40, 40));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setText("Cerrar sesión");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlSidebarLayout = new javax.swing.GroupLayout(pnlSidebar);
        pnlSidebar.setLayout(pnlSidebarLayout);
        pnlSidebarLayout.setHorizontalGroup(
            pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSidebarLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblBrandSub, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(lblBrand, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(lblNavTitle)
                    .addComponent(btnNavDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnNavCustomers, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnNavOrders, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnNavPayments, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnNavProducts, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnNavCategories, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnNavReports, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnNavGenerateReports, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnNavUsers, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(lblUserSession, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnLogout, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        pnlSidebarLayout.setVerticalGroup(
            pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSidebarLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblBrandSub, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblBrand)
                .addGap(16, 16, 16)
                .addComponent(lblNavTitle)
                .addGap(6, 6, 6)
                .addComponent(btnNavDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(btnNavCustomers, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(btnNavOrders, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(btnNavPayments, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(btnNavProducts, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(btnNavCategories, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(btnNavReports, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(btnNavGenerateReports, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(btnNavUsers, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 20, Short.MAX_VALUE)
                .addComponent(lblUserSession)
                .addGap(6, 6, 6)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        pnlMainArea.setBackground(new java.awt.Color(244, 246, 249));

        pnlTopBar.setBackground(new java.awt.Color(255, 255, 255));

        btnToggleMenu.setBackground(new java.awt.Color(15, 74, 108));
        btnToggleMenu.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnToggleMenu.setForeground(new java.awt.Color(255, 255, 255));
        btnToggleMenu.setText("");
        btnToggleMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnToggleMenuActionPerformed(evt);
            }
        });

        lblDashTitle.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblDashTitle.setForeground(new java.awt.Color(26, 37, 48));
        lblDashTitle.setText("Panel de Control");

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

        btnQuickOrder.setBackground(new java.awt.Color(11, 74, 111));
        btnQuickOrder.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnQuickOrder.setForeground(new java.awt.Color(255, 255, 255));
        btnQuickOrder.setText("+ Nueva Orden");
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
                .addGap(16, 16, 16)
                .addComponent(btnToggleMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(pnlTopBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDashTitle)
                    .addComponent(lblDashSubtitle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnQuickOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );
        pnlTopBarLayout.setVerticalGroup(
            pnlTopBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopBarLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlTopBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnToggleMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlTopBarLayout.createSequentialGroup()
                        .addComponent(lblDashTitle)
                        .addGap(2, 2, 2)
                        .addComponent(lblDashSubtitle))
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnQuickOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(14, Short.MAX_VALUE))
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
        lblRecentTitle.setText("Órdenes de Trabajo Recientes");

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
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 490, Short.MAX_VALUE)
                    .addGroup(pnlRecentOrdersLayout.createSequentialGroup()
                        .addComponent(lblRecentTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cmbStatusFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(cmbStatusFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnOpenOrders))
                .addGap(10, 10, 10)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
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

        lblActionsTitle.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblActionsTitle.setForeground(new java.awt.Color(26, 37, 48));
        lblActionsTitle.setText("Accesos Rápidos");

        btnQuickCustomer.setBackground(new java.awt.Color(230, 242, 248));
        btnQuickCustomer.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnQuickCustomer.setForeground(new java.awt.Color(11, 74, 111));
        btnQuickCustomer.setText("+ Registrar Cliente");
        btnQuickCustomer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuickCustomerActionPerformed(evt);
            }
        });

        btnQuickPayment.setBackground(new java.awt.Color(230, 245, 232));
        btnQuickPayment.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnQuickPayment.setForeground(new java.awt.Color(27, 115, 64));
        btnQuickPayment.setText("+ Registrar Movimiento");
        btnQuickPayment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuickPaymentActionPerformed(evt);
            }
        });

        btnQuickReport.setBackground(new java.awt.Color(244, 246, 249));
        btnQuickReport.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnQuickReport.setForeground(new java.awt.Color(26, 37, 48));
        btnQuickReport.setText("Exportar / Imprimir");
        btnQuickReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuickReportActionPerformed(evt);
            }
        });

        btnQuickGenerateReport.setBackground(new java.awt.Color(27, 163, 220));
        btnQuickGenerateReport.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnQuickGenerateReport.setForeground(new java.awt.Color(255, 255, 255));
        btnQuickGenerateReport.setText("Generar Reportes");
        btnQuickGenerateReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuickGenerateReportActionPerformed(evt);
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
                    .addComponent(lblIncomeLine, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                    .addComponent(lblExpenseLine, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                    .addComponent(lblCatalogLine, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                    .addComponent(lblUsersLine, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                    .addComponent(lblActionsTitle)
                    .addComponent(btnQuickCustomer, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                    .addComponent(btnQuickPayment, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                    .addComponent(btnQuickReport, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                    .addComponent(btnQuickGenerateReport, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE))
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
                .addGap(22, 22, 22)
                .addComponent(lblActionsTitle)
                .addGap(10, 10, 10)
                .addComponent(btnQuickCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnQuickPayment, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnQuickReport, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnQuickGenerateReport, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                        .addComponent(pnlKpiCustomers, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlKpiOrders, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlKpiBilled, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlKpiCash, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE))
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
                .addGap(18, 18, 18)
                .addGroup(pnlMainAreaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlKpiCustomers, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlKpiOrders, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlKpiBilled, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlKpiCash, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlMainAreaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlRecentOrders, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlQuickSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlSidebar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlMainArea, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlSidebar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlMainArea, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    private void btnToggleMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnToggleMenuActionPerformed
        toggleMenu();
    }//GEN-LAST:event_btnToggleMenuActionPerformed

    private void btnNavDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavDashboardActionPerformed
        setActiveNav(btnNavDashboard);
        collapseMenu();
        refreshDashboard();
    }//GEN-LAST:event_btnNavDashboardActionPerformed

    private void btnNavCustomersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavCustomersActionPerformed
        setActiveNav(btnNavCustomers);
        collapseMenu();
        new FrmCustomers().setVisible(true);
    }//GEN-LAST:event_btnNavCustomersActionPerformed

    private void btnNavOrdersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavOrdersActionPerformed
        setActiveNav(btnNavOrders);
        collapseMenu();
        new FrmOrders().setVisible(true);
    }//GEN-LAST:event_btnNavOrdersActionPerformed

    private void btnNavPaymentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavPaymentsActionPerformed
        setActiveNav(btnNavPayments);
        collapseMenu();
        new FrmPayments().setVisible(true);
    }//GEN-LAST:event_btnNavPaymentsActionPerformed

    private void btnNavProductsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavProductsActionPerformed
        setActiveNav(btnNavProducts);
        collapseMenu();
        new FrmProducts().setVisible(true);
    }//GEN-LAST:event_btnNavProductsActionPerformed

    private void btnNavCategoriesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavCategoriesActionPerformed
        setActiveNav(btnNavCategories);
        collapseMenu();
        new FrmCategories().setVisible(true);
    }//GEN-LAST:event_btnNavCategoriesActionPerformed

    private void btnNavReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavReportsActionPerformed
        setActiveNav(btnNavReports);
        collapseMenu();
        new FrmReports().setVisible(true);
    }//GEN-LAST:event_btnNavReportsActionPerformed

    private void btnNavGenerateReportsActionPerformed(java.awt.event.ActionEvent evt) {
        setActiveNav(btnNavGenerateReports);
        collapseMenu();
        new FrmGenerateReport().setVisible(true);
    }

    private void btnNavUsersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavUsersActionPerformed
        setActiveNav(btnNavUsers);
        collapseMenu();
        new FrmUsers().setVisible(true);
    }//GEN-LAST:event_btnNavUsersActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        doLogout();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        refreshDashboard();
    }//GEN-LAST:event_btnRefreshActionPerformed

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

    private void btnQuickGenerateReportActionPerformed(java.awt.event.ActionEvent evt) {
        new FrmGenerateReport().setVisible(true);
    }

    private void cmbStatusFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusFilterActionPerformed
        refreshDashboard();
    }//GEN-LAST:event_cmbStatusFilterActionPerformed

    private void doLogout() {
        AuthController.logout();
        new FrmLogin().setVisible(true);
        dispose();
    }

    private void loadSession() {
        User current = AuthController.getCurrentUser();
        if (current != null) {
            String roleLabel = AuthController.toRoleLabel(current.getRole());
            setTitle("FlowDesk · Imprenta Tumbaco [Perfil: " + roleLabel + "]");
            lblDashTitle.setText("Panel de Control · " + roleLabel);
            lblUserSession.setText(roleLabel + ": " + current.getUsername());
            lblDashSubtitle.setText("Imprenta Tumbaco · Perfil activo: " + roleLabel + " (" + current.getUsername() + ")");
            applyRolePermissions(current.getRole());
        }
    }

    private void applyRolePermissions(String role) {
        String code = AuthController.toRoleCode(role);
        boolean isAdmin = "ADMIN".equals(code);
        boolean isManager = "MANAGER".equals(code);
        boolean isCashier = "CASHIER".equals(code);
        boolean isEmployee = "EMPLOYEE".equals(code);

        boolean canUsers = isAdmin;
        boolean canCustomers = isAdmin || isEmployee || isCashier;
        boolean canCategories = isAdmin || isEmployee;
        boolean canProducts = isAdmin || isEmployee || isCashier;
        boolean canOrders = isAdmin || isEmployee || isCashier;
        boolean canPayments = isAdmin || isCashier || isManager;
        boolean canReports = isAdmin || isManager;

        btnNavUsers.setVisible(canUsers);

        btnNavCustomers.setVisible(canCustomers);
        btnQuickCustomer.setVisible(canCustomers);

        btnNavCategories.setVisible(canCategories);
        btnNavProducts.setVisible(canProducts);

        btnNavOrders.setVisible(canOrders);
        btnQuickOrder.setVisible(canOrders);
        btnOpenOrders.setVisible(canOrders);

        btnNavPayments.setVisible(canPayments);
        btnQuickPayment.setVisible(canPayments);

        btnNavReports.setVisible(canReports);
        btnQuickReport.setVisible(canReports);
        boolean canGenerateReports = canReports || canPayments || canOrders;
        btnNavGenerateReports.setVisible(canGenerateReports);
        btnQuickGenerateReport.setVisible(canGenerateReports);
    }

    private void toggleMenu() {
        animateSidebar(!menuExpanded);
    }

    private void collapseMenu() {
        if (menuExpanded) {
            animateSidebar(false);
        }
    }

    private void animateSidebar(boolean expand) {
        menuExpanded = expand;
        int targetWidth = expand ? SIDEBAR_EXPANDED_WIDTH : 0;
        btnToggleMenu.setIcon(expand ? UiHelper.createCloseMenuIcon(Color.WHITE) : UiHelper.createHamburgerIcon(Color.WHITE));
        btnToggleMenu.setToolTipText(expand ? "Ocultar menú" : "Abrir menú");
        if (menuTimer != null && menuTimer.isRunning()) {
            menuTimer.stop();
        }
        if (expand && !pnlSidebar.isVisible()) {
            pnlSidebar.setVisible(true);
        }
        menuTimer = new Timer(10, e -> {
            int step = 28;
            if (expand) {
                currentSidebarWidth = Math.min(targetWidth, currentSidebarWidth + step);
            } else {
                currentSidebarWidth = Math.max(targetWidth, currentSidebarWidth - step);
            }
            applySidebarWidth(currentSidebarWidth);
            if (currentSidebarWidth == targetWidth) {
                ((Timer) e.getSource()).stop();
            }
        });
        menuTimer.start();
    }

    private void applySidebarWidth(int width) {
        currentSidebarWidth = width;
        pnlSidebar.setVisible(width > 0);
        Dimension size = new Dimension(width, pnlSidebar.getHeight());
        pnlSidebar.setPreferredSize(size);
        pnlSidebar.setMinimumSize(new Dimension(width, 0));
        pnlSidebar.setMaximumSize(new Dimension(width, Integer.MAX_VALUE));
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    private void applyDashboardStyle() {
        TableStyle.apply(tblRecentOrders);
        UiHelper.setLogo(lblBrandSub, 176, 132);
        btnToggleMenu.setIcon(UiHelper.createHamburgerIcon(Color.WHITE));
        btnToggleMenu.setText("");
        btnToggleMenu.setToolTipText("Abrir menú");
        UiHelper.styleFlatIconButton(btnToggleMenu, new Color(15, 74, 108), new Color(27, 163, 220));

        UiHelper.styleSidebarNavItem(btnNavDashboard, "dashboard", true, false);
        UiHelper.styleSidebarNavItem(btnNavCustomers, "customers", false, false);
        UiHelper.styleSidebarNavItem(btnNavOrders, "orders", false, false);
        UiHelper.styleSidebarNavItem(btnNavPayments, "payments", false, false);
        UiHelper.styleSidebarNavItem(btnNavProducts, "products", false, false);
        UiHelper.styleSidebarNavItem(btnNavCategories, "categories", false, false);
        UiHelper.styleSidebarNavItem(btnNavReports, "reports", false, false);
        UiHelper.styleSidebarNavItem(btnNavGenerateReports, "reports", false, false);
        UiHelper.styleSidebarNavItem(btnNavUsers, "users", false, false);
        UiHelper.styleSidebarNavItem(btnLogout, "logout", false, true);

        lblUserSession.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(255, 255, 255, 38)),
                BorderFactory.createEmptyBorder(10, 12, 2, 8)));

        Color border = new Color(213, 223, 232);
        pnlTopBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, border));
        styleKpiCard(pnlKpiCustomers, new Color(11, 74, 111), border);
        styleKpiCard(pnlKpiOrders, new Color(27, 163, 220), border);
        styleKpiCard(pnlKpiBilled, new Color(200, 30, 120), border);
        styleKpiCard(pnlKpiCash, new Color(27, 115, 64), border);
        pnlRecentOrders.setBorder(BorderFactory.createLineBorder(border, 1));
        pnlQuickSummary.setBorder(BorderFactory.createLineBorder(border, 1));

        JButton[] flatButtons = {
            btnRefresh, btnQuickOrder, btnQuickCustomer,
            btnQuickPayment, btnQuickReport, btnQuickGenerateReport
        };
        for (JButton button : flatButtons) {
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    private void setActiveNav(JButton active) {
        UiHelper.setSidebarNavSelected(btnNavDashboard, "dashboard", active == btnNavDashboard);
        UiHelper.setSidebarNavSelected(btnNavCustomers, "customers", active == btnNavCustomers);
        UiHelper.setSidebarNavSelected(btnNavOrders, "orders", active == btnNavOrders);
        UiHelper.setSidebarNavSelected(btnNavPayments, "payments", active == btnNavPayments);
        UiHelper.setSidebarNavSelected(btnNavProducts, "products", active == btnNavProducts);
        UiHelper.setSidebarNavSelected(btnNavCategories, "categories", active == btnNavCategories);
        UiHelper.setSidebarNavSelected(btnNavReports, "reports", active == btnNavReports);
        UiHelper.setSidebarNavSelected(btnNavGenerateReports, "reports", active == btnNavGenerateReports);
        UiHelper.setSidebarNavSelected(btnNavUsers, "users", active == btnNavUsers);
    }

    private void styleKpiCard(JPanel panel, Color accent, Color border) {
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, accent),
                BorderFactory.createMatteBorder(0, 1, 1, 1, border)));
    }

    private void refreshDashboard() {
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

        lblKpiCustomersValue.setText(String.valueOf(customersCount));
        lblKpiOrdersValue.setText(String.valueOf(orders.size()));
        lblKpiOrdersHint.setText(String.format(
                "Pend: %d · Proc: %d · Ent: %d",
                statusCounts.getOrDefault("WAITING", 0),
                statusCounts.getOrDefault("IN_PROGRESS", 0),
                statusCounts.getOrDefault("DELIVERED", 0)));
        lblKpiOrdersHint.setToolTipText(String.format(
                "Pendiente: %d | Aprobado: %d | En proceso: %d | Finalizado: %d | Entregado: %d",
                statusCounts.getOrDefault("WAITING", 0),
                statusCounts.getOrDefault("APPROVED", 0),
                statusCounts.getOrDefault("IN_PROGRESS", 0),
                statusCounts.getOrDefault("COMPLETED", 0),
                statusCounts.getOrDefault("DELIVERED", 0)));
        lblKpiBilledValue.setText(String.format(Locale.US, "$%.2f", billed));
        lblKpiBilledHint.setText(String.format(Locale.US, "Por cobrar: $%.2f", pendingDebt));
        lblKpiCashValue.setText(String.format(Locale.US, "$%.2f", balance));

        lblIncomeLine.setText(String.format(Locale.US, "Ingresos: $%.2f", income));
        lblExpenseLine.setText(String.format(Locale.US, "Egresos: $%.2f", expense));
        lblCatalogLine.setText("Catálogo: " + catalogCount + " ítems");
        lblUsersLine.setText("Usuarios: " + usersCount + " activos");

        String selectedFilter = cmbStatusFilter.getSelectedItem() == null ? "Todos" : String.valueOf(cmbStatusFilter.getSelectedItem());
        List<WorkOrder> visibleOrders = "Todos".equals(selectedFilter)
                ? orders
                : orderController.findByStatus(selectedFilter);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Orden", "Cliente", "Producto / Servicio", "Total", "Saldo", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (WorkOrder order : visibleOrders) {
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
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNavCategories;
    private javax.swing.JButton btnNavCustomers;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavGenerateReports;
    private javax.swing.JButton btnNavOrders;
    private javax.swing.JButton btnNavPayments;
    private javax.swing.JButton btnNavProducts;
    private javax.swing.JButton btnNavReports;
    private javax.swing.JButton btnNavUsers;
    private javax.swing.JButton btnOpenOrders;
    private javax.swing.JButton btnQuickCustomer;
    private javax.swing.JButton btnQuickGenerateReport;
    private javax.swing.JButton btnQuickOrder;
    private javax.swing.JButton btnQuickPayment;
    private javax.swing.JButton btnQuickReport;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnToggleMenu;
    private javax.swing.JComboBox<String> cmbStatusFilter;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblActionsTitle;
    private javax.swing.JLabel lblBrand;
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
    private javax.swing.JLabel lblNavTitle;
    private javax.swing.JLabel lblQuickTitle;
    private javax.swing.JLabel lblRecentTitle;
    private javax.swing.JLabel lblUserSession;
    private javax.swing.JLabel lblUsersLine;
    private javax.swing.JPanel pnlKpiBilled;
    private javax.swing.JPanel pnlKpiCash;
    private javax.swing.JPanel pnlKpiCustomers;
    private javax.swing.JPanel pnlKpiOrders;
    private javax.swing.JPanel pnlMainArea;
    private javax.swing.JPanel pnlQuickSummary;
    private javax.swing.JPanel pnlRecentOrders;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlTopBar;
    private javax.swing.JTable tblRecentOrders;
    //GEN-END:variables
}
