package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.model.CashMovement;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Calcula los totales financieros (Facturado, Por cobrar, Ingresos, Egresos y Balance)
 * filtrados según el período seleccionado.
 */
public class ReportController {

    public record PeriodFinancialSummary(
            String periodLabel,
            LocalDate startDate,
            LocalDate endDate,
            List<WorkOrder> orders,
            List<WorkOrder> pendingOrders,
            List<CashMovement> movements,
            double billed,
            double pendingBalance,
            double collected,
            double income,
            double expense,
            double balance) {

        public boolean isHistorical() {
            return startDate == null || endDate == null;
        }

        public String formatRangeLabel() {
            if (isHistorical()) {
                return "Período: Histórico";
            }
            return periodLabel + " (" + startDate + " a " + endDate + ")";
        }

        public String formatSummaryLine() {
            return String.format(
                    Locale.US,
                    "%s  |  Facturado: $%.2f  |  Por cobrar: $%.2f  |  Ingresos: $%.2f  |  Egresos: $%.2f  |  Balance: $%.2f",
                    formatRangeLabel(),
                    billed,
                    pendingBalance,
                    income,
                    expense,
                    balance);
        }
    }

    private final OrderController orderController;
    private final MovementController movementController;

    public ReportController() {
        this(new OrderController(), new MovementController());
    }

    public ReportController(OrderController orderController, MovementController movementController) {
        this.orderController = orderController;
        this.movementController = movementController;
    }

    public PeriodFinancialSummary calculateForPeriod(String periodLabel) {
        return calculateForPeriod(periodLabel, LocalDate.now());
    }

    public PeriodFinancialSummary calculateForPeriod(String periodLabel, LocalDate referenceDate) {
        if (isAllPeriod(periodLabel)) {
            List<WorkOrder> orders = orderController.findAll();
            List<CashMovement> movements = movementController.findAll();
            return summarize("Histórico", null, null, orders, movements);
        }
        LocalDate[] range = MoneyUtils.resolvePeriodRange(periodLabel, referenceDate);
        return calculateForDateRange(periodLabel, range[0], range[1]);
    }

    public PeriodFinancialSummary calculateForPeriod(
            String periodLabel,
            String startDateText,
            String endDateText,
            LocalDate referenceDate) {
        if (isAllPeriod(periodLabel)) {
            return calculateForPeriod(periodLabel, referenceDate);
        }
        LocalDate[] range = MoneyUtils.resolveReportDateRange(periodLabel, startDateText, endDateText, referenceDate);
        return calculateForDateRange(periodLabel, range[0], range[1]);
    }

    public PeriodFinancialSummary calculateForDateRange(String periodLabel, LocalDate startDate, LocalDate endDate) {
        List<WorkOrder> orders = orderController.findByDateRange(startDate, endDate);
        List<CashMovement> movements = movementController.findByDateRange(startDate, endDate);
        String cleanLabel = (periodLabel == null || periodLabel.isBlank()) ? "Rango de fechas" : periodLabel.trim();
        return summarize(cleanLabel, startDate, endDate, orders, movements);
    }

    public PeriodFinancialSummary summarize(
            String periodLabel,
            LocalDate startDate,
            LocalDate endDate,
            List<WorkOrder> orders,
            List<CashMovement> movements) {
        List<WorkOrder> safeOrders = orders == null ? List.of() : List.copyOf(orders);
        List<CashMovement> safeMovements = movements == null ? List.of() : List.copyOf(movements);

        List<WorkOrder> pendingOrders = new ArrayList<>();
        for (WorkOrder order : safeOrders) {
            if (order.getBalance() > 0.009) {
                pendingOrders.add(order);
            }
        }

        double billed = MoneyUtils.round(orderController.getTotalBilled(safeOrders));
        double pendingBalance = MoneyUtils.round(orderController.getTotalPendingBalance(safeOrders));
        double collected = Math.max(0.0, MoneyUtils.subtract(billed, pendingBalance));
        double income = MoneyUtils.round(movementController.getTotalIncome(safeMovements));
        double expense = MoneyUtils.round(movementController.getTotalExpense(safeMovements));
        double balance = MoneyUtils.subtract(income, expense);

        return new PeriodFinancialSummary(
                periodLabel,
                startDate,
                endDate,
                safeOrders,
                List.copyOf(pendingOrders),
                safeMovements,
                billed,
                pendingBalance,
                collected,
                income,
                expense,
                balance);
    }

    private boolean isAllPeriod(String periodLabel) {
        if (periodLabel == null || periodLabel.isBlank()) {
            return true;
        }
        String normalized = periodLabel.trim().toUpperCase(Locale.ROOT);
        return normalized.equals("TODOS") || normalized.equals("HISTÓRICO") || normalized.equals("HISTORICO") || normalized.equals("ALL");
    }
}
