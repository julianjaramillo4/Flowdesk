package com.runtimedynamic.flowdesk.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.flowdesk.model.Customer;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public class CustomerDAO implements IGenericDAO<Customer> {

    private static final long CACHE_TTL_MS = 10_000L;
    private static volatile List<Customer> cachedList = null;
    private static volatile long cacheTimestamp = 0L;
    private static volatile long cachedEpoch = -1L;

    private final MongoConnection connection = MongoConnection.getInstance();
    private final List<Customer> memory = new ArrayList<>();

    public CustomerDAO() {
        if (!connection.isConnected()) {
            memory.add(new Customer("C-001", "Papelería Aurora", "0984281659", "1712345678", "Tumbaco Centro", "1992-04-15"));
            memory.add(new Customer("C-002", "Distribuidora Del Valle", "0995123456", "1734567890", "Av. Interoceánica Km 14", "1995-11-08"));
        }
    }

    private static void invalidateCache() {
        cachedList = null;
        cacheTimestamp = 0L;
    }

    @Override
    public void create(Customer customer) {
        if (connection.isConnected()) {
            Document doc = toDocument(customer);
            if (getCollection().find(Filters.eq("customerId", customer.getCustomerId())).first() == null) {
                getCollection().insertOne(doc);
            } else {
                getCollection().replaceOne(
                        Filters.eq("customerId", customer.getCustomerId()),
                        doc,
                        new ReplaceOptions().upsert(true));
            }
            invalidateCache();
        } else {
            memory.add(customer);
        }
    }

    @Override
    public List<Customer> findAll() {
        if (!connection.isConnected()) {
            return new ArrayList<>(memory);
        }
        long now = System.currentTimeMillis();
        long epoch = MongoConnection.getCacheEpoch();
        List<Customer> cached = cachedList;
        if (cached != null && cachedEpoch == epoch && (now - cacheTimestamp) < CACHE_TTL_MS) {
            return new ArrayList<>(cached);
        }
        List<Customer> list = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            list.add(fromDocument(doc));
        }
        cachedList = new ArrayList<>(list);
        cacheTimestamp = now;
        cachedEpoch = epoch;
        return list;
    }

    @Override
    public Customer findById(String id) {
        for (Customer customer : findAll()) {
            if (customer.getCustomerId().equalsIgnoreCase(id)) {
                return customer;
            }
        }
        return null;
    }

    @Override
    public void update(Customer customer) {
        if (connection.isConnected()) {
            getCollection().updateOne(
                    Filters.eq("customerId", customer.getCustomerId()),
                    new Document("$set", toDocument(customer)));
            invalidateCache();
        } else {
            delete(customer.getCustomerId());
            memory.add(customer);
        }
    }

    @Override
    public boolean delete(String id) {
        if (connection.isConnected()) {
            boolean removed = getCollection().deleteOne(Filters.eq("customerId", id)).getDeletedCount() > 0;
            invalidateCache();
            return removed;
        }
        return memory.removeIf(c -> c.getCustomerId().equalsIgnoreCase(id));
    }

    private MongoCollection<Document> getCollection() {
        return connection.getCollection(MongoConnection.COLLECTION_CUSTOMERS);
    }

    private Document toDocument(Customer c) {
        return new Document("customerId", c.getCustomerId())
                .append("name", c.getName())
                .append("phone", c.getPhone())
                .append("idNumber", c.getIdNumber())
                .append("address", c.getAddress())
                .append("birthDate", c.getBirthDate());
    }

    private Customer fromDocument(Document doc) {
        return new Customer(
                safe(doc.getString("customerId")),
                safe(doc.getString("name")),
                safe(doc.getString("phone")),
                safe(doc.getString("idNumber")),
                safe(doc.getString("address")),
                safe(doc.getString("birthDate")));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
