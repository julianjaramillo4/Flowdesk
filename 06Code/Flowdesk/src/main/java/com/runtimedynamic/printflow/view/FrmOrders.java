package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.controller.CatalogController;
import com.runtimedynamic.printflow.controller.CustomerController;
import com.runtimedynamic.printflow.controller.OrderController;
import com.runtimedynamic.printflow.model.CatalogItem;
import com.runtimedynamic.printflow.model.Customer;
import com.runtimedynamic.printflow.model.WorkOrder;
import com.runtimedynamic.printflow.utils.DisplayLabels;
import com.runtimedynamic.printflow.utils.TableStyle;
import com.runtimedynamic.printflow.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class FrmOrders extends JFrame {

    private final OrderController controller = new OrderController();
    private final CustomerController customerController = new CustomerController();
    private final CatalogController catalogController = new CatalogController();

    private final JTextField txtId = new JTextField(16);
    private final JComboBox<String> cmbCustomer = new JComboBox<>();
    private final JComboBox<String> cmbItem = new JComboBox<>();
    private final JTextField txtQty = new JTextField(16);
    private final JTextField txtUnitPrice = new JTextField(16);
    private final JTextField txtBalance = new JTextField(16);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Pendiente", "En espera", "En proceso", "Listo", "Completado", "Entregado"});
    private final JTextField txtDate = new JTextField(10);
    private final JTextField txtSearch = new JTextField(22);
    private final JLabel lblStatus = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID Orden", "Cliente", "Producto / Servicio", "Cant.", "P. Unit ($)", "Total ($)", "Saldo ($)", "Estado", "Fecha"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmOrders() {
        setTitle("Órdenes de Trabajo - PrintFlow");
        setSize(960, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(UiHelper.createHeaderBanner("Gestión de Órdenes de Trabajo"), BorderLayout.NORTH);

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
        UiHelper.setPlaceholder(txtQty, "Ej: 1", "Cantidad");
        UiHelper.setPlaceholder(txtUnitPrice, "Ej: 15.00", "Precio unitario");
        UiHelper.setPlaceholder(txtBalance, "Ej: 0.00", "Saldo pendiente");

        reloadCombos();

        JButton btnCal = UiHelper.createButton("Calendario", UiHelper.CYAN, Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; form.add(bold("ID Orden:"), gbc);
        gbc.gridx = 1; form.add(txtId, gbc);
        gbc.gridx = 2; form.add(bold("Cliente:"), gbc);
        gbc.gridx = 3; form.add(cmbCustomer, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(bold("Producto / Servicio:"), gbc);
        gbc.gridx = 1; form.add(cmbItem, gbc);
        gbc.gridx = 2; form.add(bold("Cantidad:"), gbc);
        gbc.gridx = 3; form.add(txtQty, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(bold("Precio Unit. ($):"), gbc);
        gbc.gridx = 1; form.add(txtUnitPrice, gbc);
        gbc.gridx = 2; form.add(bold("Saldo ($):"), gbc);
        gbc.gridx = 3; form.add(txtBalance, gbc);

        gbc.gridx = 0; gbc.gridy = 3; form.add(bold("Estado:"), gbc);
        gbc.gridx = 1; form.add(cmbStatus, gbc);
        gbc.gridx = 2; form.add(bold("Fecha:"), gbc);
        JPanel dateBox = new JPanel(new BorderLayout(6, 0));
        dateBox.setBackground(Color.WHITE);
        dateBox.add(txtDate, BorderLayout.CENTER);
        dateBox.add(btnCal, BorderLayout.EAST);
        gbc.gridx = 3; form.add(dateBox, gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        actions.setBackground(Color.WHITE);
        JButton btnSave = UiHelper.createButton("Guardar", UiHelper.PRIMARY, Color.WHITE);
        JButton btnUpdate = UiHelper.createButton("Actualizar", UiHelper.CYAN, Color.WHITE);
        JButton btnDelete = UiHelper.createButton("Eliminar", UiHelper.DANGER, Color.WHITE);
        JButton btnClear = UiHelper.createButton("Limpiar", Color.WHITE, UiHelper.TEXT);
        JButton btnCf = UiHelper.createButton("Consumidor Final", UiHelper.MAGENTA, Color.WHITE);
        btnCf.setPreferredSize(new Dimension(145, 34));
        JButton btnClose = UiHelper.createButton("Cerrar", Color.WHITE, UiHelper.TEXT);
        actions.add(btnSave);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);
        actions.add(btnCf);
        actions.add(btnClose);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 4;
        form.add(actions, gbc);

        gbc.gridy = 5;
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

        cmbItem.addActionListener(e -> {
            String selected = (String) cmbItem.getSelectedItem();
            Double price = catalogController.findPriceByName(selected);
            if (price != null) {
                UiHelper.setFieldValue(txtUnitPrice, String.format("%.2f", price).replace(",", "."));
            }
        });

        btnCal.addActionListener(e -> {
            String picked = FrmDatePicker.pickDate(this, txtDate.getText());
            if (picked != null) {
                txtDate.setText(picked);
            }
        });

        btnCf.addActionListener(e -> {
            Customer cf = customerController.ensureFinalConsumer();
            reloadCombos();
            cmbCustomer.setSelectedItem(cf.getName());
            UiHelper.showInfoStatus(lblStatus, "Cliente asignado: Consumidor Final.");
        });

        btnSave.addActionListener(e -> {
            try {
                controller.create(
                        txtId.getText(),
                        (String) cmbCustomer.getSelectedItem(),
                        (String) cmbItem.getSelectedItem(),
                        UiHelper.getFieldValue(txtQty),
                        UiHelper.getFieldValue(txtUnitPrice),
                        UiHelper.getFieldValue(txtBalance),
                        (String) cmbStatus.getSelectedItem(),
                        txtDate.getText());
                refresh(controller.findAll());
                clearForm();
                UiHelper.showSuccess(lblStatus, "Orden de trabajo registrada.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                controller.update(
                        txtId.getText(),
                        (String) cmbCustomer.getSelectedItem(),
                        (String) cmbItem.getSelectedItem(),
                        UiHelper.getFieldValue(txtQty),
                        UiHelper.getFieldValue(txtUnitPrice),
                        UiHelper.getFieldValue(txtBalance),
                        (String) cmbStatus.getSelectedItem(),
                        txtDate.getText());
                refresh(controller.findAll());
                clearForm();
                UiHelper.showSuccess(lblStatus, "Orden actualizada.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnDelete.addActionListener(e -> {
            try {
                if (controller.delete(txtId.getText())) {
                    refresh(controller.findAll());
                    clearForm();
                    UiHelper.showSuccess(lblStatus, "Orden eliminada.");
                } else {
                    UiHelper.showError(this, lblStatus, "Seleccione una orden válida.");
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
                cmbCustomer.setSelectedItem(model.getValueAt(row, 1).toString());
                cmbItem.setSelectedItem(model.getValueAt(row, 2).toString());
                UiHelper.setFieldValue(txtQty, model.getValueAt(row, 3).toString());
                UiHelper.setFieldValue(txtUnitPrice, model.getValueAt(row, 4).toString());
                UiHelper.setFieldValue(txtBalance, model.getValueAt(row, 6).toString());
                cmbStatus.setSelectedItem(model.getValueAt(row, 7).toString());
                txtDate.setText(model.getValueAt(row, 8).toString());
            }
        });

        refresh(controller.findAll());
        clearForm();
    }

    private void reloadCombos() {
        cmbCustomer.removeAllItems();
        Customer cf = customerController.ensureFinalConsumer();
        cmbCustomer.addItem(cf.getName());
        for (Customer c : customerController.findAll()) {
            if (!c.getName().equalsIgnoreCase(cf.getName())) {
                cmbCustomer.addItem(c.getName());
            }
        }
        cmbItem.removeAllItems();
        for (CatalogItem item : catalogController.findAll()) {
            cmbItem.addItem(item.getName());
        }
    }

    private void refresh(List<WorkOrder> list) {
        model.setRowCount(0);
        for (WorkOrder o : list) {
            model.addRow(new Object[]{
                o.getOrderId(),
                o.getCustomerName(),
                o.getItemName(),
                o.getQuantity(),
                String.format("%.2f", o.getUnitPrice()),
                String.format("%.2f", o.getTotal()),
                String.format("%.2f", o.getBalance()),
                DisplayLabels.orderStatusToSpanish(o.getStatus()),
                o.getDate()
            });
        }
    }

    private void clearForm() {
        txtId.setText(controller.nextId());
        if (cmbCustomer.getItemCount() > 0) {
            cmbCustomer.setSelectedIndex(0);
        }
        if (cmbItem.getItemCount() > 0) {
            cmbItem.setSelectedIndex(0);
        }
        UiHelper.clearField(txtQty);
        UiHelper.clearField(txtBalance);
        cmbStatus.setSelectedIndex(0);
        txtDate.setText(LocalDate.now().toString());
        table.clearSelection();
    }

    private JLabel bold(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return lbl;
    }
}
