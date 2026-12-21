package com.runtimedynamic.flowdesk.utils;

public class Validation {

    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Complete el campo obligatorio: " + fieldName + ".");
        }
        return value.trim();
    }

    public static double requirePositiveDouble(String rawValue, String fieldName) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese un valor numérico en " + fieldName + " (Ejemplo: 15.50).");
        }
        try {
            double number = Double.parseDouble(rawValue.trim().replace(",", "."));
            if (!Double.isFinite(number)) {
                throw new IllegalArgumentException(fieldName + " debe ser un número válido y finito (Ejemplo: 15.50).");
            }
            if (number <= 0) {
                throw new IllegalArgumentException(fieldName + " debe ser mayor a cero (Ejemplo: 10.00).");
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " debe ser un número válido usando punto decimal (Ejemplo: 15.50).");
        }
    }

    public static double requireNonNegativeDouble(String rawValue, String fieldName) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese un valor numérico en " + fieldName + " (Ejemplo: 0.00 o 12.50).");
        }
        try {
            double number = Double.parseDouble(rawValue.trim().replace(",", "."));
            if (!Double.isFinite(number)) {
                throw new IllegalArgumentException(fieldName + " debe ser un número válido y finito (Ejemplo: 0.00 o 12.50).");
            }
            if (number < 0) {
                throw new IllegalArgumentException(fieldName + " no puede ser negativo (ingrese 0 o un monto mayor).");
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " debe ser un número válido (Ejemplo: 0.00 o 25.00).");
        }
    }

    public static int requirePositiveInt(String rawValue, String fieldName) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese un número entero en " + fieldName + " (Ejemplo: 1, 10, 100).");
        }
        try {
            int number = Integer.parseInt(rawValue.trim());
            if (number <= 0) {
                throw new IllegalArgumentException(fieldName + " debe ser un entero mayor a cero (Ejemplo: 1, 50, 100).");
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " debe ser un número entero sin decimales (Ejemplo: 1, 10, 100).");
        }
    }
}
