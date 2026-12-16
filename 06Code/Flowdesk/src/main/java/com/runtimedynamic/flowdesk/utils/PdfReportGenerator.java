package com.runtimedynamic.flowdesk.utils;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.model.CashMovement;
import com.runtimedynamic.flowdesk.model.Customer;
import com.runtimedynamic.flowdesk.model.OrderDetail;
import com.runtimedynamic.flowdesk.model.OrderPayment;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.view.FrmAlertDialog;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JLabel;
import javax.swing.JTable;

public final class PdfReportGenerator {

    private static final String ISSUER_NAME = "LANCHIMBA DE LA CRUZ CARLOS DANIEL";
    private static final String COMMERCIAL_NAME = "IMPRENTA TUMBACO";
    private static final String ISSUER_RUC = "1713625034001";
    private static final String ISSUER_ADDRESS = "Barrio: LA PROVIDENCIA Calle: AV OSWALDO GUAYASAMIN KM 16 Numero: E7-490 Interseccion: ROSA ZÁRATE";
    private static final String ACCOUNTING_REQUIRED = "NO";

    private static final Color BORDER_COLOR = new Color(55, 65, 81);
    private static final Color HEADER_BG = new Color(235, 242, 248);
    private static final Color ALT_ROW_BG = new Color(249, 251, 253);
    private static final Color NAVY = new Color(11, 74, 111);
    private static final Color CYAN = new Color(27, 163, 220);
    private static final Color MAGENTA = new Color(200, 30, 120);
    private static final Color YELLOW = new Color(242, 214, 61);
    private static final Color INK_BLACK = new Color(35, 31, 32);

    private static final Font FONT_TITLE = new Font(Font.HELVETICA, 12, Font.BOLD, INK_BLACK);
    private static final Font FONT_RUC = new Font(Font.HELVETICA, 11, Font.BOLD, INK_BLACK);
    private static final Font FONT_SUBTITLE = new Font(Font.HELVETICA, 9.5f, Font.BOLD, NAVY);
    private static final Font FONT_LABEL = new Font(Font.HELVETICA, 8, Font.BOLD, INK_BLACK);
    private static final Font FONT_BODY = new Font(Font.HELVETICA, 8, Font.NORMAL, INK_BLACK);
    private static final Font FONT_SMALL = new Font(Font.HELVETICA, 7, Font.NORMAL, new Color(75, 85, 99));
    private static final Font FONT_TABLE_HEADER = new Font(Font.HELVETICA, 7.5f, Font.BOLD, INK_BLACK);
    private static final Font FONT_TABLE_CELL = new Font(Font.HELVETICA, 7.5f, Font.NORMAL, INK_BLACK);
    private static final Font FONT_TOTAL_BOLD = new Font(Font.HELVETICA, 8.5f, Font.BOLD, NAVY);

    private static final DateTimeFormatter TS_DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter KEY_DATE = DateTimeFormatter.ofPattern("ddMMyyyy");

    @FunctionalInterface
    public interface PdfExportTask {
        void generate(Path outputPath) throws IOException;
    }

    private PdfReportGenerator() {
    }

    public static String currentUserDisplay() {
        User current = AuthController.getCurrentUser();
        if (current == null) {
            return "Sistema FlowDesk";
        }
        return AuthController.toRoleLabel(current.getRole()) + " · " + current.getUsername();
    }

    public static void promptAndSavePdf(
            Component parent,
            JLabel statusLabel,
            String suggestedFileName,
            PdfExportTask task) {
        String cleanName = (suggestedFileName == null || suggestedFileName.isBlank())
                ? "reporte_flowdesk.pdf"
                : suggestedFileName.trim();
        if (!cleanName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            cleanName += ".pdf";
        }
        Path target = UiHelper.chooseSaveFile(parent, cleanName, ".pdf", "Documento PDF");
        if (target == null) {
            if (statusLabel != null) {
                UiHelper.showInfoStatus(statusLabel, "Guardado cancelado.");
            }
            return;
        }
        try {
            task.generate(target);
            if (statusLabel != null) {
                UiHelper.showSuccess(statusLabel, "PDF guardado: " + target.getFileName());
            }
            boolean openNow = FrmAlertDialog.showConfirm(
                    parent,
                    "Reporte PDF guardado",
                    "El archivo se guardó en:\n"
                            + target.toAbsolutePath() + "\n\n¿Desea abrir el documento PDF ahora?",
                    FrmAlertDialog.TYPE_SUCCESS,
                    "Abrir PDF");
            if (openNow && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(target.toFile());
            }
        } catch (Exception ex) {
            if (statusLabel != null) {
                UiHelper.showError(parent, statusLabel, "No se pudo generar el PDF: " + ex.getMessage());
            } else {
                FrmAlertDialog.showAlert(parent, "Error al generar PDF", "No se pudo generar el PDF: " + ex.getMessage(), FrmAlertDialog.TYPE_ERROR);
            }
        }
    }

    public static void exportWorkOrderPdf(
            WorkOrder order,
            Customer customer,
            String generatedBy,
            Path outputPath) throws IOException {
        if (order == null) {
            throw new IllegalArgumentException("Seleccione una orden de trabajo para exportar.");
        }
        List<String[]> metaRows = new ArrayList<>();
        metaRows.add(new String[]{"Razón Social / Cliente:", safe(order.getCustomerName()), "ID Orden:", safe(order.getOrderId())});
        metaRows.add(new String[]{
            "Identificación (Cédula/RUC):",
            customer != null ? safe(customer.getIdNumber()) : "-",
            "Fecha Orden:",
            safe(order.getDate())
        });
        metaRows.add(new String[]{
            "Dirección:",
            customer != null ? safe(customer.getAddress()) : "Tumbaco",
            "Estado:",
            DisplayLabels.orderStatusToSpanish(order.getStatus())
        });

        List<String> headers = List.of("Cod.", "Cant.", "Descripción", "Detalle Adicional", "Precio Unit.", "Descuento", "Precio Total");
        float[] widths = new float[]{1.0f, 0.9f, 3.0f, 1.8f, 1.3f, 1.1f, 1.3f};
        int[] alignments = new int[]{
            Element.ALIGN_CENTER, Element.ALIGN_RIGHT, Element.ALIGN_LEFT,
            Element.ALIGN_LEFT, Element.ALIGN_RIGHT, Element.ALIGN_RIGHT, Element.ALIGN_RIGHT
        };

        List<List<String>> rows = new ArrayList<>();
        List<OrderDetail> details = order.getDetails();
        if (details.isEmpty()) {
            rows.add(List.of(
                    safe(order.getOrderId()),
                    String.valueOf(order.getQuantity()),
                    safe(order.getItemName()),
                    DisplayLabels.orderStatusToSpanish(order.getStatus()),
                    money(order.getUnitPrice()),
                    "0.00",
                    money(order.getTotal())));
        } else {
            for (int i = 0; i < details.size(); i++) {
                OrderDetail d = details.get(i);
                String extraDetail = (d.getDescription() != null && !d.getDescription().isBlank())
                        ? d.getDescription()
                        : "Orden " + safe(order.getOrderId());
                rows.add(List.of(
                        String.format("%03d", i + 1),
                        String.valueOf(d.getQuantity()),
                        safe(d.getItemName()),
                        extraDetail,
                        money(d.getUnitPrice()),
                        "0.00",
                        money(d.calculateSubtotal())));
            }
        }

        List<String[]> additionalInfo = new ArrayList<>();
        additionalInfo.add(new String[]{"Teléfono:", customer != null ? safe(customer.getPhone()) : "-"});
        additionalInfo.add(new String[]{"Generado por:", safeOrDefault(generatedBy, currentUserDisplay())});
        additionalInfo.add(new String[]{"Estado actual:", DisplayLabels.orderStatusToSpanish(order.getStatus())});

        List<String[]> paymentRows = new ArrayList<>();
        List<OrderPayment> payments = order.getPayments();
        if (payments.isEmpty()) {
            if (order.getPaidAmount() > 0.009) {
                paymentRows.add(new String[]{"Abono inicial registrado", money(order.getPaidAmount())});
            } else {
                paymentRows.add(new String[]{"Pendiente de pago / Sin abonos", money(0.0)});
            }
        } else {
            for (OrderPayment p : payments) {
                paymentRows.add(new String[]{
                    DisplayLabels.paymentMethodToSpanish(p.getPaymentMethod()) + " (" + safe(p.getDate()) + ")",
                    money(p.getAmount())
                });
            }
        }

        List<String[]> summaryRows = new ArrayList<>();
        summaryRows.add(new String[]{"SUBTOTAL", money(order.getTotal())});
        summaryRows.add(new String[]{"DESCUENTO", money(0.0)});
        summaryRows.add(new String[]{"TOTAL ORDEN", money(order.getTotal())});
        summaryRows.add(new String[]{"TOTAL ABONADO", money(order.getPaidAmount())});
        summaryRows.add(new String[]{"SALDO PENDIENTE", money(order.getBalance())});

        writeDocument(
                outputPath,
                "COMPROBANTE DE ORDEN",
                "001-100-" + digitsOrPad(order.getOrderId()),
                metaRows,
                headers,
                widths,
                alignments,
                rows,
                additionalInfo,
                "Forma de Pago / Abonos",
                paymentRows,
                summaryRows);
    }

