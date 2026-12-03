package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.dao.MovementDAO;
import com.runtimedynamic.flowdesk.model.CashMovement;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MovementController {

    private final MovementDAO dao = new MovementDAO();

    public void create(String movementId, String typeLabel, String amountText, String methodLabel, String reason, String dateText) {
        CashMovement movement = buildMovement(movementId, typeLabel, amountText, methodLabel, reason, dateText);
        if ("EXPENSE".equalsIgnoreCase(movement.getType()) && movement.getAmount() > getCashBalance()) {
            throw new IllegalArgumentException("Saldo insuficiente en caja para registrar este egreso (Disponible: $" + String.format("%.2f", getCashBalance()) + ").");
        }
        dao.create(movement);
    }

    public void update(String movementId, String typeLabel, String amountText, String methodLabel, String reason, String dateText) {
        dao.update(buildMovement(movementId, typeLabel, amountText, methodLabel, reason, dateText));
    }

    public void registerAutomaticIncome(double amount, String methodCode, String reason, String date) {
        if (amount <= 0) {
            return;
        }
        dao.create(new CashMovement(nextId(), "INCOME", amount, methodCode, reason, date));
    }

    public boolean delete(String movementId) {
        return dao.delete(Validation.requireText(movementId, "ID"));
    }

    public List<CashMovement> findAll() {
        return dao.findAll();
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
                    || spanishType.contains(lower)
                    || movement.getReason().toLowerCase().contains(lower)
                    || spanishMethod.contains(lower)) {
                result.add(movement);
            }
        }
        return result;
    }

    public double getTotalIncome() {
        double sum = 0;
        for (CashMovement movement : findAll()) {
            if ("INCOME".equalsIgnoreCase(movement.getType())) {
                sum += movement.getAmount();
            }
        }
        return sum;
    }

    public double getTotalExpense() {
        double sum = 0;
        for (CashMovement movement : findAll()) {
            if ("EXPENSE".equalsIgnoreCase(movement.getType())) {
                sum += movement.getAmount();
            }
        }
        return sum;
    }

    public double getCashBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    public String nextId() {
        int max = 0;
        for (CashMovement movement : findAll()) {
            String digits = movement.getMovementId().replaceAll("\D+", "");
            if (!digits.isEmpty() && digits.length() <= 6) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }
        return "CM-" + String.format("%03d", max + 1);
    }

    private CashMovement buildMovement(String movementId, String typeLabel, String amountText, String methodLabel, String reason, String dateText) {
        String id = Validation.requireText(movementId, "ID de movimiento");
        String typeCode = DisplayLabels.movementTypeToCode(Validation.requireText(typeLabel, "Tipo"));
        double amount = Validation.requirePositiveDouble(amountText, "Monto");
        String methodCode = DisplayLabels.paymentMethodToCode(Validation.requireText(methodLabel, "Método de pago"));
        String cleanReason = Validation.requireText(reason, "Concepto");
        String cleanDate = (dateText == null || dateText.isBlank()) ? LocalDate.now().toString() : dateText.trim();
        if (!cleanDate.matches("\d{4}-\d{2}-\d{2}")) {
            throw new IllegalArgumentException("La fecha debe tener formato AAAA-MM-DD (Ej: 2026-12-02) o elíjala en el Calendario.");
        }
        return new CashMovement(id, typeCode, amount, methodCode, cleanReason, cleanDate);
    }
}
