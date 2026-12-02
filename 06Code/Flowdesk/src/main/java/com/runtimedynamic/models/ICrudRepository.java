package com.runtimedynamic.models;

import java.util.List;

public interface ICrudRepository<T extends IEntity> {
    void create(T entity);

    List<T> findAll();

    T findById(String id);

    List<T> search(String query);

    void update(T entity);

    boolean delete(String id);

    String getStorageSource();
}
