package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.controller.AuthController;
import com.runtimedynamic.printflow.utils.UiHelper;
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
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class FrmRegisterUser extends JDialog {

    private final AuthController authController = new AuthController();
    private final JTextField txtNewUser = new JTextField(18);
    private final JPasswordField txtPass = new JPasswordField(18);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"Empleado", "Cajero", "Gerente", "Administrador"});
    private final JPasswordField txtAdminPass = new JPasswordField(18);
    private final JLabel lblStatus = new JLabel(" ");

    public FrmRegisterUser(Frame parent) {
        super(parent, "Crear Nuevo Usuario - PrintFlow", true);
        setSize(420, 360);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiHelper.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("Crear Nuevo Usuario");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Requiere autorización con contraseña de Administrador");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(new Color(210, 230, 245));
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(16, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        UiHelper.configurePasswordDots(txtPass, txtAdminPass);
        cmbRole.setPreferredSize(new Dimension(180, 28));

        gbc.gridx = 0; gbc.gridy = 0; form.add(label("Nuevo usuario:", UiHelper.TEXT), gbc);
        gbc.gridx = 1; form.add(txtNewUser, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(label("Contraseña:", UiHelper.TEXT), gbc);
        gbc.gridx = 1; form.add(txtPass, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(label("Perfil:", UiHelper.TEXT), gbc);
        gbc.gridx = 1; form.add(cmbRole, gbc);

        gbc.gridx = 0; gbc.gridy = 3; form.add(label("Contraseña Admin:", UiHelper.PRIMARY), gbc);
        gbc.gridx = 1; form.add(txtAdminPass, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        form.add(lblStatus, gbc);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        footer.setBackground(UiHelper.BG_LIGHT);
        JButton btnSave = UiHelper.createButton("Crear usuario", UiHelper.PRIMARY, Color.WHITE);
        JButton btnCancel = UiHelper.createButton("Cancelar", Color.WHITE, UiHelper.TEXT);
        footer.add(btnSave);
        footer.add(btnCancel);

        add(header, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> {
            try {
                authController.registerUserWithAdminPassword(
                        txtNewUser.getText(),
                        new String(txtPass.getPassword()),
                        (String) cmbRole.getSelectedItem(),
                        new String(txtAdminPass.getPassword()));
                JOptionPane.showMessageDialog(this, "Usuario creado correctamente.", "PrintFlow", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });
        btnCancel.addActionListener(e -> dispose());
    }

    private JLabel label(String text, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(color);
        return lbl;
    }
}
