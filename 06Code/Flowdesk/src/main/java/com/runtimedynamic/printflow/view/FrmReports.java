package com.runtimedynamic.printflow.view;

import com.runtimedynamic.printflow.controller.CatalogController;
import com.runtimedynamic.printflow.controller.CustomerController;
import com.runtimedynamic.printflow.controller.MovementController;
import com.runtimedynamic.printflow.controller.OrderController;
import com.runtimedynamic.printflow.model.CashMovement;
import com.runtimedynamic.printflow.model.CatalogItem;
import com.runtimedynamic.printflow.model.Customer;
import com.runtimedynamic.printflow.model.WorkOrder;
import com.runtimedynamic.printflow.utils.DisplayLabels;
import com.runtimedynamic.printflow.utils.TableStyle;
import com.runtimedynamic.printflow.utils.UiHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class FrmReports extends JFrame {

    private final OrderController orderController = new OrderController();
    private final MovementController movementController = new MovementController();
    private final CustomerController customerController = new CustomerController();
    private final CatalogController catalogController = new CatalogController();

    private final JComboBox<String> cmbReport = new JComboBox<>(new String[]{
        "Órdenes de Trabajo", "Movimientos de Caja", "Clientes Registrados", "Catálogo de Productos y Servicios"
    });
    private final JLabel lblSummary = new JLabel("Resumen");
    private final DefaultTableModel model = new DefaultTableModel();
    private final JTable table = new JTable(model);

    public FrmReports() {
        setTitle("Reportes - PrintFlow");
        setSize(940, 610);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(UiHelper.createHeaderBanner("Reportes y Resumen General"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(UiHelper.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel topCard = new JPanel(new BorderLayout(0, 10));
        topCard.setBackground(Color.WHITE);
        topCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        lblSummary.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSummary.setForeground(UiHelper.PRIMARY);
        topCard.add(lblSummary, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controls.setBackground(Color.WHITE);
        JLabel lblView = new JLabel("Ver reporte:");
        lblView.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JButton btnRefresh = UiHelper.createButton("Actualizar", UiHelper.PRIMARY, Color.WHITE);
        JButton btnPrint = UiHelper.createButton("Imprimir", UiHelper.CYAN, Color.WHITE);
        JButton btnCsv = UiHelper.createButton("Exportar CSV", UiHelper.SUCCESS, Color.WHITE);
        JButton btnClose = UiHelper.createButton("Cerrar", Color.WHITE, UiHelper.TEXT);

        controls.add(lblView);
        controls.add(cmbReport);
        controls.add(btnRefresh);
        controls.add(btnPrint);
        controls.add(btnCsv);
        controls.add(btnClose);
        topCard.add(controls, BorderLayout.SOUTH);

        TableStyle.apply(table);
        center.add(topCard, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        cmbReport.addActionListener(e -> loadSelectedReport());
        btnRefresh.addActionListener(e -> loadSelectedReport());
        btnClose.addActionListener(e -> dispose());
        btnPrint.addActionListener(e -> {
            try {
                table.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo imprimir: " + ex.getMessage());
            }
        });
        btnCsv.addActionListener(e -> exportCsv());

        loadSelectedReport();
    }

    private void loadSelectedReport() {
        model.setRowCount(0);
        int idx = cmbReport.getSelectedIndex();
        if (idx == 0) {
            model.setColumnIdentifiers(new String[]{"ID Orden", "Cliente", "Producto / Servicio", "Cant.", "Total ($)", "Saldo ($)", "Estado", "Fecha"});
            for (WorkOrder o : orderController.findAll()) {
                model.addRow(new Object[]{
                    o.getOrderId(), o.getCustomerName(), o.getItemName(), o.getQuantity(),
                    String.format("%.2f", o.getTotal()), String.format("%.2f", o.getBalance()),
                    DisplayLabels.orderStatusToSpanish(o.getStatus()), o.getDate()
                });
            }
            lblSummary.setText(String.format("Resumen · Total órdenes: %d | Facturado: $%.2f",
                    orderController.findAll().size(), orderController.getTotalBilled()));
        } else if (idx == 1) {
            model.setColumnIdentifiers(new String[]{"ID Movimiento", "Tipo", "Monto ($)", "Método", "Concepto", "Fecha"});
            for (CashMovement m : movementController.findAll()) {
                model.addRow(new Object[]{
                    m.getMovementId(), DisplayLabels.movementTypeToSpanish(m.getType()),
                    String.format("%.2f", m.getAmount()), DisplayLabels.paymentMethodToSpanish(m.getPaymentMethod()),
                    m.getReason(), m.getDate()
                });
            }
            lblSummary.setText(String.format("Resumen · Ingresos: $%.2f | Egresos: $%.2f | Saldo en caja: $%.2f",
                    movementController.getTotalIncome(), movementController.getTotalExpense(), movementController.getCashBalance()));
        } else if (idx == 2) {
            model.setColumnIdentifiers(new String[]{"ID Cliente", "Nombre", "Teléfono", "Cédula / RUC", "Dirección"});
            for (Customer c : customerController.findAll()) {
                model.addRow(new Object[]{c.getCustomerId(), c.getName(), c.getPhone(), c.getIdNumber(), c.getAddress()});
            }
            lblSummary.setText("Resumen · Clientes registrados: " + customerController.findAll().size());
        } else {
            model.setColumnIdentifiers(new String[]{"ID", "Nombre", "Precio ($)", "Tipo", "Categoría"});
            for (CatalogItem i : catalogController.findAll()) {
                model.addRow(new Object[]{
                    i.getId(), i.getName(), String.format("%.2f", i.getPrice()),
                    DisplayLabels.itemTypeToSpanish(i.getItemType()), i.getCategoryName()
                });
            }
            lblSummary.setText("Resumen · Ítems en catálogo: " + catalogController.findAll().size());
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("reporte_printflow.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    fw.write(model.getColumnName(c) + (c < model.getColumnCount() - 1 ? "," : "\n"));
                }
                for (int r = 0; r < model.getRowCount(); r++) {
                    for (int c = 0; c < model.getColumnCount(); c++) {
                        fw.write(String.valueOf(model.getValueAt(r, c)).replace(",", " ")
                                + (c < model.getColumnCount() - 1 ? "," : "\n"));
                    }
                }
                JOptionPane.showMessageDialog(this, "Archivo CSV exportado correctamente.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al exportar: " + ex.getMessage());
            }
        }
    }
}
