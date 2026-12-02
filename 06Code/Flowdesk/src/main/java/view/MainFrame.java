package view;

import app.AppContext;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import models.User;
import view.base.AbstractViewPanel;
import view.base.IViewPanel;
import view.components.BrandButton;
import view.components.ImprentaLogoPanel;
import view.theme.BrandTheme;

public class MainFrame extends JFrame {

    private static final String CARD_SPLASH = SplashPanel.VIEW_KEY;
    private static final String CARD_LOGIN = LoginPanel.VIEW_KEY;
    private static final String CARD_WORKSPACE = "WORKSPACE";

    private final CardLayout rootCardLayout;
    private final JPanel rootPanel;

    private final SplashPanel splashPanel;
    private final LoginPanel loginPanel;

    private final CardLayout workspaceCardLayout;
    private final JPanel workspaceContentPanel;
    private final JPanel navButtonsPanel;
    private final JLabel activeUserNameLabel;
    private final JLabel activeUserRoleLabel;
    private final JLabel sidebarStorageLabel;

    private final Map<String, IViewPanel> workspaceViews = new LinkedHashMap<>();
    private final Map<String, BrandButton> sidebarButtons = new LinkedHashMap<>();

    private AppContext appContext;

    public MainFrame() {
        setTitle("FlowDesk - Imprenta Tumbaco");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 680));
        setPreferredSize(new Dimension(1220, 760));

        rootCardLayout = new CardLayout();
        rootPanel = new JPanel(rootCardLayout);
        rootPanel.setBackground(BrandTheme.BACKGROUND);

        splashPanel = new SplashPanel(() -> showRootCard(CARD_LOGIN));
        loginPanel = new LoginPanel(this::handleLoginSuccess, () -> showRootCard(CARD_SPLASH));

        workspaceCardLayout = new CardLayout();
        workspaceContentPanel = new JPanel(workspaceCardLayout);
        workspaceContentPanel.setBackground(BrandTheme.BACKGROUND);

        navButtonsPanel = new JPanel();
        navButtonsPanel.setLayout(new BoxLayout(navButtonsPanel, BoxLayout.Y_AXIS));
        navButtonsPanel.setOpaque(false);

        activeUserNameLabel = new JLabel("Sin sesion");
        activeUserRoleLabel = new JLabel("");
        sidebarStorageLabel = new JLabel("BD: Conectando...");

        JPanel workspaceShell = buildWorkspaceShell();

        rootPanel.add(splashPanel, CARD_SPLASH);
        rootPanel.add(loginPanel, CARD_LOGIN);
        rootPanel.add(workspaceShell, CARD_WORKSPACE);

        setContentPane(rootPanel);
        pack();
        setLocationRelativeTo(null);

        addWindowListener(
                new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent event) {
                        if (appContext != null) {
                            appContext.close();
                        }
                    }
                });

        showRootCard(CARD_SPLASH);
        initializeBackendInBackground();
    }

    private JPanel buildWorkspaceShell() {
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(BrandTheme.BACKGROUND);

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(BrandTheme.PRIMARY);
        sidebar.setPreferredSize(new Dimension(252, 700));
        sidebar.add(BrandTheme.createCmykRibbon(4), BorderLayout.NORTH);

        JPanel sidebarBody = new JPanel();
        sidebarBody.setLayout(new BoxLayout(sidebarBody, BoxLayout.Y_AXIS));
        sidebarBody.setOpaque(false);
        sidebarBody.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));

        ImprentaLogoPanel logo = new ImprentaLogoPanel(true, true);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarBody.add(logo);
        sidebarBody.add(Box.createVerticalStrut(20));

        JPanel userCard = new JPanel();
        userCard.setLayout(new BoxLayout(userCard, BoxLayout.Y_AXIS));
        userCard.setBackground(BrandTheme.PRIMARY_DARK);
        userCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BrandTheme.PRIMARY_LIGHT, 1),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        userCard.setMaximumSize(new Dimension(220, 82));

        activeUserNameLabel.setFont(BrandTheme.FONT_SUBTITLE);
        activeUserNameLabel.setForeground(BrandTheme.TEXT_ON_DARK);
        activeUserRoleLabel.setFont(BrandTheme.FONT_SMALL);
        activeUserRoleLabel.setForeground(BrandTheme.ACCENT_YELLOW);
        userCard.add(activeUserNameLabel);
        userCard.add(Box.createVerticalStrut(4));
        userCard.add(activeUserRoleLabel);
        sidebarBody.add(userCard);
        sidebarBody.add(Box.createVerticalStrut(24));

        JLabel navTitle = new JLabel("MODULOS");
        navTitle.setFont(BrandTheme.FONT_SMALL);
        navTitle.setForeground(BrandTheme.TEXT_ON_DARK_MUTED);
        navTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarBody.add(navTitle);
        sidebarBody.add(Box.createVerticalStrut(10));

        navButtonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarBody.add(navButtonsPanel);
        sidebarBody.add(Box.createVerticalGlue());

        sidebarStorageLabel.setFont(BrandTheme.FONT_SMALL);
        sidebarStorageLabel.setForeground(BrandTheme.TEXT_ON_DARK_MUTED);
        sidebarStorageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarBody.add(sidebarStorageLabel);
        sidebarBody.add(Box.createVerticalStrut(14));

        BrandButton logoutButton = new BrandButton("Cerrar Sesion", BrandButton.Variant.DANGER);
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(220, 38));
        logoutButton.addActionListener(event -> handleLogout());
        sidebarBody.add(logoutButton);

        sidebar.add(sidebarBody, BorderLayout.CENTER);
        shell.add(sidebar, BorderLayout.WEST);
        shell.add(workspaceContentPanel, BorderLayout.CENTER);
        return shell;
    }

    public void registerWorkspaceView(AbstractViewPanel panel, String menuLabel) {
        String key = panel.getViewKey();
        workspaceViews.put(key, panel);
        workspaceContentPanel.add(panel, key);

        BrandButton navButton = new BrandButton(menuLabel, BrandButton.Variant.SIDEBAR);
        navButton.setHorizontalAlignment(SwingConstants.LEFT);
        navButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        navButton.setMaximumSize(new Dimension(220, 42));
        navButton.addActionListener(event -> showWorkspaceView(key));

        sidebarButtons.put(key, navButton);
        navButtonsPanel.add(navButton);
        navButtonsPanel.add(Box.createVerticalStrut(8));
        navButtonsPanel.revalidate();
        navButtonsPanel.repaint();
    }

    protected void onAppContextReady(AppContext context) {
        registerWorkspaceView(
                new CustomerCrudPanel(context.getCustomerController()), "Clientes (CRUD)");
    }

    private void initializeBackendInBackground() {
        SwingWorker<AppContext, Void> worker =
                new SwingWorker<>() {
                    @Override
                    protected AppContext doInBackground() {
                        return AppContext.initialize();
                    }

                    @Override
                    protected void done() {
                        try {
                            appContext = get();
                            loginPanel.setAuthController(appContext.getAuthController());
                            sidebarStorageLabel.setText(
                                    appContext.isMongoActive()
                                            ? "BD: MongoDB Atlas"
                                            : "BD: JSON Local");
                            onAppContextReady(appContext);
                            splashPanel.markReady(
                                    appContext.isMongoActive(), appContext.getConnectionMessage());
                        } catch (Exception exception) {
                            splashPanel.markReady(
                                    false, "Error al iniciar la conexion de datos.");
                        }
                    }
                };
        worker.execute();
    }

    private void handleLoginSuccess(User user) {
        activeUserNameLabel.setText(user.getUsername());
        activeUserRoleLabel.setText("Rol: " + user.getRole());
        showRootCard(CARD_WORKSPACE);
        if (!workspaceViews.isEmpty()) {
            String firstKey = workspaceViews.keySet().iterator().next();
            showWorkspaceView(firstKey);
        }
    }

    private void handleLogout() {
        if (appContext != null) {
            appContext.getAuthController().logout();
        }
        activeUserNameLabel.setText("Sin sesion");
        activeUserRoleLabel.setText("");
        showRootCard(CARD_LOGIN);
    }

    public void showRootCard(String cardKey) {
        rootCardLayout.show(rootPanel, cardKey);
        if (CARD_LOGIN.equals(cardKey)) {
            loginPanel.refreshData();
            setTitle(loginPanel.getViewTitle());
        } else if (CARD_SPLASH.equals(cardKey)) {
            setTitle(splashPanel.getViewTitle());
        }
    }

    public void showWorkspaceView(String viewKey) {
        IViewPanel target = workspaceViews.get(viewKey);
        if (target == null) {
            return;
        }
        for (Map.Entry<String, BrandButton> entry : sidebarButtons.entrySet()) {
            entry.getValue().setActiveSidebar(entry.getKey().equals(viewKey));
        }
        workspaceCardLayout.show(workspaceContentPanel, viewKey);
        target.refreshData();
        setTitle(target.getViewTitle() + " - Imprenta Tumbaco");
    }

    public AppContext getAppContext() {
        return appContext;
    }
}
