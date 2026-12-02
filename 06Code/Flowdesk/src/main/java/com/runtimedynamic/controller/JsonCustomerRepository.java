package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import com.runtimedynamic.models.ValidationException;
import java.util.ArrayList;
import java.util.List;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.ICrudRepository;
import com.runtimedynamic.models.Validation;

public class JsonCustomerRepository implements ICrudRepository<Customer> {

    @Override
    public void create(Customer entity) {
        Validation.requireValue(entity, "cliente");
        entity.register();
        DataManager.saveList(Customer.getAll(), "customers");
    }

    @Override
    public List<Customer> findAll() {
        return new ArrayList<>(Customer.getAll());
    }

    @Override
    public Customer findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (Customer customer : Customer.getAll()) {
            if (Validation.sameIdentifier(customer.getCustomerId(), id)) {
                return customer;
            }
        }
        return null;
    }

    @Override
    public List<Customer> search(String query) {
        List<Customer> all = findAll();
        if (query == null || query.isBlank()) {
            return all;
        }
        String normalized = query.strip().toLowerCase();
        List<Customer> result = new ArrayList<>();
        for (Customer customer : all) {
            if (customer.getCustomerId().toLowerCase().contains(normalized)
                    || customer.getName().toLowerCase().contains(normalized)
                    || customer.getIdNumber().toLowerCase().contains(normalized)
                    || customer.getPhone().toLowerCase().contains(normalized)
                    || customer.getAddress().toLowerCase().contains(normalized)) {
                result.add(customer);
            }
        }
        return result;
    }

    @Override
    public void update(Customer entity) {
        Validation.requireValue(entity, "cliente");
        entity.validate();
        List<Customer> customers = Customer.getAll();
        int targetIndex = -1;
        for (int i = 0; i < customers.size(); i++) {
            Customer current = customers.get(i);
            if (Validation.sameIdentifier(current.getCustomerId(), entity.getCustomerId())) {
                targetIndex = i;
            } else if (Validation.sameIdentifier(current.getIdNumber(), entity.getIdNumber())) {
                throw new ValidationException("Ya existe otro cliente con esa cedula.");
            }
        }
        if (targetIndex < 0) {
            throw new ValidationException("Cliente no encontrado para actualizar.");
        }
        customers.set(targetIndex, entity);
        DataManager.saveList(customers, "customers");
    }

    @Override
    public boolean delete(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        boolean removed =
                Customer.getAll()
                        .removeIf(customer -> Validation.sameIdentifier(customer.getCustomerId(), id));
        if (removed) {
            DataManager.saveList(Customer.getAll(), "customers");
        }
        return removed;
    }

    @Override
    public String getStorageSource() {
        return "JSON Local (datos_flowdesk)";
    }
}
