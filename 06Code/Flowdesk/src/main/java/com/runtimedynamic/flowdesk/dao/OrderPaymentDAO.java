package com.runtimedynamic.flowdesk.dao;

import com.mongodb.client.model.Filters;
import com.runtimedynamic.flowdesk.model.OrderPayment;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 * DAO para la colección {@code order_payments} en MongoDB.
 */
public class OrderPaymentDAO extends AbstractMongoDAO<OrderPayment> {

    public OrderPaymentDAO() {
        super(false);
    }

    public OrderPaymentDAO(boolean memoryOnly) {
        super(memoryOnly);
    }

    @Override
    protected String getCollectionName() {
        return MongoConnection.COLLECTION_ORDER_PAYMENTS;
    }

    @Override
    protected String getKeyField() {
        return "paymentId";
    }

    @Override
    protected String extractId(OrderPayment entity) {
        return entity.getPaymentId();
    }

    @Override
    protected Document toDocument(OrderPayment p) {
        return new Document("paymentId", p.getPaymentId())
                .append("orderId", p.getOrderId())
                .append("amount", p.getAmount())
                .append("paymentMethod", p.getPaymentMethod())
                .append("date", p.getDate());
    }

    @Override
    protected OrderPayment fromDocument(Document doc) {
        return new OrderPayment(
                MongoConnection.extractString(doc, "paymentId"),
                MongoConnection.extractString(doc, "orderId"),
                MongoConnection.extractDouble(doc, "amount"),
                MongoConnection.extractString(doc, "paymentMethod"),
                MongoConnection.extractDate(doc));
    }

    public List<OrderPayment> findByOrderId(String orderId) {
        List<OrderPayment> result = new ArrayList<>();
        if (orderId == null || orderId.isBlank()) {
            return result;
        }
        for (OrderPayment payment : findAll()) {
            if (orderId.equalsIgnoreCase(payment.getOrderId())) {
                result.add(payment);
            }
        }
        return result;
    }

    public void deleteByOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return;
        }
        if (useMongo()) {
            getCollection().deleteMany(Filters.eq("orderId", orderId));
            invalidateCache();
        } else {
            for (OrderPayment existing : findByOrderId(orderId)) {
                delete(existing.getPaymentId());
            }
        }
    }

    public void syncForOrder(WorkOrder order) {
        if (order == null || order.getOrderId() == null || order.getOrderId().isBlank()) {
            return;
        }
        deleteByOrderId(order.getOrderId());
        for (OrderPayment payment : order.getPayments()) {
            if (payment.getOrderId() == null || payment.getOrderId().isBlank()) {
                payment.setOrderId(order.getOrderId());
            }
            create(payment);
        }
    }
}
