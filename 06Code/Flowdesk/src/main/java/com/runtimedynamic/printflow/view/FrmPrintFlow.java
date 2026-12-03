package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.controller.AuthController;
import com.runtimedynamic.printflow.controller.CatalogController;
import com.runtimedynamic.printflow.controller.CustomerController;
import com.runtimedynamic.printflow.controller.MovementController;
import com.runtimedynamic.printflow.controller.OrderController;
import com.runtimedynamic.printflow.controller.UserController;
import com.runtimedynamic.printflow.model.WorkOrder;
import com.runtimedynamic.printflow.utils.DisplayLabels;
import com.runtimedynamic.printflow.utils.TableStyle;
import com.runtimedynamic.printflow.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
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

public class FrmPrintFlow extends JFrame {

    private final CustomerController customerController = new CustomerController();
    private final OrderController orderController = new OrderController();
    private final MovementController movementController = new MovementController();
    private final CatalogController catalogController = new CatalogController();
    private final UserController userController = new UserController();

    private final JLabel lblCustomersVal = new JLabel("0");
    private final JLabel lblOrdersVal = new JLabel("0");
    private final JLabel lblBilledVal = new JLabel("$0.00");
    private final JLabel lblBalanceVal = new JLabel("$0.00");
    private final JLabel lblIncome = new JLabel("Ingresos: $0.00");
    private final JLabel lblExpense = new JLabel("Egresos: $0.00");
    private final JLabel lblCatalogCount = new JLabel("Catálogo: 0 ítems");
    private final JLabel lblUsersCount = new JLabel("Usuarios: 0 activos");

    private final DefaultTableModel recentModel = new DefaultTableModel(
            new String[]{"ID", "Cliente", "Trabajo", "Total ($)", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRecent = new JTable(recentModel);

    public FrmPrintFlow() {
        setTitle("Panel Principal - PrintFlow");
        setSize(1120, 690);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        setJMenuBar(buildMenuBar());

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UiHelper.PRIMARY);
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));

        JLabel lblComp = new JLabel("IMPRENTA TUMBACO");
        lblComp.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblComp.setForeground(Color.BLACK);
        lblComp.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblBrand = new JLabel("PrintFlow");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblNav = new JLabel("NAVEGACIÓN");
        lblNav.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblNav.setForeground(new Color(170, 200, 225));
        lblNav.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(lblComp);
        sidebar.add(Box.createVerticalStrut(18));
        sidebar.add(lblBrand);
        sidebar.add(Box.createVerticalStrut(24));
        sidebar.add(lblNav);
        sidebar.add(Box.createVerticalStrut(8));

        JButton btnDash = navButton("Resumen General", true);
        JButton btnCustomers = navButton("Clientes", false);
        JButton btnOrders = navButton("Órdenes de Trabajo", false);
        JButton btnPayments = navButton("Caja y Pagos", false);
        JButton btnProducts = navButton("Productos y Servicios", false);
        JButton btnCategories = navButton("Categorías", false);
        JButton btnReports = navButton("Reportes", false);
        JButton btnUsers = navButton("Usuarios", false);

