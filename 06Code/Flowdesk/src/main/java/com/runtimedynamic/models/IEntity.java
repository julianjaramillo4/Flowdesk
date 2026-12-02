package com.runtimedynamic.models;

public interface IEntity extends IIdentifiable, IValidatable {
    String getEntityType();

    String getDisplaySummary();
}
