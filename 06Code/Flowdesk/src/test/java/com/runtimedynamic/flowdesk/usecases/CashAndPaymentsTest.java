package com.runtimedynamic.flowdesk.usecases;

import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.dao.MovementDAO;
import com.runtimedynamic.flowdesk.dao.OrderDAO;
import com.runtimedynamic.flowdesk.model.CashMovement;
import com.runtimedynamic.flowdesk.model.CashRegister;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import com.runtimedynamic.flowdesk.model.OrderDetail;
import com.runtimedynamic.flowdesk.model.OrderPayment;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas JUnit de cálculos de caja, ingresos/egresos, abonos y precisión monetaria (US007, US009 / SRS).
 */
public class CashAndPaymentsTest {

    @Test
    @DisplayName("US007 / UC-Caja: CRUD de ingresos y egresos con validación de saldo suficiente")
    void cashMovementsCrudAndBalanceValidation() {
        MovementController movementController = new MovementController(new MovementDAO(true));

        movementController.create("CM-001", "Ingreso", "120.50", "Efectivo", "Fondo inicial", "2026-12-10");
        movementController.create("CM-002", "Ingreso", "79.50", "Transferencia", "Venta directa", "2026-12-10");
        movementController.create("CM-003", "Egreso", "45.25", "Efectivo", "Tinta CMYK", "2026-12-10");

        assertEquals(200.00, movementController.getTotalIncome(), 0.001);
        assertEquals(45.25, movementController.getTotalExpense(), 0.001);
        assertEquals(154.75, movementController.getCashBalance(), 0.001);

        // No permite egreso superior al saldo disponible
        assertThrows(IllegalArgumentException.class, () ->
                movementController.create("CM-004", "Egreso", "155.00", "Efectivo", "Exceso", "2026-12-10"));

        // Actualización de egreso recalculando disponibilidad sin duplicar el monto anterior
        movementController.update("CM-003", "Egreso", "100.00", "Efectivo", "Tinta y papel", "2026-12-10");
        assertEquals(100.00, movementController.getCashBalance(), 0.001);

        // No permite actualizar un egreso por encima del saldo disponible
        assertThrows(IllegalArgumentException.class, () ->
                movementController.update("CM-003", "Egreso", "201.00", "Efectivo", "Exceso", "2026-12-10"));

        // Eliminación de movimiento actualiza el balance al instante
        assertTrue(movementController.delete("CM-003"));
        assertEquals(200.00, movementController.getCashBalance(), 0.001);
    }

    @Test
    @DisplayName("US009 / UC-Pagos: Abonos parciales, pago total y sincronización automática en caja")
    void orderPaymentsAndCashIncomeSynchronization() {
        OrderDAO orderDao = new OrderDAO(true);
        MovementController movementController = new MovementController(new MovementDAO(true));
        OrderController orderController = new OrderController(orderDao, movementController);

        List<OrderDetail> details = List.of(
                new OrderDetail("Gigantografía", 3, 25.00),
                new OrderDetail("Instalación", 1, 25.00));
        // Total = $100.00, abono inicial = $20.00 (saldo $80.00)
        orderController.createWithDetails("WO-201", "Ferretería Central", details, "80.00", "Aprobado", "2026-12-10", "Efectivo");

        WorkOrder order = orderController.findById("WO-201");
        assertEquals(100.00, order.getTotal(), 0.001);
        assertEquals(80.00, order.getBalance(), 0.001);
        assertEquals(20.00, order.getPaidAmount(), 0.001);
        assertEquals(20.00, movementController.getCashBalance(), 0.001);

        // Segundo abono parcial de $35.00 por transferencia
        OrderPayment secondPayment = orderController.registerPayment("WO-201", "35.00", "Transferencia", "2026-12-10");
        order = orderController.findById("WO-201");
        assertEquals(45.00, order.getBalance(), 0.001);
        assertEquals(55.00, order.getPaidAmount(), 0.001);
        assertEquals(55.00, movementController.getCashBalance(), 0.001);
        assertTrue(movementController.existsByPaymentId(secondPayment.getPaymentId()));

        // Rechazo de sobrepago
        assertThrows(IllegalArgumentException.class, () ->
                orderController.registerPayment("WO-201", "46.00", "Efectivo", "2026-12-10"));

        // Liquidación total del saldo restante
        orderController.registerPayment("WO-201", "45.00", "Tarjeta", "2026-12-10");
        order = orderController.findById("WO-201");
        assertEquals(0.00, order.getBalance(), 0.001);
        assertEquals(100.00, order.getPaidAmount(), 0.001);
        assertEquals(100.00, movementController.getCashBalance(), 0.001);
        assertEquals(3, order.getPayments().size());
        assertEquals(3, movementController.findAll().size());

        // Orden saldada no admite nuevos abonos
        assertThrows(IllegalArgumentException.class, () ->
                orderController.registerPayment("WO-201", "1.00", "Efectivo", "2026-12-10"));
    }

    @Test
    @DisplayName("SRS-Cálculos: Precisión decimal BigDecimal, descuentos por volumen y arqueo CashRegister")
    void monetaryPrecisionVolumeDiscountsAndCashRegister() {
        assertEquals(0.30, MoneyUtils.add(0.10, 0.20), 0.0001);
        assertEquals(19.98, MoneyUtils.multiply(3, 6.66), 0.0001);
        assertEquals(85.00, MoneyUtils.applyDiscount(100.00, 15), 0.0001);

        InMemoryGenericDAO<CatalogItem> catalogDao = new InMemoryGenericDAO<>(CatalogItem::getId);
        CatalogController catalogController = new CatalogController(catalogDao);
        catalogController.create("IT-050", "Afiches A3", "Full color", "40.00", "Producto", "Material Publicitario");

        assertEquals(40.00, catalogController.calculateVolumeUnitPrice("Afiches A3", 2), 0.001);
        assertEquals(38.00, catalogController.calculateVolumeUnitPrice("Afiches A3", 5), 0.001);
        assertEquals(36.00, catalogController.calculateVolumeUnitPrice("Afiches A3", 12), 0.001);
        assertEquals(34.00, catalogController.calculateVolumeUnitPrice("Afiches A3", 25), 0.001);

        CashRegister cashRegister = new CashRegister("CR-010", "2026-12-10", 450.75, 125.25, "cajero1", "Arqueo turno");
        assertEquals(325.50, cashRegister.getBalance(), 0.001);
        cashRegister.setExpenses(500.00);
        assertEquals(-49.25, cashRegister.getBalance(), 0.001);
    }
}
