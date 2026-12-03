package com.runtimedynamic.printflow.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.printflow.model.CatalogItem;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public class CatalogDAO implements IGenericDAO<CatalogItem> {

    private static boolean seeded = false;
    private final MongoConnection connection = MongoConnection.getInstance();
    private final List<CatalogItem> memory = new ArrayList<>();

    public CatalogDAO() {
        ensureBrochureCatalog();
    }

    private void ensureBrochureCatalog() {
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
        for (CatalogItem item : defaults) {
            if (findById(item.getId()) == null) {
                create(item);
            }
        }
    }

    @Override
    public void create(CatalogItem item) {
        if (connection.isConnected()) {
            getCollectionForType(item.getItemType()).replaceOne(
                    Filters.eq("id", item.getId()),
                    toDocument(item),
                    new ReplaceOptions().upsert(true));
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
        List<CatalogItem> list = new ArrayList<>();
        for (Document doc : connection.getCollection("products").find()) {
            list.add(fromDocument(doc, "PRODUCT"));
        }
        for (Document doc : connection.getCollection("services").find()) {
            list.add(fromDocument(doc, "SERVICE"));
        }
        for (Document doc : connection.getCollection("custom_items").find()) {
            list.add(fromDocument(doc, "CUSTOM"));
        }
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
            delete(item.getId());
            create(item);
        } else {
            delete(item.getId());
            memory.add(item);
        }
    }

    @Override
    public boolean delete(String id) {
        if (connection.isConnected()) {
            long count = 0;
            count += connection.getCollection("products").deleteOne(Filters.eq("id", id)).getDeletedCount();
            count += connection.getCollection("services").deleteOne(Filters.eq("id", id)).getDeletedCount();
            count += connection.getCollection("custom_items").deleteOne(Filters.eq("id", id)).getDeletedCount();
            return count > 0;
        }
        return memory.removeIf(item -> item.getId().equalsIgnoreCase(id));
    }

    private MongoCollection<Document> getCollectionForType(String type) {
        if ("SERVICE".equalsIgnoreCase(type)) {
            return connection.getCollection("services");
        }
        if ("CUSTOM".equalsIgnoreCase(type)) {
            return connection.getCollection("custom_items");
        }
        return connection.getCollection("products");
    }

    private Document toDocument(CatalogItem item) {
        return new Document("id", item.getId())
                .append("name", item.getName())
                .append("description", item.getDescription())
                .append("price", item.getPrice())
                .append("type", item.getItemType())
                .append("category", new Document("name", item.getCategoryName()));
    }

    private CatalogItem fromDocument(Document doc, String defaultType) {
        String categoryName = "";
        Object categoryObj = doc.get("category");
        if (categoryObj instanceof Document catDoc) {
            categoryName = safe(catDoc.getString("name"));
        } else if (categoryObj instanceof String text) {
            categoryName = text;
        }
        return new CatalogItem(
                safe(doc.getString("id")),
                safe(doc.getString("name")),
                safe(doc.getString("description")),
                MongoConnection.extractDouble(doc, "price"),
                defaultType,
                categoryName);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
