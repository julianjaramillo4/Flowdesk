package com.runtimedynamic.flowdesk.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public class OrderDAO implements IGenericDAO<WorkOrder> {

    private final MongoConnection connection = MongoConnection.getInstance();
    private final List<WorkOrder> memory = new ArrayList<>();

    public OrderDAO() {
        if (!connection.isConnected()) {
            memory.add(new WorkOrder("WO-001", "Papelería Aurora", "Tarjetas de presentación", 2, 18.00, 36.00, 16.00, "IN_PROGRESS", "2026-12-02"));
        }
    }

    @Override
    public void create(WorkOrder order) {
        if (connection.isConnected()) {
            getCollection().replaceOne(
                    Filters.eq("orderId", order.getOrderId()),
                    toDocument(order),
                    new ReplaceOptions().upsert(true));
        } else {
            memory.add(order);
        }
    }

    @Override
    public List<WorkOrder> findAll() {
        if (!connection.isConnected()) {
            return new ArrayList<>(memory);
        }
        List<WorkOrder> list = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            list.add(fromDocument(doc));
        }
        return list;
    }

    @Override
    public WorkOrder findById(String id) {
        for (WorkOrder order : findAll()) {
            if (order.getOrderId().equalsIgnoreCase(id)) {
                return order;
            }
        }
        return null;
    }

    @Override
    public void update(WorkOrder order) {
        if (connection.isConnected()) {
            getCollection().replaceOne(Filters.eq("orderId", order.getOrderId()), toDocument(order));
        } else {
            delete(order.getOrderId());
            memory.add(order);
        }
    }

    @Override
    public boolean delete(String id) {
        if (connection.isConnected()) {
            return getCollection().deleteOne(Filters.eq("orderId", id)).getDeletedCount() > 0;
        }
        return memory.removeIf(o -> o.getOrderId().equalsIgnoreCase(id));
    }

    private MongoCollection<Document> getCollection() {
        return connection.getCollection("orders");
    }

    private Document toDocument(WorkOrder o) {
        List<Document> details = new ArrayList<>();
        details.add(new Document("itemName", o.getItemName())
                .append("quantity", o.getQuantity())
                .append("unitPrice", o.getUnitPrice()));
        return new Document("orderId", o.getOrderId())
                .append("customer", new Document("name", o.getCustomerName()))
                .append("itemName", o.getItemName())
                .append("quantity", o.getQuantity())
                .append("unitPrice", o.getUnitPrice())
                .append("total", o.getTotal())
                .append("balance", o.getBalance())
                .append("status", o.getStatus())
                .append("date", o.getDate())
                .append("details", details);
    }

    @SuppressWarnings("unchecked")
    private WorkOrder fromDocument(Document doc) {
        String customerName = "";
        Object customerObj = doc.get("customer");
        if (customerObj instanceof Document cDoc) {
            customerName = safe(cDoc.getString("name"));
        } else if (customerObj instanceof String s) {
            customerName = s;
        }
        String itemName = safe(doc.getString("itemName"));
        int quantity = doc.getInteger("quantity", 1);
        double unitPrice = MongoConnection.extractDouble(doc, "unitPrice");
        if (itemName.isEmpty() && doc.get("details") instanceof List<?> details && !details.isEmpty()) {
            Object first = details.get(0);
            if (first instanceof Document dDoc) {
                itemName = safe(dDoc.getString("itemName"));
                quantity = dDoc.getInteger("quantity", 1);
                unitPrice = MongoConnection.extractDouble(dDoc, "unitPrice");
            }
        }
        return new WorkOrder(
                safe(doc.getString("orderId")),
                customerName,
                itemName,
                quantity,
                unitPrice,
                MongoConnection.extractDouble(doc, "total"),
                MongoConnection.extractDouble(doc, "balance"),
                safe(doc.getString("status")),
                MongoConnection.extractDate(doc));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
