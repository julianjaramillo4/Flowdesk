package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class FrmLogin extends JFrame {

    private final AuthController authController = new AuthController();
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"Administrador", "Gerente", "Cajero", "Empleado"});
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblStatus = new JLabel(" ");

    public FrmLogin() {
        setTitle("Iniciar Sesión - FlowDesk");
        setSize(680, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel cmykBar = new JPanel(new GridLayout(1, 4));
        cmykBar.setPreferredSize(new Dimension(680, 6));
        JPanel pCyan = new JPanel();
        pCyan.setBackground(UiHelper.CYAN);
        JPanel pMagenta = new JPanel();
        pMagenta.setBackground(UiHelper.MAGENTA);
        JPanel pYellow = new JPanel();
        pYellow.setBackground(UiHelper.YELLOW);
        JPanel pKey = new JPanel();
        pKey.setBackground(UiHelper.PRIMARY_DARK);
        cmykBar.add(pCyan);
        cmykBar.add(pMagenta);
        cmykBar.add(pYellow);
        cmykBar.add(pKey);
        root.add(cmykBar, BorderLayout.NORTH);

        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(UiHelper.PRIMARY);
        leftPanel.setPreferredSize(new Dimension(260, 414));
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(45, 24, 30, 24));

        JLabel lblBrand = new JLabel("IMPRENTA TUMBACO", SwingConstants.CENTER);
        lblBrand.setAlignmentX(CENTER_ALIGNMENT);
        lblBrand.setForeground(new Color(180, 210, 230));
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 12));
        UiHelper.setLogo(lblBrand, 110, 45);

        JLabel lblApp = new JLabel("FlowDesk", SwingConstants.CENTER);
        lblApp.setAlignmentX(CENTER_ALIGNMENT);
        lblApp.setForeground(Color.WHITE);
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel lblTag = new JLabel("Imprenta Autorizada por el SRI", SwingConstants.CENTER);
        lblTag.setAlignmentX(CENTER_ALIGNMENT);
        lblTag.setForeground(UiHelper.YELLOW);
        lblTag.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JLabel lblAddr = new JLabel("Tumbaco · Av. Oswaldo Guayasamín Km 16", SwingConstants.CENTER);
        lblAddr.setAlignmentX(CENTER_ALIGNMENT);
        lblAddr.setForeground(new Color(200, 220, 235));
        lblAddr.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JLabel lblTel = new JLabel("Tel: 0984 281 659 / 0984 717 076", SwingConstants.CENTER);
        lblTel.setAlignmentX(CENTER_ALIGNMENT);
        lblTel.setForeground(new Color(200, 220, 235));
        lblTel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        leftPanel.add(lblBrand);
        leftPanel.add(Box.createVerticalStrut(42));
        leftPanel.add(lblApp);
        leftPanel.add(Box.createVerticalStrut(6));
        leftPanel.add(lblTag);
        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(lblAddr);
        leftPanel.add(Box.createVerticalStrut(4));
        leftPanel.add(lblTel);

        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(28, 36, 24, 36));

        JLabel lblTitle = new JLabel("Iniciar Sesión");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(UiHelper.PRIMARY);
        lblTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Elija su perfil de acceso e ingrese su usuario y contraseña");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(100, 115, 130));
        lblSub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblRole = new JLabel("Perfil de usuario:");
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRole.setAlignmentX(LEFT_ALIGNMENT);
        cmbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbRole.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Usuario:");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setAlignmentX(LEFT_ALIGNMENT);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        txtUsername.setAlignmentX(LEFT_ALIGNMENT);
        UiHelper.setPlaceholder(txtUsername, "Ej: admin", "Ingrese su nombre de usuario");

        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setAlignmentX(LEFT_ALIGNMENT);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        txtPassword.setAlignmentX(LEFT_ALIGNMENT);
        UiHelper.configurePasswordDots(txtPassword);

        lblStatus.setAlignmentX(LEFT_ALIGNMENT);
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnLogin = new JButton("Ingresar");
        btnLogin.setBackground(UiHelper.PRIMARY);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogin.setPreferredSize(new Dimension(105, 34));

        JButton btnCreateUser = new JButton("Crear usuario");
        btnCreateUser.setBackground(UiHelper.MAGENTA);
        btnCreateUser.setForeground(Color.WHITE);
        btnCreateUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCreateUser.setPreferredSize(new Dimension(120, 34));

        JButton btnExit = new JButton("Salir");
        btnExit.setBackground(Color.WHITE);
        btnExit.setForeground(UiHelper.TEXT);
        btnExit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnExit.setPreferredSize(new Dimension(80, 34));

        UiHelper.styleActionButtons(btnLogin, btnCreateUser, btnExit);

        btnPanel.add(btnLogin);
        btnPanel.add(btnCreateUser);
        btnPanel.add(btnExit);

        rightPanel.add(lblTitle);
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(lblSub);
        rightPanel.add(Box.createVerticalStrut(16));
        rightPanel.add(lblRole);
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(cmbRole);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(lblUser);
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(txtUsername);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(lblPass);
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(txtPassword);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(lblStatus);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(btnPanel);

        root.add(leftPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);
        setContentPane(root);

        btnLogin.addActionListener(e -> handleLogin());
        txtPassword.addActionListener(e -> handleLogin());
        btnCreateUser.addActionListener(e -> new FrmRegisterUser(this).setVisible(true));
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void handleLogin() {
        String username = UiHelper.getFieldValue(txtUsername);
        String password = new String(txtPassword.getPassword());
        String roleLabel = (String) cmbRole.getSelectedItem();
        String error = authController.loginWithMessage(username, password, roleLabel);
        if (error != null) {
            UiHelper.showError(this, lblStatus, error);
            return;
        }
        dispose();
        new FrmWelcome().setVisible(true);
    }
}
