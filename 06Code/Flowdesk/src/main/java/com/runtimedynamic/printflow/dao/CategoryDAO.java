package com.runtimedynamic.printflow.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.printflow.model.Category;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public class CategoryDAO implements IGenericDAO<Category> {

    private static boolean seeded = false;
    private final MongoConnection connection = MongoConnection.getInstance();
    private final List<Category> memory = new ArrayList<>();

    public CategoryDAO() {
        ensureBrochureCategories();
    }

    private void ensureBrochureCategories() {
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
        for (Category category : defaults) {
            if (findById(category.getCategoryId()) == null) {
                create(category);
            }
        }
    }

    @Override
    public void create(Category category) {
        if (connection.isConnected()) {
            getCollection().replaceOne(
                    Filters.eq("categoryId", category.getCategoryId()),
                    toDocument(category),
                    new ReplaceOptions().upsert(true));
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
        List<Category> list = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            list.add(fromDocument(doc));
        }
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
            getCollection().replaceOne(Filters.eq("categoryId", category.getCategoryId()), toDocument(category));
        } else {
            delete(category.getCategoryId());
            memory.add(category);
        }
    }

    @Override
    public boolean delete(String id) {
        if (connection.isConnected()) {
            return getCollection().deleteOne(Filters.eq("categoryId", id)).getDeletedCount() > 0;
        }
        return memory.removeIf(category -> category.getCategoryId().equalsIgnoreCase(id));
    }

    private MongoCollection<Document> getCollection() {
        return connection.getCollection("categories");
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
