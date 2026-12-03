package com.runtimedynamic.printflow.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.printflow.model.CashMovement;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public class MovementDAO implements IGenericDAO<CashMovement> {

    private final MongoConnection connection = MongoConnection.getInstance();
    private final List<CashMovement> memory = new ArrayList<>();

    public MovementDAO() {
        if (!connection.isConnected()) {
            memory.add(new CashMovement("CM-001", "INCOME", 100.00, "CASH", "Fondo inicial de caja", "2026-12-02"));
        }
    }

    @Override
    public void create(CashMovement movement) {
        if (connection.isConnected()) {
            getCollection().replaceOne(
                    Filters.eq("movementId", movement.getMovementId()),
                    toDocument(movement),
                    new ReplaceOptions().upsert(true));
        } else {
            memory.add(movement);
        }
    }

    @Override
    public List<CashMovement> findAll() {
        if (!connection.isConnected()) {
            return new ArrayList<>(memory);
        }
        List<CashMovement> list = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            list.add(fromDocument(doc));
        }
        return list;
    }

    @Override
    public CashMovement findById(String id) {
        for (CashMovement movement : findAll()) {
            if (movement.getMovementId().equalsIgnoreCase(id)) {
                return movement;
            }
        }
        return null;
    }

    @Override
    public void update(CashMovement movement) {
        if (connection.isConnected()) {
            getCollection().replaceOne(Filters.eq("movementId", movement.getMovementId()), toDocument(movement));
        } else {
            delete(movement.getMovementId());
            memory.add(movement);
        }
    }

    @Override
    public boolean delete(String id) {
        if (connection.isConnected()) {
            return getCollection().deleteOne(Filters.eq("movementId", id)).getDeletedCount() > 0;
        }
        return memory.removeIf(m -> m.getMovementId().equalsIgnoreCase(id));
    }

    private MongoCollection<Document> getCollection() {
        return connection.getCollection("movements");
    }

    private Document toDocument(CashMovement m) {
        return new Document("movementId", m.getMovementId())
                .append("type", m.getType())
                .append("amount", m.getAmount())
                .append("paymentMethod", m.getPaymentMethod())
                .append("reason", m.getReason())
                .append("date", m.getDate());
    }

    private CashMovement fromDocument(Document doc) {
        return new CashMovement(
                safe(doc.getString("movementId")),
                safe(doc.getString("type")),
                MongoConnection.extractDouble(doc, "amount"),
                safe(doc.getString("paymentMethod")),
                safe(doc.getString("reason")),
                MongoConnection.extractDate(doc));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
