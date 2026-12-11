package com.runtimedynamic.flowdesk.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.flowdesk.model.CatalogItem;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bson.Document;

public class CatalogDAO implements IGenericDAO<CatalogItem> {

    private static final long CACHE_TTL_MS = 10_000L;
    private static volatile boolean seeded = false;
    private static volatile List<CatalogItem> cachedList = null;
    private static volatile long cacheTimestamp = 0L;
    private static volatile long cachedEpoch = -1L;

    private final MongoConnection connection = MongoConnection.getInstance();
    private final List<CatalogItem> memory = new ArrayList<>();

    public CatalogDAO() {
        ensureBrochureCatalog();
    }

    private void ensureBrochureCatalog() {
        if (seeded) {
            return;
        }
        synchronized (CatalogDAO.class) {
            if (seeded) {
                return;
            }
            seeded = true;
            List<CatalogItem> defaults = List.of(
                    new CatalogItem("IT-001", "Facturas SRI (Bloc x 100)", "Facturas autorizadas por el SRI", 14.50, "PRODUCT", "Material Administrativo SRI"),
                    new CatalogItem("IT-002", "Notas de Venta (Bloc x 100)", "Notas de venta autorizadas SRI", 12.00, "PRODUCT", "Material Administrativo SRI"),
                    new CatalogItem("IT-003", "Comprobantes de Retención (Bloc x 100)", "Comprobantes de retención SRI", 13.50, "PRODUCT", "Material Administrativo SRI"),
                    new CatalogItem("IT-004", "Guías de Remisión (Bloc x 100)", "Guías de remisión autorizadas", 14.00, "PRODUCT", "Material Administrativo SRI"),
                    new CatalogItem("IT-005", "Tarjetas de Presentación (100 u.)", "Impresión full color en cartulina", 15.00, "PRODUCT", "Papelería Empresarial"),
                    new CatalogItem("IT-006", "Hojas Membretadas (100 u.)", "Papelería corporativa a color", 18.00, "PRODUCT", "Papelería Empresarial"),
                    new CatalogItem("IT-007", "Carpetas Corporativas (50 u.)", "Carpetas con bolsillo personalizado", 45.00, "PRODUCT", "Papelería Empresarial"),
                    new CatalogItem("IT-008", "Sellos de Caucho", "Sello automático personalizado", 12.00, "PRODUCT", "Papelería Empresarial"),
                    new CatalogItem("IT-009", "Hojas Volantes / Flyers (500 u.)", "Impresión publicitaria full color", 28.00, "PRODUCT", "Material Publicitario"),
                    new CatalogItem("IT-010", "Dípticos / Trípticos (250 u.)", "Folletos plegados en papel couché", 35.00, "PRODUCT", "Material Publicitario"),
                    new CatalogItem("IT-011", "Etiquetas y Adhesivos (100 u.)", "Stickers troquelados personalizados", 16.00, "PRODUCT", "Material Publicitario"),
                    new CatalogItem("IT-012", "Boletos para Rifa (100 u.)", "Numerados y perforados", 10.00, "PRODUCT", "Material Publicitario"),
                    new CatalogItem("IT-013", "Gigantografía en Lona (m2)", "Impresión gran formato para exterior", 18.00, "CUSTOM", "Publicidad Exterior"),
                    new CatalogItem("IT-014", "Rótulo Luminoso", "Fabricación e instalación publicitaria", 120.00, "CUSTOM", "Publicidad Exterior"),
                    new CatalogItem("IT-015", "Corte y Grabado Láser", "Corte personalizado en acrílico o MDF", 30.00, "CUSTOM", "Publicidad Exterior"),
                    new CatalogItem("IT-016", "Copias B/N y Color", "Servicio rápido de fotocopiado", 0.15, "SERVICE", "Copiado y Acabados"),
                    new CatalogItem("IT-017", "Anillado y Encuadernado", "Acabado para documentos y tesis", 3.50, "SERVICE", "Copiado y Acabados"),
                    new CatalogItem("IT-018", "Laminado Mate / Brillante", "Protección plástica para impresiones", 2.50, "SERVICE", "Copiado y Acabados"),
                    new CatalogItem("IT-019", "Diseño Gráfico Profesional", "Arte publicitario e identidad visual", 15.00, "SERVICE", "Copiado y Acabados"));
            Set<String> existingIds = new HashSet<>();
            for (CatalogItem existing : findAll()) {
                existingIds.add(existing.getId().toUpperCase());
            }
            for (CatalogItem item : defaults) {
                if (!existingIds.contains(item.getId().toUpperCase())) {
                    create(item);
                }
            }
        }
    }

