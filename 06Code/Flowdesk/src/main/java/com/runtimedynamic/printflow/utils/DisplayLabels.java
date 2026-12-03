package com.runtimedynamic.printflow.utils;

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
        if (label == null) {
            return "INCOME";
        }
        return switch (label.trim().toUpperCase()) {
            case "EGRESO", "EXPENSE" -> "EXPENSE";
            default -> "INCOME";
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
            case "WAITING", "EN ESPERA" -> "En espera";
            case "IN_PROGRESS", "EN PROCESO" -> "En proceso";
            case "READY", "LISTO" -> "Listo";
            case "COMPLETED", "COMPLETADO" -> "Completado";
            case "DELIVERED", "ENTREGADO" -> "Entregado";
            default -> "Pendiente";
        };
    }

    public static String orderStatusToCode(String label) {
        if (label == null) {
            return "PENDING";
        }
        return switch (label.trim().toUpperCase()) {
            case "EN ESPERA", "WAITING" -> "WAITING";
            case "EN PROCESO", "IN_PROGRESS" -> "IN_PROGRESS";
            case "LISTO", "READY" -> "READY";
            case "COMPLETADO", "COMPLETED" -> "COMPLETED";
            case "ENTREGADO", "DELIVERED" -> "DELIVERED";
            default -> "PENDING";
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
