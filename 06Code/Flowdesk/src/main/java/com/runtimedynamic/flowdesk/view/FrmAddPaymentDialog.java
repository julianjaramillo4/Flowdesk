package com.runtimedynamic.flowdesk.view;

import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.UiHelper;
import com.runtimedynamic.flowdesk.utils.Validation;
import java.awt.Color;
import java.awt.Window;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Diálogo unificado para registrar un abono o pago total sobre una orden de trabajo.
 * Mantiene el mismo estilo de la tarjeta "Añadir pago" del panel principal.
 */
public class FrmAddPaymentDialog extends javax.swing.JDialog {

    public record PaymentResult(WorkOrder order, String amount, String method, String date) {
    }

    private final List<WorkOrder> orders;
    private PaymentResult result;

    /**
     * Constructor sin argumentos requerido por el editor visual de formularios de NetBeans.
     * No se usa en tiempo de ejecución; solo construye la interfaz para el diseñador.
     */
    public FrmAddPaymentDialog() {
        super((Window) null, "Añadir Pago - FlowDesk", ModalityType.APPLICATION_MODAL);
        this.orders = new ArrayList<>();
        initComponents();
        UiHelper.setWindowIcon(this);
        pack();
        setLocationRelativeTo(null);
    }

    private FrmAddPaymentDialog(
            Window owner,
            List<WorkOrder> orders,
            WorkOrder selectedOrder,
            String defaultMethod,
            String defaultDate) {
        super(owner, "Añadir Pago - FlowDesk", ModalityType.APPLICATION_MODAL);
        this.orders = new ArrayList<>(orders);
        initComponents();
        configureDialog(selectedOrder, defaultMethod, defaultDate);
        UiHelper.setWindowIcon(this);
        UiHelper.enableEscapeToClose(this);
    }

    /** Abre el diálogo y devuelve null si el usuario cancela. */
    public static PaymentResult show(
            Window owner,
            List<WorkOrder> orders,
            WorkOrder selectedOrder,
            String defaultMethod,
            String defaultDate) {
        if (orders == null || orders.isEmpty()) {
            return null;
        }
        FrmAddPaymentDialog dialog = new FrmAddPaymentDialog(owner, orders, selectedOrder, defaultMethod, defaultDate);
        dialog.setVisible(true);
        return dialog.result;
    }

    private void configureDialog(WorkOrder selectedOrder, String defaultMethod, String defaultDate) {
        lblTitle.setText(orders.size() == 1
                ? "Añadir Pago - Orden " + orders.get(0).getOrderId()
                : "Añadir Pago a Orden de Trabajo");

        boolean showOrderSelector = orders.size() > 1;
        lblOrder.setVisible(showOrderSelector);
        cmbOrder.setVisible(showOrderSelector);

        cmbOrder.removeAllItems();
        for (WorkOrder order : orders) {
            cmbOrder.addItem(String.format(Locale.US, "%s · %s (Saldo: $%.2f)",
                    order.getOrderId(), order.getCustomerName(), order.getBalance()));
        }
        int initialIndex = indexOf(selectedOrder);
        if (initialIndex < 0) {
            initialIndex = 0;
        }
        cmbOrder.setSelectedIndex(initialIndex);

        if (defaultMethod != null && !defaultMethod.isBlank()) {
            cmbMethod.setSelectedItem(defaultMethod);
        }
        txtDate.setText(defaultDate == null || defaultDate.isBlank()
                ? LocalDate.now().toString()
                : defaultDate);

        pnlSummary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(213, 223, 232), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        cmbOrder.addActionListener(e -> {
            updateSummary();
            WorkOrder order = getSelectedOrder();
            if (order != null) {
                txtAmount.setText(String.format(Locale.US, "%.2f", order.getBalance()));
            }
        });
        btnPickDate.addActionListener(e -> {
            String picked = FrmDatePicker.pickDate(this, txtDate.getText());
            if (picked != null) {
                txtDate.setText(picked);
            }
        });
        btnCancel.addActionListener(e -> dispose());
        btnConfirm.addActionListener(e -> confirmPayment());

        UiHelper.styleActionButtons(btnPickDate, btnCancel, btnConfirm);
        getRootPane().setDefaultButton(btnConfirm);

        updateSummary();
        WorkOrder order = getSelectedOrder();
        if (order != null) {
            txtAmount.setText(String.format(Locale.US, "%.2f", order.getBalance()));
        }
        pack();
        setLocationRelativeTo(getOwner());
    }

