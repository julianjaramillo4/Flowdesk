package com.runtimedynamic.printflow.dao;

import java.util.List;

public interface IGenericDAO<T> {

    void create(T entity);

    List<T> findAll();

    T findById(String id);

    void update(T entity);

    boolean delete(String id);
}
