package com.runtimedynamic.models;

public interface IEntity extends IIdentifiable {
    void validate();

    default boolean isValid() {
        try {
            validate();
            return true;
        } catch (ValidationException exception) {
            return false;
        }
    }

    String getEntityType();

    String getDisplaySummary();
}
