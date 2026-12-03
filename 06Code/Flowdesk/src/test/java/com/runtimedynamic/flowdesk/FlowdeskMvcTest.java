package com.runtimedynamic.flowdesk;

import com.runtimedynamic.flowdesk.controller.AuthController;
import com.runtimedynamic.flowdesk.utils.DisplayLabels;
import com.runtimedynamic.flowdesk.utils.PasswordEncryptor;
import com.runtimedynamic.flowdesk.utils.Validation;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class FlowdeskMvcTest {

    @Test
    void encryptsAndMatchesSaltedSha256Passwords() {
        String first = PasswordEncryptor.encrypt("claveSegura123");
        String second = PasswordEncryptor.encrypt("claveSegura123");
        assertTrue(PasswordEncryptor.isEncrypted(first));
        assertNotEquals(first, second);
        assertTrue(PasswordEncryptor.matches("claveSegura123", first));
        assertFalse(PasswordEncryptor.matches("claveIncorrecta", first));
    }

    @Test
    void translatesRolesBetweenSpanishLabelsAndCodes() {
        assertEquals("ADMIN", AuthController.toRoleCode("Administrador"));
        assertEquals("MANAGER", AuthController.toRoleCode("Gerente"));
        assertEquals("CASHIER", AuthController.toRoleCode("Cajero"));
        assertEquals("EMPLOYEE", AuthController.toRoleCode("Empleado"));
        assertEquals("Administrador", AuthController.toRoleLabel("ADMIN"));
        assertEquals("Gerente", AuthController.toRoleLabel("MANAGER"));
        assertEquals("Cajero", AuthController.toRoleLabel("CASHIER"));
        assertEquals("Empleado", AuthController.toRoleLabel("EMPLOYEE"));
    }

    @Test
    void translatesDisplayLabelsBetweenSpanishAndStorageCodes() {
        assertEquals("Ingreso", DisplayLabels.movementTypeToSpanish("INCOME"));
        assertEquals("Egreso", DisplayLabels.movementTypeToSpanish("EXPENSE"));
        assertEquals("INCOME", DisplayLabels.movementTypeToCode("Ingreso"));
        assertEquals("EXPENSE", DisplayLabels.movementTypeToCode("Egreso"));
        assertEquals("Efectivo", DisplayLabels.paymentMethodToSpanish("CASH"));
        assertEquals("Transferencia", DisplayLabels.paymentMethodToSpanish("TRANSFER"));
        assertEquals("Tarjeta", DisplayLabels.paymentMethodToSpanish("CARD"));
        assertEquals("En proceso", DisplayLabels.orderStatusToSpanish("IN_PROGRESS"));
        assertEquals("En espera", DisplayLabels.orderStatusToSpanish("WAITING"));
        assertEquals("Completado", DisplayLabels.orderStatusToSpanish("COMPLETED"));
        assertEquals("Producto", DisplayLabels.itemTypeToSpanish("PRODUCT"));
        assertEquals("Servicio", DisplayLabels.itemTypeToSpanish("SERVICE"));
    }

    @Test
    void validatesRequiredTextAndPositiveNumbers() {
        assertEquals("Imprenta Tumbaco", Validation.requireText("  Imprenta Tumbaco  ", "Nombre"));
        assertThrows(IllegalArgumentException.class, () -> Validation.requireText("   ", "Nombre"));
        assertEquals(25.50, Validation.requirePositiveDouble("25,50", "Monto"), 0.001);
        assertThrows(IllegalArgumentException.class, () -> Validation.requirePositiveDouble("-5", "Monto"));
        assertEquals(10, Validation.requirePositiveInt("10", "Cantidad"));
        assertThrows(IllegalArgumentException.class, () -> Validation.requirePositiveInt("0", "Cantidad"));
    }
}
