package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.controller.CustomerController;
import com.runtimedynamic.printflow.model.Customer;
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
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class FrmCustomers extends JFrame {

    private final CustomerController controller = new CustomerController();
    private final JTextField txtId = new JTextField(16);
    private final JTextField txtName = new JTextField(16);
    private final JTextField txtPhone = new JTextField(16);
    private final JTextField txtIdNumber = new JTextField(16);
    private final JTextField txtAddress = new JTextField(16);
    private final JTextField txtBirthDate = new JTextField(10);
    private final JTextField txtSearch = new JTextField(22);
    private final JLabel lblStatus = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nombre completo", "Teléfono", "Cédula / RUC", "Dirección", "F. Nacimiento"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmCustomers() {
        setTitle("Clientes - PrintFlow");
        setSize(940, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(UiHelper.createHeaderBanner("Gestión de Clientes"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(UiHelper.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        UiHelper.makeReadOnlyId(txtId);
        UiHelper.setPlaceholder(txtName, "Ej: Juan Pérez", "Nombre completo del cliente");
        UiHelper.setPlaceholder(txtPhone, "Ej: 0984281659", "Teléfono de 7 a 10 dígitos");
        UiHelper.setPlaceholder(txtIdNumber, "Ej: 1712345678", "Cédula (10) o RUC (13)");
        UiHelper.setPlaceholder(txtAddress, "Ej: Tumbaco Centro", "Dirección");
        UiHelper.setPlaceholder(txtBirthDate, "AAAA-MM-DD", "Fecha de nacimiento");

        JButton btnCal = UiHelper.createButton("Calendario", UiHelper.CYAN, Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(bold("ID Cliente:"), gbc);
        gbc.gridx = 1; formPanel.add(txtId, gbc);
        gbc.gridx = 2; formPanel.add(bold("Nombre completo:"), gbc);
        gbc.gridx = 3; formPanel.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(bold("Teléfono:"), gbc);
        gbc.gridx = 1; formPanel.add(txtPhone, gbc);
        gbc.gridx = 2; formPanel.add(bold("Cédula / RUC:"), gbc);
        gbc.gridx = 3; formPanel.add(txtIdNumber, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(bold("Dirección:"), gbc);
        gbc.gridx = 1; formPanel.add(txtAddress, gbc);
        gbc.gridx = 2; formPanel.add(bold("F. Nacimiento:"), gbc);
        JPanel dateBox = new JPanel(new BorderLayout(6, 0));
        dateBox.setBackground(Color.WHITE);
        dateBox.add(txtBirthDate, BorderLayout.CENTER);
        dateBox.add(btnCal, BorderLayout.EAST);
        gbc.gridx = 3; formPanel.add(dateBox, gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        actions.setBackground(Color.WHITE);
        JButton btnSave = UiHelper.createButton("Guardar", UiHelper.PRIMARY, Color.WHITE);
        JButton btnUpdate = UiHelper.createButton("Actualizar", UiHelper.CYAN, Color.WHITE);
        JButton btnDelete = UiHelper.createButton("Eliminar", UiHelper.DANGER, Color.WHITE);
        JButton btnClear = UiHelper.createButton("Limpiar", Color.WHITE, UiHelper.TEXT);
        JButton btnFinalConsumer = UiHelper.createButton("Consumidor Final", UiHelper.MAGENTA, Color.WHITE);
        btnFinalConsumer.setPreferredSize(new java.awt.Dimension(145, 34));
        JButton btnClose = UiHelper.createButton("Cerrar", Color.WHITE, UiHelper.TEXT);
        actions.add(btnSave);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);
        actions.add(btnFinalConsumer);
        actions.add(btnClose);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        formPanel.add(actions, gbc);

        gbc.gridy = 4;
        formPanel.add(lblStatus, gbc);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
        JButton btnSearch = UiHelper.createButton("Buscar", Color.WHITE, UiHelper.TEXT);
        JButton btnAll = UiHelper.createButton("Ver todos", Color.WHITE, UiHelper.TEXT);
        searchPanel.add(bold("Buscar:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnAll);

        TableStyle.apply(table);
        JScrollPane scroll = new JScrollPane(table);

        JPanel topStack = new JPanel(new BorderLayout(0, 10));
        topStack.setBackground(UiHelper.BG_LIGHT);
        topStack.add(formPanel, BorderLayout.NORTH);
        topStack.add(searchPanel, BorderLayout.SOUTH);

        center.add(topStack, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        btnCal.addActionListener(e -> {
            String picked = FrmDatePicker.pickDate(this, UiHelper.getFieldValue(txtBirthDate));
            if (picked != null) {
                UiHelper.setFieldValue(txtBirthDate, picked);
            }
        });

        btnSave.addActionListener(e -> {
            try {
                controller.create(
                        txtId.getText(),
                        UiHelper.getFieldValue(txtName),
                        UiHelper.getFieldValue(txtPhone),
                        UiHelper.getFieldValue(txtIdNumber),
                        UiHelper.getFieldValue(txtAddress),
                        UiHelper.getFieldValue(txtBirthDate));
                refresh(controller.findAll());
                clearForm();
                UiHelper.showSuccess(lblStatus, "Cliente registrado correctamente.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                controller.update(
                        txtId.getText(),
                        UiHelper.getFieldValue(txtName),
                        UiHelper.getFieldValue(txtPhone),
                        UiHelper.getFieldValue(txtIdNumber),
                        UiHelper.getFieldValue(txtAddress),
                        UiHelper.getFieldValue(txtBirthDate));
                refresh(controller.findAll());
                clearForm();
                UiHelper.showSuccess(lblStatus, "Cliente actualizado correctamente.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnDelete.addActionListener(e -> {
            try {
                if (controller.delete(txtId.getText())) {
                    refresh(controller.findAll());
                    clearForm();
                    UiHelper.showSuccess(lblStatus, "Cliente eliminado.");
                } else {
                    UiHelper.showError(this, lblStatus, "Seleccione un cliente válido para eliminar.");
                }
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnFinalConsumer.addActionListener(e -> {
            Customer cf = controller.ensureFinalConsumer();
            txtId.setText(cf.getCustomerId());
            UiHelper.setFieldValue(txtName, cf.getName());
            UiHelper.setFieldValue(txtPhone, cf.getPhone());
            UiHelper.setFieldValue(txtIdNumber, cf.getIdNumber());
            UiHelper.setFieldValue(txtAddress, cf.getAddress());
            UiHelper.setFieldValue(txtBirthDate, cf.getBirthDate());
            refresh(controller.findAll());
            UiHelper.showInfoStatus(lblStatus, "Consumidor Final cargado.");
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
                UiHelper.setFieldValue(txtName, model.getValueAt(row, 1).toString());
                UiHelper.setFieldValue(txtPhone, model.getValueAt(row, 2).toString());
                UiHelper.setFieldValue(txtIdNumber, model.getValueAt(row, 3).toString());
                UiHelper.setFieldValue(txtAddress, model.getValueAt(row, 4).toString());
                UiHelper.setFieldValue(txtBirthDate, model.getValueAt(row, 5).toString());
            }
        });

        refresh(controller.findAll());
        clearForm();
    }

    private void refresh(List<Customer> list) {
        model.setRowCount(0);
        for (Customer c : list) {
            model.addRow(new Object[]{c.getCustomerId(), c.getName(), c.getPhone(), c.getIdNumber(), c.getAddress(), c.getBirthDate()});
        }
    }

    private void clearForm() {
        txtId.setText(controller.nextId());
        UiHelper.clearField(txtName);
        UiHelper.clearField(txtPhone);
        UiHelper.clearField(txtIdNumber);
        UiHelper.clearField(txtAddress);
        UiHelper.clearField(txtBirthDate);
        table.clearSelection();
    }

    private JLabel bold(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return lbl;
    }
}
