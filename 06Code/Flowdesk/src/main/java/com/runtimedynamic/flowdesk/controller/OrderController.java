package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.dao.OrderDAO;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderController {

    private final OrderDAO dao = new OrderDAO();
    private final MovementController movementController = new MovementController();

    public void create(String orderId, String customerName, String itemName, String qtyText, String unitPriceText, String balanceText, String statusLabel, String dateText) {
        WorkOrder order = buildOrder(orderId, customerName, itemName, qtyText, unitPriceText, balanceText, statusLabel, dateText);
        dao.create(order);
        double paidAdvance = Math.round((order.getTotal() - order.getBalance()) * 100.0) / 100.0;
        if (paidAdvance > 0) {
            movementController.registerAutomaticIncome(
                    paidAdvance,
                    "CASH",
                    "Abono inicial Orden " + order.getOrderId() + " - " + order.getCustomerName(),
                    order.getDate());
        }
    }

    public void update(String orderId, String customerName, String itemName, String qtyText, String unitPriceText, String balanceText, String statusLabel, String dateText) {
        WorkOrder existing = dao.findById(Validation.requireText(orderId, "ID de orden"));
        WorkOrder updated = buildOrder(orderId, customerName, itemName, qtyText, unitPriceText, balanceText, statusLabel, dateText);
        dao.update(updated);
        if (existing != null) {
            double additionalPayment = Math.round((existing.getBalance() - updated.getBalance()) * 100.0) / 100.0;
            if (additionalPayment > 0) {
                movementController.registerAutomaticIncome(
                        additionalPayment,
                        "CASH",
                        "Pago / Cancelación Orden " + updated.getOrderId() + " - " + updated.getCustomerName(),
                        LocalDate.now().toString());
            }
        }
    }

    public boolean delete(String orderId) {
        String id = Validation.requireText(orderId, "ID de orden");
        WorkOrder existing = dao.findById(id);
        if (existing != null && "DELIVERED".equalsIgnoreCase(existing.getStatus())) {
            throw new IllegalArgumentException("No se puede eliminar una orden ya entregada.");
        }
        return dao.delete(id);
    }

    public List<WorkOrder> findAll() {
        return dao.findAll();
    }

    public List<WorkOrder> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String lower = query.trim().toLowerCase();
        List<WorkOrder> result = new ArrayList<>();
        for (WorkOrder order : findAll()) {
            String spanishStatus = DisplayLabels.orderStatusToSpanish(order.getStatus()).toLowerCase();
            if (order.getOrderId().toLowerCase().contains(lower)
                    || order.getCustomerName().toLowerCase().contains(lower)
                    || order.getItemName().toLowerCase().contains(lower)
                    || spanishStatus.contains(lower)) {
                result.add(order);
            }
        }
        return result;
    }

    public double getTotalBilled() {
        double sum = 0;
        for (WorkOrder order : findAll()) {
            sum += order.getTotal();
        }
        return sum;
    }

    public double getTotalPendingBalance() {
        double sum = 0;
        for (WorkOrder order : findAll()) {
            sum += order.getBalance();
        }
        return sum;
    }

    public String nextId() {
        int max = 0;
        for (WorkOrder order : findAll()) {
            String digits = order.getOrderId().replaceAll("\D+", "");
            if (!digits.isEmpty()) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }
        return "WO-" + String.format("%03d", max + 1);
    }

    private WorkOrder buildOrder(String orderId, String customerName, String itemName, String qtyText, String unitPriceText, String balanceText, String statusLabel, String dateText) {
        String id = Validation.requireText(orderId, "ID de orden");
        String customer = Validation.requireText(customerName, "Cliente");
        String item = Validation.requireText(itemName, "Producto / Servicio");
        int quantity = Validation.requirePositiveInt(qtyText, "Cantidad");
        double unitPrice = Validation.requirePositiveDouble(unitPriceText, "Precio unitario");
        double total = Math.round(quantity * unitPrice * 100.0) / 100.0;
        double balance = (balanceText == null || balanceText.isBlank())
                ? total
                : Validation.requireNonNegativeDouble(balanceText, "Saldo pendiente");
        if (balance > total) {
            throw new IllegalArgumentException("El saldo pendiente ($" + String.format("%.2f", balance) + ") no puede ser mayor al total ($" + String.format("%.2f", total) + ").");
        }
        String statusCode = DisplayLabels.orderStatusToCode(Validation.requireText(statusLabel, "Estado"));
        if ("DELIVERED".equalsIgnoreCase(statusCode) && balance > 0.009) {
            throw new IllegalArgumentException("No se puede marcar como ENTREGADO una orden con saldo pendiente ($" + String.format("%.2f", balance) + ").");
        }
        String cleanDate = (dateText == null || dateText.isBlank()) ? LocalDate.now().toString() : dateText.trim();
        if (!cleanDate.matches("\d{4}-\d{2}-\d{2}")) {
            throw new IllegalArgumentException("La fecha debe tener formato AAAA-MM-DD (Ej: 2026-12-02) o elíjala en el Calendario.");
        }
        return new WorkOrder(id, customer, item, quantity, unitPrice, total, balance, statusCode, cleanDate);
    }
}
