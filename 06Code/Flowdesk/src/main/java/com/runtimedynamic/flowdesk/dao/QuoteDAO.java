package com.runtimedynamic.flowdesk.dao;

import com.runtimedynamic.flowdesk.model.OrderDetail;
import com.runtimedynamic.flowdesk.model.Quote;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 * DAO para la colección {@code quotes} (proformas emitidas) en MongoDB.
 */
public class QuoteDAO extends AbstractMongoDAO<Quote> {

    public QuoteDAO() {
        super(false);
    }

    public QuoteDAO(boolean memoryOnly) {
        super(memoryOnly);
    }

    @Override
    protected String getCollectionName() {
        return MongoConnection.COLLECTION_QUOTES;
    }

    @Override
    protected String getKeyField() {
        return "quoteId";
    }

    @Override
    protected String extractId(Quote entity) {
        return entity.getQuoteId();
    }

    @Override
    protected Document toDocument(Quote q) {
        List<Document> details = new ArrayList<>();
        for (OrderDetail detail : q.getDetails()) {
            details.add(new Document("itemName", detail.getItemName())
                    .append("description", detail.getDescription())
                    .append("quantity", detail.getQuantity())
                    .append("unitPrice", detail.getUnitPrice())
                    .append("subtotal", detail.calculateSubtotal()));
        }
        return new Document("quoteId", q.getQuoteId())
                .append("customerName", q.getCustomerName())
                .append("validityDays", q.getValidityDays())
                .append("discountPercent", q.getDiscountPercent())
                .append("includeIva", q.isIncludeIva())
                .append("subtotal", q.getSubtotal())
                .append("discountAmount", q.getDiscountAmount())
                .append("ivaAmount", q.getIvaAmount())
                .append("total", q.getTotal())
                .append("notes", q.getNotes())
                .append("date", q.getDate())
                .append("details", details);
    }

    @Override
    protected Quote fromDocument(Document doc) {
        List<OrderDetail> details = new ArrayList<>();
        if (doc.get("details") instanceof List<?> rawDetails) {
            for (Object obj : rawDetails) {
                if (obj instanceof Document dDoc) {
                    details.add(new OrderDetail(
                            MongoConnection.extractString(dDoc, "itemName"),
                            MongoConnection.extractString(dDoc, "description"),
                            MongoConnection.extractInt(dDoc, "quantity", 1),
                            MongoConnection.extractDouble(dDoc, "unitPrice")));
                }
            }
        }
        return new Quote(
                MongoConnection.extractString(doc, "quoteId"),
                MongoConnection.extractString(doc, "customerName"),
                MongoConnection.extractInt(doc, "validityDays", 15),
                MongoConnection.extractDouble(doc, "discountPercent"),
                Boolean.TRUE.equals(doc.getBoolean("includeIva")),
                MongoConnection.extractDouble(doc, "subtotal"),
                MongoConnection.extractDouble(doc, "discountAmount"),
                MongoConnection.extractDouble(doc, "ivaAmount"),
                MongoConnection.extractDouble(doc, "total"),
                MongoConnection.extractString(doc, "notes"),
                MongoConnection.extractDate(doc),
                details);
    }

    public List<Quote> findByCustomer(String customerName) {
        List<Quote> result = new ArrayList<>();
        if (customerName == null || customerName.isBlank()) {
            return result;
        }
        for (Quote quote : findAll()) {
            if (quote.getCustomerName().equalsIgnoreCase(customerName.trim())) {
                result.add(quote);
            }
        }
        return result;
    }

    public String nextId() {
        return nextFormattedId("PRO-");
    }
}
