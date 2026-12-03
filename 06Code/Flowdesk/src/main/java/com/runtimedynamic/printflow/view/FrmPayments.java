package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.controller.MovementController;
import com.runtimedynamic.printflow.model.CashMovement;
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

public class FrmPayments extends JFrame {

    private final MovementController controller = new MovementController();
    private final JTextField txtId = new JTextField(16);
    private final JComboBox<String> cmbType = new JComboBox<>(new String[]{"Ingreso", "Egreso"});
    private final JTextField txtAmount = new JTextField(16);
    private final JComboBox<String> cmbMethod = new JComboBox<>(new String[]{"Efectivo", "Transferencia", "Tarjeta", "Depósito"});
    private final JTextField txtReason = new JTextField(16);
    private final JTextField txtDate = new JTextField(10);
    private final JTextField txtSearch = new JTextField(22);
    private final JLabel lblStatus = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID Movimiento", "Tipo", "Monto ($)", "Método de pago", "Concepto", "Fecha"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmPayments() {
        setTitle("Caja y Pagos - PrintFlow");
        setSize(940, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(UiHelper.createHeaderBanner("Gestión de Caja y Pagos"), BorderLayout.NORTH);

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
        UiHelper.setPlaceholder(txtAmount, "Ej: 25.00", "Monto en dólares");
        UiHelper.setPlaceholder(txtReason, "Ej: Abono orden WO-001", "Motivo del movimiento");

        JButton btnCal = UiHelper.createButton("Calendario", UiHelper.CYAN, Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; form.add(bold("ID Movimiento:"), gbc);
        gbc.gridx = 1; form.add(txtId, gbc);
        gbc.gridx = 2; form.add(bold("Tipo:"), gbc);
        gbc.gridx = 3; form.add(cmbType, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(bold("Monto ($):"), gbc);
        gbc.gridx = 1; form.add(txtAmount, gbc);
        gbc.gridx = 2; form.add(bold("Método de pago:"), gbc);
        gbc.gridx = 3; form.add(cmbMethod, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(bold("Concepto:"), gbc);
        gbc.gridx = 1; form.add(txtReason, gbc);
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

        btnCal.addActionListener(e -> {
            String picked = FrmDatePicker.pickDate(this, txtDate.getText());
            if (picked != null) {
                txtDate.setText(picked);
            }
        });

        btnSave.addActionListener(e -> {
            try {
                controller.create(
                        txtId.getText(),
                        (String) cmbType.getSelectedItem(),
                        UiHelper.getFieldValue(txtAmount),
                        (String) cmbMethod.getSelectedItem(),
                        UiHelper.getFieldValue(txtReason),
                        txtDate.getText());
                refresh(controller.findAll());
                clearForm();
                UiHelper.showSuccess(lblStatus, "Movimiento de caja registrado.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                controller.update(
                        txtId.getText(),
                        (String) cmbType.getSelectedItem(),
                        UiHelper.getFieldValue(txtAmount),
                        (String) cmbMethod.getSelectedItem(),
                        UiHelper.getFieldValue(txtReason),
                        txtDate.getText());
                refresh(controller.findAll());
                clearForm();
                UiHelper.showSuccess(lblStatus, "Movimiento actualizado.");
            } catch (IllegalArgumentException ex) {
                UiHelper.showError(this, lblStatus, ex.getMessage());
            }
        });

        btnDelete.addActionListener(e -> {
            try {
                if (controller.delete(txtId.getText())) {
                    refresh(controller.findAll());
                    clearForm();
                    UiHelper.showSuccess(lblStatus, "Movimiento eliminado.");
                } else {
                    UiHelper.showError(this, lblStatus, "Seleccione un movimiento válido.");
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
                cmbType.setSelectedItem(model.getValueAt(row, 1).toString());
                UiHelper.setFieldValue(txtAmount, model.getValueAt(row, 2).toString());
                cmbMethod.setSelectedItem(model.getValueAt(row, 3).toString());
                UiHelper.setFieldValue(txtReason, model.getValueAt(row, 4).toString());
                txtDate.setText(model.getValueAt(row, 5).toString());
            }
        });

        refresh(controller.findAll());
        clearForm();
    }

    private void refresh(List<CashMovement> list) {
        model.setRowCount(0);
        for (CashMovement m : list) {
            model.addRow(new Object[]{
                m.getMovementId(),
                DisplayLabels.movementTypeToSpanish(m.getType()),
                String.format("%.2f", m.getAmount()),
                DisplayLabels.paymentMethodToSpanish(m.getPaymentMethod()),
                m.getReason(),
                m.getDate()
            });
        }
    }

    private void clearForm() {
        txtId.setText(controller.nextId());
        cmbType.setSelectedIndex(0);
        UiHelper.clearField(txtAmount);
        cmbMethod.setSelectedIndex(0);
        UiHelper.clearField(txtReason);
        txtDate.setText(LocalDate.now().toString());
        table.clearSelection();
    }

    private JLabel bold(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return lbl;
    }
}
