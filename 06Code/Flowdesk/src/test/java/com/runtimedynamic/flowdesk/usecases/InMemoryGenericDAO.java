package com.runtimedynamic.flowdesk.usecases;

import com.runtimedynamic.flowdesk.dao.IGenericDAO;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Implementación en memoria de {@link IGenericDAO} para pruebas unitarias aisladas de casos de uso y CRUD.
 */
final class InMemoryGenericDAO<T> implements IGenericDAO<T> {

    private final Function<T, String> idExtractor;
    private final List<T> items = new ArrayList<>();

    InMemoryGenericDAO(Function<T, String> idExtractor) {
        this.idExtractor = idExtractor;
    }

    @Override
    public void create(T entity) {
        delete(idExtractor.apply(entity));
        items.add(entity);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items);
    }

    @Override
    public T findById(String id) {
        if (id == null) {
            return null;
        }
        for (T item : items) {
            if (id.equalsIgnoreCase(idExtractor.apply(item))) {
                return item;
            }
        }
        return null;
    }

    @Override
    public void update(T entity) {
        create(entity);
    }

    @Override
    public boolean delete(String id) {
        if (id == null) {
            return false;
        }
        return items.removeIf(item -> id.equalsIgnoreCase(idExtractor.apply(item)));
    }
}