    private static void invalidateCache() {
        cachedList = null;
        cacheTimestamp = 0L;
    }

    @Override
    public void create(CatalogItem item) {
        if (connection.isConnected()) {
            MongoCollection<Document> col = getCollectionForType(item.getItemType());
            Document doc = toDocument(item);
            if (col.find(Filters.eq("id", item.getId())).first() == null) {
                col.insertOne(doc);
            } else {
                col.replaceOne(
                        Filters.eq("id", item.getId()),
                        doc,
                        new ReplaceOptions().upsert(true));
            }
            invalidateCache();
        } else {
            delete(item.getId());
            memory.add(item);
        }
    }

    @Override
    public List<CatalogItem> findAll() {
        if (!connection.isConnected()) {
            return new ArrayList<>(memory);
        }
        long now = System.currentTimeMillis();
        long epoch = MongoConnection.getCacheEpoch();
        List<CatalogItem> cached = cachedList;
        if (cached != null && cachedEpoch == epoch && (now - cacheTimestamp) < CACHE_TTL_MS) {
            return new ArrayList<>(cached);
        }
        List<CatalogItem> list = new ArrayList<>();
        for (Document doc : connection.getCollection(MongoConnection.COLLECTION_PRODUCTS).find()) {
            list.add(fromDocument(doc, "PRODUCT"));
        }
        for (Document doc : connection.getCollection(MongoConnection.COLLECTION_SERVICES).find()) {
            list.add(fromDocument(doc, "SERVICE"));
        }
        for (Document doc : connection.getCollection(MongoConnection.COLLECTION_CUSTOM_ITEMS).find()) {
            list.add(fromDocument(doc, "CUSTOM"));
        }
        cachedList = new ArrayList<>(list);
        cacheTimestamp = now;
        cachedEpoch = epoch;
        return list;
    }

    @Override
    public CatalogItem findById(String id) {
        for (CatalogItem item : findAll()) {
            if (item.getId().equalsIgnoreCase(id)) {
                return item;
            }
        }
        return null;
    }

    @Override
    public void update(CatalogItem item) {
        if (connection.isConnected()) {
            MongoCollection<Document> targetCollection = getCollectionForType(item.getItemType());
            long matched = targetCollection.updateOne(
                    Filters.eq("id", item.getId()),
                    new Document("$set", toDocument(item))).getMatchedCount();
            if (matched == 0) {
                delete(item.getId());
                targetCollection.insertOne(toDocument(item));
            }
            invalidateCache();
        } else {
            delete(item.getId());
            memory.add(item);
        }
    }

    @Override
    public boolean delete(String id) {
        if (connection.isConnected()) {
            long count = connection.getCollection(MongoConnection.COLLECTION_PRODUCTS).deleteOne(Filters.eq("id", id)).getDeletedCount();
            count += connection.getCollection(MongoConnection.COLLECTION_SERVICES).deleteOne(Filters.eq("id", id)).getDeletedCount();
            count += connection.getCollection(MongoConnection.COLLECTION_CUSTOM_ITEMS).deleteOne(Filters.eq("id", id)).getDeletedCount();
            invalidateCache();
            return count > 0;
        }
        return memory.removeIf(item -> item.getId().equalsIgnoreCase(id));
    }

    private MongoCollection<Document> getCollectionForType(String itemType) {
        if ("SERVICE".equalsIgnoreCase(itemType)) {
            return connection.getCollection(MongoConnection.COLLECTION_SERVICES);
        }
        if ("CUSTOM".equalsIgnoreCase(itemType)) {
            return connection.getCollection(MongoConnection.COLLECTION_CUSTOM_ITEMS);
        }
        return connection.getCollection(MongoConnection.COLLECTION_PRODUCTS);
    }

    private Document toDocument(CatalogItem item) {
        return new Document("id", item.getId())
                .append("name", item.getName())
                .append("description", item.getDescription())
                .append("price", item.getPrice())
                .append("itemType", item.getItemType())
                .append("category", new Document("name", item.getCategoryName()));
    }

    private CatalogItem fromDocument(Document doc, String fallbackType) {
        String categoryName = "General";
        Object categoryObj = doc.get("category");
        if (categoryObj instanceof Document cDoc && cDoc.getString("name") != null) {
            categoryName = cDoc.getString("name");
        } else if (categoryObj instanceof String text && !text.isBlank()) {
            categoryName = text;
        }
        String type = safe(doc.getString("itemType"));
        if (type.isBlank()) {
            type = fallbackType;
        }
        return new CatalogItem(
                safe(doc.getString("id")),
                safe(doc.getString("name")),
                safe(doc.getString("description")),
                MongoConnection.extractDouble(doc, "price"),
                type,
                categoryName);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
