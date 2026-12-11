package com.runtimedynamic.flowdesk.usecases;

import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.controller.ReportController;
import com.runtimedynamic.flowdesk.controller.ReportController.PeriodFinancialSummary;
import com.runtimedynamic.flowdesk.dao.MovementDAO;
import com.runtimedynamic.flowdesk.dao.OrderDAO;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.PdfReportGenerator;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
}
