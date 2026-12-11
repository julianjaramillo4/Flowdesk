package com.runtimedynamic.flowdesk.usecases;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CategoryController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.controller.UserController;
import com.runtimedynamic.flowdesk.dao.AuditLogDAO;
import com.runtimedynamic.flowdesk.dao.CashRegisterDAO;
import com.runtimedynamic.flowdesk.dao.MovementDAO;
import com.runtimedynamic.flowdesk.dao.OrderDAO;
import com.runtimedynamic.flowdesk.dao.OrderDetailDAO;
import com.runtimedynamic.flowdesk.dao.OrderPaymentDAO;
import com.runtimedynamic.flowdesk.dao.QuoteDAO;
import com.runtimedynamic.flowdesk.dao.ReportHistoryDAO;
import com.runtimedynamic.flowdesk.dao.UserDAO;
import com.runtimedynamic.flowdesk.model.AuditLog;
import com.runtimedynamic.flowdesk.model.CashMovement;
import com.runtimedynamic.flowdesk.model.CashRegister;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import com.runtimedynamic.flowdesk.model.Category;
import com.runtimedynamic.flowdesk.model.Customer;
import com.runtimedynamic.flowdesk.model.OrderDetail;
import com.runtimedynamic.flowdesk.model.OrderPayment;
import com.runtimedynamic.flowdesk.model.Quote;
import com.runtimedynamic.flowdesk.model.ReportRecord;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.PasswordEncryptor;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas JUnit de operaciones CRUD e integridad referencial (US001, US002, US004, US008 / SRS).
 */
public class CrudOperationsTest {

    @Test
    @DisplayName("US001 / UC-Clientes: CRUD completo y reglas de integridad")
    void customerCrudAndIntegrityLifecycle() {
        InMemoryGenericDAO<Customer> customerDao = new InMemoryGenericDAO<>(Customer::getCustomerId);
        OrderDAO orderDao = new OrderDAO(true);
        CustomerController controller = new CustomerController(customerDao, orderDao);

        // Create
        controller.create("C-001", "Imprenta Andina", "0987654321", "1710034065", "Av. Interoceánica Km 15", "1994-05-12");
        controller.create("C-002", "Estudio Creativo", "0991122334", "1710034065001", "Tumbaco Centro", "");
        assertEquals(2, controller.findAll().size());

        // Read & Search
        Customer found = customerDao.findById("C-001");
        assertNotNull(found);
        assertEquals("Imprenta Andina", found.getName());
        assertEquals(1, controller.search("Andina").size());
        assertEquals(1, controller.search("1710034065001").size());

        // Update
        controller.update("C-001", "Imprenta Andina S.A.", "0987654322", "1710034065", "Tumbaco Parque Central", "1994-05-12");
        Customer updated = customerDao.findById("C-001");
        assertEquals("Imprenta Andina S.A.", updated.getName());
        assertEquals("0987654322", updated.getPhone());

        // Delete protegido si tiene orden asociada
        orderDao.create(new WorkOrder("WO-010", "Imprenta Andina S.A.", "Volantes", 1, 25.00, 25.00, 25.00, "WAITING", "2026-12-10"));
        assertThrows(IllegalArgumentException.class, () -> controller.delete("C-001"));

        // Delete exitoso cuando no tiene órdenes asociadas
        assertTrue(controller.delete("C-002"));
        assertNull(customerDao.findById("C-002"));
        assertEquals(1, controller.findAll().size());
    }

    @Test
    @DisplayName("US004 / UC-Catálogo: CRUD completo de categorías, productos y servicios")
    void categoryAndCatalogCrudLifecycle() {
        InMemoryGenericDAO<Category> categoryDao = new InMemoryGenericDAO<>(Category::getCategoryId);
        InMemoryGenericDAO<CatalogItem> catalogDao = new InMemoryGenericDAO<>(CatalogItem::getId);
        CategoryController categoryController = new CategoryController(categoryDao, catalogDao);
        CatalogController catalogController = new CatalogController(catalogDao);

        // Create Categoría + Ítems
        categoryController.create("CAT-001", "Papelería", "Tarjetas, hojas y sobres");
        categoryController.create("CAT-002", "Diseño", "Servicios de diseño gráfico");
        catalogController.create("IT-001", "Tarjetas Mate", "Couche 300g", "18.00", "Producto", "Papelería");
        catalogController.create("IT-002", "Arte Publicitario", "Diseño profesional", "25.00", "Servicio", "Diseño");

        assertEquals(2, categoryController.findAll().size());
        assertEquals(2, catalogController.findAll().size());

        // Update Categoría & Ítem
        categoryController.update("CAT-002", "Diseño Creativo", "Identidad y arte final");
        assertEquals("Diseño Creativo", categoryDao.findById("CAT-002").getName());

        catalogController.update("IT-001", "Tarjetas Mate Premium", "Couche 350g plastificado", "22.50", "Producto", "Papelería");
        CatalogItem updatedItem = catalogDao.findById("IT-001");
        assertEquals("Tarjetas Mate Premium", updatedItem.getName());
        assertEquals(22.50, updatedItem.getPrice(), 0.001);
        assertEquals(1, catalogController.search("Premium").size());

        // Delete protegido si hay productos asociados
        assertThrows(IllegalArgumentException.class, () -> categoryController.delete("CAT-001"));

        // Delete ítem y luego categoría libre
        assertTrue(catalogController.delete("IT-001"));
        assertTrue(categoryController.delete("CAT-001"));
        assertNull(catalogDao.findById("IT-001"));
        assertNull(categoryDao.findById("CAT-001"));
    }

