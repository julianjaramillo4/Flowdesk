package com.runtimedynamic.flowdesk.utils;

public class DisplayLabels {

    public static String movementTypeToSpanish(String code) {
        if (code == null) {
            return "Ingreso";
        }
        return switch (code.trim().toUpperCase()) {
            case "EXPENSE", "EGRESO" -> "Egreso";
            default -> "Ingreso";
        };
    }

    public static String movementTypeToCode(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Seleccione un tipo de movimiento válido (Ingreso o Egreso).");
        }
        return switch (label.trim().toUpperCase()) {
            case "INGRESO", "INCOME" -> "INCOME";
            case "EGRESO", "EXPENSE" -> "EXPENSE";
            default -> throw new IllegalArgumentException("Tipo de movimiento no válido: " + label.trim() + ". Use Ingreso o Egreso.");
        };
    }

    public static String paymentMethodToSpanish(String code) {
        if (code == null) {
            return "Efectivo";
        }
        return switch (code.trim().toUpperCase()) {
            case "TRANSFER", "TRANSFERENCIA" -> "Transferencia";
            case "CARD", "TARJETA" -> "Tarjeta";
            case "DEPOSIT", "DEPOSITO", "DEPÓSITO" -> "Depósito";
            default -> "Efectivo";
        };
    }

    public static String paymentMethodToCode(String label) {
        if (label == null) {
            return "CASH";
        }
        return switch (label.trim().toUpperCase()) {
            case "TRANSFERENCIA", "TRANSFER" -> "TRANSFER";
            case "TARJETA", "CARD" -> "CARD";
            case "DEPÓSITO", "DEPOSITO", "DEPOSIT" -> "DEPOSIT";
            default -> "CASH";
        };
    }

    public static String orderStatusToSpanish(String code) {
        if (code == null) {
            return "Pendiente";
        }
        return switch (code.trim().toUpperCase()) {
            case "PENDING", "WAITING", "PENDIENTE", "EN ESPERA" -> "Pendiente";
            case "APPROVED", "APROBADO" -> "Aprobado";
            case "IN_PROGRESS", "EN PROCESO" -> "En proceso";
            case "READY", "LISTO", "COMPLETED", "COMPLETADO", "FINALIZADO" -> "Finalizado";
            case "DELIVERED", "ENTREGADO" -> "Entregado";
            default -> "Pendiente";
        };
    }

    public static boolean isValidOrderStatus(String label) {
        if (label == null || label.isBlank()) {
            return false;
        }
        return switch (label.trim().toUpperCase()) {
            case "PENDIENTE", "EN ESPERA", "PENDING", "WAITING",
                 "APROBADO", "APPROVED",
                 "EN PROCESO", "IN_PROGRESS",
                 "LISTO", "READY", "COMPLETADO", "COMPLETED", "FINALIZADO",
                 "ENTREGADO", "DELIVERED" -> true;
            default -> false;
        };
    }

    public static String orderStatusToCode(String label) {
        if (label == null) {
            return "WAITING";
        }
        return switch (label.trim().toUpperCase()) {
            case "PENDIENTE", "EN ESPERA", "PENDING", "WAITING" -> "WAITING";
            case "APROBADO", "APPROVED" -> "APPROVED";
            case "EN PROCESO", "IN_PROGRESS" -> "IN_PROGRESS";
            case "LISTO", "READY", "COMPLETADO", "COMPLETED", "FINALIZADO" -> "COMPLETED";
            case "ENTREGADO", "DELIVERED" -> "DELIVERED";
            default -> "WAITING";
        };
    }

    public static String itemTypeToSpanish(String code) {
        if (code == null) {
            return "Producto";
        }
        return switch (code.trim().toUpperCase()) {
            case "SERVICE", "SERVICIO" -> "Servicio";
            case "CUSTOM", "PERSONALIZADO" -> "Personalizado";
            default -> "Producto";
        };
    }

    public static String itemTypeToCode(String label) {
        if (label == null) {
            return "PRODUCT";
        }
        return switch (label.trim().toUpperCase()) {
            case "SERVICIO", "SERVICE" -> "SERVICE";
            case "PERSONALIZADO", "CUSTOM" -> "CUSTOM";
            default -> "PRODUCT";
        };
    }
}
