package com.runtimedynamic.printflow.controller;

import com.runtimedynamic.printflow.dao.CustomerDAO;
import com.runtimedynamic.printflow.model.Customer;
import com.runtimedynamic.printflow.utils.Validation;
import java.util.ArrayList;
import java.util.List;

public class CustomerController {

    private final CustomerDAO dao = new CustomerDAO();

    public void create(String customerId, String name, String phone, String idNumber, String address, String birthDate) {
        String id = Validation.requireText(customerId, "ID");
        Customer customer = buildValidCustomer(id, name, phone, idNumber, address, birthDate);
        dao.create(customer);
    }

    public void update(String customerId, String name, String phone, String idNumber, String address, String birthDate) {
        String id = Validation.requireText(customerId, "ID");
        Customer customer = buildValidCustomer(id, name, phone, idNumber, address, birthDate);
        dao.update(customer);
    }

    public Customer ensureFinalConsumer() {
        Customer existing = dao.findById("C-CF");
        if (existing != null) {
            return existing;
        }
        Customer finalConsumer = new Customer("C-CF", "Consumidor Final", "0999999999", "9999999999", "Tumbaco", "2000-01-01");
        dao.create(finalConsumer);
        return finalConsumer;
    }

    public boolean delete(String customerId) {
        return dao.delete(Validation.requireText(customerId, "ID"));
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
        return "C-" + String.format("%03d", max + 1);
    }

    private Customer buildValidCustomer(String id, String name, String phone, String idNumber, String address, String birthDate) {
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
        if (!cleanBirth.isEmpty() && !cleanBirth.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("La fecha debe tener formato AAAA-MM-DD (Ej: 1995-08-20) o elíjala en el Calendario.");
        }
        return new Customer(id, cleanName, cleanPhone, cleanIdNumber, cleanAddress, cleanBirth);
    }
}
