package com.runtimedynamic.models;


public interface IValidatable {
    void validate();

    default boolean isValid() {
        try {
            validate();
            return true;
        } catch (ValidationException exception) {
            return false;
        }
    }
}
