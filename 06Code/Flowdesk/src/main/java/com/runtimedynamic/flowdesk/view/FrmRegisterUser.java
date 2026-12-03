package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class FrmRegisterUser extends JDialog {

    private final AuthController authController = new AuthController();
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"Empleado", "Cajero", "Gerente", "Administrador"});
    private final JPasswordField txtAdminPass = new JPasswordField(18);
    private final JLabel lblStatus = new JLabel(" ");

    public FrmRegisterUser(Frame owner) {
        super(owner, "Crear Nuevo Usuario - FlowDesk", true);
        setSize(450, 350);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel header = new JPanel();
        header.setBackground(UiHelper.PRIMARY);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JLabel lblTitle = new JLabel("Crear Nuevo Usuario");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Requiere autorización con contraseña de Administrador");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(200, 222, 238));

        header.add(lblTitle);
        header.add(lblSub);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(18, 24, 12, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        UiHelper.configurePasswordDots(txtPassword, txtAdminPass);

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel l1 = new JLabel("Nuevo usuario:");
        l1.setFont(new Font("Segoe UI", Font.BOLD, 12));
        form.add(l1, gbc);
        gbc.gridx = 1;
        form.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel l2 = new JLabel("Contraseña:");
        l2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        form.add(l2, gbc);
        gbc.gridx = 1;
        form.add(txtPassword, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel l3 = new JLabel("Perfil:");
        l3.setFont(new Font("Segoe UI", Font.BOLD, 12));
        form.add(l3, gbc);
        gbc.gridx = 1;
        form.add(cmbRole, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel l4 = new JLabel("Contraseña Admin:");
        l4.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l4.setForeground(UiHelper.PRIMARY);
        form.add(l4, gbc);
        gbc.gridx = 1;
        form.add(txtAdminPass, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        form.add(lblStatus, gbc);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        footer.setBackground(new Color(246, 248, 250));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 226, 232)));

        JButton btnCreate = new JButton("Crear usuario");
        btnCreate.setBackground(UiHelper.PRIMARY);
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCreate.setPreferredSize(new Dimension(130, 34));

        JButton btnCancel = new JButton("Cancelar");
        btnCancel.setBackground(Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(105, 34));

        UiHelper.styleActionButtons(btnCreate, btnCancel);
        footer.add(btnCreate);
        footer.add(btnCancel);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        btnCreate.addActionListener(e -> {
            try {
                authController.registerUserWithAdminPassword(
                        txtUsername.getText(),
                        new String(txtPassword.getPassword()),
                        (String) cmbRole.getSelectedItem(),
                        new String(txtAdminPass.getPassword()));
                UiHelper.showSuccess(lblStatus, "Usuario creado correctamente.");
                dispose();
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnCancel.addActionListener(e -> dispose());
    }
}
