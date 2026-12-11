package com.runtimedynamic.flowdesk.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.flowdesk.model.Category;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bson.Document;

public class CategoryDAO implements IGenericDAO<Category> {

    private static final long CACHE_TTL_MS = 10_000L;
    private static volatile boolean seeded = false;
    private static volatile List<Category> cachedList = null;
    private static volatile long cacheTimestamp = 0L;
    private static volatile long cachedEpoch = -1L;

    private final MongoConnection connection = MongoConnection.getInstance();
    private final List<Category> memory = new ArrayList<>();

    public CategoryDAO() {
        ensureBrochureCategories();
    }

    private void ensureBrochureCategories() {
        if (seeded) {
            return;
        }
        synchronized (CategoryDAO.class) {
            if (seeded) {
                return;
            }
            seeded = true;
            List<Category> defaults = List.of(
                    new Category("CAT-001", "Material Administrativo SRI", "Facturas, notas de venta, retenciones, guías de remisión"),
                    new Category("CAT-002", "Papelería Empresarial", "Tarjetas de presentación, hojas y sobres membretados, carpetas, sellos"),
                    new Category("CAT-003", "Material Publicitario", "Volantes, dípticos, trípticos, flyers, afiches, etiquetas"),
                    new Category("CAT-004", "Publicidad Exterior", "Rótulos luminosos, gigantografías en lona, señalética, corte láser"),
                    new Category("CAT-005", "Copiado y Acabados", "Copias B/N y color, anillados, encuadernados, laminado, diseño gráfico"));
            Set<String> existingIds = new HashSet<>();
            for (Category c : findAll()) {
                existingIds.add(c.getCategoryId().toUpperCase());
            }
            for (Category category : defaults) {
                if (!existingIds.contains(category.getCategoryId().toUpperCase())) {
                    create(category);
                }
            }
        }
    }

    private static void invalidateCache() {
        cachedList = null;
        cacheTimestamp = 0L;
    }

    @Override
    public void create(Category category) {
        if (connection.isConnected()) {
            Document doc = toDocument(category);
            if (getCollection().find(Filters.eq("categoryId", category.getCategoryId())).first() == null) {
                getCollection().insertOne(doc);
            } else {
                getCollection().replaceOne(
                        Filters.eq("categoryId", category.getCategoryId()),
                        doc,
                        new ReplaceOptions().upsert(true));
            }
            invalidateCache();
        } else {
            delete(category.getCategoryId());
            memory.add(category);
        }
    }

    @Override
    public List<Category> findAll() {
        if (!connection.isConnected()) {
            return new ArrayList<>(memory);
        }
        long now = System.currentTimeMillis();
        long epoch = MongoConnection.getCacheEpoch();
        List<Category> cached = cachedList;
        if (cached != null && cachedEpoch == epoch && (now - cacheTimestamp) < CACHE_TTL_MS) {
            return new ArrayList<>(cached);
        }
        List<Category> list = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            list.add(fromDocument(doc));
        }
        cachedList = new ArrayList<>(list);
        cacheTimestamp = now;
        cachedEpoch = epoch;
        return list;
    }

    @Override
    public Category findById(String id) {
        for (Category category : findAll()) {
            if (category.getCategoryId().equalsIgnoreCase(id)) {
                return category;
            }
        }
        return null;
    }

    @Override
    public void update(Category category) {
        if (connection.isConnected()) {
            getCollection().updateOne(
                    Filters.eq("categoryId", category.getCategoryId()),
                    new Document("$set", toDocument(category)));
            invalidateCache();
        } else {
            delete(category.getCategoryId());
            memory.add(category);
        }
    }

    @Override
    public boolean delete(String id) {
        if (connection.isConnected()) {
            boolean removed = getCollection().deleteOne(Filters.eq("categoryId", id)).getDeletedCount() > 0;
            invalidateCache();
            return removed;
        }
        return memory.removeIf(c -> c.getCategoryId().equalsIgnoreCase(id));
    }

    private MongoCollection<Document> getCollection() {
        return connection.getCollection(MongoConnection.COLLECTION_CATEGORIES);
    }

    private Document toDocument(Category category) {
        return new Document("categoryId", category.getCategoryId())
                .append("name", category.getName())
                .append("description", category.getDescription());
    }

    private Category fromDocument(Document doc) {
        return new Category(
                safe(doc.getString("categoryId")),
                safe(doc.getString("name")),
                safe(doc.getString("description")));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
