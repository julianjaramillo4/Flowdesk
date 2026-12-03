package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.UserController;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.utils.TableStyle;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class FrmUsers extends JDialog {

    private final UserController controller = new UserController();
    private final JTextField txtId = new JTextField(16);
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"Administrador", "Gerente", "Cajero", "Empleado"});
    private final JTextField txtSearch = new JTextField(24);
    private final JLabel lblStatus = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID Usuario", "Usuario", "Perfil"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmUsers(Frame owner) {
        super(owner, "Usuarios - FlowDesk", true);
        setSize(860, 560);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(242, 245, 249));
        root.add(buildBanner("Gestión de Usuarios"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(new Color(242, 245, 249));
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 230, 236)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        UiHelper.makeReadOnlyId(txtId);
        UiHelper.configurePasswordDots(txtPassword);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(boldLabel("ID Usuario:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);
        gbc.gridx = 2;
        formPanel.add(boldLabel("Usuario:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(boldLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtPassword, gbc);
        gbc.gridx = 2;
        formPanel.add(boldLabel("Perfil:"), gbc);
        gbc.gridx = 3;
        formPanel.add(cmbRole, gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        actions.setBackground(Color.WHITE);
        actions.setBorder(BorderFactory.createLineBorder(new Color(224, 230, 236)));

        JButton btnSave = actionBtn("Guardar", UiHelper.PRIMARY, Color.WHITE, 100);
        JButton btnUpdate = actionBtn("Actualizar", UiHelper.CYAN, Color.WHITE, 100);
        JButton btnDelete = actionBtn("Eliminar", UiHelper.DANGER, Color.WHITE, 100);
        JButton btnClear = actionBtn("Limpiar", Color.WHITE, UiHelper.TEXT, 96);
        JButton btnClose = actionBtn("Cerrar", Color.WHITE, UiHelper.TEXT, 90);

        actions.add(btnSave);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);
        actions.add(btnClose);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        searchBar.setBackground(Color.WHITE);
        searchBar.setBorder(BorderFactory.createLineBorder(new Color(224, 230, 236)));
        JButton btnSearch = new JButton("Buscar");
        btnSearch.setBackground(Color.WHITE);
        JButton btnAll = new JButton("Ver todos");
        btnAll.setBackground(Color.WHITE);
        UiHelper.styleActionButtons(btnSearch, btnAll);
        searchBar.add(boldLabel("Buscar:"));
        searchBar.add(txtSearch);
        searchBar.add(btnSearch);
        searchBar.add(btnAll);

        JPanel topStack = new JPanel(new BorderLayout(0, 8));
        topStack.setOpaque(false);
        topStack.add(formPanel, BorderLayout.NORTH);
        topStack.add(actions, BorderLayout.CENTER);
        topStack.add(searchBar, BorderLayout.SOUTH);

        TableStyle.apply(table);
        body.add(topStack, BorderLayout.NORTH);
        body.add(new JScrollPane(table), BorderLayout.CENTER);
        body.add(lblStatus, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        btnSave.addActionListener(e -> {
            try {
                controller.create(
                        txtId.getText(),
                        txtUsername.getText(),
                        new String(txtPassword.getPassword()),
                        (String) cmbRole.getSelectedItem());
                clearForm();
                loadTable(controller.findAll());
                UiHelper.showSuccess(lblStatus, "Usuario registrado.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                controller.update(
                        txtId.getText(),
                        txtUsername.getText(),
                        new String(txtPassword.getPassword()),
                        (String) cmbRole.getSelectedItem());
                clearForm();
                loadTable(controller.findAll());
                UiHelper.showSuccess(lblStatus, "Usuario actualizado.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnDelete.addActionListener(e -> {
            try {
                if (JOptionPane.showConfirmDialog(this, "¿Eliminar el usuario " + txtId.getText() + "?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    if (controller.delete(txtId.getText())) {
                        clearForm();
                        loadTable(controller.findAll());
                        UiHelper.showSuccess(lblStatus, "Usuario eliminado.");
                    }
                }
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnClear.addActionListener(e -> clearForm());
        btnClose.addActionListener(e -> dispose());
        btnSearch.addActionListener(e -> loadTable(controller.search(txtSearch.getText())));
        btnAll.addActionListener(e -> {
            txtSearch.setText("");
            loadTable(controller.findAll());
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtUsername.setText(model.getValueAt(row, 1).toString());
                txtPassword.setText("");
                cmbRole.setSelectedItem(model.getValueAt(row, 2).toString());
            }
        });

        clearForm();
        loadTable(controller.findAll());
    }

    private void clearForm() {
        txtId.setText(controller.nextId());
        txtUsername.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedItem("Administrador");
        table.clearSelection();
    }

    private void loadTable(List<User> list) {
        model.setRowCount(0);
        for (User u : list) {
            model.addRow(new Object[]{u.getUserId(), u.getUsername(), AuthController.toRoleLabel(u.getRole())});
        }
    }

    private JPanel buildBanner(String titleText) {
        JPanel wrap = new JPanel(new BorderLayout());
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(UiHelper.PRIMARY);
        banner.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(Color.WHITE);
        JLabel brand = new JLabel("Imprenta Tumbaco · FlowDesk");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 12));
        brand.setForeground(UiHelper.YELLOW);
        banner.add(title, BorderLayout.WEST);
        banner.add(brand, BorderLayout.EAST);

        JPanel cmyk = new JPanel(new GridLayout(1, 4));
        cmyk.setPreferredSize(new Dimension(100, 5));
        JPanel p1 = new JPanel();
        p1.setBackground(UiHelper.CYAN);
        JPanel p2 = new JPanel();
        p2.setBackground(UiHelper.MAGENTA);
        JPanel p3 = new JPanel();
        p3.setBackground(UiHelper.YELLOW);
        JPanel p4 = new JPanel();
        p4.setBackground(UiHelper.PRIMARY_DARK);
        cmyk.add(p1);
        cmyk.add(p2);
        cmyk.add(p3);
        cmyk.add(p4);

        wrap.add(banner, BorderLayout.CENTER);
        wrap.add(cmyk, BorderLayout.SOUTH);
        return wrap;
    }

    private JLabel boldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return lbl;
    }

    private JButton actionBtn(String text, Color bg, Color fg, int width) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(width, 32));
        UiHelper.styleActionButtons(btn);
        return btn;
    }
}
