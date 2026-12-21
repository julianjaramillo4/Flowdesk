package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.dao.CustomerDAO;
import com.runtimedynamic.flowdesk.dao.IGenericDAO;
import com.runtimedynamic.flowdesk.dao.OrderDAO;
import com.runtimedynamic.flowdesk.model.Customer;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import com.runtimedynamic.flowdesk.utils.MoneyUtils;
import com.runtimedynamic.flowdesk.utils.Validation;
import java.util.ArrayList;
import java.util.List;

public class CustomerController {

    private final IGenericDAO<Customer> dao;
    private final IGenericDAO<WorkOrder> orderDAO;

    public CustomerController() {
        this(new CustomerDAO(), new OrderDAO());
    }

    public CustomerController(IGenericDAO<Customer> dao, IGenericDAO<WorkOrder> orderDAO) {
        this.dao = dao;
        this.orderDAO = orderDAO;
    }

    public void create(String customerId, String name, String phone, String idNumber, String address, String birthDate) {
        String id = Validation.requireText(customerId, "ID");
        if (dao.findById(id) != null) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el ID " + id + ".");
        }
        Customer customer = buildValidCustomer(id, name, phone, idNumber, address, birthDate, true);
        ensureUniqueIdNumber(customer.getIdNumber(), id);
        dao.create(customer);
    }

    public void update(String customerId, String name, String phone, String idNumber, String address, String birthDate) {
        String id = Validation.requireText(customerId, "ID");
        Customer existing = dao.findById(id);
        String oldName = existing == null ? null : existing.getName();
        String cleanIncomingId = idNumber == null ? "" : idNumber.trim();
        boolean validateCheckDigit = existing == null || !cleanIncomingId.equals(existing.getIdNumber());
        Customer customer = buildValidCustomer(id, name, phone, idNumber, address, birthDate, validateCheckDigit);
        ensureUniqueIdNumber(customer.getIdNumber(), id);
        dao.update(customer);
        if (oldName != null && !oldName.equalsIgnoreCase(customer.getName())) {
            for (WorkOrder order : orderDAO.findAll()) {
                if (oldName.equalsIgnoreCase(order.getCustomerName())) {
                    WorkOrder updatedOrder = order.copy();
                    updatedOrder.setCustomerName(customer.getName());
                    orderDAO.update(updatedOrder);
                }
            }
        }
    }

    public Customer ensureFinalConsumer() {
        for (Customer c : dao.findAll()) {
            if ("9999999999".equals(c.getIdNumber()) || "Consumidor Final".equalsIgnoreCase(c.getName())) {
                return c;
            }
        }
        String cfId = nextId();
        Customer cf = new Customer(cfId, "Consumidor Final", "0999999999", "9999999999", "Tumbaco", "2000-01-01");
        dao.create(cf);
        return cf;
    }

    public boolean delete(String customerId) {
        String id = Validation.requireText(customerId, "ID");
        Customer target = dao.findById(id);
        if ("C-CF".equalsIgnoreCase(id)
                || (target != null && ("9999999999".equals(target.getIdNumber()) || "Consumidor Final".equalsIgnoreCase(target.getName())))) {
            throw new IllegalArgumentException("No se puede eliminar el registro de Consumidor Final.");
        }
        if (target != null) {
            for (WorkOrder order : orderDAO.findAll()) {
                if (order.getCustomerName().equalsIgnoreCase(target.getName()) && order.getBalance() > 0.009) {
                    throw new IllegalArgumentException("No se puede eliminar el cliente porque tiene órdenes con saldo pendiente.");
                }
            }
        }
        return dao.delete(id);
    }

    public List<Customer> findAll() {
        return dao.findAll();
    }

    public List<Customer> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String lower = query.trim().toLowerCase();
        List<Customer> result = new ArrayList<>();
        for (Customer customer : findAll()) {
            if (customer.getCustomerId().toLowerCase().contains(lower)
                    || customer.getName().toLowerCase().contains(lower)
                    || customer.getIdNumber().toLowerCase().contains(lower)
                    || customer.getPhone().toLowerCase().contains(lower)) {
                result.add(customer);
            }
        }
        return result;
    }

    public String nextId() {
        int max = 0;
        for (Customer customer : findAll()) {
            String digits = customer.getCustomerId().replaceAll("\\D+", "");
            if (!digits.isEmpty()) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }
        return "CL-" + String.format("%03d", max + 1);
    }

    public static boolean isValidEcuadorianId(String idNumber) {
        if (idNumber == null || !idNumber.matches("\\d{10}|\\d{13}")) {
            return false;
        }
        if ("9999999999".equals(idNumber)) {
            return true;
        }
        if (idNumber.length() == 13 && !idNumber.endsWith("001")) {
            return false;
        }
        int province = Integer.parseInt(idNumber.substring(0, 2));
        if ((province < 1 || province > 24) && province != 30) {
            return false;
        }
        int thirdDigit = Character.getNumericValue(idNumber.charAt(2));
        if (idNumber.length() == 10 && thirdDigit >= 6) {
            return false;
        }
        if (thirdDigit < 6) {
            int[] coef = {2, 1, 2, 1, 2, 1, 2, 1, 2};
            int sum = 0;
            for (int i = 0; i < 9; i++) {
                int val = Character.getNumericValue(idNumber.charAt(i)) * coef[i];
                if (val >= 10) {
                    val -= 9;
                }
                sum += val;
            }
            int verifier = (10 - (sum % 10)) % 10;
            return verifier == Character.getNumericValue(idNumber.charAt(9));
        }
        return true;
    }

    private void ensureUniqueIdNumber(String idNumber, String currentId) {
        if ("9999999999".equals(idNumber)) {
            return;
        }
        for (Customer c : findAll()) {
            if (!c.getCustomerId().equalsIgnoreCase(currentId) && c.getIdNumber().equals(idNumber)) {
                throw new IllegalArgumentException("Ya existe un cliente registrado con esa Cédula / RUC.");
            }
        }
    }

    private Customer buildValidCustomer(String id, String name, String phone, String idNumber, String address, String birthDate, boolean validateCheckDigit) {
        String cleanName = Validation.requireText(name, "Nombre completo");
        String cleanPhone = Validation.requireText(phone, "Teléfono");
        String cleanIdNumber = Validation.requireText(idNumber, "Cédula / RUC");
        String cleanAddress = Validation.requireText(address, "Dirección");
        String cleanBirth = birthDate == null ? "" : birthDate.trim();
        if (!cleanPhone.matches("\\d{7,10}")) {
            throw new IllegalArgumentException("El teléfono debe tener entre 7 y 10 dígitos numéricos (Ej: 0984281659).");
        }
        if (!cleanIdNumber.matches("\\d{10}|\\d{13}")) {
            throw new IllegalArgumentException("La cédula debe tener 10 dígitos o el RUC 13 dígitos (Ej: 1712345678).");
        }
        if (validateCheckDigit && !"9999999999".equals(cleanIdNumber) && !isValidEcuadorianId(cleanIdNumber)) {
            throw new IllegalArgumentException("La Cédula o RUC ingresado no cumple el dígito verificador ecuatoriano.");
        }
        if (!cleanBirth.isEmpty()) {
            MoneyUtils.parseIsoDate(cleanBirth, "Fecha de nacimiento");
        }
        return new Customer(id, cleanName, cleanPhone, cleanIdNumber, cleanAddress, cleanBirth);
    }
}
