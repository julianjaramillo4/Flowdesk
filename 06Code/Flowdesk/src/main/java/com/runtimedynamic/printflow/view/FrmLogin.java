package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.controller.AuthController;
import com.runtimedynamic.printflow.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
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
    private final JTextField txtUser = new JTextField();
    private final JPasswordField txtPass = new JPasswordField();
    private final JLabel lblStatus = new JLabel(" ");

    public FrmLogin() {
        setTitle("Iniciar Sesión - PrintFlow");
        setSize(660, 410);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.add(UiHelper.createCmykBar(), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2));

        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(UiHelper.PRIMARY);
        GridBagConstraints lg = new GridBagConstraints();
        lg.gridx = 0;
        lg.fill = GridBagConstraints.HORIZONTAL;
        lg.insets = new Insets(6, 20, 6, 20);

        JLabel lblComp = new JLabel("IMPRENTA TUMBACO", SwingConstants.CENTER);
        lblComp.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblComp.setForeground(Color.BLACK);
        lg.gridy = 0;
        left.add(lblComp, lg);

        JLabel lblBrand = new JLabel("PrintFlow", SwingConstants.CENTER);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblBrand.setForeground(Color.WHITE);
        lg.gridy = 1;
        lg.insets = new Insets(35, 20, 4, 20);
        left.add(lblBrand, lg);

        JLabel lblSri = new JLabel("Imprenta Autorizada por el SRI", SwingConstants.CENTER);
        lblSri.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSri.setForeground(UiHelper.YELLOW);
        lg.gridy = 2;
        lg.insets = new Insets(2, 20, 35, 20);
        left.add(lblSri, lg);

        JLabel lblInfo = new JLabel("<html><center>Tumbaco · Av. Oswaldo Guayasamín Km 16<br>Tel: 0984 281 659 / 0984 717 076</center></html>", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblInfo.setForeground(new Color(200, 220, 235));
        lg.gridy = 3;
        lg.insets = new Insets(6, 20, 6, 20);
        left.add(lblInfo, lg);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        GridBagConstraints rg = new GridBagConstraints();
        rg.gridx = 0;
        rg.fill = GridBagConstraints.HORIZONTAL;
        rg.weightx = 1.0;
        rg.insets = new Insets(4, 0, 4, 0);

        JLabel lblTitle = new JLabel("Iniciar Sesión");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(UiHelper.PRIMARY);
        rg.gridy = 0;
        right.add(lblTitle, rg);

        JLabel lblSub = new JLabel("Elija su perfil de acceso e ingrese su usuario y contraseña");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(Color.GRAY);
        rg.gridy = 1;
        rg.insets = new Insets(0, 0, 12, 0);
        right.add(lblSub, rg);

        rg.insets = new Insets(3, 0, 3, 0);
        rg.gridy = 2;
        right.add(boldLabel("Perfil de usuario:"), rg);
        cmbRole.setPreferredSize(new Dimension(0, 30));
        rg.gridy = 3;
        right.add(cmbRole, rg);

        rg.gridy = 4;
        right.add(boldLabel("Usuario:"), rg);
        txtUser.setPreferredSize(new Dimension(0, 30));
        UiHelper.setPlaceholder(txtUser, "Ingrese su usuario", "Nombre de usuario");
        rg.gridy = 5;
        right.add(txtUser, rg);

        rg.gridy = 6;
        right.add(boldLabel("Contraseña:"), rg);
        txtPass.setPreferredSize(new Dimension(0, 30));
        UiHelper.configurePasswordDots(txtPass);
        rg.gridy = 7;
        right.add(txtPass, rg);

        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        rg.gridy = 8;
        right.add(lblStatus, rg);

        JPanel buttons = new JPanel(new GridLayout(1, 3, 8, 0));
        buttons.setBackground(Color.WHITE);
        JButton btnLogin = UiHelper.createButton("Ingresar", UiHelper.PRIMARY, Color.WHITE);
        JButton btnCreate = UiHelper.createButton("Crear usuario", UiHelper.MAGENTA, Color.WHITE);
        JButton btnExit = UiHelper.createButton("Salir", Color.WHITE, UiHelper.TEXT);
        buttons.add(btnLogin);
        buttons.add(btnCreate);
        buttons.add(btnExit);
        rg.gridy = 9;
        rg.insets = new Insets(10, 0, 0, 0);
        right.add(buttons, rg);

        content.add(left);
        content.add(right);
        root.add(content, BorderLayout.CENTER);
        add(root);

        btnLogin.addActionListener(e -> doLogin());
        txtPass.addActionListener(e -> doLogin());
        btnCreate.addActionListener(e -> new FrmRegisterUser(this).setVisible(true));
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void doLogin() {
        String user = UiHelper.getFieldValue(txtUser);
        String pass = new String(txtPass.getPassword());
        String role = (String) cmbRole.getSelectedItem();
        String error = authController.loginWithMessage(user, pass, role);
        if (error != null) {
            UiHelper.showError(this, lblStatus, error);
            return;
        }
        dispose();
        new FrmWelcome().setVisible(true);
    }

    private JLabel boldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(UiHelper.TEXT);
        return lbl;
    }
}
