package com.runtimedynamic.flowdesk;

import com.runtimedynamic.models.MovementType;
import com.runtimedynamic.models.OrderStatus;
import com.runtimedynamic.models.PaymentMethod;
import com.runtimedynamic.models.ValidationException;
import java.util.ArrayList;
import java.util.List;
import com.runtimedynamic.models.CashMovement;
import com.runtimedynamic.models.CashRegister;
import com.runtimedynamic.models.CatalogItem;
import com.runtimedynamic.models.Category;
import com.runtimedynamic.models.CustomItem;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.OrderDetail;
import com.runtimedynamic.models.Payment;
import com.runtimedynamic.models.Product;
import com.runtimedynamic.models.Service;
import com.runtimedynamic.models.WorkOrder;
import com.runtimedynamic.models.AbstractEntity;
import com.runtimedynamic.models.AbstractTransaction;
import com.runtimedynamic.models.IBillable;
import com.runtimedynamic.models.IEntity;
import com.runtimedynamic.models.IIdentifiable;
import com.runtimedynamic.models.IValidatable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.runtimedynamic.models.Date;
import static org.junit.jupiter.api.Assertions.*;

public class OopArchitectureTest {

    @BeforeEach
    void resetState() {
        Customer.setAll(new ArrayList<>());
        Category.setAll(new ArrayList<>());
        Product.setAll(new ArrayList<>());
        Service.setAll(new ArrayList<>());
        CustomItem.setAll(new ArrayList<>());
        WorkOrder.setAll(new ArrayList<>());
        CashMovement.setAll(new ArrayList<>());
    }

    @Test
    void entityImplementsInterfaceHierarchy() {
        Category category = new Category("CAT-1", "Papeleria", "Tarjetas y hojas");
        assertTrue(category instanceof IIdentifiable);
        assertTrue(category instanceof IValidatable);
        assertTrue(category instanceof IEntity);
        assertTrue(category instanceof AbstractEntity);
        assertTrue(category.isValid());
        assertEquals("CAT-1", category.getId());
    }

    @Test
    void polymorphicCatalogItemsCalculateTotalsWithoutInstanceof() {
        Category category = new Category("CAT-1", "Impresion", "Material grafico");
        List<CatalogItem> catalog = new ArrayList<>();
        catalog.add(new Product("P-1", "Tarjetas", "Caja de tarjetas", 10.0, category));
        catalog.add(new Service("S-1", "Diseno", "Diseno grafico", 15.0, category));
        catalog.add(new CustomItem("E-1", "Rotulo", "Rotulo luminoso", 50.0, 20.0, category));

        double total = 0;
        for (CatalogItem item : catalog) {
            total += item.calculateLineTotal(2);
            assertFalse(item.getCatalogBadge().isBlank());
            assertTrue(item instanceof IBillable);
        }
        assertEquals(170.0, total, 0.001);
        assertEquals(18.0, catalog.get(0).calculateLineTotal(2, 10.0), 0.001);
    }

    @Test
    void polymorphicTransactionsComputeNetBalance() {
        Date today = new Date(1, 12, 2026);
        List<AbstractTransaction> transactions = new ArrayList<>();
        transactions.add(new Payment("PAY-1", 40.0, today, PaymentMethod.CASH));
        transactions.add(
                new CashMovement(
                        "MOV-1", MovementType.INCOME, 25.0, today, "Copias", PaymentMethod.CASH));
        transactions.add(
                new CashMovement(
                        "MOV-2",
                        MovementType.EXPENSE,
                        15.0,
                        today,
                        "Tinta",
                        PaymentMethod.TRANSFER));

        assertEquals(50.0, CashRegister.calculateNetTotal(transactions), 0.001);
        assertEquals("+$40.00", transactions.get(0).getFormattedAmount());
        assertEquals("-$15.00", transactions.get(2).getFormattedAmount(true));
        assertEquals("$15.00", transactions.get(2).getFormattedAmount(false));
    }

    @Test
    void compositionDestroysDetailsWhileAggregationPreservesCustomer() {
        Category category = new Category("CAT-1", "Publicidad", "Volantes");
        Customer customer =
                new Customer("C-001", "Imprenta Cliente", "0984281659", "1712345678", "Tumbaco");
        customer.register();

        WorkOrder order = new WorkOrder("WO-001", new Date(1, 12, 2026), OrderStatus.WAITING);
        order.setCustomer(customer);
        order.addCatalogItem(new Product("P-1", "Volantes", "Full color", 0.25, category), 100);
        order.create();

        assertEquals(1, order.getDetails().size());
        assertEquals(25.0, order.getTotal(), 0.001);

        order.destroy();

        assertTrue(order.getDetails().isEmpty());
        assertTrue(WorkOrder.getAll().isEmpty());
        assertSame(customer, Customer.search("C-001"));
    }

    @Test
    void recursiveCategoryAggregationEnforcesIrreflexiveAndAsymmetricRules() {
        Category root = new Category("CAT-1", "Impresion", "Linea principal");
        Category child = new Category("CAT-2", "Papeleria", "Tarjetas y sobres");
        Category grandChild = new Category("CAT-3", "Tarjetas", "Presentacion");

        root.addSubCategory(child);
        child.addSubCategory(grandChild);

        assertTrue(root.containsCategory(grandChild));
        assertThrows(ValidationException.class, () -> root.addSubCategory(root));
        assertThrows(ValidationException.class, () -> grandChild.addSubCategory(root));
    }

    @Test
    void overloadedCustomerSearchFindsByNameWhenEnabled() {
        Customer customer =
                new Customer("C-010", "Hospital Tumbaco", "0984717076", "1723456789", "Tumbaco");
        customer.register();

        assertNull(Customer.search("Hospital"));
        assertSame(customer, Customer.search("Hospital", true));
    }
}
