package controller;

import models.contracts.ICrudRepository;
import models.contracts.IEntity;

public abstract class AbstractController<T extends IEntity> {

    protected final ICrudRepository<T> repository;

    protected AbstractController(ICrudRepository<T> repository) {
        this.repository = repository;
    }

    public String getStorageSource() {
        return repository.getStorageSource();
    }

    public boolean isMongoConnected() {
        return repository.getStorageSource().startsWith("MongoDB");
    }

    public abstract int countRecords();
}
