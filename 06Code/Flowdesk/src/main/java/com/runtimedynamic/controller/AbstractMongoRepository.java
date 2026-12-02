package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.result.DeleteResult;
import com.runtimedynamic.models.PersistenceException;
import com.runtimedynamic.models.ValidationException;
import java.util.ArrayList;
import java.util.List;
import com.runtimedynamic.models.AbstractEntity;
import com.runtimedynamic.models.ICrudRepository;
import org.bson.Document;
import com.runtimedynamic.models.Validation;

public abstract class AbstractMongoRepository<T extends AbstractEntity>
        implements ICrudRepository<T> {

    protected final MongoConnection connection;

    protected AbstractMongoRepository(MongoConnection connection) {
        this.connection = connection;
    }

    protected abstract String getCollectionName();

    protected abstract String getIdFieldName();

    protected abstract Document toDocument(T entity);

    protected abstract T fromDocument(Document document);

    protected abstract boolean matchesQuery(T entity, String normalizedQuery);

    protected MongoCollection<Document> getCollection() {
        return connection.getDatabase().getCollection(getCollectionName());
    }

    @Override
    public void create(T entity) {
        Validation.requireValue(entity, "entidad");
        entity.validate();
        if (findById(entity.getId()) != null) {
            throw new ValidationException("Ya existe un registro con ese identificador.");
        }
        try {
            getCollection().insertOne(toDocument(entity));
        } catch (RuntimeException exception) {
            throw new PersistenceException(
                    "No se pudo guardar el registro en MongoDB.", exception);
        }
    }

    @Override
    public List<T> findAll() {
        List<T> items = new ArrayList<>();
        try {
            for (Document document : getCollection().find()) {
                T entity = fromDocument(document);
                if (entity != null) {
                    items.add(entity);
                }
            }
            return items;
        } catch (RuntimeException exception) {
            throw new PersistenceException(
                    "No se pudieron consultar los registros en MongoDB.", exception);
        }
    }

    @Override
    public T findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        try {
            Document document =
                    getCollection().find(Filters.eq(getIdFieldName(), id.strip())).first();
            if (document != null) {
                return fromDocument(document);
            }
            for (T item : findAll()) {
                if (Validation.sameIdentifier(item.getId(), id)) {
                    return item;
                }
            }
            return null;
        } catch (RuntimeException exception) {
            throw new PersistenceException("No se pudo buscar el registro en MongoDB.", exception);
        }
    }

    @Override
    public List<T> search(String query) {
        List<T> all = findAll();
        if (query == null || query.isBlank()) {
            return all;
        }
        String normalized = query.strip().toLowerCase();
        List<T> matches = new ArrayList<>();
        for (T item : all) {
            if (matchesQuery(item, normalized)) {
                matches.add(item);
            }
        }
        return matches;
    }

    @Override
    public void update(T entity) {
        Validation.requireValue(entity, "entidad");
        entity.validate();
        if (findById(entity.getId()) == null) {
            throw new ValidationException("No existe un registro con ese identificador.");
        }
        try {
            getCollection()
                    .replaceOne(
                            Filters.eq(getIdFieldName(), entity.getId()),
                            toDocument(entity),
                            new ReplaceOptions().upsert(false));
        } catch (RuntimeException exception) {
            throw new PersistenceException(
                    "No se pudo actualizar el registro en MongoDB.", exception);
        }
    }

    @Override
    public boolean delete(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        try {
            DeleteResult result =
                    getCollection().deleteOne(Filters.eq(getIdFieldName(), id.strip()));
            return result.getDeletedCount() > 0;
        } catch (RuntimeException exception) {
            throw new PersistenceException(
                    "No se pudo eliminar el registro en MongoDB.", exception);
        }
    }

    @Override
    public String getStorageSource() {
        return "MongoDB Atlas (" + connection.getDatabaseName() + ")";
    }
}
