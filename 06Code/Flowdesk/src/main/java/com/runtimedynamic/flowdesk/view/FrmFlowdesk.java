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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;

public class FrmFlowdesk extends javax.swing.JFrame {

    private static final Color BG_PAGE = new Color(246, 248, 250);
    private static final Color BORDER_LIGHT = new Color(208, 215, 222);
    private static final Color TEXT_MAIN = new Color(31, 35, 40);
    private static final Color TEXT_MUTED = new Color(89, 99, 110);
    private static final Color TAB_HOVER = new Color(243, 244, 246);
    private static final DateTimeFormatter SESSION_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final CustomerController customerController = new CustomerController();
    private final OrderController orderController = new OrderController();
    private final MovementController movementController = new MovementController();
    private final CatalogController catalogController = new CatalogController();
    private final UserController userController = new UserController();

    private JButton btnTabHome;
    private JButton btnTabOperations;
    private JButton btnTabCash;
    private JButton btnTabCatalog;
    private JButton btnTabReports;
    private JButton btnTabAdmin;
    private JButton activeTabButton;

    private JPanel pnlSearchBox;
    private JTextField txtQuickSearch;
    private JLabel lblUserChip;
    private JButton btnLogout;

    private JLabel lblHeroBadge;
    private JLabel lblHeroTitle;
    private JLabel lblHeroSubtitle;
    private JLabel lblInfoProgram;
    private JLabel lblInfoUser;
    private JLabel lblInfoRole;
    private JLabel lblInfoPermissions;

    private JPanel pnlKpiRow;
    private JPanel pnlKpiCustomers;
    private JLabel lblKpiCustomersValue;
    private JPanel pnlKpiOrders;
    private JLabel lblKpiOrdersValue;
    private JLabel lblKpiOrdersHint;
    private JPanel pnlKpiBilled;
    private JLabel lblKpiBilledValue;
    private JLabel lblKpiBilledHint;
    private JPanel pnlKpiCash;
    private JLabel lblKpiCashValue;

    private JPanel pnlRecentOrders;
    private javax.swing.JComboBox<String> cmbStatusFilter;
    private JButton btnRefresh;
    private JButton btnOpenOrders;
    private JTable tblRecentOrders;

    private JPanel pnlQuickSummary;
    private JLabel lblIncomeLine;
    private JLabel lblExpenseLine;
    private JLabel lblCatalogLine;
    private JLabel lblUsersLine;
    private JButton btnQuickOrder;
    private JButton btnQuickCustomer;
    private JButton btnQuickPayment;
    private JButton btnQuickGenerateReport;
    private JButton btnQuickReport;

