package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.model.CashMovement;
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
import java.awt.GridLayout;
import java.awt.print.PrinterException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class FrmReports extends JDialog {

    private final OrderController orderController = new OrderController();
    private final MovementController movementController = new MovementController();
    private final CustomerController customerController = new CustomerController();
    private final CatalogController catalogController = new CatalogController();

    private final JComboBox<String> cmbReport = new JComboBox<>(new String[]{"Órdenes de Trabajo", "Movimientos de Caja", "Clientes Registrados", "Catálogo de Productos y Servicios"});
    private final JLabel lblSummary = new JLabel(" ");
    private final JLabel lblStatus = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FrmReports(Frame owner) {
        super(owner, "Reportes y Resumen General - FlowDesk", true);
        setSize(920, 600);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(242, 245, 249));
        root.add(buildBanner("Reportes y Resumen General"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(new Color(242, 245, 249));
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel summaryCard = new JPanel();
        summaryCard.setBackground(Color.WHITE);
        summaryCard.setLayout(new BoxLayout(summaryCard, BoxLayout.Y_AXIS));
        summaryCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 230, 236)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel lblSumTitle = new JLabel("Resumen");
        lblSumTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSumTitle.setForeground(UiHelper.PRIMARY);
        lblSummary.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        summaryCard.add(lblSumTitle);
        summaryCard.add(lblSummary);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controls.setBackground(Color.WHITE);
        controls.setBorder(BorderFactory.createLineBorder(new Color(224, 230, 236)));

        JLabel lblSelect = new JLabel("Ver reporte:");
        lblSelect.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JButton btnRefresh = actionBtn("Actualizar", UiHelper.PRIMARY, Color.WHITE, 105);
        JButton btnPrint = actionBtn("Imprimir", UiHelper.CYAN, Color.WHITE, 100);
        JButton btnExport = actionBtn("Exportar CSV", UiHelper.SUCCESS, Color.WHITE, 120);
        JButton btnClose = actionBtn("Cerrar", Color.WHITE, UiHelper.TEXT, 90);

        controls.add(lblSelect);
        controls.add(cmbReport);
        controls.add(btnRefresh);
        controls.add(btnPrint);
        controls.add(btnExport);
        controls.add(btnClose);

        JPanel topStack = new JPanel(new BorderLayout(0, 8));
        topStack.setOpaque(false);
        topStack.add(summaryCard, BorderLayout.NORTH);
        topStack.add(controls, BorderLayout.SOUTH);

        TableStyle.apply(table);
        body.add(topStack, BorderLayout.NORTH);
        body.add(new JScrollPane(table), BorderLayout.CENTER);
        body.add(lblStatus, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        cmbReport.addActionListener(e -> loadReport());
        btnRefresh.addActionListener(e -> loadReport());
        btnPrint.addActionListener(e -> {
            try {
                table.print();
            } catch (PrinterException ex) {
                UiHelper.showError(this, lblStatus, "No se pudo imprimir el reporte.");
            }
        });
        btnExport.addActionListener(e -> exportCsv());
        btnClose.addActionListener(e -> dispose());

        loadReport();
    }

    private void loadReport() {
        lblSummary.setText(String.format(
                "Facturado: $%.2f   |   Por cobrar: $%.2f   |   Ingresos: $%.2f   |   Egresos: $%.2f   |   Saldo en caja: $%.2f",
                orderController.getTotalBilled(),
                orderController.getTotalPendingBalance(),
                movementController.getTotalIncome(),
                movementController.getTotalExpense(),
                movementController.getCashBalance()));

        int idx = cmbReport.getSelectedIndex();
        model.setRowCount(0);
        if (idx == 0) {
            model.setColumnIdentifiers(new String[]{"ID Orden", "Cliente", "Producto / Servicio", "Cant.", "Total", "Saldo", "Estado", "Fecha"});
            for (WorkOrder o : orderController.findAll()) {
                model.addRow(new Object[]{
                    o.getOrderId(),
                    o.getCustomerName(),
                    o.getItemName(),
                    o.getQuantity(),
                    String.format("$%.2f", o.getTotal()),
                    String.format("$%.2f", o.getBalance()),
                    DisplayLabels.orderStatusToSpanish(o.getStatus()),
                    o.getDate()
                });
            }
        } else if (idx == 1) {
            model.setColumnIdentifiers(new String[]{"ID Movimiento", "Tipo", "Monto", "Método de Pago", "Concepto", "Fecha"});
            for (CashMovement m : movementController.findAll()) {
                model.addRow(new Object[]{
                    m.getMovementId(),
                    DisplayLabels.movementTypeToSpanish(m.getType()),
                    String.format("$%.2f", m.getAmount()),
                    DisplayLabels.paymentMethodToSpanish(m.getPaymentMethod()),
                    m.getReason(),
                    m.getDate()
                });
            }
        } else if (idx == 2) {
            model.setColumnIdentifiers(new String[]{"ID Cliente", "Nombre", "Teléfono", "Cédula / RUC", "Dirección", "F. Nacimiento"});
            for (Customer c : customerController.findAll()) {
                model.addRow(new Object[]{c.getCustomerId(), c.getName(), c.getPhone(), c.getIdNumber(), c.getAddress(), c.getBirthDate()});
            }
        } else {
            model.setColumnIdentifiers(new String[]{"ID Ítem", "Nombre", "Descripción", "Precio ($)", "Tipo", "Categoría"});
            for (CatalogItem item : catalogController.findAll()) {
                model.addRow(new Object[]{
                    item.getId(),
                    item.getName(),
                    item.getDescription(),
                    String.format("$%.2f", item.getPrice()),
                    DisplayLabels.itemTypeToSpanish(item.getItemType()),
                    item.getCategoryName()
                });
            }
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("reporte_flowdesk.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter out = new PrintWriter(new FileWriter(chooser.getSelectedFile()))) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    out.print(model.getColumnName(c) + (c < model.getColumnCount() - 1 ? "," : ""));
                }
                out.println();
                for (int r = 0; r < model.getRowCount(); r++) {
                    for (int c = 0; c < model.getColumnCount(); c++) {
                        String val = String.valueOf(model.getValueAt(r, c)).replace(",", ";");
                        out.print(val + (c < model.getColumnCount() - 1 ? "," : ""));
                    }
                    out.println();
                }
                UiHelper.showSuccess(lblStatus, "Reporte exportado a CSV correctamente.");
            } catch (IOException ex) {
                UiHelper.showError(this, lblStatus, "Error al exportar el archivo CSV.");
            }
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
