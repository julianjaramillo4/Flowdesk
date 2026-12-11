package com.runtimedynamic.flowdesk.dao;

import com.mongodb.client.model.Filters;
import com.runtimedynamic.flowdesk.model.OrderDetail;
import com.runtimedynamic.flowdesk.model.WorkOrder;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 * DAO para la colección {@code order_details} en MongoDB.
 */
public class OrderDetailDAO extends AbstractMongoDAO<OrderDetail> {

    public OrderDetailDAO() {
        super(false);
    }

    public OrderDetailDAO(boolean memoryOnly) {
        super(memoryOnly);
    }

    @Override
    protected String getCollectionName() {
        return MongoConnection.COLLECTION_ORDER_DETAILS;
    }

    @Override
    protected String getKeyField() {
        return "detailId";
    }

    @Override
    protected String extractId(OrderDetail entity) {
        return entity.getDetailId();
    }

    @Override
    protected Document toDocument(OrderDetail d) {
        return new Document("detailId", d.getDetailId())
                .append("orderId", d.getOrderId())
                .append("itemName", d.getItemName())
                .append("description", d.getDescription())
                .append("quantity", d.getQuantity())
                .append("unitPrice", d.getUnitPrice())
                .append("subtotal", d.calculateSubtotal());
    }

    @Override
    protected OrderDetail fromDocument(Document doc) {
        return new OrderDetail(
                MongoConnection.extractString(doc, "detailId"),
                MongoConnection.extractString(doc, "orderId"),
                MongoConnection.extractString(doc, "itemName"),
                MongoConnection.extractString(doc, "description"),
                MongoConnection.extractInt(doc, "quantity", 1),
                MongoConnection.extractDouble(doc, "unitPrice"));
    }

    public List<OrderDetail> findByOrderId(String orderId) {
        List<OrderDetail> result = new ArrayList<>();
        if (orderId == null || orderId.isBlank()) {
            return result;
        }
        for (OrderDetail detail : findAll()) {
            if (orderId.equalsIgnoreCase(detail.getOrderId())) {
                result.add(detail);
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
            for (OrderDetail existing : findByOrderId(orderId)) {
                delete(existing.getDetailId());
            }
        }
    }

    public void syncForOrder(WorkOrder order) {
        if (order == null || order.getOrderId() == null || order.getOrderId().isBlank()) {
            return;
        }
        deleteByOrderId(order.getOrderId());
        List<OrderDetail> details = order.getDetails();
        int idx = 1;
        for (OrderDetail detail : details) {
            String detailId = detail.getDetailId().isBlank()
                    ? order.getOrderId() + "-D" + String.format("%02d", idx)
                    : detail.getDetailId();
            detail.setDetailId(detailId);
            detail.setOrderId(order.getOrderId());
            create(detail);
            idx++;
        }
    }
}