    public static void exportCashMovementPdf(
            CashMovement movement,
            String generatedBy,
            Path outputPath) throws IOException {
        if (movement == null) {
            throw new IllegalArgumentException("Seleccione un movimiento de caja para exportar.");
        }
        String typeLabel = DisplayLabels.movementTypeToSpanish(movement.getType());
        String methodLabel = DisplayLabels.paymentMethodToSpanish(movement.getPaymentMethod());
        List<String[]> metaRows = new ArrayList<>();
        metaRows.add(new String[]{"ID Movimiento:", safe(movement.getMovementId()), "Tipo:", typeLabel});
        metaRows.add(new String[]{"Método de Pago:", methodLabel, "Fecha:", safe(movement.getDate())});
        String refOrder = safe(movement.getReferenceOrderId());
        String refPay = safe(movement.getReferencePaymentId());
        metaRows.add(new String[]{
            "Orden Vinculada:",
            refOrder.isEmpty() ? "Movimiento directo de caja" : refOrder,
            "Ref. Pago:",
            refPay.isEmpty() ? "-" : refPay
        });

        List<String> headers = List.of("ID", "Tipo", "Método", "Concepto / Descripción", "Fecha", "Monto ($)");
        float[] widths = new float[]{1.2f, 1.1f, 1.4f, 3.6f, 1.3f, 1.4f};
        int[] alignments = new int[]{
            Element.ALIGN_CENTER, Element.ALIGN_CENTER, Element.ALIGN_CENTER,
            Element.ALIGN_LEFT, Element.ALIGN_CENTER, Element.ALIGN_RIGHT
        };

        List<List<String>> rows = List.of(List.of(
                safe(movement.getMovementId()),
                typeLabel,
                methodLabel,
                safe(movement.getReason()),
                safe(movement.getDate()),
                money(movement.getAmount())));

        List<String[]> additionalInfo = new ArrayList<>();
        additionalInfo.add(new String[]{"Generado por:", safeOrDefault(generatedBy, currentUserDisplay())});
        additionalInfo.add(new String[]{"Establecimiento:", COMMERCIAL_NAME + " · Tumbaco"});
        additionalInfo.add(new String[]{"Observación:", "Comprobante individual emitido desde FlowDesk"});

        List<String[]> methodBreakdown = List.<String[]>of(new String[]{methodLabel, money(movement.getAmount())});
        List<String[]> summaryRows = new ArrayList<>();
        summaryRows.add(new String[]{"TIPO DE MOVIMIENTO", typeLabel.toUpperCase(Locale.ROOT)});
        summaryRows.add(new String[]{"MONTO REGISTRADO", "$" + money(movement.getAmount())});

        writeDocument(
                outputPath,
                "COMPROBANTE DE CAJA",
                "001-200-" + digitsOrPad(movement.getMovementId()),
                metaRows,
                headers,
                widths,
                alignments,
                rows,
                additionalInfo,
                "Detalle del Método de Pago",
                methodBreakdown,
                summaryRows);
    }

    public static String buildWorkOrderPreviewHtml(WorkOrder order, Customer customer, String generatedBy) {
        List<String> headers = List.of("Cod.", "Cant.", "Producto / Servicio", "P. Unit. ($)", "Subtotal ($)");
        List<List<String>> rows = new ArrayList<>();
        List<OrderDetail> details = order.getDetails();
        if (details.isEmpty()) {
            rows.add(List.of(
                    safe(order.getOrderId()),
                    String.valueOf(order.getQuantity()),
                    safe(order.getItemName()),
                    "$" + money(order.getUnitPrice()),
                    "$" + money(order.getTotal())));
        } else {
            for (int i = 0; i < details.size(); i++) {
                OrderDetail d = details.get(i);
                rows.add(List.of(
                        String.format("%03d", i + 1),
                        String.valueOf(d.getQuantity()),
                        safe(d.getItemName()),
                        "$" + money(d.getUnitPrice()),
                        "$" + money(d.calculateSubtotal())));
            }
        }
        String subtitle = "Orden: " + safe(order.getOrderId())
                + " · Cliente: " + safe(order.getCustomerName())
                + (customer != null && !safe(customer.getIdNumber()).isEmpty() ? " (CI/RUC: " + safe(customer.getIdNumber()) + ")" : "")
                + " · Estado: " + DisplayLabels.orderStatusToSpanish(order.getStatus())
                + " · Fecha: " + safe(order.getDate());
        List<String[]> summary = List.of(
                new String[]{"Total Orden", "$" + money(order.getTotal())},
                new String[]{"Total Abonado", "$" + money(order.getPaidAmount())},
                new String[]{"Saldo Pendiente", "$" + money(order.getBalance())},
                new String[]{"Generado por", safeOrDefault(generatedBy, currentUserDisplay())});
        return buildTablePreviewHtml("Comprobante Individual de Orden de Trabajo", subtitle, headers, rows, summary);
    }

    public static String buildCashMovementPreviewHtml(CashMovement movement, String generatedBy) {
        String typeLabel = DisplayLabels.movementTypeToSpanish(movement.getType());
        String methodLabel = DisplayLabels.paymentMethodToSpanish(movement.getPaymentMethod());
        List<String> headers = List.of("ID", "Tipo", "Método", "Concepto", "Fecha", "Monto ($)");
        List<List<String>> rows = List.of(List.of(
                safe(movement.getMovementId()),
                typeLabel,
                methodLabel,
                safe(movement.getReason()),
                safe(movement.getDate()),
                "$" + money(movement.getAmount())));
        String ref = safe(movement.getReferenceOrderId());
        String subtitle = "Movimiento: " + safe(movement.getMovementId())
                + " · Tipo: " + typeLabel
                + " · Método: " + methodLabel
                + (ref.isEmpty() ? "" : " · Orden vinculada: " + ref)
                + " · Fecha: " + safe(movement.getDate());
        List<String[]> summary = List.of(
                new String[]{"Tipo de Movimiento", typeLabel},
                new String[]{"Monto Total", "$" + money(movement.getAmount())},
                new String[]{"Generado por", safeOrDefault(generatedBy, currentUserDisplay())});
        return buildTablePreviewHtml("Comprobante Individual de Movimiento de Caja", subtitle, headers, rows, summary);
    }

    public static String buildSingleRowPreviewHtml(
            String reportTitle,
            List<String> headers,
            List<String> rowValues,
            String generatedBy) {
        String idLabel = rowValues.isEmpty() ? "" : safe(rowValues.get(0));
        String subtitle = "Registro individual: " + idLabel + " · Módulo: " + safe(reportTitle)
                + " · Generado por: " + safeOrDefault(generatedBy, currentUserDisplay());
        List<String> detailHeaders = List.of("Campo", "Valor");
        List<List<String>> detailRows = new ArrayList<>();
        for (int i = 0; i < headers.size() && i < rowValues.size(); i++) {
            String h = safe(headers.get(i));
            if (TableStyle.isActionHeader(h)) {
                continue;
            }
            detailRows.add(List.of(h, safe(rowValues.get(i))));
        }
        List<String[]> summary = List.<String[]>of(
                new String[]{"Tipo de Documento", "Ficha Individual - " + safe(reportTitle)},
                new String[]{"Emitido por", safeOrDefault(generatedBy, currentUserDisplay())});
        return buildTablePreviewHtml("Ficha Individual - " + safe(reportTitle), subtitle, detailHeaders, detailRows, summary);
    }

    public static void exportSingleRowPdf(
            String reportTitle,
            List<String> headers,
            List<String> rowValues,
            String generatedBy,
            Path outputPath) throws IOException {
        List<String> detailHeaders = List.of("Campo", "Detalle Registrado");
        List<List<String>> detailRows = new ArrayList<>();
        for (int i = 0; i < headers.size() && i < rowValues.size(); i++) {
            String h = safe(headers.get(i));
            if (TableStyle.isActionHeader(h)) {
                continue;
            }
            detailRows.add(List.of(h, safe(rowValues.get(i))));
        }
        List<String[]> summary = List.<String[]>of(
                new String[]{"REGISTRO", rowValues.isEmpty() ? "-" : safe(rowValues.get(0))},
                new String[]{"MÓDULO", safe(reportTitle)});
        exportTableReportPdf(
                "Ficha Individual - " + safe(reportTitle),
                "Individual",
                null,
                null,
                detailHeaders,
                detailRows,
                summary,
                null,
                generatedBy,
                outputPath);
    }

