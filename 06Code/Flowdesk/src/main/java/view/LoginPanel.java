package view;

import controller.AuthController;
import enums.Role;
import exceptions.PersistenceException;
import exceptions.ValidationException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import models.User;
import view.base.AbstractViewPanel;
import view.components.BrandButton;
import view.components.ImprentaLogoPanel;
import view.theme.BrandTheme;

public class LoginPanel extends AbstractViewPanel {

    public static final String VIEW_KEY = "LOGIN";

    private AuthController authController;
    private final Consumer<User> onLoginSuccess;
    private final Runnable onBackToSplash;

    private final JLabel formTitleLabel;
    private final JLabel formSubtitleLabel;
    private final JLabel storageInfoLabel;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JComboBox<Role> roleComboBox;
    private final JPanel roleRowPanel;
    private final JCheckBox showPasswordCheckBox;
    private final BrandButton primaryActionButton;
    private final BrandButton switchModeButton;

    private boolean registerMode;
    private char defaultEchoChar;

    public LoginPanel(Consumer<User> onLoginSuccess, Runnable onBackToSplash) {
        this.onLoginSuccess = onLoginSuccess;
        this.onBackToSplash = onBackToSplash;

        setLayout(new BorderLayout());
        setBackground(BrandTheme.BACKGROUND);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(BrandTheme.BACKGROUND);

        JPanel splitCard = new JPanel(new GridLayout(1, 2, 0, 0));
        splitCard.setPreferredSize(new Dimension(820, 520));
        splitCard.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER, 1));

        JPanel brandSide = new JPanel(new BorderLayout());
        brandSide.setBackground(BrandTheme.PRIMARY);
        brandSide.add(BrandTheme.createCmykRibbon(5), BorderLayout.NORTH);

        JPanel brandContent = new JPanel();
        brandContent.setLayout(new BoxLayout(brandContent, BoxLayout.Y_AXIS));
        brandContent.setOpaque(false);
        brandContent.setBorder(BorderFactory.createEmptyBorder(36, 32, 32, 32));

        ImprentaLogoPanel logo = new ImprentaLogoPanel(true, true);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandContent.add(logo);
        brandContent.add(Box.createVerticalStrut(24));

        JLabel welcomeTitle = new JLabel("Acceso Seguro FlowDesk");
        welcomeTitle.setFont(BrandTheme.FONT_TITLE);
        welcomeTitle.setForeground(BrandTheme.TEXT_ON_DARK);
        welcomeTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandContent.add(welcomeTitle);
        brandContent.add(Box.createVerticalStrut(10));

        JLabel welcomeText =
                new JLabel(
                        "<html><div style='width:290px;'>Sistema de gestion para Imprenta Tumbaco. Sus credenciales se validan con cifrado SHA-256 con salt directamente contra la base de datos.</div></html>");
        welcomeText.setFont(BrandTheme.FONT_BODY);
        welcomeText.setForeground(BrandTheme.TEXT_ON_DARK_MUTED);
        welcomeText.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandContent.add(welcomeText);
        brandContent.add(Box.createVerticalStrut(28));

        JPanel securityCard = new JPanel();
        securityCard.setLayout(new BoxLayout(securityCard, BoxLayout.Y_AXIS));
        securityCard.setBackground(BrandTheme.PRIMARY_DARK);
        securityCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BrandTheme.PRIMARY_LIGHT, 1),
                        BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        securityCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        securityCard.setMaximumSize(new Dimension(330, 120));

        JLabel secTitle = new JLabel("Seguridad y Persistencia");
        secTitle.setFont(BrandTheme.FONT_LABEL);
        secTitle.setForeground(BrandTheme.ACCENT_YELLOW);
        securityCard.add(secTitle);
        securityCard.add(Box.createVerticalStrut(6));

        JLabel encLabel = new JLabel("Cifrado: SHA-256 + Salt aleatorio");
        encLabel.setFont(BrandTheme.FONT_SMALL);
        encLabel.setForeground(BrandTheme.TEXT_ON_DARK);
        securityCard.add(encLabel);
        securityCard.add(Box.createVerticalStrut(4));

        storageInfoLabel = new JLabel("Origen: Conectando...");
        storageInfoLabel.setFont(BrandTheme.FONT_SMALL);
        storageInfoLabel.setForeground(BrandTheme.TEXT_ON_DARK_MUTED);
        securityCard.add(storageInfoLabel);

        brandContent.add(securityCard);
        brandContent.add(Box.createVerticalGlue());

        JLabel footerText = new JLabel("Imprenta Tumbaco · Servicio de Calidad");
        footerText.setFont(BrandTheme.FONT_SMALL);
        footerText.setForeground(BrandTheme.TEXT_ON_DARK_MUTED);
        footerText.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandContent.add(footerText);

        brandSide.add(brandContent, BorderLayout.CENTER);

        JPanel formSide = new JPanel(new BorderLayout());
        formSide.setBackground(BrandTheme.SURFACE);
        formSide.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel formStack = new JPanel();
        formStack.setLayout(new BoxLayout(formStack, BoxLayout.Y_AXIS));
        formStack.setBackground(BrandTheme.SURFACE);

        formTitleLabel = new JLabel("Iniciar Sesion");
        formTitleLabel.setFont(BrandTheme.FONT_TITLE);
        formTitleLabel.setForeground(BrandTheme.TEXT_PRIMARY);
        formTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formStack.add(formTitleLabel);

        formSubtitleLabel = new JLabel("Ingrese su usuario y contrasena registrados");
        formSubtitleLabel.setFont(BrandTheme.FONT_SMALL);
        formSubtitleLabel.setForeground(BrandTheme.TEXT_MUTED);
        formSubtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formStack.add(Box.createVerticalStrut(4));
        formStack.add(formSubtitleLabel);

        formStack.add(Box.createVerticalStrut(14));
        JPanel banner = getStatusBanner();
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(360, 64));
        formStack.add(banner);
        formStack.add(Box.createVerticalStrut(14));

        formStack.add(BrandTheme.createFieldLabel("Usuario", true));
        formStack.add(Box.createVerticalStrut(6));
        usernameField = new JTextField();
        BrandTheme.styleTextField(usernameField);
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        formStack.add(usernameField);
        formStack.add(Box.createVerticalStrut(14));

        formStack.add(BrandTheme.createFieldLabel("Contrasena", true));
        formStack.add(Box.createVerticalStrut(6));
        passwordField = new JPasswordField();
        BrandTheme.stylePasswordField(passwordField);
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        defaultEchoChar = passwordField.getEchoChar();
        passwordField.addActionListener(event -> submitForm());
        formStack.add(passwordField);
        formStack.add(Box.createVerticalStrut(8));

        showPasswordCheckBox = new JCheckBox("Mostrar contrasena");
        showPasswordCheckBox.setFont(BrandTheme.FONT_SMALL);
        showPasswordCheckBox.setForeground(BrandTheme.TEXT_MUTED);
        showPasswordCheckBox.setBackground(BrandTheme.SURFACE);
        showPasswordCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPasswordCheckBox.addActionListener(
                event ->
                        passwordField.setEchoChar(
                                showPasswordCheckBox.isSelected() ? (char) 0 : defaultEchoChar));
        formStack.add(showPasswordCheckBox);

        roleRowPanel = new JPanel();
        roleRowPanel.setLayout(new BoxLayout(roleRowPanel, BoxLayout.Y_AXIS));
        roleRowPanel.setBackground(BrandTheme.SURFACE);
        roleRowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleRowPanel.add(Box.createVerticalStrut(12));
        roleRowPanel.add(BrandTheme.createFieldLabel("Rol de la Cuenta", true));
        roleRowPanel.add(Box.createVerticalStrut(6));
        roleComboBox = new JComboBox<>(Role.values());
        BrandTheme.styleComboBox(roleComboBox);
        roleComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        roleRowPanel.add(roleComboBox);
        roleRowPanel.setVisible(false);
        formStack.add(roleRowPanel);

        formStack.add(Box.createVerticalStrut(22));

        primaryActionButton = new BrandButton("Ingresar", BrandButton.Variant.PRIMARY);
        primaryActionButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        primaryActionButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        primaryActionButton.addActionListener(event -> submitForm());
        formStack.add(primaryActionButton);

        formStack.add(Box.createVerticalStrut(12));

        JPanel secondaryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        secondaryRow.setBackground(BrandTheme.SURFACE);
        secondaryRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        switchModeButton = new BrandButton("Crear Cuenta", BrandButton.Variant.SECONDARY);
        switchModeButton.setPreferredSize(new Dimension(165, 36));
        switchModeButton.addActionListener(event -> toggleMode());
        secondaryRow.add(switchModeButton);

        BrandButton backButton = new BrandButton("Volver", BrandButton.Variant.SECONDARY);
        backButton.setPreferredSize(new Dimension(110, 36));
        backButton.addActionListener(
                event -> {
                    clearStatus();
                    onBackToSplash.run();
                });
        secondaryRow.add(backButton);

        formStack.add(secondaryRow);
        formSide.add(formStack, BorderLayout.CENTER);

        splitCard.add(brandSide);
        splitCard.add(formSide);
        centerWrapper.add(splitCard);
        add(centerWrapper, BorderLayout.CENTER);
    }

    public void setAuthController(AuthController authController) {
        this.authController = authController;
        if (authController != null) {
            storageInfoLabel.setText("Origen: " + authController.getStorageSource());
        }
    }

    private void toggleMode() {
        registerMode = !registerMode;
        clearStatus();
        if (registerMode) {
            formTitleLabel.setText("Crear Nueva Cuenta");
            formSubtitleLabel.setText("La contrasena se almacenara cifrada con SHA-256");
            primaryActionButton.setText("Registrar Cuenta");
            switchModeButton.setText("Ya tengo cuenta");
            roleRowPanel.setVisible(true);
        } else {
            formTitleLabel.setText("Iniciar Sesion");
            formSubtitleLabel.setText("Ingrese su usuario y contrasena registrados");
            primaryActionButton.setText("Ingresar");
            switchModeButton.setText("Crear Cuenta");
            roleRowPanel.setVisible(false);
        }
        revalidate();
        repaint();
    }

    private void submitForm() {
        if (authController == null) {
            showError("El servicio de autenticacion aun se esta inicializando.");
            return;
        }
        clearStatus();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            if (registerMode) {
                Role selectedRole = (Role) roleComboBox.getSelectedItem();
                User created = authController.registerAccount(username, password, selectedRole);
                passwordField.setText("");
                toggleMode();
                usernameField.setText(created.getUsername());
                showSuccess(
                        "Cuenta '"
                                + created.getUsername()
                                + "' creada y cifrada correctamente. Ahora inicie sesion.");
            } else {
                User authenticated = authController.login(username, password);
                passwordField.setText("");
                onLoginSuccess.accept(authenticated);
            }
        } catch (ValidationException | PersistenceException exception) {
            showError(exception.getMessage());
        }
    }

    @Override
    public void refreshData() {
        clearStatus();
        if (registerMode) {
            toggleMode();
        }
        passwordField.setText("");
        usernameField.requestFocusInWindow();
    }

    @Override
    public String getViewKey() {
        return VIEW_KEY;
    }

    @Override
    public String getViewTitle() {
        return "Iniciar Sesion - Imprenta Tumbaco";
    }
}
