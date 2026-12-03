package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.controller.CatalogController;
import com.runtimedynamic.printflow.controller.CategoryController;
import com.runtimedynamic.printflow.model.CatalogItem;
import com.runtimedynamic.printflow.model.Category;
import com.runtimedynamic.printflow.utils.DisplayLabels;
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
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class FrmProducts extends JFrame {

    private final CatalogController controller = new CatalogController();
    private final CategoryController categoryController = new CategoryController();
    private final JTextField txtId = new JTextField(16);
    private final JTextField txtName = new JTextField(16);
    private final JTextField txtDescription = new JTextField(16);
    private final JTextField txtPrice = new JTextField(16);
    private final JComboBox<String> cmbType = new JComboBox<>(new String[]{"Producto", "Servicio", "Personalizado"});
    private final JComboBox<String> cmbCategory = new JComboBox<>();
    private final JTextField txtSearch = new JTextField(22);
    private final JLabel lblStatus = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nombre", "Descripción", "Precio ($)", "Tipo", "Categoría"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmProducts() {
        setTitle("Catálogo - PrintFlow");
        setSize(940, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(UiHelper.createHeaderBanner("Catálogo de Productos y Servicios"), BorderLayout.NORTH);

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
        UiHelper.setPlaceholder(txtName, "Ej: Tarjetas de Presentación", "Nombre del ítem");
        UiHelper.setPlaceholder(txtDescription, "Ej: Impresión full color", "Detalle del producto o servicio");
        UiHelper.setPlaceholder(txtPrice, "Ej: 15.00", "Precio unitario");

        for (Category cat : categoryController.findAll()) {
            cmbCategory.addItem(cat.getName());
        }

        gbc.gridx = 0; gbc.gridy = 0; form.add(bold("ID Ítem:"), gbc);
        gbc.gridx = 1; form.add(txtId, gbc);
        gbc.gridx = 2; form.add(bold("Nombre:"), gbc);
        gbc.gridx = 3; form.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(bold("Descripción:"), gbc);
        gbc.gridx = 1; form.add(txtDescription, gbc);
        gbc.gridx = 2; form.add(bold("Precio ($):"), gbc);
        gbc.gridx = 3; form.add(txtPrice, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(bold("Tipo:"), gbc);
        gbc.gridx = 1; form.add(cmbType, gbc);
        gbc.gridx = 2; form.add(bold("Categoría:"), gbc);
        gbc.gridx = 3; form.add(cmbCategory, gbc);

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
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        form.add(actions, gbc);

        gbc.gridy = 4;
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
                controller.create(
                        txtId.getText(),
                        UiHelper.getFieldValue(txtName),
                        UiHelper.getFieldValue(txtDescription),
                        UiHelper.getFieldValue(txtPrice),
                        (String) cmbType.getSelectedItem(),
                        (String) cmbCategory.getSelectedItem());
                refresh(controller.findAll());
                clearForm();
                UiHelper.showSuccess(lblStatus, "Ítem guardado en el catálogo.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                controller.update(
                        txtId.getText(),
                        UiHelper.getFieldValue(txtName),
                        UiHelper.getFieldValue(txtDescription),
                        UiHelper.getFieldValue(txtPrice),
                        (String) cmbType.getSelectedItem(),
                        (String) cmbCategory.getSelectedItem());
                refresh(controller.findAll());
                clearForm();
                UiHelper.showSuccess(lblStatus, "Ítem actualizado.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnDelete.addActionListener(e -> {
            try {
                if (controller.delete(txtId.getText())) {
                    refresh(controller.findAll());
                    clearForm();
                    UiHelper.showSuccess(lblStatus, "Ítem eliminado.");
                } else {
                    UiHelper.showError(this, lblStatus, "Seleccione un ítem válido.");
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
                UiHelper.setFieldValue(txtName, model.getValueAt(row, 1).toString());
                UiHelper.setFieldValue(txtDescription, model.getValueAt(row, 2).toString());
                UiHelper.setFieldValue(txtPrice, model.getValueAt(row, 3).toString());
                cmbType.setSelectedItem(model.getValueAt(row, 4).toString());
                cmbCategory.setSelectedItem(model.getValueAt(row, 5).toString());
            }
        });

        refresh(controller.findAll());
        clearForm();
    }

    private void refresh(List<CatalogItem> list) {
        model.setRowCount(0);
        for (CatalogItem item : list) {
            model.addRow(new Object[]{
                item.getId(),
                item.getName(),
                item.getDescription(),
                String.format("%.2f", item.getPrice()),
                DisplayLabels.itemTypeToSpanish(item.getItemType()),
                item.getCategoryName()
            });
        }
    }

    private void clearForm() {
        txtId.setText(controller.nextId());
        UiHelper.clearField(txtName);
        UiHelper.clearField(txtDescription);
        UiHelper.clearField(txtPrice);
        cmbType.setSelectedIndex(0);
        if (cmbCategory.getItemCount() > 0) {
            cmbCategory.setSelectedIndex(0);
        }
        table.clearSelection();
    }

    private JLabel bold(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return lbl;
    }
}
