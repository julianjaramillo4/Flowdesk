package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import com.runtimedynamic.flowdesk.model.Customer;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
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
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class FrmOrders extends JDialog {

    private final OrderController orderController = new OrderController();
    private final CustomerController customerController = new CustomerController();
    private final CatalogController catalogController = new CatalogController();

    private final JTextField txtOrderId = new JTextField(16);
    private final JComboBox<String> cmbCustomer = new JComboBox<>();
    private final JComboBox<String> cmbItem = new JComboBox<>();
    private final JTextField txtQuantity = new JTextField(16);
    private final JTextField txtUnitPrice = new JTextField(16);
    private final JTextField txtBalance = new JTextField(16);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Pendiente", "En espera", "En proceso", "Listo", "Completado", "Entregado"});
    private final JTextField txtDate = new JTextField(12);
    private final JTextField txtSearch = new JTextField(24);
    private final JLabel lblStatus = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID Orden", "Cliente", "Producto / Servicio", "Cant.", "P. Unit.", "Total", "Saldo", "Estado", "Fecha"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmOrders(Frame owner) {
        super(owner, "Órdenes de Trabajo - FlowDesk", true);
        setSize(960, 610);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(242, 245, 249));
        root.add(buildBanner("Gestión de Órdenes de Trabajo"), BorderLayout.NORTH);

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

        UiHelper.makeReadOnlyId(txtOrderId);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(boldLabel("ID Orden:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtOrderId, gbc);
        gbc.gridx = 2;
        formPanel.add(boldLabel("Cliente:"), gbc);
        gbc.gridx = 3;
        formPanel.add(cmbCustomer, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(boldLabel("Producto / Servicio:"), gbc);
        gbc.gridx = 1;
        formPanel.add(cmbItem, gbc);
        gbc.gridx = 2;
        formPanel.add(boldLabel("Cantidad:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtQuantity, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(boldLabel("Precio Unit. ($):"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtUnitPrice, gbc);
        gbc.gridx = 2;
        formPanel.add(boldLabel("Saldo ($):"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtBalance, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(boldLabel("Estado:"), gbc);
        gbc.gridx = 1;
        formPanel.add(cmbStatus, gbc);
        gbc.gridx = 2;
        formPanel.add(boldLabel("Fecha:"), gbc);

        JPanel dateWrap = new JPanel(new BorderLayout(6, 0));
        dateWrap.setOpaque(false);
        JButton btnCalendar = new JButton("Calendario");
        btnCalendar.setBackground(UiHelper.CYAN);
        btnCalendar.setForeground(Color.WHITE);
        btnCalendar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        UiHelper.styleActionButtons(btnCalendar);
        dateWrap.add(txtDate, BorderLayout.CENTER);
        dateWrap.add(btnCalendar, BorderLayout.EAST);
        gbc.gridx = 3;
        formPanel.add(dateWrap, gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        actions.setBackground(Color.WHITE);
        actions.setBorder(BorderFactory.createLineBorder(new Color(224, 230, 236)));

        JButton btnSave = actionBtn("Guardar", UiHelper.PRIMARY, Color.WHITE, 100);
        JButton btnUpdate = actionBtn("Actualizar", UiHelper.CYAN, Color.WHITE, 100);
        JButton btnDelete = actionBtn("Eliminar", UiHelper.DANGER, Color.WHITE, 100);
        JButton btnClear = actionBtn("Limpiar", Color.WHITE, UiHelper.TEXT, 96);
        JButton btnFinalConsumer = actionBtn("Consumidor Final", UiHelper.MAGENTA, Color.WHITE, 145);
        JButton btnClose = actionBtn("Cerrar", Color.WHITE, UiHelper.TEXT, 90);
        btnDelete.setEnabled(AuthController.canDeleteRecords());

        actions.add(btnSave);
        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);
        actions.add(btnFinalConsumer);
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

        loadCombos();

        cmbItem.addActionListener(e -> syncPriceFromCatalog());
        UiHelper.attachChangeListener(this::syncPriceFromCatalog, txtQuantity);

        btnCalendar.addActionListener(e -> {
            String picked = FrmDatePicker.pickDate(this, txtDate.getText());
            if (picked != null) {
                txtDate.setText(picked);
            }
        });

        btnSave.addActionListener(e -> {
            try {
                orderController.create(
                        txtOrderId.getText(),
                        (String) cmbCustomer.getSelectedItem(),
                        (String) cmbItem.getSelectedItem(),
                        txtQuantity.getText(),
                        txtUnitPrice.getText(),
                        txtBalance.getText(),
                        (String) cmbStatus.getSelectedItem(),
                        txtDate.getText());
                clearForm();
                loadTable(orderController.findAll());
                UiHelper.showSuccess(lblStatus, "Orden guardada y abono registrado en caja.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                orderController.update(
                        txtOrderId.getText(),
                        (String) cmbCustomer.getSelectedItem(),
                        (String) cmbItem.getSelectedItem(),
                        txtQuantity.getText(),
                        txtUnitPrice.getText(),
                        txtBalance.getText(),
                        (String) cmbStatus.getSelectedItem(),
                        txtDate.getText());
                clearForm();
                loadTable(orderController.findAll());
                UiHelper.showSuccess(lblStatus, "Orden actualizada.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnDelete.addActionListener(e -> {
            try {
                if (JOptionPane.showConfirmDialog(this, "¿Eliminar la orden " + txtOrderId.getText() + "?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    if (orderController.delete(txtOrderId.getText())) {
                        clearForm();
                        loadTable(orderController.findAll());
                        UiHelper.showSuccess(lblStatus, "Orden eliminada.");
                    }
                }
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnFinalConsumer.addActionListener(e -> {
            Customer cf = customerController.ensureFinalConsumer();
            loadCombos();
            cmbCustomer.setSelectedItem(cf.getName());
            UiHelper.showSuccess(lblStatus, "Seleccionado Consumidor Final.");
        });

        btnClear.addActionListener(e -> clearForm());
        btnClose.addActionListener(e -> dispose());
        btnSearch.addActionListener(e -> loadTable(orderController.search(txtSearch.getText())));
        btnAll.addActionListener(e -> {
            txtSearch.setText("");
            loadTable(orderController.findAll());
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtOrderId.setText(model.getValueAt(row, 0).toString());
                cmbCustomer.setSelectedItem(model.getValueAt(row, 1).toString());
                cmbItem.setSelectedItem(model.getValueAt(row, 2).toString());
                txtQuantity.setText(model.getValueAt(row, 3).toString());
                txtUnitPrice.setText(model.getValueAt(row, 4).toString().replace("$", ""));
                txtBalance.setText(model.getValueAt(row, 6).toString().replace("$", ""));
                cmbStatus.setSelectedItem(model.getValueAt(row, 7).toString());
                txtDate.setText(model.getValueAt(row, 8).toString());
            }
        });

        clearForm();
        loadTable(orderController.findAll());
    }

    private void loadCombos() {
        customerController.ensureFinalConsumer();
        cmbCustomer.removeAllItems();
        for (Customer c : customerController.findAll()) {
            cmbCustomer.addItem(c.getName());
        }
        cmbCustomer.setSelectedItem("Consumidor Final");

        cmbItem.removeAllItems();
        for (CatalogItem item : catalogController.findAll()) {
            cmbItem.addItem(item.getName());
        }
    }

    private void syncPriceFromCatalog() {
        String selected = (String) cmbItem.getSelectedItem();
        if (selected == null) {
            return;
        }
        int qty = 1;
        try {
            qty = Math.max(1, Integer.parseInt(txtQuantity.getText().trim()));
        } catch (NumberFormatException ignored) {
        }
        double unitPrice = catalogController.calculateVolumeUnitPrice(selected, qty);
        if (unitPrice > 0) {
            txtUnitPrice.setText(String.format("%.2f", unitPrice).replace(",", "."));
        }
    }

    private void clearForm() {
        txtOrderId.setText(orderController.nextId());
        cmbCustomer.setSelectedItem("Consumidor Final");
        if (cmbItem.getItemCount() > 0) {
            cmbItem.setSelectedIndex(0);
        }
        txtQuantity.setText("1");
        syncPriceFromCatalog();
        txtBalance.setText("");
        cmbStatus.setSelectedItem("Pendiente");
        txtDate.setText(LocalDate.now().toString());
        table.clearSelection();
    }

    private void loadTable(List<WorkOrder> list) {
        model.setRowCount(0);
        for (WorkOrder o : list) {
            model.addRow(new Object[]{
                o.getOrderId(),
                o.getCustomerName(),
                o.getItemName(),
                o.getQuantity(),
                String.format("$%.2f", o.getUnitPrice()),
                String.format("$%.2f", o.getTotal()),
                String.format("$%.2f", o.getBalance()),
                DisplayLabels.orderStatusToSpanish(o.getStatus()),
                o.getDate()
            });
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
