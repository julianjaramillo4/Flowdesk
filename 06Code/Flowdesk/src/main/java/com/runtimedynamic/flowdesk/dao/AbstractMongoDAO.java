package com.runtimedynamic.flowdesk.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.UpdateOptions;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/**
 * Base común para DAOs respaldados por colecciones MongoDB con caché TTL y modo memoria para pruebas.
 */
public abstract class AbstractMongoDAO<T> implements IGenericDAO<T> {

    private static final long CACHE_TTL_MS = 10_000L;

    private final MongoConnection connection;
    private final boolean memoryOnly;
    private final List<T> memory = new ArrayList<>();
    private volatile List<T> cachedList = null;
    private volatile long cacheTimestamp = 0L;
    private volatile long cachedEpoch = -1L;

    protected AbstractMongoDAO() {
        this(false);
    }

    protected AbstractMongoDAO(boolean memoryOnly) {
        this.memoryOnly = memoryOnly;
        this.connection = memoryOnly ? null : MongoConnection.getInstance();
    }

    protected abstract String getCollectionName();

    protected abstract String getKeyField();

    protected abstract String extractId(T entity);

    protected abstract Document toDocument(T entity);

    protected abstract T fromDocument(Document doc);

    protected T copyEntity(T entity) {
        return entity;
    }

    protected final boolean useMongo() {
        return !memoryOnly && connection != null && connection.isConnected();
    }

    protected final MongoCollection<Document> getCollection() {
        return connection.getCollection(getCollectionName());
    }

    protected final void invalidateCache() {
        cachedList = null;
        cacheTimestamp = 0L;
    }

    @Override
    public void create(T entity) {
        if (entity == null) {
            return;
        }
        String id = extractId(entity);
        if (useMongo()) {
            Document doc = toDocument(entity);
            if (getCollection().find(Filters.eq(getKeyField(), id)).first() == null) {
                getCollection().insertOne(doc);
            } else {
                getCollection().replaceOne(
                        Filters.eq(getKeyField(), id),
                        doc,
                        new ReplaceOptions().upsert(true));
            }
            invalidateCache();
        } else {
            delete(id);
            memory.add(copyEntity(entity));
        }
    }

    @Override
    public List<T> findAll() {
        if (!useMongo()) {
            return copyList(memory);
        }
        long now = System.currentTimeMillis();
        long epoch = MongoConnection.getCacheEpoch();
        List<T> cached = cachedList;
        if (cached != null && cachedEpoch == epoch && (now - cacheTimestamp) < CACHE_TTL_MS) {
            return copyList(cached);
        }
        List<T> list = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            list.add(fromDocument(doc));
        }
        cachedList = copyList(list);
        cacheTimestamp = now;
        cachedEpoch = epoch;
        return list;
    }

    @Override
    public T findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (T entity : findAll()) {
            if (id.equalsIgnoreCase(extractId(entity))) {
                return entity;
            }
        }
        return null;
    }

    @Override
    public void update(T entity) {
        if (entity == null) {
            return;
        }
        String id = extractId(entity);
        if (useMongo()) {
            getCollection().updateOne(
                    Filters.eq(getKeyField(), id),
                    new Document("$set", toDocument(entity)),
                    new UpdateOptions().upsert(true));
            invalidateCache();
        } else {
            delete(id);
            memory.add(copyEntity(entity));
        }
    }

    @Override
    public boolean delete(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        if (useMongo()) {
            boolean removed = getCollection().deleteOne(Filters.eq(getKeyField(), id)).getDeletedCount() > 0;
            invalidateCache();
            return removed;
        }
        return memory.removeIf(item -> id.equalsIgnoreCase(extractId(item)));
    }

    protected final String nextFormattedId(String prefix) {
        int max = 0;
        for (T item : findAll()) {
            String digits = extractId(item).replaceAll("\\D+", "");
            if (!digits.isEmpty()) {
                try {
                    max = Math.max(max, Integer.parseInt(digits));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return prefix + String.format("%03d", max + 1);
    }

    private List<T> copyList(List<T> source) {
        List<T> copy = new ArrayList<>(source.size());
        for (T item : source) {
            copy.add(copyEntity(item));
        }
        return copy;
    }
}
