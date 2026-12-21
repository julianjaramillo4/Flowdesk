package com.runtimedynamic.flowdesk.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.runtimedynamic.flowdesk.model.OrderDetail;
import com.runtimedynamic.flowdesk.model.OrderPayment;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public class OrderDAO implements IGenericDAO<WorkOrder> {

    private static final long CACHE_TTL_MS = 10_000L;
    private static volatile List<WorkOrder> cachedList = null;
    private static volatile long cacheTimestamp = 0L;
    private static volatile long cachedEpoch = -1L;

    private final MongoConnection connection;
    private final boolean memoryOnly;
    private final List<WorkOrder> memory = new ArrayList<>();

    public OrderDAO() {
        this(false);
    }

    public OrderDAO(boolean memoryOnly) {
        this.memoryOnly = memoryOnly;
        this.connection = memoryOnly ? null : MongoConnection.getInstance();
        if (!useMongo() && !memoryOnly) {
            memory.add(new WorkOrder("WO-001", "Papelería Aurora", "Tarjetas de presentación", 2, 18.00, 36.00, 16.00, "IN_PROGRESS", "2026-12-02"));
        }
    }

    private static void invalidateCache() {
        cachedList = null;
        cacheTimestamp = 0L;
    }

    private boolean useMongo() {
        return !memoryOnly && connection != null && connection.isConnected();
    }

    @Override
    public void create(WorkOrder order) {
        if (useMongo()) {
            Document doc = toDocument(order);
            if (getCollection().find(Filters.eq("orderId", order.getOrderId())).first() != null) {
                throw new IllegalArgumentException("Ya existe una orden de trabajo con el ID " + order.getOrderId() + ".");
            }
            getCollection().insertOne(doc);
            new OrderDetailDAO().syncForOrder(order);
            new OrderPaymentDAO().syncForOrder(order);
            invalidateCache();
        } else {
            delete(order.getOrderId());
            memory.add(order.copy());
        }
    }

    @Override
    public List<WorkOrder> findAll() {
        if (!useMongo()) {
            List<WorkOrder> copy = new ArrayList<>();
            for (WorkOrder order : memory) {
                copy.add(order.copy());
            }
            return copy;
        }
        long now = System.currentTimeMillis();
        long epoch = MongoConnection.getCacheEpoch();
        List<WorkOrder> cached = cachedList;
        if (cached != null && cachedEpoch == epoch && (now - cacheTimestamp) < CACHE_TTL_MS) {
            List<WorkOrder> copy = new ArrayList<>();
            for (WorkOrder order : cached) {
                copy.add(order.copy());
            }
            return copy;
        }
        List<WorkOrder> list = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            list.add(fromDocument(doc));
        }
        cachedList = new ArrayList<>();
        for (WorkOrder order : list) {
            cachedList.add(order.copy());
        }
        cacheTimestamp = now;
        cachedEpoch = epoch;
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
        if (useMongo()) {
            getCollection().updateOne(
                    Filters.eq("orderId", order.getOrderId()),
                    new Document("$set", toDocument(order)));
            new OrderDetailDAO().syncForOrder(order);
            new OrderPaymentDAO().syncForOrder(order);
            invalidateCache();
        } else {
            delete(order.getOrderId());
            memory.add(order.copy());
        }
    }

    @Override
    public boolean delete(String id) {
        if (useMongo()) {
            boolean removed = getCollection().deleteOne(Filters.eq("orderId", id)).getDeletedCount() > 0;
            new OrderDetailDAO().deleteByOrderId(id);
            new OrderPaymentDAO().deleteByOrderId(id);
            invalidateCache();
            return removed;
        }
        return memory.removeIf(o -> o.getOrderId().equalsIgnoreCase(id));
    }

    private MongoCollection<Document> getCollection() {
        return connection.getCollection(MongoConnection.COLLECTION_ORDERS);
    }

    private Document toDocument(WorkOrder o) {
        List<Document> details = new ArrayList<>();
        for (OrderDetail detail : o.getDetails()) {
            details.add(new Document("itemName", detail.getItemName())
                    .append("description", detail.getDescription())
                    .append("quantity", detail.getQuantity())
                    .append("unitPrice", detail.getUnitPrice())
                    .append("subtotal", detail.calculateSubtotal()));
        }
        if (details.isEmpty()) {
            details.add(new Document("itemName", o.getItemName())
                    .append("quantity", o.getQuantity())
                    .append("unitPrice", o.getUnitPrice()));
        }
        List<Document> payments = new ArrayList<>();
        for (OrderPayment payment : o.getPayments()) {
            payments.add(new Document("paymentId", payment.getPaymentId())
                    .append("orderId", payment.getOrderId())
                    .append("amount", payment.getAmount())
                    .append("paymentMethod", payment.getPaymentMethod())
                    .append("date", payment.getDate()));
        }
        return new Document("orderId", o.getOrderId())
                .append("customer", new Document("name", o.getCustomerName()))
                .append("itemName", o.getItemName())
                .append("quantity", o.getQuantity())
                .append("unitPrice", o.getUnitPrice())
                .append("total", o.getTotal())
                .append("balance", o.getBalance())
                .append("status", o.getStatus())
                .append("date", o.getDate())
                .append("details", details)
                .append("payments", payments);
    }

    private WorkOrder fromDocument(Document doc) {
        String customerName = "";
        Object customerObj = doc.get("customer");
        if (customerObj instanceof Document cDoc) {
            customerName = safe(cDoc.getString("name"));
        } else if (customerObj instanceof String s) {
            customerName = s;
        }
        List<OrderDetail> details = new ArrayList<>();
        if (doc.get("details") instanceof List<?> rawDetails) {
            for (Object obj : rawDetails) {
                if (obj instanceof Document dDoc) {
                    String dName = safe(dDoc.getString("itemName"));
                    String dDesc = safe(dDoc.getString("description"));
                    int dQty = MongoConnection.extractInt(dDoc, "quantity", 1);
                    double dPrice = MongoConnection.extractDouble(dDoc, "unitPrice");
                    if (!dName.isEmpty()) {
                        details.add(new OrderDetail(dName, dDesc, dQty, dPrice));
                    }
                }
            }
        }
        List<OrderPayment> payments = new ArrayList<>();
        if (doc.get("payments") instanceof List<?> rawPayments) {
            for (Object obj : rawPayments) {
                if (obj instanceof Document pDoc) {
                    payments.add(new OrderPayment(
                            safeObj(pDoc.get("paymentId")),
                            safeObj(pDoc.get("orderId")),
                            MongoConnection.extractDouble(pDoc, "amount"),
                            safeObj(pDoc.get("paymentMethod")),
                            MongoConnection.extractDate(pDoc)));
                }
            }
        }
        String itemName = safe(doc.getString("itemName"));
        int quantity = MongoConnection.extractInt(doc, "quantity", 1);
        double unitPrice = MongoConnection.extractDouble(doc, "unitPrice");
        if (itemName.isEmpty() && !details.isEmpty()) {
            OrderDetail first = details.get(0);
            itemName = first.getItemName();
            quantity = first.getQuantity();
            unitPrice = first.getUnitPrice();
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
                MongoConnection.extractDate(doc),
                details,
                payments);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String safeObj(Object value) {
        return value == null ? "" : value.toString();
    }
}