    public static String buildQuoteProformaPreviewHtml(
            String quoteCode,
            String customerName,
            String customerIdNumber,
            String customerPhone,
            List<OrderDetail> details,
            double subtotal,
            double discountPercent,
            double discountAmount,
            boolean includeIva,
            double ivaAmount,
            double grandTotal,
            int validityDays,
            String notes,
            String generatedBy) {
        List<String> headers = List.of("Item", "Producto / Servicio", "Cant.", "P. Unit. ($)", "Subtotal ($)");
        List<List<String>> rows = new ArrayList<>();
        for (int i = 0; i < details.size(); i++) {
            OrderDetail d = details.get(i);
            rows.add(List.of(
                    String.format("%02d", i + 1),
                    safe(d.getItemName()),
                    String.valueOf(d.getQuantity()),
                    "$" + money(d.getUnitPrice()),
                    "$" + money(d.calculateSubtotal())));
        }
        String subtitle = "Proforma N.° " + safe(quoteCode)
                + " · Cliente: " + safe(customerName)
                + (customerIdNumber != null && !customerIdNumber.isBlank() ? " (CI/RUC: " + safe(customerIdNumber) + ")" : "")
                + (customerPhone != null && !customerPhone.isBlank() ? " · Tel: " + safe(customerPhone) : "")
                + " · Validez: " + validityDays + " días";
        List<String[]> summary = new ArrayList<>();
        summary.add(new String[]{"Subtotal", "$" + money(subtotal)});
        if (discountAmount > 0.009) {
            summary.add(new String[]{String.format(Locale.US, "Descuento (%.1f%%)", discountPercent), "-$" + money(discountAmount)});
        }
        summary.add(new String[]{includeIva ? "IVA (15%)" : "IVA (No incluido)", "$" + money(ivaAmount)});
        summary.add(new String[]{"TOTAL PROFORMA ESTIMADO", "$" + money(grandTotal)});
        if (notes != null && !notes.isBlank()) {
            summary.add(new String[]{"Especificaciones / Notas", safe(notes)});
        }
        summary.add(new String[]{"Elaborado por", safeOrDefault(generatedBy, currentUserDisplay())});
        return buildTablePreviewHtml("PROFORMA / COTIZACIÓN DE IMPRENTA", subtitle, headers, rows, summary);
    }

    public static void exportQuoteProformaPdf(
            String quoteCode,
            String customerName,
            String customerIdNumber,
            String customerPhone,
            List<OrderDetail> details,
            double subtotal,
            double discountPercent,
            double discountAmount,
            boolean includeIva,
            double ivaAmount,
            double grandTotal,
            int validityDays,
            String notes,
            String generatedBy,
            Path outputPath) throws IOException {
        List<String[]> metaRows = new ArrayList<>();
        metaRows.add(new String[]{"Cliente / Razón Social:", safe(customerName), "N.° Proforma:", safe(quoteCode)});
        metaRows.add(new String[]{
            "Cédula / RUC:",
            (customerIdNumber == null || customerIdNumber.isBlank()) ? "-" : safe(customerIdNumber),
            "Validez de oferta:",
            validityDays + " días calendario"
        });
        metaRows.add(new String[]{
            "Teléfono:",
            (customerPhone == null || customerPhone.isBlank()) ? "-" : safe(customerPhone),
            "Fecha Emisión:",
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        });

        List<String> headers = List.of("Cod.", "Cant.", "Producto / Servicio", "P. Unit. ($)", "Subtotal ($)");
        float[] widths = new float[]{0.9f, 0.9f, 4.2f, 1.4f, 1.5f};
        int[] alignments = new int[]{
            Element.ALIGN_CENTER, Element.ALIGN_RIGHT, Element.ALIGN_LEFT,
            Element.ALIGN_RIGHT, Element.ALIGN_RIGHT
        };

        List<List<String>> rows = new ArrayList<>();
        for (int i = 0; i < details.size(); i++) {
            OrderDetail d = details.get(i);
            rows.add(List.of(
                    String.format("%03d", i + 1),
                    String.valueOf(d.getQuantity()),
                    safe(d.getItemName()),
                    money(d.getUnitPrice()),
                    money(d.calculateSubtotal())));
        }

        List<String[]> additionalInfo = new ArrayList<>();
        additionalInfo.add(new String[]{"Elaborado por:", safeOrDefault(generatedBy, currentUserDisplay())});
        additionalInfo.add(new String[]{"Validez:", validityDays + " días a partir de la fecha de emisión"});
        additionalInfo.add(new String[]{"Notas:", (notes == null || notes.isBlank()) ? "Precios sujetos a aprobación de arte final." : safe(notes)});

        List<String[]> conditions = List.<String[]>of(
                new String[]{"Anticipo sugerido (50%)", "$" + money(MoneyUtils.round(grandTotal * 0.5))},
                new String[]{"Saldo contra entrega (50%)", "$" + money(MoneyUtils.subtract(grandTotal, MoneyUtils.round(grandTotal * 0.5)))});

        List<String[]> summaryRows = new ArrayList<>();
        summaryRows.add(new String[]{"SUBTOTAL", money(subtotal)});
        summaryRows.add(new String[]{String.format(Locale.US, "DESCUENTO (%.1f%%)", discountPercent), money(discountAmount)});
        summaryRows.add(new String[]{includeIva ? "IVA 15%" : "IVA 0%", money(ivaAmount)});
        summaryRows.add(new String[]{"TOTAL PROFORMA", money(grandTotal)});

        writeDocument(
                outputPath,
                "PROFORMA / COTIZACIÓN",
                "001-PRO-" + digitsOrPad(quoteCode),
                metaRows,
                headers,
                widths,
                alignments,
                rows,
                additionalInfo,
                "Condiciones Comerciales Sugeridas",
                conditions,
                summaryRows);
    }

    private record ExportableTableData(List<String> headers, List<List<String>> rows) {}

    private static ExportableTableData extractExportableTableData(JTable table, boolean requireRows) {
        if (table == null || table.getColumnCount() == 0) {
            throw new IllegalArgumentException("No hay datos disponibles en la tabla para exportar.");
        }
        List<String> headers = new ArrayList<>();
        List<Integer> exportCols = new ArrayList<>();
        for (int c = 0; c < table.getColumnCount(); c++) {
            String colName = table.getColumnName(c);
            if (!TableStyle.isActionHeader(colName)) {
                headers.add(colName);
                exportCols.add(c);
            }
        }
        if (headers.isEmpty()) {
            throw new IllegalArgumentException("No hay columnas exportables en la tabla (solo columnas de acciones).");
        }
        if (requireRows && table.getRowCount() == 0) {
            throw new IllegalArgumentException("No hay registros en la tabla para exportar.");
        }
        List<List<String>> rows = new ArrayList<>();
        for (int r = 0; r < table.getRowCount(); r++) {
            List<String> row = new ArrayList<>();
            for (int c : exportCols) {
                Object val = table.getValueAt(r, c);
                row.add(val == null ? "" : val.toString());
            }
            rows.add(row);
        }
        return new ExportableTableData(headers, rows);
    }

