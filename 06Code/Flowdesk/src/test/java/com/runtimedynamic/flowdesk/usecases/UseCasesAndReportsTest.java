package com.runtimedynamic.flowdesk.usecases;

import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.controller.ReportController;
import com.runtimedynamic.flowdesk.controller.ReportController.PeriodFinancialSummary;
import com.runtimedynamic.flowdesk.dao.MovementDAO;
import com.runtimedynamic.flowdesk.dao.OrderDAO;
import com.runtimedynamic.flowdesk.model.OrderPayment;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.PdfReportGenerator;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pruebas JUnit de casos de uso de tablero, ciclo de estados y reportes financieros (US003, US005, US006 / SRS).
 */
public class UseCasesAndReportsTest {

    @Test
    @DisplayName("US003 & US006: Flujo completo de estados de orden y conteos del tablero")
    void orderStatusWorkflowAndDashboardCounts() {
        OrderDAO orderDao = new OrderDAO(true);
        MovementController movementController = new MovementController(new MovementDAO(true));
        OrderController orderController = new OrderController(orderDao, movementController);

        orderController.create("WO-301", "Cliente A", "Tarjetas", "1", "30.00", "30.00", "Pendiente", "2026-12-10");
        orderController.create("WO-302", "Cliente B", "Folletos", "1", "50.00", "0.00", "Aprobado", "2026-12-10");

        // Transiciones progresivas de estado
        assertEquals("APPROVED", orderController.updateStatus("WO-301", "Aprobado", false).getStatus());
        assertEquals("IN_PROGRESS", orderController.updateStatus("WO-301", "En proceso", false).getStatus());
        assertEquals("COMPLETED", orderController.updateStatus("WO-301", "Finalizado", false).getStatus());

        // Entrega bloqueada si tiene saldo y no autoriza crédito
        assertThrows(IllegalArgumentException.class, () ->
                orderController.updateStatus("WO-301", "Entregado", false));

        // Entrega permitida al autorizar crédito o saldar el total
        WorkOrder deliveredCredit = orderController.updateStatus("WO-301", "Entregado", true);
        assertEquals("DELIVERED", deliveredCredit.getStatus());
        assertEquals("DELIVERED", orderController.updateStatus("WO-302", "Entregado", false).getStatus());

        Map<String, Integer> counts = orderController.countByStatus();
        assertEquals(2, counts.get("DELIVERED"));
        assertEquals(0, counts.get("WAITING"));
        assertEquals(80.00, orderController.getTotalBilled(), 0.001);
        assertEquals(30.00, orderController.getTotalPendingBalance(), 0.001);
    }