    @Test
    @DisplayName("US002 / UC-Órdenes: CRUD completo con múltiples detalles y eliminación controlada")
    void workOrderCrudLifecycle() {
        OrderDAO orderDao = new OrderDAO(true);
        MovementController movementController = new MovementController(new MovementDAO(true));
        OrderController orderController = new OrderController(orderDao, movementController);

        List<OrderDetail> initialDetails = List.of(
                orderController.buildOrderDetail("Facturas SRI", "Bloc x 100", "2", "14.50"),
                orderController.buildOrderDetail("Sellos", "Automático", "1", "12.00"));
        orderController.createWithDetails("WO-001", "Comercial Norte", initialDetails, "", "Pendiente", "2026-12-10", "Efectivo");

        WorkOrder created = orderController.findById("WO-001");
        assertNotNull(created);
        assertEquals(41.00, created.getTotal(), 0.001);
        assertEquals(41.00, created.getBalance(), 0.001);

        // Update detalles y saldo
        List<OrderDetail> editedDetails = List.of(
                orderController.buildOrderDetail("Facturas SRI", "Bloc x 100", "3", "14.50"));
        orderController.updateWithDetails("WO-001", "Comercial Norte", editedDetails, "20.00", "En proceso", "2026-12-10", false);

        WorkOrder updated = orderController.findById("WO-001");
        assertEquals(43.50, updated.getTotal(), 0.001);
        assertEquals(20.00, updated.getBalance(), 0.001);
        assertEquals("IN_PROGRESS", updated.getStatus());

        // Delete
        assertTrue(orderController.delete("WO-001"));
        assertNull(orderController.findById("WO-001"));
    }

    @Test
    @DisplayName("US008 / UC-Usuarios: CRUD de cuentas, encriptación y protección de último administrador")
    void userCrudAndAdminProtection() {
        UserDAO userDao = new UserDAO(true);
        UserController userController = new UserController(userDao);

        userController.create("US-001", "admin_main", "Admin123!", "Administrador");
        userController.create("US-002", "cajero_tarde", "Caja2026", "Cajero");
        assertEquals(2, userController.findAll().size());

        // No se puede eliminar el único administrador
        assertThrows(IllegalArgumentException.class, () -> userController.delete("US-001"));

        // Actualización manteniendo o cambiando contraseña
        userController.update("US-002", "cajero_noche", "NuevaPass1", "Gerente");
        User updatedCashier = userDao.findById("US-002");
        assertEquals("cajero_noche", updatedCashier.getUsername());
        assertEquals("MANAGER", updatedCashier.getRole());

        // Búsqueda y eliminación
        assertEquals(1, userController.search("noche").size());
        assertTrue(userController.delete("US-002"));
        assertNull(userDao.findById("US-002"));

        // Verificar que la contraseña se encripta al almacenar
        assertTrue(PasswordEncryptor.isEncrypted(PasswordEncryptor.encrypt("secreto")));
        AuthController.logout();
        assertFalse(AuthController.canManageUsers());
    }

    @Test
    @DisplayName("Colecciones MongoDB estructuradas: CRUD en memoria para DAOs complementarios")
    void structuredCollectionDaosCrud() {
        OrderDetailDAO detailDao = new OrderDetailDAO(true);
        OrderDetail detail = new OrderDetail("WO-10-D01", "WO-10", "Lona", "2x1m", 2, 18.00);
        detailDao.create(detail);
        assertEquals(36.00, detailDao.findById("WO-10-D01").calculateSubtotal(), 0.001);
        detail.setQuantity(3);
        detailDao.update(detail);
        assertEquals(54.00, detailDao.findById("WO-10-D01").calculateSubtotal(), 0.001);
        assertTrue(detailDao.delete("WO-10-D01"));

        OrderPaymentDAO paymentDao = new OrderPaymentDAO(true);
        OrderPayment payment = new OrderPayment("PAY-10", "WO-10", 25.00, "CASH", "2026-12-10");
        paymentDao.create(payment);
        payment.setAmount(30.00);
        paymentDao.update(payment);
        assertEquals(30.00, paymentDao.findById("PAY-10").getAmount(), 0.001);
        assertTrue(paymentDao.delete("PAY-10"));

        CashRegisterDAO registerDao = new CashRegisterDAO(true);
        CashRegister register = new CashRegister("CR-001", "2026-12-10", 150.00, 45.00, "admin", "Cierre");
        registerDao.create(register);
        assertEquals(105.00, registerDao.findById("CR-001").getBalance(), 0.001);
        register.setExpenses(50.00);
        registerDao.update(register);
        assertEquals(100.00, registerDao.findById("CR-001").getBalance(), 0.001);
        assertTrue(registerDao.delete("CR-001"));

        QuoteDAO quoteDao = new QuoteDAO(true);
        Quote quote = new Quote("PRO-001", "Cliente X", 15, 0.0, true, 100.00, 0.0, 15.00, 115.00, "Nota", "2026-12-10", List.of());
        quoteDao.create(quote);
        assertEquals(115.00, quoteDao.findById("PRO-001").getTotal(), 0.001);
        assertTrue(quoteDao.delete("PRO-001"));

        ReportHistoryDAO reportDao = new ReportHistoryDAO(true);
        ReportRecord record = new ReportRecord("REP-001", "Caja", "Diario", "2026-12-10", "2026-12-10", "admin", "2026-12-10 20:00:00", "caja.pdf", 4);
        reportDao.create(record);
        assertEquals(4, reportDao.findById("REP-001").getRecordCount());
        assertTrue(reportDao.delete("REP-001"));

        AuditLogDAO auditDao = new AuditLogDAO(true);
        AuditLog log = auditDao.record("admin", "ADMIN", "UPDATE", "ORDERS", "Actualización WO-10");
        assertNotNull(auditDao.findById(log.getLogId()));
        assertTrue(auditDao.delete(log.getLogId()));
    }
}