    public static String buildJTableCsv(JTable table) {
        ExportableTableData data = extractExportableTableData(table, true);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < data.headers().size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(csvCell(data.headers().get(i)));
        }
        sb.append('\n');
        for (List<String> row : data.rows()) {
            for (int i = 0; i < row.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(csvCell(row.get(i)));
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public static void exportJTableCsv(JTable table, Path targetPath) throws IOException {
        if (targetPath == null) {
            throw new IllegalArgumentException("La ruta destino del CSV es obligatoria.");
        }
        if (targetPath.getParent() != null) {
            Files.createDirectories(targetPath.getParent());
        }
        Files.writeString(targetPath, buildJTableCsv(table), StandardCharsets.UTF_8);
    }

    private static String csvCell(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    public static String buildJTablePreviewHtml(
            String title,
            String subtitle,
            JTable table,
            List<String[]> summaryRows) {
        ExportableTableData data = extractExportableTableData(table, false);
        return buildTablePreviewHtml(title, subtitle, data.headers(), data.rows(), summaryRows);
    }

    public static String buildTablePreviewHtml(
            String title,
            String subtitle,
            List<String> headers,
            List<List<String>> rows,
            List<String[]> summaryRows) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family:Segoe UI,Arial,sans-serif; margin:12px 16px; color:#1A2530; background:#FFFFFF;'>");
        sb.append("<table width='100%' cellpadding='8' cellspacing='0' style='background:#0F4A6C; color:#FFFFFF;'><tr>");
        sb.append("<td width='55%'><div style='font-size:15px; font-weight:bold;'>").append(escapeHtml(COMMERCIAL_NAME)).append("</div>");
        sb.append("<div style='font-size:10px; color:#F2D63D;'>RUC: ").append(ISSUER_RUC).append(" · ").append(escapeHtml(ISSUER_ADDRESS)).append("</div></td>");
        sb.append("<td width='45%' align='right'><div style='font-size:13px; font-weight:bold;'>").append(escapeHtml(title)).append("</div>");
        sb.append("<div style='font-size:10px; color:#DCEBF5;'>Emitido: ").append(LocalDateTime.now().format(TS_DISPLAY)).append("</div></td>");
        sb.append("</tr></table>");
        sb.append("<table width='100%' cellpadding='0' cellspacing='0'><tr>")
                .append("<td width='25%' height='4' bgcolor='#1BA3DC'></td>")
                .append("<td width='25%' height='4' bgcolor='#C81E78'></td>")
                .append("<td width='25%' height='4' bgcolor='#F2D63D'></td>")
                .append("<td width='25%' height='4' bgcolor='#231F20'></td>")
                .append("</tr></table>");
        if (subtitle != null && !subtitle.isBlank()) {
            sb.append("<div style='margin:8px 0; padding:6px 10px; background:#F4F6F9; border:1px solid #D5DFE8; font-size:10px; color:#0B4A6F;'><b>")
                    .append(escapeHtml(subtitle)).append("</b></div>");
        }
        sb.append(PREVIEW_DATA_TABLE_START);
        appendDataTable(sb, headers, rows, -1, true);
        sb.append(PREVIEW_DATA_TABLE_END);
        if (summaryRows != null && !summaryRows.isEmpty()) {
            sb.append("<table width='100%' cellpadding='5' cellspacing='0' style='margin-top:10px; border:1px solid #D5DFE8; background:#F4F6F9; font-size:10px;'>");
            for (String[] pair : summaryRows) {
                sb.append("<tr><td style='border-bottom:1px solid #E2E8F0;'><b>").append(escapeHtml(pair[0])).append("</b></td>")
                        .append("<td align='right' style='border-bottom:1px solid #E2E8F0; color:#0B4A6F;'><b>").append(escapeHtml(pair[1])).append("</b></td></tr>");
            }
            sb.append("</table>");
        }
        sb.append("</body></html>");
        return sb.toString();
    }

    private static final String PREVIEW_DATA_TABLE_START = "<!--FLOWDESK-DATA-TABLE-START-->";
    private static final String PREVIEW_DATA_TABLE_END = "<!--FLOWDESK-DATA-TABLE-END-->";
    private static final Pattern PREVIEW_ROW_PATTERN = Pattern.compile("<tr[^>]*>(.*?)</tr>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern PREVIEW_CELL_PATTERN = Pattern.compile("<t([hd])([^>]*)>(.*?)</t\\1>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);

    private record PreviewTableData(List<String> headers, List<List<String>> rows) {
    }

    private static void appendDataTable(
            StringBuilder sb,
            List<String> headers,
            List<List<String>> rows,
            int sortColumn,
            boolean ascending) {
        sb.append("<table width='100%' cellpadding='5' cellspacing='0' style='border-collapse:collapse; font-size:10px; margin-top:6px;'>");
        sb.append("<tr bgcolor='#0B4A6F' style='color:#FFFFFF;'>");
        for (int i = 0; i < headers.size(); i++) {
            String display = escapeHtml(headers.get(i));
            if (i == sortColumn) {
                display += ascending ? " ▲" : " ▼";
            }
            sb.append("<th align='left' style='border:1px solid #D5DFE8; padding:5px; color:#FFFFFF;'>")
                    .append("<a href='http://flowdesk.local/sort/").append(i)
                    .append("' style='color:#FFFFFF; text-decoration:none;'>")
                    .append(display)
                    .append("</a></th>");
        }
        sb.append("</tr>");
        if (rows.isEmpty()) {
            sb.append("<tr><td colspan='").append(Math.max(1, headers.size()))
                    .append("' align='center' style='border:1px solid #D5DFE8; padding:12px; color:#5B6B7A;'>No hay registros para mostrar en este reporte.</td></tr>");
        } else {
            for (int r = 0; r < rows.size(); r++) {
                String bg = (r % 2 == 1) ? "#F8FAFC" : "#FFFFFF";
                sb.append("<tr bgcolor='").append(bg).append("'>");
                List<String> row = rows.get(r);
                for (int c = 0; c < headers.size(); c++) {
                    String val = c < row.size() ? safe(row.get(c)) : "";
                    sb.append("<td style='border:1px solid #D5DFE8; padding:4px 5px;'>").append(escapeHtml(val)).append("</td>");
                }
                sb.append("</tr>");
            }
        }
        sb.append("</table>");
    }

    /** Reordena la tabla de datos de una vista previa HTML y marca la columna ordenada. */
    public static String sortTablePreviewHtml(String html, int column, boolean ascending) {
        if (html == null || column < 0) {
            return html;
        }
        int start = html.indexOf(PREVIEW_DATA_TABLE_START);
        int end = html.indexOf(PREVIEW_DATA_TABLE_END, start + PREVIEW_DATA_TABLE_START.length());
        if (start < 0 || end < 0) {
            return html;
        }
        String tableHtml = html.substring(start + PREVIEW_DATA_TABLE_START.length(), end);
        PreviewTableData data = parsePreviewTable(tableHtml);
        if (column >= data.headers().size()) {
            return html;
        }
        List<List<String>> sortedRows = new ArrayList<>(data.rows());
        Comparator<List<String>> comparator = (rowA, rowB) -> {
            String a = column < rowA.size() ? rowA.get(column) : "";
            String b = column < rowB.size() ? rowB.get(column) : "";
            return TableStyle.compareCellValues(a, b);
        };
        if (!ascending) {
            comparator = comparator.reversed();
        }
        sortedRows.sort(comparator);

        StringBuilder sb = new StringBuilder();
        sb.append(html, 0, start + PREVIEW_DATA_TABLE_START.length());
        appendDataTable(sb, data.headers(), sortedRows, column, ascending);
        sb.append(html, end, html.length());
        return sb.toString();
    }

    private static PreviewTableData parsePreviewTable(String tableHtml) {
        List<String> headers = new ArrayList<>();
        List<List<String>> rows = new ArrayList<>();
        Matcher rowMatcher = PREVIEW_ROW_PATTERN.matcher(tableHtml);
        int rowIndex = 0;
        while (rowMatcher.find()) {
            Matcher cellMatcher = PREVIEW_CELL_PATTERN.matcher(rowMatcher.group(1));
            if (rowIndex == 0) {
                while (cellMatcher.find()) {
                    String text = htmlToPlainText(cellMatcher.group(3)).replaceAll("\\s*[\\u25B2\\u25BC]$", "");
                    headers.add(text);
                }
            } else {
                List<String> row = new ArrayList<>();
                boolean skipRow = false;
                while (cellMatcher.find()) {
                    if (cellMatcher.group(2).toLowerCase(Locale.ROOT).contains("colspan")) {
                        skipRow = true;
                        continue;
                    }
                    row.add(htmlToPlainText(cellMatcher.group(3)));
                }
                if (!skipRow && !row.isEmpty()) {
                    rows.add(row);
                }
            }
            rowIndex++;
        }
        return new PreviewTableData(headers, rows);
    }

    private static String htmlToPlainText(String html) {
        if (html == null) {
            return "";
        }
        String plain = html.replaceAll("<[^>]+>", "");
        return plain.replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .trim();
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static void exportWorkOrdersReportPdf(
            List<WorkOrder> orders,
            String periodLabel,
            String startDate,
            String endDate,
            String generatedBy,
            Path outputPath) throws IOException {
        List<WorkOrder> safeOrders = orders == null ? List.of() : orders;
        List<String[]> metaRows = buildReportMetaRows(
                "Reporte de Órdenes de Trabajo",
                periodLabel,
                startDate,
                endDate,
                generatedBy,
                safeOrders.size());

        List<String> headers = List.of("ID Orden", "Fecha", "Cliente", "Producto / Servicio", "Cant.", "Total ($)", "Pagado ($)", "Saldo ($)", "Estado");
        float[] widths = new float[]{1.1f, 1.2f, 2.0f, 2.6f, 0.7f, 1.1f, 1.1f, 1.1f, 1.2f};
        int[] alignments = new int[]{
            Element.ALIGN_CENTER, Element.ALIGN_CENTER, Element.ALIGN_LEFT,
            Element.ALIGN_LEFT, Element.ALIGN_RIGHT, Element.ALIGN_RIGHT,
            Element.ALIGN_RIGHT, Element.ALIGN_RIGHT, Element.ALIGN_CENTER
        };

        List<List<String>> rows = new ArrayList<>();
        double totalBilled = 0.0;
        double totalPending = 0.0;
        Map<String, Integer> statusCounts = new LinkedHashMap<>();
        statusCounts.put("Pendiente", 0);
        statusCounts.put("Aprobado", 0);
        statusCounts.put("En proceso", 0);
        statusCounts.put("Finalizado", 0);
        statusCounts.put("Entregado", 0);

        for (WorkOrder o : safeOrders) {
            String statusEs = DisplayLabels.orderStatusToSpanish(o.getStatus());
            statusCounts.put(statusEs, statusCounts.getOrDefault(statusEs, 0) + 1);
            totalBilled = MoneyUtils.add(totalBilled, o.getTotal());
            totalPending = MoneyUtils.add(totalPending, o.getBalance());
            rows.add(List.of(
                    safe(o.getOrderId()),
                    safe(o.getDate()),
                    safe(o.getCustomerName()),
                    safe(o.getItemsSummary()),
                    String.valueOf(o.getQuantity()),
                    money(o.getTotal()),
                    money(o.getPaidAmount()),
                    money(o.getBalance()),
                    statusEs));
        }

        double totalCollected = MoneyUtils.subtract(totalBilled, totalPending);

        List<String[]> additionalInfo = new ArrayList<>();
        additionalInfo.add(new String[]{"Sistema:", "FlowDesk · Imprenta Tumbaco"});
        additionalInfo.add(new String[]{"Período:", safeOrDefault(periodLabel, "Todos")});
        additionalInfo.add(new String[]{"Rango:", formatRange(startDate, endDate)});
        additionalInfo.add(new String[]{"Generado por:", safeOrDefault(generatedBy, currentUserDisplay())});

        List<String[]> breakdownRows = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
            if (entry.getValue() > 0) {
                breakdownRows.add(new String[]{entry.getKey(), entry.getValue() + " orden(es)"});
            }
        }
        if (breakdownRows.isEmpty()) {
            breakdownRows.add(new String[]{"Sin órdenes en el rango", "0"});
        }

        List<String[]> summaryRows = new ArrayList<>();
        summaryRows.add(new String[]{"CANTIDAD DE ÓRDENES", String.valueOf(safeOrders.size())});
        summaryRows.add(new String[]{"TOTAL FACTURADO", money(totalBilled)});
        summaryRows.add(new String[]{"TOTAL COBRADO", money(totalCollected)});
        summaryRows.add(new String[]{"SALDO POR COBRAR", money(totalPending)});

        writeDocument(
                outputPath,
                "REPORTE DE ÓRDENES DE TRABAJO",
                "001-100-ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss")),
                metaRows,
                headers,
                widths,
                alignments,
                rows,
                additionalInfo,
                "Desglose por Estado",
                breakdownRows,
                summaryRows);
    }

