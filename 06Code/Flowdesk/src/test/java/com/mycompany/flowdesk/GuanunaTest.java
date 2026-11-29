package com.mycompany.flowdesk;

import enums.MovementType;
import enums.PaymentMethod;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Scanner;
import models.CashMovement;
import models.CashRegister;
import models.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import utils.Date;

public class GuanunaTest {

    @BeforeEach
    public void setUp() {
        Customer.setAll(new ArrayList<>());
        CashMovement.setAll(new ArrayList<>());
    }

    private String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer));
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }

    private CashMovement movement(
            String id, MovementType type, double amount, PaymentMethod method) {
        return new CashMovement(id, type, amount, new Date(26, 10, 2026), "Office", method);
    }

    // Helper para construir clientes válidos (teléfono 10-12, cédula 10)
    private Customer customer(String id, String name, String phone, String nationalId, String address) {
        return new Customer(id, name, phone, nationalId, address, null);
    }

    @Test
    public void testRegisterOneCustomer() {
        customer("C1", "Ana", "0991111111", "1711111111", "Quito").register();
        assertEquals(1, Customer.getAll().size());
    }

    @Test
    public void testRegisterMultipleCustomers() {
        customer("C1", "Ana", "0991111111", "1711111111", "Quito").register();
        customer("C2", "Luis", "0992222222", "1722222222", "Sangolqui").register();
        assertEquals(2, Customer.getAll().size());
    }

    @Test
    public void testSearchCustomerById() {
        Customer customer = customer("C1", "Ana", "0991111111", "1711111111", "Quito");
        customer.register();
        assertSame(customer, Customer.search("C1"));
    }

    @Test
    public void testSearchCustomerByNationalId() {
        Customer customer = customer("C1", "Ana", "0991111111", "1711111111", "Quito");
        customer.register();
        assertSame(customer, Customer.search("1711111111"));
    }

    @Test
    public void testSearchCustomerIdIgnoringCase() {
        Customer customer = customer("CUS-01", "Ana", "0991111111", "1711111111", "Quito");
        customer.register();
        assertSame(customer, Customer.search("cus-01"));
    }

    @Test
    public void testSearchUnknownCustomer() {
        customer("C1", "Ana", "0991111111", "1711111111", "Quito").register();
        assertNull(Customer.search("C99"));
    }

    @Test
    public void testSearchCustomerWithEmptyRegistry() {
        assertNull(Customer.search("C1"));
    }

    @Test
    public void testCustomerNameField() {
        Customer customer = customer("C1", "Ana Perez", "0991111111", "1711111111", "Quito");
        assertEquals("Ana Perez", customer.getName());
    }

    @Test
    public void testCustomerContactFields() {
        Customer customer = customer("C1", "Ana", "0991234567", "1711111111", "Quito");
        assertEquals("0991234567|Quito", customer.getPhone() + "|" + customer.getAddress());
    }

    @Test
    public void testCustomerConsoleRejectsDuplicateId() {
        customer("C1", "Ana", "0991111111", "1711111111", "Quito").register();
        // El flujo de registro pide: nombre, teléfono, cédula, dirección, fecha nacimiento
        // Como ya existe el ID, se detecta al final al registrar. Usamos :cancelar para salir rápido
        Scanner scanner = new Scanner("1\nAna2\n0992222222\n1722222222\nGuayaquil\n1990-01-01\n0\n");
        capture(() -> Customer.showManagementMenu(scanner));
        assertEquals(1, Customer.getAll().size());
    }

    @Test
    public void testIncomeMovementIncreasesIncome() {
        CashRegister cash = new CashRegister();
        movement("M1", MovementType.INCOME, 25.0, PaymentMethod.CASH).registerMovement(cash);
        assertEquals(25.0, cash.calculateIncome(), 0.001);
    }

    @Test
    public void testExpenseMovementIncreasesExpenses() {
        CashRegister cash = new CashRegister();
        movement("M2", MovementType.EXPENSE, 12.0, PaymentMethod.CASH).registerMovement(cash);
        assertEquals(12.0, cash.calculateExpenses(), 0.001);
    }

    @Test
    public void testIncomeMovementDoesNotIncreaseExpenses() {
        CashRegister cash = new CashRegister();
        movement("M3", MovementType.INCOME, 40.0, PaymentMethod.TRANSFER).registerMovement(cash);
        assertEquals(0.0, cash.calculateExpenses(), 0.001);
    }

    @Test
    public void testExpenseMovementDoesNotIncreaseIncome() {
        CashRegister cash = new CashRegister();
        movement("M4", MovementType.EXPENSE, 6.0, PaymentMethod.TRANSFER).registerMovement(cash);
        assertEquals(0.0, cash.calculateIncome(), 0.001);
    }

    @Test
    public void testTwoIncomeMovementsAreAccumulated() {
        CashRegister cash = new CashRegister();
        movement("M5", MovementType.INCOME, 20.0, PaymentMethod.CASH).registerMovement(cash);
        movement("M6", MovementType.INCOME, 30.0, PaymentMethod.TRANSFER).registerMovement(cash);
        assertEquals(50.0, cash.calculateIncome(), 0.001);
    }

    @Test
    public void testTwoExpenseMovementsAreAccumulated() {
        CashRegister cash = new CashRegister();
        movement("M7", MovementType.EXPENSE, 4.0, PaymentMethod.CASH).registerMovement(cash);
        movement("M8", MovementType.EXPENSE, 9.0, PaymentMethod.TRANSFER).registerMovement(cash);
        assertEquals(13.0, cash.calculateExpenses(), 0.001);
    }

    @Test
    public void testMixedMovementsUpdateBalance() {
        CashRegister cash = new CashRegister();
        movement("M9", MovementType.INCOME, 80.0, PaymentMethod.CASH).registerMovement(cash);
        movement("M10", MovementType.EXPENSE, 25.0, PaymentMethod.CASH).registerMovement(cash);
        assertEquals(55.0, cash.calculateBalance(), 0.001);
    }

    @Test
    public void testCashMovementConsoleIncome() {
        CashRegister cash = new CashRegister();
        // Flujo: ID, tipo (1=Ingreso), opción 3 (monto manual), monto, descripción, opción 4 (terminar), método (1=Efectivo)
        Scanner scanner = new Scanner("M11\n1\n3\n15.5\nSales\n4\n1\n");
        capture(() -> CashMovement.registerFromConsole(scanner, cash));
        assertEquals(15.5, cash.calculateIncome(), 0.001);
    }

    @Test
    public void testCashMovementConsoleExpense() {
        CashRegister cash = new CashRegister();
        // Flujo: ID, tipo (2=Egreso), opción 3 (monto manual), monto, descripción, opción 4 (terminar), método (2=Transferencia)
        Scanner scanner = new Scanner("M12\n2\n3\n7.5\nSupplies\n4\n2\n");
        capture(() -> CashMovement.registerFromConsole(scanner, cash));
        assertEquals(7.5, cash.calculateExpenses(), 0.001);
    }

    @Test
    public void testCashMovementConsolePrintsConfirmation() {
        CashRegister cash = new CashRegister();
        Scanner scanner = new Scanner("M13\n1\n3\n8\nDesign\n4\n1\n");
        String result = capture(() -> CashMovement.registerFromConsole(scanner, cash));
        assertTrue(result.contains("Movimiento registrado exitosamente"));
    }

    @Test
    public void testEmptyCashRegisterBalance() {
        CashRegister cash = new CashRegister();
        assertEquals(0.0, cash.calculateBalance(), 0.001);
    }

    @Test
    public void testCashRegisterStartingValues() {
        CashRegister cash = new CashRegister(100, 30);
        assertEquals(70.0, cash.calculateBalance(), 0.001);
    }

    @Test
    public void testAddIncomeDirectly() {
        CashRegister cash = new CashRegister();
        cash.addIncome(75);
        assertEquals(75.0, cash.calculateIncome(), 0.001);
    }

    @Test
    public void testAddExpenseDirectly() {
        CashRegister cash = new CashRegister();
        cash.addExpense(12);
        assertEquals(12.0, cash.calculateExpenses(), 0.001);
    }

    @Test
    public void testMultipleDirectIncomeAdds() {
        CashRegister cash = new CashRegister();
        cash.addIncome(10);
        cash.addIncome(20);
        cash.addIncome(30);
        assertEquals(60.0, cash.calculateIncome(), 0.001);
    }

    @Test
    public void testMultipleDirectExpenseAdds() {
        CashRegister cash = new CashRegister();
        cash.addExpense(4);
        cash.addExpense(6);
        assertEquals(10.0, cash.calculateExpenses(), 0.001);
    }

    @Test
    public void testNegativeCashRegisterBalance() {
        CashRegister cash = new CashRegister(10, 35);
        assertEquals(-25.0, cash.calculateBalance(), 0.001);
    }

    @Test
    public void testCashRegisterSetIncome() {
        CashRegister cash = new CashRegister();
        cash.setIncome(90);
        assertEquals(90.0, cash.getIncome(), 0.001);
    }

    @Test
    public void testCashRegisterSetExpenses() {
        CashRegister cash = new CashRegister();
        cash.setExpenses(15);
        assertEquals(15.0, cash.getExpenses(), 0.001);
    }

    @Test
    public void testCashRegisterPrintedBalance() {
        CashRegister cash = new CashRegister(120, 45);
        String result = capture(cash::printStatus);
        // printStatus usa printf con %.2f → imprime $75.00, no $75.0
        assertTrue(result.contains("Balance Actual:   $75.00"));
    }
}