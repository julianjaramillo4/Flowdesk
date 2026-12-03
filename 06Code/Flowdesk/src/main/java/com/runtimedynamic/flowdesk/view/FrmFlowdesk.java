package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.controller.UserController;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class FrmFlowdesk extends JFrame {

    private final CustomerController customerController = new CustomerController();
    private final OrderController orderController = new OrderController();
    private final MovementController movementController = new MovementController();
    private final CatalogController catalogController = new CatalogController();
    private final UserController userController = new UserController();

    private final JLabel lblCustomerCount = new JLabel("0");
    private final JLabel lblOrderCount = new JLabel("0");
    private final JLabel lblTotalBilled = new JLabel("$0.00");
    private final JLabel lblCashBalance = new JLabel("$0.00");
    private final JLabel lblIncome = new JLabel("Ingresos: $0.00");
    private final JLabel lblExpense = new JLabel("Egresos: $0.00");
    private final JLabel lblCatalogCount = new JLabel("Catálogo: 0 ítems");
    private final JLabel lblUserCount = new JLabel("Usuarios: 0 activos");
    private final DefaultTableModel recentOrdersModel = new DefaultTableModel(
            new String[]{"ID Orden", "Cliente", "Producto / Servicio", "Total", "Saldo", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public FrmFlowdesk() {
        setTitle("FlowDesk - Sistema de Gestión Integral | Imprenta Tumbaco");
        setSize(1120, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setJMenuBar(buildMenuBar());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(242, 245, 249));

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMainContent(), BorderLayout.CENTER);
        setContentPane(root);

        refreshDashboard();
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu mFlow = new JMenu("FlowDesk");
        JMenuItem miRefresh = new JMenuItem("Actualizar Panel");
        JMenuItem miLogout = new JMenuItem("Cerrar Sesión");
        JMenuItem miExit = new JMenuItem("Salir");
        miRefresh.addActionListener(e -> refreshDashboard());
        miLogout.addActionListener(e -> {
            AuthController.logout();
            dispose();
            new FrmLogin().setVisible(true);
        });
        miExit.addActionListener(e -> System.exit(0));
        mFlow.add(miRefresh);
        mFlow.add(miLogout);
        mFlow.addSeparator();
        mFlow.add(miExit);

        JMenu mGestion = new JMenu("Gestión");
        JMenuItem miCustomers = new JMenuItem("Clientes");
        JMenuItem miProducts = new JMenuItem("Productos y Servicios");
        JMenuItem miCategories = new JMenuItem("Categorías");
        JMenuItem miUsers = new JMenuItem("Usuarios");
        miUsers.setEnabled(AuthController.canManageUsers());
        miCustomers.addActionListener(e -> openDialog(new FrmCustomers(this)));
        miProducts.addActionListener(e -> openDialog(new FrmProducts(this)));
        miCategories.addActionListener(e -> openDialog(new FrmCategories(this)));
        miUsers.addActionListener(e -> openDialog(new FrmUsers(this)));
        mGestion.add(miCustomers);
        mGestion.add(miProducts);
        mGestion.add(miCategories);
        mGestion.add(miUsers);

        JMenu mOperaciones = new JMenu("Operaciones");
        JMenuItem miOrders = new JMenuItem("Órdenes de Trabajo");
        JMenuItem miPayments = new JMenuItem("Caja y Pagos");
        miPayments.setEnabled(AuthController.canAccessCash());
        miOrders.addActionListener(e -> openDialog(new FrmOrders(this)));
        miPayments.addActionListener(e -> openDialog(new FrmPayments(this)));
        mOperaciones.add(miOrders);
        mOperaciones.add(miPayments);

        JMenu mReportes = new JMenu("Reportes");
        JMenuItem miReports = new JMenuItem("Reportes y Resumen General");
        miReports.addActionListener(e -> openDialog(new FrmReports(this)));
        mReportes.add(miReports);

        bar.add(mFlow);
        bar.add(mGestion);
        bar.add(mOperaciones);
        bar.add(mReportes);
        return bar;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UiHelper.PRIMARY);
        sidebar.setPreferredSize(new Dimension(225, 640));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 16, 20, 16));

        JLabel lblBrand = new JLabel("IMPRENTA TUMBACO", SwingConstants.CENTER);
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblBrand.setForeground(new Color(180, 210, 230));
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 11));
        UiHelper.setLogo(lblBrand, 110, 44);

        JLabel lblApp = new JLabel("FlowDesk", SwingConstants.CENTER);
        lblApp.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblApp.setForeground(Color.WHITE);
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel lblNav = new JLabel("NAVEGACIÓN");
        lblNav.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblNav.setForeground(new Color(165, 198, 220));
        lblNav.setFont(new Font("Segoe UI", Font.BOLD, 11));

        sidebar.add(lblBrand);
        sidebar.add(Box.createVerticalStrut(18));
        sidebar.add(lblApp);
        sidebar.add(Box.createVerticalStrut(22));
        sidebar.add(lblNav);
        sidebar.add(Box.createVerticalStrut(10));

        JButton btnOverview = createNavButton("Resumen General", true);
        JButton btnCustomers = createNavButton("Clientes", false);
        JButton btnOrders = createNavButton("Órdenes de Trabajo", false);
        JButton btnPayments = createNavButton("Caja y Pagos", false);
        JButton btnProducts = createNavButton("Productos y Servicios", false);
        JButton btnCategories = createNavButton("Categorías", false);
        JButton btnReports = createNavButton("Reportes", false);
        JButton btnUsers = createNavButton("Usuarios", false);

        btnPayments.setEnabled(AuthController.canAccessCash());
        btnUsers.setEnabled(AuthController.canManageUsers());

        btnOverview.addActionListener(e -> refreshDashboard());
        btnCustomers.addActionListener(e -> openDialog(new FrmCustomers(this)));
        btnOrders.addActionListener(e -> openDialog(new FrmOrders(this)));
        btnPayments.addActionListener(e -> openDialog(new FrmPayments(this)));
        btnProducts.addActionListener(e -> openDialog(new FrmProducts(this)));
        btnCategories.addActionListener(e -> openDialog(new FrmCategories(this)));
        btnReports.addActionListener(e -> openDialog(new FrmReports(this)));
        btnUsers.addActionListener(e -> openDialog(new FrmUsers(this)));

        sidebar.add(btnOverview);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnCustomers);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnOrders);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnPayments);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnProducts);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnCategories);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnReports);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnUsers);
        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = new JButton("Cerrar Sesión");
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.setBackground(UiHelper.PRIMARY_DARK);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnLogout.addActionListener(e -> {
            AuthController.logout();
            dispose();
            new FrmLogin().setVisible(true);
        });
        UiHelper.styleActionButtons(btnLogout);
        sidebar.add(btnLogout);

        return sidebar;
    }

    private JButton createNavButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(active ? new Color(18, 96, 142) : UiHelper.PRIMARY_DARK);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(32, 110, 156), 1),
                BorderFactory.createEmptyBorder(0, 14, 0, 10)));
        UiHelper.styleActionButtons(btn);
        return btn;
    }

    private JPanel buildMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBackground(new Color(242, 245, 249));
        main.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("Panel de Control");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(UiHelper.TEXT);
        JLabel lblSub = new JLabel("Imprenta Tumbaco · Resumen operativo");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(100, 115, 130));
        titleBox.add(lblTitle);
        titleBox.add(lblSub);

        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topButtons.setOpaque(false);
        JButton btnRefresh = new JButton("Actualizar");
        btnRefresh.setBackground(Color.WHITE);
        btnRefresh.setPreferredSize(new Dimension(110, 34));
        JButton btnNewOrder = new JButton("+ Nueva Orden");
        btnNewOrder.setBackground(UiHelper.PRIMARY);
        btnNewOrder.setForeground(Color.WHITE);
        btnNewOrder.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnNewOrder.setPreferredSize(new Dimension(135, 34));
        UiHelper.styleActionButtons(btnRefresh, btnNewOrder);
        btnRefresh.addActionListener(e -> refreshDashboard());
        btnNewOrder.addActionListener(e -> openDialog(new FrmOrders(this)));
        topButtons.add(btnRefresh);
        topButtons.add(btnNewOrder);

        topBar.add(titleBox, BorderLayout.WEST);
        topBar.add(topButtons, BorderLayout.EAST);

        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        cardsRow.setOpaque(false);
        cardsRow.add(createMetricCard("CLIENTES", lblCustomerCount, "Registrados activos", UiHelper.PRIMARY));
        cardsRow.add(createMetricCard("ÓRDENES", lblOrderCount, "Trabajos registrados", UiHelper.CYAN));
        cardsRow.add(createMetricCard("FACTURADO", lblTotalBilled, "Total en órdenes", UiHelper.MAGENTA));
        cardsRow.add(createMetricCard("SALDO EN CAJA", lblCashBalance, "Ingresos menos egresos", UiHelper.SUCCESS));

        JPanel northContainer = new JPanel(new BorderLayout(0, 16));
        northContainer.setOpaque(false);
        northContainer.add(topBar, BorderLayout.NORTH);
        northContainer.add(cardsRow, BorderLayout.CENTER);

        JPanel centerSplit = new JPanel(new BorderLayout(16, 0));
        centerSplit.setOpaque(false);

        JPanel tableCard = new JPanel(new BorderLayout(0, 10));
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 230, 236)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel lblRecent = new JLabel("Órdenes de Trabajo Recientes");
        lblRecent.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblRecent.setForeground(UiHelper.TEXT);
        JButton btnViewAll = new JButton("Ver todas");
        btnViewAll.setBackground(Color.WHITE);
        btnViewAll.addActionListener(e -> openDialog(new FrmOrders(this)));
        UiHelper.styleActionButtons(btnViewAll);
        tableHeader.add(lblRecent, BorderLayout.WEST);
        tableHeader.add(btnViewAll, BorderLayout.EAST);

        JTable tblRecent = new JTable(recentOrdersModel);
        TableStyle.apply(tblRecent);
        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(tblRecent), BorderLayout.CENTER);

        JPanel sideSummary = new JPanel();
        sideSummary.setBackground(Color.WHITE);
        sideSummary.setPreferredSize(new Dimension(245, 360));
        sideSummary.setLayout(new BoxLayout(sideSummary, BoxLayout.Y_AXIS));
        sideSummary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 230, 236)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel lblCashTitle = new JLabel("Resumen de Caja");
        lblCashTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblCashTitle.setForeground(UiHelper.TEXT);
        lblCashTitle.setAlignmentX(LEFT_ALIGNMENT);

        lblIncome.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblIncome.setForeground(UiHelper.SUCCESS);
        lblIncome.setAlignmentX(LEFT_ALIGNMENT);

        lblExpense.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblExpense.setForeground(UiHelper.DANGER);
        lblExpense.setAlignmentX(LEFT_ALIGNMENT);

        lblCatalogCount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblCatalogCount.setForeground(new Color(90, 105, 120));
        lblCatalogCount.setAlignmentX(LEFT_ALIGNMENT);

        lblUserCount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUserCount.setForeground(new Color(90, 105, 120));
        lblUserCount.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblQuick = new JLabel("Accesos Rápidos");
        lblQuick.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblQuick.setForeground(UiHelper.TEXT);
        lblQuick.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnQuickClient = new JButton("+ Registrar Cliente");
        btnQuickClient.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnQuickClient.setAlignmentX(LEFT_ALIGNMENT);
        btnQuickClient.setBackground(new Color(235, 245, 252));
        btnQuickClient.setForeground(UiHelper.PRIMARY);
        btnQuickClient.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnQuickClient.addActionListener(e -> openDialog(new FrmCustomers(this)));

        JButton btnQuickMove = new JButton("+ Registrar Movimiento");
        btnQuickMove.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnQuickMove.setAlignmentX(LEFT_ALIGNMENT);
        btnQuickMove.setBackground(UiHelper.SUCCESS_BG);
        btnQuickMove.setForeground(UiHelper.SUCCESS);
        btnQuickMove.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnQuickMove.setEnabled(AuthController.canAccessCash());
        btnQuickMove.addActionListener(e -> openDialog(new FrmPayments(this)));

        UiHelper.styleActionButtons(btnQuickClient, btnQuickMove);

        sideSummary.add(lblCashTitle);
        sideSummary.add(Box.createVerticalStrut(12));
        sideSummary.add(lblIncome);
        sideSummary.add(Box.createVerticalStrut(6));
        sideSummary.add(lblExpense);
        sideSummary.add(Box.createVerticalStrut(14));
        sideSummary.add(lblCatalogCount);
        sideSummary.add(Box.createVerticalStrut(6));
        sideSummary.add(lblUserCount);
        sideSummary.add(Box.createVerticalStrut(22));
        sideSummary.add(lblQuick);
        sideSummary.add(Box.createVerticalStrut(10));
        sideSummary.add(btnQuickClient);
        sideSummary.add(Box.createVerticalStrut(8));
        sideSummary.add(btnQuickMove);

        centerSplit.add(tableCard, BorderLayout.CENTER);
        centerSplit.add(sideSummary, BorderLayout.EAST);

        main.add(northContainer, BorderLayout.NORTH);
        main.add(centerSplit, BorderLayout.CENTER);
        return main;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, String subtitle, Color accent) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 230, 236)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(new Color(100, 115, 130));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(accent);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(new Color(120, 132, 145));

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(lblSub);
        return card;
    }

    private void openDialog(javax.swing.JDialog dialog) {
        dialog.setVisible(true);
        refreshDashboard();
    }

    public final void refreshDashboard() {
        lblCustomerCount.setText(String.valueOf(customerController.findAll().size()));
        lblOrderCount.setText(String.valueOf(orderController.findAll().size()));
        lblTotalBilled.setText(String.format("$%.2f", orderController.getTotalBilled()));
        lblCashBalance.setText(String.format("$%.2f", movementController.getCashBalance()));
        lblIncome.setText(String.format("Ingresos: $%.2f", movementController.getTotalIncome()));
        lblExpense.setText(String.format("Egresos: $%.2f", movementController.getTotalExpense()));
        lblCatalogCount.setText("Catálogo: " + catalogController.findAll().size() + " ítems");
        lblUserCount.setText("Usuarios: " + userController.findAll().size() + " activos");

        recentOrdersModel.setRowCount(0);
        for (WorkOrder o : orderController.findAll()) {
            recentOrdersModel.addRow(new Object[]{
                o.getOrderId(),
                o.getCustomerName(),
                o.getItemName(),
                String.format("$%.2f", o.getTotal()),
                String.format("$%.2f", o.getBalance()),
                DisplayLabels.orderStatusToSpanish(o.getStatus())
            });
        }
    }
}
