package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import com.runtimedynamic.models.ValidationException;
import java.util.List;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.ICrudRepository;
import com.runtimedynamic.models.Validation;

public class CustomerController extends AbstractController<Customer> {

    public CustomerController(ICrudRepository<Customer> customerRepository) {
        super(customerRepository);
    }

    public Customer createCustomer(
            String name, String phone, String idNumber, String address, String birthDate) {
        String cleanName = sanitize(name);
        String cleanPhone = sanitize(phone);
        String cleanIdNumber = sanitize(idNumber);
        String cleanAddress = sanitize(address);
        String cleanBirthDate = sanitizeOptional(birthDate);
        String generatedId = generateNextCustomerId();
        Customer customer =
                new Customer(
                        generatedId,
                        cleanName,
                        cleanPhone,
                        cleanIdNumber,
                        cleanAddress,
                        cleanBirthDate);
        repository.create(customer);
        return customer;
    }

    public Customer createConsumidorFinal() {
        for (Customer existing : repository.findAll()) {
            if (Validation.sameIdentifier(existing.getIdNumber(), "9999999999")) {
                throw new ValidationException("El Consumidor Final ya se encuentra registrado.");
            }
        }
        Customer consumidorFinal =
                new Customer("C-000", "Consumidor Final", "0000000000", "9999999999", "N/A", null);
        repository.create(consumidorFinal);
        return consumidorFinal;
    }

    public List<Customer> getAllCustomers() {
        return repository.findAll();
    }

    public Customer findById(String customerId) {
        return repository.findById(customerId);
    }

    public List<Customer> searchCustomers(String query) {
        return repository.search(query);
    }

    public Customer updateCustomer(
            String customerId,
            String name,
            String phone,
            String idNumber,
            String address,
            String birthDate) {
        Validation.requireText(customerId, "identificador del cliente");
        Customer updated =
                new Customer(
                        customerId.strip(),
                        sanitize(name),
                        sanitize(phone),
                        sanitize(idNumber),
                        sanitize(address),
                        sanitizeOptional(birthDate));
        repository.update(updated);
        return updated;
    }

    public boolean deleteCustomer(String customerId) {
        Validation.requireText(customerId, "identificador del cliente");
        return repository.delete(customerId.strip());
    }

    public int countCustomersWithBirthDate() {
        int count = 0;
        for (Customer customer : repository.findAll()) {
            if (customer.getBirthDate() != null && !customer.getBirthDate().isBlank()) {
                count++;
            }
        }
        return count;
    }

    private String generateNextCustomerId() {
        int maxNumber = 0;
        for (Customer customer : repository.findAll()) {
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
        while (repository.findById(candidate) != null) {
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

    @Override
    public int countRecords() {
        return repository.findAll().size();
    }
}
