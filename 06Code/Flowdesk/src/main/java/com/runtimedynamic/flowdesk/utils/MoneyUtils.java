package com.runtimedynamic.flowdesk.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;

public class MoneyUtils {

    private MoneyUtils() {
    }

    public static BigDecimal toDecimal(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    public static double round(double value) {
        return toDecimal(value).doubleValue();
    }

    public static double multiply(int quantity, double unitPrice) {
        return BigDecimal.valueOf(quantity)
                .multiply(BigDecimal.valueOf(unitPrice))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public static double add(double a, double b) {
        return toDecimal(a).add(toDecimal(b)).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static double subtract(double a, double b) {
        return toDecimal(a).subtract(toDecimal(b)).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static double applyDiscount(double basePrice, int discountPercent) {
        BigDecimal factor = BigDecimal.valueOf(100 - discountPercent)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        return BigDecimal.valueOf(basePrice)
                .multiply(factor)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public static LocalDate parseIsoDate(String dateText, String fieldName) {
        if (dateText == null || dateText.isBlank()) {
            throw new IllegalArgumentException("Complete el campo: " + fieldName + ".");
        }
        String trimmed = dateText.trim();
        if (!trimmed.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException(fieldName + " debe tener formato AAAA-MM-DD (Ej: 2026-12-03).");
        }
        try {
            return LocalDate.parse(trimmed);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(fieldName + " no corresponde a una fecha válida.");
        }
    }

    public static LocalDate tryParseIsoDate(String dateText) {
        if (dateText == null || !dateText.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        try {
            return LocalDate.parse(dateText.trim());
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    public static LocalDate[] resolvePeriodRange(String periodLabel, LocalDate referenceDate) {
        LocalDate ref = referenceDate == null ? LocalDate.now() : referenceDate;
        if (periodLabel == null) {
            return new LocalDate[]{ref, ref};
        }
        String normalized = periodLabel.trim().toUpperCase();
        if (normalized.contains("SEMANAL") || normalized.equals("WEEKLY")) {
            LocalDate start = ref.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate end = start.plusDays(6);
            return new LocalDate[]{start, end};
        }
        if (normalized.contains("MENSUAL") || normalized.equals("MONTHLY")) {
            LocalDate start = ref.withDayOfMonth(1);
            LocalDate end = ref.withDayOfMonth(ref.lengthOfMonth());
            return new LocalDate[]{start, end};
        }
        if (normalized.contains("ANUAL") || normalized.equals("YEARLY")) {
            LocalDate start = ref.withDayOfYear(1);
            LocalDate end = ref.withDayOfYear(ref.lengthOfYear());
            return new LocalDate[]{start, end};
        }
        return new LocalDate[]{ref, ref};
    }

    public static LocalDate[] resolveReportDateRange(
            String periodLabel,
            String startDateText,
            String endDateText,
            LocalDate referenceDate) {
        String normalized = periodLabel == null ? "" : periodLabel.trim().toUpperCase();
        if (normalized.contains("RANGO") || normalized.contains("PERSONALIZADO") || normalized.contains("CUSTOM")) {
            LocalDate start = parseIsoDate(startDateText, "Fecha desde");
            LocalDate end = parseIsoDate(endDateText, "Fecha hasta");
            if (start.isAfter(end)) {
                throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin.");
            }
            return new LocalDate[]{start, end};
        }
        return resolvePeriodRange(periodLabel, referenceDate);
    }
}
