package com.runtimedynamic.flowdesk;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.controller.CatalogController;
import com.runtimedynamic.flowdesk.controller.CategoryController;
import com.runtimedynamic.flowdesk.controller.CustomerController;
import com.runtimedynamic.flowdesk.controller.MovementController;
import com.runtimedynamic.flowdesk.controller.OrderController;
import com.runtimedynamic.flowdesk.controller.ReportController;
import com.runtimedynamic.flowdesk.controller.ReportController.PeriodFinancialSummary;
import com.runtimedynamic.flowdesk.dao.AuditLogDAO;
import com.runtimedynamic.flowdesk.dao.CashRegisterDAO;
import com.runtimedynamic.flowdesk.dao.IGenericDAO;
import com.runtimedynamic.flowdesk.dao.MongoConnection;
import com.runtimedynamic.flowdesk.dao.MovementDAO;
import com.runtimedynamic.flowdesk.dao.OrderDAO;
import com.runtimedynamic.flowdesk.dao.OrderDetailDAO;
import com.runtimedynamic.flowdesk.dao.OrderPaymentDAO;
import com.runtimedynamic.flowdesk.dao.QuoteDAO;
import com.runtimedynamic.flowdesk.dao.ReportHistoryDAO;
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
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import com.runtimedynamic.flowdesk.utils.NavigationManager;
import com.runtimedynamic.flowdesk.utils.PasswordEncryptor;
import com.runtimedynamic.flowdesk.utils.PdfReportGenerator;
import com.runtimedynamic.flowdesk.utils.Validation;
import com.runtimedynamic.flowdesk.view.FrmCategories;
import com.runtimedynamic.flowdesk.view.FrmCustomers;
import com.runtimedynamic.flowdesk.view.FrmFlowdesk;
import com.runtimedynamic.flowdesk.view.FrmGenerateReport;
import com.runtimedynamic.flowdesk.view.FrmPayments;
import com.runtimedynamic.flowdesk.view.FrmQuoter;
import com.runtimedynamic.flowdesk.view.FrmUsers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class FlowdeskMvcTest {

    @Test
    void passwordEncryptorHashesAndMatches() {
        String encrypted = PasswordEncryptor.encrypt("admin123");
        assertTrue(PasswordEncryptor.isEncrypted(encrypted));
        assertNotEquals("admin123", encrypted);
        assertTrue(PasswordEncryptor.matches("admin123", encrypted));
        assertFalse(PasswordEncryptor.matches("wrongpass", encrypted));
    }

    @Test
    void rolePermissionsEnforceAccessRules() {
        AuthController.setCurrentUser(new User("U-001", "admin", "hash", "ADMIN"));
        assertTrue(AuthController.canManageUsers());
        assertTrue(AuthController.canDeleteRecords());
        assertTrue(AuthController.canAccessCash());
        assertTrue(AuthController.canAccessCustomers());
        assertTrue(AuthController.canAccessCategories());
        assertTrue(AuthController.canAccessProducts());
        assertTrue(AuthController.canAccessOrders());
        assertTrue(AuthController.canAccessReports());
        assertTrue(AuthController.canAccessGenerateReports());
        assertTrue(AuthController.getPermissionsSummary("ADMIN").contains("Acceso total"));

        AuthController.setCurrentUser(new User("U-002", "gerente1", "hash", "MANAGER"));
        assertFalse(AuthController.canManageUsers());
        assertTrue(AuthController.canDeleteRecords());
        assertTrue(AuthController.canAccessCash());
        assertFalse(AuthController.canAccessCustomers());
        assertFalse(AuthController.canAccessCategories());
        assertFalse(AuthController.canAccessProducts());
        assertFalse(AuthController.canAccessOrders());
        assertTrue(AuthController.canAccessReports());
        assertTrue(AuthController.canAccessGenerateReports());

        AuthController.setCurrentUser(new User("U-003", "cajero1", "hash", "CASHIER"));
        assertFalse(AuthController.canManageUsers());
        assertFalse(AuthController.canDeleteRecords());
        assertTrue(AuthController.canAccessCash());
        assertTrue(AuthController.canAccessCustomers());
        assertFalse(AuthController.canAccessCategories());
        assertTrue(AuthController.canAccessProducts());
        assertTrue(AuthController.canAccessOrders());
        assertFalse(AuthController.canAccessReports());
        assertTrue(AuthController.canAccessGenerateReports());

        AuthController.setCurrentUser(new User("U-004", "empleado1", "hash", "EMPLOYEE"));
        assertFalse(AuthController.canManageUsers());
        assertFalse(AuthController.canDeleteRecords());
        assertFalse(AuthController.canAccessCash());
        assertTrue(AuthController.canAccessCustomers());
        assertTrue(AuthController.canAccessCategories());
        assertTrue(AuthController.canAccessProducts());
        assertTrue(AuthController.canAccessOrders());
        assertFalse(AuthController.canAccessReports());
        assertTrue(AuthController.canAccessGenerateReports());

        AuthController.logout();
        assertFalse(AuthController.hasActiveSession());
        assertFalse(AuthController.canAccessOrders());
        assertFalse(AuthController.canAccessCash());
        assertFalse(AuthController.canAccessGenerateReports());
    }

    @Test
    void ca01MultiDetailOrderCalculatesExactTotal() {
        OrderDAO orderDAO = new OrderDAO(true);
        MovementController movementController = new MovementController(new MovementDAO(true));
        OrderController orderController = new OrderController(orderDAO, movementController);

        List<OrderDetail> details = List.of(
                new OrderDetail("Tarjetas de Presentación", 2, 15.00),
                new OrderDetail("Volantes A5", 1, 20.00));

        orderController.createWithDetails("WO-101", "Cliente Demo", details, "", "Pendiente", "2026-12-03", "Efectivo");

        WorkOrder saved = orderController.findById("WO-101");
        assertEquals(50.00, saved.getTotal(), 0.001);
        assertEquals(50.00, saved.getBalance(), 0.001);
        assertEquals(2, saved.getDetails().size());
    }

    @Test
    void ca02PartialPaymentReducesBalanceAndCreatesSingleCashIncome() {
        OrderDAO orderDAO = new OrderDAO(true);
        MovementController movementController = new MovementController(new MovementDAO(true));
        OrderController orderController = new OrderController(orderDAO, movementController);

        orderController.create("WO-102", "Imprenta Cliente", "Lona Publicitaria", "1", "100.00", "100.00", "Aprobado", "2026-12-03");
        OrderPayment payment = orderController.registerPayment("WO-102", "30.00", "Transferencia", "2026-12-03");

        WorkOrder updated = orderController.findById("WO-102");
        assertEquals(70.00, updated.getBalance(), 0.001);
        assertEquals(30.00, updated.getPaidAmount(), 0.001);
        assertEquals(1, movementController.findAll().size());
        assertEquals(payment.getPaymentId(), movementController.findAll().get(0).getReferencePaymentId());
        assertEquals("TRANSFER", movementController.findAll().get(0).getPaymentMethod());

        assertThrows(IllegalArgumentException.class, () ->
                orderController.registerPayment("WO-102", "80.00", "Efectivo", "2026-12-03"));
        assertThrows(IllegalArgumentException.class, () ->
                movementController.registerOrderPaymentIncome("WO-102", payment.getPaymentId(), 30.00, "TRANSFER", "Duplicado", "2026-12-03"));
    }

    @Test
    void ca03DeliveredWithDebtAndStrictDeliveryRule() {
        OrderDAO orderDAO = new OrderDAO(true);
        MovementController movementController = new MovementController(new MovementDAO(true));
        OrderController orderController = new OrderController(orderDAO, movementController);

        orderController.create("WO-103", "Cliente Crédito", "Sellos", "1", "100.00", "100.00", "En proceso", "2026-12-03");
        orderController.registerPayment("WO-103", "30.00", "Efectivo", "2026-12-03");

        assertThrows(IllegalArgumentException.class, () ->
                orderController.updateStatus("WO-103", "Entregado", false));

        WorkOrder deliveredOnCredit = orderController.updateStatus("WO-103", "Entregado", true);
        assertEquals("DELIVERED", deliveredOnCredit.getStatus());
        assertEquals(70.00, deliveredOnCredit.getBalance(), 0.001);
        assertEquals(1, orderController.findPendingDebtOrders().size());

        assertThrows(IllegalArgumentException.class, () -> orderController.delete("WO-103"));

        orderController.registerPayment("WO-103", "70.00", "Efectivo", "2026-12-03");
        assertTrue(orderController.findPendingDebtOrders().isEmpty());
    }

    @Test
    void ca04DateRangeMovementsAndBalanceCalculation() {
        MovementController movementController = new MovementController(new MovementDAO(true));
        movementController.create("CM-001", "Ingreso", "50.00", "Efectivo", "Venta mostrador", "2026-12-03");
        movementController.create("CM-002", "Egreso", "10.00", "Efectivo", "Compra papel", "2026-12-03");
        movementController.create("CM-003", "Ingreso", "200.00", "Transferencia", "Mes anterior", "2026-11-10");

        List<CashMovement> range = movementController.findByDateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        assertEquals(2, range.size());
        assertEquals(50.00, movementController.getTotalIncome(range), 0.001);
        assertEquals(10.00, movementController.getTotalExpense(range), 0.001);
        assertEquals(40.00, movementController.getBalance(range), 0.001);

        List<CashMovement> empty = movementController.findByDateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
        assertEquals(0.00, movementController.getBalance(empty), 0.001);

        assertThrows(IllegalArgumentException.class, () ->
                movementController.findByDateRange(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1)));
    }

    @Test
    void ca05AtomicRollbackWhenCashPersistenceFails() {
        OrderDAO orderDAO = new OrderDAO(true);
        IGenericDAO<CashMovement> failingMovementDAO = new IGenericDAO<>() {
            @Override
            public void create(CashMovement entity) {
                throw new RuntimeException("Fallo simulado de almacenamiento en caja");
            }

            @Override
            public List<CashMovement> findAll() {
                return new ArrayList<>();
            }

            @Override
            public CashMovement findById(String id) {
                return null;
            }

            @Override
            public void update(CashMovement entity) {
            }

            @Override
            public boolean delete(String id) {
                return false;
            }
        };
        MovementController movementController = new MovementController(failingMovementDAO);
        OrderController orderController = new OrderController(orderDAO, movementController);

        orderController.create("WO-105", "Cliente Atomic", "Brochure", "1", "100.00", "100.00", "Pendiente", "2026-12-03");

        assertThrows(RuntimeException.class, () ->
                orderController.registerPayment("WO-105", "40.00", "Efectivo", "2026-12-03"));

        WorkOrder afterFailure = orderController.findById("WO-105");
        assertEquals(100.00, afterFailure.getBalance(), 0.001);
        assertTrue(afterFailure.getPayments().isEmpty());
    }

    @Test
    void ecuadorianIdValidationAndCustomerDeletionIntegrity() {
        assertTrue(CustomerController.isValidEcuadorianId("1710034065"));
        assertTrue(CustomerController.isValidEcuadorianId("1710034065001"));
        assertTrue(CustomerController.isValidEcuadorianId("9999999999"));
        assertFalse(CustomerController.isValidEcuadorianId("1710034069"));
        assertFalse(CustomerController.isValidEcuadorianId("9910034065"));

        InMemoryDAO<Customer> customerDAO = new InMemoryDAO<>(Customer::getCustomerId);
        OrderDAO orderDAO = new OrderDAO(true);
        CustomerController customerController = new CustomerController(customerDAO, orderDAO);

        customerController.ensureFinalConsumer();
        assertThrows(IllegalArgumentException.class, () -> customerController.delete("C-CF"));

        customerController.create("C-001", "María Pérez", "0984281659", "1710034065", "Tumbaco", "1995-08-20");
        assertThrows(IllegalArgumentException.class, () ->
                customerController.create("C-002", "Duplicado", "0984281658", "1710034065", "Quito", ""));

        orderDAO.create(new WorkOrder("WO-200", "María Pérez", "Tarjetas", 1, 20.00, 20.00, 10.00, "WAITING", "2026-12-03"));
        assertThrows(IllegalArgumentException.class, () -> customerController.delete("C-001"));
    }

    @Test
    void volumeDiscountsCashExpenseLimitAndCategoryIntegrity() {
        InMemoryDAO<Category> categoryDAO = new InMemoryDAO<>(Category::getCategoryId);
        InMemoryDAO<CatalogItem> catalogDAO = new InMemoryDAO<>(CatalogItem::getId);
        CategoryController categoryController = new CategoryController(categoryDAO, catalogDAO);
        CatalogController catalogController = new CatalogController(catalogDAO);

        categoryController.create("CAT-001", "Impresión Digital", "Volantes y tarjetas");
        assertThrows(IllegalArgumentException.class, () ->
                categoryController.create("CAT-002", "Impresión Digital", "Duplicada"));

        catalogController.create("IT-001", "Tarjetas", "Full color", "20.00", "Producto", "Impresión Digital");
        assertThrows(IllegalArgumentException.class, () -> categoryController.delete("CAT-001"));

        assertEquals(20.00, catalogController.calculateVolumeUnitPrice("Tarjetas", 1), 0.001);
        assertEquals(19.00, catalogController.calculateVolumeUnitPrice("Tarjetas", 5), 0.001);
        assertEquals(18.00, catalogController.calculateVolumeUnitPrice("Tarjetas", 10), 0.001);
        assertEquals(17.00, catalogController.calculateVolumeUnitPrice("Tarjetas", 20), 0.001);

        MovementController movementController = new MovementController(new MovementDAO(true));
        movementController.create("CM-010", "Ingreso", "40.00", "Efectivo", "Base", "2026-12-03");
        assertThrows(IllegalArgumentException.class, () ->
                movementController.create("CM-011", "Egreso", "50.00", "Efectivo", "Sin fondos", "2026-12-03"));
    }

    @Test
    void dashboardStatusCountsAndFiltersMatchSameDataset() {
        OrderDAO orderDAO = new OrderDAO(true);
        MovementController movementController = new MovementController(new MovementDAO(true));
        OrderController orderController = new OrderController(orderDAO, movementController);

        orderController.create("WO-301", "A", "Item", "1", "10.00", "10.00", "En proceso", "2026-12-03");
        orderController.create("WO-302", "B", "Item", "1", "10.00", "10.00", "En proceso", "2026-12-03");
        orderController.create("WO-303", "C", "Item", "1", "10.00", "10.00", "En proceso", "2026-12-03");
        orderController.create("WO-304", "D", "Item", "1", "10.00", "0.00", "Entregado", "2026-12-03");

        Map<String, Integer> counts = orderController.countByStatus();
        assertEquals(3, counts.get("IN_PROGRESS"));
        assertEquals(3, orderController.findByStatus("En proceso").size());
        assertEquals(1, counts.get("DELIVERED"));
        assertEquals(1, movementController.findAll().size());
    }

    @Test
    void validationAndLabelsWorkCorrectly() {
        assertEquals("Pendiente", DisplayLabels.orderStatusToSpanish("WAITING"));
        assertEquals("Aprobado", DisplayLabels.orderStatusToSpanish("APPROVED"));
        assertEquals("En proceso", DisplayLabels.orderStatusToSpanish("IN_PROGRESS"));
        assertEquals("Finalizado", DisplayLabels.orderStatusToSpanish("COMPLETED"));
        assertEquals("Entregado", DisplayLabels.orderStatusToSpanish("DELIVERED"));
        assertEquals(10.50, Validation.requirePositiveDouble("10,50", "Precio"), 0.001);
        assertEquals(50.00, MoneyUtils.add(30.00, 20.00), 0.001);
    }

    @Test
    void periodRangeSupportsDailyWeeklyMonthlyAnnualAndCustomRange() {
        LocalDate ref = LocalDate.of(2026, 12, 3);
        LocalDate[] daily = MoneyUtils.resolvePeriodRange("Diario", ref);
        assertEquals(ref, daily[0]);
        assertEquals(ref, daily[1]);

        LocalDate[] weekly = MoneyUtils.resolvePeriodRange("Semanal", ref);
        assertEquals(LocalDate.of(2026, 11, 30), weekly[0]);
        assertEquals(LocalDate.of(2026, 12, 6), weekly[1]);

        LocalDate[] monthly = MoneyUtils.resolvePeriodRange("Mensual", ref);
        assertEquals(LocalDate.of(2026, 12, 1), monthly[0]);
        assertEquals(LocalDate.of(2026, 12, 31), monthly[1]);

        LocalDate[] annual = MoneyUtils.resolvePeriodRange("Anual", ref);
        assertEquals(LocalDate.of(2026, 1, 1), annual[0]);
        assertEquals(LocalDate.of(2026, 12, 31), annual[1]);

        LocalDate[] custom = MoneyUtils.resolveReportDateRange("Rango de fechas", "2026-11-01", "2026-12-03", ref);
        assertEquals(LocalDate.of(2026, 11, 1), custom[0]);
        assertEquals(LocalDate.of(2026, 12, 3), custom[1]);

        assertThrows(IllegalArgumentException.class, () ->
                MoneyUtils.resolveReportDateRange("Rango de fechas", "2026-12-10", "2026-12-01", ref));
    }

    @Test
    void pdfReportGeneratorCreatesValidImprentaTumbacoPdfFiles(@TempDir Path tempDir) throws Exception {
        Customer customer = new Customer("C-010", "HEALTHY FOOD MARCALMAN ECUADOR S.A.S.", "0980428793", "1792082897001", "Itulcachi", "");
        WorkOrder order = new WorkOrder(
                "WO-564",
                customer.getName(),
                "SERVICIO DE IMPRESION",
                1,
                69.00,
                69.00,
                0.00,
                "DELIVERED",
                "2026-12-01",
                List.of(new OrderDetail("SERVICIO DE IMPRESION", 1, 69.00)),
                List.of(new OrderPayment("PAY-001", "WO-564", 69.00, "TRANSFER", "2026-12-01")));

        CashMovement income = new CashMovement("CM-001", "INCOME", 69.00, "TRANSFER", "Pago Orden WO-564", "2026-12-01", "WO-564", "PAY-001");
        CashMovement expense = new CashMovement("CM-002", "EXPENSE", 15.00, "CASH", "Compra de papel", "2026-12-01");

        Path orderPdf = tempDir.resolve("comprobante_orden.pdf");
        Path movementPdf = tempDir.resolve("comprobante_movimiento.pdf");
        Path ordersReportPdf = tempDir.resolve("reporte_ordenes.pdf");
        Path cashReportPdf = tempDir.resolve("reporte_caja.pdf");
        Path combinedReportPdf = tempDir.resolve("reporte_combinado.pdf");
        Path tableReportPdf = tempDir.resolve("reporte_clientes.pdf");

        PdfReportGenerator.exportWorkOrderPdf(order, customer, "Administrador · admin", orderPdf);
        PdfReportGenerator.exportCashMovementPdf(income, "Administrador · admin", movementPdf);
        PdfReportGenerator.exportWorkOrdersReportPdf(List.of(order), "Mensual", "2026-12-01", "2026-12-31", "Administrador · admin", ordersReportPdf);
        PdfReportGenerator.exportCashMovementsReportPdf(List.of(income, expense), "Mensual", "2026-12-01", "2026-12-31", "Administrador · admin", cashReportPdf);
        PdfReportGenerator.exportCombinedReportPdf(List.of(order), List.of(income, expense), "Anual", "2026-01-01", "2026-12-31", "Administrador · admin", combinedReportPdf);
        PdfReportGenerator.exportTableReportPdf(
                "Reporte de Clientes",
                "Directorio completo",
                null,
                null,
                List.of("ID", "Nombre", "Cédula / RUC"),
                List.of(List.of(customer.getCustomerId(), customer.getName(), customer.getIdNumber())),
                List.<String[]>of(new String[]{"TOTAL CLIENTES", "1"}),
                null,
                "Administrador · admin",
                tableReportPdf);

        for (Path pdf : List.of(orderPdf, movementPdf, ordersReportPdf, cashReportPdf, combinedReportPdf, tableReportPdf)) {
            assertTrue(Files.exists(pdf), "Debe existir el PDF: " + pdf);
            byte[] bytes = Files.readAllBytes(pdf);
            assertTrue(bytes.length > 1000, "El PDF no debe estar vacío: " + pdf);
            String header = new String(bytes, 0, 5, StandardCharsets.US_ASCII);
            assertEquals("%PDF-", header);
        }

        String orderPreviewHtml = PdfReportGenerator.buildWorkOrderPreviewHtml(order, customer, "Administrador · admin");
        String movementPreviewHtml = PdfReportGenerator.buildCashMovementPreviewHtml(income, "Administrador · admin");
        assertTrue(orderPreviewHtml.contains("WO-564"));
        assertTrue(orderPreviewHtml.contains("IMPRENTA TUMBACO"));
        assertTrue(movementPreviewHtml.contains("CM-001"));
        assertTrue(movementPreviewHtml.contains("69.00"));
    }

    @Test
    void mongoSecretEncryptionAndDecryptionUsesAesGcm() {
        String sampleUri = "mongodb+srv://demo_user:s3cr3tP@ss@cluster0.example.mongodb.net/?retryWrites=true&w=majority";
        String encrypted = PasswordEncryptor.encryptSecret(sampleUri);
        assertTrue(PasswordEncryptor.isEncryptedSecret(encrypted));
        assertNotEquals(sampleUri, encrypted);
        assertFalse(encrypted.contains("s3cr3tP@ss"));
        assertEquals(sampleUri, PasswordEncryptor.decryptSecret(encrypted));
        assertEquals(sampleUri, PasswordEncryptor.decryptSecret(sampleUri));
    }

    @Test
    void navigationManagerTracksBackForwardAndRoleWorkflow() {
        NavigationManager.reset();
        AuthController.setCurrentUser(new User("U-001", "admin", "hash", "ADMIN"));

        assertFalse(NavigationManager.canGoBack(FrmFlowdesk.class));
        assertFalse(NavigationManager.canGoForward(FrmFlowdesk.class));
        assertEquals(null, NavigationManager.peekForwardTarget(FrmFlowdesk.class));

        NavigationManager.onModuleOpened(FrmCustomers.class);
        assertTrue(NavigationManager.canGoBack(FrmCustomers.class));
        assertEquals(FrmFlowdesk.class, NavigationManager.peekBackTarget(FrmCustomers.class));
        assertFalse(NavigationManager.canGoForward(FrmCustomers.class));
        assertEquals(null, NavigationManager.peekForwardTarget(FrmCustomers.class));

        assertEquals(FrmFlowdesk.class, NavigationManager.consumeBackTarget(FrmCustomers.class));
        assertFalse(NavigationManager.canGoBack(FrmFlowdesk.class));
        assertTrue(NavigationManager.canGoForward(FrmFlowdesk.class));
        assertEquals(FrmCustomers.class, NavigationManager.peekForwardTarget(FrmFlowdesk.class));

        assertEquals(FrmCustomers.class, NavigationManager.consumeForwardTarget(FrmFlowdesk.class));
        assertTrue(NavigationManager.canGoBack(FrmCustomers.class));
        assertEquals(FrmFlowdesk.class, NavigationManager.peekBackTarget(FrmCustomers.class));
        assertFalse(NavigationManager.canGoForward(FrmCustomers.class));

        NavigationManager.onModuleOpened(FrmCategories.class);
        assertTrue(NavigationManager.canGoBack(FrmCategories.class));
        assertEquals(FrmCustomers.class, NavigationManager.peekBackTarget(FrmCategories.class));
        assertFalse(NavigationManager.canGoForward(FrmCategories.class));

        assertEquals(FrmCustomers.class, NavigationManager.consumeBackTarget(FrmCategories.class));
        assertEquals(FrmCategories.class, NavigationManager.peekForwardTarget(FrmCustomers.class));
        assertEquals(FrmFlowdesk.class, NavigationManager.peekBackTarget(FrmCustomers.class));

        assertEquals(FrmFlowdesk.class, NavigationManager.consumeBackTarget(FrmCustomers.class));
        assertEquals(FrmCustomers.class, NavigationManager.peekForwardTarget(FrmFlowdesk.class));
        assertEquals(FrmCustomers.class, NavigationManager.consumeForwardTarget(FrmFlowdesk.class));
        assertEquals(FrmCategories.class, NavigationManager.peekForwardTarget(FrmCustomers.class));
        assertEquals(FrmCategories.class, NavigationManager.consumeForwardTarget(FrmCustomers.class));
        assertFalse(NavigationManager.canGoForward(FrmCategories.class));

        NavigationManager.reset();
        AuthController.setCurrentUser(new User("U-002", "gerente1", "hash", "MANAGER"));
        assertEquals(FrmQuoter.class, NavigationManager.nextWorkflowScreen(FrmFlowdesk.class));
        assertEquals(FrmPayments.class, NavigationManager.nextWorkflowScreen(FrmQuoter.class));
        assertEquals(null, NavigationManager.nextWorkflowScreen(FrmGenerateReport.class));

        AuthController.setCurrentUser(new User("U-001", "admin", "hash", "ADMIN"));
        assertEquals(FrmUsers.class, NavigationManager.nextWorkflowScreen(FrmGenerateReport.class));
        assertEquals(null, NavigationManager.nextWorkflowScreen(FrmUsers.class));

        NavigationManager.reset();
        AuthController.logout();
    }

    @Test
    void mongoSchemaAndStructuredCollectionDaosCoverAtLeastTwelveCollections() {
        List<String> collections = MongoConnection.getRegisteredCollections();
        Map<String, String> schema = MongoConnection.getCollectionSchema();
        assertTrue(collections.size() >= 12, "Deben existir al menos 12 colecciones registradas");
        assertEquals(14, collections.size());
        assertEquals(collections.size(), schema.size());
        assertTrue(collections.contains(MongoConnection.COLLECTION_USERS));
        assertTrue(collections.contains(MongoConnection.COLLECTION_CUSTOMERS));
        assertTrue(collections.contains(MongoConnection.COLLECTION_CATEGORIES));
        assertTrue(collections.contains(MongoConnection.COLLECTION_PRODUCTS));
        assertTrue(collections.contains(MongoConnection.COLLECTION_SERVICES));
        assertTrue(collections.contains(MongoConnection.COLLECTION_CUSTOM_ITEMS));
        assertTrue(collections.contains(MongoConnection.COLLECTION_ORDERS));
        assertTrue(collections.contains(MongoConnection.COLLECTION_ORDER_DETAILS));
        assertTrue(collections.contains(MongoConnection.COLLECTION_ORDER_PAYMENTS));
        assertTrue(collections.contains(MongoConnection.COLLECTION_MOVEMENTS));
        assertTrue(collections.contains(MongoConnection.COLLECTION_CASH_REGISTERS));
        assertTrue(collections.contains(MongoConnection.COLLECTION_QUOTES));
        assertTrue(collections.contains(MongoConnection.COLLECTION_REPORTS_HISTORY));
        assertTrue(collections.contains(MongoConnection.COLLECTION_AUDIT_LOGS));

        Document sample = new Document("name", "FlowDesk").append("qty", 5).append("price", 12.5).append("date", "2026-12-10");
        assertEquals("FlowDesk", MongoConnection.extractString(sample, "name"));
        assertEquals(5, MongoConnection.extractInt(sample, "qty", 0));
        assertEquals(12.5, MongoConnection.extractDouble(sample, "price"), 0.001);
        assertEquals("2026-12-10", MongoConnection.extractDate(sample));

        WorkOrder order = new WorkOrder(
                "WO-700",
                "Cliente Demo",
                "Facturas SRI",
                2,
                14.50,
                29.00,
                9.00,
                "APPROVED",
                "2026-12-10",
                List.of(new OrderDetail("Facturas SRI", "Bloc x 100", 2, 14.50)),
                List.of(new OrderPayment("PAY-700-1", "WO-700", 20.00, "CASH", "2026-12-10")));

        OrderDetailDAO detailDao = new OrderDetailDAO(true);
        detailDao.syncForOrder(order);
        assertEquals(1, detailDao.findByOrderId("WO-700").size());

        OrderPaymentDAO paymentDao = new OrderPaymentDAO(true);
        paymentDao.syncForOrder(order);
        assertEquals(1, paymentDao.findByOrderId("WO-700").size());
        assertEquals(20.00, paymentDao.findById("PAY-700-1").getAmount(), 0.001);

        CashRegisterDAO registerDao = new CashRegisterDAO(true);
        CashRegister register = registerDao.buildFromMovements(
                "2026-12-10",
                List.of(
                        new CashMovement("CM-1", "INCOME", 100.00, "CASH", "Apertura", "2026-12-10"),
                        new CashMovement("CM-2", "EXPENSE", 35.00, "CASH", "Insumos", "2026-12-10")),
                "admin",
                "Cierre diario");
        registerDao.create(register);
        assertEquals(65.00, registerDao.findByDate("2026-12-10").getBalance(), 0.001);

        QuoteDAO quoteDao = new QuoteDAO(true);
        quoteDao.create(new Quote(
                quoteDao.nextId(),
                "Cliente Demo",
                15,
                5.0,
                true,
                100.00,
                5.00,
                14.25,
                109.25,
                "Entrega 48h",
                "2026-12-10",
                order.getDetails()));
        assertEquals(1, quoteDao.findByCustomer("Cliente Demo").size());

        ReportHistoryDAO reportDao = new ReportHistoryDAO(true);
        reportDao.create(new ReportRecord(
                reportDao.nextId(),
                "Órdenes de Trabajo",
                "Mensual",
                "2026-12-01",
                "2026-12-31",
                "admin",
                "2026-12-10 21:30:00",
                "reporte_ordenes.pdf",
                12));
        assertEquals(1, reportDao.findByReportType("Órdenes de Trabajo").size());

        AuditLogDAO auditDao = new AuditLogDAO(true);
        AuditLog log = auditDao.record("admin", "ADMIN", "CREATE", "ORDERS", "Orden WO-700 creada");
        assertEquals(1, auditDao.findByModule("ORDERS").size());
        assertTrue(auditDao.delete(log.getLogId()));
    }

    @Test
    void reportControllerCalculatesTotalsBySelectedPeriod() {
        OrderDAO orderDao = new OrderDAO(true);
        MovementDAO movementDao = new MovementDAO(true);
        MovementController movementController = new MovementController(movementDao);
        OrderController orderController = new OrderController(orderDao, movementController);
        ReportController reportController = new ReportController(orderController, movementController);

        movementController.create("CM-001", "Ingreso", "200.00", "Efectivo", "Base inicial", "2026-12-01");
        orderController.create("WO-001", "Cliente Hoy", "Tarjetas", "2", "15.00", "10.00", "En proceso", "2026-12-10");
        orderController.create("WO-002", "Cliente Semana", "Volantes", "1", "50.00", "0.00", "Entregado", "2026-12-08");
        orderController.create("WO-003", "Cliente Año", "Lonas", "1", "100.00", "40.00", "Aprobado", "2026-05-15");
        orderController.create("WO-004", "Cliente Anterior", "Folletos", "1", "80.00", "80.00", "Pendiente", "2025-11-20");
        movementController.create("CM-099", "Egreso", "35.50", "Transferencia", "Compra papel", "2026-12-10");
        movementController.create("CM-100", "Egreso", "25.00", "Efectivo", "Transporte mayo", "2026-05-15");

        LocalDate ref = LocalDate.of(2026, 12, 10);

        PeriodFinancialSummary daily = reportController.calculateForPeriod("Diario (Hoy)", ref);
        assertEquals(30.00, daily.billed(), 0.001);
        assertEquals(10.00, daily.pendingBalance(), 0.001);
        assertEquals(20.00, daily.collected(), 0.001);
        assertEquals(20.00, daily.income(), 0.001);
        assertEquals(35.50, daily.expense(), 0.001);
        assertEquals(-15.50, daily.balance(), 0.001);
        assertTrue(daily.formatSummaryLine().contains("Facturado: $30.00"));
        assertTrue(daily.formatSummaryLine().contains("Por cobrar: $10.00"));
        assertTrue(daily.formatSummaryLine().contains("Balance: $-15.50"));

        PeriodFinancialSummary weekly = reportController.calculateForPeriod("Semanal", ref);
        assertEquals(80.00, weekly.billed(), 0.001);
        assertEquals(10.00, weekly.pendingBalance(), 0.001);
        assertEquals(70.00, weekly.income(), 0.001);
        assertEquals(35.50, weekly.expense(), 0.001);
        assertEquals(34.50, weekly.balance(), 0.001);

        PeriodFinancialSummary monthly = reportController.calculateForPeriod("Mensual", ref);
        assertEquals(80.00, monthly.billed(), 0.001);
        assertEquals(10.00, monthly.pendingBalance(), 0.001);
        assertEquals(270.00, monthly.income(), 0.001);
        assertEquals(35.50, monthly.expense(), 0.001);
        assertEquals(234.50, monthly.balance(), 0.001);

        PeriodFinancialSummary annual = reportController.calculateForPeriod("Anual", ref);
        assertEquals(180.00, annual.billed(), 0.001);
        assertEquals(50.00, annual.pendingBalance(), 0.001);
        assertEquals(330.00, annual.income(), 0.001);
        assertEquals(60.50, annual.expense(), 0.001);
        assertEquals(269.50, annual.balance(), 0.001);
        assertEquals(2, annual.pendingOrders().size());

        PeriodFinancialSummary all = reportController.calculateForPeriod("Todos", ref);
        assertEquals(260.00, all.billed(), 0.001);
        assertEquals(130.00, all.pendingBalance(), 0.001);
        assertEquals(330.00, all.income(), 0.001);
        assertEquals(60.50, all.expense(), 0.001);
        assertEquals(269.50, all.balance(), 0.001);
        assertTrue(all.isHistorical());

        PeriodFinancialSummary custom = reportController.calculateForPeriod("Rango de fechas", "2026-05-01", "2026-05-31", ref);
        assertEquals(100.00, custom.billed(), 0.001);
        assertEquals(40.00, custom.pendingBalance(), 0.001);
        assertEquals(60.00, custom.income(), 0.001);
        assertEquals(25.00, custom.expense(), 0.001);
        assertEquals(35.00, custom.balance(), 0.001);

        assertThrows(IllegalArgumentException.class,
                () -> reportController.calculateForPeriod("Rango de fechas", "2026-12-10", "2026-12-01", ref));
    }

    private static class InMemoryDAO<T> implements IGenericDAO<T> {

        private final java.util.function.Function<T, String> idExtractor;
        private final List<T> items = new ArrayList<>();

        private InMemoryDAO(java.util.function.Function<T, String> idExtractor) {
            this.idExtractor = idExtractor;
        }

        @Override
        public void create(T entity) {
            delete(idExtractor.apply(entity));
            items.add(entity);
        }

        @Override
        public List<T> findAll() {
            return new ArrayList<>(items);
        }

        @Override
        public T findById(String id) {
            for (T item : items) {
                if (idExtractor.apply(item).equalsIgnoreCase(id)) {
                    return item;
                }
            }
            return null;
        }

        @Override
        public void update(T entity) {
            create(entity);
        }

        @Override
        public boolean delete(String id) {
            return items.removeIf(item -> idExtractor.apply(item).equalsIgnoreCase(id));
        }
    }
}
