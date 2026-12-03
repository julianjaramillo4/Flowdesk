package com.runtimedynamic.printflow.controller;

import com.runtimedynamic.printflow.dao.OrderDAO;
import com.runtimedynamic.printflow.model.WorkOrder;
import com.runtimedynamic.printflow.utils.DisplayLabels;
import com.runtimedynamic.printflow.utils.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderController {

    private final OrderDAO dao = new OrderDAO();

    public void create(String orderId, String customerName, String itemName, String qtyText, String unitPriceText, String balanceText, String statusLabel, String dateText) {
        dao.create(buildOrder(orderId, customerName, itemName, qtyText, unitPriceText, balanceText, statusLabel, dateText));
    }

    public void update(String orderId, String customerName, String itemName, String qtyText, String unitPriceText, String balanceText, String statusLabel, String dateText) {
        dao.update(buildOrder(orderId, customerName, itemName, qtyText, unitPriceText, balanceText, statusLabel, dateText));
    }

    public boolean delete(String orderId) {
        return dao.delete(Validation.requireText(orderId, "ID de orden"));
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

    public String nextId() {
        int max = 0;
        for (WorkOrder order : findAll()) {
            String digits = order.getOrderId().replaceAll("\\D+", "");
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
        double total = quantity * unitPrice;
        double balance = (balanceText == null || balanceText.isBlank())
                ? total
                : Validation.requireNonNegativeDouble(balanceText, "Saldo pendiente");
        String statusCode = DisplayLabels.orderStatusToCode(Validation.requireText(statusLabel, "Estado"));
        String cleanDate = (dateText == null || dateText.isBlank()) ? LocalDate.now().toString() : dateText.trim();
        if (!cleanDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("La fecha debe tener formato AAAA-MM-DD (Ej: 2026-12-02) o elíjala en el Calendario.");
        }
        return new WorkOrder(id, customer, item, quantity, unitPrice, total, balance, statusCode, cleanDate);
    }
}
