package com.runtimedynamic.flowdesk;

import com.runtimedynamic.models.Role;
import com.runtimedynamic.models.ValidationException;
import com.runtimedynamic.models.Category;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.OrderDetail;
import com.runtimedynamic.models.Product;
import com.runtimedynamic.models.Service;
import com.runtimedynamic.models.User;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class RequiredFieldsValidationTest {

    // Valores válidos para los campos que NO estamos probando
    private static final String VALID_PHONE = "0991111111";
    private static final String VALID_NATIONAL_ID = "1711111111";

    private Category category() {
        return new Category("CAT1", "Impresion", "Catalogo");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void everyCustomerTextFieldRejectsMissingValue(String missing) {
        assertAll(
                // customerId
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Customer(
                                        missing, "Ana", VALID_PHONE, VALID_NATIONAL_ID, "Quito", null)),
                // name
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Customer(
                                        "C1", missing, VALID_PHONE, VALID_NATIONAL_ID, "Quito", null)),
                // phone (missing vacío → ValidationException por phone regex)
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Customer(
                                        "C1", "Ana", missing, VALID_NATIONAL_ID, "Quito", null)),
                // idNumber
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Customer(
                                        "C1", "Ana", VALID_PHONE, missing, "Quito", null)),
                // address
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Customer(
                                        "C1", "Ana", VALID_PHONE, VALID_NATIONAL_ID, missing, null)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void everyCategoryTextFieldRejectsMissingValue(String missing) {
        assertAll(
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Category(missing, "Impresion", "Catalogo")),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Category("CAT1", missing, "Catalogo")),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Category("CAT1", "Impresion", missing)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void catalogTextFieldsRejectMissingValues(String missing) {
        assertAll(
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Product(missing, "Volante", "A4", 1, category())),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Product("P1", missing, "A4", 1, category())),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Product("P1", "Volante", missing, 1, category())),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Service(missing, "Diseno", "Logo", 1, category())),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Service("S1", missing, "Logo", 1, category())),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new Service("S1", "Diseno", missing, 1, category())));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void detailTextFieldsRejectMissingValues(String missing) {
        assertAll(
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new OrderDetail(missing, "Volante", 1, "A4", 1)),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new OrderDetail("D1", missing, 1, "A4", 1)),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new OrderDetail("D1", "Volante", 1, missing, 1)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void accountTextFieldsRejectMissingValues(String missing) {
        assertAll(
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new User(missing, "ana", "secret", Role.EMPLOYEE)),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new User("U1", missing, "secret", Role.EMPLOYEE)),
                () ->
                        assertThrowsExactly(
                                ValidationException.class,
                                () -> new User("U1", "ana", missing, Role.EMPLOYEE)));
    }
}