    public FrmFlowdesk() {
        UiHelper.setWindowIcon(this);
        initUi();
        setMinimumSize(new Dimension(1060, 660));
        setSize(1180, 740);
        setLocationRelativeTo(null);
        loadSession();
        refreshDashboard();
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                setActiveTab(btnTabHome);
                refreshDashboard();
            }
        });
    }

    private void initUi() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FlowDesk · Menú Principal - Imprenta Tumbaco");
        getContentPane().setBackground(BG_PAGE);
        getContentPane().setLayout(new BorderLayout());

        JPanel pnlHeaderContainer = new JPanel();
        pnlHeaderContainer.setLayout(new BoxLayout(pnlHeaderContainer, BoxLayout.Y_AXIS));
        pnlHeaderContainer.add(buildCmykStrip());
        pnlHeaderContainer.add(buildTopNavBar());
        getContentPane().add(pnlHeaderContainer, BorderLayout.NORTH);

        JPanel pnlBody = new JPanel();
        pnlBody.setLayout(new BoxLayout(pnlBody, BoxLayout.Y_AXIS));
        pnlBody.setBackground(BG_PAGE);
        pnlBody.add(buildHeroSection());
        pnlBody.add(buildWorkspaceSection());

        JScrollPane scrollBody = new JScrollPane(pnlBody);
        scrollBody.setBorder(null);
        scrollBody.getVerticalScrollBar().setUnitIncrement(16);
        getContentPane().add(scrollBody, BorderLayout.CENTER);

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke('/'), "focusQuickSearch");
        getRootPane().getActionMap().put("focusQuickSearch", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (pnlSearchBox.isVisible()) {
                    txtQuickSearch.requestFocusInWindow();
                }
            }
        });
    }

    private JPanel buildCmykStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 4));
        strip.setPreferredSize(new Dimension(100, 4));
        strip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4));
        Color[] cmyk = {UiHelper.CYAN, UiHelper.MAGENTA, UiHelper.YELLOW, new Color(35, 31, 32)};
        for (Color color : cmyk) {
            JPanel p = new JPanel();
            p.setBackground(color);
            strip.add(p);
        }
        return strip;
    }

    private JPanel buildTopNavBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftGroup.setOpaque(false);

        JLabel lblLogo = new JLabel();
        lblLogo.setPreferredSize(new Dimension(38, 28));
        UiHelper.setLogo(lblLogo, 38, 28);
        leftGroup.add(lblLogo);

        JLabel lblBrand = new JLabel("FlowDesk");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBrand.setForeground(UiHelper.PRIMARY);
        lblBrand.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 12));
        leftGroup.add(lblBrand);

        btnTabHome = createNavTab("Inicio", false);
        btnTabOperations = createNavTab("Operaciones", true);
        btnTabCash = createNavTab("Caja y Pagos", true);
        btnTabCatalog = createNavTab("Catálogo", true);
        btnTabReports = createNavTab("Reportes", true);
        btnTabAdmin = createNavTab("Administración", true);

        btnTabHome.addActionListener(e -> {
            setActiveTab(btnTabHome);
            UiHelper.clearField(txtQuickSearch);
            refreshDashboard();
        });
        btnTabOperations.addActionListener(e -> showOperationsMenu());
        btnTabCash.addActionListener(e -> showCashMenu());
        btnTabCatalog.addActionListener(e -> showCatalogMenu());
        btnTabReports.addActionListener(e -> showReportsMenu());
        btnTabAdmin.addActionListener(e -> showAdminMenu());

        leftGroup.add(btnTabHome);
        leftGroup.add(btnTabOperations);
        leftGroup.add(btnTabCash);
        leftGroup.add(btnTabCatalog);
        leftGroup.add(btnTabReports);
        leftGroup.add(btnTabAdmin);
        setActiveTab(btnTabHome);

        JPanel rightGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightGroup.setOpaque(false);

        pnlSearchBox = new JPanel(new BorderLayout(6, 0));
        pnlSearchBox.setBackground(Color.WHITE);
        pnlSearchBox.setPreferredSize(new Dimension(220, 32));
        pnlSearchBox.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_LIGHT, 8),
                BorderFactory.createEmptyBorder(3, 10, 3, 6)));

        txtQuickSearch = new JTextField();
        txtQuickSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtQuickSearch.setBorder(null);
        txtQuickSearch.setOpaque(false);
        UiHelper.setPlaceholder(txtQuickSearch, "Buscar orden o cliente...", "Presione Enter para filtrar órdenes");
        txtQuickSearch.addActionListener(e -> refreshDashboard());

        JLabel lblSlashHint = new JLabel("/", SwingConstants.CENTER);
        lblSlashHint.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSlashHint.setForeground(TEXT_MUTED);
        lblSlashHint.setPreferredSize(new Dimension(20, 20));
        lblSlashHint.setBorder(new RoundedBorder(BORDER_LIGHT, 4));
        pnlSearchBox.add(txtQuickSearch, BorderLayout.CENTER);
        pnlSearchBox.add(lblSlashHint, BorderLayout.EAST);

        lblUserChip = new JLabel("Sesión");
        lblUserChip.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUserChip.setForeground(UiHelper.PRIMARY);
        lblUserChip.setOpaque(true);
        lblUserChip.setBackground(new Color(235, 243, 250));
        lblUserChip.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(185, 211, 232), 14),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)));

        btnLogout = new JButton("Cerrar sesión");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setForeground(UiHelper.DANGER);
        btnLogout.setBackground(new Color(255, 240, 240));
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.setPreferredSize(new Dimension(112, 32));
        btnLogout.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(239, 178, 178), 8),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        btnLogout.addActionListener(e -> doLogout());

        rightGroup.add(pnlSearchBox);
        rightGroup.add(lblUserChip);
        rightGroup.add(btnLogout);

        bar.add(leftGroup, BorderLayout.WEST);
        bar.add(rightGroup, BorderLayout.EAST);
        return bar;
    }

    private JButton createNavTab(String text, boolean hasDropdown) {
        JButton tab = new JButton(text);
        if (hasDropdown) {
            tab.setIcon(createDropdownChevronIcon());
            tab.setHorizontalTextPosition(SwingConstants.LEFT);
            tab.setIconTextGap(6);
        }
        tab.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tab.setForeground(TEXT_MAIN);
        tab.setBackground(Color.WHITE);
        tab.setOpaque(true);
        tab.setContentAreaFilled(true);
        tab.setFocusPainted(false);
        tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tab.setBorder(BorderFactory.createEmptyBorder(7, 11, 7, 11));
        tab.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (tab != activeTabButton) {
                    tab.setBackground(TAB_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (tab != activeTabButton) {
                    tab.setBackground(Color.WHITE);
                }
            }
        });
        return tab;
    }

    private Icon createDropdownChevronIcon() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c != null ? c.getForeground() : TEXT_MAIN);
                g2.setStroke(new java.awt.BasicStroke(1.5f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                int cy = y + 3;
                g2.drawPolyline(new int[]{x + 1, x + 4, x + 7}, new int[]{cy, cy + 3, cy}, 3);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 9;
            }

            @Override
            public int getIconHeight() {
                return 8;
            }
        };
    }

    private void setActiveTab(JButton tab) {
        JButton[] all = {btnTabHome, btnTabOperations, btnTabCash, btnTabCatalog, btnTabReports, btnTabAdmin};
        activeTabButton = tab;
        for (JButton btn : all) {
            if (btn == null) {
                continue;
            }
            boolean selected = (btn == tab);
            btn.setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 13));
            btn.setForeground(selected ? UiHelper.PRIMARY : TEXT_MAIN);
            btn.setBackground(selected ? new Color(240, 246, 252) : Color.WHITE);
            btn.setBorder(selected
                    ? BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 2, 0, UiHelper.PRIMARY),
                            BorderFactory.createEmptyBorder(7, 11, 5, 11))
                    : BorderFactory.createEmptyBorder(7, 11, 7, 11));
        }
    }

    private JPanel buildHeroSection() {
        JPanel hero = new JPanel(new GridBagLayout());
        hero.setBackground(Color.WHITE);
        hero.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 230, 236)),
                BorderFactory.createEmptyBorder(26, 28, 24, 28)));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 285));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);

        lblHeroBadge = new JLabel("Imprenta Tumbaco · Sistema Autorizado SRI · FlowDesk  ›");
        lblHeroBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblHeroBadge.setForeground(TEXT_MAIN);
        lblHeroBadge.setOpaque(true);
        lblHeroBadge.setBackground(BG_PAGE);
        lblHeroBadge.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_LIGHT, 18),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        hero.add(lblHeroBadge, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 6, 0);
        lblHeroTitle = new JLabel("FlowDesk · Imprenta Tumbaco", SwingConstants.CENTER);
        lblHeroTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblHeroTitle.setForeground(TEXT_MAIN);
        hero.add(lblHeroTitle, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 18, 0);
        lblHeroSubtitle = new JLabel("Sistema de Gestión de Órdenes de Trabajo, Clientes, Caja y Reportes PDF", SwingConstants.CENTER);
        lblHeroSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblHeroSubtitle.setForeground(TEXT_MUTED);
        hero.add(lblHeroSubtitle, gbc);

        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);

        JPanel infoCard = new JPanel(new GridLayout(1, 4, 14, 0));
        infoCard.setBackground(BG_PAGE);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER_LIGHT, 12),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        infoCard.setPreferredSize(new Dimension(980, 72));

        lblInfoProgram = new JLabel();
        lblInfoUser = new JLabel();
        lblInfoRole = new JLabel();
        lblInfoPermissions = new JLabel();

        infoCard.add(createInfoBlock("PROGRAMA", lblInfoProgram));
        infoCard.add(createInfoBlock("USUARIO EN SESIÓN", lblInfoUser));
        infoCard.add(createInfoBlock("ROL / PERFIL", lblInfoRole));
        infoCard.add(createInfoBlock("FUNCIONES HABILITADAS", lblInfoPermissions));

        JPanel cardWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        cardWrapper.setOpaque(false);
        cardWrapper.add(infoCard);
        hero.add(cardWrapper, gbc);

        return hero;
    }

    private JPanel createInfoBlock(String title, JLabel valueLabel) {
        JPanel block = new JPanel();
        block.setOpaque(false);
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        JLabel lblHeader = new JLabel(title);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblHeader.setForeground(TEXT_MUTED);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        valueLabel.setForeground(TEXT_MAIN);
        block.add(lblHeader);
        block.add(Box.createVerticalStrut(3));
        block.add(valueLabel);
        return block;
    }

    private JPanel buildWorkspaceSection() {
        JPanel workspace = new JPanel();
        workspace.setLayout(new BoxLayout(workspace, BoxLayout.Y_AXIS));
        workspace.setBackground(BG_PAGE);
        workspace.setBorder(BorderFactory.createEmptyBorder(18, 24, 22, 24));

        pnlKpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        pnlKpiRow.setOpaque(false);
        pnlKpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));

        lblKpiCustomersValue = new JLabel("0");
        pnlKpiCustomers = buildKpiCard("CLIENTES", lblKpiCustomersValue, new JLabel("Registrados activos"), UiHelper.PRIMARY);

        lblKpiOrdersValue = new JLabel("0");
        lblKpiOrdersHint = new JLabel("Trabajos registrados");
        pnlKpiOrders = buildKpiCard("ÓRDENES", lblKpiOrdersValue, lblKpiOrdersHint, UiHelper.CYAN);

        lblKpiBilledValue = new JLabel("$0.00");
        lblKpiBilledHint = new JLabel("Total en órdenes");
        pnlKpiBilled = buildKpiCard("FACTURADO", lblKpiBilledValue, lblKpiBilledHint, UiHelper.MAGENTA);

        lblKpiCashValue = new JLabel("$0.00");
        pnlKpiCash = buildKpiCard("SALDO EN CAJA", lblKpiCashValue, new JLabel("Ingresos menos egresos"), UiHelper.SUCCESS);

        pnlKpiRow.add(pnlKpiCustomers);
        pnlKpiRow.add(pnlKpiOrders);
        pnlKpiRow.add(pnlKpiBilled);
        pnlKpiRow.add(pnlKpiCash);
        workspace.add(pnlKpiRow);
        workspace.add(Box.createVerticalStrut(16));

        JPanel bottomRow = new JPanel(new BorderLayout(16, 0));
        bottomRow.setOpaque(false);

        pnlRecentOrders = buildRecentOrdersPanel();
        pnlQuickSummary = buildQuickSummaryPanel();

        bottomRow.add(pnlRecentOrders, BorderLayout.CENTER);
        bottomRow.add(pnlQuickSummary, BorderLayout.EAST);
        workspace.add(bottomRow);

        return workspace;
    }

    private JPanel buildKpiCard(String title, JLabel valueLabel, JLabel hintLabel, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 1, 1, 1, BORDER_LIGHT),
                        BorderFactory.createEmptyBorder(12, 16, 12, 16))));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        valueLabel.setForeground(accent);

        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hintLabel.setForeground(TEXT_MUTED);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(3));
        card.add(hintLabel);
        return card;
    }

    private JPanel buildRecentOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel lblRecentTitle = new JLabel("Órdenes de Trabajo Recientes");
        lblRecentTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblRecentTitle.setForeground(TEXT_MAIN);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        cmbStatusFilter = new javax.swing.JComboBox<>(new String[]{
            "Todos", "Pendiente", "Aprobado", "En proceso", "Finalizado", "Entregado"
        });
        cmbStatusFilter.setPreferredSize(new Dimension(132, 28));
        cmbStatusFilter.addActionListener(e -> refreshDashboard());

        btnRefresh = createFlatButton("Actualizar", new Color(230, 242, 248), UiHelper.PRIMARY, 96, 28);
        btnRefresh.addActionListener(e -> refreshDashboard());

        btnOpenOrders = createFlatButton("Abrir Órdenes", UiHelper.PRIMARY, Color.WHITE, 118, 28);
        btnOpenOrders.addActionListener(e -> new FrmOrders().setVisible(true));

        controls.add(cmbStatusFilter);
        controls.add(btnRefresh);
        controls.add(btnOpenOrders);

        top.add(lblRecentTitle, BorderLayout.WEST);
        top.add(controls, BorderLayout.EAST);

        tblRecentOrders = new JTable();
        TableStyle.apply(tblRecentOrders);
        JScrollPane scroll = new JScrollPane(tblRecentOrders);
        scroll.setPreferredSize(new Dimension(600, 230));

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildQuickSummaryPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(255, 280));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel lblQuickTitle = new JLabel("Resumen y Accesos");
        lblQuickTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblQuickTitle.setForeground(TEXT_MAIN);
        lblQuickTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblIncomeLine = new JLabel("Ingresos: $0.00");
        lblIncomeLine.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblIncomeLine.setForeground(UiHelper.SUCCESS);
        lblIncomeLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblExpenseLine = new JLabel("Egresos: $0.00");
        lblExpenseLine.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblExpenseLine.setForeground(UiHelper.DANGER);
        lblExpenseLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblCatalogLine = new JLabel("Catálogo: 0 ítems");
        lblCatalogLine.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblCatalogLine.setForeground(TEXT_MUTED);
        lblCatalogLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblUsersLine = new JLabel("Usuarios: 0 activos");
        lblUsersLine.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUsersLine.setForeground(TEXT_MUTED);
        lblUsersLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblActionsTitle = new JLabel("Acciones permitidas");
        lblActionsTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblActionsTitle.setForeground(TEXT_MAIN);
        lblActionsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnQuickOrder = createFullWidthQuickButton("+ Nueva Orden", UiHelper.PRIMARY, Color.WHITE);
        btnQuickOrder.addActionListener(e -> new FrmOrders().setVisible(true));

        btnQuickCustomer = createFullWidthQuickButton("+ Registrar Cliente", new Color(230, 242, 248), UiHelper.PRIMARY);
        btnQuickCustomer.addActionListener(e -> new FrmCustomers().setVisible(true));

        btnQuickPayment = createFullWidthQuickButton("+ Registrar Movimiento", new Color(230, 245, 232), UiHelper.SUCCESS);
        btnQuickPayment.addActionListener(e -> new FrmPayments().setVisible(true));

        btnQuickGenerateReport = createFullWidthQuickButton("Generar Reportes PDF", UiHelper.CYAN, Color.WHITE);
        btnQuickGenerateReport.addActionListener(e -> new FrmGenerateReport().setVisible(true));

        btnQuickReport = createFullWidthQuickButton("Reportes Generales", BG_PAGE, TEXT_MAIN);
        btnQuickReport.addActionListener(e -> new FrmReports().setVisible(true));

        panel.add(lblQuickTitle);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblIncomeLine);
        panel.add(Box.createVerticalStrut(5));
        panel.add(lblExpenseLine);
        panel.add(Box.createVerticalStrut(5));
        panel.add(lblCatalogLine);
        panel.add(Box.createVerticalStrut(5));
        panel.add(lblUsersLine);
        panel.add(Box.createVerticalStrut(14));
        panel.add(lblActionsTitle);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnQuickOrder);
        panel.add(Box.createVerticalStrut(6));
        panel.add(btnQuickCustomer);
        panel.add(Box.createVerticalStrut(6));
        panel.add(btnQuickPayment);
        panel.add(Box.createVerticalStrut(6));
        panel.add(btnQuickGenerateReport);
        panel.add(Box.createVerticalStrut(6));
        panel.add(btnQuickReport);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JButton createFlatButton(String text, Color bg, Color fg, int width, int height) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(width, height));
        return btn;
    }

    private JButton createFullWidthQuickButton(String text, Color bg, Color fg) {
        JButton btn = createFlatButton(text, bg, fg, 220, 32);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void showOperationsMenu() {
        setActiveTab(btnTabOperations);
        JPopupMenu menu = createStyledPopupMenu();
        if (AuthController.canAccessOrders()) {
            menu.add(createMenuItem("Órdenes de Trabajo", () -> new FrmOrders().setVisible(true)));
        }
        if (AuthController.canAccessCustomers()) {
            menu.add(createMenuItem("Gestión de Clientes", () -> new FrmCustomers().setVisible(true)));
        }
        showMenuBelowTab(menu, btnTabOperations);
    }

    private void showCashMenu() {
        setActiveTab(btnTabCash);
        JPopupMenu menu = createStyledPopupMenu();
        if (AuthController.canAccessCash()) {
            menu.add(createMenuItem("Gestión de Caja y Pagos", () -> new FrmPayments().setVisible(true)));
            menu.add(createMenuItem("Reporte de Caja PDF", () -> new FrmGenerateReport(FrmGenerateReport.TYPE_CASH).setVisible(true)));
        }
        showMenuBelowTab(menu, btnTabCash);
    }

    private void showCatalogMenu() {
        setActiveTab(btnTabCatalog);
        JPopupMenu menu = createStyledPopupMenu();
        if (AuthController.canAccessProducts()) {
            menu.add(createMenuItem("Productos y Servicios", () -> new FrmProducts().setVisible(true)));
        }
        if (AuthController.canAccessCategories()) {
            menu.add(createMenuItem("Categorías", () -> new FrmCategories().setVisible(true)));
        }
        showMenuBelowTab(menu, btnTabCatalog);
    }

    private void showReportsMenu() {
        setActiveTab(btnTabReports);
        JPopupMenu menu = createStyledPopupMenu();
        if (AuthController.canAccessGenerateReports()) {
            menu.add(createMenuItem("Generar Reportes PDF (Diario/Semanal/Mensual/Anual/Rango)", () -> new FrmGenerateReport().setVisible(true)));
        }
        if (AuthController.canAccessReports()) {
            menu.add(createMenuItem("Reportes y Resumen General", () -> new FrmReports().setVisible(true)));
        }
        showMenuBelowTab(menu, btnTabReports);
    }

    private void showAdminMenu() {
        setActiveTab(btnTabAdmin);
        JPopupMenu menu = createStyledPopupMenu();
        if (AuthController.canManageUsers()) {
            menu.add(createMenuItem("Gestión de Usuarios", () -> new FrmUsers().setVisible(true)));
        }
        showMenuBelowTab(menu, btnTabAdmin);
    }

    private JPopupMenu createStyledPopupMenu() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(Color.WHITE);
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(4, 2, 4, 2)));
        return menu;
    }

    private JMenuItem createMenuItem(String label, Runnable action) {
        JMenuItem item = new JMenuItem(label);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setForeground(TEXT_MAIN);
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 16));
        item.addActionListener(e -> action.run());
        return item;
    }

    private void showMenuBelowTab(JPopupMenu menu, JButton tab) {
        if (menu.getComponentCount() > 0) {
            menu.show(tab, 0, tab.getHeight() + 4);
        }
    }

    private void doLogout() {
        AuthController.logout();
        new FrmLogin().setVisible(true);
        dispose();
    }

    private void loadSession() {
        User current = AuthController.getCurrentUser();
        String nowText = LocalDateTime.now().format(SESSION_FMT);
        if (current != null) {
            String roleLabel = AuthController.toRoleLabel(current.getRole());
            setTitle("FlowDesk · Imprenta Tumbaco [" + current.getUsername() + " · " + roleLabel + "]");
            lblUserChip.setText(current.getUsername() + " · " + roleLabel);
            lblHeroBadge.setText("Imprenta Tumbaco · Sesión iniciada por " + current.getUsername() + " (" + roleLabel + ") · " + nowText + "  ›");
            lblHeroTitle.setText("Bienvenido, " + current.getUsername());
            lblHeroSubtitle.setText("FlowDesk · Imprenta Tumbaco — Panel inicial para perfil " + roleLabel);
            lblInfoProgram.setText("FlowDesk v1.0 · Imprenta Tumbaco");
            lblInfoUser.setText(current.getUsername() + " (" + current.getUserId() + ")");
            lblInfoRole.setText(roleLabel);
            String summary = AuthController.getPermissionsSummary(current.getRole());
            lblInfoPermissions.setText("<html>" + summary + "</html>");
            lblInfoPermissions.setToolTipText(summary);
        } else {
            lblUserChip.setText("Sin sesión");
            lblInfoProgram.setText("FlowDesk v1.0 · Imprenta Tumbaco");
            lblInfoUser.setText("Invitado");
            lblInfoRole.setText("Sin perfil");
            lblInfoPermissions.setText("Inicie sesión para habilitar módulos");
        }
        applyRolePermissions();
    }

    private void applyRolePermissions() {
        boolean canUsers = AuthController.canManageUsers();
        boolean canCustomers = AuthController.canAccessCustomers();
        boolean canCategories = AuthController.canAccessCategories();
        boolean canProducts = AuthController.canAccessProducts();
        boolean canOrders = AuthController.canAccessOrders();
        boolean canPayments = AuthController.canAccessCash();
        boolean canReports = AuthController.canAccessReports();
        boolean canGenerateReports = AuthController.canAccessGenerateReports();

        // Top tabs visibility
        btnTabOperations.setVisible(canOrders || canCustomers);
        btnTabCash.setVisible(canPayments);
        btnTabCatalog.setVisible(canProducts || canCategories);
        btnTabReports.setVisible(canReports || canGenerateReports);
        btnTabAdmin.setVisible(canUsers);

        // KPI cards visibility
        pnlKpiCustomers.setVisible(canCustomers || canReports);
        pnlKpiOrders.setVisible(canOrders || canReports);
        pnlKpiBilled.setVisible(canOrders || canReports);
        pnlKpiCash.setVisible(canPayments);

        int visibleKpis = (pnlKpiCustomers.isVisible() ? 1 : 0)
                + (pnlKpiOrders.isVisible() ? 1 : 0)
                + (pnlKpiBilled.isVisible() ? 1 : 0)
                + (pnlKpiCash.isVisible() ? 1 : 0);
        pnlKpiRow.setLayout(new GridLayout(1, Math.max(1, visibleKpis), 14, 0));

        // Workspace & quick actions visibility
        pnlRecentOrders.setVisible(canOrders || canReports);
        btnOpenOrders.setVisible(canOrders);
        pnlSearchBox.setVisible(canOrders || canReports);

        lblIncomeLine.setVisible(canPayments);
        lblExpenseLine.setVisible(canPayments);
        lblCatalogLine.setVisible(canProducts || canCategories || canReports);
        lblUsersLine.setVisible(canUsers);

        btnQuickOrder.setVisible(canOrders);
        btnQuickCustomer.setVisible(canCustomers);
        btnQuickPayment.setVisible(canPayments);
        btnQuickGenerateReport.setVisible(canGenerateReports);
        btnQuickReport.setVisible(canReports);

        revalidate();
        repaint();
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

        String quickQuery = UiHelper.getFieldValue(txtQuickSearch).toLowerCase(Locale.ROOT);
        if (!quickQuery.isEmpty()) {
            visibleOrders = visibleOrders.stream()
                    .filter(o -> o.getOrderId().toLowerCase(Locale.ROOT).contains(quickQuery)
                            || o.getCustomerName().toLowerCase(Locale.ROOT).contains(quickQuery)
                            || o.getItemsSummary().toLowerCase(Locale.ROOT).contains(quickQuery))
                    .toList();
        }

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

    private static class RoundedBorder implements Border {

        private final Color color;
        private final int radius;

        private RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }
}