        sidebar.add(btnDash);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnCustomers);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnOrders);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnPayments);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnProducts);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnCategories);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnReports);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(btnUsers);

        JPanel main = new JPanel(new BorderLayout(0, 14));
        main.setBackground(UiHelper.BG_LIGHT);
        main.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UiHelper.BG_LIGHT);
        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setBackground(UiHelper.BG_LIGHT);
        JLabel lblTitle = new JLabel("Panel de Control");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(UiHelper.TEXT);
        JLabel lblSub = new JLabel("Imprenta Tumbaco · Resumen operativo");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        titleBox.add(lblTitle);
        titleBox.add(lblSub);

        JPanel topBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topBtns.setBackground(UiHelper.BG_LIGHT);
        JButton btnRefresh = UiHelper.createButton("Actualizar", Color.WHITE, UiHelper.TEXT);
        JButton btnNewOrder = UiHelper.createButton("+ Nueva Orden", UiHelper.PRIMARY, Color.WHITE);
        btnNewOrder.setPreferredSize(new Dimension(135, 34));
        topBtns.add(btnRefresh);
        topBtns.add(btnNewOrder);

        topBar.add(titleBox, BorderLayout.WEST);
        topBar.add(topBtns, BorderLayout.EAST);

        JPanel kpis = new JPanel(new GridLayout(1, 4, 14, 0));
        kpis.setBackground(UiHelper.BG_LIGHT);
        kpis.add(kpiCard("CLIENTES", lblCustomersVal, UiHelper.PRIMARY, "Registrados activos"));
        kpis.add(kpiCard("ÓRDENES", lblOrdersVal, UiHelper.CYAN, "Trabajos registrados"));
        kpis.add(kpiCard("FACTURADO", lblBilledVal, UiHelper.MAGENTA, "Total en órdenes"));
        kpis.add(kpiCard("SALDO EN CAJA", lblBalanceVal, UiHelper.SUCCESS, "Ingresos menos egresos"));

        JPanel bottomGrid = new JPanel(new BorderLayout(14, 0));
        bottomGrid.setBackground(UiHelper.BG_LIGHT);

        JPanel leftCard = new JPanel(new BorderLayout(0, 10));
        leftCard.setBackground(Color.WHITE);
        leftCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        JPanel leftHeader = new JPanel(new BorderLayout());
        leftHeader.setBackground(Color.WHITE);
        JLabel lblRecent = new JLabel("Órdenes de Trabajo Recientes");
        lblRecent.setFont(new Font("Segoe UI", Font.BOLD, 15));
        JButton btnSeeAll = UiHelper.createButton("Ver todas", Color.WHITE, UiHelper.TEXT);
        btnSeeAll.setPreferredSize(new Dimension(95, 28));
        leftHeader.add(lblRecent, BorderLayout.WEST);
        leftHeader.add(btnSeeAll, BorderLayout.EAST);
        TableStyle.apply(tblRecent);
        leftCard.add(leftHeader, BorderLayout.NORTH);
        leftCard.add(new JScrollPane(tblRecent), BorderLayout.CENTER);

        JPanel rightCard = new JPanel();
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));
        rightCard.setBackground(Color.WHITE);
        rightCard.setPreferredSize(new Dimension(250, 0));
        rightCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JLabel lblCashTitle = new JLabel("Resumen de Caja");
        lblCashTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblIncome.setForeground(UiHelper.SUCCESS);
        lblIncome.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblExpense.setForeground(UiHelper.DANGER);
        lblExpense.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCatalogCount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUsersCount.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel lblQuick = new JLabel("Accesos Rápidos");
        lblQuick.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JButton btnQuickClient = quickButton("+ Registrar Cliente", new Color(235, 245, 255), UiHelper.PRIMARY);
        JButton btnQuickMove = quickButton("+ Registrar Movimiento", new Color(235, 250, 240), UiHelper.SUCCESS);
        JButton btnQuickCatalog = quickButton("Ver Catálogo", new Color(252, 240, 248), UiHelper.MAGENTA);

        rightCard.add(lblCashTitle);
        rightCard.add(Box.createVerticalStrut(10));
        rightCard.add(lblIncome);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(lblExpense);
        rightCard.add(Box.createVerticalStrut(8));
        rightCard.add(lblCatalogCount);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(lblUsersCount);
        rightCard.add(Box.createVerticalStrut(18));
        rightCard.add(lblQuick);
        rightCard.add(Box.createVerticalStrut(10));
        rightCard.add(btnQuickClient);
        rightCard.add(Box.createVerticalStrut(8));
        rightCard.add(btnQuickMove);
        rightCard.add(Box.createVerticalStrut(8));
        rightCard.add(btnQuickCatalog);

        bottomGrid.add(leftCard, BorderLayout.CENTER);
        bottomGrid.add(rightCard, BorderLayout.EAST);

        JPanel topStack = new JPanel(new BorderLayout(0, 14));
        topStack.setBackground(UiHelper.BG_LIGHT);
        topStack.add(topBar, BorderLayout.NORTH);
        topStack.add(kpis, BorderLayout.SOUTH);

        main.add(topStack, BorderLayout.NORTH);
        main.add(bottomGrid, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(main, BorderLayout.CENTER);

        btnDash.addActionListener(e -> refreshDashboard());
        btnRefresh.addActionListener(e -> refreshDashboard());
        btnCustomers.addActionListener(e -> new FrmCustomers().setVisible(true));
        btnQuickClient.addActionListener(e -> new FrmCustomers().setVisible(true));
        btnOrders.addActionListener(e -> new FrmOrders().setVisible(true));
        btnNewOrder.addActionListener(e -> new FrmOrders().setVisible(true));
        btnSeeAll.addActionListener(e -> new FrmOrders().setVisible(true));
        btnPayments.addActionListener(e -> new FrmPayments().setVisible(true));
        btnQuickMove.addActionListener(e -> new FrmPayments().setVisible(true));
        btnProducts.addActionListener(e -> new FrmProducts().setVisible(true));
        btnQuickCatalog.addActionListener(e -> new FrmProducts().setVisible(true));
        btnCategories.addActionListener(e -> new FrmCategories().setVisible(true));
        btnReports.addActionListener(e -> new FrmReports().setVisible(true));
        btnUsers.addActionListener(e -> new FrmUsers().setVisible(true));

        refreshDashboard();
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu mSystem = new JMenu("PrintFlow");
        JMenuItem miLogout = new JMenuItem("Cerrar sesión");
        JMenuItem miExit = new JMenuItem("Salir");
        miLogout.addActionListener(e -> {
            AuthController.logout();
            dispose();
            new FrmLogin().setVisible(true);
        });
        miExit.addActionListener(e -> System.exit(0));
        mSystem.add(miLogout);
        mSystem.add(miExit);

        JMenu mMgmt = new JMenu("Gestión");
        JMenuItem miCust = new JMenuItem("Clientes");
        JMenuItem miProd = new JMenuItem("Productos y Servicios");
        JMenuItem miCat = new JMenuItem("Categorías");
        JMenuItem miUser = new JMenuItem("Usuarios");
        miCust.addActionListener(e -> new FrmCustomers().setVisible(true));
        miProd.addActionListener(e -> new FrmProducts().setVisible(true));
        miCat.addActionListener(e -> new FrmCategories().setVisible(true));
        miUser.addActionListener(e -> new FrmUsers().setVisible(true));
        mMgmt.add(miCust);
        mMgmt.add(miProd);
        mMgmt.add(miCat);
        mMgmt.add(miUser);

        JMenu mOps = new JMenu("Operaciones");
        JMenuItem miOrd = new JMenuItem("Órdenes de Trabajo");
        JMenuItem miPay = new JMenuItem("Caja y Pagos");
        miOrd.addActionListener(e -> new FrmOrders().setVisible(true));
        miPay.addActionListener(e -> new FrmPayments().setVisible(true));
        mOps.add(miOrd);
        mOps.add(miPay);

        JMenu mRep = new JMenu("Reportes");
        JMenuItem miRep = new JMenuItem("Resumen General");
        miRep.addActionListener(e -> new FrmReports().setVisible(true));
        mRep.add(miRep);

        bar.add(mSystem);
        bar.add(mMgmt);
        bar.add(mOps);
        bar.add(mRep);
        return bar;
    }

    public final void refreshDashboard() {
        lblCustomersVal.setText(String.valueOf(customerController.findAll().size()));
        lblOrdersVal.setText(String.valueOf(orderController.findAll().size()));
        lblBilledVal.setText(String.format("$%.2f", orderController.getTotalBilled()));
        lblBalanceVal.setText(String.format("$%.2f", movementController.getCashBalance()));
        lblIncome.setText(String.format("Ingresos: $%.2f", movementController.getTotalIncome()));
        lblExpense.setText(String.format("Egresos: $%.2f", movementController.getTotalExpense()));
        lblCatalogCount.setText("Catálogo: " + catalogController.findAll().size() + " ítems");
        lblUsersCount.setText("Usuarios: " + userController.findAll().size() + " activos");

        recentModel.setRowCount(0);
        for (WorkOrder o : orderController.findAll()) {
            recentModel.addRow(new Object[]{
                o.getOrderId(),
                o.getCustomerName(),
                o.getItemName(),
                String.format("%.2f", o.getTotal()),
                DisplayLabels.orderStatusToSpanish(o.getStatus())
            });
        }
    }

    private JButton navButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(active ? new Color(20, 100, 145) : UiHelper.PRIMARY_DARK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton quickButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel kpiCard(String title, JLabel valueLabel, Color accent, String subtitle) {
        JPanel card = new JPanel(new GridLayout(3, 1, 0, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel lblT = new JLabel(title);
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblT.setForeground(Color.GRAY);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(accent);
        JLabel lblS = new JLabel(subtitle);
        lblS.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblS.setForeground(Color.GRAY);
        card.add(lblT);
        card.add(valueLabel);
        card.add(lblS);
        return card;
    }
}
