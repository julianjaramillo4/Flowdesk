package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.controller.AuthController;
import com.runtimedynamic.printflow.controller.UserController;
import com.runtimedynamic.printflow.model.User;
import com.runtimedynamic.printflow.utils.TableStyle;
import com.runtimedynamic.printflow.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class FrmUsers extends JFrame {

    private final UserController controller = new UserController();
    private final JTextField txtId = new JTextField(16);
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"Administrador", "Gerente", "Cajero", "Empleado"});
    private final JTextField txtSearch = new JTextField(22);
    private final JLabel lblStatus = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID Usuario", "Usuario", "Perfil"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmUsers() {
        setTitle("Usuarios - PrintFlow");
        setSize(900, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(UiHelper.createHeaderBanner("Gestión de Usuarios"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(UiHelper.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        UiHelper.makeReadOnlyId(txtId);
        UiHelper.setPlaceholder(txtUsername, "Ej: operador1", "Nombre de usuario");
        UiHelper.configurePasswordDots(txtPassword);

        gbc.gridx = 0; gbc.gridy = 0; form.add(bold("ID Usuario:"), gbc);
        gbc.gridx = 1; form.add(txtId, gbc);
        gbc.gridx = 2; form.add(bold("Usuario:"), gbc);
        gbc.gridx = 3; form.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(bold("Contraseña:"), gbc);
        gbc.gridx = 1; form.add(txtPassword, gbc);
        gbc.gridx = 2; form.add(bold("Perfil:"), gbc);
        gbc.gridx = 3; form.add(cmbRole, gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        actions.setBackground(Color.WHITE);
        JButton btnSave = UiHelper.createButton("Guardar", UiHelper.PRIMARY, Color.WHITE);
        JButton btnUpdate = UiHelper.createButton("Actualizar", UiHelper.CYAN, Color.WHITE);
        JButton btnDelete = UiHelper.createButton("Eliminar", UiHelper.DANGER, Color.WHITE);
        JButton btnClear = UiHelper.createButton("Limpiar", Color.WHITE, UiHelper.TEXT);
        JButton btnClose = UiHelper.createButton("Cerrar", Color.WHITE, UiHelper.TEXT);
        actions.add(btnSave);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);
        actions.add(btnClose);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        form.add(actions, gbc);

        gbc.gridy = 3;
        form.add(lblStatus, gbc);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        search.setBackground(Color.WHITE);
        search.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
        JButton btnSearch = UiHelper.createButton("Buscar", Color.WHITE, UiHelper.TEXT);
        JButton btnAll = UiHelper.createButton("Ver todos", Color.WHITE, UiHelper.TEXT);
        search.add(bold("Buscar:"));
        search.add(txtSearch);
        search.add(btnSearch);
        search.add(btnAll);

        TableStyle.apply(table);
        JPanel topStack = new JPanel(new BorderLayout(0, 10));
        topStack.setBackground(UiHelper.BG_LIGHT);
        topStack.add(form, BorderLayout.NORTH);
        topStack.add(search, BorderLayout.SOUTH);

        center.add(topStack, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        btnSave.addActionListener(e -> {
            try {
                controller.create(txtId.getText(), UiHelper.getFieldValue(txtUsername), new String(txtPassword.getPassword()), (String) cmbRole.getSelectedItem());
                refresh(controller.findAll());
                clearForm();
                UiHelper.showSuccess(lblStatus, "Usuario creado.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                controller.update(txtId.getText(), UiHelper.getFieldValue(txtUsername), new String(txtPassword.getPassword()), (String) cmbRole.getSelectedItem());
                refresh(controller.findAll());
                clearForm();
                UiHelper.showSuccess(lblStatus, "Usuario actualizado.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnDelete.addActionListener(e -> {
            try {
                if (controller.delete(txtId.getText())) {
                    refresh(controller.findAll());
                    clearForm();
                    UiHelper.showSuccess(lblStatus, "Usuario eliminado.");
                } else {
                    UiHelper.showError(this, lblStatus, "Seleccione un usuario válido.");
                }
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnClear.addActionListener(e -> clearForm());
        btnClose.addActionListener(e -> dispose());
        btnSearch.addActionListener(e -> refresh(controller.search(txtSearch.getText())));
        btnAll.addActionListener(e -> {
            txtSearch.setText("");
            refresh(controller.findAll());
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                UiHelper.setFieldValue(txtUsername, model.getValueAt(row, 1).toString());
                txtPassword.setText("");
                cmbRole.setSelectedItem(model.getValueAt(row, 2).toString());
            }
        });

        refresh(controller.findAll());
        clearForm();
    }

    private void refresh(List<User> list) {
        model.setRowCount(0);
        for (User u : list) {
            model.addRow(new Object[]{u.getUserId(), u.getUsername(), AuthController.toRoleLabel(u.getRole())});
        }
    }

    private void clearForm() {
        txtId.setText(controller.nextId());
        UiHelper.clearField(txtUsername);
        txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
        table.clearSelection();
    }

    private JLabel bold(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return lbl;
    }
}
