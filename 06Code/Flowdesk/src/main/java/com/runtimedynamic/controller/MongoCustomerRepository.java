package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import com.runtimedynamic.models.ValidationException;
import com.runtimedynamic.models.Customer;
import org.bson.Document;
import com.runtimedynamic.models.Validation;

public class MongoCustomerRepository extends AbstractMongoRepository<Customer> {

    public MongoCustomerRepository(MongoConnection connection) {
        super(connection);
    }

    @Override
    protected String getCollectionName() {
        return "customers";
    }

    @Override
    protected String getIdFieldName() {
        return "customerId";
    }

    @Override
    public void create(Customer entity) {
        Validation.requireValue(entity, "cliente");
        entity.validate();
        for (Customer existing : findAll()) {
            if (Validation.sameIdentifier(existing.getCustomerId(), entity.getCustomerId())) {
                throw new ValidationException("Ya existe un cliente con ese ID.");
            }
            if (Validation.sameIdentifier(existing.getIdNumber(), entity.getIdNumber())) {
                throw new ValidationException("Ya existe un cliente con esa cedula.");
            }
        }
        super.create(entity);
    }

    @Override
    public void update(Customer entity) {
        Validation.requireValue(entity, "cliente");
        entity.validate();
        for (Customer existing : findAll()) {
            if (!Validation.sameIdentifier(existing.getCustomerId(), entity.getCustomerId())
                    && Validation.sameIdentifier(existing.getIdNumber(), entity.getIdNumber())) {
                throw new ValidationException("Ya existe otro cliente con esa cedula.");
            }
        }
        super.update(entity);
    }

    @Override
    protected Document toDocument(Customer entity) {
        Document document =
                new Document("customerId", entity.getCustomerId())
                        .append("name", entity.getName())
                        .append("phone", entity.getPhone())
                        .append("idNumber", entity.getIdNumber())
                        .append("address", entity.getAddress());
        if (entity.getBirthDate() != null && !entity.getBirthDate().isBlank()) {
            document.append("birthDate", entity.getBirthDate());
        }
        return document;
    }

    @Override
    protected Customer fromDocument(Document document) {
        String customerId = document.getString("customerId");
        String name = document.getString("name");
        String phone = document.getString("phone");
        String idNumber = document.getString("idNumber");
        String address = document.getString("address");
        String birthDate = document.getString("birthDate");
        if (customerId == null
                || name == null
                || phone == null
                || idNumber == null
                || address == null) {
            return null;
        }
        return new Customer(customerId, name, phone, idNumber, address, birthDate);
    }

    @Override
    protected boolean matchesQuery(Customer entity, String normalizedQuery) {
        return entity.getCustomerId().toLowerCase().contains(normalizedQuery)
                || entity.getName().toLowerCase().contains(normalizedQuery)
                || entity.getIdNumber().toLowerCase().contains(normalizedQuery)
                || entity.getPhone().toLowerCase().contains(normalizedQuery)
                || entity.getAddress().toLowerCase().contains(normalizedQuery);
    }
}
