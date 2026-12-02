package com.runtimedynamic.flowdesk;

import com.runtimedynamic.controller.AuthController;
import com.runtimedynamic.controller.CustomerController;
import com.runtimedynamic.controller.JsonCustomerRepository;
import com.runtimedynamic.controller.JsonUserRepository;
import com.runtimedynamic.controller.Sha256PasswordEncryptor;
import com.runtimedynamic.models.Role;
import com.runtimedynamic.models.ValidationException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.User;
import com.runtimedynamic.models.IPasswordEncryptor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

public class SecurityAndCrudControllerTest {

    @TempDir Path tempDir;

    private IPasswordEncryptor encryptor;
    private AuthController authController;
    private CustomerController customerController;

    @BeforeEach
    void setUp() {
        System.setProperty("flowdesk.dataDirectory", tempDir.toString());
        User.setAll(new ArrayList<>());
        Customer.setAll(new ArrayList<>());
        encryptor = new Sha256PasswordEncryptor();
        authController = new AuthController(new JsonUserRepository(encryptor), encryptor);
        customerController = new CustomerController(new JsonCustomerRepository());
    }

    @AfterEach
    void tearDown() {
        System.clearProperty("flowdesk.dataDirectory");
    }

    @Test
    void encryptorGeneratesSaltedHashesAndMatchesCorrectly() {
        String firstHash = encryptor.encrypt("imprenta2026");
        String secondHash = encryptor.encrypt("imprenta2026");

        assertNotEquals("imprenta2026", firstHash);
        assertNotEquals(firstHash, secondHash);
        assertTrue(encryptor.isEncrypted(firstHash));
        assertTrue(encryptor.matches("imprenta2026", firstHash));
        assertFalse(encryptor.matches("claveIncorrecta", firstHash));
        assertThrows(ValidationException.class, () -> encryptor.encrypt("   "));
    }

    @Test
    void authControllerRegistersEncryptedAccountAndAuthenticates() {
        User registered = authController.registerAccount("admin_tumbaco", "segura123", Role.MANAGER);

        assertTrue(encryptor.isEncrypted(registered.getPassword()));
        assertNotEquals("segura123", registered.getPassword());

        User loggedIn = authController.login("admin_tumbaco", "segura123");
        assertEquals("admin_tumbaco", loggedIn.getUsername());
        assertTrue(authController.isAuthenticated());

        assertThrows(
                ValidationException.class, () -> authController.login("admin_tumbaco", "erronea"));
        assertThrows(
                ValidationException.class,
                () -> authController.registerAccount("admin_tumbaco", "otra1234", Role.CASHIER));

        authController.logout();
        assertFalse(authController.isAuthenticated());
    }

    @Test
    void customerControllerSupportsFullCrudLifecycle() {
        Customer created =
                customerController.createCustomer(
                        "Papeleria Central",
                        "0984281659",
                        "1712345678",
                        "Av. Guayasamin Km 16",
                        "1990-05-10");
        assertEquals("C-001", created.getCustomerId());
        assertEquals(1, customerController.getAllCustomers().size());

        List<Customer> found = customerController.searchCustomers("Papeleria");
        assertEquals(1, found.size());
        assertEquals("C-001", found.get(0).getCustomerId());

        Customer updated =
                customerController.updateCustomer(
                        "C-001",
                        "Papeleria Central Tumbaco",
                        "0984717076",
                        "1712345678",
                        "Rosa Zarate y Guayasamin",
                        "1990-05-10");
        assertEquals("Papeleria Central Tumbaco", updated.getName());
        assertEquals("0984717076", customerController.findById("C-001").getPhone());

        assertTrue(customerController.deleteCustomer("C-001"));
        assertEquals(0, customerController.getAllCustomers().size());
        assertNull(customerController.findById("C-001"));
    }

    @Test
    void customerControllerRejectsInvalidInputsAndDuplicates() {
        customerController.createCustomer(
                "Cliente Valido", "0984281659", "1712345678", "Tumbaco", "1995-03-12");

        assertThrows(
                ValidationException.class,
                () ->
                        customerController.createCustomer(
                                "Duplicado", "0991112222", "1712345678", "Quito", null));
        assertThrows(
                ValidationException.class,
                () ->
                        customerController.createCustomer(
                                "Telefono Corto", "12345", "1799999999", "Quito", null));
        assertThrows(
                ValidationException.class,
                () ->
                        customerController.createCustomer(
                                "Fecha Futura", "0991112222", "1799999999", "Quito", "2099-01-01"));

        customerController.createConsumidorFinal();
        assertThrows(ValidationException.class, () -> customerController.createConsumidorFinal());
    }
}