    @Test
    @DisplayName("US005 / SRS-Reportes: Totales automáticos por período y generación de PDFs válidos")
    void periodTotalsAndPdfReportGeneration(@TempDir Path tempDir) throws Exception {
        OrderDAO orderDao = new OrderDAO(true);
        MovementController movementController = new MovementController(new MovementDAO(true));
        OrderController orderController = new OrderController(orderDao, movementController);
        ReportController reportController = new ReportController(orderController, movementController);

        orderController.create("WO-401", "Cliente Diario", "Sellos", "2", "20.00", "15.00", "En proceso", "2026-12-10");
        orderController.create("WO-402", "Cliente Mensual", "Volantes", "1", "60.00", "0.00", "Entregado", "2026-12-02");
        movementController.create("CM-401", "Egreso", "18.00", "Efectivo", "Insumos oficina", "2026-12-10");

        LocalDate ref = LocalDate.of(2026, 12, 10);
        PeriodFinancialSummary monthly = reportController.calculateForPeriod("Mensual", ref);
        assertEquals(100.00, monthly.billed(), 0.001);
        assertEquals(15.00, monthly.pendingBalance(), 0.001);
        assertEquals(85.00, monthly.income(), 0.001);
        assertEquals(18.00, monthly.expense(), 0.001);
        assertEquals(67.00, monthly.balance(), 0.001);

        Path combinedPdf = tempDir.resolve("reporte_combinado_usecases.pdf");
        PdfReportGenerator.exportCombinedReportPdf(
                monthly.orders(),
                monthly.movements(),
                "Mensual",
                monthly.startDate().toString(),
                monthly.endDate().toString(),
                "Administrador · admin",
                combinedPdf);

        assertTrue(Files.exists(combinedPdf));
        byte[] pdfBytes = Files.readAllBytes(combinedPdf);
        assertTrue(pdfBytes.length > 1000);
        assertEquals("%PDF-", new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII));
    }

    @Test
    @DisplayName("Validación de negocio: Abonos del cliente actualizan saldo e impiden totales menores a lo pagado")
    void customerPaymentsUpdateBalanceAndPreventInvalidEdits() {
        OrderDAO orderDao = new OrderDAO(true);
        MovementController movementController = new MovementController(new MovementDAO(true));
        OrderController orderController = new OrderController(orderDao, movementController);

        orderController.create("WO-501", "Cliente Abono", "Lonas", "2", "60.00", "120.00", "Pendiente", "2026-12-10");

        OrderPayment first = orderController.registerPayment("WO-501", "40.00", "Efectivo", "2026-12-10");
        assertEquals("PAY-WO-501-01", first.getPaymentId());
        assertEquals(80.00, orderDao.findById("WO-501").getBalance(), 0.001);

        OrderPayment second = orderController.registerPayment("WO-501", "35.00", "Transferencia", "2026-12-10");
        assertEquals("PAY-WO-501-02", second.getPaymentId());
        WorkOrder afterPayments = orderDao.findById("WO-501");
        assertEquals(45.00, afterPayments.getBalance(), 0.001);
        assertEquals(75.00, afterPayments.getPaidAmount(), 0.001);
        assertEquals(75.00, movementController.getTotalIncome(), 0.001);

        // No se puede rebajar el total por debajo de los $75.00 ya abonados
        assertThrows(IllegalArgumentException.class, () ->
                orderController.update("WO-501", "Cliente Abono", "Lonas", "1", "60.00", "0.00", "En proceso", "2026-12-10"));

        // Liquidar saldo pendiente y entregar
        orderController.registerPayment("WO-501", "45.00", "Efectivo", "2026-12-10");
        assertEquals(0.00, orderDao.findById("WO-501").getBalance(), 0.001);
        assertEquals("DELIVERED", orderController.updateStatus("WO-501", "Entregado", false).getStatus());
    }

    @Test
    @DisplayName("Validación de negocio: Cambio de estado a En proceso / Entregado rechaza estados inválidos y saldos")
    void statusTransitionsValidateUnrecognizedAndPendingBalance() {
        OrderDAO orderDao = new OrderDAO(true);
        MovementController movementController = new MovementController(new MovementDAO(true));
        OrderController orderController = new OrderController(orderDao, movementController);

        orderController.create("WO-502", "Cliente Estado", "Tarjetas", "1", "50.00", "20.00", "Pendiente", "2026-12-10");

        assertEquals("IN_PROGRESS", orderController.updateStatus("WO-502", "En proceso", false).getStatus());
        assertThrows(IllegalArgumentException.class, () ->
                orderController.updateStatus("WO-502", "Estado Inexistente", false));
        assertThrows(IllegalArgumentException.class, () ->
                orderController.updateStatus("WO-502", "Entregado", false));

        orderController.registerPayment("WO-502", "20.00", "Efectivo", "2026-12-10");
        assertEquals("DELIVERED", orderController.updateStatus("WO-502", "Entregado", false).getStatus());
    }

    @Test
    @DisplayName("US006: La tabla de la vista previa se ordena por la columna seleccionada")
    void previewTableSortsByClickedColumn() {
        String html = PdfReportGenerator.buildTablePreviewHtml(
                "Reporte Ordenable",
                "Prueba de ordenamiento",
                List.of("ID", "Total", "Fecha"),
                List.of(
                        List.of("B", "$20.00", "02/12/2026"),
                        List.of("A", "$3.00", "01/12/2026")),
                List.of());

        String byTotal = PdfReportGenerator.sortTablePreviewHtml(html, 1, true);
        assertTrue(byTotal.indexOf("$3.00") < byTotal.indexOf("$20.00"));

        String byTotalDesc = PdfReportGenerator.sortTablePreviewHtml(byTotal, 1, false);
        assertTrue(byTotalDesc.indexOf("$20.00") < byTotalDesc.indexOf("$3.00"));

        String byDate = PdfReportGenerator.sortTablePreviewHtml(byTotalDesc, 2, true);
        assertTrue(byDate.indexOf("01/12/2026") < byDate.indexOf("02/12/2026"));
        assertTrue(byDate.contains("Fecha ▲"));
        assertFalse(byDate.contains("Total ▼"));
    }

    @Test
    @DisplayName("Validación de negocio: Generación PDF, HTML y CSV excluye columna de acciones")
    void pdfAndCsvGenerationExcludeActionColumns(@TempDir Path tempDir) throws Exception {
        DefaultTableModel modelWithActions = new DefaultTableModel(
                new Object[][]{{"WO-601", "Cliente Demo", "$100.00", "Vista Previa · PDF"}},
                new String[]{"ID", "Cliente", "Total", "Acciones"}
        );
        JTable table = new JTable(modelWithActions);

        String previewHtml = PdfReportGenerator.buildJTablePreviewHtml(
                "Reporte Validado",
                "Periodo de prueba",
                table,
                List.<String[]>of(new String[]{"TOTAL", "$100.00"}));
        assertTrue(previewHtml.contains("WO-601"));
        assertTrue(previewHtml.contains("Cliente Demo"));
        assertFalse(previewHtml.contains("Acciones"));
        assertFalse(previewHtml.contains("Vista Previa · PDF"));

        Path csvFile = tempDir.resolve("reporte_validado.csv");
        PdfReportGenerator.exportJTableCsv(table, csvFile);
        String csvContent = Files.readString(csvFile, StandardCharsets.UTF_8);
        assertTrue(csvContent.startsWith("\"ID\",\"Cliente\",\"Total\"\n"));
        assertFalse(csvContent.contains("Acciones"));
        assertFalse(csvContent.contains("Vista Previa · PDF"));

        Path pdfFile = tempDir.resolve("reporte_validado.pdf");
        PdfReportGenerator.exportJTableToPdfPath(
                table,
                "Reporte Validado",
                "Personalizado",
                "2026-12-01",
                "2026-12-10",
                List.<String[]>of(new String[]{"REGISTROS", "1"}),
                pdfFile);
        assertTrue(Files.exists(pdfFile));
        byte[] bytes = Files.readAllBytes(pdfFile);
        assertTrue(bytes.length > 1000);
        assertEquals("%PDF-", new String(bytes, 0, 5, StandardCharsets.US_ASCII));

        JTable onlyActionTable = new JTable(new DefaultTableModel(
                new Object[][]{{"Ver"}},
                new String[]{"Acciones"}
        ));
        assertThrows(IllegalArgumentException.class, () -> PdfReportGenerator.buildJTableCsv(onlyActionTable));
        assertThrows(IllegalArgumentException.class, () ->
                PdfReportGenerator.exportJTableToPdfPath(onlyActionTable, "Vacío", "Hoy", "2026-12-10", "2026-12-10", List.of(), pdfFile));
    }
}
