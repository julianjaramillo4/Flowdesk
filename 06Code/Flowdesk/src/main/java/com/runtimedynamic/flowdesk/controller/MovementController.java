package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.dao.AuditLogDAO;
import com.runtimedynamic.flowdesk.dao.IGenericDAO;
import com.runtimedynamic.flowdesk.dao.MovementDAO;
import com.runtimedynamic.flowdesk.model.CashMovement;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import com.runtimedynamic.flowdesk.utils.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MovementController {

    private final IGenericDAO<CashMovement> dao;

    public MovementController() {
        this(new MovementDAO());
    }

    public MovementController(IGenericDAO<CashMovement> dao) {
        this.dao = dao;
    }

    public void create(String movementId, String typeLabel, String amountText, String methodLabel, String reason, String dateText) {
        CashMovement movement = buildMovement(movementId, typeLabel, amountText, methodLabel, reason, dateText);
        if ("EXPENSE".equalsIgnoreCase(movement.getType()) && movement.getAmount() > getCashBalance()) {
            throw new IllegalArgumentException("Saldo insuficiente en caja para registrar este egreso (Disponible: $" + String.format("%.2f", getCashBalance()) + ").");
        }
        dao.create(movement);
        AuditLogDAO.recordSafe("CREATE", "CASH", "Movimiento " + movement.getMovementId() + " (" + movement.getType() + ") por $" + String.format("%.2f", movement.getAmount()));
    }

    public void update(String movementId, String typeLabel, String amountText, String methodLabel, String reason, String dateText) {
        CashMovement updated = buildMovement(movementId, typeLabel, amountText, methodLabel, reason, dateText);
        CashMovement existing = dao.findById(updated.getMovementId());
        if (existing != null) {
            updated.setReferenceOrderId(existing.getReferenceOrderId());
            updated.setReferencePaymentId(existing.getReferencePaymentId());
            if ("EXPENSE".equalsIgnoreCase(updated.getType())) {
                double availableWithoutExisting = getCashBalance();
                if ("EXPENSE".equalsIgnoreCase(existing.getType())) {
                    availableWithoutExisting = MoneyUtils.add(availableWithoutExisting, existing.getAmount());
                } else {
                    availableWithoutExisting = MoneyUtils.subtract(availableWithoutExisting, existing.getAmount());
                }
                if (updated.getAmount() > availableWithoutExisting) {
                    throw new IllegalArgumentException("Saldo insuficiente en caja para actualizar este egreso (Disponible: $" + String.format("%.2f", availableWithoutExisting) + ").");
                }
            }
        }
        dao.update(updated);
        AuditLogDAO.recordSafe("UPDATE", "CASH", "Movimiento " + updated.getMovementId() + " actualizado (" + updated.getType() + ", $" + String.format("%.2f", updated.getAmount()) + ")");
    }

    public void registerAutomaticIncome(double amount, String methodCode, String reason, String date) {
        if (amount <= 0) {
            return;
        }
        dao.create(new CashMovement(nextId(), "INCOME", MoneyUtils.round(amount), methodCode, reason, date));
    }

    public CashMovement registerOrderPaymentIncome(
            String orderId,
            String paymentId,
            double amount,
            String methodCode,
            String reason,
            String date) {
        if (amount <= 0) {
            throw new IllegalArgumentException("El monto del pago debe ser mayor a cero.");
        }
        if (paymentId != null && !paymentId.isBlank() && existsByPaymentId(paymentId)) {
            throw new IllegalArgumentException("Ese pago ya generó un ingreso en caja.");
        }
        CashMovement movement = new CashMovement(
                nextId(),
                "INCOME",
                MoneyUtils.round(amount),
                methodCode,
                reason,
                date,
                orderId,
                paymentId);
        dao.create(movement);
        AuditLogDAO.recordSafe("CREATE", "CASH", "Movimiento " + movement.getMovementId() + " (" + movement.getType() + ") por $" + String.format("%.2f", movement.getAmount()));
        return movement;
    }

    public boolean existsByPaymentId(String paymentId) {
        if (paymentId == null || paymentId.isBlank()) {
            return false;
        }
        for (CashMovement m : findAll()) {
            if (paymentId.equalsIgnoreCase(m.getReferencePaymentId())) {
                return true;
            }
        }
        return false;
    }

    public boolean delete(String movementId) {
        String id = Validation.requireText(movementId, "ID");
        boolean deleted = dao.delete(id);
        if (deleted) {
            AuditLogDAO.recordSafe("DELETE", "CASH", "Movimiento " + id + " eliminado");
        }
        return deleted;
    }

    public int deleteByOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return 0;
        }
        String target = orderId.trim();
        int removed = 0;
        for (CashMovement m : findAll()) {
            if (target.equalsIgnoreCase(m.getReferenceOrderId())) {
                if (dao.delete(m.getMovementId())) {
                    removed++;
                }
            }
        }
        if (removed > 0) {
            AuditLogDAO.recordSafe("DELETE", "CASH", "Se eliminaron " + removed + " movimiento(s) de caja asociados a la orden " + target);
        }
        return removed;
    }

    public List<CashMovement> findAll() {
        return dao.findAll();
    }

    public CashMovement findById(String movementId) {
        if (movementId == null || movementId.isBlank()) {
            return null;
        }
        return dao.findById(movementId.trim());
    }

    public List<CashMovement> findByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Seleccione las fechas de inicio y fin del rango.");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }
        List<CashMovement> filtered = new ArrayList<>();
        for (CashMovement movement : findAll()) {
            LocalDate date = MoneyUtils.tryParseIsoDate(movement.getDate());
            if (date != null && !date.isBefore(startDate) && !date.isAfter(endDate)) {
                filtered.add(movement);
            }
        }
        return filtered;
    }

    public List<CashMovement> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String lower = query.trim().toLowerCase();
        List<CashMovement> result = new ArrayList<>();
        for (CashMovement movement : findAll()) {
            String spanishType = DisplayLabels.movementTypeToSpanish(movement.getType()).toLowerCase();
            String spanishMethod = DisplayLabels.paymentMethodToSpanish(movement.getPaymentMethod()).toLowerCase();
            if (movement.getMovementId().toLowerCase().contains(lower)
                    || movement.getReason().toLowerCase().contains(lower)
                    || movement.getReferenceOrderId().toLowerCase().contains(lower)
                    || spanishType.contains(lower)
                    || spanishMethod.contains(lower)) {
                result.add(movement);
            }
        }
        return result;
    }

    public double getTotalIncome() {
        return getTotalIncome(findAll());
    }

    public double getTotalIncome(List<CashMovement> list) {
        double sum = 0.0;
        for (CashMovement m : list) {
            if ("INCOME".equalsIgnoreCase(m.getType())) {
                sum = MoneyUtils.add(sum, m.getAmount());
            }
        }
        return sum;
    }

    public double getTotalExpense() {
        return getTotalExpense(findAll());
    }

    public double getTotalExpense(List<CashMovement> list) {
        double sum = 0.0;
        for (CashMovement m : list) {
            if ("EXPENSE".equalsIgnoreCase(m.getType())) {
                sum = MoneyUtils.add(sum, m.getAmount());
            }
        }
        return sum;
    }

    public double getCashBalance() {
        return getBalance(findAll());
    }

    public double getBalance(List<CashMovement> list) {
        return MoneyUtils.subtract(getTotalIncome(list), getTotalExpense(list));
    }

    public String nextId() {
        int max = 0;
        for (CashMovement movement : findAll()) {
            String digits = movement.getMovementId().replaceAll("\\D+", "");
            if (!digits.isEmpty() && digits.length() <= 6) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }
        return "CM-" + String.format("%03d", max + 1);
    }

    private CashMovement buildMovement(String movementId, String typeLabel, String amountText, String methodLabel, String reason, String dateText) {
        String id = Validation.requireText(movementId, "ID de movimiento");
        String typeCode = DisplayLabels.movementTypeToCode(Validation.requireText(typeLabel, "Tipo"));
        double amount = MoneyUtils.round(Validation.requirePositiveDouble(amountText, "Monto"));
        String methodCode = DisplayLabels.paymentMethodToCode(Validation.requireText(methodLabel, "Método de pago"));
        String cleanReason = Validation.requireText(reason, "Concepto");
        String cleanDate = (dateText == null || dateText.isBlank()) ? LocalDate.now().toString() : dateText.trim();
        MoneyUtils.parseIsoDate(cleanDate, "Fecha");
        return new CashMovement(id, typeCode, amount, methodCode, cleanReason, cleanDate);
    }
}