    private int indexOf(WorkOrder order) {
        if (order == null) {
            return -1;
        }
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getOrderId() != null
                    && orders.get(i).getOrderId().equals(order.getOrderId())) {
                return i;
            }
        }
        return orders.indexOf(order);
    }

    private WorkOrder getSelectedOrder() {
        if (orders.isEmpty()) {
            return null;
        }
        int index = cmbOrder == null ? 0 : Math.max(0, cmbOrder.getSelectedIndex());
        return index < orders.size() ? orders.get(index) : orders.get(0);
    }

    private void updateSummary() {
        WorkOrder order = getSelectedOrder();
        if (order == null) {
            lblSummary.setText("");
            return;
        }
        lblSummary.setText(String.format(
                Locale.US,
                "<html><b>Orden %s</b> · %s<br>Total: $%.2f &nbsp;|&nbsp; Pagado: $%.2f &nbsp;|&nbsp; <font color='#C62828'><b>Saldo pendiente: $%.2f</b></font></html>",
                order.getOrderId(), order.getCustomerName(), order.getTotal(), order.getPaidAmount(), order.getBalance()));
    }

    private void confirmPayment() {
        WorkOrder order = getSelectedOrder();
        if (order == null) {
            return;
        }
        try {
            String amountText = UiHelper.getFieldValue(txtAmount);
            double amount = Validation.requirePositiveDouble(amountText, "Monto a pagar");
            if (amount > order.getBalance() + 0.009) {
                throw new IllegalArgumentException(String.format(Locale.US,
                        "El abono ($%.2f) supera el saldo pendiente ($%.2f).", amount, order.getBalance()));
            }
            String date = Validation.requireText(UiHelper.getFieldValue(txtDate), "Fecha");
            result = new PaymentResult(order, amountText, String.valueOf(cmbMethod.getSelectedItem()), date);
            dispose();
        } catch (IllegalArgumentException ex) {
            FrmAlertDialog.showAlert(this, "Revise los datos del pago", ex.getMessage(), FrmAlertDialog.TYPE_WARNING);
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {//GEN-BEGIN:initComponents

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblBrand = new javax.swing.JLabel();
        pnlCmyk = new javax.swing.JPanel();
        pnlCyan = new javax.swing.JPanel();
        pnlMagenta = new javax.swing.JPanel();
        pnlYellow = new javax.swing.JPanel();
        pnlBlack = new javax.swing.JPanel();
        pnlBody = new javax.swing.JPanel();
        lblOrder = new javax.swing.JLabel();
        cmbOrder = new javax.swing.JComboBox<>();
        pnlSummary = new javax.swing.JPanel();
        lblSummary = new javax.swing.JLabel();
        lblAmount = new javax.swing.JLabel();
        txtAmount = new javax.swing.JTextField();
        lblMethod = new javax.swing.JLabel();
        cmbMethod = new javax.swing.JComboBox<>();
        lblDate = new javax.swing.JLabel();
        txtDate = new javax.swing.JTextField();
        btnPickDate = new javax.swing.JButton();
        pnlActions = new javax.swing.JPanel();
        btnCancel = new javax.swing.JButton();
        btnConfirm = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Añadir Pago - FlowDesk");
        setModal(true);
        setResizable(false);

        pnlHeader.setBackground(new java.awt.Color(11, 74, 111));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 15));
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("Añadir Pago a Orden de Trabajo");

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblBrand.setForeground(new java.awt.Color(242, 214, 61));
        lblBrand.setText("FlowDesk");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblBrand)
                .addGap(18, 18, 18))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitle)
                    .addComponent(lblBrand))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pnlCmyk.setLayout(new java.awt.GridLayout(1, 4));

        pnlCyan.setBackground(new java.awt.Color(27, 163, 220));
        javax.swing.GroupLayout pnlCyanLayout = new javax.swing.GroupLayout(pnlCyan);
        pnlCyan.setLayout(pnlCyanLayout);
        pnlCyanLayout.setHorizontalGroup(
            pnlCyanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlCyanLayout.setVerticalGroup(
            pnlCyanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 5, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlCyan);

        pnlMagenta.setBackground(new java.awt.Color(200, 30, 120));
        javax.swing.GroupLayout pnlMagentaLayout = new javax.swing.GroupLayout(pnlMagenta);
        pnlMagenta.setLayout(pnlMagentaLayout);
        pnlMagentaLayout.setHorizontalGroup(
            pnlMagentaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlMagentaLayout.setVerticalGroup(
            pnlMagentaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 5, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlMagenta);

        pnlYellow.setBackground(new java.awt.Color(242, 214, 61));
        javax.swing.GroupLayout pnlYellowLayout = new javax.swing.GroupLayout(pnlYellow);
        pnlYellow.setLayout(pnlYellowLayout);
        pnlYellowLayout.setHorizontalGroup(
            pnlYellowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlYellowLayout.setVerticalGroup(
            pnlYellowLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 5, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlYellow);

        pnlBlack.setBackground(new java.awt.Color(35, 31, 32));
        javax.swing.GroupLayout pnlBlackLayout = new javax.swing.GroupLayout(pnlBlack);
        pnlBlack.setLayout(pnlBlackLayout);
        pnlBlackLayout.setHorizontalGroup(
            pnlBlackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        pnlBlackLayout.setVerticalGroup(
            pnlBlackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 5, Short.MAX_VALUE)
        );
        pnlCmyk.add(pnlBlack);

        pnlBody.setBackground(new java.awt.Color(255, 255, 255));

        lblOrder.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblOrder.setText("Orden a abonar:");

        cmbOrder.setFont(new java.awt.Font("Segoe UI", 0, 13));

        pnlSummary.setBackground(new java.awt.Color(244, 247, 250));
        pnlSummary.setLayout(new java.awt.GridLayout(1, 1));

        lblSummary.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblSummary.setForeground(new java.awt.Color(26, 37, 48));
        lblSummary.setText("Resumen de la orden");
        pnlSummary.add(lblSummary);

        lblAmount.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblAmount.setText("Monto a pagar ($):");

        txtAmount.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblMethod.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblMethod.setText("Método de pago:");

        cmbMethod.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Efectivo", "Transferencia", "Tarjeta", "Depósito" }));
        cmbMethod.setFont(new java.awt.Font("Segoe UI", 0, 13));

        lblDate.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblDate.setText("Fecha:");

        txtDate.setFont(new java.awt.Font("Segoe UI", 0, 13));

        btnPickDate.setBackground(new java.awt.Color(27, 163, 220));
        btnPickDate.setFont(new java.awt.Font("Segoe UI", 1, 11));
        btnPickDate.setForeground(new java.awt.Color(255, 255, 255));
        btnPickDate.setText("Calendario");

        javax.swing.GroupLayout pnlBodyLayout = new javax.swing.GroupLayout(pnlBody);
        pnlBody.setLayout(pnlBodyLayout);
        pnlBodyLayout.setHorizontalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlBodyLayout.createSequentialGroup()
                        .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblOrder)
                            .addComponent(lblAmount)
                            .addComponent(lblMethod)
                            .addComponent(lblDate))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbOrder, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE)
                            .addComponent(txtAmount, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                            .addComponent(cmbMethod, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                            .addGroup(pnlBodyLayout.createSequentialGroup()
                                .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(8, 8, 8)
                                .addComponent(btnPickDate, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addGap(20, 20, 20))
        );
        pnlBodyLayout.setVerticalGroup(
            pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBodyLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(pnlSummary, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOrder)
                    .addComponent(cmbOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAmount)
                    .addComponent(txtAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMethod)
                    .addComponent(cmbMethod, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDate)
                    .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPickDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14))
        );

        pnlActions.setBackground(new java.awt.Color(248, 250, 252));

        btnCancel.setBackground(new java.awt.Color(230, 236, 242));
        btnCancel.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnCancel.setForeground(new java.awt.Color(26, 37, 48));
        btnCancel.setText("Cancelar");

        btnConfirm.setBackground(new java.awt.Color(27, 115, 64));
        btnConfirm.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnConfirm.setForeground(new java.awt.Color(255, 255, 255));
        btnConfirm.setText("Confirmar pago");

        javax.swing.GroupLayout pnlActionsLayout = new javax.swing.GroupLayout(pnlActions);
        pnlActions.setLayout(pnlActionsLayout);
        pnlActionsLayout.setHorizontalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlActionsLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnConfirm, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );
        pnlActionsLayout.setVerticalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActionsLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnConfirm, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlCmyk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlBody, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlActions, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlCmyk, javax.swing.GroupLayout.PREFERRED_SIZE, 5, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlBody, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(pnlActions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
        setLocationRelativeTo(null);
    }//GEN-END:initComponents

    //GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnConfirm;
    private javax.swing.JButton btnPickDate;
    private javax.swing.JComboBox<String> cmbMethod;
    private javax.swing.JComboBox<String> cmbOrder;
    private javax.swing.JLabel lblAmount;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblMethod;
    private javax.swing.JLabel lblOrder;
    private javax.swing.JLabel lblSummary;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlBlack;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlCmyk;
    private javax.swing.JPanel pnlCyan;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMagenta;
    private javax.swing.JPanel pnlSummary;
    private javax.swing.JPanel pnlYellow;
    private javax.swing.JTextField txtAmount;
    private javax.swing.JTextField txtDate;
    //GEN-END:variables
}
