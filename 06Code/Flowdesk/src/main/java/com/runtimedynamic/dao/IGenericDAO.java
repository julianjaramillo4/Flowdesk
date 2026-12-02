package com.runtimedynamic.dao;

import com.runtimedynamic.models.IEntity;
import java.util.List;

public interface IGenericDAO<T extends IEntity> {
    void create(T entity);

    List<T> findAll();

    T findById(String id);

    List<T> search(String query);

    void update(T entity);

    boolean delete(String id);
}