    public static void exportCashMovementsReportPdf(
            List<CashMovement> movements,
            String periodLabel,
            String startDate,
            String endDate,
            String generatedBy,
            Path outputPath) throws IOException {
        List<CashMovement> safeMovements = movements == null ? List.of() : movements;
        List<String[]> metaRows = buildReportMetaRows(
                "Reporte de Caja y Pagos",
                periodLabel,
                startDate,
                endDate,
                generatedBy,
                safeMovements.size());

        List<String> headers = List.of("ID Mov.", "Fecha", "Tipo", "Método de Pago", "Concepto", "Ref. Orden", "Monto ($)");
        float[] widths = new float[]{1.1f, 1.2f, 1.1f, 1.5f, 3.2f, 1.1f, 1.2f};
        int[] alignments = new int[]{
            Element.ALIGN_CENTER, Element.ALIGN_CENTER, Element.ALIGN_CENTER,
            Element.ALIGN_CENTER, Element.ALIGN_LEFT, Element.ALIGN_CENTER, Element.ALIGN_RIGHT
        };

        List<List<String>> rows = new ArrayList<>();
        double totalIncome = 0.0;
        double totalExpense = 0.0;
        Map<String, Double> methodTotals = new LinkedHashMap<>();

        for (CashMovement m : safeMovements) {
            String typeEs = DisplayLabels.movementTypeToSpanish(m.getType());
            String methodEs = DisplayLabels.paymentMethodToSpanish(m.getPaymentMethod());
            boolean isExpense = "EXPENSE".equalsIgnoreCase(m.getType());
            if (isExpense) {
                totalExpense = MoneyUtils.add(totalExpense, m.getAmount());
            } else {
                totalIncome = MoneyUtils.add(totalIncome, m.getAmount());
                methodTotals.put(methodEs, MoneyUtils.add(methodTotals.getOrDefault(methodEs, 0.0), m.getAmount()));
            }
            String signedAmount = (isExpense ? "-" : "+") + money(m.getAmount());
            rows.add(List.of(
                    safe(m.getMovementId()),
                    safe(m.getDate()),
                    typeEs,
                    methodEs,
                    safe(m.getReason()),
                    m.getReferenceOrderId() == null || m.getReferenceOrderId().isBlank() ? "-" : m.getReferenceOrderId(),
                    signedAmount));
        }
        double balance = MoneyUtils.subtract(totalIncome, totalExpense);

        List<String[]> additionalInfo = new ArrayList<>();
        additionalInfo.add(new String[]{"Sistema:", "FlowDesk · Caja Imprenta Tumbaco"});
        additionalInfo.add(new String[]{"Período:", safeOrDefault(periodLabel, "Todos")});
        additionalInfo.add(new String[]{"Rango:", formatRange(startDate, endDate)});
        additionalInfo.add(new String[]{"Generado por:", safeOrDefault(generatedBy, currentUserDisplay())});

        List<String[]> methodRows = new ArrayList<>();
        if (methodTotals.isEmpty()) {
            methodRows.add(new String[]{"Sin ingresos registrados", money(0.0)});
        } else {
            for (Map.Entry<String, Double> entry : methodTotals.entrySet()) {
                methodRows.add(new String[]{entry.getKey() + " (Ingresos)", money(entry.getValue())});
            }
        }

        List<String[]> summaryRows = new ArrayList<>();
        summaryRows.add(new String[]{"CANT. MOVIMIENTOS", String.valueOf(safeMovements.size())});
        summaryRows.add(new String[]{"TOTAL INGRESOS", money(totalIncome)});
        summaryRows.add(new String[]{"TOTAL EGRESOS", money(totalExpense)});
        summaryRows.add(new String[]{"BALANCE NETO EN CAJA", money(balance)});

        writeDocument(
                outputPath,
                "REPORTE DE CAJA Y PAGOS",
                "001-100-CAJ" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss")),
                metaRows,
                headers,
                widths,
                alignments,
                rows,
                additionalInfo,
                "Ingresos por Forma de Pago",
                methodRows,
                summaryRows);
    }

