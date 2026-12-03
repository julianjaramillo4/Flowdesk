package com.runtimedynamic.flowdesk.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.flowdesk.model.CashMovement;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public class MovementDAO implements IGenericDAO<CashMovement> {

    private final MongoConnection connection;
    private final boolean memoryOnly;
    private final List<CashMovement> memory = new ArrayList<>();

    public MovementDAO() {
        this(false);
    }

    public MovementDAO(boolean memoryOnly) {
        this.memoryOnly = memoryOnly;
        this.connection = memoryOnly ? null : MongoConnection.getInstance();
        if (!useMongo() && !memoryOnly) {
            memory.add(new CashMovement("CM-001", "INCOME", 100.00, "CASH", "Fondo inicial de caja", "2026-12-02"));
        }
    }

    private boolean useMongo() {
        return !memoryOnly && connection != null && connection.isConnected();
    }

    @Override
    public void create(CashMovement movement) {
        if (useMongo()) {
            getCollection().replaceOne(
                    Filters.eq("movementId", movement.getMovementId()),
                    toDocument(movement),
                    new ReplaceOptions().upsert(true));
        } else {
            delete(movement.getMovementId());
            memory.add(movement);
        }
    }

    @Override
    public List<CashMovement> findAll() {
        if (!useMongo()) {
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
        if (useMongo()) {
            getCollection().replaceOne(Filters.eq("movementId", movement.getMovementId()), toDocument(movement));
        } else {
            delete(movement.getMovementId());
            memory.add(movement);
        }
    }

    @Override
    public boolean delete(String id) {
        if (useMongo()) {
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
                .append("date", m.getDate())
                .append("referenceOrderId", m.getReferenceOrderId())
                .append("referencePaymentId", m.getReferencePaymentId());
    }

    private CashMovement fromDocument(Document doc) {
        return new CashMovement(
                safeObj(doc.get("movementId")),
                safeObj(doc.get("type")),
                MongoConnection.extractDouble(doc, "amount"),
                safeObj(doc.get("paymentMethod")),
                safeObj(doc.get("reason")),
                MongoConnection.extractDate(doc),
                safeObj(doc.get("referenceOrderId")),
                safeObj(doc.get("referencePaymentId")));
    }

    private String safeObj(Object value) {
        return value == null ? "" : value.toString();
    }
}
