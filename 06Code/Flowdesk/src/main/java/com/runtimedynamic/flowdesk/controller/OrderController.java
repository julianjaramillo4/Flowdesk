package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.dao.AuditLogDAO;
import com.runtimedynamic.flowdesk.dao.IGenericDAO;
import com.runtimedynamic.flowdesk.dao.OrderDAO;
import com.runtimedynamic.flowdesk.model.OrderDetail;
import com.runtimedynamic.flowdesk.model.OrderPayment;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import com.runtimedynamic.flowdesk.utils.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderController {

    private final IGenericDAO<WorkOrder> dao;
    private final MovementController movementController;

    public OrderController() {
        this(new OrderDAO(), new MovementController());
    }

    public OrderController(IGenericDAO<WorkOrder> dao, MovementController movementController) {
        this.dao = dao;
        this.movementController = movementController;
    }

    public void create(String orderId, String customerName, String itemName, String qtyText, String unitPriceText, String balanceText, String statusLabel, String dateText) {
        WorkOrder order = buildOrder(orderId, customerName, itemName, qtyText, unitPriceText, balanceText, statusLabel, dateText, false);
        persistNewOrderWithInitialAdvance(order, "CASH");
    }

    public OrderDetail buildOrderDetail(String itemName, String description, String qtyText, String unitPriceText) {
        String cleanName = Validation.requireText(itemName, "Producto / Servicio");
        String cleanDesc = description == null ? "" : description.trim();
        int quantity = Validation.requirePositiveInt(qtyText, "Cantidad");
        double unitPrice = MoneyUtils.round(Validation.requirePositiveDouble(unitPriceText, "Precio unitario"));
        return new OrderDetail(cleanName, cleanDesc, quantity, unitPrice);
    }

    public void mergeOrAddDetail(List<OrderDetail> details, OrderDetail newDetail, double mergedCatalogUnitPrice) {
        if (details == null || newDetail == null) {
            return;
        }
        String newName = newDetail.getItemName() == null ? "" : newDetail.getItemName().trim();
        String newDesc = newDetail.getDescription() == null ? "" : newDetail.getDescription().trim();
        for (OrderDetail existing : details) {
            String existingName = existing.getItemName() == null ? "" : existing.getItemName().trim();
            String existingDesc = existing.getDescription() == null ? "" : existing.getDescription().trim();
            if (existingName.equalsIgnoreCase(newName) && existingDesc.equalsIgnoreCase(newDesc)) {
                int combinedQty = existing.getQuantity() + newDetail.getQuantity();
                existing.setQuantity(combinedQty);
                existing.setUnitPrice(mergedCatalogUnitPrice > 0 ? mergedCatalogUnitPrice : newDetail.getUnitPrice());
                return;
            }
        }
        details.add(newDetail);
    }

    public double calculateItemSubtotal(String qtyText, String unitPriceText) {
        if (qtyText == null || qtyText.isBlank() || unitPriceText == null || unitPriceText.isBlank()) {
            return 0.0;
        }
        try {
            int qty = Integer.parseInt(qtyText.trim());
            double unitPrice = Double.parseDouble(unitPriceText.trim().replace(",", "."));
            if (qty <= 0 || unitPrice <= 0) {
                return 0.0;
            }
            return MoneyUtils.multiply(qty, MoneyUtils.round(unitPrice));
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    public double calculateDetailsTotal(List<OrderDetail> details) {
        if (details == null || details.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (OrderDetail detail : details) {
            if (detail != null) {
                total = MoneyUtils.add(total, detail.calculateSubtotal());
            }
        }
        return total;
    }

    public void createWithDetails(
            String orderId,
            String customerName,
            List<OrderDetail> details,
            String balanceText,
            String statusLabel,
            String dateText,
            String paymentMethodLabel) {
        WorkOrder order = buildOrderFromDetails(orderId, customerName, details, balanceText, statusLabel, dateText, false);
        String methodCode = DisplayLabels.paymentMethodToCode(paymentMethodLabel == null ? "Efectivo" : paymentMethodLabel);
        persistNewOrderWithInitialAdvance(order, methodCode);
    }

    public void updateWithDetails(
            String orderId,
            String customerName,
            List<OrderDetail> details,
            String balanceText,
            String statusLabel,
            String dateText,
            boolean allowCreditDelivery) {
        String id = Validation.requireText(orderId, "ID de orden");
        WorkOrder existing = dao.findById(id);
        WorkOrder updated = buildOrderFromDetails(id, customerName, details, balanceText, statusLabel, dateText, allowCreditDelivery);
        applyUpdateWithPaymentSync(existing, updated);
    }

    private WorkOrder buildOrderFromDetails(
            String orderId,
            String customerName,
            List<OrderDetail> details,
            String balanceText,
            String statusLabel,
            String dateText,
            boolean allowCreditDelivery) {
        if (details == null || details.isEmpty()) {
            throw new IllegalArgumentException("Agregue al menos un producto o servicio a la orden.");
        }
        String id = Validation.requireText(orderId, "ID de orden");
        String customer = Validation.requireText(customerName, "Cliente");
        double total = 0.0;
        int totalQty = 0;
        List<OrderDetail> cleanDetails = new ArrayList<>();
        for (OrderDetail detail : details) {
            if (detail == null || detail.getItemName() == null || detail.getItemName().isBlank()) {
                throw new IllegalArgumentException("Cada detalle debe tener un producto o servicio válido.");
            }
            if (detail.getQuantity() <= 0 || detail.getUnitPrice() <= 0) {
                throw new IllegalArgumentException("Cantidad y precio unitario deben ser mayores a cero.");
            }
            cleanDetails.add(new OrderDetail(detail.getItemName(), detail.getDescription(), detail.getQuantity(), detail.getUnitPrice()));
            total = MoneyUtils.add(total, detail.calculateSubtotal());
            totalQty += detail.getQuantity();
        }
        double balance = (balanceText == null || balanceText.isBlank())
                ? total
                : MoneyUtils.round(Validation.requireNonNegativeDouble(balanceText, "Saldo pendiente"));
        if (balance > total) {
            throw new IllegalArgumentException("El saldo pendiente ($" + String.format("%.2f", balance) + ") no puede ser mayor al total ($" + String.format("%.2f", total) + ").");
        }
        String statusCode = DisplayLabels.orderStatusToCode(Validation.requireText(statusLabel, "Estado"));
        if (!allowCreditDelivery && "DELIVERED".equalsIgnoreCase(statusCode) && balance > 0.009) {
            throw new IllegalArgumentException("No se puede marcar como ENTREGADO una orden con saldo pendiente ($" + String.format("%.2f", balance) + ").");
        }
        String cleanDate = (dateText == null || dateText.isBlank()) ? LocalDate.now().toString() : dateText.trim();
        MoneyUtils.parseIsoDate(cleanDate, "Fecha");
        OrderDetail first = cleanDetails.get(0);
        String summaryName = cleanDetails.size() == 1 ? first.getItemName() : buildSummaryLabel(cleanDetails);
        double effectiveUnit = cleanDetails.size() == 1 ? first.getUnitPrice() : total;
        int effectiveQty = cleanDetails.size() == 1 ? first.getQuantity() : totalQty;
        return new WorkOrder(id, customer, summaryName, effectiveQty, effectiveUnit, total, balance, statusCode, cleanDate, cleanDetails, null);
    }

    private void applyUpdateWithPaymentSync(WorkOrder existing, WorkOrder updated) {
        if (existing != null) {
            if (updated.getTotal() < existing.getPaidAmount() - 0.009) {
                throw new IllegalArgumentException(
                        "El nuevo total ($" + String.format("%.2f", updated.getTotal())
                        + ") no puede ser menor al monto ya abonado ($" + String.format("%.2f", existing.getPaidAmount()) + ").");
            }
            updated.setPayments(existing.getPayments());
        }
        double additionalPayment = existing == null ? 0.0 : MoneyUtils.subtract(existing.getBalance(), updated.getBalance());
        if (additionalPayment > 0.009) {
            String payId = nextPaymentId(updated);
            String today = LocalDate.now().toString();
            updated.addPayment(new OrderPayment(payId, updated.getOrderId(), additionalPayment, "CASH", today));
            dao.update(updated);
            try {
                movementController.registerOrderPaymentIncome(
                        updated.getOrderId(),
                        payId,
                        additionalPayment,
                        "CASH",
                        "Pago / Cancelación Orden " + updated.getOrderId() + " - " + updated.getCustomerName(),
                        today);
            } catch (RuntimeException ex) {
                dao.update(existing);
                throw ex;
            }
        } else {
            dao.update(updated);
        }
        AuditLogDAO.recordSafe("UPDATE", "ORDERS", "Orden " + updated.getOrderId() + " actualizada (Total: $" + String.format("%.2f", updated.getTotal()) + ", Saldo: $" + String.format("%.2f", updated.getBalance()) + ")");
    }

    public void update(String orderId, String customerName, String itemName, String qtyText, String unitPriceText, String balanceText, String statusLabel, String dateText) {
        update(orderId, customerName, itemName, qtyText, unitPriceText, balanceText, statusLabel, dateText, false);
    }

    public void update(
            String orderId,
            String customerName,
            String itemName,
            String qtyText,
            String unitPriceText,
            String balanceText,
            String statusLabel,
            String dateText,
            boolean allowCreditDelivery) {
        String id = Validation.requireText(orderId, "ID de orden");
        WorkOrder existing = dao.findById(id);
        WorkOrder updated = buildOrder(id, customerName, itemName, qtyText, unitPriceText, balanceText, statusLabel, dateText, allowCreditDelivery);
        if (existing != null && existing.getDetails().size() > 1 && updated.getItemName().equals(existing.getItemName())) {
            updated.setDetails(existing.getDetails());
        }
        applyUpdateWithPaymentSync(existing, updated);
    }

    public WorkOrder updateStatus(String orderId, String statusLabel, boolean allowCreditDelivery) {
        String id = Validation.requireText(orderId, "ID de orden");
        WorkOrder existing = dao.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("No se encontró la orden " + id + ".");
        }
        String cleanStatusLabel = Validation.requireText(statusLabel, "Estado");
        if (!DisplayLabels.isValidOrderStatus(cleanStatusLabel)) {
            throw new IllegalArgumentException("Estado de orden no reconocido: " + cleanStatusLabel + ".");
        }
        String statusCode = DisplayLabels.orderStatusToCode(cleanStatusLabel);
        if (!allowCreditDelivery && "DELIVERED".equalsIgnoreCase(statusCode) && existing.getBalance() > 0.009) {
            throw new IllegalArgumentException("No se puede marcar como ENTREGADO una orden con saldo pendiente ($" + String.format("%.2f", existing.getBalance()) + ").");
        }
        WorkOrder updated = existing.copy();
        updated.setStatus(statusCode);
        dao.update(updated);
        AuditLogDAO.recordSafe("UPDATE_STATUS", "ORDERS", "Orden " + id + " cambió a estado " + statusCode);
        return updated;
    }

    public OrderPayment registerPayment(String orderId, String amountText, String methodLabel, String dateText) {
        String id = Validation.requireText(orderId, "ID de orden");
        WorkOrder existing = dao.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("No se encontró la orden " + id + ".");
        }
        if (existing.getBalance() <= 0.009) {
            throw new IllegalArgumentException("La orden " + id + " ya está pagada en su totalidad.");
        }
        double amount = MoneyUtils.round(Validation.requirePositiveDouble(amountText, "Monto del abono"));
        if (amount > existing.getBalance()) {
            throw new IllegalArgumentException("El abono ($" + String.format("%.2f", amount) + ") supera el saldo pendiente ($" + String.format("%.2f", existing.getBalance()) + ").");
        }
        String methodCode = DisplayLabels.paymentMethodToCode(Validation.requireText(methodLabel, "Método de pago"));
        String cleanDate = (dateText == null || dateText.isBlank()) ? LocalDate.now().toString() : dateText.trim();
        MoneyUtils.parseIsoDate(cleanDate, "Fecha");

        WorkOrder snapshot = existing.copy();
        WorkOrder updated = existing.copy();
        String paymentId = nextPaymentId(updated);
        OrderPayment payment = new OrderPayment(paymentId, updated.getOrderId(), amount, methodCode, cleanDate);
        updated.setBalance(MoneyUtils.subtract(updated.getBalance(), amount));
        updated.addPayment(payment);

        dao.update(updated);
        try {
            movementController.registerOrderPaymentIncome(
                    updated.getOrderId(),
                    paymentId,
                    amount,
                    methodCode,
                    "Abono Orden " + updated.getOrderId() + " - " + updated.getCustomerName(),
                    cleanDate);
        } catch (RuntimeException ex) {
            dao.update(snapshot);
            throw ex;
        }
        AuditLogDAO.recordSafe("PAYMENT", "ORDERS", "Abono " + paymentId + " de $" + String.format("%.2f", amount) + " en orden " + id);
        return payment;
    }

    public boolean delete(String orderId) {
        String id = Validation.requireText(orderId, "ID de orden");
        WorkOrder existing = dao.findById(id);
        if (existing != null && "DELIVERED".equalsIgnoreCase(existing.getStatus())) {
            throw new IllegalArgumentException("No se puede eliminar una orden ya entregada.");
        }
        boolean deleted = dao.delete(id);
        if (deleted) {
            movementController.deleteByOrderId(id);
            AuditLogDAO.recordSafe("DELETE", "ORDERS", "Orden " + id + " eliminada");
        }
        return deleted;
    }

    public WorkOrder findById(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return null;
        }
        return dao.findById(orderId.trim());
    }

    public List<WorkOrder> findAll() {
        return dao.findAll();
    }

    public List<WorkOrder> findPendingDebtOrders() {
        List<WorkOrder> result = new ArrayList<>();
        for (WorkOrder order : findAll()) {
            if (order.getBalance() > 0.009) {
                result.add(order);
            }
        }
        return result;
    }

    public Map<String, Integer> countByStatus() {
        return countByStatus(findAll());
    }

    public Map<String, Integer> countByStatus(List<WorkOrder> orders) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("WAITING", 0);
        counts.put("APPROVED", 0);
        counts.put("IN_PROGRESS", 0);
        counts.put("COMPLETED", 0);
        counts.put("DELIVERED", 0);
        for (WorkOrder order : orders) {
            String normalized = normalizeStatusCode(order.getStatus());
            counts.put(normalized, counts.getOrDefault(normalized, 0) + 1);
        }
        return counts;
    }

    public List<WorkOrder> findByStatus(String statusLabelOrCode) {
        if (statusLabelOrCode == null || statusLabelOrCode.isBlank() || statusLabelOrCode.trim().equalsIgnoreCase("TODOS")) {
            return findAll();
        }
        String target = normalizeStatusCode(DisplayLabels.orderStatusToCode(statusLabelOrCode));
        List<WorkOrder> result = new ArrayList<>();
        for (WorkOrder order : findAll()) {
            if (normalizeStatusCode(order.getStatus()).equals(target)) {
                result.add(order);
            }
        }
        return result;
    }

    public List<WorkOrder> findByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Seleccione las fechas de inicio y fin del rango.");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }
        List<WorkOrder> result = new ArrayList<>();
        for (WorkOrder order : findAll()) {
            LocalDate date = MoneyUtils.tryParseIsoDate(order.getDate());
            if (date != null && !date.isBefore(startDate) && !date.isAfter(endDate)) {
                result.add(order);
            }
        }
        return result;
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
                    || order.getItemsSummary().toLowerCase().contains(lower)
                    || spanishStatus.contains(lower)) {
                result.add(order);
            }
        }
        return result;
    }

    public double getTotalBilled() {
        return getTotalBilled(findAll());
    }

    public double getTotalBilled(List<WorkOrder> list) {
        double sum = 0.0;
        for (WorkOrder order : list) {
            sum = MoneyUtils.add(sum, order.getTotal());
        }
        return sum;
    }

    public double getTotalPendingBalance() {
        return getTotalPendingBalance(findAll());
    }

    public double getTotalPendingBalance(List<WorkOrder> list) {
        double sum = 0.0;
        for (WorkOrder order : list) {
            sum = MoneyUtils.add(sum, order.getBalance());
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

    private void persistNewOrderWithInitialAdvance(WorkOrder order, String methodCode) {
        double paidAdvance = MoneyUtils.subtract(order.getTotal(), order.getBalance());
        if (paidAdvance > 0.009) {
            String payId = "PAY-" + order.getOrderId() + "-01";
            order.addPayment(new OrderPayment(payId, order.getOrderId(), paidAdvance, methodCode, order.getDate()));
            dao.create(order);
            try {
                movementController.registerOrderPaymentIncome(
                        order.getOrderId(),
                        payId,
                        paidAdvance,
                        methodCode,
                        "Abono inicial Orden " + order.getOrderId() + " - " + order.getCustomerName(),
                        order.getDate());
            } catch (RuntimeException ex) {
                dao.delete(order.getOrderId());
                throw ex;
            }
        } else {
            dao.create(order);
        }
        AuditLogDAO.recordSafe("CREATE", "ORDERS", "Orden " + order.getOrderId() + " creada para " + order.getCustomerName());
    }

    private String nextPaymentId(WorkOrder order) {
        int max = 0;
        for (OrderPayment payment : order.getPayments()) {
            if (payment == null || payment.getPaymentId() == null) {
                continue;
            }
            String pid = payment.getPaymentId().trim();
            int dash = pid.lastIndexOf('-');
            if (dash >= 0 && dash + 1 < pid.length()) {
                try {
                    int n = Integer.parseInt(pid.substring(dash + 1));
                    if (n > max) {
                        max = n;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore legacy or custom non-numeric suffixes when computing the next sequence.
                }
            }
        }
        int next = Math.max(max, order.getPayments().size()) + 1;
        return "PAY-" + order.getOrderId() + "-" + String.format("%02d", next);
    }

    private String buildSummaryLabel(List<OrderDetail> details) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < details.size(); i++) {
            OrderDetail d = details.get(i);
            if (i > 0) {
                sb.append(" + ");
            }
            sb.append(d.getItemName()).append(" (x").append(d.getQuantity()).append(")");
        }
        return sb.toString();
    }

    private String normalizeStatusCode(String code) {
        if (code == null) {
            return "WAITING";
        }
        return switch (code.trim().toUpperCase()) {
            case "APPROVED" -> "APPROVED";
            case "IN_PROGRESS" -> "IN_PROGRESS";
            case "READY", "COMPLETED" -> "COMPLETED";
            case "DELIVERED" -> "DELIVERED";
            default -> "WAITING";
        };
    }

    private WorkOrder buildOrder(
            String orderId,
            String customerName,
            String itemName,
            String qtyText,
            String unitPriceText,
            String balanceText,
            String statusLabel,
            String dateText,
            boolean allowCreditDelivery) {
        String id = Validation.requireText(orderId, "ID de orden");
        String customer = Validation.requireText(customerName, "Cliente");
        String item = Validation.requireText(itemName, "Producto / Servicio");
        int quantity = Validation.requirePositiveInt(qtyText, "Cantidad");
        double unitPrice = MoneyUtils.round(Validation.requirePositiveDouble(unitPriceText, "Precio unitario"));
        double total = MoneyUtils.multiply(quantity, unitPrice);
        double balance = (balanceText == null || balanceText.isBlank())
                ? total
                : MoneyUtils.round(Validation.requireNonNegativeDouble(balanceText, "Saldo pendiente"));
        if (balance > total) {
            throw new IllegalArgumentException("El saldo pendiente ($" + String.format("%.2f", balance) + ") no puede ser mayor al total ($" + String.format("%.2f", total) + ").");
        }
        String statusCode = DisplayLabels.orderStatusToCode(Validation.requireText(statusLabel, "Estado"));
        if (!allowCreditDelivery && "DELIVERED".equalsIgnoreCase(statusCode) && balance > 0.009) {
            throw new IllegalArgumentException("No se puede marcar como ENTREGADO una orden con saldo pendiente ($" + String.format("%.2f", balance) + ").");
        }
        String cleanDate = (dateText == null || dateText.isBlank()) ? LocalDate.now().toString() : dateText.trim();
        MoneyUtils.parseIsoDate(cleanDate, "Fecha");
        return new WorkOrder(id, customer, item, quantity, unitPrice, total, balance, statusCode, cleanDate);
    }
}
