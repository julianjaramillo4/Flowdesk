package com.runtimedynamic.printflow.utils;

public class Validation {

    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Complete el campo: " + fieldName + ".");
        }
        return value.trim();
    }

    public static double requirePositiveDouble(String rawValue, String fieldName) {
        try {
            double number = Double.parseDouble(rawValue.trim().replace(",", "."));
            if (number <= 0) {
                throw new IllegalArgumentException(fieldName + " debe ser mayor a cero.");
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " debe ser un número válido.");
        }
    }

    public static double requireNonNegativeDouble(String rawValue, String fieldName) {
        try {
            double number = Double.parseDouble(rawValue.trim().replace(",", "."));
            if (number < 0) {
                throw new IllegalArgumentException(fieldName + " no puede ser negativo.");
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " debe ser un número válido.");
        }
    }

    public static int requirePositiveInt(String rawValue, String fieldName) {
        try {
            int number = Integer.parseInt(rawValue.trim());
            if (number <= 0) {
                throw new IllegalArgumentException(fieldName + " debe ser mayor a cero.");
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " debe ser un número entero.");
        }
    }
}