    public static void exportCombinedReportPdf(
            List<WorkOrder> orders,
            List<CashMovement> movements,
            String periodLabel,
            String startDate,
            String endDate,
            String generatedBy,
            Path outputPath) throws IOException {
        List<WorkOrder> safeOrders = orders == null ? List.of() : orders;
        List<CashMovement> safeMovements = movements == null ? List.of() : movements;

        List<String[]> metaRows = buildReportMetaRows(
                "Reporte Combinado (Órdenes y Caja)",
                periodLabel,
                startDate,
                endDate,
                generatedBy,
                safeOrders.size() + safeMovements.size());

        List<String> headers = List.of("Módulo", "ID", "Fecha", "Cliente / Concepto", "Detalle / Método", "Estado / Tipo", "Monto / Saldo");
        float[] widths = new float[]{1.1f, 1.0f, 1.1f, 2.5f, 2.3f, 1.2f, 1.5f};
        int[] alignments = new int[]{
            Element.ALIGN_CENTER, Element.ALIGN_CENTER, Element.ALIGN_CENTER,
            Element.ALIGN_LEFT, Element.ALIGN_LEFT, Element.ALIGN_CENTER, Element.ALIGN_RIGHT
        };

        List<List<String>> rows = new ArrayList<>();
        double totalBilled = 0.0;
        double totalPending = 0.0;
        for (WorkOrder o : safeOrders) {
            totalBilled = MoneyUtils.add(totalBilled, o.getTotal());
            totalPending = MoneyUtils.add(totalPending, o.getBalance());
            rows.add(List.of(
                    "Orden",
                    safe(o.getOrderId()),
                    safe(o.getDate()),
                    safe(o.getCustomerName()),
                    safe(o.getItemsSummary()),
                    DisplayLabels.orderStatusToSpanish(o.getStatus()),
                    money(o.getTotal()) + " (S: " + money(o.getBalance()) + ")"));
        }

        double totalIncome = 0.0;
        double totalExpense = 0.0;
        for (CashMovement m : safeMovements) {
            boolean isExpense = "EXPENSE".equalsIgnoreCase(m.getType());
            if (isExpense) {
                totalExpense = MoneyUtils.add(totalExpense, m.getAmount());
            } else {
                totalIncome = MoneyUtils.add(totalIncome, m.getAmount());
            }
            rows.add(List.of(
                    "Caja",
                    safe(m.getMovementId()),
                    safe(m.getDate()),
                    safe(m.getReason()),
                    DisplayLabels.paymentMethodToSpanish(m.getPaymentMethod()),
                    DisplayLabels.movementTypeToSpanish(m.getType()),
                    (isExpense ? "-" : "+") + money(m.getAmount())));
        }
        double netBalance = MoneyUtils.subtract(totalIncome, totalExpense);

        List<String[]> additionalInfo = new ArrayList<>();
        additionalInfo.add(new String[]{"Sistema:", "FlowDesk · Reporte Ejecutivo"});
        additionalInfo.add(new String[]{"Período:", safeOrDefault(periodLabel, "Todos")});
        additionalInfo.add(new String[]{"Rango:", formatRange(startDate, endDate)});
        additionalInfo.add(new String[]{"Generado por:", safeOrDefault(generatedBy, currentUserDisplay())});

        List<String[]> countRows = new ArrayList<>();
        countRows.add(new String[]{"Órdenes en período", String.valueOf(safeOrders.size())});
        countRows.add(new String[]{"Movimientos en período", String.valueOf(safeMovements.size())});

        List<String[]> summaryRows = new ArrayList<>();
        summaryRows.add(new String[]{"TOTAL FACTURADO", money(totalBilled)});
        summaryRows.add(new String[]{"SALDO POR COBRAR", money(totalPending)});
        summaryRows.add(new String[]{"INGRESOS EN CAJA", money(totalIncome)});
        summaryRows.add(new String[]{"EGRESOS EN CAJA", money(totalExpense)});
        summaryRows.add(new String[]{"BALANCE NETO CAJA", money(netBalance)});

        writeDocument(
                outputPath,
                "REPORTE INTEGRAL DE OPERACIONES",
                "001-100-GEN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss")),
                metaRows,
                headers,
                widths,
                alignments,
                rows,
                additionalInfo,
                "Resumen de Registros",
                countRows,
                summaryRows);
    }

    public static void exportTableReportPdf(
            String reportTitle,
            String periodLabel,
            String startDate,
            String endDate,
            List<String> headers,
            List<List<String>> rows,
            List<String[]> summaryRows,
            List<String[]> extraLeftRows,
            String generatedBy,
            Path outputPath) throws IOException {
        List<String> safeHeaders = headers == null ? List.of("Detalle") : headers;
        List<List<String>> safeRows = rows == null ? List.of() : rows;
        int colCount = safeHeaders.size();
        float[] widths = new float[colCount];
        int[] alignments = new int[colCount];
        for (int i = 0; i < colCount; i++) {
            String h = safeHeaders.get(i).toLowerCase(Locale.ROOT);
            if (h.contains("total") || h.contains("precio") || h.contains("saldo")
                    || h.contains("monto") || h.contains("pagado") || h.contains("cant")) {
                alignments[i] = Element.ALIGN_RIGHT;
                widths[i] = 1.1f;
            } else if (h.equals("id") || h.startsWith("id ") || h.contains("fecha") || h.contains("estado") || h.contains("tipo")) {
                alignments[i] = Element.ALIGN_CENTER;
                widths[i] = 1.15f;
            } else {
                alignments[i] = Element.ALIGN_LEFT;
                widths[i] = 2.0f;
            }
        }

        List<String[]> metaRows = buildReportMetaRows(reportTitle, periodLabel, startDate, endDate, generatedBy, safeRows.size());
        List<String[]> additionalInfo = new ArrayList<>();
        additionalInfo.add(new String[]{"Sistema:", "FlowDesk · Imprenta Tumbaco"});
        additionalInfo.add(new String[]{"Período:", safeOrDefault(periodLabel, "Todos")});
        additionalInfo.add(new String[]{"Generado por:", safeOrDefault(generatedBy, currentUserDisplay())});

        List<String[]> leftBreakdown = (extraLeftRows == null || extraLeftRows.isEmpty())
                ? List.<String[]>of(new String[]{"Registros exportados", String.valueOf(safeRows.size())})
                : extraLeftRows;

        List<String[]> totals = (summaryRows == null || summaryRows.isEmpty())
                ? List.<String[]>of(new String[]{"TOTAL REGISTROS", String.valueOf(safeRows.size())})
                : summaryRows;

        writeDocument(
                outputPath,
                safeOrDefault(reportTitle, "REPORTE FLOWDESK").toUpperCase(Locale.ROOT),
                "001-100-DOC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss")),
                metaRows,
                safeHeaders,
                widths,
                alignments,
                safeRows,
                additionalInfo,
                "Información de Emisión",
                leftBreakdown,
                totals);
    }

    public static void exportJTablePdf(
            Component parent,
            JLabel statusLabel,
            JTable table,
            String reportTitle,
            String periodLabel,
            String startDate,
            String endDate,
            List<String[]> summaryRows,
            String suggestedFileName) {
        ExportableTableData data = extractExportableTableData(table, true);
        promptAndSavePdf(parent, statusLabel, suggestedFileName, path ->
                exportTableReportPdf(
                        reportTitle,
                        periodLabel,
                        startDate,
                        endDate,
                        data.headers(),
                        data.rows(),
                        summaryRows,
                        null,
                        currentUserDisplay(),
                        path));
    }

    public static void exportJTableToPdfPath(
            JTable table,
            String reportTitle,
            String periodLabel,
            String startDate,
            String endDate,
            List<String[]> summaryRows,
            Path targetPath) throws IOException {
        ExportableTableData data = extractExportableTableData(table, true);
        exportTableReportPdf(
                reportTitle,
                periodLabel,
                startDate,
                endDate,
                data.headers(),
                data.rows(),
                summaryRows,
                null,
                currentUserDisplay(),
                targetPath);
    }

    private static List<String[]> buildReportMetaRows(
            String reportTitle,
            String periodLabel,
            String startDate,
            String endDate,
            String generatedBy,
            int recordCount) {
        List<String[]> metaRows = new ArrayList<>();
        metaRows.add(new String[]{"Razón Social / Empresa:", COMMERCIAL_NAME + " · " + ISSUER_NAME, "Registros:", String.valueOf(recordCount)});
        metaRows.add(new String[]{"Tipo de Reporte:", safe(reportTitle), "Período:", safeOrDefault(periodLabel, "Todos")});
        metaRows.add(new String[]{"Generado por:", safeOrDefault(generatedBy, currentUserDisplay()), "Rango de Fechas:", formatRange(startDate, endDate)});
        return metaRows;
    }

    private static void writeDocument(
            Path outputPath,
            String documentTitle,
            String docNumber,
            List<String[]> metaRows,
            List<String> headers,
            float[] columnWidths,
            int[] alignments,
            List<List<String>> rows,
            List<String[]> additionalInfo,
            String leftBottomTitle,
            List<String[]> leftBottomRows,
            List<String[]> summaryRows) throws IOException {
        if (outputPath == null) {
            throw new IllegalArgumentException("Ruta de archivo PDF inválida.");
        }
        Path parent = outputPath.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        LocalDateTime now = LocalDateTime.now();
        String accessKey = buildAccessKey(now, docNumber);
        Document document = new Document(PageSize.A4, 28, 28, 24, 26);

        try (OutputStream out = Files.newOutputStream(outputPath)) {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            addTopHeaderSection(document, writer, documentTitle, docNumber, accessKey, now);
            addCmykAccentStrip(document);
            addMetadataBox(document, metaRows);
            addMainDataTable(document, headers, columnWidths, alignments, rows);
            addBottomSummarySection(document, additionalInfo, leftBottomTitle, leftBottomRows, summaryRows);

            Paragraph footer = new Paragraph(
                    "Documento generado por FlowDesk · " + COMMERCIAL_NAME + " · " + now.format(TS_DISPLAY),
                    FONT_SMALL);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(10f);
            document.add(footer);

            document.close();
        } catch (DocumentException ex) {
            throw new IOException("Error al construir el documento PDF: " + ex.getMessage(), ex);
        }
    }

    private static void addTopHeaderSection(
            Document document,
            PdfWriter writer,
            String documentTitle,
            String docNumber,
            String accessKey,
            LocalDateTime now) throws DocumentException {
        PdfPTable wrapper = new PdfPTable(new float[]{48f, 3f, 49f});
        wrapper.setWidthPercentage(100f);
        wrapper.setSpacingAfter(8f);

        PdfPTable leftColumn = new PdfPTable(1);
        leftColumn.setWidthPercentage(100f);

        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logoCell.setPaddingBottom(6f);
        Image logo = loadLogoImage();
        if (logo != null) {
            logo.scaleToFit(145f, 82f);
            logo.setAlignment(Element.ALIGN_CENTER);
            logoCell.addElement(logo);
        } else {
            Paragraph fallback = new Paragraph(COMMERCIAL_NAME, FONT_TITLE);
            fallback.setAlignment(Element.ALIGN_CENTER);
            logoCell.addElement(fallback);
        }
        leftColumn.addCell(logoCell);

        PdfPTable issuerBox = new PdfPTable(new float[]{28f, 72f});
        issuerBox.setWidthPercentage(100f);
        PdfPCell issuerHeader = new PdfPCell();
        issuerHeader.setColspan(2);
        issuerHeader.setBorder(Rectangle.TOP | Rectangle.LEFT | Rectangle.RIGHT);
        issuerHeader.setBorderColor(BORDER_COLOR);
        issuerHeader.setBorderWidth(0.75f);
        issuerHeader.setPadding(6f);
        Paragraph pIssuer = new Paragraph();
        pIssuer.add(new Phrase(ISSUER_NAME + "\n\n", FONT_LABEL));
        pIssuer.add(new Phrase(COMMERCIAL_NAME, FONT_SUBTITLE));
        issuerHeader.addElement(pIssuer);
        issuerBox.addCell(issuerHeader);

        addPairRow(issuerBox, "Dirección Matriz:", ISSUER_ADDRESS, Rectangle.LEFT | Rectangle.RIGHT, false);
        addPairRow(issuerBox, "Dirección Sucursal:", ISSUER_ADDRESS, Rectangle.LEFT | Rectangle.RIGHT, false);
        addPairRow(issuerBox, "OBLIGADO A LLEVAR CONTABILIDAD:", ACCOUNTING_REQUIRED, Rectangle.LEFT | Rectangle.RIGHT | Rectangle.BOTTOM, true);

        PdfPCell issuerContainer = new PdfPCell(issuerBox);
        issuerContainer.setBorder(Rectangle.NO_BORDER);
        issuerContainer.setPadding(0f);
        leftColumn.addCell(issuerContainer);

        PdfPCell leftWrapperCell = new PdfPCell(leftColumn);
        leftWrapperCell.setBorder(Rectangle.NO_BORDER);
        leftWrapperCell.setPadding(0f);
        wrapper.addCell(leftWrapperCell);

        PdfPCell spacerCell = new PdfPCell();
        spacerCell.setBorder(Rectangle.NO_BORDER);
        wrapper.addCell(spacerCell);

        PdfPTable rightBox = new PdfPTable(1);
        rightBox.setWidthPercentage(100f);

        PdfPCell rightCell = new PdfPCell();
        rightCell.setBorder(Rectangle.BOX);
        rightCell.setBorderColor(BORDER_COLOR);
        rightCell.setBorderWidth(0.75f);
        rightCell.setPadding(8f);

        Paragraph pRight = new Paragraph();
        pRight.setLeading(12.5f);
        pRight.add(new Phrase("R.U.C.:    " + ISSUER_RUC + "\n\n", FONT_RUC));
        pRight.add(new Phrase(documentTitle + "\n\n", FONT_TITLE));
        pRight.add(new Phrase("No.   " + docNumber + "\n\n", FONT_BODY));
        pRight.add(new Phrase("NÚMERO DE AUTORIZACIÓN / REFERENCIA\n", FONT_LABEL));
        pRight.add(new Phrase(accessKey + "\n\n", FONT_SMALL));
        pRight.add(new Phrase("FECHA Y HORA DE EMISIÓN:   ", FONT_LABEL));
        pRight.add(new Phrase(now.format(TS_DISPLAY) + "\n", FONT_BODY));
        pRight.add(new Phrase("AMBIENTE:   ", FONT_LABEL));
        pRight.add(new Phrase("PRODUCCIÓN\n", FONT_BODY));
        pRight.add(new Phrase("EMISIÓN:   ", FONT_LABEL));
        pRight.add(new Phrase("NORMAL\n\n", FONT_BODY));
        pRight.add(new Phrase("CLAVE DE ACCESO / CÓDIGO", FONT_LABEL));
        rightCell.addElement(pRight);

        PdfContentByte cb = writer.getDirectContent();
        Barcode128 barcode = new Barcode128();
        barcode.setCode(accessKey);
        barcode.setCodeType(Barcode128.CODE128);
        barcode.setBarHeight(28f);
        barcode.setX(0.75f);
        Image barcodeImage = barcode.createImageWithBarcode(cb, INK_BLACK, INK_BLACK);
        barcodeImage.scaleToFit(220f, 38f);
        barcodeImage.setAlignment(Element.ALIGN_CENTER);
        barcodeImage.setSpacingBefore(4f);
        rightCell.addElement(barcodeImage);

        rightBox.addCell(rightCell);

        PdfPCell rightWrapperCell = new PdfPCell(rightBox);
        rightWrapperCell.setBorder(Rectangle.NO_BORDER);
        rightWrapperCell.setPadding(0f);
        wrapper.addCell(rightWrapperCell);

        document.add(wrapper);
    }

    private static void addCmykAccentStrip(Document document) throws DocumentException {
        PdfPTable strip = new PdfPTable(4);
        strip.setWidthPercentage(100f);
        strip.setSpacingAfter(8f);
        Color[] colors = {CYAN, MAGENTA, YELLOW, INK_BLACK};
        for (Color color : colors) {
            PdfPCell cell = new PdfPCell();
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setBackgroundColor(color);
            cell.setFixedHeight(3.5f);
            strip.addCell(cell);
        }
        document.add(strip);
    }

    private static void addMetadataBox(Document document, List<String[]> metaRows) throws DocumentException {
        PdfPTable table = new PdfPTable(new float[]{22f, 38f, 16f, 24f});
        table.setWidthPercentage(100f);
        table.setSpacingAfter(8f);

        for (int i = 0; i < metaRows.size(); i++) {
            String[] r = metaRows.get(i);
            int borderTop = (i == 0) ? Rectangle.TOP : 0;
            int borderBottom = (i == metaRows.size() - 1) ? Rectangle.BOTTOM : 0;

            table.addCell(makeMetaCell(r[0], FONT_LABEL, Rectangle.LEFT | borderTop | borderBottom));
            table.addCell(makeMetaCell(r[1], FONT_BODY, borderTop | borderBottom));
            table.addCell(makeMetaCell(r[2], FONT_LABEL, borderTop | borderBottom));
            table.addCell(makeMetaCell(r[3], FONT_BODY, Rectangle.RIGHT | borderTop | borderBottom));
        }
        document.add(table);
    }

    private static void addMainDataTable(
            Document document,
            List<String> headers,
            float[] columnWidths,
            int[] alignments,
            List<List<String>> rows) throws DocumentException {
        PdfPTable table = new PdfPTable(columnWidths);
        table.setWidthPercentage(100f);
        table.setHeaderRows(1);
        table.setSpacingAfter(10f);

        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, FONT_TABLE_HEADER));
            cell.setBackgroundColor(HEADER_BG);
            cell.setBorderColor(BORDER_COLOR);
            cell.setBorderWidth(0.6f);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(5f);
            table.addCell(cell);
        }

        if (rows.isEmpty()) {
            PdfPCell empty = new PdfPCell(new Phrase("No se encontraron registros para el período o criterio seleccionado.", FONT_TABLE_CELL));
            empty.setColspan(headers.size());
            empty.setHorizontalAlignment(Element.ALIGN_CENTER);
            empty.setPadding(10f);
            empty.setBorderColor(BORDER_COLOR);
            empty.setBorderWidth(0.5f);
            table.addCell(empty);
        } else {
            for (int r = 0; r < rows.size(); r++) {
                List<String> row = rows.get(r);
                Color bg = (r % 2 == 1) ? ALT_ROW_BG : Color.WHITE;
                for (int c = 0; c < headers.size(); c++) {
                    String val = c < row.size() ? safe(row.get(c)) : "";
                    PdfPCell cell = new PdfPCell(new Phrase(val, FONT_TABLE_CELL));
                    cell.setBackgroundColor(bg);
                    cell.setBorderColor(BORDER_COLOR);
                    cell.setBorderWidth(0.5f);
                    cell.setHorizontalAlignment(c < alignments.length ? alignments[c] : Element.ALIGN_LEFT);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setPadding(4.5f);
                    table.addCell(cell);
                }
            }
        }
        document.add(table);
    }

    private static void addBottomSummarySection(
            Document document,
            List<String[]> additionalInfo,
            String leftBottomTitle,
            List<String[]> leftBottomRows,
            List<String[]> summaryRows) throws DocumentException {
        PdfPTable bottom = new PdfPTable(new float[]{57f, 4f, 39f});
        bottom.setWidthPercentage(100f);

        PdfPTable leftColumn = new PdfPTable(1);
        leftColumn.setWidthPercentage(100f);

        PdfPTable infoTable = new PdfPTable(new float[]{34f, 66f});
        infoTable.setWidthPercentage(100f);
        PdfPCell infoHeader = new PdfPCell(new Phrase("Información Adicional", FONT_LABEL));
        infoHeader.setColspan(2);
        infoHeader.setBackgroundColor(HEADER_BG);
        infoHeader.setBorderColor(BORDER_COLOR);
        infoHeader.setBorderWidth(0.6f);
        infoHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
        infoHeader.setPadding(4.5f);
        infoTable.addCell(infoHeader);

        for (String[] row : additionalInfo) {
            infoTable.addCell(makeBoxedCell(row[0], FONT_LABEL, Element.ALIGN_LEFT, Color.WHITE));
            infoTable.addCell(makeBoxedCell(row[1], FONT_TABLE_CELL, Element.ALIGN_LEFT, Color.WHITE));
        }

        PdfPCell infoContainer = new PdfPCell(infoTable);
        infoContainer.setBorder(Rectangle.NO_BORDER);
        infoContainer.setPaddingBottom(8f);
        leftColumn.addCell(infoContainer);

        PdfPTable breakdownTable = new PdfPTable(new float[]{68f, 32f});
        breakdownTable.setWidthPercentage(100f);
        PdfPCell brTitle = new PdfPCell(new Phrase(leftBottomTitle, FONT_LABEL));
        brTitle.setBackgroundColor(HEADER_BG);
        brTitle.setBorderColor(BORDER_COLOR);
        brTitle.setBorderWidth(0.6f);
        brTitle.setHorizontalAlignment(Element.ALIGN_CENTER);
        brTitle.setPadding(4.5f);
        breakdownTable.addCell(brTitle);

        PdfPCell brValTitle = new PdfPCell(new Phrase("Valor / Detalle", FONT_LABEL));
        brValTitle.setBackgroundColor(HEADER_BG);
        brValTitle.setBorderColor(BORDER_COLOR);
        brValTitle.setBorderWidth(0.6f);
        brValTitle.setHorizontalAlignment(Element.ALIGN_CENTER);
        brValTitle.setPadding(4.5f);
        breakdownTable.addCell(brValTitle);

        for (String[] row : leftBottomRows) {
            breakdownTable.addCell(makeBoxedCell(row[0], FONT_TABLE_CELL, Element.ALIGN_LEFT, Color.WHITE));
            breakdownTable.addCell(makeBoxedCell(row[1], FONT_TABLE_CELL, Element.ALIGN_RIGHT, Color.WHITE));
        }

        PdfPCell brContainer = new PdfPCell(breakdownTable);
        brContainer.setBorder(Rectangle.NO_BORDER);
        brContainer.setPadding(0f);
        leftColumn.addCell(brContainer);

        PdfPCell leftWrap = new PdfPCell(leftColumn);
        leftWrap.setBorder(Rectangle.NO_BORDER);
        leftWrap.setPadding(0f);
        bottom.addCell(leftWrap);

        PdfPCell gap = new PdfPCell();
        gap.setBorder(Rectangle.NO_BORDER);
        bottom.addCell(gap);

        PdfPTable totalsTable = new PdfPTable(new float[]{62f, 38f});
        totalsTable.setWidthPercentage(100f);
        for (int i = 0; i < summaryRows.size(); i++) {
            String[] row = summaryRows.get(i);
            boolean isLast = (i == summaryRows.size() - 1);
            Font f = isLast ? FONT_TOTAL_BOLD : FONT_TABLE_CELL;
            Color bg = isLast ? HEADER_BG : Color.WHITE;
            totalsTable.addCell(makeBoxedCell(row[0], isLast ? FONT_TOTAL_BOLD : FONT_LABEL, Element.ALIGN_LEFT, bg));
            totalsTable.addCell(makeBoxedCell(row[1], f, Element.ALIGN_RIGHT, bg));
        }

        PdfPCell rightWrap = new PdfPCell(totalsTable);
        rightWrap.setBorder(Rectangle.NO_BORDER);
        rightWrap.setPadding(0f);
        bottom.addCell(rightWrap);

        document.add(bottom);
    }

    private static void addPairRow(PdfPTable table, String label, String value, int borderMask, boolean boldValue) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, FONT_LABEL));
        c1.setBorder(borderMask & (Rectangle.LEFT | Rectangle.BOTTOM | Rectangle.TOP));
        c1.setBorderColor(BORDER_COLOR);
        c1.setBorderWidth(0.75f);
        c1.setPadding(4.5f);
        table.addCell(c1);

        PdfPCell c2 = new PdfPCell(new Phrase(value, boldValue ? FONT_LABEL : FONT_SMALL));
        c2.setBorder(borderMask & (Rectangle.RIGHT | Rectangle.BOTTOM | Rectangle.TOP));
        c2.setBorderColor(BORDER_COLOR);
        c2.setBorderWidth(0.75f);
        c2.setPadding(4.5f);
        table.addCell(c2);
    }

    private static PdfPCell makeMetaCell(String text, Font font, int border) {
        PdfPCell cell = new PdfPCell(new Phrase(safe(text), font));
        cell.setBorder(border);
        cell.setBorderColor(BORDER_COLOR);
        cell.setBorderWidth(0.7f);
        cell.setPadding(4.5f);
        return cell;
    }

    private static PdfPCell makeBoxedCell(String text, Font font, int alignment, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(safe(text), font));
        cell.setBorder(Rectangle.BOX);
        cell.setBorderColor(BORDER_COLOR);
        cell.setBorderWidth(0.55f);
        cell.setHorizontalAlignment(alignment);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(bg);
        cell.setPadding(4.5f);
        return cell;
    }

    private static Image loadLogoImage() {
        try (InputStream is = PdfReportGenerator.class.getResourceAsStream("/images/logo_imprenta.png")) {
            if (is == null) {
                return null;
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int read;
            while ((read = is.read(chunk)) != -1) {
                buffer.write(chunk, 0, read);
            }
            return Image.getInstance(buffer.toByteArray());
        } catch (Exception ex) {
            return null;
        }
    }

    private static String buildAccessKey(LocalDateTime now, String docNumber) {
        String datePart = now.format(KEY_DATE);
        String digits = digitsOrPad(docNumber);
        String raw = datePart + "01" + ISSUER_RUC + "2" + "001100" + digits + "123456781";
        if (raw.length() > 49) {
            return raw.substring(0, 49);
        }
        return String.format("%-49s", raw).replace(' ', '0');
    }

    private static String digitsOrPad(String text) {
        String digits = text == null ? "" : text.replaceAll("\\D+", "");
        if (digits.isEmpty()) {
            digits = "1";
        }
        if (digits.length() > 9) {
            return digits.substring(digits.length() - 9);
        }
        return String.format("%09d", Long.parseLong(digits));
    }

    private static String formatRange(String startDate, String endDate) {
        if ((startDate == null || startDate.isBlank()) && (endDate == null || endDate.isBlank())) {
            return "Histórico completo";
        }
        return safeOrDefault(startDate, "-") + " a " + safeOrDefault(endDate, "-");
    }

    private static String money(double amount) {
        return String.format(Locale.US, "$%.2f", MoneyUtils.round(amount));
    }

    private static String safe(String text) {
        return text == null ? "" : text;
    }

    private static String safeOrDefault(String text, String fallback) {
        return (text == null || text.isBlank()) ? fallback : text.trim();
    }
}
