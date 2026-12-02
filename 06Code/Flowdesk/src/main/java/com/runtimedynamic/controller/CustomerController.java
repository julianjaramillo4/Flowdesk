package com.runtimedynamic.controller;

import com.runtimedynamic.dao.IGenericDAO;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.ValidationException;
import com.runtimedynamic.utils.Validation;
import java.util.List;

public class CustomerController {

    private final IGenericDAO<Customer> customerDAO;

    public CustomerController(IGenericDAO<Customer> customerDAO) {
        this.customerDAO = customerDAO;
    }

    public Customer createCustomer(
            String name, String phone, String idNumber, String address, String birthDate) {
        String generatedId = generateNextCustomerId();
        Customer customer =
                new Customer(
                        generatedId,
                        sanitize(name),
                        sanitize(phone),
                        sanitize(idNumber),
                        sanitize(address),
                        sanitizeOptional(birthDate));
        customerDAO.create(customer);
        return customer;
    }

    public Customer createConsumidorFinal() {
        for (Customer existing : customerDAO.findAll()) {
            if (Validation.sameIdentifier(existing.getIdNumber(), "9999999999")) {
                throw new ValidationException("El Consumidor Final ya se encuentra registrado.");
            }
        }
        Customer consumidorFinal =
                new Customer("C-000", "Consumidor Final", "0000000000", "9999999999", "N/A", null);
        customerDAO.create(consumidorFinal);
        return consumidorFinal;
    }

    public List<Customer> getAllCustomers() {
        return customerDAO.findAll();
    }

    public Customer findById(String customerId) {
        return customerDAO.findById(customerId);
    }

    public List<Customer> searchCustomers(String query) {
        return customerDAO.search(query);
    }

    public Customer updateCustomer(
            String customerId,
            String name,
            String phone,
            String idNumber,
            String address,
            String birthDate) {
        Validation.requireText(customerId, "codigo del cliente");
        Customer updated =
                new Customer(
                        customerId.strip(),
                        sanitize(name),
                        sanitize(phone),
                        sanitize(idNumber),
                        sanitize(address),
                        sanitizeOptional(birthDate));
        customerDAO.update(updated);
        return updated;
    }

    public boolean deleteCustomer(String customerId) {
        Validation.requireText(customerId, "codigo del cliente");
        return customerDAO.delete(customerId.strip());
    }

    private String generateNextCustomerId() {
        int maxNumber = 0;
        for (Customer customer : customerDAO.findAll()) {
            String id = customer.getCustomerId();
            if (id != null && id.startsWith("C-")) {
                try {
                    int number = Integer.parseInt(id.substring(2));
                    if (number > maxNumber) {
                        maxNumber = number;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        String candidate = String.format("C-%03d", maxNumber + 1);
        while (customerDAO.findById(candidate) != null) {
            maxNumber++;
            candidate = String.format("C-%03d", maxNumber + 1);
        }
        return candidate;
    }

    private String sanitize(String value) {
        return value == null ? null : value.strip();
    }

    private String sanitizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }
}
